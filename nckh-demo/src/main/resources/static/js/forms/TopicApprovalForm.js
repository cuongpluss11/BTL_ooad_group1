import { t } from "../i18n.js";
import { post } from "../api.js";
import { h, url, page, table, info, inline, action, modal, confirmAction, reasonAction } from "../ui.js";
import { renderAdmissionCriteria } from "./TopicRegistrationForm.js";

export function renderTopicApproval({ data: rows }) {
  const path = (row, decision) => "/evaluations/topics/" + url(row.topic_id) + "/" + decision;
  const details = (row) =>
    action(t("Xem chi tiết"), () =>
      modal(
        row.title,
        () =>
          info([
            [t("Mã đề tài"), h(row.topic_code)],
            [t("Lĩnh vực"), h(row.research_area)],
            [t("Giảng viên hướng dẫn"), h(row.supervisor_name)],
            [t("Đợt nghiên cứu"), h(row.period_name)],
            [t("Chỉ tiêu tối đa"), h(row.max_quota)]
          ]) +
          "<h3>" +
          h(t("Mô tả và mục tiêu")) +
          '</h3><p class="workspace-text">' +
          h(row.description_and_objectives) +
          "</p>" +
          (row.selection_criteria
            ? "<h3>" +
              h(t("Tiêu chí tuyển chọn")) +
              '</h3><p class="workspace-text">' +
              h(row.selection_criteria) +
              "</p>"
            : "") +
          renderAdmissionCriteria(row) +
          (row.expected_products
            ? "<h3>" + h(t("Sản phẩm dự kiến")) + '</h3><p class="workspace-text">' + h(row.expected_products) + "</p>"
            : "")
      )
    );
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
          details(row),
          action(
            t("Phê duyệt"),
            () =>
              confirmAction(
                t("Phê duyệt đề tài"),
                t(
                  "Sau khi duyệt, đề tài sẽ được công bố. Giảng viên sẽ không thể sửa tên, lĩnh vực, mô tả, mục tiêu và số sinh viên tối đa."
                ),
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
