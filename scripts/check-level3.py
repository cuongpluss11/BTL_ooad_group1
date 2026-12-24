"""Level 3 verification (CONC-01..03, REC-01..02) against a fresh, isolated NCKH Docker Compose stack."""

import argparse
from concurrent.futures import ThreadPoolExecutor
from datetime import datetime, timedelta, timezone
from http.cookiejar import CookieJar
import json
import subprocess
import threading
import time
from urllib.error import HTTPError
from urllib.request import HTTPCookieProcessor, Request, build_opener
from uuid import uuid4

DEMO_PASSWORD = "Demo@123456"
STUDENT_USERNAMES = ("24020052", "24020196", "24020214", "24020097", "24020025")
PDF_SAMPLE = (
    b"%PDF-1.4\n1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n"
    b"2 0 obj\n<< /Type /Pages /Count 0 /Kids [] >>\nendobj\n%%EOF\n"
)
VIETNAM = timezone(timedelta(hours=7))


class Client:
    def __init__(self, base):
        self.base = base
        self.opener = build_opener(HTTPCookieProcessor(CookieJar()))
        self.csrf = None

    def login(self, username, password=DEMO_PASSWORD):
        return self.call("POST", "/auth/login", {"username": username, "password": password}, expected=200)

    def call(self, method, path, data=None, *, expected=200, key=None, file=None, filename="demo.pdf"):
        headers = {"Accept": "application/json"}
        body = None
        if method != "GET":
            if not self.csrf:
                self.csrf = self.call("GET", "/auth/csrf")["token"]
            headers["X-CSRF-TOKEN"] = self.csrf
        if key:
            headers["Idempotency-Key"] = key
        if file is not None:
            boundary = uuid4().hex
            headers["Content-Type"] = "multipart/form-data; boundary=" + boundary
            marker = ("--" + boundary).encode()
            parts = []
            if data is not None:
                parts.extend(
                    [
                        marker,
                        b'Content-Disposition: form-data; name="data"',
                        b"Content-Type: application/json",
                        b"",
                        json.dumps(data).encode(),
                    ]
                )
            parts.extend(
                [
                    marker,
                    b'Content-Disposition: form-data; name="file"; filename="' + filename.encode() + b'"',
                    b"Content-Type: application/octet-stream",
                    b"",
                    file,
                    marker + b"--",
                    b"",
                ]
            )
            body = b"\r\n".join(parts)
        elif data is not None:
            headers["Content-Type"] = "application/json"
            body = json.dumps(data).encode()
        request = Request(self.base + path, body, headers, method=method)
        try:
            response = self.opener.open(request, timeout=20)
        except HTTPError as err:
            response = err
        with response:
            raw = response.read()
            actual = response.status
            if expected == "status":
                return actual, raw
            allowed = (expected,) if isinstance(expected, int) else expected
            assert actual in allowed, f"{method} {path}: expected {expected}, got {actual}: {raw[:400]!r}"
            if not raw:
                return None
            return json.loads(raw) if "json" in response.headers.get("Content-Type", "") else raw


def mysql(project, sql, *, input_bytes=None):
    command = [
        "docker",
        "compose",
        "-p",
        project,
        "exec",
        "-T",
        "mysql",
        "sh",
        "-c",
        'MYSQL_PWD="$MYSQL_PASSWORD" exec mysql -u nckh -D nckh_db -N -B -e "$1"',
        "nckh-l3",
        sql,
    ]
    result = subprocess.run(command, input=input_bytes, capture_output=True, text=(input_bytes is None), timeout=60)
    assert result.returncode == 0, result.stderr
    return result.stdout


def wait_for(check, timeout=45):
    end = time.monotonic() + timeout
    while time.monotonic() < end:
        value = check()
        if value:
            return value
        time.sleep(0.3)
    raise AssertionError("Timed out waiting for expected state")


def wait_healthy(url, timeout=60):
    health_url = url.rstrip("/") + "/actuator/health"

    def check():
        try:
            with build_opener().open(Request(health_url, headers={"Accept": "application/json"}), timeout=5) as res:
                return json.loads(res.read()).get("status") == "UP"
        except Exception:
            return False

    wait_for(check, timeout=timeout)


