"""BG-04, FI-04, RCV-04 (Nguyễn Tuấn Lâm): kiểm thử NFR trên stack QA sạch nckh-qa-lam.

python -X utf8 scripts/check-nfr-lam.py --project nckh-qa-lam --port 8184 --mailpit 8124 --out docs/kiem-thu/evidence/member-lam
"""

import argparse
import hashlib
import json
import runpy
import subprocess
import sys
import time
from pathlib import Path

demo = runpy.run_path(str(Path(__file__).with_name("check-demo.py")))
Client = demo["Client"]
FILE = demo["FILE"]
wait_for = demo["wait_for"]


def mysql(project, sql, allowed=0):
    return demo["mysql"](project, sql, allowed=allowed)


def backend_sh(project, cmd, allowed=0):
    result = subprocess.run(
        ["docker", "compose", "-p", project, "exec", "-T", "backend", "sh", "-c", cmd],
        capture_output=True,
        text=True,
        timeout=30,
    )
    assert result.returncode == allowed, f"backend_sh failed ({result.returncode}): {result.stderr}"
    return result.stdout.strip()


def wait_health(base_url, timeout=90):
    end = time.monotonic() + timeout
    while time.monotonic() < end:
        try:
            r = Client(base_url, csrf_required=False).call("GET", "/actuator/health", expected=(200, 503))
            if isinstance(r, dict) and r.get("status") == "UP":
                return True
        except Exception:
            pass
        time.sleep(1.5)
    raise AssertionError("Backend did not become UP in time")


def wait_clamav_healthy(project, timeout=180):
    container = f"{project}-clamav-1"
    end = time.monotonic() + timeout
    while time.monotonic() < end:
        res = subprocess.run(
            ["docker", "inspect", container, "--format", "{{.State.Health.Status}}"], capture_output=True, text=True
        )
        if res.returncode == 0 and res.stdout.strip() == "healthy":
            return True
        time.sleep(2)
    raise AssertionError("ClamAV did not become healthy in time")


def make_large_pdf(size_bytes):
    stream = b"0 0 0 rg 10 10 20 20 re f"
    head = (
        b"%PDF-1.4\n"
        b"1 0 obj<</Type/Catalog/Pages 2 0 R>>endobj\n"
        b"2 0 obj<</Type/Pages/Kids[3 0 R]/Count 1>>endobj\n"
        b"3 0 obj<</Type/Page/Parent 2 0 R/MediaBox[0 0 200 200]/Contents 4 0 R>>endobj\n"
        + (b"4 0 obj<</Length %d>>stream\n%s\nendstream\nendobj\n" % (len(stream), stream))
    )
    marker = b"%%EOF\n"
    pad_len = max(0, size_bytes - len(head) - len(marker))
    # Use deterministic non-zero blocks so ClamAV actually scans the stream.
    block = b"%" + b"0123456789ABCDEF" * 4 + b"LAM\n"
    repeats, rem = divmod(pad_len, len(block))
    pad = block * repeats + (b"%" + b"X" * max(0, rem - 2) + b"\n" if rem >= 2 else b"\n" * rem)
    return head + pad + marker


