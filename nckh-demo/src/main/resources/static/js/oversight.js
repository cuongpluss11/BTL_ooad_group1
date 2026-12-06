import { get, post, put, fileLink } from "./api.js";
import { h, url, date, badge, page, panel, table, inline, btnLink, action, modal, form, field, textarea, select,
  inputValues, done, confirmAction, reasonAction, empty, description, info, roleNames, state } from "./ui.js";

const dateField = (label, name, required = true) => field(label, name, { type: "datetime-local", required });
const numberField = (label, name, value, min, max, required = true) =>
  field(label, name, { type: "number", value, min, max, required });
const download = (label, path) => btnLink(label, fileLink(path));
const labels = (rows) => rows.map(row => [row.topic_id, row.title]);

async function approvals() {
  const rows = await get("/evaluations/pending");
  const path = (row, decision) => "/evaluations/topics/" + url(row.topic_id) + "/" + decision;
  return page("Phê duyệt đề tài", "Kiểm tra mục tiêu và chỉ tiêu trước khi quyết định.") +
    table(["Đề tài", "Giảng viên", "Đợt NCKH", "Chỉ tiêu", "Thao tác"], rows.map(row => [
      '<strong>' + h(row.title) + '</strong><br><small class="subtle">' + h(row.topic_code) + ' · ' + h(row.research_area) + '</small>',
      h(row.supervisor_name), h(row.period_name), h(row.max_quota),
      inline(action("Xem mô tả", () => modal(row.title, () => '<p>' + h(row.description_and_objectives) + '</p>')),
        action("Phê duyệt", () => confirmAction("Phê duyệt đề tài", "Đề tài được công bố và các trường cốt lõi của giảng viên sẽ khóa.",
          () => post(path(row, "approve")), "Phê duyệt"), "small"),
        action("Từ chối", () => reasonAction("Từ chối đề xuất", (reason) => post(path(row, "reject"), reason)), "danger small"))
    ]));
}

function scoring(row, title, request, required = true) {
  return action("Nhập điểm", () => modal(title, () => form(
    field("Điểm (0–10)", "score", { type: "number", min: 0, max: 10, step: ".01", value: row.score }) +
    textarea("Nhận xét", "comment", row.comment, required), "Lưu phiếu điểm", async (element) => {
      const { score, comment } = inputValues(element);
      await request({ score: Number(score), comment, version: row.version ?? null });
      await done("Đã lưu phiếu điểm.");
    })), "small");
}

async function defense() {
  const rows = await get("/evaluations/assigned");
  return page("Chấm nghiệm thu", "Đề tài được chốt điểm sau khi tất cả thành viên được phân công đã chấm.") +
    table(["Đề tài", "Trạng thái", "Lịch bảo vệ", "Phiếu của tôi", "Thao tác"], rows.map(row => [
      h(row.title), badge(row.status), date(row.defense_time ?? row.defense_date) + '<br>' + h(row.defense_room_or_link ?? ""),
      row.score == null ? "Chưa chấm" : h(row.score) + " / 10",
      inline(action("Báo cáo tổng kết", async () => {
        const reports = await get("/evaluations/topics/" + url(row.topic_id) + "/reports");
        modal("Báo cáo tổng kết", () => reports.length ? inline(...reports.map(item => download(item.original_file_name,
          "/evaluations/topics/" + url(row.topic_id) + "/files/" + url(item.attachment_file_id)))) : empty("Nhóm chưa nộp báo cáo tổng kết."));
      }), row.status === "UNDER_EVALUATION" ? scoring(row, row.title, (data) => put("/evaluations/topics/" + url(row.topic_id), data), false) : "")
    ]));
}

