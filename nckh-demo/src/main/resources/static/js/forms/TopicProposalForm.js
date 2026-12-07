import { t } from "../i18n.js";
import { requestMultipart } from "../api.js";
import { action, modal, form, field, textarea, select, upload, inputValues, done } from "../ui.js";

export function renderTopicProposalAction(periods) {
  const available = periods.filter(row => row.status === "PROPOSAL_OPEN");
  return action(t("Đề xuất đề tài"), () => modal(t("Đề xuất đề tài nghiên cứu"), () => form(
    renderTopicFields(available.map(row => [row.period_id, row.period_name])) +
    upload(t("Tài liệu hướng dẫn (tùy chọn)"), false, ".pdf,.docx,.pptx,.zip,.rar"), t("Gửi đề xuất"),
    async (element) => {
      const { file, ...data } = inputValues(element);
      data.maxQuota = Number(data.maxQuota);
      await requestMultipart("/topics", data, file);
      await done(t("Đã gửi đề xuất cho hội đồng."));
    })), "");
}

export function renderTopicFields(periodOptions, row = {}) {
  return (periodOptions ? select(t("Đợt nghiên cứu"), "periodId", periodOptions, { placeholder: t("Chọn đợt") }) : "") +
    field(t("Tên đề tài"), "title", { value: row.title, max: 255 }) +
    '<div class="form-grid">' + field(t("Lĩnh vực"), "researchArea", { value: row.research_area, max: 150 }) +
    field(t("Chỉ tiêu"), "maxQuota", { type: "number", min: 1, max: 5, value: row.max_quota ?? 1 }) + '</div>' +
    textarea(t("Mô tả và mục tiêu"), "description", row.description_and_objectives) +
    textarea(t("Tiêu chí tuyển chọn"), "selectionCriteria", row.selection_criteria, false) +
    textarea(t("Sản phẩm dự kiến"), "expectedProducts", row.expected_products, false);
}
