import { t } from "../i18n.js";
import {
  h,
  url,
  state,
  topicBadge,
  statusOptions,
  page,
  panel,
  info,
  inline,
  btnLink,
  action,
  form,
  field,
  select,
  inputValues,
  empty,
  downloadLink
} from "../ui.js";
import { renderTopicCard } from "../components/topicDisplay.js";
import {
  renderAdmissionCriteria,
  renderEligibilityWarning,
  renderRegistrationAction,
  renderRegistrationNotice
} from "./TopicRegistrationForm.js";

export function renderTopicSearch({ arg, data: [catalog, periods] }) {
  const search = new URLSearchParams(arg);
  const filters = form(
    field(t("Từ khóa"), "q", { value: search.get("q"), required: false }) +
      field(t("Lĩnh vực"), "area", { value: search.get("area"), required: false }) +
      select(
        t("Đợt nghiên cứu"),
        "period",
        periods.map((row) => [row.period_id, row.period_name]),
        { value: search.get("period"), required: false, placeholder: t("Tất cả các đợt") }
      ) +
      select(
        t("Trạng thái"),
        "status",
        statusOptions("APPROVED", "FULL_QUOTA", "IN_PROGRESS", "UNDER_EVALUATION", "EVALUATED", "UNDER_APPEAL"),
        {
          value: search.get("status"),
          required: false,
          placeholder: t("Tất cả trạng thái")
        }
      ),
    t("Tìm kiếm"),
    (element) => {
      location.hash = "#topics/" + url(new URLSearchParams(inputValues(element)).toString());
    },
    "filter"
  );
  const pagination = (next, label) => {
    const copy = new URLSearchParams(search);
    copy.set("page", String(next));
    return btnLink(label, "#topics/" + url(copy.toString()));
  };
  return (
    page(t("Tra cứu đề tài"), t("Tìm theo tên đề tài, mã, lĩnh vực hoặc giảng viên hướng dẫn.")) +
    panel(filters) +
    '<div class="section-bar"><h2>' +
    h(t("Số đề tài: {count}", { count: catalog.total })) +
    "</h2>" +
    inline(
      catalog.page > 0 ? pagination(catalog.page - 1, t("Trang trước")) : "",
      (catalog.page + 1) * catalog.pageSize < catalog.total ? pagination(catalog.page + 1, t("Trang sau")) : ""
    ) +
    "</div>" +
    (catalog.items.length
      ? '<div class="topic-grid">' + catalog.items.map(renderTopicCard).join("") + "</div>"
      : empty(t("Không tìm thấy đề tài phù hợp.")))
  );
}

export function renderTopicDetail({ arg, login, data: detail }) {
  const button = renderRegistrationAction(detail, arg, login);
  const fullQuota =
    detail.status === "FULL_QUOTA" ||
    (detail.max_quota != null && detail.current_approved_students >= detail.max_quota);
  const fullQuotaBanner = fullQuota
    ? '<div class="eligibility-warning" role="status"><strong>' +
      h(t("Cảnh báo hết chỉ tiêu")) +
      "</strong><p>" +
      h(t("Đề tài đã đủ số lượng sinh viên đăng ký và tạm ngừng nhận thêm hồ sơ mới.")) +
      "</p></div>"
    : "";
  return (
    page(detail.title, detail.topic_code + " · " + detail.research_area, button) +
    panel(
      info([
        [t("Giảng viên hướng dẫn"), h(detail.supervisor_name)],
        [t("Đợt nghiên cứu"), h(detail.period_name)],
        [t("Trạng thái"), topicBadge(detail)],
        [t("Số lượng đăng ký đã duyệt"), h(detail.current_approved_students + " / " + detail.max_quota)],
        ...(detail.final_defense_score == null ? [] : [[t("Điểm nghiệm thu"), h(detail.final_defense_score) + " / 10"]])
      ])
    ) +
    fullQuotaBanner +
    renderRegistrationNotice(detail.eligibility) +
    panel(
      "<h2>" +
        h(t("Mô tả và mục tiêu")) +
        "</h2><p>" +
        h(detail.description_and_objectives) +
        "</p>" +
        (detail.selection_criteria
          ? "<h3>" + h(t("Tiêu chí tuyển chọn")) + "</h3><p>" + h(detail.selection_criteria) + "</p>"
          : "") +
        renderAdmissionCriteria(detail) +
        renderEligibilityWarning(detail.eligibility) +
        (detail.expected_products
          ? "<h3>" + h(t("Sản phẩm dự kiến")) + "</h3><p>" + h(detail.expected_products) + "</p>"
          : "")
    ) +
    (detail.guidance_files?.length
      ? panel(
          "<h2>" +
            h(t("Tài liệu hướng dẫn")) +
            "</h2>" +
            inline(
              ...detail.guidance_files.map((file) =>
                state.actor
                  ? downloadLink(file.original_file_name, "/topics/" + url(arg) + "/files/" + url(file.file_id))
                  : action(file.original_file_name, login)
              )
            )
        )
      : "")
  );
}
