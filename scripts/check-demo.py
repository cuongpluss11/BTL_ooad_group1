"""Run against a fresh, isolated NCKH Docker Compose stack."""

import argparse
from base64 import b64decode
from concurrent.futures import ThreadPoolExecutor
from datetime import datetime, timedelta, timezone
from http.cookiejar import CookieJar
from io import BytesIO
import json
import subprocess
import time
from urllib.error import HTTPError
from urllib.request import HTTPCookieProcessor, Request, build_opener
from uuid import uuid4
from zipfile import ZipFile

DEMO_PASSWORD = "Demo@123456"
STUDENT_USERNAMES = ("24020052", "24020196", "24020214", "24020097", "24020025")
FILE = b"%PDF-1.4\n1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n2 0 obj\n<< /Type /Pages /Count 0 /Kids [] >>\nendobj\n%%EOF\n"
PNG = b64decode("iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO+jB9sAAAAASUVORK5CYII=")
EICAR = b"X5O!P%@AP[4\\PZX54(P^)7CC)7}$EICAR-STANDARD-ANTIVIRUS-TEST-FILE!$H+H*"
VIETNAM = timezone(timedelta(hours=7))


def archive(entries):
    output = BytesIO()
    with ZipFile(output, "w") as fixture:
        for name, content in entries.items():
            fixture.writestr(name, content)
    return output.getvalue()


class Client:
    def __init__(self, base, *, csrf_required=True):
        self.base = base
        self.opener = build_opener(HTTPCookieProcessor(CookieJar()))
        self.csrf = None
        self.csrf_required = csrf_required

    def login(self, name, password=DEMO_PASSWORD, expected=200):
        return self.call("POST", "/auth/login", {"username": name, "password": password}, expected=expected)

    def call(self, method, path, data=None, *, expected=200, key=None, file=None, filename=None, multipart=False):
        headers = {"Accept": "application/json"}
        body = None
        if method != "GET" and self.csrf_required:
            if not self.csrf:
                self.csrf = self.call("GET", "/auth/csrf")["token"]
            headers["X-CSRF-TOKEN"] = self.csrf
        if key:
            headers["Idempotency-Key"] = key
        if file is not None or multipart:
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
            if file is not None:
                name = (filename or ("demo.txt" if file == EICAR else "demo.pdf")).encode()
                parts.extend(
                    [
                        marker,
                        b'Content-Disposition: form-data; name="file"; filename="' + name + b'"',
                        b"Content-Type: application/octet-stream",
                        b"",
                        file,
                    ]
                )
            parts.extend([marker + b"--", b""])
            body = b"\r\n".join(parts)
        elif data is not None:
            headers["Content-Type"] = "application/json"
            body = json.dumps(data).encode()
        request = Request(self.base + path, body, headers, method=method)
        try:
            response = self.opener.open(request, timeout=18)
        except HTTPError as response_error:
            response = response_error
        with response:
            raw = response.read()
            actual = response.status
            allowed = (expected,) if isinstance(expected, int) else expected
            assert actual in allowed, f"{method} {path}: expected {expected}, got {actual}: {raw[:400]!r}"
            if expected == (200, 403, 409):
                return actual
            if not raw:
                return None
            return json.loads(raw) if "json" in response.headers.get("Content-Type", "") else raw

    def sse(self):
        return self.opener.open(
            Request(self.base + "/notifications/stream", headers={"Accept": "text/event-stream"}), timeout=10
        )


def event(stream, name, data=None):
    current = None
    for _ in range(180):
        line = stream.readline().decode().strip()
        if not line and current is None:
            continue
        if line.startswith("event:"):
            current = line[6:].strip()
        elif current == name and line.startswith("data:"):
            value = line[5:].strip()
            if data is None or data == value:
                return value
        elif not line:
            current = None
    raise AssertionError(f"SSE did not deliver {name}")


def wait_for(check, timeout=25):
    end = time.monotonic() + timeout
    while time.monotonic() < end:
        value = check()
        if value:
            return value
        time.sleep(0.3)
    raise AssertionError("Timed out waiting for background state")


def mysql(project, sql, allowed=0):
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
        "nckh-check",
        sql,
    ]
    result = subprocess.run(command, capture_output=True, text=True, timeout=20)
    assert result.returncode == allowed, result.stderr
    return result.stdout if allowed == 0 else result.stderr


