import { t } from "./i18n.js";
import { get, post, put, fileLink } from "./api.js";
import { h, url, date, badge, page, panel, table, inline, btnLink, action, modal, form, field, textarea, select,
  inputValues, done, confirmAction, reasonAction, empty, description, info, roleNames, state } from "./ui.js";

const dateField = (label, name, required = true) => field(label, name, { type: "datetime-local", required });
const numberField = (label, name, value, min, max, required = true) =>
  field(label, name, { type: "number", value, min, max, required });
const download = (label, path) => btnLink(label, fileLink(path));
const topicHeading = (row) => '<strong>' + h(row.title) + '</strong>' +
  (row.topic_code ? '<br><small class="subtle">' + h(row.topic_code) + '</small>' : "");
const labels = (rows) => rows.map(row => [row.topic_id, row.topic_code ? row.topic_code + " · " + row.title : row.title]);

async function approvals() {
  const rows = await get("/evaluations/pending");
  const path = (row, decision) => "/evaluations/topics/" + url(row.topic_id) + "/" + decision;
  return page(t("Phê duyệt đề tài"), t("Kiểm tra mục tiêu và chỉ tiêu trước khi quyết định.")) +
    table([t("Đề tài"), t("Giảng viên"), t("Đợt NCKH"), t("Chỉ tiêu"), t("Thao tác")], rows.map(row => [
      '<strong>' + h(row.title) + '</strong><br><small class="subtle">' + h(row.topic_code) + ' · ' + h(row.research_area) + '</small>',
      h(row.supervisor_name), h(row.period_name), h(row.max_quota),
      inline(action(t("Xem mô tả"), () => modal(row.title, () => '<p>' + h(row.description_and_objectives) + '</p>')),
        action(t("Phê duyệt"), () => confirmAction(t("Phê duyệt đề tài"), t("Đề tài được công bố và các trường cốt lõi của giảng viên sẽ khóa."),
          () => post(path(row, "approve")), t("Phê duyệt")), "small"),
        action(t("Từ chối"), () => reasonAction(t("Từ chối đề xuất"), (reason) => post(path(row, "reject"), reason)), "danger small"))
    ]));
}

function scoring(row, title, request, required = true) {
  return action(t("Nhập điểm"), () => modal(title, () => form(
    field(t("Điểm (0–10)"), "score", { type: "number", min: 0, max: 10, step: ".01", value: row.score }) +
    textarea(t("Nhận xét"), "comment", row.comment, required), t("Lưu phiếu điểm"), async (element) => {
      const { score, comment } = inputValues(element);
      await request({ score: Number(score), comment, version: row.version ?? null });
      await done(t("Đã lưu phiếu điểm."));
    })), "small");
}

async function defense() {
  const rows = await get("/evaluations/assigned");
  return page(t("Chấm nghiệm thu"), t("Đề tài được chốt điểm sau khi tất cả thành viên được phân công đã chấm.")) +
    table([t("Đề tài"), t("Trạng thái"), t("Lịch bảo vệ"), t("Phiếu của tôi"), t("Thao tác")], rows.map(row => [
      topicHeading(row), badge(row.status), date(row.defense_time ?? row.defense_date) + '<br>' + h(row.defense_room_or_link ?? ""),
      row.score == null ? t("Chưa chấm") : h(row.score) + " / 10",
      inline(action(t("Báo cáo tổng kết"), async () => {
        const reports = await get("/evaluations/topics/" + url(row.topic_id) + "/reports");
        modal(t("Báo cáo tổng kết"), () => reports.length ? inline(...reports.map(item => download(item.original_file_name,
          "/evaluations/topics/" + url(row.topic_id) + "/files/" + url(item.attachment_file_id)))) : empty(t("Nhóm chưa nộp báo cáo tổng kết.")));
      }), row.status === "UNDER_EVALUATION" ? scoring(row, row.title, (data) => put("/evaluations/topics/" + url(row.topic_id), data), false) : "")
    ]));
}

async function review() {
  const rows = await get("/appeals/assigned");
  return page(t("Hội đồng phúc khảo"), t("Ghi phiếu phúc khảo cho đơn đã được phân công.")) +
    table([t("Đề tài và lý do"), t("Điểm gốc"), t("Trạng thái"), t("Phiếu của tôi"), t("Thao tác")], rows.map(row => [
      topicHeading(row) + '<br>' + h(row.appeal_reason), h(row.old_score) + " / 10", badge(row.status),
      row.score == null ? t("Chưa chấm") : h(row.score) + " / 10",
      inline(row.evidence_file_id ? download(t("Minh chứng"), "/appeals/" + url(row.appeal_id) + "/files/" + url(row.evidence_file_id)) : "",
        row.status === "UNDER_REVIEW" ? scoring(row, t("Chấm phúc khảo"), (data) => post("/appeals/" + url(row.appeal_id) + "/resolve", data)) : "")
    ]));
}

