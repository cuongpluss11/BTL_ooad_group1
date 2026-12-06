import { t } from "./i18n.js";
import { api, get, post, put, multipart, fileLink } from "./api.js";
import { h, url, state, has, date, badge, topicBadge, statusOptions, page, panel, info, table, inline, btnLink, action, modal, form, icon,
  field, textarea, select, upload, inputValues, done, confirmAction, reasonAction, empty, description } from "./ui.js";

const arrayValues = (str) => String(str ?? "").split(",").map(item => item.trim()).filter(Boolean);
const parse = (json, fallback) => { try { return JSON.parse(json) ?? fallback; } catch { return fallback; } };
const dateField = (label, name, required = true) => field(label, name, { type: "datetime-local", required });
const linkFile = (label, path) => btnLink(label, fileLink(path));
const localRequest = (path, data, file, method = "POST", key = null) => api(path, { method, body: multipart(data, file), key });
const heading = (row) => '<strong>' + h(row.title) + '</strong><br><small class="subtle">' + h(row.topic_code ?? "") + '</small>';

export const periodMilestones = [
  ["proposal_start_date", "Bắt đầu nhận đề xuất"],
  ["proposal_end_date", "Hạn đề xuất"],
  ["approval_end_date", "Hạn phê duyệt"],
  ["registration_start_date", "Mở cửa sổ đăng ký"],
  ["registration_end_date", "Hạn cửa sổ đăng ký"],
  ["report_deadline", "Hạn báo cáo"],
  ["defense_date", "Nghiệm thu"],
  ["result_publish_date", "Công bố điểm"]
];

export function periodBadges(period) {
  const phase = badge(period.status);
  if (period.status !== "REGISTRATION_OPEN") return phase;
  const shifts = period.registration_shifts ?? [];
  const status = ["OPEN", "UPCOMING", "CLOSED", "CANCELLED"].find(value => shifts.some(shift => shift.status === value));
  return phase + badge(status ?? "NO_REGISTRATION_SHIFT");
}

function topics({ arg, topicCard, data: [catalog, periods] }) {
  const search = new URLSearchParams(arg);
  const filters = form(field(t("Từ khóa"), "q", { value: search.get("q"), required: false }) +
    select(t("Đợt nghiên cứu"), "period", periods.map(row => [row.period_id, row.period_name]),
      { value: search.get("period"), required: false, placeholder: t("Tất cả các đợt") }) +
    select(t("Trạng thái"), "status", statusOptions("APPROVED", "FULL_QUOTA", "IN_PROGRESS", "EVALUATED"),
      { value: search.get("status"), required: false, placeholder: t("Tất cả trạng thái") }), t("Tìm kiếm"),
    (element) => { location.hash = "#topics/" + url(new URLSearchParams(inputValues(element)).toString()); }, "filter");
  const pagination = (next, label) => {
    const copy = new URLSearchParams(search);
    copy.set("page", String(next));
    return btnLink(label, "#topics/" + url(copy.toString()));
  };
  return page(t("Tra cứu đề tài"), t("Tìm theo tên đề tài, mã, lĩnh vực hoặc giảng viên hướng dẫn.")) + panel(filters) +
    '<div class="section-bar"><h2>' + h(t("Số đề tài: {count}", { count: catalog.total })) + '</h2>' + inline(
      catalog.page > 0 ? pagination(catalog.page - 1, t("Trang trước")) : "",
      (catalog.page + 1) * catalog.pageSize < catalog.total ? pagination(catalog.page + 1, t("Trang sau")) : "") + '</div>' +
    (catalog.items.length ? '<div class="topic-grid">' + catalog.items.map(topicCard).join("") + '</div>' : empty(t("Không tìm thấy đề tài phù hợp.")));
}

