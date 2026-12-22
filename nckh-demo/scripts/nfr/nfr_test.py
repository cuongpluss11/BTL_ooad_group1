"""Kiểm thử phi chức năng trên một stack Docker tạm (project nckh-nfr, cổng 8180).

    python scripts/nfr/nfr_test.py                 # chạy hết, giữ stack lại
    python scripts/nfr/nfr_test.py --stages dung,nap,chuan
    python scripts/nfr/nfr_test.py --stages don    # xóa stack tạm và volume của nó

Kết quả nằm trong target/nfr/<thời điểm>/ (Git bỏ qua). Stack demo cổng 8080 không bị đụng tới.
"""
import argparse
import csv
import ctypes
import http.client
import json
import os
from pathlib import Path
import platform
import socket
import ssl
import subprocess
import sys
import threading
import time
from concurrent.futures import ThreadPoolExecutor
from datetime import datetime
from uuid import uuid4

ROOT = Path(__file__).resolve().parents[2]
HERE = Path(__file__).resolve().parent
PROJECT = "nckh-nfr"
PORT = 8180
K6_IMAGE = "grafana/k6:latest"
PORTS = {"NCKH_PORT": str(PORT), "NCKH_MAILPIT_PORT": "8125", "NCKH_UNIVERSITY_PORT": "8191", "NCKH_FACULTY_PORT": "8192"}
MIN_FREE_START_MB = 3000   # chốt an toàn trước khi dựng stack
MIN_FREE_RUN_MB = 350      # thấp hơn mức này thì dừng k6
STAGES = ["dung", "chuc-nang", "nap", "bao-mat", "chuan", "giao-dich", "tep", "suc-chua", "dot-bien", "thong-bao", "phuc-hoi", "tls"]


def meminfo_mb(key):
    """Đọc /proc/meminfo trên Linux."""
    line = next(row for row in Path("/proc/meminfo").read_text().splitlines() if row.startswith(key + ":"))
    return int(line.split()[1]) // 1024


def free_mb():
    if os.name != "nt":
        return meminfo_mb("MemAvailable")

    class Status(ctypes.Structure):
        _fields_ = [("length", ctypes.c_ulong), ("load", ctypes.c_ulong)] + [
            (name, ctypes.c_ulonglong) for name in ("total", "avail", "tp", "ap", "tv", "av", "ext")]
    status = Status()
    status.length = ctypes.sizeof(status)
    ctypes.windll.kernel32.GlobalMemoryStatusEx(ctypes.byref(status))
    return status.avail // (1024 * 1024)


def token(kind, n):
    return f"nfr-{kind}-{n:05d}-".ljust(43, "x")


def call(method, path, session=None, body=None, headers=None, timeout=20):
    """Gửi một yêu cầu, trả về (mã trạng thái, nội dung)."""
    sent = {"X-CSRF-TOKEN": "nfr-csrf", "Cookie": "XSRF-TOKEN=nfr-csrf" + (f"; NCKH_SESSION={session}" if session else "")}
    if isinstance(body, (dict, list)):
        body = json.dumps(body).encode()
        sent["Content-Type"] = "application/json"
    sent.update(headers or {})
    connection = http.client.HTTPConnection("127.0.0.1", PORT, timeout=timeout)
    try:
        connection.request(method, path, body, sent)
        response = connection.getresponse()
        return response.status, response.read()
    finally:
        connection.close()


def login(username):
    connection = http.client.HTTPConnection("127.0.0.1", PORT, timeout=20)
    try:
        connection.request("POST", "/api/v1/auth/login", json.dumps({"username": username, "password": "Demo@123456"}),
                           {"Content-Type": "application/json", "X-CSRF-TOKEN": "nfr-csrf", "Cookie": "XSRF-TOKEN=nfr-csrf"})
        response = connection.getresponse()
        response.read()
        assert response.status == 200, f"Đăng nhập {username}: {response.status}"
        cookies = [value for name, value in response.getheaders() if name.lower() == "set-cookie"]
        return next(c for c in cookies if c.startswith("NCKH_SESSION=")).split(";")[0].split("=", 1)[1]
    finally:
        connection.close()


