import { t } from "../i18n.js";
import { parseJson, requestMultipart } from "../api.js";
import { h, action, modal, form, field, textarea, select, upload, done, description } from "../ui.js";

export function renderTopicProposalAction(periods) {
  const available = periods.filter((row) => row.status === "PROPOSAL_OPEN");
  return action(
    t("Đề xuất đề tài"),
    () =>
      modal(t("Đề xuất đề tài nghiên cứu"), () =>
        form(
          renderTopicFields(available.map((row) => [row.period_id, row.period_name])) +
            upload(t("Tài liệu hướng dẫn (tùy chọn)"), false, ".pdf,.docx,.pptx,.zip,.rar"),
          t("Gửi đề xuất"),
          async (element) => {
            const { file, ...data } = topicFormValues(element);
            if (!data.admissionCriteria.studyYears.length) {
              throw new Error(t("Vui lòng chọn ít nhất một năm học được tuyển."));
            }
            data.maxQuota = Number(data.maxQuota);
            await requestMultipart("/topics", data, file);
            await done(t("Đã gửi đề xuất cho hội đồng."));
          }
        )
      ),
    ""
  );
}

export function renderTopicFields(periodOptions, row = {}) {
  return (
    (periodOptions ? select(t("Đợt nghiên cứu"), "periodId", periodOptions, { placeholder: t("Chọn đợt") }) : "") +
    field(t("Tên đề tài"), "title", { value: row.title, max: 255 }) +
    '<div class="form-grid">' +
    field(t("Lĩnh vực"), "researchArea", { value: row.research_area, max: 150 }) +
    field(t("Số sinh viên tối đa"), "maxQuota", { type: "number", min: 1, max: 5, value: row.max_quota ?? 1 }) +
    "</div>" +
    textarea(t("Mô tả và mục tiêu"), "description", row.description_and_objectives) +
    textarea(t("Tiêu chí tuyển chọn"), "selectionCriteria", row.selection_criteria, false) +
    renderAdmissionFields(row, Boolean(periodOptions)) +
    textarea(t("Sản phẩm dự kiến"), "expectedProducts", row.expected_products, false)
  );
}

export function renderAdmissionFields(row, required = false) {
  const years = parseJson(row.eligible_study_years, []);
  return (
    field(t("GPA tối thiểu"), "minimumGpa", {
      type: "number",
      value: row.minimum_gpa,
      required,
      min: 0,
      max: 4,
      step: 0.01
    }) +
    '<fieldset class="study-year-options"><legend>' +
    h(t("Năm học được tuyển")) +
    "</legend>" +
    [1, 2, 3]
      .map(
        (year) =>
          '<label><input type="checkbox" name="studyYears" value="' +
          year +
          '"' +
          (years.includes(year) ? " checked" : "") +
          "> " +
          h(t("Năm {year}", { year })) +
          "</label>"
      )
      .join("") +
    description(
      t(
        required
          ? "Chọn ít nhất một năm học. Sinh viên chưa đủ điều kiện vẫn có thể nộp đơn ngoại lệ."
          : "Bỏ trống để không giới hạn. Sinh viên chưa đủ điều kiện vẫn có thể nộp đơn ngoại lệ."
      )
    ) +
    "</fieldset>"
  );
}

export function topicFormValues(element) {
  const values = new FormData(element);
  const { minimumGpa, studyYears, ...data } = Object.fromEntries(values);
  data.admissionCriteria = {
    minimumGpa: minimumGpa === "" ? null : Number(minimumGpa),
    studyYears: values.getAll("studyYears").map(Number)
  };
  return data;
}