function topic({ arg, login, data: detail }) {
  const register = () => {
    if (!state.actor) { login(); return; }
    const key = crypto.randomUUID();
    confirmAction(t("Đăng ký đề tài"), t("Gửi hồ sơ hiện tại của bạn cho giảng viên hướng dẫn?"),
      () => api("/registrations/topics/" + url(arg), { method: "POST", key }), t("Gửi đăng ký"));
  };
  const button = detail.is_registration_open && detail.status === "APPROVED" && (!state.actor || has("STUDENT")) ?
    action(t("Đăng ký đề tài"), register, "") : "";
  return page(detail.title, detail.topic_code + " · " + detail.research_area, button) + panel(info([
    [t("Giảng viên hướng dẫn"), h(detail.supervisor_name)], [t("Đợt nghiên cứu"), h(detail.period_name)],
    [t("Trạng thái"), topicBadge(detail)], [t("Số lượng đăng ký đã duyệt"), h(detail.current_approved_students + " / " + detail.max_quota)],
    ...(detail.final_defense_score == null ? [] : [[t("Điểm nghiệm thu"), h(detail.final_defense_score) + " / 10"]])
  ])) + panel('<h2>' + h(t("Mô tả và mục tiêu")) + '</h2><p>' + h(detail.description_and_objectives) + '</p>' +
    (detail.selection_criteria ? '<h3>' + h(t("Tiêu chí tuyển chọn")) + '</h3><p>' + h(detail.selection_criteria) + '</p>' : "") +
    (detail.expected_products ? '<h3>' + h(t("Sản phẩm dự kiến")) + '</h3><p>' + h(detail.expected_products) + '</p>' : "")) +
    (detail.guidance_files?.length ? panel('<h2>' + h(t("Tài liệu hướng dẫn")) + '</h2>' + inline(...detail.guidance_files.map(file =>
      state.actor ? linkFile(file.original_file_name, "/topics/" + url(arg) + "/files/" + url(file.file_id))
        : action(file.original_file_name, login)))) : "");
}

function periods({ data: period }) {
  const create = has("DEAN") ? action(t("Công bố đợt"), () => modal(t("Công bố đợt nghiên cứu"), () => form(
    field(t("Tên đợt"), "name", { max: 150 }) + field(t("Năm học"), "academicYear", { value: "2026–2027", max: 32 }) +
    '<div class="form-grid">' + dateField(t("Bắt đầu nhận đề xuất"), "proposalStart") + dateField(t("Hạn đề xuất"), "proposalEnd") +
    dateField(t("Hạn phê duyệt"), "approvalEnd") + dateField(t("Mở đăng ký"), "registrationStart") +
    dateField(t("Kết thúc đăng ký"), "registrationEnd") + dateField(t("Hạn báo cáo"), "reportDeadline") +
    dateField(t("Ngày nghiệm thu"), "defenseDate") + dateField(t("Công bố kết quả"), "resultPublishDate") + '</div>',
    t("Công bố"), async (element) => { await post("/periods", inputValues(element)); await done(t("Đã công bố đợt nghiên cứu.")); })), "") : "";
  const header = page(t("Lịch NCKH"), t("Các mốc của đợt hiện hành theo giờ Việt Nam (UTC+7)."), create);
  if (!period) return header + empty(t("Chưa có đợt nghiên cứu đã công bố."));
  const shifts = period.registration_shifts ?? [];
  return header + '<section class="panel period-panel"><div class="section-bar"><div><h2>' + h(period.period_name) +
    '</h2><p class="subtle">' + h(t("Năm học")) + ' ' + h(period.academic_year) + '</p></div>' + inline(periodBadges(period)) + '</div>' +
    info(periodMilestones.map(([key, label]) => [t(label), date(period[key])])) + '</section>' +
    '<div class="section-bar"><h2>' + h(t("Ca đăng ký")) + '</h2></div>' +
    (shifts.length ? table([t("Tên ca"), t("Mở theo lịch"), t("Đóng theo lịch"), t("Trạng thái")], shifts.map(shift => [
      h(shift.shift_name), date(shift.open_time), date(shift.close_time), badge(shift.status)
    ])) : empty(t("Chưa có ca đăng ký")));
}