def machine():
    """Cấu hình máy chạy, ghi kèm kết quả để số đo có ngữ cảnh."""
    info = {"he_dieu_hanh": platform.platform(), "so_luong_cpu": os.cpu_count()}
    if os.name != "nt":
        cpu = next((row for row in Path("/proc/cpuinfo").read_text().splitlines() if row.startswith("model name")), ":")
        info.update(cpu=cpu.split(":", 1)[1].strip(), ram_mb=meminfo_mb("MemTotal"))
    for name, command in (("docker", ["docker", "version", "--format", "{{.Server.Version}}"]),
                          ("k6", ["docker", "run", "--rm", K6_IMAGE, "version"]), ("commit", ["git", "rev-parse", "--short", "HEAD"])):
        info[name] = subprocess.run(command, cwd=ROOT, capture_output=True, text=True).stdout.strip()
    return info


def percentile(values, p):
    ordered = sorted(values)
    return ordered[max(0, -(-len(ordered) * p // 100) - 1)]


class Suite:
    def __init__(self, args):
        self.args = args
        self.out = Path(args.out).resolve() if args.out else ROOT / "target" / "nfr" / datetime.now().strftime("%Y%m%d-%H%M%S")
        self.out.mkdir(parents=True, exist_ok=True)
        self.env = {**os.environ, **PORTS, "PYTHONUTF8": "1"}
        self.files = ["-f", "docker-compose.yml"] + ([] if args.real_clamav else ["-f", "compose.mock-clamav.yml"])
        self.results = []
        self.machine = machine()

    # --- Tiện ích ---
    def record(self, case, value, threshold, passed):
        """passed=None nghĩa là chỉ ghi số đo, tài liệu không có ngưỡng."""
        label = {True: "ĐẠT", False: "KHÔNG ĐẠT", None: "SỐ ĐO"}[passed]
        self.results.append({"ca": case, "ket_qua": value, "nguong": threshold, "danh_gia": label})
        print(f"[{label}] {case}: {value} (ngưỡng: {threshold})", flush=True)

    def compose(self, *arguments, extra=(), **options):
        command = ["docker", "compose", "-p", PROJECT, *self.files, *extra, *arguments]
        return subprocess.run(command, cwd=ROOT, env=self.env, check=True, **options)

    def mysql(self, sql):
        result = subprocess.run(
            ["docker", "compose", "-p", PROJECT, "exec", "-T", "mysql", "sh", "-c",
             'MYSQL_PWD="$MYSQL_PASSWORD" exec mysql --default-character-set=utf8mb4 -u nckh -D nckh_db -N -B'],
            cwd=ROOT, env=self.env, input=sql.encode(), capture_output=True, timeout=300)
        assert result.returncode == 0, result.stderr.decode(errors="replace")
        return result.stdout.decode().strip()

    def healthy(self):
        try:
            return call("GET", "/actuator/health", timeout=3)[0] == 200
        except OSError:
            return False

    def wait_healthy(self, timeout):
        started = time.monotonic()
        while not self.healthy():
            assert time.monotonic() - started < timeout, "Backend không sẵn sàng đúng hạn"
            time.sleep(0.5)

    def refresh_sessions(self):
        self.mysql("UPDATE user_sessions SET last_accessed_at=NOW(3) WHERE status='ACTIVE' AND account_id LIKE 'nfr-%';")

    @staticmethod
    def k6_user():
        """Trên Linux, k6 phải chạy bằng người dùng hiện tại mới ghi được vào thư mục kết quả."""
        return [] if os.name == "nt" else ["--user", f"{os.getuid()}:{os.getgid()}"]

    def peak_usage(self, mode):
        """Mức CPU và RAM cao nhất của từng container trong lượt đo. CPU 100% là một nhân."""
        peaks = {}
        with open(self.out / f"tai-nguyen-{mode}.csv", encoding="utf-8") as source:
            for row in csv.DictReader(source):
                if "--" in (row["cpu_%"] or "--"):  # container vừa tạo hoặc vừa dừng
                    continue
                cpu, ram = float(row["cpu_%"]), row["ram"].split("/")[0].strip()
                mb = float(ram.rstrip("KMGTiB")) * {"K": 1 / 1024, "M": 1, "G": 1024}.get(ram.lstrip("0123456789.")[0], 0)
                old = peaks.get(row["container"], (0, 0))
                peaks[row["container"]] = max(old[0], cpu), max(old[1], mb)
        text = ", ".join(f"{name.removeprefix(PROJECT + '-')} {cpu:.0f}% CPU / {mb:.0f} MB" for name, (cpu, mb) in sorted(peaks.items()))
        self.record(f"Tài nguyên cao nhất khi chạy {mode}", text or "không lấy được mẫu", "chỉ ghi số đo", None)

    def k6(self, mode, during=None):
        """Chạy tai.js trong mạng của stack, đồng thời ghi CPU/RAM và canh RAM trống của máy."""
        self.refresh_sessions()
        name = f"{PROJECT}-k6"
        stop = threading.Event()
        lowest = [free_mb()]
        aborted = []

        def watch_memory():
            while not stop.wait(1):
                lowest[0] = min(lowest[0], free_mb())
                if free_mb() < MIN_FREE_RUN_MB and not aborted:
                    aborted.append(True)
                    subprocess.run(["docker", "kill", name], capture_output=True)

        def sample():
            with open(self.out / f"tai-nguyen-{mode}.csv", "w", newline="", encoding="utf-8") as target:
                writer = csv.writer(target)
                writer.writerow(["giay", "container", "cpu_%", "ram"])
                started = time.monotonic()
                while not stop.is_set():
                    names = [f"{PROJECT}-backend-1", f"{PROJECT}-mysql-1", name]
                    shown = subprocess.run(["docker", "stats", "--no-stream", "--format", "{{.Name}}|{{.CPUPerc}}|{{.MemUsage}}", *names],
                                           capture_output=True, text=True)
                    for line in shown.stdout.splitlines():
                        writer.writerow([round(time.monotonic() - started), *line.replace("%", "").split("|")])
                    stop.wait(2)

        threads = [threading.Thread(target=watch_memory), threading.Thread(target=sample)]
        command = ["docker", "run", "--rm", "--name", name, "--network", f"{PROJECT}_default", "--memory", self.args.k6_memory,
                   "-v", f"{HERE}:/scripts:ro", "-v", f"{self.out}:/out", *self.k6_user(), K6_IMAGE, "run", "--quiet", "-e", f"MODE={mode}",
                   "-e", f"THINK_MIN={self.args.think_min}", "-e", f"THINK_MAX={self.args.think_max}", "/scripts/tai.js"]
        with open(self.out / f"k6-{mode}.log", "w", encoding="utf-8") as log:
            process = subprocess.Popen(command, stdout=log, stderr=subprocess.STDOUT)
            for thread in threads:
                thread.start()
            try:
                if during:
                    during()
            finally:
                code = process.wait()
                stop.set()
                for thread in threads:
                    thread.join()
        print(f"k6 {mode}: mã thoát {code}, RAM trống thấp nhất {lowest[0]} MB", flush=True)
        self.peak_usage(mode)
        assert not aborted, "Đã dừng k6 vì máy sắp hết RAM"
        assert code in (0, 99), f"k6 lỗi, xem {self.out / f'k6-{mode}.log'}"  # 99: có ngưỡng không đạt
        return json.loads((self.out / f"k6-{mode}.json").read_text(encoding="utf-8"))["metrics"]

    def latency(self, case, metric, limit_ms):
        values = metric["values"]
        assert values["count"] > 0, f"{case}: không có mẫu đo"
        self.record(case, f"p95 = {values['p(95)']:.0f} ms, trung vị {values['med']:.0f} ms, lớn nhất {values['max']:.0f} ms, {values['count']} mẫu",
                    f"p95 < {limit_ms} ms", values["p(95)"] < limit_ms)

    # --- Các bước ---
    def dung(self):
        """HT-01: dựng stack mới."""
        existing = subprocess.run(["docker", "volume", "ls", "-q", "--filter", f"label=com.docker.compose.project={PROJECT}"],
                                  capture_output=True, text=True, check=True).stdout.split()
        assert not existing, "Stack nckh-nfr cũ còn dữ liệu. Chạy --stages don trước."
        free = free_mb()
        assert free >= MIN_FREE_START_MB, f"Chỉ còn {free} MB RAM trống, cần {MIN_FREE_START_MB} MB. Đóng bớt ứng dụng rồi chạy lại."
        started = time.monotonic()
        self.compose("up", "-d", "--build")
        self.wait_healthy(600)
        elapsed = time.monotonic() - started
        self.record("HT-01 Triển khai bằng Docker", f"{elapsed:.0f} giây (gồm cả thời gian tải image còn thiếu)", "≤ 30 phút", elapsed <= 1800)

    def chuc_nang(self):
        """BM, TC, NV: 19 kiểm chứng có sẵn của nhóm. Phải chạy trên CSDL mới, trước bước nạp."""
        log = self.out / "check-demo.log"
        with open(log, "w", encoding="utf-8") as target:
            code = subprocess.run([sys.executable, "scripts/check-demo.py", "--project", PROJECT], cwd=ROOT, env=self.env,
                                  stdout=target, stderr=subprocess.STDOUT).returncode
        passed = log.read_text(encoding="utf-8").count("PASS ")
        self.record("BM/TC check-demo.py", f"{passed} dòng PASS, mã thoát {code}", "tất cả PASS", code == 0)
        self.wait_healthy(90)

    def nap(self):
        self.mysql((HERE / "seed.sql").read_text(encoding="utf-8"))
        counts = self.mysql("""SELECT (SELECT COUNT(*) FROM student_profiles),(SELECT COUNT(*) FROM staff_profiles),
            (SELECT COUNT(*) FROM research_topics);""").split("\t")
        self.record("SC-01 Quy mô dữ liệu", f"{counts[0]} SV, {counts[1]} GV/cán bộ, {counts[2]} đề tài", "≥ 10.000 SV, ≥ 500 GV, ≥ 300 đề tài",
                    int(counts[0]) >= 10000 and int(counts[1]) >= 500 and int(counts[2]) >= 300)

    def bao_mat(self):
        idle, live = token("sv", 9001), token("sv", 9002)
        for minutes, n in ((31, 9001), (29, 9002)):
            self.mysql(f"UPDATE user_sessions SET last_accessed_at=NOW(3)-INTERVAL {minutes} MINUTE WHERE account_id='nfr-sv-{n:05d}';")
        statuses = call("GET", "/api/v1/auth/me", idle)[0], call("GET", "/api/v1/auth/me", live)[0]
        self.record("BM-01 Hết phiên sau 30 phút", f"nghỉ 31 phút: {statuses[0]}, nghỉ 29 phút: {statuses[1]}", "401 và 200", statuses == (401, 200))

        plain = self.mysql("SELECT COUNT(*) FROM accounts WHERE password_hash NOT REGEXP '^[$]2[aby][$][0-9]{2}[$].{53}$';")
        self.record("BM-02 Không lưu mật khẩu văn bản thuần", f"{plain} tài khoản không phải bcrypt", "0", plain == "0")

        sv, gv = token("sv", 9002), token("gv", 1)
        admin, dean, council = login("admin01"), login("dean01"), login("hd01")
        forbidden = [
            ("SV xem tài khoản", sv, "GET", "/admin/accounts"), ("SV xem nhật ký", sv, "GET", "/admin/audit"),
            ("SV xem đơn ứng tuyển", sv, "GET", "/registrations/applicants"), ("SV xem phiếu chấm", sv, "GET", "/evaluations/assigned"),
            ("GV xem tài khoản", gv, "GET", "/admin/accounts"), ("GV xem hồ sơ SV", gv, "GET", "/profile"),
            ("GV chấm nghiệm thu", gv, "GET", "/evaluations/assigned"), ("HĐ xem cấu hình", council, "GET", "/admin/configs"),
            ("HĐ xem hồ sơ SV", council, "GET", "/profile"), ("Trưởng khoa xem nhật ký", dean, "GET", "/admin/audit"),
            ("Trưởng khoa xem hồ sơ SV", dean, "GET", "/profile"), ("Admin xem điểm", admin, "GET", "/evaluations/assigned"),
            ("Admin xem báo cáo", admin, "GET", "/reports"), ("Admin xem hồ sơ SV", admin, "GET", "/profile"),
        ]
        leaked = [name for name, session, method, path in forbidden if call(method, "/api/v1" + path, session)[0] != 403]
        self.record("BM-03 Chặn vượt quyền", f"{len(forbidden) - len(leaked)}/{len(forbidden)} yêu cầu bị chặn" + (f", lọt: {leaked}" if leaked else ""),
                    "chặn ≥ 99,99%", not leaked)

        accepted = []
        for extension in ("exe", "bat", "sh", "vbs", "cmd", "msi"):
            body, headers = multipart({"reportType": "PERIODIC", "phaseNumber": 1, "note": ""}, f"thu.{extension}", b"thu nghiem")
            if call("POST", "/api/v1/reports/topics/nfr-exec-01", token("sv", 9951), body, headers)[0] not in (400, 422):
                accepted.append(extension)
        self.record("BM-04 Chặn tệp thực thi", f"{6 - len(accepted)}/6 định dạng bị chặn", "6/6", not accepted)

    def chuan(self):
        metrics = self.k6("chuan", during=lambda: (time.sleep(50), self.notify_latency("HN-03 Thông báo riêng, có tải 150 người dùng", 20, 2001)))
        self.latency("HN-01 Xem danh sách, 100–150 người dùng", metrics["http_req_duration{scenario:do,nhom:danh_sach}"], 1500)
        self.latency("HN-02 Tìm kiếm và lọc, 100–150 người dùng", metrics["http_req_duration{scenario:do,nhom:tim_kiem}"], 2000)
        self.traffic("HN-07 Tỉ lệ lỗi ở tải chuẩn", metrics, "do", 60)

    def traffic(self, case, metrics, scenario, seconds):
        requests = metrics[f"http_reqs{{scenario:{scenario}}}"]["values"]["count"]
        failed = metrics[f"http_req_failed{{scenario:{scenario}}}"]["values"]["rate"]
        self.record(case, f"{requests / seconds:.1f} yêu cầu/giây, lỗi {failed:.2%}", "lỗi < 1% (ngưỡng của nhóm)", failed < 0.01)

    def giao_dich(self):
        metrics = self.k6("giao-dich")
        done = metrics["giao_dich_ok{scenario:dang_ky}"]["values"]["count"]
        looked = metrics["tra_cuu_ok{scenario:tra_cuu}"]["values"]["count"]
        self.record("TL-01 Đăng ký và xét duyệt", f"{done:.0f} giao dịch/phút", "≥ 100/phút", done >= 100)
        self.record("TL-02 Tra cứu chạy cùng lúc", f"{looked:.0f} yêu cầu/phút", "≥ 250/phút", looked >= 250)
        probe = metrics["giao_dich_ok{scenario:tham_do}"]["values"]["count"]
        self.record("TL-03 Thăm dò dư địa", f"{probe:.0f} giao dịch/phút khi bơm 600/phút", "tài liệu không ghi ngưỡng", None)
        wrong = self.mysql("""SELECT COUNT(*) FROM research_topics t WHERE t.period_id='nfr-period' AND (t.current_approved_students>t.max_quota
            OR t.current_approved_students<>(SELECT COUNT(*) FROM student_period_memberships m WHERE m.topic_id=t.topic_id AND m.is_active));""")
        self.record("TV-01 Chỉ tiêu đề tài sau tải", f"{wrong} đề tài sai số đếm", "0", wrong == "0")

    def tep(self):
        metrics = self.k6("tep")
        scanner = "ClamAV thật" if self.args.real_clamav else "bộ quét giả lập"
        self.latency(f"HN-04 Tải lên 50 MB ({scanner})", metrics["tai_len_50mb"], 10000)
        self.latency("HN-05 Tải xuống 50 MB", metrics["tai_xuong_50mb"], 10000)

    def suc_chua(self):
        metrics = self.k6("suc-chua")
        for vus in (100, 200, 300, 400, 500):
            lists = metrics[f"http_req_duration{{scenario:ccu_{vus},nhom:danh_sach}}"]["values"]
            searches = metrics[f"http_req_duration{{scenario:ccu_{vus},nhom:tim_kiem}}"]["values"]
            requests = metrics[f"http_reqs{{scenario:ccu_{vus}}}"]["values"]["count"]
            failed = metrics[f"http_req_failed{{scenario:ccu_{vus}}}"]["values"]["rate"]
            enough = failed < 0.01 and requests * 60 / 25 >= 250
            self.record(f"SC-02 {vus} người dùng", f"p95 danh sách {lists['p(95)']:.0f} ms, tìm kiếm {searches['p(95)']:.0f} ms, "
                        f"{requests / 25:.1f} yêu cầu/giây, lỗi {failed:.2%}", "lỗi < 1% và ≥ 250 tra cứu/phút (ngưỡng của nhóm)" if vus == 500 else "chỉ ghi số đo", enough if vus == 500 else None)

    def dot_bien(self):
        """SC-03, ứng với LT-04 của nhóm: 20 -> 500 người dùng trong 20 giây, giữ 60 giây, giảm 20 giây."""
        metrics = self.k6("dot-bien")
        p95 = {name: metrics[f"http_req_duration{{scenario:{name}}}"]["values"]["p(95)"] for name in ("truoc", "dot_bien", "sau")}
        failed = metrics["http_req_failed{scenario:dot_bien}"]["values"]["rate"]
        self.record("SC-03 Đột biến 20 lên 500 người dùng", f"lỗi {failed:.2%}, p95 trước {p95['truoc']:.0f} ms, trong {p95['dot_bien']:.0f} ms, "
                    f"sau {p95['sau']:.0f} ms", "lỗi < 1% (ngưỡng của nhóm)", failed < 0.01)

    def notify_latency(self, case, samples, first_student):
        """Giảng viên mở SSE, sinh viên đăng ký, đo từ lúc máy chủ xác nhận tới lúc thông báo hiện ra."""
        delays = []
        for i in range(samples):
            topic = 201 + i
            with Stream(token("gv", topic)) as stream:
                status, raw = call("POST", f"/api/v1/registrations/topics/nfr-topic-{topic:03d}", token("sv", first_student + i), {},
                                   {"Idempotency-Key": str(uuid4())})
                confirmed = time.monotonic()
                assert status in (200, 201), raw[:300]
                delays.append(max(0.0, stream.wait("notification", 15) - confirmed) * 1000)
        self.record(case, f"lớn nhất {max(delays):.0f} ms, p95 = {percentile(delays, 95):.0f} ms, {samples} mẫu", "< 1000 ms", max(delays) < 1000)

    def thong_bao(self):
        """HN-06: thông báo chung tới mọi tài khoản. 20 người đang mở trang được chọn rải đều trong 10.000 sinh viên."""
        self.refresh_sessions()
        streams = [Stream(token("sv", 1 + i * 500)) for i in range(20)]
        try:
            total = self.mysql("SELECT COUNT(*) FROM accounts WHERE status='ACTIVE';")
            session = login("admin01")
            started = time.monotonic()
            status, raw = call("POST", "/api/v1/notifications", session,
                               {"title": "Thông báo thử tải", "content": "Đo thời gian phát.", "channel": "WEB"}, timeout=120)
            confirmed = time.monotonic()
            assert status == 200, raw[:300]
            expected = json.loads(raw)["id"]

            def arrival(stream):
                try:
                    return stream.wait("notification", 240, expected) - confirmed
                except (TimeoutError, OSError):
                    return None
            with ThreadPoolExecutor(20) as pool:
                delays = list(pool.map(arrival, streams))
            seen = [d for d in delays if d is not None]
            text = f"{len(seen)}/20 người nhận" + (f", nhanh nhất {min(seen):.1f} giây, chậm nhất {max(seen):.1f} giây" if seen else "")
            self.record(f"HN-06 Thông báo chung tới {total} tài khoản", f"{text}, lệnh gửi mất {confirmed - started:.1f} giây", "< 1 giây",
                        len(seen) == 20 and max(seen) < 1)
        finally:
            for stream in streams:
                stream.close()

    def phuc_hoi(self):
        """TC-01, TC-02: tắt đột ngột backend và MySQL giữa lúc đang ghi, dữ liệu trên đĩa còn nguyên (sự cố loại 1)."""
        self.refresh_sessions()
        confirmed, stop, lock, numbers = [], threading.Event(), threading.Lock(), iter(range(3001, 5000))

        def writer():
            while not stop.is_set():
                with lock:
                    n = next(numbers)
                try:
                    status, raw = call("POST", f"/api/v1/registrations/topics/nfr-topic-{241 + n % 60:03d}", token("sv", n), {},
                                       {"Idempotency-Key": str(uuid4())}, timeout=5)
                    if status in (200, 201):
                        with lock:
                            confirmed.append(json.loads(raw)["registrationId"])
                except (OSError, http.client.HTTPException):
                    time.sleep(0.05)

        writers = [threading.Thread(target=writer) for _ in range(6)]
        for thread in writers:
            thread.start()
        time.sleep(6)
        subprocess.run(["docker", "kill", "-s", "KILL", f"{PROJECT}-mysql-1", f"{PROJECT}-backend-1"], check=True, capture_output=True)
        failed_at = time.monotonic()
        stop.set()
        for thread in writers:
            thread.join()
        assert confirmed, "Chưa ghi được giao dịch nào trước khi gây sự cố"
        self.compose("up", "-d")
        self.wait_healthy(300)
        elapsed = time.monotonic() - failed_at
        ids = ",".join(f"'{i}'" for i in confirmed)
        kept = int(self.mysql(f"SELECT COUNT(*) FROM topic_registrations WHERE registration_id IN ({ids});"))
        self.record("TC-01 RPO sự cố loại 1", f"giữ {kept}/{len(confirmed)} đăng ký đã xác nhận", "RPO = 0", kept == len(confirmed))
        self.record("TC-02 RTO sau khi tắt đột ngột", f"{elapsed:.0f} giây (khởi động lại bằng lệnh tự động)", "≤ 2 giờ", elapsed <= 7200)

    def tls(self):
        """BM-05: bật TLS 1.3 bằng chứng thư tự ký tạm thời. Chạy cuối vì tạo lại backend."""
        folder = self.out / "tls"
        folder.mkdir(exist_ok=True)
        secret = uuid4().hex
        subprocess.run(["docker", "run", "--rm", "-v", f"{folder}:/tls", "eclipse-temurin:21-jre", "keytool", "-genkeypair", "-alias", "nfr",
                        "-keyalg", "RSA", "-storetype", "PKCS12", "-keystore", "/tls/server.p12", "-storepass", secret,
                        "-dname", "CN=localhost", "-validity", "2"], check=True, capture_output=True)
        override = folder / "compose.json"
        override.write_text(json.dumps({"services": {"backend": {
            "environment": {"TLS_ENABLED": "true", "TLS_KEY_STORE": "file:/run/nckh-tls/server.p12",
                            "TLS_KEY_STORE_PASSWORD": secret, "COOKIE_SECURE": "true"},
            "volumes": [f"{(folder / 'server.p12').as_posix()}:/run/nckh-tls/server.p12:ro"]}}}), encoding="utf-8")
        try:
            self.compose("up", "-d", "backend", extra=["-f", str(override)])

            def handshake(version):
                context = ssl.SSLContext(ssl.PROTOCOL_TLS_CLIENT)
                context.check_hostname, context.verify_mode = False, ssl.CERT_NONE
                context.minimum_version = context.maximum_version = version
                try:
                    with socket.create_connection(("127.0.0.1", PORT), 5) as raw, context.wrap_socket(raw) as secure:
                        return secure.version()
                except (ssl.SSLError, OSError):
                    return None
            deadline = time.monotonic() + 120
            while not (modern := handshake(ssl.TLSVersion.TLSv1_3)) and time.monotonic() < deadline:
                time.sleep(1)
            old = handshake(ssl.TLSVersion.TLSv1_2)
            self.record("BM-05 Chỉ nhận TLS 1.3 khi bật cấu hình TLS", f"TLS 1.3: {modern or 'từ chối'}, TLS 1.2: {old or 'từ chối'}",
                        "chỉ TLS 1.3", modern == "TLSv1.3" and old is None)
        finally:
            for item in folder.iterdir():
                item.unlink()
            folder.rmdir()

    def don(self):
        """Xóa container và volume của riêng project nckh-nfr."""
        self.compose("down", "-v")

    def run(self, stages):
        failed_stages = []
        try:
            for stage in stages:
                print(f"\n=== {stage} · {datetime.now():%H:%M:%S} ===", flush=True)
                try:
                    getattr(self, stage.replace("-", "_"))()
                except Exception as error:  # một bước hỏng không làm mất kết quả các bước khác
                    failed_stages.append(stage)
                    print(f"[LỖI] {stage}: {type(error).__name__}: {error}", flush=True)
                    if stage in ("dung", "nap"):
                        break
        finally:
            (self.out / "ket-qua.json").write_text(json.dumps(
                {"thoi_diem": datetime.now().isoformat(timespec="seconds"), "may": self.machine, "clamav_that": self.args.real_clamav,
                 "thoi_gian_nghi_giay": [self.args.think_min, self.args.think_max], "buoc_loi": failed_stages, "ket_qua": self.results},
                ensure_ascii=False, indent=2), encoding="utf-8")
            print(f"\nKết quả: {self.out}", flush=True)
        if failed_stages:
            return 2  # có bước không đo được
        return 1 if any(r["danh_gia"] == "KHÔNG ĐẠT" for r in self.results) else 0


class Stream:
    """Kết nối SSE tối giản, trả về thời điểm nhận sự kiện."""

    def __init__(self, session):
        self.connection = http.client.HTTPConnection("127.0.0.1", PORT, timeout=20)
        self.connection.request("GET", "/api/v1/notifications/stream", headers={
            "Accept": "text/event-stream", "Cookie": f"NCKH_SESSION={session}"})
        self.response = self.connection.getresponse()
        assert self.response.status == 200, f"SSE: {self.response.status}"
        self.wait("ready", 10)

    def wait(self, name, timeout, data=None):
        deadline, current = time.monotonic() + timeout, None
        while time.monotonic() < deadline:
            line = self.response.readline().decode().strip()  # máy chủ gửi heartbeat mỗi 15 giây nên không kẹt quá 20 giây
            if line.startswith("event:"):
                current = line[6:].strip()
            elif line.startswith("data:") and current == name and data in (None, line[5:].strip()):
                return time.monotonic()
        raise TimeoutError(name)

    def close(self):
        self.response.close()
        self.connection.close()

    def __enter__(self):
        return self

    def __exit__(self, *_):
        self.close()


def multipart(data, filename, content):
    boundary = uuid4().hex
    body = (f'--{boundary}\r\nContent-Disposition: form-data; name="data"\r\nContent-Type: application/json\r\n\r\n{json.dumps(data)}\r\n'
            f'--{boundary}\r\nContent-Disposition: form-data; name="file"; filename="{filename}"\r\n'
            f"Content-Type: application/octet-stream\r\n\r\n").encode() + content + f"\r\n--{boundary}--\r\n".encode()
    return body, {"Content-Type": f"multipart/form-data; boundary={boundary}"}


if __name__ == "__main__":
    sys.stdout.reconfigure(encoding="utf-8")
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("--stages", default=",".join(STAGES), help="các bước, cách nhau bằng dấu phẩy: " + ", ".join(STAGES + ["don"]))
    parser.add_argument("--real-clamav", action="store_true", help="dùng ClamAV thật, tốn thêm hơn 1 GB RAM")
    parser.add_argument("--think-min", type=float, default=1, help="thời gian nghỉ ngắn nhất giữa hai thao tác, giây")
    parser.add_argument("--think-max", type=float, default=3, help="thời gian nghỉ dài nhất giữa hai thao tác, giây")
    parser.add_argument("--k6-memory", default="900m", help="trần RAM cho container k6")
    parser.add_argument("--out", help="thư mục kết quả")
    arguments = parser.parse_args()
    chosen = [stage.strip() for stage in arguments.stages.split(",") if stage.strip()]
    unknown = [stage for stage in chosen if stage not in STAGES + ["don"]]
    if unknown:
        parser.error("Không có bước: " + ", ".join(unknown))
    sys.exit(Suite(arguments).run(chosen))
