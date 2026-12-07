import { t } from "../i18n.js";
import { get, post, put } from "../api.js";
import { url, page, action, modal, form, field, textarea, inputValues, done, confirmAction } from "../ui.js";
import { renderReportTable } from "../components/ReportTable.js";

export async function renderReportTracking() {
  const rows = await get("/reports/tracking");
  const edit = (row) => row.attachment_file_id ? action(t("Chấm báo cáo"), () => modal(t("Nhận xét báo cáo"), () => form(
    field(t("Điểm quá trình"), "score", { type: "number", value: row.process_score, min: 0, max: 10, step: ".01" }) +
    textarea(t("Nhận xét"), "comment", row.lecturer_comment), t("Lưu đánh giá"), async (element) => {
      const values = inputValues(element);
      await put("/reports/" + url(row.report_id) + "/evaluation", { ...values, score: Number(values.score) });
      await done();
    }))) : row.report_type === "PERIODIC" ? action(t("Nhắc nộp"), () => confirmAction(t("Nhắc nộp báo cáo"),
      t("Gửi lời nhắc đến các thành viên nhóm?"), () => post("/reports/topics/" + url(row.topic_id) + "/remind"), t("Gửi nhắc"))) : "";
  return page(t("Theo dõi báo cáo"), t("Nhận xét, chấm điểm quá trình và nhắc các nhóm quá hạn.")) + renderReportTable(rows, edit);
}
