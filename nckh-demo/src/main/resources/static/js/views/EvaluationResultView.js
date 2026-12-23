import { t } from "../i18n.js";
import { get } from "../api.js";
import { h, url, date, badge, page, panel, info, table, btnLink, empty, description } from "../ui.js";

const roundLabel = (round) => (round === "APPEAL" ? t("Hội đồng phúc khảo") : t("Hội đồng nghiệm thu"));

function renderResultCard(result, { embedded = false } = {}) {
  const header = embedded
    ? ""
    : '<div class="section-bar"><div><h2>' +
      h(result.topic_code) +
      " · " +
      h(result.title) +
      '</h2><p class="subtle">' +
      h(result.period_name) +
      " · " +
      h(t("Giảng viên hướng dẫn")) +
      ": " +
      h(result.supervisor_name) +
      "</p></div>" +
      badge(result.status) +
      "</div>";

  const summaryRows = [
    [t("Trạng thái đề tài"), badge(result.status)],
    [t("Thời điểm công bố điểm"), date(result.result_publish_date)],
    [
      t("Điểm nghiệm thu"),
      result.final_defense_score == null ? "—" : "<strong>" + h(result.final_defense_score) + " / 10</strong>"
    ]
  ];

  const publicationBanner = !result.published
    ? '<div class="eligibility-warning" role="status"><strong>' +
      h(t(result.message || "Kết quả đánh giá chưa được công bố.")) +
      "</strong>" +
      (result.result_publish_date
        ? description(t("Điểm nghiệm thu sẽ hiển thị từ mốc công bố: ") + date(result.result_publish_date))
        : "") +
      "</div>"
    : "";

  const processSection =
    "<h3>" +
    h(t("Điểm quá trình và nhận xét hướng dẫn")) +
    "</h3>" +
    (result.process_reports?.length
      ? table(
          [t("Loại báo cáo"), t("Trạng thái"), t("Điểm quá trình"), t("Nhận xét giảng viên")],
          result.process_reports.map((report) => [
            h(t(report.report_type === "FINAL" ? "Báo cáo tổng kết" : "Báo cáo định kỳ")) +
              (report.version_no ? " · v" + h(report.version_no) : ""),
            badge(report.submission_status),
            report.process_score == null ? "—" : h(report.process_score) + " / 10",
            h(report.lecturer_comment || "—")
          ])
        )
      : empty(t("Chưa có báo cáo quá trình được đánh giá.")));

  const defenseSection =
    result.defense_evaluations != null
      ? "<h3>" +
        h(t("Điểm và nhận xét của Hội đồng")) +
        "</h3>" +
        (result.defense_evaluations.length
          ? table(
              [t("Vòng đánh giá"), t("Thành viên hội đồng"), t("Điểm"), t("Nhận xét"), t("Thời điểm")],
              result.defense_evaluations.map((item) => [
                h(roundLabel(item.evaluation_round)),
                h(item.evaluator_name),
                h(item.score) + " / 10",
                h(item.comment || "—"),
                date(item.evaluated_at)
              ])
            )
          : empty(t("Chưa có phiếu chấm nghiệm thu.")))
      : "";

  const appealSection = result.appeals?.length
    ? "<h3>" +
      h(t("Kết quả phúc khảo")) +
      "</h3>" +
      table(
        [t("Mã theo dõi"), t("Trạng thái"), t("Điểm trước / sau"), t("Nhận xét phúc khảo")],
        result.appeals.map((appeal) => [
          '<code title="' +
            h(appeal.appeal_id) +
            '">' +
            h(String(appeal.appeal_id).slice(0, 8).toUpperCase()) +
            "</code>",
          badge(appeal.status),
          appeal.new_appeal_score == null
            ? h(appeal.old_score) + " / 10"
            : h(appeal.old_score) + " → " + h(appeal.new_appeal_score) + " / 10",
          h(appeal.council_resolution_comment || "—")
        ])
      )
    : "";

  const footerLink =
    !embedded && result.topic_id
      ? '<p style="margin-top:12px">' +
        btnLink(t("Mở đề tài"), "#workspace/" + url(result.topic_id)) +
        (result.published ? " " + btnLink(t("Khiếu nại điểm"), "#appeals", "secondary") : "") +
        "</p>"
      : "";

  return panel(
    header + info(summaryRows) + publicationBanner + processSection + defenseSection + appealSection + footerLink
  );
}

export function renderStudentResults({ data: results }) {
  return (
    page(
      t("Kết quả đánh giá"),
      t("Theo dõi điểm quá trình, điểm nghiệm thu và kết quả phúc khảo của nhóm nghiên cứu.")
    ) +
    (results.length
      ? results.map((item) => renderResultCard(item)).join("")
      : empty(t("Bạn chưa tham gia đề tài nào nên chưa có kết quả.")))
  );
}

export async function renderWorkspaceResults(topicId) {
  const result = await get("/evaluations/topics/" + url(topicId) + "/result");
  return (
    '<div class="section-bar"><h2>' +
    h(t("Kết quả đánh giá")) +
    "</h2></div>" +
    renderResultCard(result, { embedded: true })
  );
}
