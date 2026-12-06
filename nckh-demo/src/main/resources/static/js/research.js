import { api, get, post, put, multipart, fileLink } from "./api.js";
import { h, url, state, has, date, badge, page, panel, info, table, inline, btnLink, action, modal, form,
  field, textarea, select, upload, inputValues, done, confirmAction, reasonAction, empty, description } from "./ui.js";

const arrayValues = (str) => String(str ?? "").split(",").map(item => item.trim()).filter(Boolean);
const parse = (json, fallback) => { try { return JSON.parse(json) ?? fallback; } catch { return fallback; } };
const dateField = (label, name, required = true) => field(label, name, { type: "datetime-local", required });
const linkFile = (label, path) => btnLink(label, fileLink(path));
const localRequest = (path, data, file, method = "POST") => api(path, { method, body: multipart(data, file) });
const heading = (row) => '<strong>' + h(row.title) + '</strong><br><small class="subtle">' + h(row.topic_code ?? "") + '</small>';

async function topics({ arg, topicCard }) {
  const search = new URLSearchParams(arg);
  const [catalog, periods] = await Promise.all([get("/topics?" + search), get("/periods")]);
  const filters = form(field("Từ khóa", "q", { value: search.get("q"), required: false }) +
    select("Đợt nghiên cứu", "period", periods.map(row => [row.period_id, row.period_name]),
      { value: search.get("period"), required: false, placeholder: "Tất cả các đợt" }) +
    select("Trạng thái", "status", [["APPROVED", "Đã duyệt"], ["FULL_QUOTA", "Đủ chỉ tiêu"], ["IN_PROGRESS", "Đang thực hiện"],
      ["EVALUATED", "Đã chấm"]], { value: search.get("status"), required: false, placeholder: "Tất cả trạng thái" }), "Tìm kiếm",
    (element) => { location.hash = "#topics/" + url(new URLSearchParams(inputValues(element)).toString()); }, "filter");
  const pagination = (next, label) => {
    const copy = new URLSearchParams(search);
    copy.set("page", String(next));
    return btnLink(label, "#topics/" + url(copy.toString()));
  };
  return page("Tra cứu đề tài", "Tìm theo tên đề tài, mã, lĩnh vực hoặc giảng viên hướng dẫn.") + panel(filters) +
    '<div class="section-bar"><h2>' + h(catalog.total) + ' đề tài</h2>' + inline(
      catalog.page > 0 ? pagination(catalog.page - 1, "Trang trước") : "",
      (catalog.page + 1) * catalog.pageSize < catalog.total ? pagination(catalog.page + 1, "Trang sau") : "") + '</div>' +
    (catalog.items.length ? '<div class="topic-grid">' + catalog.items.map(topicCard).join("") + '</div>' : empty("Không tìm thấy đề tài phù hợp."));
}

async function topic({ arg, login }) {
  const detail = await get("/topics/" + url(arg));
  const register = () => {
    if (!state.actor) { login(); return; }
    const key = crypto.randomUUID();
    confirmAction("Đăng ký đề tài", "Gửi hồ sơ hiện tại của bạn cho giảng viên hướng dẫn?",
      () => api("/registrations/topics/" + url(arg), { method: "POST", key }), "Gửi đăng ký");
  };
  const button = detail.is_registration_open && detail.status === "APPROVED" && (!state.actor || has("STUDENT")) ?
    action("Đăng ký đề tài", register, "") : "";
  return page(detail.title, detail.topic_code + " · " + detail.research_area, button) + panel(info([
    ["Giảng viên hướng dẫn", h(detail.supervisor_name)], ["Đợt nghiên cứu", h(detail.period_name)],
    ["Trạng thái", badge(detail.status)], ["Số lượng đăng ký đã duyệt", h(detail.current_approved_students + " / " + detail.max_quota)],
    ...(detail.final_defense_score == null ? [] : [["Điểm nghiệm thu", h(detail.final_defense_score) + " / 10"]])
  ])) + panel('<h2>Mô tả và mục tiêu</h2><p>' + h(detail.description_and_objectives) + '</p>' +
    (detail.selection_criteria ? '<h3>Tiêu chí tuyển chọn</h3><p>' + h(detail.selection_criteria) + '</p>' : "") +
    (detail.expected_products ? '<h3>Sản phẩm dự kiến</h3><p>' + h(detail.expected_products) + '</p>' : "")) +
    (detail.guidance_files?.length ? panel('<h2>Tài liệu hướng dẫn</h2>' + inline(...detail.guidance_files.map(file =>
      state.actor ? linkFile(file.original_file_name, "/topics/" + url(arg) + "/files/" + url(file.file_id))
        : action(file.original_file_name, login)))) : "");
}

