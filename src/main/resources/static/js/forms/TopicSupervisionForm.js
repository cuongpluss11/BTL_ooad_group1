import { t } from "../i18n.js";
import { api, get, post, requestMultipart } from "../api.js";
import {
  h,
  url,
  date,
  badge,
  page,
  panel,
  inline,
  action,
  modal,
  form,
  icon,
  field,
  textarea,
  upload,
  inputValues,
  done,
  confirmAction,
  empty,
  description,
  attachmentLinks
} from "../ui.js";
import {
  renderTopicFields,
  renderTopicProposalAction,
  renderAdmissionFields,
  topicFormValues
} from "./TopicProposalForm.js";

export function renderTopicSupervision({ data: [rows, periods] }) {
  const propose = renderTopicProposalAction(periods);
  const edit = (row) =>
    action(row.is_core_locked ? t("Sửa thông tin bổ sung") : t("Cập nhật"), () =>
      modal(row.title, () => {
        const fields = row.is_core_locked
          ? description(
              t(
                "Đề tài đã duyệt nên không sửa được tên, lĩnh vực, mô tả, mục tiêu và số sinh viên tối đa. Bạn vẫn sửa được tiêu chí, sản phẩm và tài liệu hướng dẫn."
              )
            ) +
            textarea(t("Tiêu chí tuyển chọn"), "selectionCriteria", row.selection_criteria, false) +
            renderAdmissionFields(row) +
            textarea(t("Sản phẩm dự kiến"), "expectedProducts", row.expected_products, false)
          : renderTopicFields(null, row);
        return form(
          fields + upload(t("Tài liệu hướng dẫn"), false, ".pdf,.docx,.pptx,.zip,.rar"),
          t("Lưu thay đổi"),
          async (element) => {
            const { file, ...data } = topicFormValues(element);
            if (!row.is_core_locked) data.maxQuota = Number(data.maxQuota);
            await requestMultipart("/topics/" + url(row.topic_id), data, file, "PUT");
            await done();
          }
        );
      })
    );
  const guidance = (row) =>
    action(t("Tệp của đề tài"), async () => {
      const files = await get("/topics/supervision/" + url(row.topic_id) + "/files");
      modal(t("Tài liệu hướng dẫn"), () =>
        files.length
          ? files
              .map(
                (file) =>
                  '<div class="entry">' +
                  attachmentLinks(
                    file.original_file_name,
                    "/workspaces/" + url(row.topic_id) + "/files/" + url(file.file_id)
                  ) +
                  " " +
                  action(
                    t("Xóa"),
                    () =>
                      confirmAction(
                        t("Xóa tài liệu hướng dẫn"),
                        t("Gỡ tệp ") + file.original_file_name + t(" khỏi đề tài?"),
                        () => api("/topics/" + url(row.topic_id) + "/files/" + url(file.file_id), { method: "DELETE" }),
                        t("Xóa")
                      ),
                    "danger small"
                  ) +
                  "</div>"
              )
              .join("")
          : empty(t("Chưa có tài liệu hướng dẫn."))
      );
    });
  const cards = rows.map((row) => {
    const href = "#workspace/" + url(row.topic_id);
    return (
      '<article class="topic-card supervision-card"><div class="card-top"><span>' +
      icon("book") +
      h(row.topic_code) +
      "</span>" +
      badge(row.status) +
      '</div><div class="card-content"><p class="card-area">' +
      h(row.research_area) +
      '</p><h2><a href="' +
      href +
      '">' +
      h(row.title) +
      '</a></h2><p class="subtle">' +
      h(row.period_name) +
      '</p><p class="card-supervisor">' +
      icon("group") +
      h(
        t("Đã duyệt {approved}/{capacity} sinh viên", {
          approved: row.current_approved_students,
          capacity: row.max_quota
        })
      ) +
      '</p></div><div class="card-bottom">' +
      inline(row.status === "REJECTED" ? "" : edit(row), guidance(row)) +
      "</div></article>"
    );
  });
  return (
    page(t("Đề tài hướng dẫn"), t("Chọn một đề tài để mở trang của nhóm nghiên cứu."), propose) +
    (cards.length ? '<div class="topic-grid">' + cards.join("") + "</div>" : empty(t("Bạn chưa có đề tài hướng dẫn.")))
  );
}

export function renderWorkspaceMaterials({ endpoint, topic, supervisor, materials }) {
  const add =
    supervisor && topic.status !== "REJECTED"
      ? action(
          t("Thêm tài liệu"),
          () =>
            modal(t("Thêm tài liệu hướng dẫn"), () =>
              form(
                upload(t("Tệp hướng dẫn"), true, ".pdf,.docx,.pptx,.zip,.rar"),
                t("Lưu tài liệu"),
                async (element) => {
                  await requestMultipart(endpoint + "/files", null, inputValues(element).file);
                  await done(t("Đã thêm tài liệu cho nhóm."));
                }
              )
            ),
          ""
        )
      : "";
  return (
    '<div class="section-bar"><h2>' +
    h(t("Tài liệu hướng dẫn")) +
    "</h2>" +
    add +
    "</div>" +
    (materials.length
      ? panel(
          materials
            .map(
              (file) =>
                '<div class="workspace-item"><div><h3>' +
                h(file.original_file_name) +
                '</h3><p class="subtle">' +
                date(file.uploaded_at) +
                "</p></div>" +
                inline(
                  attachmentLinks(t("Tải tệp"), endpoint + "/files/" + url(file.file_id)),
                  supervisor && file.linked_entity_type === "RESEARCH_WORKSPACE"
                    ? action(
                        t("Gỡ tệp"),
                        () =>
                          confirmAction(
                            t("Gỡ tài liệu khỏi nhóm"),
                            t("Gỡ ") + file.original_file_name + t(" khỏi trang đề tài?"),
                            () => api(endpoint + "/files/" + url(file.file_id), { method: "DELETE" }),
                            t("Gỡ tệp")
                          ),
                        "danger small"
                      )
                    : ""
                ) +
                "</div>"
            )
            .join("")
        )
      : empty(t("Giảng viên hướng dẫn chưa đăng tài liệu.")))
  );
}

export function renderWorkspaceAnnouncements({ endpoint, supervisor, members, announcements }) {
  const add =
    supervisor && members.length
      ? action(
          t("Đăng thông báo"),
          () =>
            modal(t("Thông báo cho nhóm đề tài"), () =>
              form(
                field(t("Tiêu đề"), "title", { max: 200 }) + textarea(t("Nội dung"), "content"),
                t("Đăng thông báo"),
                async (element) => {
                  await post(endpoint + "/announcements", inputValues(element));
                  await done(t("Đã gửi thông báo cho thành viên nhóm."));
                }
              )
            ),
          ""
        )
      : "";
  return (
    '<div class="section-bar"><h2>' +
    h(t("Thông báo từ giảng viên hướng dẫn")) +
    "</h2>" +
    add +
    "</div>" +
    (announcements.length
      ? panel(
          announcements
            .map(
              (item) =>
                '<article class="entry"><h3>' +
                h(item.title) +
                '</h3><p class="subtle">' +
                h(item.sender_name) +
                " · " +
                date(item.sent_at) +
                "</p><p>" +
                h(item.content) +
                "</p></article>"
            )
            .join("")
        )
      : empty(t("Giảng viên hướng dẫn chưa đăng thông báo.")))
  );
}