async function profile() {
  const row = await get("/profile");
  const sync = action(t("Đồng bộ từ Nhà trường"), async () => { await post("/profile/sync"); await done(t("Đã đồng bộ thông tin học vụ.")); }, "");
  const edit = form(field(t("Số điện thoại"), "phoneNumber", { value: row.phone_number, required: false, max: 20 }) +
    field(t("Kỹ năng (phân cách bằng dấu phẩy)"), "skills", { value: parse(row.skills_json, []).join(", "), required: false }) +
    field(t("Hướng nghiên cứu quan tâm"), "researchInterests", { value: parse(row.research_interests_json, []).join(", "), required: false }) +
    textarea(t("Kinh nghiệm"), "experiences", row.experiences, false) +
    upload(t("CV tùy chọn · tối đa 5 MB"), false, ".pdf,.png,.jpg,.jpeg,.txt"), t("Lưu hồ sơ"), async (element) => {
      const values = inputValues(element);
      const data = { phoneNumber: values.phoneNumber, skills: arrayValues(values.skills), experiences: values.experiences,
        researchInterests: arrayValues(values.researchInterests) };
      await localRequest("/profile", data, values.file, "PUT");
      await done(t("Đã cập nhật hồ sơ."));
    });
  return page(t("Hồ sơ cá nhân"), t("Thông tin học vụ được cập nhật từ dữ liệu Nhà trường."), sync) + panel(info([
    [t("Sinh viên"), h(row.full_name)], [t("Mã sinh viên"), h(row.student_code)], [t("Lớp"), h(row.class_name ?? "—")],
    [t("Khóa"), h(row.academic_year ?? "—")], ["GPA", h(row.gpa ?? "—")], ["CPA", h(row.cpa ?? "—")],
    ["Email", h(row.email)], ["CV", row.cv_file_id ? linkFile(t("Tải CV"), "/profile/cv/" + url(row.cv_file_id)) : t("Chưa tải lên")]
  ])) + panel('<h2>' + h(t("Thông tin tự khai")) + '</h2>' + edit);
}

function registrations({ data: rows }) {
  return page(t("Đăng ký của tôi"), t("Theo dõi tình trạng hồ sơ đã nộp."), btnLink(t("Tra cứu đề tài"), "#topics", "")) +
    table([t("Đề tài"), t("Ngày gửi"), t("Trạng thái"), t("Phản hồi")], rows.map(row =>
      [heading(row), date(row.registered_at), badge(row.status), h(t(row.rejection_or_cancel_reason ?? "—"))]));
}

function topicFields(periodOptions, row = {}) {
  return (periodOptions ? select(t("Đợt nghiên cứu"), "periodId", periodOptions, { placeholder: t("Chọn đợt") }) : "") +
    field(t("Tên đề tài"), "title", { value: row.title, max: 255 }) +
    '<div class="form-grid">' + field(t("Lĩnh vực"), "researchArea", { value: row.research_area, max: 150 }) +
    field(t("Chỉ tiêu"), "maxQuota", { type: "number", min: 1, max: 5, value: row.max_quota ?? 1 }) + '</div>' +
    textarea(t("Mô tả và mục tiêu"), "description", row.description_and_objectives) +
    textarea(t("Tiêu chí tuyển chọn"), "selectionCriteria", row.selection_criteria, false) +
    textarea(t("Sản phẩm dự kiến"), "expectedProducts", row.expected_products, false);
}