async function periods() {
  const period = await get("/periods/current");
  const create = has("DEAN") ? action("Công bố đợt", () => modal("Công bố đợt nghiên cứu", () => form(
    field("Tên đợt", "name", { max: 150 }) + field("Năm học", "academicYear", { value: "2026–2027", max: 32 }) +
    '<div class="form-grid">' + dateField("Bắt đầu nhận đề xuất", "proposalStart") + dateField("Hạn đề xuất", "proposalEnd") +
    dateField("Hạn phê duyệt", "approvalEnd") + dateField("Mở đăng ký", "registrationStart") +
    dateField("Kết thúc đăng ký", "registrationEnd") + dateField("Hạn báo cáo", "reportDeadline") +
    dateField("Ngày nghiệm thu", "defenseDate") + dateField("Công bố kết quả", "resultPublishDate") + '</div>',
    "Công bố", async (element) => { await post("/periods", inputValues(element)); await done("Đã công bố đợt nghiên cứu."); })), "") : "";
  const header = page("Lịch NCKH", "Các mốc của đợt hiện hành theo giờ Việt Nam (UTC+7).", create);
  if (!period) return header + empty("Chưa có đợt nghiên cứu đã công bố.");
  return header + '<section class="panel period-panel"><div class="section-bar"><div><h2>' + h(period.period_name) +
    '</h2><p class="subtle">Năm học ' + h(period.academic_year) + '</p></div>' + badge(period.status) + '</div>' + info([
      ["Bắt đầu nhận đề xuất", date(period.proposal_start_date)], ["Hạn đề xuất", date(period.proposal_end_date)],
      ["Hạn phê duyệt", date(period.approval_end_date)], ["Mở đăng ký", date(period.registration_start_date)],
      ["Đóng đăng ký", date(period.registration_end_date)], ["Hạn báo cáo", date(period.report_deadline)],
      ["Nghiệm thu", date(period.defense_date)], ["Công bố điểm", date(period.result_publish_date)]
    ]) + '</section>';
}

async function profile() {
  const row = await get("/profile");
  const sync = action("Đồng bộ từ Nhà trường", async () => { await post("/profile/sync"); await done("Đã đồng bộ thông tin học vụ."); }, "");
  const edit = form(field("Số điện thoại", "phoneNumber", { value: row.phone_number, required: false, max: 20 }) +
    field("Kỹ năng (phân cách bằng dấu phẩy)", "skills", { value: parse(row.skills_json, []).join(", "), required: false }) +
    field("Hướng nghiên cứu quan tâm", "researchInterests", { value: parse(row.research_interests_json, []).join(", "), required: false }) +
    textarea("Kinh nghiệm", "experiences", row.experiences, false) +
    upload("CV tùy chọn · tối đa 5 MB", false, ".pdf,.png,.jpg,.jpeg,.txt"), "Lưu hồ sơ", async (element) => {
      const values = inputValues(element);
      const data = { phoneNumber: values.phoneNumber, skills: arrayValues(values.skills), experiences: values.experiences,
        researchInterests: arrayValues(values.researchInterests) };
      await localRequest("/profile", data, values.file, "PUT");
      await done("Đã cập nhật hồ sơ.");
    });
  return page("Hồ sơ cá nhân", "Thông tin học vụ được cập nhật từ dữ liệu Nhà trường.", sync) + panel(info([
    ["Sinh viên", h(row.full_name)], ["Mã sinh viên", h(row.student_code)], ["Lớp", h(row.class_name ?? "—")],
    ["Khóa", h(row.academic_year ?? "—")], ["GPA", h(row.gpa ?? "—")], ["CPA", h(row.cpa ?? "—")],
    ["Email", h(row.email)], ["CV", row.cv_file_id ? linkFile("Tải CV", "/profile/cv/" + url(row.cv_file_id)) : "Chưa tải lên"]
  ])) + panel('<h2>Thông tin tự khai</h2>' + edit);
}