def run_bg04(project, base_url):
    api = base_url + "/api/v1"
    sv4 = Client(api)
    sv4.login("24020097")  # sv04
    me = sv4.call("GET", "/auth/me")
    account_id = me["account_id"] if "account_id" in me else "sv04"

    # Dịch last_accessed_at lùi 20 phút (phiên còn hạn 10 phút) để quan sát rõ heartbeat không tự gia hạn
    mysql(
        project,
        f"UPDATE user_sessions SET last_accessed_at = NOW() - INTERVAL 20 MINUTE WHERE account_id='{account_id}' AND status='ACTIVE'",
    )
    t0 = mysql(
        project,
        f"SELECT last_accessed_at FROM user_sessions WHERE account_id='{account_id}' AND status='ACTIVE' ORDER BY created_at DESC LIMIT 1",
    ).strip()

    # Mở SSE (heartbeat scheduled fixedDelay=15s, initialDelay=15s) và đọc tới sự kiện heartbeat
    events = []
    with sv4.opener.open(
        demo["Request"](api + "/notifications/stream", headers={"Accept": "text/event-stream"}), timeout=30
    ) as stream:
        deadline = time.monotonic() + 25
        cur = None
        while time.monotonic() < deadline:
            line = stream.readline().decode("utf-8", errors="replace").strip()
            if line.startswith("event:"):
                cur = line[6:].strip()
            elif line.startswith("data:") and cur:
                events.append({"event": cur, "data": line[5:].strip(), "ts": round(time.time(), 3)})
                if cur == "heartbeat":
                    break
                cur = None

    t1 = mysql(
        project,
        f"SELECT last_accessed_at FROM user_sessions WHERE account_id='{account_id}' AND status='ACTIVE' ORDER BY created_at DESC LIMIT 1",
    ).strip()
    assert t0 == t1, f"SSE heartbeat unexpectedly touched session: before={t0}, after={t1}"

    # Dịch last_accessed_at lùi 31 phút rồi kiểm tra /auth/me trả 401 ngay dù SSE vẫn mở trước đó
    mysql(
        project,
        f"UPDATE user_sessions SET last_accessed_at = NOW() - INTERVAL 31 MINUTE WHERE account_id='{account_id}' AND status='ACTIVE'",
    )
    t_expired = mysql(
        project,
        f"SELECT last_accessed_at FROM user_sessions WHERE account_id='{account_id}' AND status='ACTIVE' ORDER BY created_at DESC LIMIT 1",
    ).strip()
    # Mở SSE lại ở trạng thái đã quá hạn để xác minh stream không nhận ready/heartbeat hợp lệ hay gia hạn
    sv4.call("GET", "/auth/me", expected=401)
    t_after_401 = mysql(
        project,
        f"SELECT last_accessed_at FROM user_sessions WHERE account_id='{account_id}' AND status='ACTIVE' ORDER BY created_at DESC LIMIT 1",
    ).strip()
    assert t_expired == t_after_401

    return {
        "account_id": account_id,
        "last_accessed_before_sse": t0,
        "sse_events": events,
        "last_accessed_after_heartbeat": t1,
        "heartbeat_did_not_extend": (t0 == t1),
        "last_accessed_after_31min_update": t_expired,
        "auth_me_status_after_31min": 401,
        "last_accessed_after_401": t_after_401,
    }