async function review() {
  const rows = await get("/appeals/assigned");
  return page("Hội đồng phúc khảo", "Ghi phiếu phúc khảo cho đơn đã được phân công.") +
    table(["Đề tài và lý do", "Điểm gốc", "Trạng thái", "Phiếu của tôi", "Thao tác"], rows.map(row => [
      '<strong>' + h(row.title) + '</strong><br>' + h(row.appeal_reason), h(row.old_score) + " / 10", badge(row.status),
      row.score == null ? "Chưa chấm" : h(row.score) + " / 10",
      inline(row.evidence_file_id ? download("Minh chứng", "/appeals/" + url(row.appeal_id) + "/files/" + url(row.evidence_file_id)) : "",
        row.status === "UNDER_REVIEW" ? scoring(row, "Chấm phúc khảo", (data) => post("/appeals/" + url(row.appeal_id) + "/resolve", data)) : "")
    ]));
}

async function councils({ arg }) {
  const type = arg === "APPEAL" ? "APPEAL" : "DEFENSE";
  const data = await get("/councils/candidates?type=" + type);
  const tabs = inline(btnLink("Hội đồng nghiệm thu", "#councils", type === "DEFENSE" ? "small" : "secondary small"),
    btnLink("Hội đồng phúc khảo", "#councils/APPEAL", type === "APPEAL" ? "small" : "secondary small"));
  const assign = data.topics.length ? action("Phân công", () => modal("Phân công hội đồng", () => form(
    select("Đề tài", "topicId", labels(data.topics), { placeholder: "Chọn đề tài" }) +
    select("Thành viên hội đồng", "memberIds", data.members.map(row => [row.account_id, row.full_name]), { multiple: true }) +
    (type === "DEFENSE" ? '<div class="form-grid">' + numberField("Thứ tự phiên", "sessionOrder", "", 1, 1000, false) +
      dateField("Giờ nghiệm thu (UTC+7)", "defenseTime", false) + '</div>' +
      field("Phòng hoặc đường dẫn", "roomOrLink", { required: false, max: 255 }) : ""), "Lưu phân công", async (element) => {
      const values = new FormData(element);
      await post("/councils/assignments", { topicId: values.get("topicId"), type, memberIds: values.getAll("memberIds"),
        sessionOrder: values.get("sessionOrder") ? Number(values.get("sessionOrder")) : null,
        defenseTime: values.get("defenseTime") || null, roomOrLink: values.get("roomOrLink") || null });
      await done("Đã phân công hội đồng.");
    })), "") : "";
  return page("Phân công hội đồng", "Phân công thành viên cho đề tài đủ điều kiện nghiệm thu hoặc phúc khảo.", assign) +
    panel(tabs) + table(["Đề tài chưa phân công", type === "DEFENSE" ? "Mốc nghiệm thu" : "Đơn phúc khảo"], data.topics.map(row =>
      [h(row.title), type === "DEFENSE" ? date(row.defense_date) : "Chờ phân công"]));
}