async function registrations() {
  const rows = await get("/registrations");
  return page("Đăng ký của tôi", "Theo dõi tình trạng hồ sơ đã nộp.", btnLink("Tra cứu đề tài", "#topics", "")) +
    table(["Đề tài", "Ngày gửi", "Trạng thái", "Phản hồi"], rows.map(row =>
      [heading(row), date(row.registered_at), badge(row.status), h(row.rejection_or_cancel_reason ?? "—")]));
}

function topicFields(periodOptions, row = {}) {
  return (periodOptions ? select("Đợt nghiên cứu", "periodId", periodOptions, { placeholder: "Chọn đợt" }) : "") +
    field("Tên đề tài", "title", { value: row.title, max: 255 }) +
    '<div class="form-grid">' + field("Lĩnh vực", "researchArea", { value: row.research_area, max: 150 }) +
    field("Chỉ tiêu", "maxQuota", { type: "number", min: 1, max: 5, value: row.max_quota ?? 1 }) + '</div>' +
    textarea("Mô tả và mục tiêu", "description", row.description_and_objectives) +
    textarea("Tiêu chí tuyển chọn", "selectionCriteria", row.selection_criteria, false) +
    textarea("Sản phẩm dự kiến", "expectedProducts", row.expected_products, false);
}

async function supervision() {
  const [rows, periods] = await Promise.all([get("/topics/supervision"), get("/periods")]);
  const available = periods.filter(row => row.status === "PROPOSAL_OPEN");
  const propose = action("Đề xuất đề tài", () => modal("Đề xuất đề tài nghiên cứu", () => form(
    topicFields(available.map(row => [row.period_id, row.period_name])) +
    upload("Tài liệu hướng dẫn (tùy chọn)", false, ".pdf,.docx,.pptx,.zip,.rar"), "Gửi đề xuất",
    async (element) => {
      const { file, ...data } = inputValues(element);
      data.maxQuota = Number(data.maxQuota);
      await localRequest("/topics", data, file);
      await done("Đã gửi đề xuất cho hội đồng.");
    })), "");
  const edit = (row) => action(row.is_core_locked ? "Thêm tài liệu" : "Cập nhật", () => modal(row.title, () => {
    const fields = row.is_core_locked ? description("Đề tài đã được phê duyệt. Các trường cốt lõi đã khóa.") : topicFields(null, row);
    return form(fields + upload("Tài liệu hướng dẫn", Boolean(row.is_core_locked), ".pdf,.docx,.pptx,.zip,.rar"), "Lưu thay đổi", async (element) => {
      const { file, ...data } = inputValues(element);
      if (!row.is_core_locked) data.maxQuota = Number(data.maxQuota);
      await localRequest("/topics/" + url(row.topic_id), row.is_core_locked ? null : data, file, "PUT");
      await done();
    });
  }));
  const guidance = (row) => action("Tài liệu", async () => {
    const files = await get("/topics/supervision/" + url(row.topic_id) + "/files");
    modal("Tài liệu hướng dẫn", () => files.length ? files.map(file => '<div class="entry">' + h(file.original_file_name) + ' ' +
      action("Xóa", () => confirmAction("Xóa tài liệu hướng dẫn", "Gỡ tệp " + file.original_file_name + " khỏi đề tài?",
        () => api("/topics/" + url(row.topic_id) + "/files/" + url(file.file_id), { method: "DELETE" }), "Xóa"), "danger small") +
      '</div>').join("") : empty("Chưa có tài liệu hướng dẫn."));
  });
  return page("Đề tài hướng dẫn", "Đề xuất đề tài và cập nhật tài liệu cho nhóm nghiên cứu.", propose) +
    table(["Đề tài", "Đợt NCKH", "Trạng thái", "Chỉ tiêu", "Thao tác"], rows.map(row =>
      [heading(row), h(row.period_name), badge(row.status), h(row.max_quota),
        inline(btnLink("Mở đề tài", "#workspace/" + url(row.topic_id)), row.status === "REJECTED" ? "" : edit(row), guidance(row))]));
}

