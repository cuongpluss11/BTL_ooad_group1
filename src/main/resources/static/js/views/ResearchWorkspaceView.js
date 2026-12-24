import { t } from "../i18n.js";
import { fileLink, post, parseJson } from "../api.js";
import {
  h,
  url,
  date,
  badge,
  page,
  panel,
  info,
  inline,
  btnLink,
  action,
  modal,
  reasonAction,
  downloadLink,
  icon,
  description
} from "../ui.js";
import { renderReportSubmissionAction } from "../forms/ReportSubmissionForm.js";
import { renderReportAssignments } from "../forms/ReportAssignmentForm.js";
import { renderWorkspaceMaterials, renderWorkspaceAnnouncements } from "../forms/TopicSupervisionForm.js";
import { renderReportTable } from "../components/ReportTable.js";
import { renderResearchChat } from "./ResearchChatView.js";
import { renderWorkspaceResults } from "./EvaluationResultView.js";

export function renderMyResearch({ data: groups }) {
  if (groups.length)
    return (
      page(t("Đề tài của tôi")) +
      '<div class="topic-grid">' +
      groups
        .map((group) =>
          panel(
            '<p class="subtle">' +
              h(group.topic_code) +
              "</p><h2>" +
              h(group.title) +
              "</h2>" +
              inline(
                btnLink(t("Mở đề tài"), "#workspace/" + url(group.topic_id), ""),
                btnLink(t("Trao đổi đề tài"), "#workspace/" + url(group.topic_id) + "/chat")
              )
          )
        )
        .join("") +
      "</div>"
    );
  return (
    page(t("Đề tài của tôi")) +
    panel(
      "<h2>" +
        h(t("Chưa tham gia đề tài nào")) +
        "</h2>" +
        description(t("Sau khi giảng viên duyệt đăng ký, đề tài sẽ hiện trong menu.")) +
        inline(btnLink(t("Tra cứu đề tài"), "#topics", ""), btnLink(t("Đăng ký của tôi"), "#registrations"))
    )
  );
}

