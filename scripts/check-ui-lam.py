"""UI-07, UI-08, UI-15 (Nguyễn Tuấn Lâm): Playwright Chrome trên stack QA độc lập nckh-qa-lam.

python -X utf8 scripts/check-ui-lam.py --port 8184 --out docs/kiem-thu/evidence/member-lam
"""

import argparse
import json
import runpy
import sys
import tempfile
import time
from pathlib import Path

from playwright.sync_api import sync_playwright

demo = runpy.run_path(str(Path(__file__).with_name("check-demo.py")))
STUDENT_1 = "24020052"  # sv01 (có topic-report, topic-appeal)
STUDENT_2 = "24020196"  # sv02 (dùng để chiếm suất cuối topic-slot thành FULL_QUOTA)
STUDENT_3 = "24020214"  # sv03 (chưa thuộc đề tài nào, dùng kiểm tra double-submit UI-08)
LECTURER = "gv01"
PASSWORD = demo["DEMO_PASSWORD"]


def make_pdf(size_bytes=None, color_rgb="0.15 0.45 0.85"):
    """PDF hợp lệ 1 trang tô màu để nhận diện trực tiếp trong khung xem trước CV."""
    stream = f"{color_rgb} rg 0 0 420 260 re f 0 0 0 rg BT /F1 20 Tf 30 130 Td (NCKH LAM CV TEST) Tj ET".encode()
    objects = [
        b"<</Type/Catalog/Pages 2 0 R>>",
        b"<</Type/Pages/Kids[3 0 R]/Count 1>>",
        b"<</Type/Page/Parent 2 0 R/MediaBox[0 0 420 260]/Resources<</Font<</F1 5 0 R>>>>/Contents 4 0 R>>",
        b"<</Length %d>>stream\n%s\nendstream" % (len(stream), stream),
        b"<</Type/Font/Subtype/Type1/BaseFont/Helvetica>>",
    ]
    data, offsets = b"%PDF-1.4\n", []
    for idx, body in enumerate(objects, 1):
        offsets.append(len(data))
        data += b"%d 0 obj\n%s\nendobj\n" % (idx, body)
    xref = b"".join(b"%010d 00000 n \n" % off for off in offsets)
    pdf = data + b"xref\n0 %d\n0000000000 65535 f \n" % (len(objects) + 1) + xref
    pdf += b"trailer<</Size %d/Root 1 0 R>>\nstartxref\n%d\n%%%%EOF\n" % (len(objects) + 1, len(data))
    if size_bytes and len(pdf) < size_bytes:
        # Pad with PDF comments before %%EOF to remain a valid PDF with exact size.
        marker = b"%%EOF\n"
        pad_len = size_bytes - len(pdf)
        padding = (b"%" + b"A" * 78 + b"\n") * (pad_len // 80)
        rem = pad_len - len(padding)
        if rem > 1:
            padding += b"%" + b"A" * (rem - 2) + b"\n"
        elif rem == 1:
            padding += b"\n"
        pdf = pdf[: -len(marker)] + padding + marker
    return pdf


class Recorder:
    def __init__(self, page):
        self.console_errors = []
        self.page_errors = []
        self.http_500 = []
        self.http_errors = []
        page.on("pageerror", lambda err: self.page_errors.append(str(err)))
        page.on("console", lambda msg: self.console_errors.append(msg.text) if msg.type == "error" else None)

        def on_response(resp):
            if resp.status >= 500:
                self.http_500.append({"url": resp.url, "status": resp.status})
            elif resp.status >= 400:
                self.http_errors.append({"url": resp.url, "status": resp.status})

        page.on("response", on_response)

    def snapshot(self):
        return {
            "console_errors": list(self.console_errors),
            "page_errors": list(self.page_errors),
            "http_500": list(self.http_500),
            "http_4xx": list(self.http_errors),
        }


def ui_login(page, base_url, username, password=PASSWORD):
    page.goto(base_url, wait_until="networkidle")
    page.wait_for_selector('.sign-in-fields input[name="username"]', timeout=15000)
    page.fill('.sign-in-fields input[name="username"]', username)
    page.fill('.sign-in-fields input[name="password"]', password)
    page.click('.sign-in-fields button[type="submit"]')
    page.wait_for_selector("#logout", state="attached", timeout=15000)
    page.wait_for_load_state("networkidle")


def ui_logout(page):
    page.locator("#logout").click()
    page.wait_for_selector('.sign-in-fields input[name="username"]', timeout=15000)
    page.wait_for_load_state("networkidle")
    time.sleep(0.3)


def go(page, target_hash):
    page.evaluate(
        """hash => {
          if (location.hash !== hash) {
            document.querySelector("main").firstElementChild?.setAttribute("data-cu", "");
            location.hash = hash;
          }
        }""",
        target_hash,
    )
    page.wait_for_function("() => !document.querySelector('main .loading, main > [data-cu]')", timeout=15000)
    page.wait_for_load_state("networkidle")
    page.wait_for_timeout(300)


def run_ui07(page, base_url, shots, fixtures):
    result = {}
    ui_login(page, base_url, STUDENT_1)
    go(page, "#profile")
    page.wait_for_selector("h1", timeout=10000)
    time.sleep(0.3)

    # Kiểm tra trường học vụ chỉ đọc (không có input chỉnh sửa cho MSSV/Lớp/GPA/CPA)
    academic_inputs = page.evaluate("""() => {
      const names = [...document.querySelectorAll('main form input, main form textarea, main form select')].map(e => e.name);
      const dtLabels = [...document.querySelectorAll('main dl.details dt')].map(e => e.textContent.trim());
      return { formFields: names, readOnlyLabels: dtLabels };
    }""")
    result["academic_fields"] = academic_inputs
    assert set(academic_inputs["readOnlyLabels"]) >= {"Mã sinh viên", "Lớp", "Khóa", "GPA", "CPA"}, academic_inputs
    for forbidden in ("studentCode", "student_code", "className", "class_name", "gpa", "cpa", "academicYear"):
        assert forbidden not in academic_inputs["formFields"], f"Academic field editable: {forbidden}"

    # Lưu thông tin tự khai
    page.locator('input[name="phoneNumber"]').fill("0912345678")
    page.locator('input[name="skills"]').fill("Java, Spring Boot, SQL")
    page.locator('input[name="researchInterests"]').fill("LLM, Verification")
    page.locator('textarea[name="experiences"]').fill("Kinh nghiem tu khai UI-07")
    page.get_by_role("button", name="Lưu hồ sơ").click()
    page.wait_for_function(
        "() => document.querySelector('#toast')?.textContent.includes('Đã cập nhật hồ sơ')", timeout=10000
    )
    page.wait_for_load_state("networkidle")
    page.wait_for_timeout(300)

    # Đồng bộ học vụ từ Mock Trường
    page.get_by_role("button", name="Đồng bộ từ Nhà trường").click()
    page.wait_for_function(
        "() => document.querySelector('#toast')?.textContent.includes('Đã đồng bộ thông tin học vụ')",
        timeout=15000,
    )
    page.wait_for_function(
        """() => [...document.querySelectorAll('main dl.details > div')]
            .some(d => d.querySelector('dt')?.textContent.trim() === 'GPA' && d.querySelector('dd')?.textContent.trim() !== '—')""",
        timeout=15000,
    )
    page.wait_for_load_state("networkidle")
    toast_text = page.locator("#toast").text_content() or ""
    result["sync_toast"] = toast_text.strip()

    # Kiểm tra dữ liệu tự khai vẫn giữ nguyên và GPA/CPA được đồng bộ từ Mock Trường
    synced_details = page.evaluate("""() => {
      const pairs = {};
      document.querySelectorAll('main dl.details > div').forEach(div => {
        const k = div.querySelector('dt')?.textContent.trim();
        const v = div.querySelector('dd')?.textContent.trim();
        if (k) pairs[k] = v;
      });
      return pairs;
    }""")
    result["synced_details"] = synced_details
    result["self_fields_preserved"] = {
        "phoneNumber": page.locator('input[name="phoneNumber"]').input_value(),
        "skills": page.locator('input[name="skills"]').input_value(),
        "researchInterests": page.locator('input[name="researchInterests"]').input_value(),
        "experiences": page.locator('textarea[name="experiences"]').input_value(),
    }
    assert result["self_fields_preserved"]["skills"] == "Java, Spring Boot, SQL"
    assert result["self_fields_preserved"]["experiences"] == "Kinh nghiem tu khai UI-07"
    assert synced_details.get("GPA") not in (None, "", "—"), synced_details
    page.screenshot(path=str(shots / "UI-07-profile-sync.png"), full_page=True)

    # Tải lên CV PDF <= 5 MB và xem trước trực tiếp
    page.locator('main input[type="file"]').set_input_files(str(fixtures["valid_cv"]))
    with page.expect_response(
        lambda r: r.request.method == "PUT" and "/api/v1/profile" in r.url and r.status == 200,
        timeout=20000,
    ):
        page.get_by_role("button", name="Lưu hồ sơ").click()
    page.get_by_role("button", name="Xem trước CV").wait_for(state="visible", timeout=15000)
    page.wait_for_load_state("networkidle")
    page.wait_for_timeout(400)

    preview_statuses = []

    def track_preview(resp):
        if "/profile/cv/" in resp.url and "/preview" in resp.url:
            preview_statuses.append(
                {"url": resp.url, "status": resp.status, "content_type": resp.headers.get("content-type")}
            )

    page.on("response", track_preview)
    page.get_by_role("button", name="Xem trước CV").click()
    page.wait_for_selector("dialog[open] iframe.cv-preview", timeout=10000)
    page.wait_for_timeout(1200)
    iframe_src = page.locator("dialog[open] iframe.cv-preview").get_attribute("src")
    result["cv_preview"] = {"src": iframe_src, "responses": preview_statuses}
    assert any(r["status"] == 200 for r in preview_statuses), preview_statuses
    page.screenshot(path=str(shots / "UI-07-cv-preview.png"))
    page.locator("#close-dialog").click()
    page.remove_listener("response", track_preview)
    return result


def run_ui08(page, base_url, api_base, shots):
    result = {}
    # Chuẩn bị đề tài topic-slot (NCKH-001, max_quota=1) thành FULL_QUOTA bằng sv02 + gv01
    sv2 = demo["Client"](api_base)
    sv2.login(STUDENT_2)
    # Cho phép tái chạy sạch khi UI-08 chạy lần đầu; nếu đã có đăng ký thì lấy lại id
    reg = sv2.call("POST", "/registrations/topics/topic-slot", {}, key="ui08-setup-slot", expected=(200, 201))
    gv = demo["Client"](api_base)
    gv.login(LECTURER)
    reg_status = reg.get("status", "")
    if reg_status == "PENDING":
        gv.call("POST", f"/registrations/{reg['registrationId']}/approve", {})

    # Đăng nhập STUDENT_3 (chưa có đề tài nào) để kiểm tra cảnh báo FULL_QUOTA và chống bấm đúp
    ui_logout(page)
    ui_login(page, base_url, STUDENT_3)

    # 1. Mở đề tài FULL_QUOTA bằng STUDENT_3 trên UI
    go(page, "#topic/topic-slot")
    page.wait_for_selector("main h1", timeout=10000)
    time.sleep(0.4)
    body_text = page.locator("main").inner_text()
    reg_btn_count = page.locator("main").get_by_role("button", name="Đăng ký đề tài").count()
    reg_exc_count = page.locator("main").get_by_role("button", name="Đăng ký ngoại lệ").count()
    result["full_quota"] = {
        "has_warning_heading": "Đề tài đã đủ chỉ tiêu" in body_text,
        "has_warning_desc": "tạm ngừng nhận đăng ký mới" in body_text,
        "register_button_count": reg_btn_count,
        "exception_button_count": reg_exc_count,
    }
    page.screenshot(path=str(shots / "UI-08-full-quota.png"), full_page=True)

    # 2. Mở đề tài còn chỗ topic-other (NCKH-002), bấm đúp gửi đăng ký
    go(page, "#topic/topic-other")
    page.wait_for_selector("main h1", timeout=10000)
    time.sleep(0.3)

    posted_requests = []

    def track_reg(req):
        if req.method == "POST" and "/api/v1/registrations/topics/topic-other" in req.url:
            posted_requests.append({"url": req.url, "idempotency_key": req.headers.get("idempotency-key")})

    page.on("request", track_reg)

    page.get_by_role("button", name="Đăng ký đề tài").click()
    page.wait_for_selector("dialog[open] button[type='submit']", timeout=10000)

    # Kiểm tra trạng thái disabled ngay khi nhấn gửi và thử kích hoạt 2 click liên tiếp cực nhanh
    double_click_info = page.evaluate("""() => {
      const btn = document.querySelector("dialog[open] button[type='submit']");
      if (!btn) return { found: false };
      btn.click();
      const disabledAfterFirst = btn.disabled;
      btn.click();
      return { found: true, disabledAfterFirst, label: btn.textContent.trim() };
    }""")
    page.wait_for_selector("dialog[open]", state="hidden", timeout=15000)
    page.wait_for_load_state("networkidle")
    time.sleep(0.5)
    page.remove_listener("request", track_reg)

    # Xác nhận trên UI #registrations chỉ có 1 bản ghi cho NCKH-002
    go(page, "#registrations")
    page.wait_for_selector("main table tbody tr", timeout=10000)
    rows_nckh002 = page.locator("main table tbody tr").filter(has_text="NCKH-002").count()
    result["double_submit"] = {
        "ui_click": double_click_info,
        "network_requests": posted_requests,
        "registrations_rows_for_NCKH_002": rows_nckh002,
    }
    page.screenshot(path=str(shots / "UI-08-registrations-single.png"), full_page=True)
    return result


def submit_bad_file_in_form(page, form_locator, file_path):
    """Chọn tệp sai định dạng/quá cỡ, bấm submit và đọc phản hồi lỗi thực tế trên form + HTTP."""
    captured = []

    def on_resp(resp):
        if resp.request.method in ("POST", "PUT") and "/api/v1/" in resp.url:
            try:
                body = resp.text()
            except Exception:
                body = ""
            captured.append({"url": resp.url, "method": resp.request.method, "status": resp.status, "body": body[:300]})

    page.on("response", on_resp)
    form_locator.locator('input[type="file"]').set_input_files(str(file_path))
    submit_btn = form_locator.locator('button[type="submit"]')
    submit_btn.click()
    deadline = time.monotonic() + 25
    err_text = ""
    while time.monotonic() < deadline:
        err_loc = form_locator.locator(".error")
        if err_loc.count() and (err_loc.first.text_content() or "").strip():
            err_text = (err_loc.first.text_content() or "").strip()
            break
        toast_loc = page.locator("#toast[data-error='true']:not([hidden])")
        if captured and toast_loc.count():
            err_text = (toast_loc.first.text_content() or "").strip()
            break
        time.sleep(0.2)
    page.wait_for_timeout(300)
    page.remove_listener("response", on_resp)
    return {
        "file": file_path.name,
        "error_message": err_text,
        "submit_re_enabled": not submit_btn.is_disabled(),
        "http": captured[-1] if captured else None,
    }


def run_ui15(page, base_url, shots, fixtures):
    results = {}

    # 1. Hồ sơ SV (#profile, 24020052)
    ui_logout(page)
    ui_login(page, base_url, STUDENT_1)
    go(page, "#profile")
    page.wait_for_selector("main form", timeout=10000)
    profile_form = page.locator("main form").first
    results["profile_cv"] = [
        submit_bad_file_in_form(page, profile_form, fixtures["bad_exe"]),
        submit_bad_file_in_form(page, profile_form, fixtures["bad_sh"]),
        submit_bad_file_in_form(page, profile_form, fixtures["over_cv_6mb"]),
    ]
    page.screenshot(path=str(shots / "UI-15-profile-error.png"), full_page=True)

    # 2. Nộp báo cáo (#workspace/topic-report/reports, 24020052)
    go(page, "#workspace/topic-report/reports")
    page.wait_for_selector("main", timeout=10000)
    page.get_by_role("button", name="Nộp báo cáo").click()
    page.wait_for_selector("dialog[open] form", timeout=10000)
    report_form = page.locator("dialog[open] form")
    results["progress_report"] = [
        submit_bad_file_in_form(page, report_form, fixtures["bad_exe"]),
        submit_bad_file_in_form(page, report_form, fixtures["bad_sh"]),
        submit_bad_file_in_form(page, report_form, fixtures["over_52mb"]),
    ]
    page.screenshot(path=str(shots / "UI-15-report-error.png"))
    page.locator("#close-dialog").click()

    # 3. Khiếu nại điểm (#appeals, 24020052, topic-appeal)
    go(page, "#appeals")
    page.wait_for_selector("main", timeout=10000)
    page.get_by_role("button", name="Gửi khiếu nại").click()
    page.wait_for_selector("dialog[open] form", timeout=10000)
    page.locator("dialog[open] select[name='topic']").select_option("topic-appeal")
    page.locator("dialog[open] button[type='submit']").click()
    page.wait_for_selector("dialog[open] textarea[name='reason']", timeout=10000)
    appeal_form = page.locator("dialog[open] form")
    appeal_form.locator("textarea[name='reason']").fill("Kiem tra UI-15 tep khong hop le.")
    results["grade_appeal"] = [
        submit_bad_file_in_form(page, appeal_form, fixtures["bad_exe"]),
        submit_bad_file_in_form(page, appeal_form, fixtures["bad_sh"]),
        submit_bad_file_in_form(page, appeal_form, fixtures["over_52mb"]),
    ]
    page.screenshot(path=str(shots / "UI-15-appeal-error.png"))
    page.locator("#close-dialog").click()

    # 4. Tài liệu hướng dẫn (#workspace/topic-report/materials, gv01)
    ui_logout(page)
    ui_login(page, base_url, LECTURER)
    go(page, "#workspace/topic-report/materials")
    page.wait_for_selector("main", timeout=10000)
    page.get_by_role("button", name="Thêm tài liệu").click()
    page.wait_for_selector("dialog[open] form", timeout=10000)
    guidance_form = page.locator("dialog[open] form")
    results["guidance_doc"] = [
        submit_bad_file_in_form(page, guidance_form, fixtures["bad_exe"]),
        submit_bad_file_in_form(page, guidance_form, fixtures["bad_sh"]),
        submit_bad_file_in_form(page, guidance_form, fixtures["over_52mb"]),
    ]
    page.screenshot(path=str(shots / "UI-15-guidance-error.png"))
    page.locator("#close-dialog").click()

    return results


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--port", default="8184")
    parser.add_argument("--out", default="docs/kiem-thu/evidence/member-lam")
    args = parser.parse_args()

    base_url = f"http://127.0.0.1:{args.port}"
    api_base = base_url + "/api/v1"
    out_dir = Path(args.out)
    shots = out_dir / "screenshots"
    shots.mkdir(parents=True, exist_ok=True)

    with tempfile.TemporaryDirectory(prefix="nckh-ui-lam-") as tmp:
        tmp_path = Path(tmp)
        fixtures = {
            "valid_cv": tmp_path / "cv_lam_test.pdf",
            "bad_exe": tmp_path / "malware_test.exe",
            "bad_sh": tmp_path / "script_test.sh",
            "over_cv_6mb": tmp_path / "oversized_cv_6mb.pdf",
            "over_52mb": tmp_path / "oversized_52mb.pdf",
        }
        fixtures["valid_cv"].write_bytes(make_pdf())
        fixtures["bad_exe"].write_bytes(b"MZ\x90\x00fake-executable-test")
        fixtures["bad_sh"].write_bytes(b"#!/bin/sh\necho blocked\n")
        fixtures["over_cv_6mb"].write_bytes(make_pdf(6 * 1024 * 1024))
        fixtures["over_52mb"].write_bytes(make_pdf(52 * 1024 * 1024))

        report = {}
        with sync_playwright() as pw:
            browser = pw.chromium.launch(channel="chrome", headless=True)
            context = browser.new_context(viewport={"width": 1440, "height": 900}, locale="vi-VN")
            page = context.new_page()
            rec = Recorder(page)
            try:
                report["UI-07"] = run_ui07(page, base_url, shots, fixtures)
                report["UI-08"] = run_ui08(page, base_url, api_base, shots)
                report["UI-15"] = run_ui15(page, base_url, shots, fixtures)
            finally:
                report["telemetry"] = rec.snapshot()
                browser.close()

    (out_dir / "ui-raw.json").write_text(json.dumps(report, ensure_ascii=False, indent=2), encoding="utf-8")
    print(json.dumps(report, ensure_ascii=False, indent=2))


if __name__ == "__main__":
    sys.stdout.reconfigure(encoding="utf-8")
    main()
