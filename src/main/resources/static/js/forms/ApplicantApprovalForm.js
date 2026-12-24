import { t } from "../i18n.js";
import { fileLink, post, parseJson } from "../api.js";
import {
  h,
  url,
  badge,
  page,
  info,
  table,
  inline,
  action,
  modal,
  reasonAction,
  btnLink,
  description,
  form,
  textarea,
  inputValues,
  done,
  downloadLink
} from "../ui.js";
import { registrationTopicHeading } from "../components/topicDisplay.js";
import { renderAdmissionCriteria } from "./TopicRegistrationForm.js";

export function renderApplicantApproval({ arg, data: rows }) {
  const selected = rows.find((row) => row.registration_id === arg);
  const path = (row, decision) => "/registrations/" + url(row.registration_id) + "/" + decision;
  const approve = (row) => {
    const record = parseJson(row.profile_snapshot_json, {});
    modal(
      t("Duyệt đăng ký"),
      () =>
        description(t("Duyệt ") + row.full_name + t(" vào nhóm ") + row.title + "?") +
        exceptionDetails(row, record) +
        form(
          textarea(t("Nhận xét cho sinh viên (tùy chọn)"), "reason", "", false, 1000),
          t("Duyệt"),
          async (element) => {
            await post(path(row, "approve"), inputValues(element));
            await done();
          }
        )
    );
  };
  function actions(row) {
    if (row.status === "PENDING")
      return inline(
        action(t("Duyệt"), () => approve(row), "small"),
        action(
          t("Từ chối"),
          () => reasonAction(t("Từ chối đăng ký"), (reason) => post(path(row, "reject"), reason)),
          "danger small"
        )
      );
    if (row.status === "APPROVED")
      return action(
        t("Hủy phân công"),
        () => reasonAction(t("Hủy phân công sinh viên khỏi đề tài"), (reason) => post(path(row, "unassign"), reason)),
        "danger small"
      );
    return "";
  }
  function exceptionDetails(row, record) {
    if (!row.exception_reason) return "";
    const warnings = record.eligibility_warnings ?? [];
    return (
      '<section class="eligibility-warning"><h3>' +
      h(t("Đăng ký ngoại lệ")) +
      "</h3>" +
      renderAdmissionCriteria(record) +
      (warnings.length ? "<ul>" + warnings.map((item) => "<li>" + h(t(item)) + "</li>").join("") + "</ul>" : "") +
      "<h4>" +
      h(t("Lý do đăng ký ngoại lệ")) +
      '</h4><p class="workspace-text">' +
      h(row.exception_reason) +
      "</p></section>"
    );
  }
  function snapshot(row) {
    const record = parseJson(row.profile_snapshot_json, {});
    const cv = record.cv_file_id
      ? "/registrations/" + url(row.registration_id) + "/files/" + url(record.cv_file_id)
      : "";
    const list = (value) => (Array.isArray(value) ? value : parseJson(value, [])).join(", ") || "—";
    return action(t("Xem hồ sơ"), () =>
      modal(
        t("Hồ sơ tại thời điểm đăng ký"),
        () =>
          info([
            [t("Sinh viên"), h(record.full_name ?? row.full_name)],
            [t("Mã sinh viên"), h(record.student_code ?? "—")],
            [t("Lớp"), h(record.class_name ?? "—")],
            [t("Khóa"), h(record.academic_year ?? "—")],
            [t("Năm học tại thời điểm đăng ký"), h(record.study_year ?? "—")],
            ["GPA", h(record.gpa ?? "—")],
            ["CPA", h(record.cpa ?? "—")],
            ["Email", h(record.email || "—")],
            [t("Số điện thoại"), h(record.phone_number || "—")],
            [t("Kỹ năng"), h(list(record.skills_json))],
            [t("Hướng nghiên cứu quan tâm"), h(list(record.research_interests_json))],
            [t("Kinh nghiệm"), '<span class="workspace-text">' + h(record.experiences || "—") + "</span>"],
            ["CV", cv ? downloadLink(t("Tải CV đã nộp"), cv) : h(t("Chưa tải lên"))]
          ]) +
          (cv
            ? '<details class="entry"><summary>' +
              h(t("Xem trước CV")) +
              '</summary><iframe loading="lazy" class="cv-preview" src="' +
              h(fileLink(cv + "/preview")) +
              '" title="' +
              h(t("Xem trước CV")) +
              '"></iframe></details>'
            : "") +
          exceptionDetails(row, record) +
          (row.review_note
            ? "<h3>" + h(t("Nhận xét của giảng viên")) + '</h3><p class="workspace-text">' + h(row.review_note) + "</p>"
            : "") +
          (row.status === "PENDING" ? actions(row) : "")
      )
    );
  }
  return (
    page(
      t("Hồ sơ đăng ký"),
      t("Hồ sơ của sinh viên đăng ký vào đề tài bạn hướng dẫn."),
      selected ? btnLink(t("Tất cả hồ sơ"), "#applicants") : ""
    ) +
    table(
      [t("Sinh viên"), t("Đề tài"), t("Trạng thái"), t("Thao tác")],
      (selected ? [selected] : rows).map((row) => [
        h(row.full_name),
        registrationTopicHeading(row),
        inline(
          badge(row.status),
          row.exception_reason ? '<span class="pill neutral">' + h(t("Ngoại lệ")) + "</span>" : ""
        ),
        inline(snapshot(row), actions(row))
      ])
    )
  );
}