async function applicants() {
  const rows = await get("/registrations/applicants");
  const path = (row, decision) => "/registrations/" + url(row.registration_id) + "/" + decision;
  function actions(row) {
    if (row.status === "PENDING") return inline(
      action("Duyệt", () => confirmAction("Duyệt đăng ký", "Duyệt " + row.full_name + " vào nhóm " + row.title + "?",
        () => post(path(row, "approve")), "Duyệt"), "small"),
      action("Từ chối", () => reasonAction("Từ chối đăng ký", (reason) => post(path(row, "reject"), reason)), "danger small"));
    if (row.status === "APPROVED") return action("Hủy phân công", () => reasonAction("Hủy phân công sinh viên",
      (reason) => post(path(row, "unassign"), reason)), "danger small");
    return "";
  }
  function snapshot(row) {
    const record = parse(row.profile_snapshot_json, {});
    return action("Xem hồ sơ", () => modal("Hồ sơ tại thời điểm đăng ký", () => info([
      ["Sinh viên", h(record.full_name ?? row.full_name)], ["Mã sinh viên", h(record.student_code ?? "—")],
      ["Lớp", h(record.class_name ?? "—")], ["GPA / CPA", h((record.gpa ?? "—") + " / " + (record.cpa ?? "—"))],
      ["Kỹ năng", h(parse(record.skills_json, []).join(", ") || "—")], ["Kinh nghiệm", h(record.experiences ?? "—")]
    ]) + (record.cv_file_id ? '<p>' + linkFile("Tải CV đã nộp", "/registrations/" + url(row.registration_id) +
      "/files/" + url(record.cv_file_id)) + '</p>' : "")));
  }
  return page("Hồ sơ đăng ký", "Hồ sơ của sinh viên đăng ký vào đề tài bạn hướng dẫn.") +
    table(["Sinh viên", "Đề tài", "Trạng thái", "Thao tác"], rows.map(row =>
      [h(row.full_name), heading(row), badge(row.status), inline(snapshot(row), actions(row))]));
}

async function reports() {
  const topic = await get("/workspaces/current");
  const header = page("Nhóm và báo cáo", "Đề tài bạn đã tham gia trong đợt NCKH hiện hành.");
  if (!topic) return header + panel('<h2>Chưa tham gia đề tài</h2>' +
    description("Đề tài sẽ xuất hiện ở đây sau khi giảng viên duyệt đăng ký của bạn.") +
    inline(btnLink("Đăng ký của tôi", "#registrations"), btnLink("Tra cứu đề tài", "#topics")));
  const path = "#workspace/" + url(topic.topic_id);
  return header + '<article class="workspace-card"><div class="workspace-card-title"><p>' + h(topic.topic_code) + ' · ' +
    h(topic.period_name) + '</p><h2><a href="' + path + '">' + h(topic.title) + '</a></h2></div>' +
    '<div class="workspace-card-content">' + info([
      ["Giảng viên hướng dẫn", h(topic.supervisor_name)], ["Trạng thái", badge(topic.status)],
      ["Lĩnh vực", h(topic.research_area)], ["Hạn báo cáo", date(topic.report_deadline)]
    ]) + btnLink("Mở đề tài", path, "") + '</div></article>';
}