async function councils({ arg }) {
  const type = arg === "APPEAL" ? "APPEAL" : "DEFENSE";
  const data = await get("/councils/candidates?type=" + type);
  const tabs = inline(btnLink(t("Hội đồng nghiệm thu"), "#councils", type === "DEFENSE" ? "small" : "secondary small"),
    btnLink(t("Hội đồng phúc khảo"), "#councils/APPEAL", type === "APPEAL" ? "small" : "secondary small"));
  const assign = data.topics.length ? action(t("Phân công"), () => modal(t("Phân công hội đồng"), () => form(
    select(t("Đề tài"), "topicId", labels(data.topics), { placeholder: t("Chọn đề tài") }) +
    select(t("Thành viên hội đồng"), "memberIds", data.members.map(row => [row.account_id, row.full_name]), { multiple: true }) +
    (type === "DEFENSE" ? '<div class="form-grid">' + numberField(t("Thứ tự phiên"), "sessionOrder", "", 1, 1000, false) +
      dateField(t("Giờ nghiệm thu (UTC+7)"), "defenseTime", false) + '</div>' +
      field(t("Phòng hoặc đường dẫn"), "roomOrLink", { required: false, max: 255 }) : ""), t("Lưu phân công"), async (element) => {
      const values = new FormData(element);
      await post("/councils/assignments", { topicId: values.get("topicId"), type, memberIds: values.getAll("memberIds"),
        sessionOrder: values.get("sessionOrder") ? Number(values.get("sessionOrder")) : null,
        defenseTime: values.get("defenseTime") || null, roomOrLink: values.get("roomOrLink") || null });
      await done(t("Đã phân công hội đồng."));
    })), "") : "";
  return page(t("Phân công hội đồng"), t("Phân công thành viên cho đề tài đủ điều kiện nghiệm thu hoặc phúc khảo."), assign) +
    panel(tabs) + table([t("Đề tài chưa phân công"), type === "DEFENSE" ? t("Mốc nghiệm thu") : t("Đơn phúc khảo")], data.topics.map(row =>
      [topicHeading(row), type === "DEFENSE" ? date(row.defense_date) : t("Chờ phân công")]));
}

