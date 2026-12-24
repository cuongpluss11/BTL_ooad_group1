import { t } from "../i18n.js";
import { ApiError, get, requestMultipart } from "../api.js";
import { url, action, modal, form, textarea, select, upload, inputValues, done } from "../ui.js";

export function renderReportSubmissionAction(topicId) {
  return action(
    t("Nộp báo cáo"),
    async () => {
      const path = "/reports/topics/" + url(topicId);
      const context = await get(path + "/context");
      if (!context.submissionsOpen) throw new ApiError(409, t("Đề tài hiện không nhận báo cáo."));
      const key = crypto.randomUUID();
      const labels = { PERIODIC: t("Định kỳ"), FINAL: t("Tổng kết") };
      modal(t("Nộp báo cáo nghiên cứu"), () =>
        form(
          select(
            t("Loại báo cáo"),
            "reportType",
            context.reportTypes.map((type) => [type, labels[type] ?? type])
          ) +
            textarea(t("Ghi chú"), "note", "", false) +
            upload(t("Tệp báo cáo · tối đa 50 MB")),
          t("Nộp báo cáo"),
          async (element) => {
            const { file, ...values } = inputValues(element);
            await requestMultipart(path, { ...values, phaseNumber: context.phaseNumber }, file, "POST", key);
            await done(t("Đã nộp báo cáo."));
          }
        )
      );
    },
    ""
  );
}