async function shifts() {
  const [rows, periods, tasks] = await Promise.all([get("/admin/shifts"), get("/periods"), get("/admin/faculty-sync")]);
  const available = periods.filter(row => ["PUBLISHED", "PROPOSAL_OPEN", "REGISTRATION_OPEN"].includes(row.status));
  const create = action("Tạo ca đăng ký", () => modal("Tạo ca đăng ký", () => form(
    select("Đợt nghiên cứu", "periodId", available.map(row => [row.period_id, row.period_name]), { placeholder: "Chọn đợt" }),
    "Chọn giờ và đề tài", async (element) => {
      const periodId = inputValues(element).periodId;
      const p = available.find(row => row.period_id === periodId);
      const eligible = await get("/admin/periods/" + url(periodId) + "/eligible-topics");
      modal("Ca đăng ký · " + p.period_name, () => info([
        ["Cửa sổ đăng ký bắt đầu", date(p.registration_start_date)], ["Cửa sổ đăng ký kết thúc", date(p.registration_end_date)]
      ]) + '<br>' + form(field("Tên ca", "shiftName", { max: 150 }) + '<div class="form-grid">' +
        dateField("Mở ca (UTC+7)", "openTime") + dateField("Đóng ca (UTC+7)", "closeTime") + '</div>' +
        numberField("Số sinh viên tối thiểu mỗi đề tài", "minStudentQuota", 1, 1, 5) +
        select("Đề tài (có thể thêm sau)", "topicIds", labels(eligible), { multiple: true, required: false }), "Tạo ca", async (entry) => {
        const data = new FormData(entry);
        await post("/admin/shifts", { periodId, shiftName: data.get("shiftName"), openTime: data.get("openTime"),
          closeTime: data.get("closeTime"), minStudentQuota: Number(data.get("minStudentQuota")), topicIds: data.getAll("topicIds") });
        await done("Đã tạo ca đăng ký.");
      }));
    })), "");
  const control = (row) => {
    if (!["OPEN", "UPCOMING"].includes(row.status)) return "";
    const path = "/admin/shifts/" + url(row.shift_id);
    return inline(action("Đề tài / chỉ tiêu", async () => {
      const eligible = await get("/admin/periods/" + url(row.period_id) + "/eligible-topics");
      modal("Đưa đề tài vào ca hoặc sửa chỉ tiêu", () => form(
        select("Đề tài", "topicId", labels(eligible), { placeholder: "Chọn đề tài" }) +
        numberField("Chỉ tiêu mới (tùy chọn)", "maxQuota", "", 1, 5, false), "Cập nhật", async (element) => {
          const { topicId, maxQuota } = inputValues(element);
          await post(path + "/topics", { topicId, maxQuota: maxQuota ? Number(maxQuota) : null });
          await done();
        }));
    }), row.status === "OPEN" ? action("Đóng ca", () => confirmAction("Đóng ca đăng ký",
      "Chốt các nhóm đủ điều kiện và tạo tác vụ đồng bộ sang Khoa?", () => post(path + "/close"), "Đóng ca")) : "",
    action("Hủy ca", () => reasonAction("Hủy ca đăng ký", (reason) => post(path + "/cancel", reason)), "danger small"));
  };
  return page("Ca đăng ký", "Tạo ca, điều phối chỉ tiêu và kiểm tra tiến trình đồng bộ Khoa.", create) +
    table(["Ca đăng ký", "Mở / đóng (UTC+7)", "Đề tài", "Trạng thái", "Thao tác"], rows.map(row => [
      '<strong>' + h(row.shift_name) + '</strong><br><small class="subtle">' + h(row.period_name) + '</small>',
      date(row.open_time) + '<br>' + date(row.close_time), h(row.topic_count), badge(row.status), control(row)
    ])) + '<div class="section-bar"><h2>Đồng bộ với Khoa</h2>' + action("Tải lại trạng thái", () => done("Đã cập nhật trạng thái.")) + '</div>' +
    table(["Tác vụ", "Trạng thái", "Số lần thử lại", "Lần tiếp theo", "Thao tác"], tasks.map(task => [
      '<small>' + h(task.idempotency_key) + '</small>', badge(task.status), h(task.retry_count), date(task.next_retry_at),
      task.status === "FAILED_INTERVENTION_REQUIRED" || (task.status === "PENDING" && task.retry_count > 0) ?
        action("Thử lại", async () => { await post("/admin/faculty-sync/" + url(task.task_id) + "/retry"); await done("Đã xếp lại tác vụ."); }) : ""
    ]));
}

