"""BG-01, FI-03, RCV-02 (Hoàng Xuân Lực). Chạy trên stack QA mới, không dùng chung CSDL demo.

python scripts/check-nfr-luc.py --out target/luc
"""

import argparse
import runpy
import subprocess
import sys
import threading
import time
from datetime import datetime, timedelta
from pathlib import Path
from uuid import uuid4

ROOT = Path(__file__).resolve().parents[1]
demo = runpy.run_path(str(Path(__file__).with_name("check-demo.py")))
Client, wait_for, VIETNAM = demo["Client"], demo["wait_for"], demo["VIETNAM"]
REMINDER = "Lịch hẹn sắp bắt đầu"
STAMP = "%Y-%m-%dT%H:%M:%S"


class Listener:
    """Đọc SSE ở luồng riêng, ghi thời điểm nhận từng sự kiện."""

    def __init__(self, client):
        request = demo["Request"](client.base + "/notifications/stream", headers={"Accept": "text/event-stream"})
        self.stream = client.opener.open(request, timeout=60)
        self.events = []
        threading.Thread(target=self.read, daemon=True).start()
        wait_for(lambda: any(name == "ready" for name, _, _ in self.events))

    def read(self):
        name = None
        try:
            for raw in self.stream:
                line = raw.decode().strip()
                if line.startswith("event:"):
                    name = line[6:].strip()
                elif line.startswith("data:"):
                    self.events.append((name, line[5:].strip(), time.time()))
        except (OSError, ValueError, AttributeError):
            pass  # kết nối đóng khi ca kết thúc

    def seen(self, name, data):
        return next((at for event, value, at in self.events if event == name and value == data), None)