async function workspace({ arg, secondary }) {
  const topicId = url(arg);
  const endpoint = "/workspaces/" + topicId;
  const data = await get(endpoint);
  const { topic, supervisor, submissionsOpen, members, materials, announcements, reports: entries } = data;
  const tabs = [["overview", "Tổng quan"], ["materials", "Tài liệu"], ["announcements", "Thông báo"], ["reports", "Báo cáo"]];
  const active = tabs.some(([key]) => key === secondary) ? secondary : "overview";
  const path = "#workspace/" + topicId;
  const tabLinks = tabs.map(([key, label]) =>
    '<a href="' + path + '/' + key + '"' + (key === active ? ' aria-current="page"' : '') + '>' + h(label) + '</a>').join("");
  const back = supervisor ? ["#supervision", "Đề tài hướng dẫn"] : ["#reports", "Nhóm và báo cáo"];
  const header = '<p class="crumb"><a href="' + back[0] + '">' + back[1] + '</a><span>/</span>' + h(topic.topic_code) + '</p>' +
    '<header class="workspace-header"><div class="workspace-header-meta"><span>' + h(topic.topic_code) + ' · ' + h(topic.period_name) +
    '</span>' + badge(topic.status) + '</div><h1>' + h(topic.title) + '</h1><p>Giảng viên hướng dẫn · ' + h(topic.supervisor_name) +
    '</p></header><nav class="workspace-nav" aria-label="Các mục của đề tài">' + tabLinks + '</nav>';

  if (active === "materials") {
    const add = supervisor && topic.status !== "REJECTED" ? action("Thêm tài liệu", () => modal("Thêm tài liệu hướng dẫn", () => form(
      upload("Tệp hướng dẫn", true, ".pdf,.docx,.pptx,.zip,.rar"), "Lưu tài liệu", async (element) => {
        await localRequest(endpoint + "/files", null, inputValues(element).file);
        await done("Đã thêm tài liệu cho nhóm.");
      })), "") : "";
    return header + '<div class="section-bar"><h2>Tài liệu hướng dẫn</h2>' + add + '</div>' +
      (materials.length ? panel(materials.map(file => '<div class="workspace-item"><div><h3>' + h(file.original_file_name) +
        '</h3><p class="subtle">' + date(file.uploaded_at) + '</p></div>' +
        inline(linkFile("Tải tệp", endpoint + "/files/" + url(file.file_id)),
          supervisor && file.linked_entity_type === "RESEARCH_WORKSPACE" ? action("Gỡ tệp", () =>
            confirmAction("Gỡ tài liệu khỏi nhóm", "Gỡ " + file.original_file_name + " khỏi trang đề tài?",
              () => api(endpoint + "/files/" + url(file.file_id), { method: "DELETE" }), "Gỡ tệp"), "danger small") : "") +
        '</div>').join("")) :
        empty("Giảng viên hướng dẫn chưa đăng tài liệu."));
  }
  if (active === "announcements") {
    const add = supervisor && members.length ? action("Đăng thông báo", () => modal("Thông báo cho nhóm đề tài", () => form(
      field("Tiêu đề", "title", { max: 200 }) + textarea("Nội dung", "content"), "Đăng thông báo", async (element) => {
        await post(endpoint + "/announcements", inputValues(element));
        await done("Đã gửi thông báo cho thành viên nhóm.");
      })), "") : "";
    return header + '<div class="section-bar"><h2>Thông báo từ giảng viên hướng dẫn</h2>' + add + '</div>' +
      (announcements.length ? panel(announcements.map(item => '<article class="entry"><h3>' + h(item.title) +
        '</h3><p class="subtle">' + h(item.sender_name) + ' · ' + date(item.sent_at) +
        '</p><p>' + h(item.content) + '</p></article>').join("")) : empty("Giảng viên hướng dẫn chưa đăng thông báo."));
  }
  if (active === "reports") {
    const submit = submissionsOpen ? action("Nộp báo cáo", () => modal("Nộp báo cáo nghiên cứu", () => form(
      select("Loại báo cáo", "reportType", [["PERIODIC", "Định kỳ"], ["FINAL", "Tổng kết"]]) +
      textarea("Ghi chú", "note", "", false) + upload("Tệp báo cáo · tối đa 50 MB"), "Nộp báo cáo", async (element) => {
        const { file, ...values } = inputValues(element);
        await localRequest("/reports/topics/" + topicId, { ...values, phaseNumber: 1 }, file);
        await done("Đã nộp báo cáo.");
      })), "") : "";
    return header + '<div class="section-bar"><div><h2>Báo cáo của đề tài</h2><p class="subtle">Hạn nộp · ' +
      date(topic.report_deadline) + '</p></div>' + submit + '</div>' + reportTable(entries, null, true);
  }
  return header + '<div class="workspace-overview">' +
    panel('<h2>Mô tả và mục tiêu</h2><p class="workspace-text">' + h(topic.description_and_objectives) + '</p>' +
      (topic.expected_products ? '<h3>Sản phẩm dự kiến</h3><p class="workspace-text">' + h(topic.expected_products) + '</p>' : "")) +
    panel('<h2>Nhóm nghiên cứu</h2>' + info([["Lĩnh vực", h(topic.research_area)], ["Hạn báo cáo", date(topic.report_deadline)]]) +
      '<h3 class="workspace-members-title">Thành viên</h3>' + (members.length ? '<ul class="workspace-members">' +
        members.map(member => '<li>' + h(member) + '</li>').join("") + '</ul>' : description("Chưa có sinh viên được duyệt."))) + '</div>';
}

