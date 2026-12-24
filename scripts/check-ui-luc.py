"""UI-04, UI-05, UI-09, UI-12 (Hoàng Xuân Lực) bằng Playwright trên stack QA mới.

    python scripts/check-ui-luc.py --out target/luc
Cần: pip install playwright, Chrome, Edge và `playwright install firefox webkit`.
"""

import argparse
import base64
import runpy
import sys
import time
from datetime import datetime, timedelta
from pathlib import Path
from uuid import uuid4

from playwright.sync_api import sync_playwright

demo = runpy.run_path(str(Path(__file__).with_name("check-demo.py")))
VIEWPORTS = {"desktop": (1440, 900), "laptop": (1366, 768), "tablet": (768, 1024), "mobile": (390, 844)}
BROWSERS = {
    "Chrome": ("chromium", "chrome"),
    "Edge": ("chromium", "msedge"),
    "Firefox": ("firefox", None),
    "WebKit": ("webkit", None),
}
STUDENT, LECTURER, ADMIN = "24020052", "gv01", "admin01"
WORKSPACE = "#workspace/topic-report"
NEW_NOTICE = "Bạn vừa nhận một thông báo mới."

# Trả về các lỗi bố cục nhìn thấy được trên trang hoặc trong hộp thoại đang mở.
LAYOUT = r"""() => {
  const width = document.documentElement.clientWidth, height = innerHeight, problems = [];
  const over = document.documentElement.scrollWidth - width;
  if (over > 0) problems.push(`trang tràn ngang ${over} px`);
  const dialog = document.querySelector("dialog[open]");
  const area = dialog ?? document.body;
  const shown = (e) => { const r = e.getBoundingClientRect(); return e.checkVisibility() && r.width > 0 && r.height > 0; };
  if (dialog) {
    const r = dialog.getBoundingClientRect();
    if (r.left < 0 || r.right > width || r.top < 0 || r.bottom > height) problems.push("hộp thoại vượt khung nhìn");
    if (Math.abs(r.left - (width - r.right)) > 20) problems.push(`hộp thoại lệch tâm ${Math.round(r.left - (width - r.right))} px`);
    const submit = dialog.querySelector('button[type="submit"]');
    if (submit) {
      submit.scrollIntoView({ block: "nearest" });
      const s = submit.getBoundingClientRect();
      if (s.top < 0 || s.bottom > height || s.left < 0 || s.right > width) problems.push("nút gửi trong hộp thoại bị khuất");
      dialog.scrollTop = 0;
    }
  }
  const sidebar = document.querySelector("#sidebar");
  const buttons = [...area.querySelectorAll("button, a.button, select, input")]
    .filter((e) => shown(e) && !e.closest(".table-wrap") && !sidebar.contains(e) && !e.closest(".toast"));
  const label = (e) => (e.textContent.trim() || e.getAttribute("aria-label") || e.name || e.id || e.tagName).slice(0, 30);
  for (const e of buttons) {
    const r = e.getBoundingClientRect();
    if (r.left < -1 || r.right > width + 1) problems.push(`"${label(e)}" ra ngoài khung ngang`);
  }
  for (let i = 0; i < buttons.length; i++) for (let j = i + 1; j < buttons.length; j++) {
    if (buttons[i].contains(buttons[j]) || buttons[j].contains(buttons[i])) continue;
    const a = buttons[i].getBoundingClientRect(), b = buttons[j].getBoundingClientRect();
    const x = Math.min(a.right, b.right) - Math.max(a.left, b.left), y = Math.min(a.bottom, b.bottom) - Math.max(a.top, b.top);
    if (x > 2 && y > 2) problems.push(`"${label(buttons[i])}" đè "${label(buttons[j])}"`);
  }
  for (const e of area.querySelectorAll(".table-wrap button, .table-wrap a.button")) {
    if (!shown(e)) continue;
    const range = document.createRange(); range.selectNodeContents(e);
    const lines = new Set([...range.getClientRects()].map((r) => Math.round(r.top))).size;
    if (lines > e.textContent.trim().split(/\s+/).length) problems.push(`"${label(e)}" bị ngắt chữ thành ${lines} dòng`);
  }
  const scrolling = [...document.querySelectorAll("main .table-wrap")].filter((e) => e.scrollWidth > e.clientWidth);
  for (const e of scrolling) if (!["auto", "scroll"].includes(getComputedStyle(e).overflowX)) problems.push("bảng rộng nhưng không cuộn trong khung");
  return { problems: [...new Set(problems)], scrolling: scrolling.length, tables: document.querySelectorAll("main .table-wrap").length };
}"""


