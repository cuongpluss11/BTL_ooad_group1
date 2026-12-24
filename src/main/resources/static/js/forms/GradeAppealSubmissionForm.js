import { t } from "../i18n.js";
import { get, requestMultipart } from "../api.js";
import {
  h,
  url,
  date,
  badge,
  page,
  info,
  table,
  action,
  modal,
  form,
  textarea,
  select,
  upload,
  inputValues,
  done,
  description,
  attachmentLinks
} from "../ui.js";

export function renderGradeAppealSubmission({ data: [rows, groups] }) {
  const eligible = groups.filter((row) => row.status === "EVALUATED");
  const button = eligible.length
    ? action(
        t("Gửi khiếu nại"),
        () =>
          modal(t("Chọn đề tài cần phúc khảo"), () =>
            form(
              select(
                t("Đề tài"),
                "topic",
                eligible.map((row) => [row.topic_id, row.title])
              ),
              t("Kiểm tra thời hạn"),
              async (element) => {
                const topic = inputValues(element).topic;
                const window = await get("/appeals/topics/" + url(topic) + "/window");
                modal(t("Khiếu nại điểm nghiệm thu"), () => {
                  const times = info([
                    [t("Công bố điểm"), date(window.publishedAt)],
                    [t("Hạn gửi đơn"), date(window.closesAt)]
                  ]);
                  return (
                    times +
                    (window.eligible
                      ? "<br>" +
                        form(
                          textarea(t("Lý do khiếu nại"), "reason") +
                            upload(t("Tệp minh chứng · tối đa 50 MB"), true, ".pdf,.docx,.zip"),
                          t("Gửi đơn"),
                          async (appealForm) => {
                            const { reason, file } = inputValues(appealForm);
                            const created = await requestMultipart("/appeals/topics/" + url(topic), { reason }, file);
                            const code = created?.appeal_id
                              ? " (" + String(created.appeal_id).slice(0, 8).toUpperCase() + ")"
                              : "";
                            await done(t("Đã gửi đơn khiếu nại.") + code);
                          }
                        )
                      : description(
                          t(
                            "Hiện chưa gửi được đơn khiếu nại cho đề tài này (ngoài hạn 7 ngày làm việc hoặc đang có đơn chờ xử lý)."
                          )
                        ))
                  );
                });
              }
            )
          ),
        ""
      )
    : "";
  return (
    page(t("Khiếu nại điểm"), t("Gửi đơn trong 7 ngày làm việc sau khi công bố kết quả."), button) +
    table(
      [t("Mã theo dõi"), t("Đề tài"), t("Lý do"), t("Ngày nộp"), t("Trạng thái"), t("Kết quả")],
      rows.map((row) => [
        '<code title="' + h(row.appeal_id) + '">' + h(String(row.appeal_id).slice(0, 8).toUpperCase()) + "</code>",
        "<strong>" +
          h(row.title) +
          "</strong>" +
          (row.topic_code ? '<br><small class="subtle">' + h(row.topic_code) + "</small>" : ""),
        h(row.appeal_reason) +
          (row.evidence_file_id
            ? "<br>" +
              attachmentLinks(t("Minh chứng"), "/appeals/" + url(row.appeal_id) + "/files/" + url(row.evidence_file_id))
            : ""),
        date(row.created_at),
        badge(row.status),
        row.new_appeal_score == null
          ? "—"
          : h(row.old_score) + " → " + h(row.new_appeal_score) + " / 10<br>" + h(row.council_resolution_comment)
      ])
    )
  );
}
