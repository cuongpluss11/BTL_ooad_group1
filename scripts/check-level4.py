"""Level 4 security verification (SEC-01..SEC-05) against an isolated TLS 1.3 NCKH Docker Compose stack."""

import argparse
from http.cookiejar import CookieJar
import json
import socket
import ssl
import subprocess
import time
from urllib.error import HTTPError
from urllib.parse import urlparse
from urllib.request import HTTPCookieProcessor, HTTPSHandler, Request, build_opener
from uuid import uuid4

DEMO_PASSWORD = "Demo@123456"
STUDENT_USERNAMES = ("24020052", "24020196", "24020214")
PDF_SAMPLE = (
    b"%PDF-1.4\n1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n"
    b"2 0 obj\n<< /Type /Pages /Count 0 /Kids [] >>\nendobj\n%%EOF\n"
)
SPOOFED_PDF = b"MZ\x90\x00\x03\x00\x00\x00not-a-real-pdf-header"
EICAR = b"X5O!P%@AP[4\\PZX54(P^)7CC)7}$EICAR-STANDARD-ANTIVIRUS-TEST-FILE!$H+H*"


def insecure_tls_context():
    ctx = ssl.create_default_context()
    ctx.check_hostname = False
    ctx.verify_mode = ssl.CERT_NONE
    return ctx


class Client:
    def __init__(self, base):
        self.base = base
        self.ctx = insecure_tls_context()
        self.opener = build_opener(HTTPCookieProcessor(CookieJar()), HTTPSHandler(context=self.ctx))
        self.csrf = None
        self.last_headers = None

    def login(self, username, password=DEMO_PASSWORD, expected=200):
        return self.call("POST", "/auth/login", {"username": username, "password": password}, expected=expected)

    def call(
        self,
        method,
        path,
        data=None,
        *,
        expected=200,
        include_csrf=True,
        file=None,
        filename="demo.pdf",
    ):
        headers = {"Accept": "application/json"}
        body = None
        if method != "GET" and include_csrf:
            if not self.csrf:
                self.csrf = self.call("GET", "/auth/csrf")["token"]
            headers["X-CSRF-TOKEN"] = self.csrf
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
            self.last_headers = response.headers
            raw = response.read()
            actual = response.status
            allowed = (expected,) if isinstance(expected, int) else expected
            assert actual in allowed, f"{method} {path}: expected {expected}, got {actual}: {raw[:400]!r}"
            if not raw:
                return None
            return json.loads(raw) if "json" in response.headers.get("Content-Type", "") else raw

    def sse(self):
        return self.opener.open(
            Request(self.base + "/notifications/stream", headers={"Accept": "text/event-stream"}), timeout=12
        )


def read_sse_event(stream, name):
    current = None
    for _ in range(180):
        line = stream.readline().decode().strip()
        if not line and current is None:
            continue
        if line.startswith("event:"):
            current = line[6:].strip()
        elif current == name and line.startswith("data:"):
            return line[5:].strip()
        elif not line:
            current = None
    raise AssertionError(f"SSE did not deliver event {name}")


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
        "nckh-l4",
        sql,
    ]
    result = subprocess.run(command, capture_output=True, text=True, timeout=30)
    assert result.returncode == allowed, result.stderr
    return result.stdout if allowed == 0 else result.stderr


