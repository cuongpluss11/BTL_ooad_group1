import { t } from "../i18n.js";
import { get, put } from "../api.js";
import { h, url, date, badge, page, table, inline, action, modal, empty, attachmentLinks } from "../ui.js";
import { renderScoreAction } from "../components/EvaluationScoreForm.js";
import { topicHeading } from "../components/topicDisplay.js";

export function renderDefenseEvaluation({ data: rows }) {
  return (
    page(t("Chấm nghiệm thu"), t("Đề tài được chốt điểm sau khi tất cả thành viên được phân công đã chấm.")) +
    table(
      [t("Đề tài"), t("Trạng thái"), t("Lịch bảo vệ"), t("Phiếu của tôi"), t("Thao tác")],
      rows.map((row) => [
        topicHeading(row),
        badge(row.status),
        date(row.defense_time ?? row.defense_date) + "<br>" + h(row.defense_room_or_link ?? ""),
        row.score == null ? t("Chưa chấm") : h(row.score) + " / 10",
        inline(
          action(t("Báo cáo tổng kết"), async () => {
            const reports = await get("/evaluations/topics/" + url(row.topic_id) + "/reports");
            modal(t("Báo cáo tổng kết"), () =>
              reports.length
                ? inline(
                    ...reports.map((item) =>
                      attachmentLinks(
                        item.original_file_name,
                        "/evaluations/topics/" + url(row.topic_id) + "/files/" + url(item.attachment_file_id)
                      )
                    )
                  )
                : empty(t("Nhóm chưa nộp báo cáo tổng kết."))
            );
          }),
          row.status === "UNDER_EVALUATION"
            ? renderScoreAction(row, row.title, (data) => put("/evaluations/topics/" + url(row.topic_id), data), false)
            : ""
        )
      ])
    )
  );
}