async function supervision() {
  const [rows, periods] = await Promise.all([get("/topics/supervision"), get("/periods")]);
  const available = periods.filter(row => row.status === "PROPOSAL_OPEN");
  const propose = action(t("Đề xuất đề tài"), () => modal(t("Đề xuất đề tài nghiên cứu"), () => form(
    topicFields(available.map(row => [row.period_id, row.period_name])) +
    upload(t("Tài liệu hướng dẫn (tùy chọn)"), false, ".pdf,.docx,.pptx,.zip,.rar"), t("Gửi đề xuất"),
    async (element) => {
      const { file, ...data } = inputValues(element);
      data.maxQuota = Number(data.maxQuota);
      await localRequest("/topics", data, file);
      await done(t("Đã gửi đề xuất cho hội đồng."));
    })), "");
  const edit = (row) => action(row.is_core_locked ? t("Cập nhật bổ sung") : t("Cập nhật"), () => modal(row.title, () => {
    const fields = row.is_core_locked
      ? description(t("Đề tài đã được phê duyệt. Các trường cốt lõi đã khóa; bạn có thể cập nhật tiêu chí, sản phẩm và tài liệu hướng dẫn.")) +
        textarea(t("Tiêu chí tuyển chọn"), "selectionCriteria", row.selection_criteria, false) +
        textarea(t("Sản phẩm dự kiến"), "expectedProducts", row.expected_products, false)
      : topicFields(null, row);
    return form(fields + upload(t("Tài liệu hướng dẫn"), false, ".pdf,.docx,.pptx,.zip,.rar"), t("Lưu thay đổi"), async (element) => {
      const { file, ...data } = inputValues(element);
      if (!row.is_core_locked) data.maxQuota = Number(data.maxQuota);
      await localRequest("/topics/" + url(row.topic_id), data, file, "PUT");
      await done();
    });
  }));
  const guidance = (row) => action(t("Tệp của đề tài"), async () => {
    const files = await get("/topics/supervision/" + url(row.topic_id) + "/files");
    modal(t("Tài liệu hướng dẫn"), () => files.length ? files.map(file => '<div class="entry">' + h(file.original_file_name) + ' ' +
      action(t("Xóa"), () => confirmAction(t("Xóa tài liệu hướng dẫn"), t("Gỡ tệp ") + file.original_file_name + t(" khỏi đề tài?"),
        () => api("/topics/" + url(row.topic_id) + "/files/" + url(file.file_id), { method: "DELETE" }), t("Xóa")), "danger small") +
      '</div>').join("") : empty(t("Chưa có tài liệu hướng dẫn.")));
  });
  const cards = rows.map(row => {
    const href = "#workspace/" + url(row.topic_id);
    return '<article class="topic-card supervision-card"><div class="card-top"><span>' + icon("book") + h(row.topic_code) +
      '</span>' + badge(row.status) + '</div><div class="card-content"><p class="card-area">' + h(row.research_area) +
      '</p><h2><a href="' + href + '">' + h(row.title) + '</a></h2><p class="subtle">' + h(row.period_name) +
      '</p><p class="card-supervisor">' + icon("group") + h(row.current_approved_students) + '/' + h(row.max_quota) +
      ' ' + h(t("sinh viên")) + '</p></div><div class="card-bottom">' +
      inline(row.status === "REJECTED" ? "" : edit(row), guidance(row)) + '</div></article>';
  });
  return page(t("Đề tài hướng dẫn"), t("Chọn một đề tài để mở trang của nhóm nghiên cứu."), propose) +
    (cards.length ? '<div class="topic-grid">' + cards.join("") + '</div>' : empty(t("Bạn chưa có đề tài hướng dẫn.")));
}

function applicants({ data: rows }) {
  const path = (row, decision) => "/registrations/" + url(row.registration_id) + "/" + decision;
  function actions(row) {
    if (row.status === "PENDING") return inline(
      action(t("Duyệt"), () => confirmAction(t("Duyệt đăng ký"), t("Duyệt ") + row.full_name + t(" vào nhóm ") + row.title + "?",
        () => post(path(row, "approve")), t("Duyệt")), "small"),
      action(t("Từ chối"), () => reasonAction(t("Từ chối đăng ký"), (reason) => post(path(row, "reject"), reason)), "danger small"));
    if (row.status === "APPROVED") return action(t("Hủy phân công"), () => reasonAction(t("Hủy phân công sinh viên"),
      (reason) => post(path(row, "unassign"), reason)), "danger small");
    return "";
  }
  function snapshot(row) {
    const record = parse(row.profile_snapshot_json, {});
    return action(t("Xem hồ sơ"), () => modal(t("Hồ sơ tại thời điểm đăng ký"), () => info([
      [t("Sinh viên"), h(record.full_name ?? row.full_name)], [t("Mã sinh viên"), h(record.student_code ?? "—")],
      [t("Lớp"), h(record.class_name ?? "—")], ["GPA / CPA", h((record.gpa ?? "—") + " / " + (record.cpa ?? "—"))],
      [t("Kỹ năng"), h(parse(record.skills_json, []).join(", ") || "—")], [t("Kinh nghiệm"), h(record.experiences ?? "—")]
    ]) + (record.cv_file_id ? '<p>' + linkFile(t("Tải CV đã nộp"), "/registrations/" + url(row.registration_id) +
      "/files/" + url(record.cv_file_id)) + '</p>' : "")));
  }
  return page(t("Hồ sơ đăng ký"), t("Hồ sơ của sinh viên đăng ký vào đề tài bạn hướng dẫn.")) +
    table([t("Sinh viên"), t("Đề tài"), t("Trạng thái"), t("Thao tác")], rows.map(row =>
      [h(row.full_name), heading(row), badge(row.status), inline(snapshot(row), actions(row))]));
}