async function accounts({ arg }) {
  const query = new URLSearchParams(arg);
  const roles = Object.entries(roleNames);
  const rows = await get("/admin/accounts?" + query);
  const filters = form(field("Tên hoặc tài khoản", "q", { value: query.get("q"), required: false }) +
    select("Vai trò", "role", roles, { value: query.get("role"), placeholder: "Tất cả", required: false }) +
    select("Trạng thái", "status", [["ACTIVE", "Hoạt động"], ["LOCKED", "Đã khóa"]],
      { value: query.get("status"), placeholder: "Tất cả", required: false }), "Lọc", (element) => {
      location.hash = "#accounts/" + url(new URLSearchParams(inputValues(element)).toString());
    }, "filter");
  const controls = (row) => {
    const base = "/admin/accounts/" + url(row.account_id);
    const list = String(row.roles ?? "").split(",");
    const lock = row.status === "ACTIVE";
    return inline(action("Phân quyền", () => modal("Vai trò của " + row.full_name, () => form(
      select("Vai trò", "roles", roles, { multiple: true, value: list }), "Cập nhật vai trò", async (element) => {
        const values = new FormData(element);
        await put(base + "/roles", { roles: values.getAll("roles") });
        await done();
      }))), action(lock ? "Khóa" : "Mở khóa", () => reasonAction((lock ? "Khóa " : "Mở khóa ") + row.username,
      (reason) => post(base + (lock ? "/lock" : "/unlock"), reason)), lock ? "danger small" : "secondary small"));
  };
  return page("Quản lý tài khoản", "Quản lý vai trò và trạng thái truy cập.") + panel(filters) +
    table(["Tài khoản", "Vai trò", "Trạng thái", "Thao tác"], rows.map(row => [
      '<strong>' + h(row.full_name) + '</strong><br><small class="subtle">' + h(row.username) + ' · ' + h(row.email) + '</small>',
      h(String(row.roles ?? "").split(",").map(role => roleNames[role] ?? role).join(" · ")), badge(row.status), controls(row)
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
  return page("Nhật ký kiểm toán", "Nhật ký chỉ đọc. Điểm và nhận xét chuyên môn được ẩn với quản trị viên.") +
    table(["Thời gian", "Thao tác", "Tài khoản", "Kết quả", "Dữ liệu"], rows.map(row => [
      date(row.timestamp), h(auditLabels[row.action_name] ?? row.action_name) + '<br><small class="subtle">' + h(row.target_entity_name) + '</small>',
      h(row.actor_id ?? "Hệ thống"), badge(row.outcome),
      row.new_data_value ? '<pre class="audit">' + h(JSON.stringify(row.new_data_value, null, 2)) + '</pre>' : "—"
    ]));
}

async function notifications() {
  const rows = await get("/notifications");
  state.unread = rows.filter(row => !row.read_at).length;
  return page("Hộp thông báo", state.unread ? state.unread + " thông báo chưa đọc." : "Bạn đã đọc tất cả thông báo hiện có.") +
    (rows.length ? panel(rows.map(row => '<article class="entry"><div class="section-bar"><h3>' + h(row.title) + '</h3><small class="subtle">' +
      date(row.sent_at) + '</small></div><p>' + h(row.content) + '</p>' + (row.read_at ? "" : action("Đánh dấu đã đọc",
        async () => { await post("/notifications/" + url(row.notification_id) + "/read"); state.unread = Math.max(0, state.unread - 1); await done(); })) +
      '</article>').join("")) : empty("Chưa có thông báo."));
}

async function announcements() {
  const rows = await get("/notifications/sent");
  const create = action("Gửi thông báo", () => modal("Gửi thông báo chung", () => form(
    field("Tiêu đề", "title", { max: 200 }) + textarea("Nội dung", "content") +
    select("Kênh gửi", "channel", [["BOTH", "Web và email"], ["WEB", "Chỉ web"], ["EMAIL", "Chỉ email"]]),
    "Gửi đến tài khoản đang hoạt động", async (element) => {
      await post("/notifications", inputValues(element)); await done("Đã đưa thông báo vào hàng đợi."); })), "");
  return page("Thông báo chung", "Soạn, gửi và thu hồi thông báo trên cổng nghiên cứu.", create) +
    table(["Tiêu đề", "Thời gian", "Trạng thái", "Thao tác"], rows.map(row => [
      h(row.title), date(row.sent_at), row.is_revoked ? '<span class="pill neutral">Đã thu hồi</span>' : '<span class="pill positive">Đã gửi</span>',
      row.is_revoked ? "" : action("Thu hồi", () => confirmAction("Thu hồi thông báo", "Gỡ thông báo khỏi hộp thư web?",
        () => post("/notifications/" + url(row.notification_id) + "/revoke"), "Thu hồi"), "danger small")
    ]));
}

export const oversightViews = { approvals, defense, review, councils, shifts, accounts, audit, notifications, announcements };