async function shifts() {
  const [rows, periods, tasks] = await Promise.all([get("/admin/shifts"), get("/periods"), get("/admin/faculty-sync")]);
  const available = periods.filter(row => ["PUBLISHED", "PROPOSAL_OPEN", "REGISTRATION_OPEN"].includes(row.status));
  const create = action(t("Tạo ca đăng ký"), () => modal(t("Tạo ca đăng ký"), () => form(
    select(t("Đợt nghiên cứu"), "periodId", available.map(row => [row.period_id, row.period_name]), { placeholder: t("Chọn đợt") }),
    t("Chọn giờ và đề tài"), async (element) => {
      const periodId = inputValues(element).periodId;
      const p = available.find(row => row.period_id === periodId);
      const eligible = await get("/admin/periods/" + url(periodId) + "/eligible-topics");
      modal(t("Ca đăng ký · ") + p.period_name, () => info([
        [t("Cửa sổ đăng ký bắt đầu"), date(p.registration_start_date)], [t("Cửa sổ đăng ký kết thúc"), date(p.registration_end_date)]
      ]) + '<br>' + form(field(t("Tên ca"), "shiftName", { max: 150 }) + '<div class="form-grid">' +
        dateField(t("Mở ca (UTC+7)"), "openTime") + dateField(t("Đóng ca (UTC+7)"), "closeTime") + '</div>' +
        numberField(t("Số sinh viên tối thiểu mỗi đề tài"), "minStudentQuota", 1, 1, 5) +
        select(t("Đề tài (có thể thêm sau)"), "topicIds", labels(eligible), { multiple: true, required: false }), t("Tạo ca"), async (entry) => {
        const data = new FormData(entry);
        await post("/admin/shifts", { periodId, shiftName: data.get("shiftName"), openTime: data.get("openTime"),
          closeTime: data.get("closeTime"), minStudentQuota: Number(data.get("minStudentQuota")), topicIds: data.getAll("topicIds") });
        await done(t("Đã tạo ca đăng ký."));
      }));
    })), "");
  const control = (row) => {
    if (!["OPEN", "UPCOMING"].includes(row.status)) return "";
    const path = "/admin/shifts/" + url(row.shift_id);
    return inline(action(t("Đề tài / chỉ tiêu"), async () => {
      const eligible = await get("/admin/periods/" + url(row.period_id) + "/eligible-topics");
      modal(t("Đưa đề tài vào ca hoặc sửa chỉ tiêu"), () => form(
        select(t("Đề tài"), "topicId", labels(eligible), { placeholder: t("Chọn đề tài") }) +
        numberField(t("Chỉ tiêu mới (tùy chọn)"), "maxQuota", "", 1, 5, false), t("Cập nhật"), async (element) => {
          const { topicId, maxQuota } = inputValues(element);
          await post(path + "/topics", { topicId, maxQuota: maxQuota ? Number(maxQuota) : null });
          await done();
        }));
    }), row.status === "OPEN" ? action(t("Đóng ca"), () => confirmAction(t("Đóng ca đăng ký"),
      t("Chốt các nhóm đủ điều kiện và tạo tác vụ đồng bộ sang Khoa?"), () => post(path + "/close"), t("Đóng ca"))) : "",
    action(t("Hủy ca"), () => reasonAction(t("Hủy ca đăng ký"), (reason) => post(path + "/cancel", reason)), "danger small"));
  };
  return page(t("Ca đăng ký"), t("Tạo ca, điều phối chỉ tiêu và kiểm tra tiến trình đồng bộ Khoa."), create) +
    table([t("Ca đăng ký"), t("Mở / đóng (UTC+7)"), t("Đề tài"), t("Trạng thái"), t("Thao tác")], rows.map(row => [
      '<strong>' + h(row.shift_name) + '</strong><br><small class="subtle">' + h(row.period_name) + '</small>',
      date(row.open_time) + '<br>' + date(row.close_time), h(row.topic_count), badge(row.status), control(row)
    ])) + '<div class="section-bar"><h2>' + h(t("Đồng bộ với Khoa")) + '</h2>' + action(t("Tải lại trạng thái"), () => done(t("Đã cập nhật trạng thái."))) + '</div>' +
    table([t("Tác vụ"), t("Trạng thái"), t("Số lần thử lại"), t("Lần tiếp theo"), t("Thao tác")], tasks.map(task => [
      '<small>' + h(task.idempotency_key) + '</small>', badge(task.status), h(task.retry_count), date(task.next_retry_at),
      task.status === "FAILED_INTERVENTION_REQUIRED" || (task.status === "PENDING" && task.retry_count > 0) ?
        action(t("Thử lại"), async () => { await post("/admin/faculty-sync/" + url(task.task_id) + "/retry"); await done(t("Đã xếp lại tác vụ.")); }) : ""
    ]));
}

async function accounts({ arg }) {
  const query = new URLSearchParams(arg);
  const roles = Object.entries(roleNames).map(([code, name]) => [code, t(name)]);
  const rows = await get("/admin/accounts?" + query);
  const filters = form(field(t("Tên hoặc tài khoản"), "q", { value: query.get("q"), required: false }) +
    select(t("Vai trò"), "role", roles, { value: query.get("role"), placeholder: t("Tất cả"), required: false }) +
    select(t("Trạng thái"), "status", [["ACTIVE", t("Hoạt động")], ["LOCKED", t("Đã khóa")]],
      { value: query.get("status"), placeholder: t("Tất cả"), required: false }), t("Lọc"), (element) => {
      location.hash = "#accounts/" + url(new URLSearchParams(inputValues(element)).toString());
    }, "filter");
  const controls = (row) => {
    const base = "/admin/accounts/" + url(row.account_id);
    const list = String(row.roles ?? "").split(",");
    const lock = row.status === "ACTIVE";
    return inline(action(t("Phân quyền"), () => modal(t("Vai trò của ") + row.full_name, () => form(
      select(t("Vai trò"), "roles", roles, { multiple: true, value: list }), t("Cập nhật vai trò"), async (element) => {
        const values = new FormData(element);
        await put(base + "/roles", { roles: values.getAll("roles") });
        await done();
      }))), action(lock ? t("Khóa") : t("Mở khóa"), () => reasonAction((lock ? t("Khóa ") : t("Mở khóa ")) + row.username,
      (reason) => post(base + (lock ? "/lock" : "/unlock"), reason)), lock ? "danger small" : "secondary small"));
  };
  return page(t("Quản lý tài khoản"), t("Quản lý vai trò và trạng thái truy cập.")) + panel(filters) +
    table([t("Tài khoản"), t("Vai trò"), t("Trạng thái"), t("Thao tác")], rows.map(row => [
      '<strong>' + h(row.full_name) + '</strong><br><small class="subtle">' + h(row.username) + ' · ' + h(row.email) + '</small>',
      h(String(row.roles ?? "").split(",").map(role => t(roleNames[role] ?? role)).join(" · ")), badge(row.status), controls(row)
    ]));
}