export function renderResearchWorkspace({ arg, secondary, data }) {
  const topicId = url(arg);
  const endpoint = "/workspaces/" + topicId;
  const {
    topic,
    supervisor,
    submissionsOpen,
    members,
    memberProfiles = [],
    canUnassignMembers = false,
    materials,
    announcements,
    reports: entries
  } = data;
  const tabs = [
    ["overview", "home", t("Trang chủ")],
    ["announcements", "bell", t("Thông báo")],
    ["materials", "book", t("Tài liệu")],
    ["reports", "file", t("Báo cáo")],
    ["results", "check", t("Kết quả")],
    ["chat", "mail", t("Trao đổi đề tài")],
    ["members", "group", t("Thành viên")]
  ];
  const active = tabs.some(([key]) => key === secondary) ? secondary : "overview";
  const path = "#workspace/" + topicId;
  const tabLinks = tabs
    .map(
      ([key, symbol, label]) =>
        '<a href="' +
        path +
        "/" +
        key +
        '"' +
        (key === active ? ' aria-current="page"' : "") +
        ">" +
        icon(symbol) +
        h(label) +
        "</a>"
    )
    .join("");
  const back = supervisor ? ["#supervision", t("Đề tài hướng dẫn")] : ["#reports", t("Đề tài của tôi")];
  const header =
    '<p class="crumb"><a href="' +
    back[0] +
    '">' +
    back[1] +
    "</a><span>/</span>" +
    h(topic.topic_code) +
    "</p>" +
    '<header class="workspace-header"><div class="workspace-header-meta"><span>' +
    h(topic.topic_code) +
    " · " +
    h(topic.period_name) +
    "</span>" +
    badge(topic.status) +
    "</div><h1>" +
    h(topic.title) +
    "</h1><p>" +
    h(t("Giảng viên hướng dẫn:")) +
    " " +
    h(topic.supervisor_name) +
    "</p></header>";
  const layout = (content) =>
    header +
    '<div class="workspace-layout">' +
    '<nav class="workspace-nav" aria-label="' +
    h(t("Các mục của đề tài")) +
    '">' +
    tabLinks +
    '</nav><div class="workspace-content">' +
    content +
    "</div></div>";

  if (active === "materials") return layout(renderWorkspaceMaterials({ endpoint, topic, supervisor, materials }));
  if (active === "announcements")
    return layout(renderWorkspaceAnnouncements({ endpoint, supervisor, members, announcements }));
  if (active === "results") return renderWorkspaceResults(arg).then(layout);
  if (active === "chat") return renderResearchChat(endpoint + "/messages").then(layout);
  if (active === "reports") {
    const submit = submissionsOpen ? renderReportSubmissionAction(arg) : "";
    return layout(
      '<div class="workspace-report-sections">' +
        renderReportAssignments(endpoint, data) +
        '<section><div class="section-bar"><div><h2>' +
        h(t("Báo cáo theo đợt")) +
        '</h2><p class="subtle">' +
        h(t("Hạn nộp:")) +
        " " +
        date(topic.report_deadline) +
        "</p></div>" +
        submit +
        "</div>" +
        renderReportTable(entries, null, true) +
        "</section></div>"
    );
  }
  if (active === "members") {
    const listText = (value) => (Array.isArray(value) ? value : parseJson(value, [])).join(", ") || "—";
    const profileModal = (member) => {
      const cv =
        member.registration_id && member.cv_file_id
          ? "/registrations/" + url(member.registration_id) + "/files/" + url(member.cv_file_id)
          : "";
      return action(
        t("Xem hồ sơ"),
        () =>
          modal(
            t("Hồ sơ sinh viên") + " · " + member.full_name,
            () =>
              info([
                [t("Sinh viên"), h(member.full_name)],
                [t("Mã sinh viên"), h(member.student_code ?? "—")],
                [t("Lớp"), h(member.class_name ?? "—")],
                [t("Khóa"), h(member.academic_year ?? "—")],
                ["GPA", h(member.gpa ?? "—")],
                ["CPA", h(member.cpa ?? "—")],
                ["Email", h(member.email || "—")],
                [t("Số điện thoại"), h(member.phone_number || "—")],
                [t("Kỹ năng"), h(listText(member.skills_json))],
                [t("Hướng nghiên cứu quan tâm"), h(listText(member.research_interests_json))],
                [t("Kinh nghiệm"), '<span class="workspace-text">' + h(member.experiences || "—") + "</span>"],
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
                : "")
          ),
        "secondary small"
      );
    };
    const memberItems = memberProfiles.length
      ? memberProfiles
          .map((member) => {
            const sub = [member.student_code, member.class_name, member.email].filter(Boolean).join(" · ");
            const buttons = supervisor
              ? inline(
                  profileModal(member),
                  canUnassignMembers && member.registration_id
                    ? action(
                        t("Hủy phân công"),
                        () =>
                          reasonAction(t("Hủy phân công sinh viên khỏi đề tài"), (reason) =>
                            post("/registrations/" + url(member.registration_id) + "/unassign", reason)
                          ),
                        "danger small"
                      )
                    : ""
                )
              : "";
            return (
              '<li class="member-row">' +
              '<div class="member-info">' +
              icon("user") +
              "<div><strong>" +
              h(member.full_name) +
              "</strong><small>" +
              h(sub || t("Sinh viên")) +
              "</small></div></div>" +
              (buttons ? '<div class="member-actions">' + buttons + "</div>" : "") +
              "</li>"
            );
          })
          .join("")
      : members
          .map(
            (member) =>
              "<li>" +
              icon("user") +
              "<div><strong>" +
              h(member) +
              "</strong><small>" +
              t("Sinh viên") +
              "</small></div></li>"
          )
          .join("");
    return layout(
      '<div class="section-bar"><h2>' +
        h(t("Thành viên đề tài")) +
        "</h2></div>" +
        panel(
          '<ul class="workspace-members">' +
            '<li class="member-row"><div class="member-info">' +
            icon("user") +
            "<div><strong>" +
            h(topic.supervisor_name) +
            "</strong><small>" +
            h(t("Giảng viên hướng dẫn")) +
            "</small></div></div></li>" +
            memberItems +
            "</ul>" +
            (members.length ? "" : description(t("Chưa có sinh viên được duyệt.")))
        )
    );
  }
  return layout(
    '<div class="workspace-overview">' +
      panel(
        "<h2>" +
          h(t("Mô tả và mục tiêu")) +
          '</h2><p class="workspace-text">' +
          h(topic.description_and_objectives) +
          "</p>" +
          (topic.expected_products
            ? "<h3>" +
              h(t("Sản phẩm dự kiến")) +
              '</h3><p class="workspace-text">' +
              h(topic.expected_products) +
              "</p>"
            : "")
      ) +
      panel(
        "<h2>" +
          h(t("Thông tin đề tài")) +
          "</h2>" +
          info([
            [t("Lĩnh vực"), h(topic.research_area)],
            [t("Hạn báo cáo"), date(topic.report_deadline)],
            ...(topic.result_publish_date ? [[t("Công bố điểm"), date(topic.result_publish_date)]] : [])
          ]) +
          inline(
            '<a class="text-link workspace-report-link" href="' +
              path +
              '/reports">' +
              h(t("Xem báo cáo")) +
              icon("arrow") +
              "</a>",
            '<a class="text-link workspace-report-link" href="' +
              path +
              '/results">' +
              h(t("Xem kết quả")) +
              icon("arrow") +
              "</a>"
          )
      ) +
      "</div>"
  );
}