def red_pdf():
    """PDF hợp lệ một trang tô đỏ, để nhận ra trên ảnh chụp rằng trình xem đã vẽ đúng tệp."""
    page = b"1 0 0 rg 0 0 300 300 re f"
    objects = [
        b"<</Type/Catalog/Pages 2 0 R>>",
        b"<</Type/Pages/Kids[3 0 R]/Count 1>>",
        b"<</Type/Page/Parent 2 0 R/MediaBox[0 0 300 300]/Contents 4 0 R>>",
        b"<</Length %d>>stream\n%s\nendstream" % (len(page), page),
    ]
    data, offsets = b"%PDF-1.4\n", []
    for i, body in enumerate(objects, 1):
        offsets.append(len(data))
        data += b"%d 0 obj%s\nendobj\n" % (i, body)
    table = b"".join(b"%010d 00000 n \n" % offset for offset in offsets)
    return (
        data
        + b"xref\n0 5\n0000000000 65535 f \n"
        + table
        + b"trailer<</Size 5/Root 1 0 R>>\nstartxref\n%d\n%%%%EOF" % len(data)
    )


class Run:
    def __init__(self, args, playwright):
        self.args, self.pw = args, playwright
        self.base = f"http://127.0.0.1:{args.port}"
        self.out = Path(args.out)
        self.shots = self.out / "screenshots"
        self.shots.mkdir(parents=True, exist_ok=True)
        self.lines, self.failed = [], []
        self.admin = demo["Client"](self.base + "/api/v1")
        self.admin.login(ADMIN)
        self.pdf = {"name": "bao-cao.pdf", "mimeType": "application/pdf", "buffer": demo["FILE"]}

    def log(self, text):
        self.lines.append(text)
        print(text, flush=True)

    def check(self, label, passed, value=""):
        self.log(f"{'ĐẠT' if passed else 'KHÔNG ĐẠT'} | {label} | {value}")
        if not passed:
            self.failed.append(label)

    def open(self, browser, username=None, size="desktop"):
        """Mở ngữ cảnh trình duyệt mới, ghi lỗi console, ngoại lệ JS và phản hồi 5xx."""
        width, height = VIEWPORTS[size]
        page = browser.new_context(viewport={"width": width, "height": height}, locale="vi-VN").new_page()
        page.set_default_timeout(15000)
        page.problems = []
        page.on("pageerror", lambda error: page.problems.append(f"ngoại lệ JS: {error}"))
        page.on(
            "console",
            lambda m: (
                page.problems.append(f"console: {m.text} {(m.location or {}).get('url', '')}")
                if m.type == "error"
                else None
            ),
        )
        page.on("response", lambda r: page.problems.append(f"HTTP {r.status} {r.url}") if r.status >= 500 else None)
        page.goto(self.base)
        if username:
            page.fill('.sign-in-fields input[name="username"]', username)
            page.fill('.sign-in-fields input[name="password"]', demo["DEMO_PASSWORD"])
            page.click('.sign-in-fields button[type="submit"]')
            page.wait_for_selector("#logout", state="attached")
        return page

    def go(self, page, target):
        # Đánh dấu nội dung cũ để chắc chắn trang mới đã vẽ xong trước khi đo.
        page.evaluate(
            """hash => { if (location.hash !== hash) {
            document.querySelector("main").firstElementChild?.setAttribute("data-cu", ""); location.hash = hash; } }""",
            target,
        )
        page.wait_for_function("() => !document.querySelector('main .loading, main > [data-cu]')")
        page.wait_for_timeout(250)

    def shot(self, page, name):
        page.screenshot(path=self.shots / f"{name}.png")

    @staticmethod
    def errors(page):
        """Tách lỗi 401 của /auth/me lúc chưa đăng nhập khỏi các lỗi còn lại."""
        guest = [p for p in page.problems if "/auth/me" in p and "401" in p]
        return [p for p in page.problems if p not in guest], len(guest)

    def notice_received(self, page, before):
        page.wait_for_function(
            "([text, n]) => !document.querySelector('#toast').hidden && document.querySelector('#toast').textContent.includes(text)"
            " && Number(document.querySelector('.alert-count').textContent) > n",
            arg=[NEW_NOTICE, before],
            polling=20,
        )

    unread = staticmethod(lambda page: int(page.text_content(".alert-count") or 0))

    # --- Bốn ca được giao ---
    def ui_04(self):
        start = (datetime.now(demo["VIETNAM"]) + timedelta(days=2)).replace(microsecond=0, tzinfo=None)
        student = demo["Client"](self.base + "/api/v1")
        student.login(STUDENT)
        student.call(
            "POST",
            "/appointments",
            {
                "topicId": "topic-report",
                "lecturerId": "gv01",
                "startTime": start.isoformat(),
                "endTime": (start + timedelta(minutes=30)).isoformat(),
                "meetingMode": "OFFLINE",
                "location": "Phòng 302",
                "content": "Trao đổi báo cáo",
            },
            expected=201,
        )
        browser = self.pw.chromium.launch(channel="chrome")
        screens = {
            None: [("khach", "#home", None)],
            STUDENT: [
                ("sv-tong-quan", "#home", None),
                ("sv-tra-cuu", "#topics", None),
                ("sv-de-tai", WORKSPACE, None),
                ("sv-bao-cao", WORKSPACE + "/reports", None),
                ("sv-nop-bao-cao", WORKSPACE + "/reports", "Nộp báo cáo"),
                ("sv-chat", WORKSPACE + "/chat", None),
                ("sv-lich-hen", "#booking", None),
                ("sv-dat-lich", "#booking", "Đặt lịch hẹn"),
                ("sv-thong-bao", "#notifications", None),
            ],
            LECTURER: [
                ("gv-theo-doi", "#tracking", None),
                ("gv-lich-hen", "#appointments", None),
                ("gv-lich-ranh", "#appointments", "Cập nhật lịch rảnh"),
            ],
            ADMIN: [("admin-thong-bao", "#announcements", None), ("admin-gui", "#announcements", "Gửi thông báo")],
        }
        for size, (width, height) in VIEWPORTS.items():
            problems, count, scrolling, tables = [], 0, 0, 0
            for username, items in screens.items():
                page = self.open(browser, username, size)
                for name, target, button in items:
                    self.go(page, target)
                    if button:
                        page.click(
                            f'main .page-heading button:has-text("{button}"), main .section-bar button:has-text("{button}")'
                        )
                        page.wait_for_selector("dialog[open]")
                    state = page.evaluate(LAYOUT)
                    count, scrolling = count + 1, scrolling + state["scrolling"]
                    tables += state["tables"]
                    problems += [f"{name}: {p}" for p in state["problems"]]
                    self.shot(page, f"UI-04-{size}-{name}")
                    if button:
                        page.click("#close-dialog")
                page.context.close()
            self.check(
                f"UI-04 {size} {width}×{height}",
                not problems and tables > 0,
                f"{count} màn hình, {tables} bảng, {scrolling} bảng phải cuộn trong khung"
                + (f"; lỗi: {'; '.join(problems)}" if problems else ""),
            )
        browser.close()

    def ui_05(self):
        topic = self.admin.call("GET", "/topics/topic-report")["title"]
        for name, (engine, channel) in BROWSERS.items():
            label = f"UI-05 {name}"
            browser = getattr(self.pw, engine).launch(channel=channel) if channel else getattr(self.pw, engine).launch()
            page = self.open(browser)
            try:
                page.fill('.sign-in-fields input[name="username"]', STUDENT)
                page.fill('.sign-in-fields input[name="password"]', demo["DEMO_PASSWORD"])
                page.click('.sign-in-fields button[type="submit"]')
                page.wait_for_selector("#logout")
                self.go(page, "#topics")
                page.fill('main form.filter input[name="q"]', "NCKH-004")
                page.click('main form.filter button[type="submit"]')
                page.wait_for_function("() => document.querySelectorAll('main .topic-grid > *').length === 1")
                title = page.text_content("main .topic-grid")
                self.go(page, WORKSPACE + "/reports")
                before = page.locator("main .workspace-report-sections tbody tr").count()
                self.submit_report(page)
                page.wait_for_function(
                    "n => document.querySelectorAll('main .workspace-report-sections tbody tr').length > n", arg=before
                )
                page.wait_for_function("() => document.querySelector('#toast').hidden")
                unread = self.unread(page)
                started = time.monotonic()
                self.admin.call(
                    "POST", "/notifications", {"title": f"UI-05 {name}", "content": "Kiểm thử", "channel": "WEB"}
                )
                self.notice_received(page, unread)
                delay = (time.monotonic() - started) * 1000
                # Đọc console trước khi chụp: Playwright chèn CSS lúc chụp ảnh và WebKit ghi việc đó thành lỗi CSP.
                others, guest = self.errors(page)
                self.shot(page, f"UI-05-{name}")
                self.check(
                    label + " luồng chính",
                    topic in title,
                    f"bản {browser.version}: tra cứu, đăng nhập, tải tệp, SSE ({delay:.0f} ms)",
                )
                self.check(
                    label + " console 0 lỗi đỏ",
                    not others and not guest,
                    f"lỗi khác: {others or 0}; lỗi 401 của /auth/me khi chưa đăng nhập: {guest}",
                )
            except Exception as error:
                self.shot(page, f"UI-05-{name}-loi")
                self.check(label, False, f"{str(error).splitlines()[0]}; {self.errors(page)[0]}")
            browser.close()

    def submit_report(self, page):
        page.click('main .section-bar button:has-text("Nộp báo cáo")')
        # Hộp thoại đã đóng vẫn còn trong DOM, nên phải chờ hộp thoại mới mở rồi mới gắn tệp.
        page.wait_for_selector('dialog[open] input[type="file"]')
        page.set_input_files('dialog[open] input[type="file"]', self.pdf)
        with page.expect_response(lambda r: r.request.method == "POST" and "/reports/topics/" in r.url) as response:
            page.click('dialog button[type="submit"]')
        assert response.value.status == 201, f"nộp báo cáo trả HTTP {response.value.status}"
        page.wait_for_function("() => !document.querySelector('dialog[open]')")
        page.wait_for_timeout(500)

    def latest_report(self, page):
        self.go(page, "#home")
        self.go(page, WORKSPACE + "/reports")
        rows = page.locator("main .workspace-report-sections > section:last-child tbody tr").all_inner_texts()
        return " ".join(
            max(rows, key=lambda text: int(text.split("Lần nộp ")[1].split()[0]) if "Lần nộp " in text else 0).split()
        )

    def ui_09(self):
        browser = self.pw.chromium.launch(channel="chrome")
        page, other = self.open(browser, STUDENT), self.open(browser, LECTURER)
        self.go(page, WORKSPACE)
        bars = page.locator('main progress, main [role="progressbar"], main [class*="progress"]').count()
        self.check("UI-09 thanh tiến độ", bars > 0, f"{bars} phần tử trên trang đề tài")
        self.go(page, WORKSPACE + "/reports")
        self.submit_report(page)
        first = self.latest_report(page)
        self.submit_report(page)
        second = self.latest_report(page)
        attempt = lambda text: int(text.split("Lần nộp ")[1].split()[0])
        self.check(
            "UI-09 phiên bản và nhãn đúng hạn",
            attempt(second) == attempt(first) + 1 and "Đúng hạn" in second,
            f"{first} → {second}",
        )
        self.shot(page, "UI-09-bao-cao")

        sql = lambda query: demo["mysql"](self.args.project, query).strip()
        deadline = sql("SELECT report_deadline FROM research_periods WHERE period_id='period-execution'")
        sql("UPDATE research_periods SET report_deadline=NOW(3)-INTERVAL 1 MINUTE WHERE period_id='period-execution'")
        try:
            self.go(page, WORKSPACE + "/reports")
            self.submit_report(page)
            late = self.latest_report(page)
        finally:
            sql(f"UPDATE research_periods SET report_deadline='{deadline}' WHERE period_id='period-execution'")
        self.check("UI-09 nhãn trễ hạn", "Nộp trễ" in late, f'{late} (kịch bản ghi "Trễ hạn", giao diện ghi "Nộp trễ")')

        for tab in (page, other):
            self.go(tab, WORKSPACE + "/chat")
        body = "Tin nhắn thử " + uuid4().hex[:6]
        page.fill("#chat-body", body)
        started = time.monotonic()
        page.click('.chat-composer button[type="submit"]')
        other.wait_for_function(
            "text => document.querySelector('.chat-log').innerText.includes(text)", arg=body, polling=20
        )
        self.check(
            "UI-09 tin nhắn hiện ở cửa sổ giảng viên",
            True,
            f"{(time.monotonic() - started) * 1000:.0f} ms, không tải lại trang",
        )

        word = (
            '<w:document xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main"><w:body><w:p><w:r>'
            "<w:t>Biểu đồ lớp</w:t></w:r></w:p></w:body></w:document>"
        )
        slide = '<a:p xmlns:a="http://schemas.openxmlformats.org/drawingml/2006/main"><a:r><a:t>Máy trạng thái</a:t></a:r></a:p>'
        types = {"[Content_Types].xml": "<Types/>"}
        archive = demo["archive"]
        files = {
            "anh.png": (page.screenshot(), None),
            "thiet-ke.pdf": (red_pdf(), None),
            "thiet-ke.docx": (archive({**types, "word/document.xml": word}), "Biểu đồ lớp"),
            "trinh-bay.pptx": (
                archive({**types, "ppt/presentation.xml": "<presentation/>", "ppt/slides/slide1.xml": slide}),
                "Máy trạng thái",
            ),
            "ma-nguon.zip": (archive({"so-do.puml": "@startuml"}), "so-do.puml"),
        }
        for name, (data, text) in files.items():
            page.set_input_files("#chat-file", {"name": name, "mimeType": "application/octet-stream", "buffer": data})
            page.click('.chat-composer button[type="submit"]')
            button = other.locator(f'[data-chat-preview][data-name="{name}"]')
            button.wait_for()
            if name.endswith(".pdf"):
                with other.expect_response(lambda r: r.url.endswith("/file/preview")) as response:
                    button.click()
                reply = response.value
                other.wait_for_timeout(3000)
                red = self.red_share(browser, other.locator("dialog[open] iframe").screenshot())
                ok, seen = (
                    reply.status == 200 and red > 0.05,
                    f"HTTP {reply.status}, trang PDF màu đỏ chiếm {red:.0%} khung xem trước",
                )
            elif name.endswith(".png"):
                button.click()
                other.wait_for_function(
                    "() => document.querySelector('dialog[open] img.chat-image-preview')?.naturalWidth > 0"
                )
                size = other.evaluate("() => document.querySelector('dialog img').naturalWidth")
                ok, seen = size == VIEWPORTS["desktop"][0], f"ảnh rộng {size} px"
            else:
                button.click()
                # Hộp thoại đã đóng giữ nội dung tệp trước, nên chỉ đọc hộp thoại đang mở.
                seen = other.locator("dialog[open] .chat-document-preview").inner_text()
                ok = text in seen
            self.check(f"UI-09 xem trước {name}", ok, " ".join(seen.split()))
            other.wait_for_timeout(400)
            self.shot(other, f"UI-09-xem-truoc-{name.split('.')[1]}")
            other.click("#close-dialog")
        problems = self.errors(page)[0] + self.errors(other)[0]
        self.check("UI-09 console và HTTP", not problems, problems or "0 lỗi ngoài /auth/me")
        browser.close()

    @staticmethod
    def red_share(browser, png):
        blank = browser.new_page()
        share = blank.evaluate(
            """async source => {
            const image = new Image(); image.src = source; await image.decode();
            const canvas = new OffscreenCanvas(image.width, image.height), pen = canvas.getContext("2d");
            pen.drawImage(image, 0, 0);
            const data = pen.getImageData(0, 0, image.width, image.height).data;
            let red = 0;
            for (let i = 0; i < data.length; i += 4) if (data[i] > 200 && data[i + 1] < 60 && data[i + 2] < 60) red++;
            return red / (image.width * image.height);
        }""",
            "data:image/png;base64," + base64.b64encode(png).decode(),
        )
        blank.close()
        return share

    def ui_12(self):
        browser = self.pw.chromium.launch(channel="chrome")
        admin, page = self.open(browser, ADMIN), self.open(browser, STUDENT)
        self.go(admin, "#announcements")
        page.evaluate("() => { window.chuaTaiLai = true }")
        delays = []
        for i in range(5):
            title = f"UI-12 lần {i + 1} {uuid4().hex[:6]}"
            page.wait_for_function("() => document.querySelector('#toast').hidden")
            admin.click('main .page-heading button:has-text("Gửi thông báo")')
            admin.fill('dialog input[name="title"]', title)
            admin.fill('dialog textarea[name="content"]', "Nội dung kiểm thử")
            admin.select_option('dialog select[name="channel"]', "WEB")
            unread = self.unread(page)
            started = time.monotonic()
            admin.click('dialog button[type="submit"]')
            self.notice_received(page, unread)
            delays.append((time.monotonic() - started) * 1000)
            if i == 0:
                self.shot(page, "UI-12-toast")
        self.check(
            "UI-12 toast và số chưa đọc",
            max(delays) < 1000,
            "5 lần, từ lúc bấm gửi: " + ", ".join(f"{d:.0f}" for d in delays) + " ms",
        )

        page.click("#toast a")
        page.wait_for_function(
            "title => document.querySelector('main article h3')?.innerText.includes(title)", arg=title
        )
        self.go(page, "#notifications")
        entry = page.locator("main article", has_text=title)
        entry.wait_for()
        self.check(
            "UI-12 mở thông báo thì thành đã đọc",
            "Đã đọc" in entry.inner_text(),
            " ".join(entry.locator("h3").inner_text().split()),
        )
        self.shot(page, "UI-12-da-doc")

        admin.locator("main tbody tr", has_text=title).locator('button:has-text("Thu hồi")').click()
        started = time.monotonic()
        admin.click('dialog button[type="submit"]')
        # Trang vẽ lại khi có sự kiện thu hồi, nên chờ danh sách hiện lại rồi mới kết luận thông báo đã mất.
        page.wait_for_function(
            "title => !document.querySelector('main .loading') && document.querySelector('main article')"
            " && !document.querySelector('main').innerText.includes(title)",
            arg=title,
            polling=20,
        )
        delay = (time.monotonic() - started) * 1000
        same = page.evaluate("() => window.chuaTaiLai === true")
        self.check("UI-12 thu hồi", same, f"biến khỏi hộp thư sau {delay:.0f} ms, trang không tải lại")
        self.shot(page, "UI-12-sau-thu-hoi")
        admin.wait_for_function(
            "() => document.querySelector('main tbody tr') && !document.querySelector('main .loading')"
        )
        self.shot(admin, "UI-12-admin")
        problems = self.errors(page)[0] + self.errors(admin)[0]
        self.check("UI-12 console và HTTP", not problems, problems or "0 lỗi ngoài /auth/me")
        browser.close()

    def run(self):
        # UI-04 chạy cuối để các trang đã có báo cáo, lịch hẹn và thông báo trong bảng.
        for name in ("ui_05", "ui_09", "ui_12", "ui_04"):
            started = time.monotonic()
            try:
                getattr(self, name)()
            except Exception as error:  # một ca hỏng không làm mất kết quả các ca khác
                self.check(
                    name.upper().replace("_", "-") + " chạy trọn ca",
                    False,
                    f"{type(error).__name__}: {' '.join(str(error).split())[:400]}",
                )
            print(f"{name}: {time.monotonic() - started:.0f} s", flush=True)
        (self.out / "ui.txt").write_text("\n".join(self.lines) + "\n", encoding="utf-8")
        return 1 if self.failed else 0


if __name__ == "__main__":
    sys.stdout.reconfigure(encoding="utf-8")
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("--project", default="nckh-qa-luc")
    parser.add_argument("--port", default="8182")
    parser.add_argument("--out", default="target/luc")
    options = parser.parse_args()
    with sync_playwright() as playwright:
        sys.exit(Run(options, playwright).run())
