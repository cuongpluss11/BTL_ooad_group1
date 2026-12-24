import { t } from "../i18n.js";
import { h, url, date, badge, table, attachmentLinks } from "../ui.js";

export function renderReportTable(rows, actions = null, singleTopic = false) {
  return table(
    [
      singleTopic ? t("Loại báo cáo") : t("Đề tài / Loại"),
      t("Nộp lúc"),
      t("Trạng thái"),
      t("Điểm và nhận xét"),
      t("Tệp"),
      ...(actions ? [t("Thao tác")] : [])
    ],
    rows.map((row) => [
      (singleTopic ? "" : h(row.title) + "<br>") +
        '<small class="subtle">' +
        (row.report_type === "FINAL" ? t("Tổng kết") : t("Định kỳ")) +
        t(" · Mốc ") +
        h(row.phase_number) +
        (row.version_no ? t(" · Lần nộp ") + h(row.version_no) : "") +
        "</small>",
      date(row.submitted_at),
      badge(row.submission_status),
      row.process_score == null ? "—" : h(row.process_score) + " / 10<br>" + h(row.lecturer_comment),
      row.attachment_file_id
        ? attachmentLinks(t("Tải tệp"), "/reports/" + url(row.report_id) + "/files/" + url(row.attachment_file_id))
        : "—",
      ...(actions ? [actions(row)] : [])
    ])
  );
}