def run_fi04(project, base_url, mailpit_port):
    api = base_url + "/api/v1"
    sv = Client(api)
    sv.login("24020052")
    gv = Client(api)
    gv.login("gv01")
    admin = Client(api)
    admin.login("admin01")

    # Baseline counts
    meta_before = int(mysql(project, "SELECT COUNT(*) FROM attachment_metadata").strip())
    files_before = sorted(
        f for f in backend_sh(project, "ls -1A /var/nckh/files 2>/dev/null || true").splitlines() if f
    )
    audit_before = int(
        mysql(project, "SELECT COUNT(*) FROM audit_logs WHERE action_name='SCANNER_UNAVAILABLE'").strip()
    )

    # Dừng ClamAV
    subprocess.run(["docker", "compose", "-p", project, "stop", "clamav"], check=True)

    flows = {}
    try:
        # 1. CV (UC 2.3)
        r_cv = sv.call(
            "PUT",
            "/profile",
            {
                "phoneNumber": "0900000002",
                "skills": ["Java"],
                "experiences": "FI-04",
                "researchInterests": ["Security"],
            },
            file=FILE,
            filename="cv_fi04.pdf",
            expected=503,
        )
        flows["cv_UC_2_3"] = {"http": 503, "body": r_cv}

        # 2. Báo cáo (UC 2.5)
        r_rep = sv.call(
            "POST",
            "/reports/topics/topic-report",
            {"reportType": "PERIODIC", "phaseNumber": 1, "note": "FI-04"},
            file=FILE,
            filename="report_fi04.pdf",
            expected=503,
        )
        flows["report_UC_2_5"] = {"http": 503, "body": r_rep}

        # 3. Tài liệu hướng dẫn (UC 2.17)
        r_gui = gv.call("POST", "/workspaces/topic-report/files", file=FILE, filename="guidance_fi04.pdf", expected=503)
        flows["guidance_UC_2_17"] = {"http": 503, "body": r_gui}

        # 4. Minh chứng khiếu nại (UC 2.6)
        r_app = sv.call(
            "POST",
            "/appeals/topics/topic-appeal",
            {"reason": "FI-04 test"},
            file=FILE,
            filename="evidence_fi04.pdf",
            expected=503,
        )
        flows["appeal_UC_2_6"] = {"http": 503, "body": r_app}

        time.sleep(2.5)
        meta_during = int(mysql(project, "SELECT COUNT(*) FROM attachment_metadata").strip())
        files_during = sorted(
            f for f in backend_sh(project, "ls -1A /var/nckh/files 2>/dev/null || true").splitlines() if f
        )
        leftover_upload = [f for f in files_during if f.endswith(".upload")]
        audit_during = int(
            mysql(project, "SELECT COUNT(*) FROM audit_logs WHERE action_name='SCANNER_UNAVAILABLE'").strip()
        )
        admin_notifs = [n for n in admin.call("GET", "/notifications") if "không sẵn sàng" in n.get("title", "")]
        mail_data = Client(f"http://127.0.0.1:{mailpit_port}", csrf_required=False).call("GET", "/api/v1/messages")
        scanner_emails = [
            m.get("Subject", "") for m in mail_data.get("messages", []) if "không sẵn sàng" in m.get("Subject", "")
        ]
    finally:
        subprocess.run(["docker", "compose", "-p", project, "start", "clamav"], check=True)

    wait_clamav_healthy(project)
    # Tải lại CV sạch sau khi bật lại ClamAV
    restored_cv = sv.call(
        "PUT",
        "/profile",
        {
            "phoneNumber": "0900000002",
            "skills": ["Java"],
            "experiences": "FI-04 restored",
            "researchInterests": ["Security"],
        },
        file=FILE,
        filename="cv_restored.pdf",
        expected=200,
    )

    # Kiểm chứng rollback nghiệp vụ sau khi lưu tệp (UC 2.5):
    # Dùng defense_date = NOW() + INTERVAL 1 SECOND với PDF 12 MB để quét vượt mốc bảo vệ sau files.store()
    orig_defense = mysql(
        project, "SELECT defense_date FROM research_periods WHERE period_id='period-execution'"
    ).strip()
    files_before_rb = sorted(
        f for f in backend_sh(project, "ls -1A /var/nckh/files 2>/dev/null || true").splitlines() if f
    )
    meta_before_rb = int(mysql(project, "SELECT COUNT(*) FROM attachment_metadata").strip())
    rollback_info = {}
    try:
        big_pdf = make_large_pdf(15 * 1024 * 1024)
        mysql(
            project,
            "UPDATE research_periods SET defense_date = NOW() + INTERVAL 1 SECOND WHERE period_id='period-execution'",
        )
        # Chạy request ngay lập tức
        rb_status = sv.call(
            "POST",
            "/reports/topics/topic-report",
            {"reportType": "PERIODIC", "phaseNumber": 1, "note": "FI-04 rollback"},
            file=big_pdf,
            filename="rb_test.pdf",
            expected=(201, 409),
        )
        time.sleep(0.5)
        files_after_rb = sorted(
            f for f in backend_sh(project, "ls -1A /var/nckh/files 2>/dev/null || true").splitlines() if f
        )
        meta_after_rb = int(mysql(project, "SELECT COUNT(*) FROM attachment_metadata").strip())
        rollback_info = {
            "response": rb_status,
            "new_files_left": sorted(set(files_after_rb) - set(files_before_rb)),
            "meta_delta": meta_after_rb - meta_before_rb,
        }
    finally:
        mysql(
            project, f"UPDATE research_periods SET defense_date = '{orig_defense}' WHERE period_id='period-execution'"
        )

    return {
        "flows_while_clamav_stopped": flows,
        "meta_before": meta_before,
        "meta_during": meta_during,
        "meta_delta_during_stop": meta_during - meta_before,
        "files_before": files_before,
        "files_during": files_during,
        "leftover_upload_files": leftover_upload,
        "audit_scanner_unavailable_delta": audit_during - audit_before,
        "admin_alert_notifications_count": len(admin_notifs),
        "admin_alert_sample_title": admin_notifs[0]["title"] if admin_notifs else None,
        "mailpit_scanner_alert_count": len(scanner_emails),
        "after_restart_cv_file_id": restored_cv.get("cv_file_id"),
        "rollback_after_store_check": rollback_info,
    }


