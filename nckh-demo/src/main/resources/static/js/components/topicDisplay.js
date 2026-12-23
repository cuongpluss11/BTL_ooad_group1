import { t } from "../i18n.js";
import { h, url, icon, topicBadge } from "../ui.js";

export function renderTopicCard(topic) {
  return (
    '<article class="topic-card"><div class="card-top"><span>' +
    icon("book") +
    h(topic.topic_code) +
    "</span>" +
    topicBadge(topic) +
    '</div><div class="card-content"><p class="card-area">' +
    h(topic.research_area) +
    "</p>" +
    '<h3><a href="#topic/' +
    url(topic.topic_id) +
    '">' +
    h(topic.title) +
    '</a></h3><p class="card-supervisor">' +
    icon("user") +
    h(topic.supervisor_name) +
    '</p></div><div class="card-bottom"><span>' +
    h(topic.period_name) +
    "</span><span>" +
    h(
      t("Đã duyệt {approved}/{capacity} sinh viên", {
        approved: topic.current_approved_students,
        capacity: topic.max_quota
      })
    ) +
    "</span></div></article>"
  );
}

export const topicHeading = (row) =>
  "<strong>" +
  h(row.title) +
  "</strong>" +
  (row.topic_code ? '<br><small class="subtle">' + h(row.topic_code) + "</small>" : "");

export const topicOptions = (rows) =>
  rows.map((row) => [row.topic_id, row.topic_code ? row.topic_code + " · " + row.title : row.title]);

export const registrationTopicHeading = (row) =>
  "<strong>" + h(row.title) + '</strong><br><small class="subtle">' + h(row.topic_code ?? "") + "</small>";