function reports() {
  return page(t("Đề tài của tôi")) + panel('<h2>' + h(t("Chưa tham gia đề tài trong đợt hiện hành")) + '</h2>' +
    description(t("Mã đề tài sẽ xuất hiện trên thanh điều hướng sau khi giảng viên duyệt đăng ký.")) +
    inline(btnLink(t("Tra cứu đề tài"), "#topics", ""), btnLink(t("Đăng ký của tôi"), "#registrations")));
}

async function workspace({ arg, secondary }) {
  const topicId = url(arg);
  const endpoint = "/workspaces/" + topicId;
  const data = await get(endpoint);
  const { topic, supervisor, submissionsOpen, members, materials, announcements, reports: entries } = data;
  const tabs = [["overview", "home", t("Trang chủ")], ["announcements", "bell", t("Thông báo")], ["materials", "book", t("Tài liệu")],
    ["reports", "file", t("Báo cáo")], ["members", "group", t("Thành viên")]];
  const active = tabs.some(([key]) => key === secondary) ? secondary : "overview";
  const path = "#workspace/" + topicId;
  const tabLinks = tabs.map(([key, symbol, label]) =>
    '<a href="' + path + '/' + key + '"' + (key === active ? ' aria-current="page"' : '') + '>' + icon(symbol) + h(label) + '</a>').join("");
  const back = supervisor ? ["#supervision", t("Đề tài hướng dẫn")] : ["#home", t("Tổng quan")];
  const header = '<p class="crumb"><a href="' + back[0] + '">' + back[1] + '</a><span>/</span>' + h(topic.topic_code) + '</p>' +
    '<header class="workspace-header"><div class="workspace-header-meta"><span>' + h(topic.topic_code) + ' · ' + h(topic.period_name) +
    '</span>' + badge(topic.status) + '</div><h1>' + h(topic.title) + '</h1><p>' + h(t("Giảng viên hướng dẫn ·")) + ' ' + h(topic.supervisor_name) +
    '</p></header>';
  const layout = (content) => header + '<div class="workspace-layout">' + '<nav class="workspace-nav" aria-label="' + h(t("Các mục của đề tài")) + '">' +
    tabLinks + '</nav><div class="workspace-content">' + content + '</div></div>';

  if (active === "materials") {
    const add = supervisor && topic.status !== "REJECTED" ? action(t("Thêm tài liệu"), () => modal(t("Thêm tài liệu hướng dẫn"), () => form(
      upload(t("Tệp hướng dẫn"), true, ".pdf,.docx,.pptx,.zip,.rar"), t("Lưu tài liệu"), async (element) => {
        await localRequest(endpoint + "/files", null, inputValues(element).file);
        await done(t("Đã thêm tài liệu cho nhóm."));
      })), "") : "";
    return layout('<div class="section-bar"><h2>' + h(t("Tài liệu hướng dẫn")) + '</h2>' + add + '</div>' +
      (materials.length ? panel(materials.map(file => '<div class="workspace-item"><div><h3>' + h(file.original_file_name) +
        '</h3><p class="subtle">' + date(file.uploaded_at) + '</p></div>' +
        inline(linkFile(t("Tải tệp"), endpoint + "/files/" + url(file.file_id)),
          supervisor && file.linked_entity_type === "RESEARCH_WORKSPACE" ? action(t("Gỡ tệp"), () =>
            confirmAction(t("Gỡ tài liệu khỏi nhóm"), t("Gỡ ") + file.original_file_name + t(" khỏi trang đề tài?"),
              () => api(endpoint + "/files/" + url(file.file_id), { method: "DELETE" }), t("Gỡ tệp")), "danger small") : "") +
        '</div>').join("")) :
        empty(t("Giảng viên hướng dẫn chưa đăng tài liệu."))));
  }
  if (active === "announcements") {
    const add = supervisor && members.length ? action(t("Đăng thông báo"), () => modal(t("Thông báo cho nhóm đề tài"), () => form(
      field(t("Tiêu đề"), "title", { max: 200 }) + textarea(t("Nội dung"), "content"), t("Đăng thông báo"), async (element) => {
        await post(endpoint + "/announcements", inputValues(element));
        await done(t("Đã gửi thông báo cho thành viên nhóm."));
      })), "") : "";
    return layout('<div class="section-bar"><h2>' + h(t("Thông báo từ giảng viên hướng dẫn")) + '</h2>' + add + '</div>' +
      (announcements.length ? panel(announcements.map(item => '<article class="entry"><h3>' + h(item.title) +
        '</h3><p class="subtle">' + h(item.sender_name) + ' · ' + date(item.sent_at) +
        '</p><p>' + h(item.content) + '</p></article>').join("")) : empty(t("Giảng viên hướng dẫn chưa đăng thông báo."))));
  }
  if (active === "reports") {
    const submit = submissionsOpen ? action(t("Nộp báo cáo"), () => {
      const key = crypto.randomUUID();
      modal(t("Nộp báo cáo nghiên cứu"), () => form(
        select(t("Loại báo cáo"), "reportType", [["PERIODIC", t("Định kỳ")], ["FINAL", t("Tổng kết")]]) +
        textarea(t("Ghi chú"), "note", "", false) + upload(t("Tệp báo cáo · tối đa 50 MB")), t("Nộp báo cáo"), async (element) => {
          const { file, ...values } = inputValues(element);
          await localRequest("/reports/topics/" + topicId, { ...values, phaseNumber: 1 }, file, "POST", key);
          await done(t("Đã nộp báo cáo."));
        }));
    }, "") : "";
    return layout('<div class="section-bar"><div><h2>' + h(t("Báo cáo của đề tài")) + '</h2><p class="subtle">' + h(t("Hạn nộp ·")) + ' ' +
      date(topic.report_deadline) + '</p></div>' + submit + '</div>' + reportTable(entries, null, true));
  }
  if (active === "members") {
    const person = (name, role) => '<li>' + icon("user") + '<div><strong>' + h(name) + '</strong><small>' + role + '</small></div></li>';
    return layout('<div class="section-bar"><h2>' + h(t("Thành viên đề tài")) + '</h2></div>' +
      panel('<ul class="workspace-members">' + person(topic.supervisor_name, t("Giảng viên hướng dẫn")) +
        members.map(member => person(member, t("Sinh viên"))).join("") + '</ul>' +
        (members.length ? "" : description(t("Chưa có sinh viên được duyệt.")))));
  }
  return layout('<div class="workspace-overview">' +
    panel('<h2>' + h(t("Mô tả và mục tiêu")) + '</h2><p class="workspace-text">' + h(topic.description_and_objectives) + '</p>' +
      (topic.expected_products ? '<h3>' + h(t("Sản phẩm dự kiến")) + '</h3><p class="workspace-text">' + h(topic.expected_products) + '</p>' : "")) +
    panel('<h2>' + h(t("Thông tin đề tài")) + '</h2>' + info([[t("Lĩnh vực"), h(topic.research_area)], [t("Hạn báo cáo"), date(topic.report_deadline)]]) +
      '<a class="text-link workspace-report-link" href="' + path + '/reports">' + h(t("Xem báo cáo")) + icon("arrow") + '</a>') + '</div>');
}

