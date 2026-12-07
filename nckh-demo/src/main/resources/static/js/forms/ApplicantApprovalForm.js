import { t } from "../i18n.js";
import { post, parseJson } from "../api.js";
import { h, url, badge, page, info, table, inline, action, modal, confirmAction, reasonAction,
  downloadLink } from "../ui.js";
import { registrationTopicHeading } from "../components/topicDisplay.js";

export function renderApplicantApproval({ data: rows }) {
  const path = (row, decision) => "/registrations/" + url(row.registration_id) + "/" + decision;
  function actions(row) {
    if (row.status === "PENDING") return inline(
      action(t("Duyệt"), () => confirmAction(t("Duyệt đăng ký"), t("Duyệt ") + row.full_name + t(" vào nhóm ") + row.title + "?",
        () => post(path(row, "approve")), t("Duyệt")), "small"),
      action(t("Từ chối"), () => reasonAction(t("Từ chối đăng ký"), (reason) => post(path(row, "reject"), reason)), "danger small"));
    if (row.status === "APPROVED") return action(t("Hủy phân công"), () => reasonAction(t("Hủy phân công sinh viên"),
      (reason) => post(path(row, "unassign"), reason)), "danger small");
    return "";
  }
  function snapshot(row) {
    const record = parseJson(row.profile_snapshot_json, {});
    return action(t("Xem hồ sơ"), () => modal(t("Hồ sơ tại thời điểm đăng ký"), () => info([
      [t("Sinh viên"), h(record.full_name ?? row.full_name)], [t("Mã sinh viên"), h(record.student_code ?? "—")],
      [t("Lớp"), h(record.class_name ?? "—")], ["GPA / CPA", h((record.gpa ?? "—") + " / " + (record.cpa ?? "—"))],
      [t("Kỹ năng"), h(parseJson(record.skills_json, []).join(", ") || "—")], [t("Kinh nghiệm"), h(record.experiences ?? "—")]
    ]) + (record.cv_file_id ? '<p>' + downloadLink(t("Tải CV đã nộp"), "/registrations/" + url(row.registration_id) +
      "/files/" + url(record.cv_file_id)) + '</p>' : "")));
  }
  return page(t("Hồ sơ đăng ký"), t("Hồ sơ của sinh viên đăng ký vào đề tài bạn hướng dẫn.")) +
    table([t("Sinh viên"), t("Đề tài"), t("Trạng thái"), t("Thao tác")], rows.map(row =>
      [h(row.full_name), registrationTopicHeading(row), badge(row.status), inline(snapshot(row), actions(row))]));
}