class Checks:
    def __init__(self, args):
        self.args = args
        base = f"http://127.0.0.1:{args.port}/api/v1"
        self.mail = Client(f"http://127.0.0.1:{args.mail_port}", csrf_required=False)
        self.sv, self.gv, self.admin = Client(base), Client(base), Client(base)
        for client, name in ((self.sv, "24020052"), (self.gv, "gv01"), (self.admin, "admin01")):
            client.login(name)
        self.student = self.sql("SELECT account_id FROM accounts WHERE username='24020052'")
        self.lines, self.failed = [], []

    def sql(self, query):
        return demo["mysql"](self.args.project, query).strip()

    def log(self, text):
        self.lines.append(text)
        print(text, flush=True)

    def check(self, label, passed, value=""):
        self.log(f"{'ĐẠT' if passed else 'KHÔNG ĐẠT'} | {label} | {value}")
        if not passed:
            self.failed.append(label)

    def compose(self, *command):
        subprocess.run(
            ["docker", "compose", "-p", self.args.project, *command], cwd=ROOT, check=True, capture_output=True
        )

    def messages(self, subject):
        try:
            rows = self.mail.call("GET", "/api/v1/messages?limit=200")["messages"]
        except OSError:  # Mailpit đang tắt hoặc đang khởi động
            return []
        return [row for row in rows if row["Subject"] == subject]

    def announce(self, title):
        return self.admin.call(
            "POST",
            "/notifications",
            {"title": title, "content": "Kiểm thử của Lực", "channel": "BOTH", "targetRoles": ["STUDENT"]},
        )["id"]

    def outbox(self, notification, channel):
        row = self.sql(
            "SELECT status,retry_count,COALESCE(next_retry_at,'-') FROM outbox_events "
            f"WHERE notification_id='{notification}' AND account_id='{self.student}' AND channel='{channel}'"
        )
        status, retries, due = row.split("\t")
        return {"status": status, "retry": int(retries), "next": due}

    def failed_once(self, notification):
        """Chờ email của sinh viên bị gửi lỗi ít nhất một lần."""
        return wait_for(lambda: (row := self.outbox(notification, "EMAIL"))["retry"] >= 1 and row, 60)

    # --- Ba ca được giao ---
    def book(self, delay):
        start = (datetime.now(VIETNAM) + timedelta(minutes=30, seconds=delay)).replace(microsecond=0, tzinfo=None)
        ident = self.sv.call(
            "POST",
            "/appointments",
            {
                "topicId": "topic-report",
                "lecturerId": "gv01",
                "startTime": start.strftime(STAMP),
                "endTime": (start + timedelta(minutes=30)).strftime(STAMP),
                "meetingMode": "OFFLINE",
                "location": "Phòng 302",
                "content": "BG-01",
            },
            expected=201,
        )["id"]
        self.gv.call("POST", f"/appointments/{ident}/confirm")
        due = self.sql(
            f"SELECT scheduled_at FROM scheduled_jobs WHERE target_id='{ident}' AND job_type='APPOINTMENT_REMINDER'"
        )
        expected = start - timedelta(minutes=30)
        self.check(
            f"BG-01 mốc nhắc của lịch hẹn {start:%H:%M:%S}",
            datetime.fromisoformat(due) == expected,
            f"scheduled_at {due}",
        )
        return ident, start, expected.replace(tzinfo=VIETNAM).timestamp()

    def job(self, ident):
        return self.sql(
            f"SELECT status FROM scheduled_jobs WHERE target_id='{ident}' AND job_type='APPOINTMENT_REMINDER'"
        )

    def bg_01(self):
        live = {"SV": Listener(self.sv), "GV": Listener(self.gv)}
        clients = {"SV": self.sv, "GV": self.gv}
        # Hủy trước, vì hai lịch gần nhau sẽ bị chặn trùng giờ nếu lịch đầu còn hiệu lực.
        cancelled, cancelled_start, cancelled_due = self.book(16)
        self.sv.call("POST", f"/appointments/{cancelled}/cancel", {"reason": "Kiểm thử hủy trước giờ nhắc"})
        kept, start, due = self.book(6)

        inbox = lambda who: [row for row in clients[who].call("GET", "/notifications") if row["title"] == REMINDER]
        for who in clients:
            row = wait_for(lambda: inbox(who), 60)[0]
            arrived = wait_for(lambda: live[who].seen("notification", row["notification_id"]), 10)
            self.check(
                f"BG-01 {who} nhận nhắc qua SSE", arrived - due <= 60, f"trễ {arrived - due:.2f} s so với scheduled_at"
            )
        mails = wait_for(lambda: len(rows := self.messages(REMINDER)) >= 2 and rows, 60)
        self.check(
            "BG-01 email trên Mailpit", time.time() - due <= 60, f"đủ {len(mails)} email sau {time.time() - due:.2f} s"
        )
        sent = self.sql(f"SELECT is_reminder_sent FROM appointments WHERE appointment_id='{kept}'")
        self.check(
            "BG-01 trạng thái sau khi nhắc",
            self.job(kept) == "COMPLETED" and sent == "1",
            f"job {self.job(kept)}, is_reminder_sent={sent}",
        )

        time.sleep(max(0, cancelled_due + 6 - time.time()))
        rows = {who: len(inbox(who)) for who in clients}
        mails = self.messages(REMINDER)
        receivers = sorted(address["Address"] for row in mails for address in row["To"])
        self.check(
            "BG-01 hủy trước giờ nhắc",
            self.job(cancelled) == "CANCELLED" and rows == {"SV": 1, "GV": 1} and len(mails) == 2,
            f"job {self.job(cancelled)}; qua mốc 6 s vẫn chỉ có nhắc của lịch {start:%H:%M:%S}, "
            f"không có của lịch {cancelled_start:%H:%M:%S}: thông báo {rows}, email {len(mails)} tới {len(set(receivers))} người",
        )

    def fi_03(self):
        title = "FI-03 " + uuid4().hex[:8]
        live = Listener(self.sv)
        self.compose("stop", "mailpit")
        started = time.time()
        notification = self.announce(title)
        arrived = wait_for(lambda: live.seen("notification", notification), 20)
        self.check(
            "FI-03 SSE khi mailpit dừng",
            arrived - started < 1,
            f"{(arrived - started) * 1000:.0f} ms kể từ lúc gửi yêu cầu",
        )
        time.sleep(max(0, started + 3 - time.time()))
        self.log(
            f"GHI NHẬN | FI-03 outbox sau 3 s | WEB {self.outbox(notification, 'WEB')}, EMAIL {self.outbox(notification, 'EMAIL')}"
        )
        email = self.failed_once(notification)
        web = self.outbox(notification, "WEB")["status"]
        self.check("FI-03 hai kênh độc lập", web == "DELIVERED" and email["next"] != "-", f"WEB {web}, EMAIL {email}")
        self.compose("start", "mailpit")
        restarted = time.time()
        wait_for(lambda: self.outbox(notification, "EMAIL")["status"] == "DELIVERED", 60)
        elapsed = time.time() - restarted
        pending = lambda: self.sql(
            f"SELECT COUNT(*) FROM outbox_events WHERE notification_id='{notification}' AND status<>'DELIVERED'"
        )
        wait_for(lambda: pending() == "0", 60)
        mails = self.messages(title)
        total = self.sql(f"SELECT COUNT(*) FROM notification_recipients WHERE notification_id='{notification}'")
        self.check(
            "FI-03 gửi bù khi mailpit bật lại",
            len(mails) == int(total),
            f"DELIVERED sau {elapsed:.1f} s; {len(mails)} email trên {total} người nhận",
        )

        # Ngoài đề bài: xem điều gì xảy ra khi SMTP dừng lâu hơn năm lần thử.
        self.compose("stop", "mailpit")
        title = "FI-03 lâu " + uuid4().hex[:8]
        started = time.time()
        notification = self.announce(title)
        wait_for(lambda: self.outbox(notification, "EMAIL")["status"] == "FAILED", 150)
        gave_up = time.time() - started
        self.compose("start", "mailpit")
        time.sleep(10)
        self.log(
            f"GHI NHẬN | FI-03 SMTP dừng lâu | email chuyển FAILED sau {gave_up:.0f} s; 10 s sau khi bật lại mailpit: "
            f"{self.outbox(notification, 'EMAIL')['status']}, {len(self.messages(title))} email"
        )

    def rcv_02(self):
        # Nhánh 1: lease quá hạn. Bảng không có cột lease_until, mã nguồn lưu hạn lease ở next_retry_at.
        title = "RCV-02 lease " + uuid4().hex[:8]
        self.compose("stop", "mailpit")
        notification = self.announce(title)
        self.failed_once(notification)
        where = f"WHERE notification_id='{notification}' AND account_id='{self.student}' AND channel='EMAIL'"
        for _ in range(5):  # worker có thể đang xử lý đúng lúc ghi, nên kiểm lại sau 2 giây
            self.sql(f"UPDATE outbox_events SET status='IN_PROGRESS',next_retry_at=NOW(3)+INTERVAL 10 MINUTE {where}")
            time.sleep(2)
            if self.outbox(notification, "EMAIL")["status"] == "IN_PROGRESS":
                break
        self.compose("start", "mailpit")
        time.sleep(4)
        held = self.outbox(notification, "EMAIL")["status"]
        self.check("RCV-02 lease còn hạn không bị lấy lại", held == "IN_PROGRESS", held)
        self.sql(f"UPDATE outbox_events SET next_retry_at=NOW(3)-INTERVAL 11 MINUTE {where}")
        expired = time.time()
        wait_for(lambda: self.outbox(notification, "EMAIL")["status"] == "DELIVERED", 60)
        elapsed = time.time() - expired
        address = self.sql(f"SELECT email FROM accounts WHERE account_id='{self.student}'")
        mine = [row for row in self.messages(title) if any(to["Address"] == address for to in row["To"])]
        self.check(
            "RCV-02 lease quá hạn được gửi bù", len(mine) == 1, f"DELIVERED sau {elapsed:.1f} s, {len(mine)} email"
        )

        # Nhánh 2: thu hồi khi email đang kẹt. Worker kiểm tra thu hồi trước khi gọi SMTP, nên thử cả hai cách
        # bật lại mailpit: sau khi lần gửi dở đã kết thúc, và ngay sau khi thu hồi.
        for label, pause in (("bật mailpit 15 s sau khi thu hồi", 15), ("bật mailpit ngay sau khi thu hồi", 0)):
            trials = [self.revoke_while_stuck(pause) for _ in range(3)]
            self.check(
                f"RCV-02 thu hồi khi email đang kẹt, {label}",
                all(t["outbox"] == "CANCELLED" and t["email"] == 0 and not t["shown"] for t in trials),
                "; ".join(
                    f"lần {i}: outbox {t['outbox']}, {t['email']} email, {t['sending']} thư IN_PROGRESS lúc thu hồi, "
                    f"còn trong hộp thư: {'có' if t['shown'] else 'không'}"
                    for i, t in enumerate(trials, 1)
                ),
            )
        # Ép đúng thời điểm: thu hồi khi worker đã đọc thông báo và đang gọi SMTP.
        races = [t for t in (self.revoke_while_stuck(0, wait_sending=True) for _ in range(4)) if t["sending"] != "0"]
        leaked = sum(t["email"] for t in races)
        # Không bắt được lần nào thì chưa kết luận, không phải không đạt.
        report = self.check if races else lambda label, _, value: self.log(f"CHƯA KẾT LUẬN | {label} | {value}")
        report(
            "RCV-02 thu hồi đúng lúc worker đang gửi dở",
            leaked == 0,
            f"{len(races)}/4 lần bắt được thư IN_PROGRESS; số email vẫn tới Mailpit từng lần: {[t['email'] for t in races]}; "
            f"outbox: {[t['outbox'] for t in races]}",
        )
        # Lệnh thu hồi đã hủy outbox ngay. Đặt lại PENDING để đi đúng nhánh findActiveDeliveryTarget == null của worker.
        title, notification = trials[-1]["title"], trials[-1]["id"]
        before = len(self.messages(title))
        self.sql(
            "UPDATE outbox_events SET status='PENDING',next_retry_at=NULL "
            f"WHERE notification_id='{notification}' AND account_id='{self.student}' AND channel='EMAIL'"
        )
        wait_for(lambda: self.outbox(notification, "EMAIL")["status"] == "CANCELLED", 30)
        self.check(
            "RCV-02 worker tự hủy thư đã thu hồi",
            len(self.messages(title)) == before,
            f"outbox CANCELLED, thêm {len(self.messages(title)) - before} email",
        )

    def revoke_while_stuck(self, pause, wait_sending=False):
        title = "RCV-02 thu hồi " + uuid4().hex[:8]
        live = Listener(self.sv)
        self.compose("stop", "mailpit")
        notification = self.announce(title)
        self.failed_once(notification)
        where = f"WHERE notification_id='{notification}' AND channel='EMAIL'"
        count = lambda: self.sql(f"SELECT COUNT(*) FROM outbox_events {where} AND status='IN_PROGRESS'")
        sending = count()
        deadline = time.time() + 15
        while wait_sending and sending == "0" and time.time() < deadline:
            sending = count()
        self.admin.call("POST", f"/notifications/{notification}/revoke")
        wait_for(lambda: live.seen("revoked", notification), 10)
        time.sleep(pause)
        self.compose("start", "mailpit")
        wait_for(self.mail_up, 30)
        time.sleep(8)
        return {
            "title": title,
            "id": notification,
            "sending": sending,
            "email": len(self.messages(title)),
            "outbox": self.sql(f"SELECT GROUP_CONCAT(DISTINCT status) FROM outbox_events {where}"),
            "shown": any(row["notification_id"] == notification for row in self.sv.call("GET", "/notifications")),
        }

    def mail_up(self):
        try:
            self.mail.call("GET", "/api/v1/messages")
            return True
        except OSError:
            return False

    def run(self):
        for name in ("bg_01", "fi_03", "rcv_02"):
            try:
                getattr(self, name)()
            except Exception as error:  # một ca hỏng không làm mất kết quả các ca khác
                self.check(name.upper().replace("_", "-") + " chạy trọn ca", False, f"{type(error).__name__}: {error}")
            finally:
                self.compose("start", "mailpit")
        out = Path(self.args.out)
        out.mkdir(parents=True, exist_ok=True)
        (out / "nfr.txt").write_text("\n".join(self.lines) + "\n", encoding="utf-8")
        return 1 if self.failed else 0


if __name__ == "__main__":
    sys.stdout.reconfigure(encoding="utf-8")
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("--project", default="nckh-qa-luc")
    parser.add_argument("--port", default="8182")
    parser.add_argument("--mail-port", default="8122")
    parser.add_argument("--out", default=str(ROOT / "target" / "luc"))
    sys.exit(Checks(parser.parse_args()).run())