def run(args):
    parsed = urlparse(args.url)
    host = parsed.hostname or "127.0.0.1"
    port = parsed.port or 8180
    base = args.url.rstrip("/") + "/api/v1"

    # ------------------------------------------------------------------
    # SEC-05: TLS 1.3 only, HttpOnly + Secure cookie, CSRF 403
    # ------------------------------------------------------------------
    ctx_13 = ssl.SSLContext(ssl.PROTOCOL_TLS_CLIENT)
    ctx_13.check_hostname = False
    ctx_13.verify_mode = ssl.CERT_NONE
    ctx_13.minimum_version = ssl.TLSVersion.TLSv1_3
    ctx_13.maximum_version = ssl.TLSVersion.TLSv1_3
    with socket.create_connection((host, port), timeout=10) as raw_sock:
        with ctx_13.wrap_socket(raw_sock, server_hostname=host) as tls_sock:
            negotiated = tls_sock.version()
            cipher = tls_sock.cipher()[0]
            assert negotiated == "TLSv1.3", negotiated

    ctx_12 = ssl.SSLContext(ssl.PROTOCOL_TLS_CLIENT)
    ctx_12.check_hostname = False
    ctx_12.verify_mode = ssl.CERT_NONE
    ctx_12.maximum_version = ssl.TLSVersion.TLSv1_2
    tls12_rejected = False
    try:
        with socket.create_connection((host, port), timeout=10) as raw_sock:
            with ctx_12.wrap_socket(raw_sock, server_hostname=host):
                pass
    except ssl.SSLError:
        tls12_rejected = True
    assert tls12_rejected, "TLSv1.2 connection must be rejected when server enforces TLSv1.3"

    admin = Client(base)
    admin.login("admin01")
    set_cookies = admin.last_headers.get_all("Set-Cookie") or []
    session_cookies = [c for c in set_cookies if "HttpOnly" in c and "Secure" in c]
    assert session_cookies, f"Expected HttpOnly+Secure cookie, got: {set_cookies}"

    # State-changing POST without X-CSRF-TOKEN must return 403
    admin.call(
        "POST",
        "/notifications",
        {"title": "CSRF test", "content": "Should fail", "channel": "WEB"},
        expected=403,
        include_csrf=False,
    )
    print(
        f"PASS SEC-05: negotiated={negotiated} ({cipher}), TLSv1.2 rejected, "
        "Set-Cookie has HttpOnly+Secure, missing X-CSRF-TOKEN -> 403",
        flush=True,
    )

    # ------------------------------------------------------------------
    # SEC-01: Brute-force 5 attempts/5 min -> 30-min lock + Admin alert
    # ------------------------------------------------------------------
    t0 = time.monotonic()
    brute = Client(base)
    failed_body = None
    for _ in range(5):
        failed_body = brute.login(STUDENT_USERNAMES[2], "wrong-pass", expected=401)
    assert brute.login(STUDENT_USERNAMES[2], DEMO_PASSWORD, expected=401) == failed_body
    for _ in range(5):
        assert brute.login("unknown_sec01_user", "wrong-pass", expected=401) == failed_body

    lock_info = (
        mysql(
            args.project,
            "SELECT failed_login_attempts, TIMESTAMPDIFF(MINUTE, NOW(), locked_until) FROM accounts WHERE account_id='sv03'",
        )
        .strip()
        .split("\t")
    )
    assert lock_info[0] == "5" and int(lock_info[1]) in (29, 30), lock_info
    admin_notifs = admin.call("GET", "/notifications")
    assert any("đăng nhập" in row["title"] for row in admin_notifs), admin_notifs
    alert_elapsed = time.monotonic() - t0
    assert alert_elapsed <= 60.0, alert_elapsed
    print(
        f"PASS SEC-01: uniform 401, 5 failures -> {lock_info[1]}-min lockout, "
        f"admin alert delivered in {alert_elapsed:.2f}s (<= 60s)",
        flush=True,
    )

    # ------------------------------------------------------------------
    # SEC-02: RBAC matrix across all roles + no sensitive data leakage
    # ------------------------------------------------------------------
    anon = Client(base)
    sv1 = Client(base)
    sv2 = Client(base)
    gv1 = Client(base)
    hd1 = Client(base)
    dean = Client(base)
    sv1.login(STUDENT_USERNAMES[0])
    sv2.login(STUDENT_USERNAMES[1])
    gv1.login("gv01")
    hd1.login("hd01")
    dean.login("dean01")

    # Upload CV for sv2 to test cross-student isolation
    sv2.call("PUT", "/profile", {"phoneNumber": "0900000022"}, file=PDF_SAMPLE, filename="sv2-cv.pdf")
    sv2_cv = sv2.call("GET", "/profile")["cv_file_id"]

    # Unauthorized checks across roles
    anon.call("GET", "/profile", expected=401)
    anon.call("GET", "/admin/accounts", expected=401)
    sv1.call("GET", "/admin/accounts", expected=403)
    sv1.call("POST", "/periods", {}, expected=403)
    sv1.call("GET", f"/profile/cv/{sv2_cv}/preview", expected=404)
    gv1.call("GET", "/admin/accounts", expected=403)
    gv1.call("POST", "/evaluations/topics/topic-pending/approve", expected=403)
    gv1.call("PUT", "/evaluations/topics/topic-defense", {"score": 9.0, "comment": "Self"}, expected=403)
    hd1.call("GET", "/admin/accounts", expected=403)
    hd1.call("POST", "/periods", {}, expected=403)
    dean.call("GET", "/admin/accounts", expected=403)
    dean.call("POST", "/admin/shifts/shift-demo/close", expected=403)
    admin.call("GET", "/evaluations/topics/topic-appeal/result", expected=403)

    # Unpublished score hidden & no password_hash leakage
    for client in (anon, sv1, admin):
        topic = client.call("GET", "/topics/topic-defense")
        assert "final_defense_score" not in topic, topic
        serialized = json.dumps(topic)
        assert "password_hash" not in serialized and "passwordHash" not in serialized

    denied_logs = admin.call("GET", "/admin/audit?action=ACCESS_DENIED")
    unauth_logs = admin.call("GET", "/admin/audit?action=UNAUTHENTICATED_ACCESS")
    assert len(denied_logs) >= 5, len(denied_logs)
    assert len(unauth_logs) >= 2, len(unauth_logs)
    print(
        f"PASS SEC-02: RBAC matrix enforced across 6 actor roles (13 checks 401/403/404), "
        f"0 score/password leaks, audit ACCESS_DENIED={len(denied_logs)}, UNAUTHENTICATED={len(unauth_logs)}",
        flush=True,
    )

    # ------------------------------------------------------------------
    # SEC-03: Malware, spoofed magic bytes, .exe & ClamAV fail-closed 503
    # ------------------------------------------------------------------
    sv1.call("PUT", "/profile", {"phoneNumber": "0900000011"}, file=PDF_SAMPLE, filename="clean.pdf")
    clean_cv_id = sv1.call("GET", "/profile")["cv_file_id"]

    sv1.call("PUT", "/profile", file=b"MZ-binary", filename="malware.exe", expected=422)
    sv1.call("PUT", "/profile", file=SPOOFED_PDF, filename="spoofed.pdf", expected=422)
    sv1.call("PUT", "/profile", file=EICAR, filename="eicar.txt", expected=422)
    assert sv1.call("GET", "/profile")["cv_file_id"] == clean_cv_id
    malware_logs = admin.call("GET", "/admin/audit?action=FILE_MALWARE_BLOCKED")
    assert malware_logs, "Expected FILE_MALWARE_BLOCKED audit log"

    # Stop ClamAV and verify fail-closed 503 + zero leftover .upload temp files
    stop = subprocess.run(
        ["docker", "compose", "-p", args.project, "stop", "clamav"],
        capture_output=True,
        text=True,
        timeout=30,
    )
    assert stop.returncode == 0, stop.stderr
    sv1.call("PUT", "/profile", file=PDF_SAMPLE, filename="during-outage.pdf", expected=503)
    assert sv1.call("GET", "/profile")["cv_file_id"] == clean_cv_id
    leftover = subprocess.run(
        [
            "docker",
            "compose",
            "-p",
            args.project,
            "exec",
            "-T",
            "backend",
            "sh",
            "-c",
            "find /var/nckh/files -name '*.upload' | wc -l",
        ],
        capture_output=True,
        text=True,
        timeout=20,
    )
    assert leftover.returncode == 0 and leftover.stdout.strip() == "0", leftover.stdout
    print(
        "PASS SEC-03: .exe/spoofed-PDF/EICAR blocked (422 + FILE_MALWARE_BLOCKED); "
        "ClamAV stopped -> fail-closed 503, 0 leftover .upload temp files",
        flush=True,
    )

    # ------------------------------------------------------------------
    # SEC-04: Immediate session/SSE revocation & immutable audit_logs
    # ------------------------------------------------------------------
    with sv2.sse() as live:
        read_sse_event(live, "ready")
        locked = admin.call("POST", "/admin/accounts/sv02/lock", {"reason": "SEC-04 revocation test"})
        assert locked["status"] == "LOCKED", locked
        read_sse_event(live, "session-ended")
        sv2.call("GET", "/auth/me", expected=401)

    upd_err = mysql(args.project, "UPDATE audit_logs SET outcome='TAMPERED' LIMIT 1", allowed=1)
    del_err = mysql(args.project, "DELETE FROM audit_logs LIMIT 1", allowed=1)
    assert "append-only" in upd_err and "append-only" in del_err, (upd_err, del_err)
    print(
        "PASS SEC-04: admin lock immediately closed SSE (session-ended) & revoked HTTP (401); "
        "MySQL triggers rejected UPDATE/DELETE on audit_logs (SQLSTATE 45000)",
        flush=True,
    )


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("--url", default="https://127.0.0.1:8180")
    parser.add_argument("--project", default="nckh-level4")
    run(parser.parse_args())
