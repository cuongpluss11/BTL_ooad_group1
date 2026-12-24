"""Browser checks for the isolated QA stack. Run from the repository root with Playwright."""

import json
from pathlib import Path
import time
from playwright.sync_api import sync_playwright

base = "http://127.0.0.1:8183"
images = Path("docs/kiem-thu/evidence/member-dung/screenshots")
images.mkdir(parents=True, exist_ok=True)
errors = []


def login(browser, name):
    page = browser.new_page(viewport={"width": 1440, "height": 950}, locale="vi-VN")
    page.set_default_timeout(10000)
    page.on("pageerror", lambda e: errors.append(str(e)))
    page.on("response", lambda r: errors.append(f"{r.status} {r.url}") if r.status >= 500 else None)
    page.goto(base)
    page.locator(".demo-accounts summary").first.click()
    page.locator("select[name=demo]").first.select_option(name)
    page.locator(".sign-in-fields form button").first.click()
    page.locator(".guest-landing").wait_for(state="detached")
    return page


def fixture(page, endpoint, rows):
    page.route("**/api/v1/" + endpoint, lambda r: r.fulfill(json=rows))


def reason(page, route, button, label, target=None):
    page.goto(base + "/#" + route)
    scope = page.locator("tr").filter(has_text=target) if target else page.locator("main")
    posts = []

    def track(req):
        if req.method in ("POST", "PUT", "DELETE", "PATCH"):
            posts.append(req.url)

    page.on("request", track)
    scope.get_by_role("button", name=button, exact=True).first.click()
    dialog = page.locator("dialog[open]")
    field = dialog.locator("[name=reason]")
    dialog.get_by_role("button", name="Xác nhận", exact=True).click()
    assert field.evaluate("e => e.validity.valueMissing") and dialog.is_visible()
    page.wait_for_timeout(200)
    assert not posts
    page.screenshot(path=images / ("UI-11-" + label + ".png"))
    page.locator("#close-dialog").click()
    page.remove_listener("request", track)
    print("UI-11", label, "required; 0 writes", flush=True)


with sync_playwright() as pw:
    browser = pw.chromium.launch(channel="chrome")
    gv = login(browser, "gv01")
    gv.goto(base + "/#supervision")
    for code, locked in [("NCKH-003", False), ("NCKH-001", True)]:
        card = gv.locator(".supervision-card").filter(has_text=code)
        card.get_by_role("button", name="Sửa thông tin bổ sung" if locked else "Cập nhật", exact=True).click()
        dialog = gv.locator("dialog[open]")
        for name in ("title", "description", "maxQuota"):
            field = dialog.locator("[name=" + name + "]")
            assert (not field.count() or not field.is_editable()) if locked else field.is_editable()
        assert dialog.locator("[name=selectionCriteria]").is_editable()
        assert dialog.locator("input[type=file]").count() == 1
        gv.screenshot(path=images / ("UI-10-" + code + ".png"))
        gv.locator("#close-dialog").click()
    print("UI-10 pending editable; approved core locked", flush=True)
    fixture(
        gv,
        "registrations/applicants",
        [
            dict(registration_id="qa-" + s, status=s, title="Đề tài kiểm thử", full_name="Sinh viên QA")
            for s in ["PENDING", "APPROVED"]
        ],
    )
    reason(gv, "applicants", "Từ chối", "applicant")
    reason(gv, "applicants", "Hủy phân công", "unassign")
    fixture(
        gv,
        "appointments/supervision",
        [
            dict(
                appointment_id="qa",
                status="PENDING",
                title="Lịch kiểm thử",
                start_time="2027-01-04T08:00:00",
                end_time="2027-01-04T09:00:00",
            )
        ],
    )
    reason(gv, "appointments", "Từ chối", "appointment")
    council = login(browser, "hd01")
    reason(council, "approvals", "Từ chối", "topic")
    admin = login(browser, "admin01")
    reason(admin, "accounts", "Khóa", "lock", "24020025")
    fixture(admin, "admin/error-reports*", [dict(report_id="qa", title="Báo lỗi kiểm thử", status="NEW")])
    reason(admin, "errorReports", "Từ chối", "error")
    fixture(admin, "admin/shifts", [dict(shift_id="qa", shift_name="Ca kiểm thử", status="UPCOMING")])
    reason(admin, "shifts", "Hủy ca", "shift")
    fixture(admin, "notifications/sent", [dict(notification_id="qa", title="Thông báo kiểm thử", is_revoked=False)])
    admin.goto(base + "/#announcements")
    admin.get_by_role("button", name="Thu hồi", exact=True).first.click()
    assert admin.locator("dialog[open]").get_by_role("button", name="Thu hồi", exact=True).is_visible()
    admin.screenshot(path=images / "UI-11-revoke.png")
    admin.locator("#close-dialog").click()
    student = login(browser, "24020025")
    student.goto(base + "/#registrations")
    admin.goto(base + "/#accounts")
    row = admin.locator("tr").filter(has_text="24020025")
    row.get_by_role("button", name="Khóa", exact=True).click()
    admin.locator("dialog [name=reason]").fill("Kiểm thử thu hồi phiên UI-13")
    start = time.monotonic()
    try:
        admin.locator("dialog").get_by_role("button", name="Xác nhận").click()
        student.locator(".guest-landing").first.wait_for()
        seconds = time.monotonic() - start
        message = student.get_by_text("Phiên đăng nhập đã được thu hồi.", exact=True).is_visible()
        student.screenshot(path=images / "UI-13.png")
        response = student.request.get(base + "/api/v1/auth/me")
        print(
            "UI-13", json.dumps(dict(seconds=seconds, revocation_message=message, auth_me=response.status)), flush=True
        )
        assert response.status == 401 and message
    finally:
        row.get_by_role("button", name="Mở khóa", exact=True).click()
        admin.locator("dialog [name=reason]").fill("Kết thúc kiểm thử UI-13")
        admin.locator("dialog").get_by_role("button", name="Xác nhận").click()
        row.get_by_role("button", name="Khóa", exact=True).wait_for()
    print("page errors and HTTP 5xx", errors)
    browser.close()