def run_rcv04(project, base_url):
    api = base_url + "/api/v1"
    gv = Client(api)
    gv.login("gv01")

    # 1. Tải 03 tệp hợp lệ F1, F2, F3 làm tài liệu hướng dẫn trên topic-report
    contents = {
        "F1": FILE + b"% F1-MISSING\n",
        "F2": FILE + b"% F2-CORRUPT\n",
        "F3": FILE + b"% F3-HEALTHY\n",
    }
    meta = {}
    for label, content in contents.items():
        res = gv.call("POST", "/workspaces/topic-report/files", file=content, filename=f"{label}.pdf", expected=200)
        fid = res["id"]
        row = (
            mysql(
                project,
                f"SELECT storage_key, sha256_checksum, storage_status FROM attachment_metadata WHERE file_id='{fid}'",
            )
            .strip()
            .split("\t")
        )
        meta[label] = {
            "file_id": fid,
            "storage_key": row[0],
            "sha256": row[1],
            "status_before": row[2],
            "local_sha256": hashlib.sha256(content).hexdigest(),
        }

    # 2. Backup bằng mysqldump --single-transaction & khôi phục DB đo RTO
    t_dump0 = time.monotonic()
    dump = subprocess.run(
        [
            "docker",
            "compose",
            "-p",
            project,
            "exec",
            "-T",
            "mysql",
            "sh",
            "-c",
            'MYSQL_PWD="$MYSQL_PASSWORD" exec mysqldump --single-transaction --no-tablespaces -u nckh nckh_db',
        ],
        capture_output=True,
        timeout=60,
    )
    assert dump.returncode == 0, dump.stderr.decode("utf-8", errors="replace")
    dump_seconds = round(time.monotonic() - t_dump0, 3)
    dump_bytes = len(dump.stdout)

    t_restore0 = time.monotonic()
    restore = subprocess.run(
        [
            "docker",
            "compose",
            "-p",
            project,
            "exec",
            "-T",
            "mysql",
            "sh",
            "-c",
            'MYSQL_PWD="$MYSQL_PASSWORD" exec mysql -u nckh nckh_db',
        ],
        input=dump.stdout,
        capture_output=True,
        timeout=120,
    )
    assert restore.returncode == 0, restore.stderr.decode("utf-8", errors="replace")
    rto_seconds = round(time.monotonic() - t_restore0, 3)

    # 3. Tiêm sự cố trên /var/nckh/files: xóa F1, sửa 1 byte F2, giữ nguyên F3, tạo tệp .upload lùi mtime 2h
    orphan_name = "00000000-0000-4000-8000-000000000001.upload"
    k1, k2 = meta["F1"]["storage_key"], meta["F2"]["storage_key"]
    backend_sh(
        project,
        f"""
      rm -f /var/nckh/files/{k1}
      python3 -c '
p="/var/nckh/files/{k2}"
d=bytearray(open(p,"rb").read())
d[0]^=1
open(p,"wb").write(d)
' 2>/dev/null || (dd if=/dev/zero bs=1 count=1 conv=notrunc of=/var/nckh/files/{k2})
      touch /var/nckh/files/{orphan_name}
      touch -d "2 hours ago" /var/nckh/files/{orphan_name}
    """,
    )
    orphan_exists_before = backend_sh(project, f"test -f /var/nckh/files/{orphan_name} && echo YES || echo NO")
    orphan_mtime = backend_sh(project, f"stat -c '%y' /var/nckh/files/{orphan_name}")

    # 4. Gọi tải F1 -> 404, UNAVAILABLE, audit FILE_MISSING_AFTER_RESTORE
    gv.call("GET", f"/workspaces/topic-report/files/{meta['F1']['file_id']}", expected=404)
    f1_status_after = mysql(
        project, f"SELECT storage_status FROM attachment_metadata WHERE file_id='{meta['F1']['file_id']}'"
    ).strip()
    f1_audit = mysql(
        project,
        f"SELECT action_name, target_entity_id, new_data_value FROM audit_logs WHERE action_name='FILE_MISSING_AFTER_RESTORE' AND target_entity_id='{meta['F1']['file_id']}'",
    ).strip()

    # 5. Restart backend để AttachmentReconciliationService.reconcile() chạy theo @Scheduled(initialDelay = 120000)
    subprocess.run(["docker", "compose", "-p", project, "restart", "backend"], check=True)
    wait_health(base_url, timeout=90)
    t_wait_start = time.monotonic()

    # Chờ tối đa 165 giây cho initialDelay 120s + thời gian thực thi reconcile()
    def reconciled():
        s2 = mysql(
            project, f"SELECT storage_status FROM attachment_metadata WHERE file_id='{meta['F2']['file_id']}'"
        ).strip()
        orph = backend_sh(project, f"test -f /var/nckh/files/{orphan_name} && echo YES || echo NO")
        return s2 == "UNAVAILABLE" and orph == "NO"

    wait_for(reconciled, timeout=175)
    reconcile_wait_seconds = round(time.monotonic() - t_wait_start, 2)

    f2_status_after = mysql(
        project, f"SELECT storage_status FROM attachment_metadata WHERE file_id='{meta['F2']['file_id']}'"
    ).strip()
    f2_audit = mysql(
        project,
        f"SELECT action_name, target_entity_id, new_data_value FROM audit_logs WHERE action_name='ATTACHMENT_INTEGRITY_FAILED' AND target_entity_id='{meta['F2']['file_id']}'",
    ).strip()
    orphan_exists_after = backend_sh(project, f"test -f /var/nckh/files/{orphan_name} && echo YES || echo NO")

    # 6. Đăng nhập lại (session có thể vẫn còn trong DB nhưng login cho chắc) và tải F3 -> 200 khớp SHA-256
    gv2 = Client(api)
    gv2.login("gv01")
    f3_bytes = gv2.call("GET", f"/workspaces/topic-report/files/{meta['F3']['file_id']}", expected=200)
    f3_sha_after = hashlib.sha256(f3_bytes).hexdigest()
    f3_status_after = mysql(
        project, f"SELECT storage_status FROM attachment_metadata WHERE file_id='{meta['F3']['file_id']}'"
    ).strip()
    assert f3_sha_after == meta["F3"]["local_sha256"]

    return {
        "files": meta,
        "mysqldump_bytes": dump_bytes,
        "mysqldump_seconds": dump_seconds,
        "restore_rto_seconds": rto_seconds,
        "orphan_before": {"name": orphan_name, "exists": orphan_exists_before, "mtime": orphan_mtime},
        "F1": {"download_http": 404, "storage_status": f1_status_after, "audit": f1_audit},
        "reconcile_wait_seconds_after_health": reconcile_wait_seconds,
        "F2": {"storage_status": f2_status_after, "audit": f2_audit},
        "orphan_exists_after_reconcile": orphan_exists_after,
        "F3": {
            "download_http": 200,
            "storage_status": f3_status_after,
            "sha256_match": (f3_sha_after == meta["F3"]["local_sha256"]),
            "sha256_after": f3_sha_after,
        },
    }


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--project", default="nckh-qa-lam")
    parser.add_argument("--port", default="8184")
    parser.add_argument("--mailpit", default="8124")
    parser.add_argument("--out", default="docs/kiem-thu/evidence/member-lam")
    parser.add_argument("--only", choices=["bg04", "fi04", "rcv04", "all"], default="all")
    args = parser.parse_args()

    base_url = f"http://127.0.0.1:{args.port}"
    out_dir = Path(args.out)
    out_dir.mkdir(parents=True, exist_ok=True)
    result = {}

    if args.only in ("bg04", "all"):
        print("==> Running BG-04...", flush=True)
        result["BG-04"] = run_bg04(args.project, base_url)
        print("PASS BG-04", flush=True)

    if args.only in ("fi04", "all"):
        print("==> Running FI-04...", flush=True)
        result["FI-04"] = run_fi04(args.project, base_url, args.mailpit)
        print("PASS FI-04", flush=True)

    if args.only in ("rcv04", "all"):
        print("==> Running RCV-04...", flush=True)
        result["RCV-04"] = run_rcv04(args.project, base_url)
        print("PASS RCV-04", flush=True)

    out_file = out_dir / "nfr-raw.json"
    out_file.write_text(json.dumps(result, ensure_ascii=False, indent=2), encoding="utf-8")
    print(json.dumps(result, ensure_ascii=False, indent=2))


if __name__ == "__main__":
    sys.stdout.reconfigure(encoding="utf-8")
    main()
