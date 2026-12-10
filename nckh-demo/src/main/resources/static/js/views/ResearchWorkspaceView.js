import { t } from "../i18n.js";
import { h, url, date, badge, page, panel, info, inline, btnLink, icon, description } from "../ui.js";
import { renderReportSubmissionAction } from "../forms/ReportSubmissionForm.js";
import { renderReportAssignments } from "../forms/ReportAssignmentForm.js";
import { renderWorkspaceMaterials, renderWorkspaceAnnouncements } from "../forms/TopicSupervisionForm.js";
import { renderReportTable } from "../components/ReportTable.js";
import { renderResearchChat } from "./ResearchChatView.js";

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
        description(t("Mã đề tài sẽ xuất hiện trên thanh điều hướng sau khi giảng viên duyệt đăng ký.")) +
        inline(btnLink(t("Tra cứu đề tài"), "#topics", ""), btnLink(t("Đăng ký của tôi"), "#registrations"))
    )
  );
}

export function renderResearchWorkspace({ arg, secondary, data }) {
  const topicId = url(arg);
  const endpoint = "/workspaces/" + topicId;
  const { topic, supervisor, submissionsOpen, members, materials, announcements, reports: entries } = data;
  const tabs = [
    ["overview", "home", t("Trang chủ")],
    ["announcements", "bell", t("Thông báo")],
    ["materials", "book", t("Tài liệu")],
    ["reports", "file", t("Báo cáo")],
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
    h(t("Giảng viên hướng dẫn ·")) +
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
  if (active === "chat") return renderResearchChat(endpoint + "/messages").then(layout);
  if (active === "reports") {
    const submit = submissionsOpen ? renderReportSubmissionAction(arg) : "";
    return layout(
      '<div class="workspace-report-sections">' +
        renderReportAssignments(endpoint, data) +
        '<section><div class="section-bar"><div><h2>' +
        h(t("Báo cáo theo đợt")) +
        '</h2><p class="subtle">' +
        h(t("Hạn nộp ·")) +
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
    const person = (name, role) =>
      "<li>" + icon("user") + "<div><strong>" + h(name) + "</strong><small>" + role + "</small></div></li>";
    return layout(
      '<div class="section-bar"><h2>' +
        h(t("Thành viên đề tài")) +
        "</h2></div>" +
        panel(
          '<ul class="workspace-members">' +
            person(topic.supervisor_name, t("Giảng viên hướng dẫn")) +
            members.map((member) => person(member, t("Sinh viên"))).join("") +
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
            [t("Hạn báo cáo"), date(topic.report_deadline)]
          ]) +
          '<a class="text-link workspace-report-link" href="' +
          path +
          '/reports">' +
          h(t("Xem báo cáo")) +
          icon("arrow") +
          "</a>"
      ) +
      "</div>"
  );
}
