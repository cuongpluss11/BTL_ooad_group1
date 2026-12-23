import { monthCalendar } from "../components/MonthCalendar.js";
import { t } from "../i18n.js";
import { post, requestMultipart } from "../api.js";
import {
  h,
  url,
  date,
  badge,
  action,
  modal,
  form,
  field,
  dateField,
  textarea,
  upload,
  inputValues,
  done,
  description,
  panel,
  empty,
  table,
  attachmentLinks
} from "../ui.js";

export function renderReportAssignments(endpoint, { supervisor, reportAssignmentsOpen, reportAssignments }) {
  const path = endpoint + "/report-assignments";
  const create =
    supervisor && reportAssignmentsOpen
      ? action(
          t("Tạo mục báo cáo"),
          () => {
            modal(t("Tạo mục báo cáo"), () =>
              form(
                field(t("Tên mục báo cáo"), "title", { max: 255 }) +
                  textarea(t("Yêu cầu báo cáo"), "requirements", "", true, 8000) +
                  dateField(t("Hạn nộp (UTC+7)"), "dueAt"),
                t("Giao báo cáo"),
                async (element) => {
                  await post(path, inputValues(element));
                  await done(t("Đã giao báo cáo."));
                }
              )
            );
          },
          ""
        )
      : "";
  const cards = reportAssignments.map((assignment) => {
    const submissionsPath = path + "/" + url(assignment.id) + "/submissions";
    const submit =
      !supervisor && reportAssignmentsOpen
        ? action(
            t("Nộp tệp báo cáo"),
            () => {
              const key = crypto.randomUUID();
              modal(assignment.title, () =>
                form(
                  deadline(assignment) +
                    '<p class="workspace-text">' +
                    h(assignment.requirements) +
                    "</p>" +
                    upload(t("Tệp báo cáo · tối đa 50 MB"), true, ".pdf,.docx,.zip,.rar"),
                  t("Nộp tệp báo cáo"),
                  async (element) => {
                    await requestMultipart(submissionsPath, null, inputValues(element).file, "POST", key);
                    await done(t("Đã nộp báo cáo."));
                  }
                )
              );
            },
            "small"
          )
        : "";
    const submissions = assignment.submissions.length
      ? table(
          [t("Người nộp"), t("Nộp lúc"), t("Trạng thái"), t("Tệp")],
          assignment.submissions.map((row) => [
            h(row.submittedName),
            date(row.submittedAt),
            badge(row.status),
            attachmentLinks(row.fileName, submissionsPath + "/" + url(row.id) + "/file")
          ])
        )
      : badge("NOT_SUBMITTED");
    return panel(
      '<div class="section-bar"><div><h3>' +
        h(assignment.title) +
        "</h3>" +
        deadline(assignment) +
        "</div>" +
        submit +
        '</div><p class="workspace-text">' +
        h(assignment.requirements) +
        "</p>" +
        submissions
    );
  });
  return (
    (cards.length ? '<div class="month-layout">' : "") +
    '<section><div class="section-bar"><h2>' +
    h(t("Báo cáo được giao")) +
    "</h2>" +
    create +
    "</div>" +
    (cards.length ? cards.join("") : empty(t("Chưa có mục báo cáo được giao."))) +
    "</section>" +
    (cards.length ? monthCalendar(reportAssignments.map((a) => [a.dueAt, a.title, "closing"])) + "</div>" : "")
  );
}

function deadline(assignment) {
  return description(t("Hạn nộp:") + " " + date(assignment.dueAt));
}
