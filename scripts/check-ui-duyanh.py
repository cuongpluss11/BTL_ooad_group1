"""UI-14, UI-16, UI-17, UI-18 (Tạ Duy Anh) bằng Playwright Chrome trên stack QA sạch nckh-qa-duyanh.

python -X utf8 scripts/check-ui-duyanh.py --port 8185 --out docs/kiem-thu/evidence/member-duyanh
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
PASSWORD = demo["DEMO_PASSWORD"]
PNG = demo["PNG"]


class Recorder:
    def __init__(self, page):
        self.console_errors = []
        self.page_errors = []
        self.http_500 = []
        self.http_4xx = []
        page.on("pageerror", lambda err: self.page_errors.append(str(err)))
        page.on("console", lambda msg: self.console_errors.append(msg.text) if msg.type == "error" else None)

        def on_response(resp):
            if resp.status >= 500:
                self.http_500.append({"url": resp.url, "status": resp.status})
            elif resp.status >= 400:
                self.http_4xx.append({"url": resp.url, "status": resp.status})

        page.on("response", on_response)

    def snapshot(self):
        guest_401 = [e for e in self.http_4xx if "/api/v1/auth/me" in e["url"] and e["status"] == 401]
        other_4xx = [e for e in self.http_4xx if e not in guest_401]
        non_guest_console = [c for c in self.console_errors if not ("401" in c and len(guest_401) > 0)]
        return {
            "page_errors": list(self.page_errors),
            "http_500": list(self.http_500),
            "guest_auth_me_401_count": len(guest_401),
            "other_4xx": other_4xx,
            "console_errors": list(self.console_errors),
            "non_401_console_errors": non_guest_console,
        }


def launch_browser(pw):
    try:
        return pw.chromium.launch(channel="chrome", headless=True)
    except Exception:
        return pw.chromium.launch(headless=True)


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
    time.sleep(0.25)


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


def run_ui14(page, base_url, shots, tmp_dir):
    result = {}
    page.goto(base_url, wait_until="networkidle")
    go(page, "#reportError")
    page.wait_for_selector('main form input[name="senderEmail"]', timeout=10000)

    # 1. Guest: email required, no file upload input
    guest_state = page.evaluate("""() => ({
      emailRequired: document.querySelector('main form input[name="senderEmail"]')?.required ?? false,
      hasFileInput: !!document.querySelector('main form input[type="file"]')
    })""")
    assert guest_state["emailRequired"] is True and guest_state["hasFileInput"] is False, guest_state

    posted_guest = []
    page.on(
        "request",
        lambda req: posted_guest.append(req.url) if req.method == "POST" and "/error-reports" in req.url else None,
    )

    page.fill('main form input[name="title"]', "Khách thiếu email UI-14")
    page.fill('main form textarea[name="errorDescription"]', "Thử bỏ trống email liên hệ")
    page.click('main form button[type="submit"]')
    page.wait_for_timeout(300)
    blocked_empty_email = len(posted_guest) == 0
    assert blocked_empty_email, posted_guest

    run_id = str(int(time.time()))[-6:]
    guest_title = f"Lỗi khách ẩn danh UI-14 {run_id}"
    page.fill('main form input[name="senderEmail"]', "khach.duyanh@uet.demo")
    page.fill('main form input[name="title"]', guest_title)
    page.fill('main form textarea[name="errorDescription"]', "Trang tra cứu phản hồi chậm khi lọc nhiều tiêu chí.")
    with page.expect_response(
        lambda r: r.request.method == "POST" and "/api/v1/error-reports" in r.url, timeout=15000
    ) as resp:
        page.click('main form button[type="submit"]')
    assert resp.value.status == 200, resp.value.status
    page.wait_for_function("() => !document.querySelector('#toast').hidden", timeout=10000)
    guest_toast = (page.locator("#toast").text_content() or "").strip()
    page.screenshot(path=str(shots / "UI-14-guest-error-report.png"), full_page=True)

    # 2. Logged-in user (24020025 - Duy Anh) submits with ERROR_ATTACHMENT
    ui_login(page, base_url, "24020025")
    go(page, "#reportError")
    page.wait_for_selector('main form input[type="file"]', timeout=10000)
    png_path = tmp_dir / "error-attachment-ui14.png"
    png_path.write_bytes(PNG)
    student_title = f"Lỗi hiển thị kèm ảnh UI-14 {run_id}"
    page.fill('main form input[name="title"]', student_title)
    page.fill('main form textarea[name="errorDescription"]', "Ảnh minh họa lỗi hiển thị trên trang tổng hợp.")
    page.set_input_files('main form input[type="file"]', str(png_path))
    with page.expect_response(
        lambda r: r.request.method == "POST" and "/api/v1/error-reports" in r.url, timeout=15000
    ) as resp2:
        page.click('main form button[type="submit"]')
    assert resp2.value.status == 200, resp2.value.status
    page.wait_for_function("() => !document.querySelector('#toast').hidden", timeout=10000)
    student_toast = (page.locator("#toast").text_content() or "").strip()
    page.screenshot(path=str(shots / "UI-14-student-error-report.png"), full_page=True)

    # 3. Admin handles reports on #errorReports: download/preview attachment, take, resolve, reject
    ui_logout(page)
    ui_login(page, base_url, "admin01")
    go(page, "#errorReports")
    page.wait_for_selector("main table tbody tr", timeout=10000)

    student_row = page.locator("main table tbody tr", has_text=student_title)
    student_row.wait_for(timeout=10000)
    preview_href = student_row.locator('a:has-text("Xem trước")').get_attribute("href")
    download_href = student_row.locator('a:has-text("Tệp đính kèm")').get_attribute("href")
    assert preview_href and download_href

    # Take ownership
    with page.expect_response(lambda r: r.request.method == "POST" and "/take" in r.url, timeout=10000) as take_resp:
        student_row.get_by_role("button", name="Tiếp nhận").click()
    assert take_resp.value.status == 200
    page.wait_for_function(
        "t => [...document.querySelectorAll('main tbody tr')].some(r => r.innerText.includes(t) && r.innerText.includes('Đang thực hiện'))",
        arg=student_title,
        timeout=10000,
    )

    # Resolve student report
    student_row = page.locator("main table tbody tr", has_text=student_title)
    student_row.get_by_role("button", name="Giải quyết").click()
    page.wait_for_selector("dialog[open] textarea[name='resolution']", timeout=10000)
    page.fill("dialog[open] textarea[name='resolution']", "Đã kiểm tra và khắc phục lỗi hiển thị.")
    with page.expect_response(lambda r: r.request.method == "POST" and "/resolve" in r.url, timeout=10000) as res_resp:
        page.click("dialog[open] button[type='submit']")
    assert res_resp.value.status == 200
    page.wait_for_function(
        "t => [...document.querySelectorAll('main tbody tr')].some(r => r.innerText.includes(t) && r.innerText.includes('Đã giải quyết'))",
        arg=student_title,
        timeout=10000,
    )

    # Reject guest report (verify empty reason blocked first, then reject with reason)
    guest_row = page.locator("main table tbody tr", has_text=guest_title)
    guest_row.wait_for(timeout=10000)
    guest_row.get_by_role("button", name="Từ chối").click()
    page.wait_for_selector("dialog[open] textarea[name='reason']", timeout=10000)
    reject_requests = []
    page.on(
        "request",
        lambda req: reject_requests.append(req.url) if req.method == "POST" and "/reject" in req.url else None,
    )
    page.click("dialog[open] button[type='submit']")
    page.wait_for_timeout(250)
    assert len(reject_requests) == 0, "Empty rejection reason was not blocked!"
    page.fill("dialog[open] textarea[name='reason']", "Không đủ thông tin tái hiện sự cố.")
    with page.expect_response(lambda r: r.request.method == "POST" and "/reject" in r.url, timeout=10000) as rej_resp:
        page.click("dialog[open] button[type='submit']")
    assert rej_resp.value.status == 200
    page.wait_for_function(
        "t => [...document.querySelectorAll('main tbody tr')].some(r => r.innerText.includes(t) && r.innerText.includes('Đã từ chối'))",
        arg=guest_title,
        timeout=10000,
    )
    page.screenshot(path=str(shots / "UI-14-admin-error-reports.png"), full_page=True)

    result.update(
        {
            "guest_email_required": guest_state["emailRequired"],
            "guest_no_file_input": not guest_state["hasFileInput"],
            "guest_empty_email_blocked": blocked_empty_email,
            "guest_submit_http": resp.value.status,
            "guest_toast": guest_toast,
            "student_attachment_submit_http": resp2.value.status,
            "student_toast": student_toast,
            "admin_preview_href": preview_href,
            "admin_download_href": download_href,
            "admin_take_http": take_resp.value.status,
            "admin_resolve_http": res_resp.value.status,
            "admin_reject_empty_blocked": True,
            "admin_reject_http": rej_resp.value.status,
        }
    )
    return result


def run_ui16(page, base_url, api_base, shots):
    # Ensure topic-defense is EVALUATED (7.75) while period-defense result_publish_date is still +11 days in future
    hd02 = demo["Client"](api_base)
    hd02.login("hd02")
    eval_res = hd02.call(
        "PUT",
        "/evaluations/topics/topic-defense",
        {"score": 8.5, "comment": "Hội đồng chấm kiểm thử UI-16", "version": None},
        expected=(200, 409),
    )

    ui_logout(page)
    ui_login(page, base_url, "24020052")
    go(page, "#results")
    page.wait_for_selector("main section.panel", timeout=10000)
    time.sleep(0.3)

    cards = page.evaluate("""() => [...document.querySelectorAll('main section.panel')].map(p => ({
      text: p.innerText,
      hasUnpublishedBanner: !!p.querySelector('.eligibility-warning'),
      hasAppealBtn: [...p.querySelectorAll('a.button')].some(a => a.textContent.includes('Khiếu nại điểm')),
      dts: [...p.querySelectorAll('dl.details > div')].map(d => [d.querySelector('dt')?.textContent.trim(), d.querySelector('dd')?.textContent.trim()])
    }))""")

    nckh005 = next((c for c in cards if "NCKH-005" in c["text"]), None)
    nckh006 = next((c for c in cards if "NCKH-006" in c["text"]), None)
    assert nckh005 is not None and nckh006 is not None, f"Missing cards: {[c['text'][:40] for c in cards]}"

    nckh005_score = dict(nckh005["dts"]).get("Điểm nghiệm thu")
    nckh006_score = dict(nckh006["dts"]).get("Điểm nghiệm thu")
    assert nckh005["hasUnpublishedBanner"] is True
    assert nckh005_score == "—", nckh005_score
    assert "Kết quả đánh giá chưa được công bố." in nckh005["text"]
    assert "Điểm và nhận xét của Hội đồng" not in nckh005["text"]
    assert nckh005["hasAppealBtn"] is False

    assert nckh006["hasUnpublishedBanner"] is False
    assert "7.5 / 10" in (nckh006_score or ""), nckh006_score
    assert "Điểm và nhận xét của Hội đồng" in nckh006["text"]
    assert nckh006["hasAppealBtn"] is True

    page.screenshot(path=str(shots / "UI-16-results.png"), full_page=True)
    return {
        "hd02_eval_result": eval_res,
        "unpublished_topic_code": "NCKH-005",
        "unpublished_banner_visible": nckh005["hasUnpublishedBanner"],
        "unpublished_defense_score_display": nckh005_score,
        "unpublished_appeal_btn": nckh005["hasAppealBtn"],
        "published_topic_code": "NCKH-006",
        "published_defense_score_display": nckh006_score,
        "published_council_table_visible": "Điểm và nhận xét của Hội đồng" in nckh006["text"],
        "published_appeal_btn": nckh006["hasAppealBtn"],
    }


def run_ui17(page, base_url, shots, tmp_dir):
    ui_logout(page)
    ui_login(page, base_url, "dean01")
    go(page, "#summary")
    page.wait_for_selector('main select[name="periodId"]', timeout=10000)
    page.select_option('main select[name="periodId"]', "period-results")
    page.get_by_role("button", name="Xem tổng hợp").click()
    page.wait_for_function(
        "() => location.hash.includes('period-results') && !document.querySelector('main .loading')", timeout=10000
    )
    page.wait_for_selector("main svg.report-chart", timeout=10000)

    chart_info = page.evaluate("""() => ({
      svgCount: document.querySelectorAll('main svg.report-chart').length,
      rectCount: document.querySelectorAll('main svg.report-chart rect').length,
      details: [...document.querySelectorAll('main dl.details > div')].map(d => [d.querySelector('dt')?.textContent.trim(), d.querySelector('dd')?.textContent.trim()])
    })""")
    assert chart_info["svgCount"] == 1 and chart_info["rectCount"] == 7, chart_info

    # Export CSV
    page.select_option('main select[name="format"]', "csv")
    with page.expect_download(timeout=15000) as dl_csv:
        page.get_by_role("button", name="Xuất báo cáo").click()
    csv_path = tmp_dir / dl_csv.value.suggested_filename
    dl_csv.value.save_as(str(csv_path))
    csv_text = csv_path.read_text(encoding="utf-8-sig")
    assert "NCKH-006" in csv_text, csv_text[:200]

    # Export JSON
    page.select_option('main select[name="format"]', "json")
    with page.expect_download(timeout=15000) as dl_json:
        page.get_by_role("button", name="Xuất báo cáo").click()
    json_path = tmp_dir / dl_json.value.suggested_filename
    dl_json.value.save_as(str(json_path))
    json_payload = json.loads(json_path.read_text(encoding="utf-8"))
    assert "summary" in json_payload and "topics" in json_payload

    page.screenshot(path=str(shots / "UI-17-summary-before-finalize.png"), full_page=True)

    # Finalize period -> SUMMARIZED
    page.get_by_role("button", name="Chốt tổng hợp đợt").click()
    page.wait_for_selector("dialog[open] button[type='submit']", timeout=10000)
    with page.expect_response(
        lambda r: r.request.method == "POST" and "/summarize" in r.url, timeout=15000
    ) as sum_resp:
        page.click("dialog[open] button[type='submit']")
    assert sum_resp.value.status == 200
    page.wait_for_function(
        "() => !document.querySelector('dialog[open]') && document.querySelector('main').innerText.includes('Đã tổng hợp')",
        timeout=10000,
    )
    finalize_btn_after = page.get_by_role("button", name="Chốt tổng hợp đợt").count()
    page.screenshot(path=str(shots / "UI-17-summary-summarized.png"), full_page=True)

    return {
        "chart_svg_count": chart_info["svgCount"],
        "chart_bar_count": chart_info["rectCount"],
        "summary_metrics": dict(chart_info["details"]),
        "csv_filename": dl_csv.value.suggested_filename,
        "csv_bytes": csv_path.stat().st_size,
        "json_filename": dl_json.value.suggested_filename,
        "json_bytes": json_path.stat().st_size,
        "summarize_http": sum_resp.value.status,
        "finalize_btn_after_summarize": finalize_btn_after,
    }


def run_ui18(page, base_url, shots):
    ui_logout(page)
    ui_login(page, base_url, "admin01")
    go(page, "#audit")
    page.wait_for_selector("main table tbody tr", timeout=10000)

    read_only = page.evaluate("""() => ({
      tableActionButtons: document.querySelectorAll('main .table-wrap button, main .table-wrap a').length,
      rowCount: document.querySelectorAll('main .table-wrap tbody tr').length
    })""")
    assert read_only["tableActionButtons"] == 0 and read_only["rowCount"] > 0, read_only

    # Filter DEFENSE_SCORED
    page.select_option('main select[name="action"]', "DEFENSE_SCORED")
    page.get_by_role("button", name="Lọc").click()
    page.wait_for_function(
        "() => location.hash.includes('DEFENSE_SCORED') && !document.querySelector('main .loading')", timeout=10000
    )
    page.wait_for_selector("main table tbody tr pre.audit", timeout=10000)

    pre_texts = page.locator("main table tbody tr pre.audit").all_inner_texts()
    assert any("[MASKED]" in txt for txt in pre_texts), pre_texts
    assert all("8.5" not in txt and "Hội đồng chấm kiểm thử UI-16" not in txt for txt in pre_texts), pre_texts
    page.screenshot(path=str(shots / "UI-18-audit-masked.png"), full_page=True)

    return {
        "read_only_table_buttons": read_only["tableActionButtons"],
        "initial_rows": read_only["rowCount"],
        "filtered_defense_scored_rows": len(pre_texts),
        "sample_masked_payload": pre_texts[0] if pre_texts else "",
        "raw_score_leaked": any("8.5" in txt for txt in pre_texts),
    }


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--port", default="8185")
    parser.add_argument("--out", default="docs/kiem-thu/evidence/member-duyanh")
    args = parser.parse_args()

    base_url = f"http://127.0.0.1:{args.port}"
    api_base = base_url + "/api/v1"
    out_dir = Path(args.out)
    shots = out_dir / "screenshots"
    shots.mkdir(parents=True, exist_ok=True)

    report = {}
    with tempfile.TemporaryDirectory(prefix="nckh-ui-duyanh-") as tmp:
        tmp_dir = Path(tmp)
        with sync_playwright() as pw:
            browser = launch_browser(pw)
            context = browser.new_context(
                viewport={"width": 1440, "height": 900}, locale="vi-VN", accept_downloads=True
            )
            page = context.new_page()
            rec = Recorder(page)
            try:
                report["UI-14"] = run_ui14(page, base_url, shots, tmp_dir)
                report["UI-16"] = run_ui16(page, base_url, api_base, shots)
                report["UI-17"] = run_ui17(page, base_url, shots, tmp_dir)
                report["UI-18"] = run_ui18(page, base_url, shots)
            finally:
                report["telemetry"] = rec.snapshot()
                browser.close()

    (out_dir / "ui-raw.json").write_text(json.dumps(report, ensure_ascii=False, indent=2), encoding="utf-8")
    print(json.dumps(report, ensure_ascii=False, indent=2))


if __name__ == "__main__":
    sys.stdout.reconfigure(encoding="utf-8")
    main()