def run(args):
    base = args.url.rstrip("/") + "/api/v1"
    anonymous = Client(base)
    catalog = anonymous.call("GET", "/topics")
    assert catalog["total"] == 8, "Use a fresh demo DB."
    assert {row["topic_code"] for row in catalog["items"]} >= {"NCKH-007", "NCKH-008", "NCKH-009"}
    by_keyword = anonymous.call("GET", "/topics?keyword=NCKH-004&page=0&size=1")
    assert by_keyword["total"] == by_keyword["pageSize"] == 1 and by_keyword["items"][0]["topic_id"] == "topic-report"
    assert not anonymous.call("GET", "/topics?keyword=NCKH-004&page=1&size=1")["items"]
    assert anonymous.call("GET", "/periods/current")["period_id"] == "period-registration"
    accounts = {
        name: Client(base)
        for name in (*STUDENT_USERNAMES[:2], "gv01", "gv02", "hd01", "hd02", "hd03", "dean01", "admin01", "admin02")
    }
    for name, client in accounts.items():
        client.login(name)
    sv, sv2, gv, gv2, hd1, hd2, hd3, dean, admin, admin2 = accounts.values()
    sv.call("GET", "/admin/accounts", expected=403)
    anonymous.call("GET", "/profile", expected=401)
    denied_logs = admin.call("GET", "/admin/audit?action=ACCESS_DENIED")
    assert any(
        row.get("actor_id") == "sv01"
        and row.get("username") == STUDENT_USERNAMES[0]
        and row.get("outcome") == "REJECTED"
        for row in denied_logs
    ), denied_logs
    unauth_logs = admin.call("GET", "/admin/audit?action=UNAUTHENTICATED_ACCESS")
    assert any(
        row.get("actor_type") == "UNAUTHENTICATED" and row.get("outcome") == "REJECTED" for row in unauth_logs
    ), unauth_logs
    assert set(dean.call("GET", "/auth/me")["roles"]) == {"DEAN", "LECTURER", "COUNCIL_MEMBER"}

    # DS-01
    bad = Client(base)
    for _ in range(5):
        failed = bad.login(STUDENT_USERNAMES[2], "invalid", expected=401)
    assert bad.login(STUDENT_USERNAMES[2], expected=401) == failed
    for _ in range(5):
        assert bad.login("unknown_test_user", "invalid", expected=401) == failed
    lock = mysql(
        args.project,
        "SELECT failed_login_attempts, TIMESTAMPDIFF(MINUTE,NOW(),locked_until) FROM accounts WHERE account_id='sv03'",
    )
    assert lock.strip().split("\t")[0] == "5" and int(lock.strip().split("\t")[1]) in (29, 30), lock
    assert any("đăng nhập" in row["title"] for row in admin.call("GET", "/notifications"))
    print("PASS DS-01: common 401, five attempts, 30-minute lock and alert", flush=True)

    # DS-02
    sv.call(
        "PUT",
        "/profile",
        {
            "phoneNumber": "0900000001",
            "skills": ["Data analysis"],
            "experiences": "Prior project",
            "researchInterests": ["IoT"],
        },
        file=FILE,
    )
    profile = sv.call("POST", "/profile/sync")
    assert profile["gpa"] == 3.72 and "Data analysis" in profile["skills_json"] and "warning" not in profile
    university = Client(args.wiremock, csrf_required=False)
    outage = str(uuid4())
    mapping = {
        "id": outage,
        "priority": 1,
        "request": {"method": "GET", "urlPath": f"/university/students/{STUDENT_USERNAMES[0]}/academic"},
    }
    responses = [
        ({"status": 503}, "Chưa thể lấy dữ liệu học vụ từ Trường."),
        ({"status": 404}, "Không tìm thấy hồ sơ học vụ tại Trường."),
        (
            {
                "status": 200,
                "headers": {"Content-Type": "application/json"},
                "jsonBody": {"className": " ", "academicYear": "2024–2028", "gpa": 3.5, "cpa": 3.5},
            },
            "Dữ liệu học vụ từ Trường không hợp lệ.",
        ),
    ]
    for response, warning in responses:
        university.call("POST", "/__admin/mappings", {**mapping, "response": response}, expected=201)
        try:
            fallback = sv.call("POST", "/profile/sync")
            assert fallback.pop("warning") == warning
            assert fallback == profile and sv.call("GET", "/profile") == profile
        finally:
            university.call("DELETE", f"/__admin/mappings/{outage}")
    preview = "/profile/cv/" + profile["cv_file_id"] + "/preview"
    with sv.opener.open(base + preview, timeout=18) as response:
        assert response.headers.get_content_type() == "application/pdf"
        assert response.headers["Content-Disposition"].startswith("inline")
        assert response.headers["X-Frame-Options"] == "SAMEORIGIN" and response.read() == FILE
    sv2.call("GET", preview, expected=404)
    anonymous.call("GET", preview, expected=401)
    assert sv.call("PUT", "/profile", file=EICAR, expected=422)["message"]
    assert sv.call("GET", "/profile")["cv_file_id"] == profile["cv_file_id"]
    assert any(row["action_name"] == "FILE_MALWARE_BLOCKED" for row in admin.call("GET", "/admin/audit"))
    teammates = {name: Client(base) for name in STUDENT_USERNAMES[3:]}
    for name, teammate in teammates.items():
        assert teammate.login(name)["roles"] == ["STUDENT"]
        assert teammate.call("POST", "/profile/sync")["student_code"] == name
    print("PASS DS-02: read-only academic sync and scanner blocking", flush=True)

    # DS-03
    proposal = {
        "periodId": "period-proposal",
        "title": "NCKH demo approval",
        "researchArea": "Data",
        "description": "Research objective",
        "maxQuota": 1,
    }
    gv.call("POST", "/topics", proposal, multipart=True, expected=400)
    gv.call(
        "POST",
        "/topics",
        {**proposal, "admissionCriteria": {"minimumGpa": 3.2, "studyYears": []}},
        multipart=True,
        expected=400,
    )
    created_topic = gv.call(
        "POST",
        "/topics",
        {**proposal, "admissionCriteria": {"minimumGpa": 3.2, "studyYears": [1, 2, 3]}},
        file=FILE,
        expected=201,
    )
    proposed = created_topic["id"]
    assert created_topic["topic_id"] == proposed and created_topic["status"] == "PENDING_APPROVAL"
    attachment = created_topic["guidance_files"][0]["file_id"]
    sv.call("GET", f"/topics/{proposed}/files/{attachment}", expected=404)
    gv.call("POST", f"/evaluations/topics/{proposed}/approve", expected=403)
    hd1.call("POST", f"/evaluations/topics/{proposed}/reject", {"reason": " "}, expected=422)
    approved_topic = hd1.call("POST", f"/evaluations/topics/{proposed}/approve")
    assert approved_topic["status"] == "APPROVED" and approved_topic["is_core_locked"]
    anonymous.call("GET", f"/topics/{proposed}/files/{attachment}", expected=401)
    assert sv.call("GET", f"/topics/{proposed}/files/{attachment}") == FILE
    sv.call("GET", f"/topics/topic-report/files/{attachment}", expected=404)
    edited = gv.call(
        "PUT",
        f"/topics/{proposed}",
        {"selectionCriteria": "GPA >= 3.2", "expectedProducts": "1 paper + demo"},
        multipart=True,
    )
    assert edited["topic_id"] == proposed and edited["selection_criteria"] == "GPA >= 3.2"
    gv.call("PUT", f"/topics/{proposed}", {"title": "changed", "maxQuota": 5}, file=FILE, expected=409)
    public = anonymous.call("GET", f"/topics/{proposed}")
    assert public["is_core_locked"] and public["max_quota"] == 1
    assert public["selection_criteria"] == "GPA >= 3.2" and public["expected_products"] == "1 paper + demo"
    assert public["minimum_gpa"] == 3.2 and json.loads(public["eligible_study_years"]) == [1, 2, 3]
    print("PASS DS-03: proposal, role and ownership, core fields locked with NS-05 whitelist", flush=True)

    # DS-04
    criteria = "/registrations/topics/topic-slot/eligibility"
    assert sv.call("GET", criteria)["blockedReason"]
    sv.call("POST", "/registrations/topics/topic-slot", key=uuid4().hex, expected=409)
    applicant_name = STUDENT_USERNAMES[3]
    registration_student = teammates[applicant_name]
    registration_student.call(
        "PUT",
        "/profile",
        {
            "phoneNumber": "0900000001",
            "skills": ["Data analysis"],
            "experiences": "Prior project",
            "researchInterests": ["IoT"],
        },
        file=FILE,
    )
    assert not registration_student.call("GET", criteria)["warnings"]
    year = registration_student.call("GET", criteria)["studyYear"]
    allowed_year = next(candidate for candidate in (1, 2, 3) if candidate != year)
    gv.call(
        "PUT",
        "/topics/topic-slot",
        {"admissionCriteria": {"minimumGpa": 5, "studyYears": [1]}},
        multipart=True,
        expected=400,
    )
    gv.call("PUT", "/topics/topic-slot", {"admissionCriteria": {"studyYears": [4]}}, multipart=True, expected=400)
    gv.call(
        "PUT",
        "/topics/topic-slot",
        {"admissionCriteria": {"minimumGpa": 4, "studyYears": [allowed_year]}},
        multipart=True,
    )
    assert len(registration_student.call("GET", criteria)["warnings"]) == 2
    registration_student.call("POST", "/registrations/topics/topic-slot", key=uuid4().hex, expected=422)
    registration_student.call(
        "POST", "/registrations/topics/topic-slot", {"exceptionReason": "   "}, key=uuid4().hex, expected=422
    )
    assert not any(row["topic_id"] == "topic-slot" for row in registration_student.call("GET", "/registrations"))
    reason = "I want to explore optimization and can commit time to the prerequisites."
    submitted_key = uuid4().hex
    exception = registration_student.call(
        "POST", "/registrations/topics/topic-slot", {"exceptionReason": reason}, key=submitted_key, expected=201
    )
    assert registration_student.call("POST", "/registrations/topics/topic-slot", key=submitted_key) == exception
    submitted_id = exception["registrationId"]
    target_notification = next(
        row for row in gv.call("GET", "/notifications") if row.get("target_path") == f"#applicants/{submitted_id}"
    )
    assert target_notification["title"] == "Có đăng ký đề tài ngoại lệ"
    registration_student.call(
        "PUT", "/profile", {"phoneNumber": "0900000002", "skills": ["Different skill"]}, multipart=True
    )
    applicant = next(
        row for row in gv.call("GET", "/registrations/applicants") if row["registration_id"] == submitted_id
    )
    snapshot = json.loads(applicant["profile_snapshot_json"])
    assert applicant["exception_reason"] == reason and snapshot["study_year"] == year
    assert snapshot["phone_number"] == "0900000001" and snapshot["gpa"] == 3.72 and snapshot["cpa"] == 3.61
    assert (
        snapshot["email"].startswith(applicant_name)
        and snapshot["academic_year"]
        and snapshot["experiences"] == "Prior project"
    )
    assert "Data analysis" in snapshot["skills_json"] and "IoT" in snapshot["research_interests_json"]
    cv = f"/registrations/{submitted_id}/files/{snapshot['cv_file_id']}/preview"
    with gv.opener.open(base + cv, timeout=18) as response:
        assert response.headers["X-Frame-Options"] == "SAMEORIGIN" and response.read() == FILE
    gv2.call("GET", cv, expected=403)
    gv.call("PUT", "/topics/topic-slot", {"admissionCriteria": {"minimumGpa": None, "studyYears": []}}, multipart=True)
    assert registration_student.call("GET", criteria)["blockedReason"]
    assert (
        next(row for row in gv.call("GET", "/registrations/applicants") if row["registration_id"] == submitted_id)[
            "exception_reason"
        ]
        == reason
    )
    print(
        "PASS extension: eligibility, required exception, historical snapshot, CV scope and applicant link", flush=True
    )
    ids = []
    # Exercise cancellation on another period with an overlapping registration window.
    mysql(
        args.project,
        f"""
        UPDATE research_periods SET registration_start_date=NOW(3) - INTERVAL 1 DAY,
            registration_end_date=NOW(3) + INTERVAL 1 DAY WHERE period_id='period-proposal';
        INSERT INTO registration_shifts(shift_id,period_id,shift_name,open_time,close_time,status)
        VALUES('shift-overlap-qa','period-proposal','Cross-period QA',NOW(3) - INTERVAL 1 DAY,NOW(3) + INTERVAL 1 DAY,'OPEN');
        INSERT INTO shift_topics(shift_id,topic_id) VALUES('shift-overlap-qa','{proposed}');
        """,
    )
    for student in (registration_student, sv2):
        key = submitted_key if student is registration_student else uuid4().hex
        expected = 200 if student is registration_student else 201
        result = student.call("POST", "/registrations/topics/topic-slot", key=key, expected=expected)
        assert student.call("POST", "/registrations/topics/topic-slot", key=key) == result
        student.call("POST", "/registrations/topics/topic-other", key=key, expected=409)
        student.call("POST", "/registrations/topics/topic-other", key=uuid4().hex, expected=201)
        student.call(
            "POST", f"/registrations/topics/{proposed}", {"exceptionReason": reason}, key=uuid4().hex, expected=201
        )
        ids.append(result["registrationId"])
    gv2.call("POST", f"/registrations/{ids[0]}/approve", expected=403)
    gv.call("POST", f"/registrations/{ids[0]}/reject", {"reason": " "}, expected=422)
    with ThreadPoolExecutor(max_workers=20) as pool:
        results = list(
            pool.map(
                lambda i: gv.call(
                    "POST",
                    f"/registrations/{ids[i % 2]}/approve",
                    {"reason": "Please prepare a brief reading plan."},
                    expected=(200, 403, 409),
                ),
                range(20),
            )
        )
    assert results.count(200) == 1, results
    winner = None
    outsider = None
    for student in (registration_student, sv2):
        records = {row["topic_id"]: row["status"] for row in student.call("GET", "/registrations")}
        if records["topic-slot"] == "APPROVED":
            assert records["topic-other"] == "CANCELLED"
            assert records[proposed] == "CANCELLED"
            winner = student
        else:
            outsider = student
    assert winner is not None and outsider is not None
    other_application = next(row for row in outsider.call("GET", "/registrations") if row["topic_id"] == "topic-other")
    rejected = gv2.call(
        "POST", f"/registrations/{other_application['registration_id']}/reject", {"reason": "Selection complete"}
    )
    assert rejected["registration_id"] == other_application["registration_id"] and rejected["status"] == "REJECTED"
    assert rejected["rejection_or_cancel_reason"] == "Selection complete"
    assert winner.call("GET", f"/registrations/topics/{proposed}/eligibility")["blockedReason"]
    winner.call("POST", f"/registrations/topics/{proposed}", {"exceptionReason": reason}, key=uuid4().hex, expected=409)
    approved = next(row for row in winner.call("GET", "/registrations") if row["topic_id"] == "topic-slot")
    assert approved["review_note"] == "Please prepare a brief reading plan."
    approval_notice = next(
        row
        for row in winner.call("GET", "/notifications")
        if row.get("target_path") == "#registrations/" + approved["registration_id"]
    )
    assert approved["topic_code"] in approval_notice["content"]
    assert anonymous.call("GET", "/topics/topic-slot")["status"] == "FULL_QUOTA"
    assert (
        mysql(
            args.project, "SELECT COUNT(*) FROM student_period_memberships WHERE topic_id='topic-slot' AND is_active"
        ).strip()
        == "1"
    )
    print("PASS DS-04: idempotency, ownership, 20 approvals, one active membership", flush=True)

    # Current period workspace, private materials and lecturer announcements.
    workspace = "/workspaces/topic-slot"
    assert winner.call("GET", "/workspaces/current")["topic_id"] == "topic-slot"
    assert outsider.call("GET", "/workspaces/current", expected=204) is None
    anonymous.call("GET", workspace, expected=401)
    outsider.call("GET", workspace, expected=403)
    gv2.call("GET", workspace, expected=403)
    gv2.call("POST", workspace + "/files", file=FILE, expected=403)
    winner.call("POST", "/registrations/topics/topic-other", key=uuid4().hex, expected=409)
    assignments = workspace + "/report-assignments"
    assignment = {
        "title": "Bản thảo mô hình",
        "requirements": "Nộp bản PDF có kết quả kiểm thử.",
        "dueAt": (datetime.now(VIETNAM) + timedelta(hours=1)).replace(tzinfo=None).isoformat(timespec="seconds"),
    }
    gv2.call("POST", assignments, assignment, expected=403)
    gv.call("POST", assignments, {**assignment, "requirements": ""}, expected=400)
    assignment_id = gv.call("POST", assignments, assignment)["id"]
    pending = winner.call("GET", workspace)["reportAssignments"][0]
    assert (
        pending["id"] == assignment_id
        and pending["requirements"] == assignment["requirements"]
        and not pending["submissions"]
    )
    submissions = f"{assignments}/{assignment_id}/submissions"
    outsider.call("POST", submissions, file=FILE, expected=403)
    report_key = uuid4().hex
    first = winner.call("POST", submissions, file=FILE, key=report_key)["id"]
    assert winner.call("POST", submissions, file=FILE, key=report_key)["id"] == first
    assert winner.call("GET", f"{submissions}/{first}/file") == FILE
    outsider.call("GET", f"{submissions}/{first}/file", expected=403)
    mysql(
        args.project,
        f"UPDATE report_assignments SET due_at=NOW(3) - INTERVAL 1 MINUTE WHERE assignment_id='{assignment_id}'",
    )
    second = winner.call("POST", submissions, file=FILE, key=uuid4().hex)["id"]
    entries = gv.call("GET", workspace)["reportAssignments"][0]["submissions"]
    assert [(row["id"], row["status"]) for row in entries] == [(second, "LATE"), (first, "ON_TIME")]
    assert gv.call("GET", f"{submissions}/{second}/file") == FILE
    for action, entity in (("REPORT_ASSIGNMENT_CREATED", assignment_id), ("REPORT_ASSIGNMENT_SUBMITTED", second)):
        assert any(row["target_entity_id"] == entity for row in admin.call("GET", "/admin/audit?action=" + action))
    print(
        "PASS extension: assigned reports, authorized uploads, on-time and late submissions, idempotency and audit",
        flush=True,
    )
    file = gv.call("POST", workspace + "/files", file=FILE)["id"]
    outsider.call("GET", workspace + "/files/" + file, expected=403)
    winner.call("GET", "/topics/topic-slot/files/" + file, expected=404)
    assert winner.call("GET", workspace + "/files/" + file) == FILE
    assert all(row["file_id"] != file for row in anonymous.call("GET", "/topics/topic-slot")["guidance_files"])
    announcement = {"title": "Research group schedule", "content": "Meet in the next lab session."}
    winner.call("POST", workspace + "/announcements", announcement, expected=403)
    gv2.call("POST", workspace + "/announcements", announcement, expected=403)
    notice = gv.call("POST", workspace + "/announcements", announcement)["id"]
    group = winner.call("GET", workspace)
    assert group["topic"]["topic_id"] == "topic-slot" and len(group["members"]) == 1
    assert any(row["file_id"] == file for row in group["materials"])
    assert any(row["notification_id"] == notice for row in group["announcements"])
    assert any(row["notification_id"] == notice for row in winner.call("GET", "/notifications"))
    assert all(row["notification_id"] != notice for row in outsider.call("GET", "/notifications"))
    gv.call("DELETE", workspace + "/files/" + file)
    winner.call("GET", workspace + "/files/" + file, expected=404)
    chat = workspace + "/messages"
    anonymous.call("GET", chat, expected=401)
    outsider.call("GET", chat, expected=403)
    gv2.call("POST", chat, {"body": "Outside the group"}, expected=403)
    gv.call("POST", chat, {"body": "  "}, expected=400)
    gv.call("POST", chat, {"body": "Check the revised constraints."}, expected=204)
    winner.call("POST", chat, {"body": "I checked them with the solver."}, expected=204)
    history = gv.call("GET", chat)
    assert [message["body"] for message in history] == [
        "Check the revised constraints.",
        "I checked them with the solver.",
    ]
    assert winner.call("GET", chat + "?before=" + str(history[-1]["id"])) == history[:1]
    gv.call("POST", chat, file=FILE, filename="invalid.png", expected=422)
    assert gv.call("GET", chat) == history
    with winner.sse() as stream:
        event(stream, "ready")
        gv.call("POST", chat, file=PNG, filename="model.png", expected=204)
        image = winner.call("GET", chat)[-1]
        assert image["body"] == "" and image["attachment"]["contentType"] == "image/png"
        notice = next(
            row for row in winner.call("GET", "/notifications") if row.get("research_chat_message_id") == image["id"]
        )
        event(stream, "notification", notice["notification_id"])
    image_path = chat + "/" + str(image["id"]) + "/file"
    with winner.opener.open(base + image_path, timeout=18) as response:
        assert response.headers.get_content_type() == "image/png" and response.read() == PNG
        assert response.headers["Content-Disposition"].startswith("inline")
    assert winner.call("GET", image_path + "?download=true") == PNG
    outsider.call("GET", image_path, expected=403)
    gv.call("GET", "/workspaces/topic-report/messages/" + str(image["id"]) + "/file", expected=404)
    assert all(row["notification_id"] != notice["notification_id"] for row in gv.call("GET", "/notifications"))
    assert all(row["notification_id"] != notice["notification_id"] for row in outsider.call("GET", "/notifications"))
    assert all(
        row["notification_id"] != notice["notification_id"] for row in winner.call("GET", workspace)["announcements"]
    )
    assert any(row.get("research_chat_message_id") == history[-1]["id"] for row in gv.call("GET", "/notifications"))

    gv.call("POST", chat, file=FILE, filename="design.pdf", expected=204)
    pdf_message = winner.call("GET", chat)[-1]
    pdf_preview = chat + "/" + str(pdf_message["id"]) + "/file/preview"
    with winner.opener.open(base + pdf_preview, timeout=18) as response:
        assert response.headers.get_content_type() == "application/pdf" and response.read() == FILE
        assert response.headers["Content-Disposition"].startswith("inline")
        assert response.headers["X-Frame-Options"] == "SAMEORIGIN"
    outsider.call("GET", pdf_preview, expected=403)
    word = (
        '<w:document xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main">'
        "<w:body><w:p><w:r><w:t>Class diagram</w:t></w:r></w:p></w:body></w:document>"
    )
    slide = (
        '<a:p xmlns:a="http://schemas.openxmlformats.org/drawingml/2006/main"><a:r><a:t>State machine</a:t></a:r></a:p>'
    )
    documents = {
        "design.docx": (archive({"[Content_Types].xml": "<Types/>", "word/document.xml": word}), "Class diagram"),
        "design.pptx": (
            archive(
                {
                    "[Content_Types].xml": "<Types/>",
                    "ppt/presentation.xml": "<presentation/>",
                    "ppt/slides/slide1.xml": slide,
                }
            ),
            "State machine",
        ),
        "design.zip": (archive({"diagram.puml": "@startuml"}), "diagram.puml"),
    }
    for name, (data, sample) in documents.items():
        gv.call("POST", chat, file=data, filename=name, expected=204)
        message = winner.call("GET", chat)[-1]
        preview = winner.call("GET", chat + "/" + str(message["id"]) + "/file/preview")
        assert preview["sections"][0]["text"] == sample and not preview["truncated"]
    print("PASS workspace: group materials and announcements, chat attachments, previews and SSE", flush=True)

    # UC 2.5, 2.9, 2.16 and 2.18
    report_path = "/reports/topics/topic-report"
    reminder = report_path + "/remind"
    gv2.call("POST", reminder, expected=403)
    gv.call("POST", reminder, expected=409)
    deadline = mysql(
        args.project, "SELECT report_deadline FROM research_periods WHERE period_id='period-execution'"
    ).strip()
    mysql(
        args.project,
        "UPDATE research_periods SET report_deadline=NOW(3)-INTERVAL 1 MINUTE WHERE period_id='period-execution'",
    )
    try:
        assert gv.call("POST", reminder, expected=204) is None
        gv.call("POST", reminder, expected=409)
    finally:
        mysql(
            args.project, f"UPDATE research_periods SET report_deadline='{deadline}' WHERE period_id='period-execution'"
        )
    context = sv.call("GET", report_path + "/context")
    assert context["submissionsOpen"] and "PERIODIC" in context["reportTypes"]
    gv2.call("GET", report_path + "/context", expected=403)
    report_input = {"reportType": "PERIODIC", "phaseNumber": context["phaseNumber"], "note": "Progress"}
    report_key = uuid4().hex
    report = sv.call("POST", report_path, report_input, file=FILE, key=report_key, expected=201)["id"]
    assert sv.call("POST", report_path, report_input, file=FILE, key=report_key)["id"] == report
    sv.call("POST", report_path, report_input, file=FILE, expected=201)
    versions = {r["version_no"] for r in sv.call("GET", "/reports") if r["topic_id"] == "topic-report"}
    assert versions == {1, 2}
    gv2.call("PUT", f"/reports/{report}/evaluation", {"score": 9, "comment": "test"}, expected=403)
    gv.call("PUT", f"/reports/{report}/evaluation", {"score": 11, "comment": "Bad score"}, expected=422)
    evaluated = gv.call("PUT", f"/reports/{report}/evaluation", {"score": 8.5, "comment": "Good progress"})
    assert evaluated["report_id"] == report and evaluated["process_score"] == 8.5
    assert evaluated["submission_status"] == "EVALUATED"
    assert any(r["process_score"] == 8.5 for r in sv.call("GET", "/reports"))
    meeting = datetime.now(VIETNAM) + timedelta(days=1)
    slot_start = meeting.strftime("%Y-%m-%dT09:00:00")
    slot_end = meeting.strftime("%Y-%m-%dT10:30:00")
    gv.call(
        "PUT",
        "/appointments/schedule-note",
        {"note": "Morning office hours", "slots": [{"startTime": slot_start, "endTime": slot_end}]},
    )
    assert len(gv.call("GET", "/appointments/schedule-note")["slots"]) == 1
    sv_note = sv.call("GET", "/appointments/schedule-note/gv01")
    assert (
        sv_note["general_schedule_note"] == "Morning office hours" and sv_note["slots"][0]["start_time"] == slot_start
    )
    appointment_data = {
        "topicId": "topic-report",
        "lecturerId": "gv01",
        "startTime": meeting.strftime("%Y-%m-%dT%H:%M:%S"),
        "endTime": (meeting + timedelta(minutes=40)).strftime("%Y-%m-%dT%H:%M:%S"),
        "meetingMode": "OFFLINE",
        "location": "Room 302",
        "content": "Discuss report",
    }
    booked = sv.call("POST", "/appointments", appointment_data, expected=201)
    appointment = booked["id"]
    assert booked["appointment_id"] == appointment and booked["status"] == "PENDING"
    sv.call("POST", "/appointments", appointment_data, expected=409)
    notice = next(n for n in gv.call("GET", "/notifications") if n["title"] == "Yêu cầu lịch hẹn mới")
    assert meeting.strftime("%H:%M %d/%m/%Y") in notice["content"]
    gv2.call("POST", f"/appointments/{appointment}/confirm", expected=403)
    confirmed = gv.call("POST", f"/appointments/{appointment}/confirm")
    assert confirmed["appointment_id"] == appointment and confirmed["status"] == "CONFIRMED"
    meeting_time = meeting.strftime("%H:%M %d/%m/%Y")
    notice = next(n for n in sv.call("GET", "/notifications") if n["title"] == "Lịch hẹn đã được xác nhận")
    assert meeting_time in notice["content"]
    sv.call("POST", "/appointments", appointment_data, expected=409)
    sv.call("POST", f"/appointments/{appointment}/cancel", {"reason": ""}, expected=422)
    cancelled = sv.call("POST", f"/appointments/{appointment}/cancel", {"reason": "Timetable updated"})
    assert cancelled["status"] == "CANCELLED" and cancelled["rejection_reason"] == "Timetable updated"
    notice = next(n for n in gv.call("GET", "/notifications") if n["title"] == "Lịch hẹn đã bị hủy")
    assert meeting_time in notice["content"] and "Lý do: Timetable updated" in notice["content"]
    expired = sv.call("POST", "/appointments", appointment_data, expected=201)["id"]
    mysql(
        args.project,
        f"UPDATE appointments SET start_time=NOW(3) - INTERVAL 2 HOUR, end_time=NOW(3) - INTERVAL 1 HOUR WHERE appointment_id='{expired}'",
    )
    gv.call("POST", f"/appointments/{expired}/confirm", expected=409)
    assert gv.call("POST", f"/appointments/{expired}/reject", {"reason": "Request expired"})["status"] == "REJECTED"
    assert (
        mysql(args.project, f"SELECT status FROM appointments WHERE appointment_id='{expired}'").strip() == "REJECTED"
    )
    print("PASS reports and appointments: repeat uploads, object authorization, calendar conflict", flush=True)

    # DS-05
    initial = next(row for row in hd1.call("GET", "/evaluations/assigned") if row["topic_id"] == "topic-defense")
    evaluation = {"score": 8, "comment": "Signed review", "version": initial["version"]}
    saved = hd1.call("PUT", "/evaluations/topics/topic-defense", evaluation)
    assert saved["topic_id"] == "topic-defense" and saved["assignment_id"] and saved["evaluationId"]
    assert saved["version"] > initial["version"]
    hd1.call("PUT", "/evaluations/topics/topic-defense", evaluation, expected=409)
    assert hd2.call("PUT", "/evaluations/topics/topic-defense", {"score": 9, "comment": "Second review"})["completed"]
    for client in (sv, anonymous, admin):
        assert "final_defense_score" not in client.call("GET", "/topics/topic-defense")
    assert gv.call("GET", "/topics/topic-defense")["final_defense_score"] == 8.5
    print("PASS DS-05: @Version conflict, 100% panel, scores hidden before publication", flush=True)

    # DS-06
    assert sv.call("GET", "/appeals/topics/topic-appeal/window")["eligible"]
    sv.call("POST", "/appeals/topics/topic-appeal", {"reason": ""}, file=FILE, expected=422)
    created_appeal = sv.call(
        "POST", "/appeals/topics/topic-appeal", {"reason": "Check the calculation"}, file=FILE, expected=201
    )
    appeal = created_appeal["id"]
    assert created_appeal["appeal_id"] == appeal and created_appeal["status"] == "PENDING"
    sv.call("POST", "/appeals/topics/topic-appeal", {"reason": "Second open appeal"}, file=FILE, expected=409)
    payload = {"topicId": "topic-appeal", "type": "APPEAL", "memberIds": ["hd01"]}
    dean.call("POST", "/councils/assignments", payload, expected=422)
    dean.call("POST", "/councils/assignments", {**payload, "memberIds": ["gv02"]}, expected=422)
    dean.call("POST", "/councils/assignments", {**payload, "memberIds": ["dean01"]}, expected=422)
    assignments = dean.call("POST", "/councils/assignments", {**payload, "memberIds": ["hd02", "hd03"]}, expected=201)
    assert {row["council_member_id"] for row in assignments} == {"hd02", "hd03"}
    assert all(row["appeal_id"] == appeal and row["council_type"] == "APPEAL" for row in assignments)
    mysql(
        args.project,
        """
        INSERT INTO research_topics(topic_id,period_id,supervisor_id,topic_code,title,research_area,
            description_and_objectives,max_quota,current_approved_students,is_core_locked,status)
        VALUES('topic-defense-assign','period-defense','gv01','NCKH-QA-DEF','QA defense council assignment',
            'Kỹ thuật phần mềm','Verify UC 2.14 defense assignment and conflict guards.',2,1,1,'IN_PROGRESS')
        """,
    )
    defense_payload = {"topicId": "topic-defense-assign", "type": "DEFENSE", "memberIds": ["gv01"]}
    dean.call("POST", "/councils/assignments", defense_payload, expected=422)
    dean.call("POST", "/councils/assignments", {**defense_payload, "memberIds": ["dean01"]}, expected=422)
    defense_panel = dean.call(
        "POST", "/councils/assignments", {**defense_payload, "memberIds": ["hd01", "hd02"]}, expected=201
    )
    assert {row["council_member_id"] for row in defense_panel} == {"hd01", "hd02"}
    assert all(row["council_type"] == "DEFENSE" and row["appeal_id"] is None for row in defense_panel)
    assert (
        mysql(args.project, "SELECT status FROM research_topics WHERE topic_id='topic-defense-assign'").strip()
        == "UNDER_EVALUATION"
    )
    hd1.call("POST", f"/appeals/{appeal}/resolve", {"score": 8, "comment": "Not assigned"}, expected=403)
    first = hd2.call("POST", f"/appeals/{appeal}/resolve", {"score": 8.2, "comment": "First review"})
    assert not first["completed"] and first["appeal_id"] == appeal and first["status"] == "UNDER_REVIEW"
    resolved = hd3.call("POST", f"/appeals/{appeal}/resolve", {"score": 8.8, "comment": "Second review"})
    assert resolved["completed"] and resolved["status"] == "RESOLVED" and resolved["new_appeal_score"] == 8.5
    assert sv.call("GET", "/topics/topic-appeal")["final_defense_score"] == 8.5
    scores = mysql(
        args.project,
        "SELECT evaluation_round,score FROM evaluation_records WHERE topic_id='topic-appeal' ORDER BY evaluation_round,score",
    )
    assert "INITIAL_DEFENSE\t7.50" in scores and scores.count("APPEAL") == 2, scores
    print("PASS DS-06: window, same-topic guard, independent panel and original result preserved", flush=True)

    # DS-07
    subject = "NCKH integration " + uuid4().hex[:8]
    with sv.sse() as live:
        event(live, "ready")
        started = time.monotonic()
        broadcast = admin.call(
            "POST", "/notifications", {"title": subject, "content": "Demo notification", "channel": "BOTH"}
        )["id"]
        event(live, "notification", broadcast)
        elapsed = time.monotonic() - started
        assert elapsed < 1, f"SSE elapsed {elapsed:.3f}s"
        mail = Client(args.mailpit)
        wait_for(lambda: any(row["Subject"] == subject for row in mail.call("GET", "/api/v1/messages")["messages"]))
        admin.call("POST", f"/notifications/{broadcast}/revoke")
        event(live, "revoked", broadcast)
        assert not any(row["notification_id"] == broadcast for row in sv.call("GET", "/notifications"))
    print(f"PASS DS-07: SSE in {elapsed:.3f}s, Mailpit, revoke", flush=True)

    # DS-08
    def public_shifts():
        period = anonymous.call("GET", "/periods/current")
        return {row["shift_id"]: row for row in period["registration_shifts"]}

    before = public_shifts()["shift-demo"]
    assert before["status"] == "OPEN" and datetime.fromisoformat(before["close_time"]) > datetime.now(VIETNAM).replace(
        tzinfo=None
    )
    queued = admin.call("POST", "/admin/shifts/shift-demo/close", expected=202)
    assert queued["id"] == queued["task_id"] and queued["shift_id"] == "shift-demo"
    assert queued["status"] == "PENDING" and queued["retry_count"] == 0
    after = public_shifts()["shift-demo"]
    assert after["status"] == "CLOSED" and after["close_time"] == before["close_time"]
    assert not anonymous.call("GET", "/topics/topic-other")["is_registration_open"]
    mock = Client(args.wiremock, csrf_required=False)
    mapping = str(uuid4())
    override = {
        "id": mapping,
        "priority": 1,
        "request": {"method": "POST", "urlPath": "/faculty/sync"},
        "response": {"status": 503},
    }
    mock.call("POST", "/__admin/mappings", override, expected=201)
    try:
        now = datetime.now(VIETNAM)
        stamp = lambda dt: dt.strftime("%Y-%m-%dT%H:%M:%S")
        shift = admin.call(
            "POST",
            "/admin/shifts",
            {
                "periodId": "period-registration",
                "shiftName": "DS08",
                "openTime": stamp(now + timedelta(seconds=2)),
                "closeTime": stamp(now + timedelta(seconds=9)),
            },
        )["id"]

        def task(status, minimum=0):
            return next(
                (
                    row
                    for row in admin.call("GET", "/admin/faculty-sync")
                    if row["shift_id"] == shift and row["status"] == status and row["retry_count"] >= minimum
                ),
                None,
            )

        retry = wait_for(lambda: task("PENDING", 1))
        assert public_shifts()[shift]["status"] == "CLOSED"
        mock.call("PUT", f"/__admin/mappings/{mapping}", {**override, "response": {"status": 422}})
        failed = wait_for(lambda: task("FAILED_INTERVENTION_REQUIRED"))
        assert failed["idempotency_key"] == retry["idempotency_key"]
        sync_failed_logs = admin.call("GET", "/admin/audit?action=FACULTY_SYNC_FAILED")
        assert any(
            row.get("target_entity_id") == failed["task_id"] and row.get("outcome") == "REJECTED"
            for row in sync_failed_logs
        ), sync_failed_logs
        wait_for(
            lambda: any(
                "đồng bộ Hệ thống Khoa" in row.get("title", "") and failed["task_id"] in row.get("content", "")
                for row in admin.call("GET", "/notifications")
            )
        )
        mock.call("DELETE", f"/__admin/mappings/{mapping}")
        admin.call("POST", f"/admin/faculty-sync/{failed['task_id']}/retry")
        assert wait_for(lambda: task("COMPLETED"))["idempotency_key"] == retry["idempotency_key"]
        assert any(
            row.get("target_entity_id") == failed["task_id"]
            for row in admin.call("GET", "/admin/audit?action=FACULTY_SYNC_COMPLETED")
        )
    finally:
        mock.call("DELETE", f"/__admin/mappings/{mapping}", expected=(200, 404))
    cancel_now = datetime.now(VIETNAM)
    cancel_stamp = lambda dt: dt.strftime("%Y-%m-%dT%H:%M:%S")
    cancelled_shift = admin.call(
        "POST",
        "/admin/shifts",
        {
            "periodId": "period-registration",
            "shiftName": "DS08-cancel",
            "openTime": cancel_stamp(cancel_now + timedelta(days=2)),
            "closeTime": cancel_stamp(cancel_now + timedelta(days=3)),
        },
    )["id"]
    admin.call("POST", f"/admin/shifts/{cancelled_shift}/cancel", {"reason": " "}, expected=400)
    admin.call("POST", f"/admin/shifts/{cancelled_shift}/cancel", {"reason": "Schedule adjusted"})
    assert public_shifts()[cancelled_shift]["status"] == "CANCELLED"
    assert (
        mysql(
            args.project,
            f"SELECT COUNT(*) FROM scheduled_jobs WHERE target_id='{cancelled_shift}' AND status='PENDING'",
        ).strip()
        == "0"
    )
    assert any(
        row.get("target_entity_id") == cancelled_shift
        for row in admin.call("GET", "/admin/audit?action=SHIFT_CANCELLED")
    )
    print(
        "PASS DS-08: public manual and scheduled close status, cancel shift, 503 retry, 422 intervention, stable idempotency key",
        flush=True,
    )

    # DS-09
    with sv2.sse() as live:
        event(live, "ready")
        assert (
            admin.call("POST", "/admin/accounts/sv02/lock", {"reason": "Session revocation test"})["status"] == "LOCKED"
        )
        event(live, "session-ended")
        sv2.call("GET", "/auth/me", expected=401)
    admin.call("POST", "/admin/accounts/admin02/lock", {"reason": "Last-admin test"})
    admin.call("POST", "/admin/accounts/admin01/lock", {"reason": "Must fail"}, expected=409)
    admin2.call("GET", "/admin/accounts", expected=401)
    unlocked = admin.call("POST", "/admin/accounts/sv02/unlock", {"reason": "Restore after lock test"})
    assert unlocked["status"] == "ACTIVE" and unlocked["account_id"] == "sv02"
    sv2.login(STUDENT_USERNAMES[1])
    updated_roles = admin.call("PUT", "/admin/accounts/sv02/roles", {"roles": ["STUDENT", "LECTURER"]})
    assert set(updated_roles["roles"].split(",")) == {"STUDENT", "LECTURER"}
    sv2.call("GET", "/auth/me", expected=401)
    sv2.login(STUDENT_USERNAMES[1])
    assert any(row["title"] == "Vai trò tài khoản đã thay đổi" for row in sv2.call("GET", "/notifications"))
    admin.call("PUT", "/admin/accounts/sv02/roles", {"roles": ["STUDENT"]})
    sv2.login(STUDENT_USERNAMES[1])
    print("PASS DS-09: revoke persisted session and SSE, keep one active admin", flush=True)

    # DS-10
    logs = admin.call("GET", "/admin/audit")
    assert any(
        row.get("new_data_value", {}).get("score") == "[MASKED]"
        for row in logs
        if isinstance(row.get("new_data_value"), dict)
    )
    assert "append-only" in mysql(args.project, "UPDATE audit_logs SET outcome='EDITED' LIMIT 1", allowed=1)
    assert "append-only" in mysql(args.project, "DELETE FROM audit_logs LIMIT 1", allowed=1)
    count = mysql(
        args.project,
        "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema=DATABASE() AND table_name<>'flyway_schema_history'",
    )
    assert count.strip() == "30"
    print("PASS DS-10: masked audit, immutable triggers, 30 business tables", flush=True)

    now = datetime.now(VIETNAM)
    milestones = (
        "proposalStart",
        "proposalEnd",
        "approvalEnd",
        "registrationStart",
        "registrationEnd",
        "reportDeadline",
        "defenseDate",
        "resultPublishDate",
    )
    dates = {
        key: (now + timedelta(days=index + 1)).strftime("%Y-%m-%dT%H:%M:%S") for index, key in enumerate(milestones)
    }
    period_input = {"name": "Next research period", "academicYear": "2026–2027", **dates}
    dean.call("POST", "/periods", {**period_input, "proposalEnd": dates["proposalStart"]}, expected=422)
    published = dean.call("POST", "/periods", period_input, expected=201)
    new_period = published["id"]
    assert published["period_id"] == new_period and published["period_name"] == period_input["name"]
    assert anonymous.call("GET", "/periods/current")["period_id"] == new_period
    assert any(
        row["title"] == "Đã công bố đợt nghiên cứu" and row["content"] == period_input["name"]
        for row in sv.call("GET", "/notifications")
    )
    assert any(
        row["title"] == "Đã công bố đợt nghiên cứu" and row["content"] == period_input["name"]
        for row in gv.call("GET", "/notifications")
    )
    assert (
        int(
            mysql(
                args.project, f"SELECT COUNT(*) FROM scheduled_jobs WHERE target_id='{new_period}' AND status='PENDING'"
            ).strip()
        )
        >= 5
    )
    assert winner.call("GET", "/workspaces/current", expected=204) is None
    assert winner.call("GET", "/workspaces/shortcut")["topic_id"] == "topic-slot"
    other_shortcut = outsider.call("GET", "/workspaces/shortcut", expected=(200, 204))
    assert other_shortcut is None or other_shortcut["topic_id"] != "topic-slot"
    assert winner.call("GET", workspace)["topic"]["topic_id"] == "topic-slot"
    print(
        "PASS current period: publishing switches the calendar while enrolled members can still open the previous workspace",
        flush=True,
    )

    # Optional 6.3: UC 3.4 & UC 3.27 (anonymous & authenticated error reports + admin triage)
    anon_err = anonymous.call(
        "POST",
        "/error-reports",
        {
            "senderEmail": "guest@uet.demo",
            "title": "Guest bug report",
            "errorDescription": "Page layout overlap on 320px",
        },
    )["id"]
    sv_err = sv.call(
        "POST",
        "/error-reports",
        {"title": "Attachment upload hint", "errorDescription": "Need clearer size hint"},
        file=FILE,
    )["id"]
    err_list = admin.call("GET", "/admin/error-reports?status=NEW")
    assert {anon_err, sv_err}.issubset({row["report_id"] for row in err_list})
    admin.call("POST", f"/admin/error-reports/{anon_err}/take")
    admin.call("POST", f"/admin/error-reports/{anon_err}/resolve", {"resolution": "Fixed in CSS responsive grid"})
    admin.call("POST", f"/admin/error-reports/{sv_err}/reject", {"reason": "Duplicate enhancement request"})
    resolved_rows = admin.call("GET", "/admin/error-reports?status=RESOLVED")
    assert any(
        row["report_id"] == anon_err and row["admin_resolution"] == "Fixed in CSS responsive grid"
        for row in resolved_rows
    )
    print("PASS UC 3.4 & 3.27: anonymous and authenticated error reports, admin take/resolve/reject", flush=True)

    # Optional 6.3: NFR 6 (dynamic system_configs view & update with audit trail)
    cfgs = admin.call("GET", "/admin/configs")
    assert all(row["data_type"] != "COUNTER" for row in cfgs)
    assert any(row["config_key"] == "auth_max_failed_attempts" for row in cfgs)
    updated_cfg = admin.call("PUT", "/admin/configs/auth_lockout_minutes", {"value": "35"})
    assert updated_cfg["config_value"] == "35"
    admin.call("PUT", "/admin/configs/auth_lockout_minutes", {"value": "not-a-number"}, expected=400)
    admin.call("PUT", "/admin/configs/auth_lockout_minutes", {"value": "30"})
    assert any(
        row["action_name"] == "SYSTEM_CONFIG_UPDATED"
        for row in admin.call("GET", "/admin/audit?action=SYSTEM_CONFIG_UPDATED")
    )
    print("PASS NFR 6: dynamic system_configs listing, validation, update and audit", flush=True)

    # Optional 6.3: UC 3.23 (Dean period summary, CSV/JSON report export, and SUMMARIZED transition)
    summary = dean.call("GET", "/periods/period-results/summary")
    assert summary["can_summarize"] and summary["open_appeals"] == 0 and summary["evaluated_topics"] >= 1, summary
    report_csv = dean.call("GET", "/periods/period-results/report?format=csv&metrics=topics&metrics=scores")
    assert isinstance(report_csv, bytes) and b"NCKH-" in report_csv, report_csv[:200]
    assert any(
        row["action_name"] == "PERIOD_REPORT_EXPORTED" and row["target_entity_id"] == "period-results"
        for row in admin.call("GET", "/admin/audit?action=PERIOD_REPORT_EXPORTED")
    )
    finalized = dean.call("POST", "/periods/period-results/summarize")
    assert finalized["period"]["status"] == "SUMMARIZED" and not finalized["can_summarize"]
    dean.call("POST", "/periods/period-results/summarize", expected=409)
    assert any(
        row["action_name"] == "PERIOD_SUMMARIZED" and row["target_entity_id"] == "period-results"
        for row in admin.call("GET", "/admin/audit?action=PERIOD_SUMMARIZED")
    )
    print("PASS UC 3.23: Dean period summary, report export, and transition to SUMMARIZED", flush=True)

    # UC 3.9 & UC 3.26: Student evaluation results + Admin RBAC block + targeted role notification
    student_results = sv.call("GET", "/evaluations/results")
    assert isinstance(student_results, list)
    admin.call("GET", "/evaluations/topics/topic-appeal/result", expected=403)
    targeted_notice = admin.call(
        "POST",
        "/notifications",
        {
            "title": "Targeted student notice",
            "content": "For students only",
            "channel": "WEB",
            "targetRoles": ["STUDENT"],
        },
    )["id"]
    assert any(row["notification_id"] == targeted_notice for row in sv.call("GET", "/notifications"))
    assert all(row["notification_id"] != targeted_notice for row in gv.call("GET", "/notifications"))
    print("PASS UC 3.9 & 3.26: evaluation results RBAC gating and targeted role notifications", flush=True)

    # Startup Recovery B3: due IN_PROGRESS job recovers to COMPLETED on backend restart
    recovery_job = str(uuid4())
    mysql(
        args.project,
        (
            "INSERT INTO scheduled_jobs(job_id,job_type,target_id,scheduled_at,status,schedule_version) "
            f"VALUES('{recovery_job}','PERIOD_REFRESH','period-registration',NOW(3) - INTERVAL 1 MINUTE,'IN_PROGRESS',0)"
        ),
    )
    restart = subprocess.run(
        ["docker", "compose", "-p", args.project, "restart", "backend"], capture_output=True, text=True, timeout=60
    )
    assert restart.returncode == 0, restart.stderr
    health_url = args.url.rstrip("/") + "/actuator/health"

    def healthy():
        try:
            with build_opener().open(Request(health_url, headers={"Accept": "application/json"}), timeout=5) as res:
                return json.loads(res.read()).get("status") == "UP"
        except Exception:
            return False

    wait_for(healthy, timeout=60)
    wait_for(
        lambda: (
            mysql(args.project, f"SELECT status FROM scheduled_jobs WHERE job_id='{recovery_job}'").strip()
            == "COMPLETED"
        ),
        timeout=30,
    )
    print("PASS Startup Recovery B3: interrupted IN_PROGRESS scheduled job recovered to COMPLETED", flush=True)


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("--url", default="http://127.0.0.1:8180")
    parser.add_argument("--mailpit", default="http://127.0.0.1:8125")
    parser.add_argument("--wiremock", default="http://127.0.0.1:8192")
    parser.add_argument("--project", default="nckh-qa")
    run(parser.parse_args())