const auditLabels = {
  LOGIN_FAILED: "Đăng nhập thất bại", LOGIN_SUCCEEDED: "Đăng nhập thành công", ACCOUNT_LOCKED: "Khóa tài khoản",
  ACCOUNT_UNLOCKED: "Mở khóa tài khoản", TOPIC_APPROVED: "Phê duyệt đề tài", DEFENSE_SCORED: "Chấm nghiệm thu",
  DEFENSE_FINALIZED: "Chốt điểm nghiệm thu", APPEAL_FINALIZED: "Chốt phúc khảo", SHIFT_CLOSED: "Đóng ca",
  FILE_MALWARE_BLOCKED: "Chặn tệp mã độc", ANNOUNCEMENT_SENT: "Gửi thông báo", ANNOUNCEMENT_REVOKED: "Thu hồi thông báo"
};
async function audit() {
  const rows = await get("/admin/audit");
  return page(t("Nhật ký kiểm toán"), t("Nhật ký chỉ đọc. Điểm và nhận xét chuyên môn được ẩn với quản trị viên.")) +
    table([t("Thời gian"), t("Thao tác"), t("Tài khoản"), t("Kết quả"), t("Dữ liệu")], rows.map(row => [
      date(row.timestamp), h(t(auditLabels[row.action_name] ?? row.action_name)) + '<br><small class="subtle">' + h(row.target_entity_name) + '</small>',
      h(row.actor_id ?? t("Hệ thống")), badge(row.outcome),
      row.new_data_value ? '<pre class="audit">' + h(JSON.stringify(row.new_data_value, null, 2)) + '</pre>' : "—"
    ]));
}

async function notifications() {
  const rows = await get("/notifications");
  state.unread = rows.filter(row => !row.read_at).length;
  return page(t("Hộp thông báo"), state.unread ?
    t("Thông báo chưa đọc: {count}", { count: state.unread }) : t("Bạn đã đọc tất cả thông báo hiện có.")) +
    (rows.length ? panel(rows.map(row => '<article class="entry"><div class="section-bar"><h3>' + h(row.title) + '</h3><small class="subtle">' +
      date(row.sent_at) + '</small></div><p>' + h(row.content) + '</p>' + (row.read_at ? "" : action(t("Đánh dấu đã đọc"),
        async () => { await post("/notifications/" + url(row.notification_id) + "/read"); state.unread = Math.max(0, state.unread - 1); await done(); })) +
      '</article>').join("")) : empty(t("Chưa có thông báo.")));
}

async function announcements() {
  const rows = await get("/notifications/sent");
  const create = action(t("Gửi thông báo"), () => modal(t("Gửi thông báo chung"), () => form(
    field(t("Tiêu đề"), "title", { max: 200 }) + textarea(t("Nội dung"), "content") +
    select(t("Kênh gửi"), "channel", [["BOTH", t("Web và email")], ["WEB", t("Chỉ web")], ["EMAIL", t("Chỉ email")]]),
    t("Gửi đến tài khoản đang hoạt động"), async (element) => {
      await post("/notifications", inputValues(element)); await done(t("Đã đưa thông báo vào hàng đợi.")); })), "");
  return page(t("Thông báo chung"), t("Soạn, gửi và thu hồi thông báo trên cổng nghiên cứu."), create) +
    table([t("Tiêu đề"), t("Thời gian"), t("Trạng thái"), t("Thao tác")], rows.map(row => [
      h(row.title), date(row.sent_at), row.is_revoked ? '<span class="pill neutral">' + h(t("Đã thu hồi")) + '</span>' : '<span class="pill positive">' + h(t("Đã gửi")) + '</span>',
      row.is_revoked ? "" : action(t("Thu hồi"), () => confirmAction(t("Thu hồi thông báo"), t("Gỡ thông báo khỏi hộp thư web?"),
        () => post("/notifications/" + url(row.notification_id) + "/revoke"), t("Thu hồi")), "danger small")
    ]));
}

export const oversightViews = { approvals, defense, review, councils, shifts, accounts, audit, notifications, announcements };