function reportTable(rows, actions = null, singleTopic = false) {
  return table([singleTopic ? t("Loại báo cáo") : t("Đề tài / Loại"), t("Nộp lúc"), t("Trạng thái"), t("Điểm và nhận xét"), t("Tệp"), ...(actions ? [t("Thao tác")] : [])],
    rows.map(row => [
      (singleTopic ? "" : h(row.title) + '<br>') + '<small class="subtle">' + (row.report_type === "FINAL" ? t("Tổng kết") : t("Định kỳ")) +
        t(" · Mốc ") + h(row.phase_number) + (row.version_no ? t(" · Lần nộp ") + h(row.version_no) : '') + '</small>',
      date(row.submitted_at), badge(row.submission_status),
      row.process_score == null ? "—" : h(row.process_score) + " / 10<br>" + h(row.lecturer_comment),
      row.attachment_file_id ? linkFile(t("Tải tệp"), "/reports/" + url(row.report_id) + "/files/" + url(row.attachment_file_id)) : "—",
      ...(actions ? [actions(row)] : [])
    ]));
}

async function tracking() {
  const rows = await get("/reports/tracking");
  const edit = (row) => row.attachment_file_id ? action(t("Chấm báo cáo"), () => modal(t("Nhận xét báo cáo"), () => form(
    field(t("Điểm quá trình"), "score", { type: "number", value: row.process_score, min: 0, max: 10, step: ".01" }) +
    textarea(t("Nhận xét"), "comment", row.lecturer_comment), t("Lưu đánh giá"), async (element) => {
      const values = inputValues(element);
      await put("/reports/" + url(row.report_id) + "/evaluation", { ...values, score: Number(values.score) });
      await done();
    }))) : row.report_type === "PERIODIC" ? action(t("Nhắc nộp"), () => confirmAction(t("Nhắc nộp báo cáo"),
      t("Gửi lời nhắc đến các thành viên nhóm?"), () => post("/reports/topics/" + url(row.topic_id) + "/remind"), t("Gửi nhắc"))) : "";
  return page(t("Theo dõi báo cáo"), t("Nhận xét, chấm điểm quá trình và nhắc các nhóm quá hạn.")) + reportTable(rows, edit);
}