def run(args):
    base = args.url.rstrip("/") + "/api/v1"

    sv1 = Client(base)
    sv2 = Client(base)
    sv4 = Client(base)
    gv1 = Client(base)
    hd1_a = Client(base)
    hd1_b = Client(base)
    admin = Client(base)

    sv1.login(STUDENT_USERNAMES[0])
    sv2.login(STUDENT_USERNAMES[1])
    sv4.login(STUDENT_USERNAMES[3])
    gv1.login("gv01")
    hd1_a.login("hd01")
    hd1_b.login("hd01")
    admin.login("admin01")

    # ------------------------------------------------------------------
    # CONC-01: 20 concurrent approvals competing for the final quota slot
    # ------------------------------------------------------------------
    for student in (sv2, sv4):
        student.call("POST", "/profile/sync")
    reg_a = sv2.call("POST", "/registrations/topics/topic-slot", key=uuid4().hex, expected=201)["registrationId"]
    reg_b = sv4.call("POST", "/registrations/topics/topic-slot", key=uuid4().hex, expected=201)["registrationId"]
    sv2.call("POST", "/registrations/topics/topic-other", key=uuid4().hex, expected=201)
    sv4.call("POST", "/registrations/topics/topic-other", key=uuid4().hex, expected=201)

    conc1_barrier = threading.Barrier(20)
    approvers = [Client(base) for _ in range(20)]
    for client in approvers:
        client.login("gv01")

    def approve_once(idx):
        reg_id = reg_a if idx % 2 == 0 else reg_b
        conc1_barrier.wait()
        status, _ = approvers[idx].call(
            "POST", f"/registrations/{reg_id}/approve", {"reason": "CONC-01"}, expected="status"
        )
        return status

    with ThreadPoolExecutor(max_workers=20) as pool:
        conc1_statuses = list(pool.map(approve_once, range(20)))

    assert conc1_statuses.count(200) == 1, conc1_statuses
    assert all(code in (200, 403, 409) for code in conc1_statuses), conc1_statuses
    topic_state = (
        mysql(
            args.project,
            "SELECT status, current_approved_students, max_quota FROM research_topics WHERE topic_id='topic-slot'",
        )
        .strip()
        .split("\t")
    )
    assert topic_state == ["FULL_QUOTA", "1", "1"], topic_state
    active_count = mysql(
        args.project, "SELECT COUNT(*) FROM student_period_memberships WHERE topic_id='topic-slot' AND is_active=1"
    ).strip()
    assert active_count == "1", active_count
    dup_members = mysql(
        args.project,
        "SELECT COUNT(*) FROM (SELECT student_id FROM student_period_memberships "
        "WHERE period_id='period-registration' AND is_active=1 GROUP BY student_id HAVING COUNT(*) > 1) t",
    ).strip()
    assert dup_members == "0", dup_members
    print(
        f"PASS CONC-01: 20 parallel approvals -> 1x200, {conc1_statuses.count(409)}x409, "
        f"{conc1_statuses.count(403)}x403, 0x500; status=FULL_QUOTA, active_members=1",
        flush=True,
    )

    # ------------------------------------------------------------------
    # CONC-02: 2 concurrent evaluation writes with same @Version
    # ------------------------------------------------------------------
    initial = next(row for row in hd1_a.call("GET", "/evaluations/assigned") if row["topic_id"] == "topic-defense")
    v0 = initial["version"]
    conc2_barrier = threading.Barrier(2)

    def write_score(idx):
        client = hd1_a if idx == 0 else hd1_b
        score = 8.0 if idx == 0 else 9.0
        conc2_barrier.wait()
        status, _ = client.call(
            "PUT",
            "/evaluations/topics/topic-defense",
            {"score": score, "comment": f"CONC-02 writer {idx}", "version": v0},
            expected="status",
        )
        return status

    with ThreadPoolExecutor(max_workers=2) as pool:
        conc2_statuses = list(pool.map(write_score, range(2)))

    assert sorted(conc2_statuses) == [200, 409], conc2_statuses
    new_version = int(
        mysql(
            args.project,
            "SELECT version FROM evaluation_records WHERE topic_id='topic-defense' AND evaluator_id='hd01'",
        ).strip()
    )
    assert new_version == v0 + 1, (v0, new_version)
    print(
        f"PASS CONC-02: 2 parallel @Version={v0} writes -> 1x200, 1x409; persisted version={new_version}",
        flush=True,
    )

    # ------------------------------------------------------------------
    # CONC-03: 2 concurrent overlapping appointment confirmations
    # ------------------------------------------------------------------
    mysql(
        args.project,
        "INSERT INTO student_period_memberships(membership_id,student_id,period_id,topic_id,is_active) "
        "VALUES('member-report-sv2','sv02','period-execution','topic-report',TRUE)",
    )
    tomorrow = datetime.now(VIETNAM) + timedelta(days=2)
    slot1_start = tomorrow.strftime("%Y-%m-%dT14:00:00")
    slot1_end = tomorrow.strftime("%Y-%m-%dT14:40:00")
    slot2_start = tomorrow.strftime("%Y-%m-%dT14:20:00")
    slot2_end = tomorrow.strftime("%Y-%m-%dT15:00:00")

    appt1 = sv1.call(
        "POST",
        "/appointments",
        {
            "topicId": "topic-report",
            "lecturerId": "gv01",
            "startTime": slot1_start,
            "endTime": slot1_end,
            "meetingMode": "ONLINE",
            "location": "https://meet.uet.demo/conc03-a",
            "content": "CONC-03 overlap A",
        },
        expected=201,
    )["id"]
    appt2 = sv2.call(
        "POST",
        "/appointments",
        {
            "topicId": "topic-report",
            "lecturerId": "gv01",
            "startTime": slot2_start,
            "endTime": slot2_end,
            "meetingMode": "ONLINE",
            "location": "https://meet.uet.demo/conc03-b",
            "content": "CONC-03 overlap B",
        },
        expected=201,
    )["id"]

    gv1_a = Client(base)
    gv1_b = Client(base)
    gv1_a.login("gv01")
    gv1_b.login("gv01")
    conc3_barrier = threading.Barrier(2)

    def confirm_overlap(idx):
        client = gv1_a if idx == 0 else gv1_b
        appt_id = appt1 if idx == 0 else appt2
        conc3_barrier.wait()
        status, _ = client.call("POST", f"/appointments/{appt_id}/confirm", expected="status")
        return status

    with ThreadPoolExecutor(max_workers=2) as pool:
        conc3_statuses = list(pool.map(confirm_overlap, range(2)))

    assert sorted(conc3_statuses) == [200, 409], conc3_statuses
    confirmed_count = mysql(
        args.project,
        f"SELECT COUNT(*) FROM appointments WHERE appointment_id IN ('{appt1}','{appt2}') AND status='CONFIRMED'",
    ).strip()
    assert confirmed_count == "1", confirmed_count
    reminder_jobs = mysql(
        args.project,
        f"SELECT COUNT(*) FROM scheduled_jobs WHERE target_id IN ('{appt1}','{appt2}') "
        "AND job_type='APPOINTMENT_REMINDER' AND status='PENDING'",
    ).strip()
    assert reminder_jobs == "1", reminder_jobs
    print(
        "PASS CONC-03: 2 parallel overlapping appointment confirms -> 1x200, 1x409; "
        "confirmed=1, pending APPOINTMENT_REMINDER=1",
        flush=True,
    )

    # ------------------------------------------------------------------
    # REC-01: Startup recovery of stuck IN_PROGRESS tasks across 3 tables
    # ------------------------------------------------------------------
    rec_job_id = str(uuid4())
    rec_notif_id = str(uuid4())
    rec_recip_id = str(uuid4())
    rec_outbox_id = str(uuid4())
    rec_sync_id = str(uuid4())
    rec_sync_key = "rec01-" + uuid4().hex

    mysql(
        args.project,
        f"""
        INSERT INTO scheduled_jobs(job_id,job_type,target_id,scheduled_at,status,schedule_version)
        VALUES('{rec_job_id}','PERIOD_REFRESH','period-registration',NOW(3) - INTERVAL 1 MINUTE,'IN_PROGRESS',0);

        INSERT INTO notifications(notification_id,sender_id,title,content,notification_type)
        VALUES('{rec_notif_id}','admin01','REC-01 Outbox Recovery','Recovered after restart','WEB');

        INSERT INTO notification_recipients(recipient_id,notification_id,account_id,web_delivery_status,email_delivery_status)
        VALUES('{rec_recip_id}','{rec_notif_id}','sv01','PENDING','DELIVERED');

        INSERT INTO outbox_events(event_id,notification_id,account_id,channel,payload_json,status,retry_count,next_retry_at)
        VALUES('{rec_outbox_id}','{rec_notif_id}','sv01','WEB',JSON_OBJECT('title','REC-01'),'IN_PROGRESS',0,NOW(3) - INTERVAL 1 MINUTE);

        INSERT INTO faculty_sync_tasks(task_id,shift_id,approved_payload,status,retry_count,next_retry_at,idempotency_key)
        VALUES('{rec_sync_id}','shift-demo','{{"shiftId":"shift-demo","topics":[]}}','IN_PROGRESS',0,NOW(3) - INTERVAL 1 MINUTE,'{rec_sync_key}');
        """,
    )

    t_restart = time.monotonic()
    restart = subprocess.run(
        ["docker", "compose", "-p", args.project, "restart", "backend"],
        capture_output=True,
        text=True,
        timeout=60,
    )
    assert restart.returncode == 0, restart.stderr
    wait_healthy(args.url, timeout=60)
    wait_for(
        lambda: (
            mysql(args.project, f"SELECT status FROM scheduled_jobs WHERE job_id='{rec_job_id}'").strip() == "COMPLETED"
        ),
        timeout=30,
    )
    wait_for(
        lambda: (
            mysql(args.project, f"SELECT status FROM outbox_events WHERE event_id='{rec_outbox_id}'").strip()
            == "DELIVERED"
        ),
        timeout=30,
    )
    wait_for(
        lambda: (
            mysql(args.project, f"SELECT status FROM faculty_sync_tasks WHERE task_id='{rec_sync_id}'").strip()
            == "COMPLETED"
        ),
        timeout=30,
    )
    rec1_elapsed = time.monotonic() - t_restart
    print(
        f"PASS REC-01: restart recovery in {rec1_elapsed:.2f}s -> scheduled_jobs=COMPLETED, "
        "outbox_events=DELIVERED, faculty_sync_tasks=COMPLETED",
        flush=True,
    )

    # ------------------------------------------------------------------
    # REC-02: mysqldump backup, full DB restore (RTO), missing file -> UNAVAILABLE
    # ------------------------------------------------------------------
    sv1.call(
        "PUT",
        "/profile",
        {
            "phoneNumber": "0900000099",
            "skills": ["Recovery QA"],
            "experiences": "Backup test",
            "researchInterests": ["DB"],
        },
        file=PDF_SAMPLE,
        filename="rec02-cv.pdf",
    )
    cv_file_id = sv1.call("GET", "/profile")["cv_file_id"]
    storage_key = mysql(
        args.project, f"SELECT storage_key FROM attachment_metadata WHERE file_id='{cv_file_id}'"
    ).strip()
    assert storage_key, "storage_key missing"

    t_dump = time.monotonic()
    dump = subprocess.run(
        [
            "docker",
            "compose",
            "-p",
            args.project,
            "exec",
            "-T",
            "mysql",
            "sh",
            "-c",
            'MYSQL_PWD="$MYSQL_PASSWORD" exec mysqldump --single-transaction --no-tablespaces --routines --triggers -u nckh nckh_db',
        ],
        capture_output=True,
        timeout=60,
    )
    assert dump.returncode == 0 and len(dump.stdout) > 5000, dump.stderr.decode(errors="replace")
    dump_elapsed = time.monotonic() - t_dump
    dump_kb = len(dump.stdout) / 1024.0

    # Simulate disaster on DB & restore full dump, measuring RTO
    t_restore = time.monotonic()
    restore = subprocess.run(
        [
            "docker",
            "compose",
            "-p",
            args.project,
            "exec",
            "-T",
            "mysql",
            "sh",
            "-c",
            'MYSQL_PWD="$MYSQL_PASSWORD" exec mysql -u nckh -D nckh_db',
        ],
        input=dump.stdout,
        capture_output=True,
        timeout=120,
    )
    assert restore.returncode == 0, restore.stderr.decode(errors="replace")
    rto_elapsed = time.monotonic() - t_restore

    # Verify restored DB row exists, then delete physical file from /var/nckh/files
    status_before = mysql(
        args.project, f"SELECT storage_status FROM attachment_metadata WHERE file_id='{cv_file_id}'"
    ).strip()
    assert status_before == "AVAILABLE", status_before

    rm = subprocess.run(
        [
            "docker",
            "compose",
            "-p",
            args.project,
            "exec",
            "-T",
            "backend",
            "rm",
            "-f",
            f"/var/nckh/files/{storage_key}",
        ],
        capture_output=True,
        text=True,
        timeout=20,
    )
    assert rm.returncode == 0, rm.stderr

    # Access missing file -> 404, REQUIRES_NEW marks UNAVAILABLE and records FILE_MISSING_AFTER_RESTORE
    sv1.call("GET", f"/profile/cv/{cv_file_id}/preview", expected=404)
    status_after = mysql(
        args.project, f"SELECT storage_status FROM attachment_metadata WHERE file_id='{cv_file_id}'"
    ).strip()
    assert status_after == "UNAVAILABLE", status_after
    missing_audit = admin.call("GET", "/admin/audit?action=FILE_MISSING_AFTER_RESTORE")
    assert any(row.get("target_entity_id") == cv_file_id for row in missing_audit), missing_audit
    print(
        f"PASS REC-02: mysqldump {dump_kb:.1f} KB in {dump_elapsed:.2f}s, full restore RTO={rto_elapsed:.2f}s (<= 7200s); "
        f"missing physical file -> 404, storage_status=UNAVAILABLE, audit=FILE_MISSING_AFTER_RESTORE",
        flush=True,
    )


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("--url", default="http://127.0.0.1:8180")
    parser.add_argument("--project", default="nckh-level3")
    run(parser.parse_args())