function reportTable(rows, actions = null, singleTopic = false) {
  return table([singleTopic ? "Loại báo cáo" : "Đề tài / Loại", "Nộp lúc", "Trạng thái", "Điểm và nhận xét", "Tệp", ...(actions ? ["Thao tác"] : [])],
    rows.map(row => [
      (singleTopic ? "" : h(row.title) + '<br>') + '<small class="subtle">' + (row.report_type === "FINAL" ? "Tổng kết" : "Định kỳ") +
        ' · Mốc ' + h(row.phase_number) + (row.version_no ? ' · Lần nộp ' + h(row.version_no) : '') + '</small>',
      date(row.submitted_at), badge(row.submission_status),
      row.process_score == null ? "—" : h(row.process_score) + " / 10<br>" + h(row.lecturer_comment),
      row.attachment_file_id ? linkFile("Tải tệp", "/reports/" + url(row.report_id) + "/files/" + url(row.attachment_file_id)) : "—",
      ...(actions ? [actions(row)] : [])
    ]));
}

async function tracking() {
  const rows = await get("/reports/tracking");
  const edit = (row) => row.attachment_file_id ? action("Chấm báo cáo", () => modal("Nhận xét báo cáo", () => form(
    field("Điểm quá trình", "score", { type: "number", value: row.process_score, min: 0, max: 10, step: ".01" }) +
    textarea("Nhận xét", "comment", row.lecturer_comment), "Lưu đánh giá", async (element) => {
      const values = inputValues(element);
      await put("/reports/" + url(row.report_id) + "/evaluation", { ...values, score: Number(values.score) });
      await done();
    }))) : row.report_type === "PERIODIC" ? action("Nhắc nộp", () => confirmAction("Nhắc nộp báo cáo",
      "Gửi lời nhắc đến các thành viên nhóm?", () => post("/reports/topics/" + url(row.topic_id) + "/remind"), "Gửi nhắc")) : "";
  return page("Theo dõi báo cáo", "Nhận xét, chấm điểm quá trình và nhắc các nhóm quá hạn.") + reportTable(rows, edit);
}

async function appeals() {
  const [rows, groups] = await Promise.all([get("/appeals"), get("/reports/groups")]);
  const eligible = groups.filter(row => row.status === "EVALUATED");
  const button = eligible.length ? action("Gửi khiếu nại", () => modal("Chọn đề tài cần phúc khảo", () => form(
    select("Đề tài", "topic", eligible.map(row => [row.topic_id, row.title])), "Kiểm tra thời hạn", async (element) => {
      const topic = inputValues(element).topic;
      const window = await get("/appeals/topics/" + url(topic) + "/window");
      modal("Khiếu nại điểm nghiệm thu", () => {
        const times = info([["Công bố điểm", date(window.publishedAt)], ["Cửa sổ kết thúc", date(window.closesAt)]]);
        return times + (window.eligible ? '<br>' + form(textarea("Lý do khiếu nại", "reason") +
          upload("Tệp minh chứng · tối đa 50 MB", true, ".pdf,.docx,.zip"), "Gửi đơn", async (appealForm) => {
            const { reason, file } = inputValues(appealForm);
            await localRequest("/appeals/topics/" + url(topic), { reason }, file);
            await done("Đã gửi đơn khiếu nại.");
          }) : description("Đề tài chưa đủ điều kiện gửi đơn tại thời điểm này."));
      });
    })), "") : "";
  return page("Khiếu nại điểm", "Gửi đơn trong 7 ngày làm việc sau khi công bố kết quả.", button) +
    table(["Đề tài", "Lý do", "Ngày nộp", "Trạng thái", "Kết quả"], rows.map(row => [
      h(row.title), h(row.appeal_reason), date(row.created_at), badge(row.status),
      row.new_appeal_score == null ? "—" : h(row.old_score) + " → " + h(row.new_appeal_score) + " / 10<br>" + h(row.council_resolution_comment)
    ]));
}