async function appeals() {
  const [rows, groups] = await Promise.all([get("/appeals"), get("/reports/groups")]);
  const eligible = groups.filter(row => row.status === "EVALUATED");
  const button = eligible.length ? action(t("Gửi khiếu nại"), () => modal(t("Chọn đề tài cần phúc khảo"), () => form(
    select(t("Đề tài"), "topic", eligible.map(row => [row.topic_id, row.title])), t("Kiểm tra thời hạn"), async (element) => {
      const topic = inputValues(element).topic;
      const window = await get("/appeals/topics/" + url(topic) + "/window");
      modal(t("Khiếu nại điểm nghiệm thu"), () => {
        const times = info([[t("Công bố điểm"), date(window.publishedAt)], [t("Cửa sổ kết thúc"), date(window.closesAt)]]);
        return times + (window.eligible ? '<br>' + form(textarea(t("Lý do khiếu nại"), "reason") +
          upload(t("Tệp minh chứng · tối đa 50 MB"), true, ".pdf,.docx,.zip"), t("Gửi đơn"), async (appealForm) => {
            const { reason, file } = inputValues(appealForm);
            await localRequest("/appeals/topics/" + url(topic), { reason }, file);
            await done(t("Đã gửi đơn khiếu nại."));
          }) : description(t("Đề tài chưa đủ điều kiện gửi đơn tại thời điểm này.")));
      });
    })), "") : "";
  return page(t("Khiếu nại điểm"), t("Gửi đơn trong 7 ngày làm việc sau khi công bố kết quả."), button) +
    table([t("Đề tài"), t("Lý do"), t("Ngày nộp"), t("Trạng thái"), t("Kết quả")], rows.map(row => [
      h(row.title), h(row.appeal_reason), date(row.created_at), badge(row.status),
      row.new_appeal_score == null ? "—" : h(row.old_score) + " → " + h(row.new_appeal_score) + " / 10<br>" + h(row.council_resolution_comment)
    ]));
}

