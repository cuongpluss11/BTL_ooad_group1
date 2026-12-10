import { t } from "../i18n.js";
import { requestMultipart } from "../api.js";
import { url, action, modal, form, textarea, select, upload, inputValues, done } from "../ui.js";

export function renderReportSubmissionAction(topicId) {
  return action(
    t("Nộp báo cáo"),
    () => {
      const key = crypto.randomUUID();
      modal(t("Nộp báo cáo nghiên cứu"), () =>
        form(
          select(t("Loại báo cáo"), "reportType", [
            ["PERIODIC", t("Định kỳ")],
            ["FINAL", t("Tổng kết")]
          ]) +
            textarea(t("Ghi chú"), "note", "", false) +
            upload(t("Tệp báo cáo · tối đa 50 MB")),
          t("Nộp báo cáo"),
          async (element) => {
            const { file, ...values } = inputValues(element);
            await requestMultipart("/reports/topics/" + url(topicId), { ...values, phaseNumber: 1 }, file, "POST", key);
            await done(t("Đã nộp báo cáo."));
          }
        )
      );
    },
    ""
  );
}