async function booking({ arg }) {
  const [rows, groups] = await Promise.all([get("/appointments"), get("/reports/groups")]);
  const selected = groups.find(row => row.topic_id === arg);
  const book = groups.length ? action("Đặt lịch hẹn", () => modal("Chọn nhóm nghiên cứu", () => form(
    select("Nhóm đề tài", "topic", groups.map(row => [row.topic_id, row.title]), { value: selected?.topic_id ?? "" }),
    "Tiếp tục", async (element) => {
      const group = groups.find(row => row.topic_id === inputValues(element).topic);
      const note = await get("/appointments/schedule-note/" + url(group.supervisor_id));
      modal("Đặt lịch với " + group.supervisor_name, () => description(note.general_schedule_note ?? "Giảng viên chưa công bố lịch rảnh.") +
        form('<div class="form-grid">' + dateField("Bắt đầu", "startTime") + dateField("Kết thúc", "endTime") + '</div>' +
          select("Hình thức", "meetingMode", [["OFFLINE", "Trực tiếp"], ["ONLINE", "Trực tuyến"]]) +
          field("Địa điểm hoặc đường dẫn", "location", { max: 255 }) + textarea("Nội dung trao đổi", "content"),
          "Gửi yêu cầu", async (entry) => {
            await post("/appointments", { ...inputValues(entry), topicId: group.topic_id, lecturerId: group.supervisor_id });
            await done("Đã gửi yêu cầu lịch hẹn.");
          }));
    })), "") : "";
  return page("Đặt lịch hẹn", "Đặt hẹn với giảng viên hướng dẫn của nhóm, theo giờ Việt Nam.", book) + appointmentsTable(rows, false);
}

async function appointments() {
  const rows = await get("/appointments/supervision");
  const note = action("Cập nhật lịch rảnh", () => modal("Lịch làm việc chung", () =>
    form(textarea("Ghi chú lịch rảnh", "note", "", false), "Lưu lịch", async (element) => {
      await put("/appointments/schedule-note", inputValues(element)); await done();
    })), "");
  return page("Quản lý lịch hẹn", "Xác nhận, từ chối hoặc hủy lịch với sinh viên.", note) + appointmentsTable(rows, true);
}

function appointmentsTable(rows, lecturer) {
  const endpoint = (row, actionName) => "/appointments/" + url(row.appointment_id) + "/" + actionName;
  return table(["Đề tài", lecturer ? "Sinh viên" : "Giảng viên", "Thời gian", "Nội dung", "Trạng thái", "Thao tác"], rows.map(row => [
    h(row.title), h(lecturer ? row.student_name : row.lecturer_name), date(row.start_time) + '<br>' + date(row.end_time),
    h(row.discussion_content) + '<br><small class="subtle">' + h(row.location_or_meeting_link) + '</small>',
    badge(row.status) + (row.rejection_reason ? '<br>' + h(row.rejection_reason) : ""),
    row.status === "CONFIRMED" ? action("Hủy lịch", () => reasonAction("Hủy lịch hẹn",
      (reason) => post(endpoint(row, "cancel"), reason)), "danger small") :
      row.status === "PENDING" && lecturer ? inline(action("Xác nhận", () => confirmAction("Xác nhận lịch hẹn",
        "Chấp nhận lịch hẹn với " + row.student_name + "?", () => post(endpoint(row, "confirm")), "Xác nhận"), "small"),
      action("Từ chối", () => reasonAction("Từ chối lịch hẹn", (reason) => post(endpoint(row, "reject"), reason)), "danger small")) : ""
  ]));
}

export const researchViews = { topics, topic, periods, profile, registrations, supervision, applicants, reports, workspace, tracking, appeals,
  booking, appointments };