async function booking({ arg }) {
  const [rows, groups] = await Promise.all([get("/appointments"), get("/reports/groups")]);
  const selected = groups.find(row => row.topic_id === arg);
  const book = groups.length ? action(t("Đặt lịch hẹn"), () => modal(t("Chọn nhóm nghiên cứu"), () => form(
    select(t("Nhóm đề tài"), "topic", groups.map(row => [row.topic_id, row.title]), { value: selected?.topic_id ?? "" }),
    t("Tiếp tục"), async (element) => {
      const group = groups.find(row => row.topic_id === inputValues(element).topic);
      const note = await get("/appointments/schedule-note/" + url(group.supervisor_id));
      modal(t("Đặt lịch với ") + group.supervisor_name, () => description(note.general_schedule_note ?? t("Giảng viên chưa công bố lịch rảnh.")) +
        form('<div class="form-grid">' + dateField(t("Bắt đầu"), "startTime") + dateField(t("Kết thúc"), "endTime") + '</div>' +
          select(t("Hình thức"), "meetingMode", [["OFFLINE", t("Trực tiếp")], ["ONLINE", t("Trực tuyến")]]) +
          field(t("Địa điểm hoặc đường dẫn"), "location", { max: 255 }) + textarea(t("Nội dung trao đổi"), "content"),
          t("Gửi yêu cầu"), async (entry) => {
            await post("/appointments", { ...inputValues(entry), topicId: group.topic_id, lecturerId: group.supervisor_id });
            await done(t("Đã gửi yêu cầu lịch hẹn."));
          }));
    })), "") : "";
  return page(t("Đặt lịch hẹn"), t("Đặt hẹn với giảng viên hướng dẫn của nhóm, theo giờ Việt Nam."), book) + appointmentsTable(rows, false);
}

async function appointments() {
  const rows = await get("/appointments/supervision");
  const note = action(t("Cập nhật lịch rảnh"), () => modal(t("Lịch làm việc chung"), () =>
    form(textarea(t("Ghi chú lịch rảnh"), "note", "", false), t("Lưu lịch"), async (element) => {
      await put("/appointments/schedule-note", inputValues(element)); await done();
    })), "");
  return page(t("Quản lý lịch hẹn"), t("Xác nhận, từ chối hoặc hủy lịch với sinh viên."), note) + appointmentsTable(rows, true);
}

function appointmentsTable(rows, lecturer) {
  const endpoint = (row, actionName) => "/appointments/" + url(row.appointment_id) + "/" + actionName;
  return table([t("Đề tài"), lecturer ? t("Sinh viên") : t("Giảng viên"), t("Thời gian"), t("Nội dung"), t("Trạng thái"), t("Thao tác")], rows.map(row => [
    h(row.title), h(lecturer ? row.student_name : row.lecturer_name), date(row.start_time) + '<br>' + date(row.end_time),
    h(row.discussion_content) + '<br><small class="subtle">' + h(row.location_or_meeting_link) + '</small>',
    badge(row.status) + (row.rejection_reason ? '<br>' + h(row.rejection_reason) : ""),
    row.status === "CONFIRMED" ? action(t("Hủy lịch"), () => reasonAction(t("Hủy lịch hẹn"),
      (reason) => post(endpoint(row, "cancel"), reason)), "danger small") :
      row.status === "PENDING" && lecturer ? inline(action(t("Xác nhận"), () => confirmAction(t("Xác nhận lịch hẹn"),
        t("Chấp nhận lịch hẹn với ") + row.student_name + "?", () => post(endpoint(row, "confirm")), t("Xác nhận")), "small"),
      action(t("Từ chối"), () => reasonAction(t("Từ chối lịch hẹn"), (reason) => post(endpoint(row, "reject"), reason)), "danger small")) : ""
  ]));
}

export const researchViews = { topics, topic, periods, profile, registrations, supervision, applicants, reports, workspace, tracking, appeals,
  booking, appointments };
