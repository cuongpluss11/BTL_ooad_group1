import { getLocale, t } from "../i18n.js";
import { get } from "../api.js";
import { h, url, state, btnLink, empty, icon, parseDate } from "../ui.js";
import { periodMilestones, renderPeriodBadges } from "../forms/PeriodScheduleForm.js";
import { renderTopicCard } from "../components/topicDisplay.js";

export async function loadHome() {
  const period = await get("/periods/current");
  const filter = period ? "?period=" + url(period.period_id) : "?period=none";
  const [catalog, open] = await Promise.all([get("/topics" + filter), get("/topics" + filter + "&status=APPROVED")]);
  return { period, catalog, open };
}

export function renderHome({ data: { period, catalog, open } }) {
  const metric = (symbol, number, label) =>
    '<div class="metric"><span class="metric-icon">' +
    icon(symbol) +
    "</span><div><strong>" +
    h(number) +
    "</strong><small>" +
    h(label) +
    "</small></div></div>";
  const featured = [...catalog.items]
    .sort((a, b) => Number(b.is_registration_open) - Number(a.is_registration_open))
    .slice(0, 3);
  const introduction = state.actor
    ? t("Xin chào, {name}.", { name: state.actor.fullName })
    : t("Tìm đề tài và theo dõi các mốc nghiên cứu khoa học tại UET.");
  const periodSummary = period
    ? '<div class="hero-meta">' +
      h(t("Năm học")) +
      " " +
      h(period.academic_year) +
      renderPeriodBadges(period) +
      "</div>"
    : "";

  return (
    '<div class="page-heading"><div><h1>' +
    h(t("Tổng quan")) +
    '</h1><p class="subtle">' +
    h(introduction) +
    "</p></div></div>" +
    '<div class="home-columns"><section class="hero" aria-labelledby="period-heading"><p class="hero-label">' +
    h(t("Đợt nghiên cứu hiện hành")) +
    "</p>" +
    '<h2 id="period-heading">' +
    h(period?.period_name ?? t("Chưa có đợt được công bố")) +
    "</h2>" +
    periodSummary +
    btnLink(t("Tra cứu đề tài"), "#topics", "") +
    '</section><div class="metrics">' +
    metric("book", catalog.total, t("Đề tài đã công bố")) +
    metric("check", open.total, t("Đề tài còn chỉ tiêu")) +
    "</div>" +
    calendarPreview(period) +
    '<section class="home-topics" aria-labelledby="topics-heading"><div class="section-bar">' +
    '<h2 id="topics-heading">' +
    h(t("Đề tài trong đợt")) +
    '</h2><a class="text-link" href="#topics">' +
    h(t("Tất cả đề tài")) +
    icon("arrow") +
    "</a></div>" +
    (featured.length
      ? '<div class="topic-grid">' + featured.map(renderTopicCard).join("") + "</div>"
      : empty(t("Chưa có đề tài được công bố."))) +
    "</section></div>"
  );
}

function calendarPreview(period) {
  const milestones = period
    ? periodMilestones
        .map(([key, label]) => ({ label, when: parseDate(period[key]) }))
        .filter(({ when }) => when)
        .sort((a, b) => a.when - b.when)
    : [];
  const now = Date.now();
  const upcoming = milestones.filter(({ when }) => when.getTime() >= now);
  const visible = upcoming.length ? upcoming.slice(0, 3) : milestones.slice(-3);
  const title = visible.length && !upcoming.length ? t("Mốc gần nhất") : t("Mốc sắp tới");
  const formatDay = new Intl.DateTimeFormat(getLocale(), {
    day: "2-digit",
    month: "2-digit",
    timeZone: "Asia/Ho_Chi_Minh"
  });
  const formatTime = new Intl.DateTimeFormat(getLocale(), {
    hour: "2-digit",
    minute: "2-digit",
    timeZone: "Asia/Ho_Chi_Minh"
  });
  const entries = visible.map(
    ({ label, when }) =>
      '<li><time class="milestone-date" datetime="' +
      when.toISOString() +
      '">' +
      h(formatDay.format(when)) +
      "</time><div><strong>" +
      h(t(label)) +
      "</strong><small>" +
      h(formatTime.format(when)) +
      "</small></div></li>"
  );
  return (
    '<aside class="calendar-preview panel" aria-labelledby="calendar-heading"><div class="calendar-title">' +
    icon("calendar") +
    '<h2 id="calendar-heading">' +
    title +
    "</h2></div>" +
    (entries.length
      ? '<ul class="milestones">' + entries.join("") + "</ul>"
      : '<p class="subtle">' + h(t("Chưa có mốc được công bố.")) + "</p>") +
    '<a class="calendar-link" href="#periods">' +
    h(t("Xem lịch NCKH")) +
    icon("arrow") +
    "</a></aside>"
  );
}
