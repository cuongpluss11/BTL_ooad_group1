import { t } from "../i18n.js";
import { post } from "../api.js";
import { h, url, badge, page, table, inline, attachmentLinks } from "../ui.js";
import { renderScoreAction } from "../components/EvaluationScoreForm.js";
import { topicHeading } from "../components/topicDisplay.js";

export function renderAppealResolution({ data: rows }) {
  return (
    page(t("Hội đồng phúc khảo"), t("Ghi phiếu phúc khảo cho đơn đã được phân công.")) +
    table(
      [t("Đề tài và lý do"), t("Điểm gốc"), t("Trạng thái"), t("Phiếu của tôi"), t("Thao tác")],
      rows.map((row) => [
        topicHeading(row) + "<br>" + h(row.appeal_reason),
        h(row.old_score) + " / 10",
        badge(row.status),
        row.score == null ? t("Chưa chấm") : h(row.score) + " / 10",
        inline(
          row.evidence_file_id
            ? attachmentLinks(t("Minh chứng"), "/appeals/" + url(row.appeal_id) + "/files/" + url(row.evidence_file_id))
            : "",
          row.status === "UNDER_REVIEW"
            ? renderScoreAction(row, t("Chấm phúc khảo"), (data) =>
                post("/appeals/" + url(row.appeal_id) + "/resolve", data)
              )
            : ""
        )
      ])
    )
  );
}
