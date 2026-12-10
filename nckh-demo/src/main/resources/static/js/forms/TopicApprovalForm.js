import { t } from "../i18n.js";
import { post } from "../api.js";
import { h, url, page, table, inline, action, modal, confirmAction, reasonAction } from "../ui.js";

export function renderTopicApproval({ data: rows }) {
  const path = (row, decision) => "/evaluations/topics/" + url(row.topic_id) + "/" + decision;
  return (
    page(t("Phê duyệt đề tài"), t("Kiểm tra mục tiêu và chỉ tiêu trước khi quyết định.")) +
    table(
      [t("Đề tài"), t("Giảng viên"), t("Đợt NCKH"), t("Chỉ tiêu"), t("Thao tác")],
      rows.map((row) => [
        "<strong>" +
          h(row.title) +
          '</strong><br><small class="subtle">' +
          h(row.topic_code) +
          " · " +
          h(row.research_area) +
          "</small>",
        h(row.supervisor_name),
        h(row.period_name),
        h(row.max_quota),
        inline(
          action(t("Xem mô tả"), () => modal(row.title, () => "<p>" + h(row.description_and_objectives) + "</p>")),
          action(
            t("Phê duyệt"),
            () =>
              confirmAction(
                t("Phê duyệt đề tài"),
                t("Đề tài được công bố và các trường cốt lõi của giảng viên sẽ khóa."),
                () => post(path(row, "approve")),
                t("Phê duyệt")
              ),
            "small"
          ),
          action(
            t("Từ chối"),
            () => reasonAction(t("Từ chối đề xuất"), (reason) => post(path(row, "reject"), reason)),
            "danger small"
          )
        )
      ])
    )
  );
}
