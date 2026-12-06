import { getLanguage, getLocale, readPreference, savePreference, setLanguage, t } from "./i18n.js";
import { ApiError, get, post } from "./api.js";
import { h, url, state, has, roleNames, main, onRefresh, resetActions, toast, modal, form, field, select, inputValues,
  action, btnLink, topicBadge, empty, page, icon, parseDate } from "./ui.js";
import { periodMilestones, periodBadges, researchViews } from "./research.js";
import { oversightViews } from "./oversight.js";

const links = [
  ["", [["home", "home", "Tổng quan"], ["topics", "book", "Tra cứu đề tài"], ["periods", "calendar", "Lịch NCKH"],
    ["reportError", "mail", "Báo cáo lỗi"]]],
  ["Sinh viên", [["profile", "user", "Hồ sơ cá nhân", "STUDENT"], ["registrations", "file", "Đăng ký của tôi", "STUDENT"],
    ["reports", "book", "Đề tài của tôi", "STUDENT"], ["booking", "clock", "Đặt lịch hẹn", "STUDENT"], ["appeals", "review", "Khiếu nại điểm", "STUDENT"]]],
  ["Giảng viên", [["supervision", "book", "Đề tài hướng dẫn", "LECTURER"], ["applicants", "group", "Hồ sơ đăng ký", "LECTURER"],
    ["tracking", "file", "Theo dõi báo cáo", "LECTURER"], ["appointments", "clock", "Quản lý lịch hẹn", "LECTURER"]]],
  ["Hội đồng", [["approvals", "check", "Phê duyệt đề tài", ["COUNCIL_MEMBER", "DEAN"]], ["defense", "file", "Chấm nghiệm thu", "COUNCIL_MEMBER"],
    ["review", "review", "Hội đồng phúc khảo", "COUNCIL_MEMBER"]]],
  ["Trưởng khoa", [["councils", "group", "Phân công hội đồng", "DEAN"], ["summary", "check", "Tổng hợp đợt NCKH", "DEAN"]]],
  ["Quản trị", [["shifts", "calendar", "Ca đăng ký", "ADMIN"], ["accounts", "user", "Quản lý tài khoản", "ADMIN"],
    ["configs", "file", "Cấu hình hệ thống", "ADMIN"], ["errorReports", "review", "Xử lý báo cáo lỗi", "ADMIN"],
    ["audit", "file", "Nhật ký kiểm toán", "ADMIN"], ["announcements", "mail", "Thông báo chung", "ADMIN"]]],
  ["Thông báo", [["notifications", "bell", "Hộp thông báo", []]]]
];
const routes = Object.fromEntries(links.flatMap(([, items]) => items.map(item => [item[0], item])));
const views = { ...researchViews, ...oversightViews, home };
const liveDataLoaders = {
  home: loadHome,
  periods: () => get("/periods/current"),
  topics: ({ arg }) => Promise.all([get("/topics?" + new URLSearchParams(arg)), get("/periods")]),
  topic: ({ arg }) => get("/topics/" + url(arg)),
  registrations: () => get("/registrations"),
  applicants: () => get("/registrations/applicants"),
  shifts: () => Promise.all([get("/admin/shifts"), get("/periods"), get("/admin/faculty-sync")])
};
const accountActions = document.querySelector("#account-actions");
const shell = document.querySelector("#shell");
const sidebar = document.querySelector("#sidebar");
const sidebarToggle = document.querySelector("#sidebar-toggle");
const languagePicker = document.querySelector("#language");
const menu = document.querySelector("#menu");
const backdrop = document.querySelector("#menu-backdrop");
const nav = document.querySelector("#navigation");
const dialog = document.querySelector("#dialog");
const compactLayout = window.matchMedia("(max-width: 880px)");
let stream;
let renderId = 0;
let liveRefreshTimer;
let studentTopic = null;
let studentTopicRequest;
const route = () => (location.hash.slice(1) || "home").split("/");
const sidebarKey = "nckh-sidebar-collapsed";
let sidebarCollapsed = readPreference(sidebarKey) === "true";

function updateSidebarToggle() {
  shell.classList.toggle("sidebar-collapsed", sidebarCollapsed);
  sidebarToggle.setAttribute("aria-expanded", String(!sidebarCollapsed));
  const label = t(sidebarCollapsed ? "Mở rộng thanh điều hướng" : "Thu gọn thanh điều hướng");
  sidebarToggle.setAttribute("aria-label", label);
  sidebarToggle.title = label;
}

function localizeShell() {
  document.documentElement.lang = getLanguage();
  languagePicker.value = getLanguage();
  for (const element of document.querySelectorAll("[data-i18n]")) element.textContent = t(element.dataset.i18n);
  for (const element of document.querySelectorAll("[data-i18n-label]"))
    element.setAttribute("aria-label", t(element.dataset.i18nLabel));
  updateSidebarToggle();
}

sidebarToggle.addEventListener("click", () => {
  sidebarCollapsed = !sidebarCollapsed;
  savePreference(sidebarKey, String(sidebarCollapsed));
  updateSidebarToggle();
});

languagePicker.addEventListener("change", async () => {
  setLanguage(languagePicker.value);
  localizeShell();
  document.querySelector("#toast").hidden = true;
  await render({ retainFormFields: true });
});
localizeShell();

function can(roles) {
  if (roles === undefined) return true;
  if (!state.actor) return false;
  return Array.isArray(roles) ? roles.length === 0 || roles.some(has) : has(roles);
}

function openMenu(open, restoreFocus = false) {
  sidebar.classList.toggle("open", open);
  backdrop.hidden = !open;
  main.inert = open;
  menu.setAttribute("aria-expanded", String(open));
  menu.setAttribute("aria-label", open ? t("Đóng điều hướng") : t("Mở điều hướng"));
  if (open) (nav.querySelector('[aria-current="page"]') ?? nav.querySelector("a"))?.focus();
  if (restoreFocus) menu.focus();
}
menu.addEventListener("click", () => openMenu(!sidebar.classList.contains("open")));
backdrop.addEventListener("click", () => openMenu(false, true));
compactLayout.addEventListener("change", (event) => {
  if (!event.matches) openMenu(false);
});
document.addEventListener("keydown", (event) => {
  if (event.key === "Escape" && sidebar.classList.contains("open")) openMenu(false, true);
});
sidebar.addEventListener("click", (event) => {
  if (sidebar.classList.contains("open") && event.target.closest("a")) {
    openMenu(false);
    main.focus();
  }
});
document.querySelector(".skip").addEventListener("click", (event) => {
  event.preventDefault();
  openMenu(false);
  main.focus();
});

function navigation(current, arg) {
  const currentStudentTopic = studentTopic && arg === url(studentTopic.topic_id);
  const focusedRoute = nav.contains(document.activeElement) ? document.activeElement.dataset.route : null;
  nav.innerHTML = links.map(([group, items]) => {
    const visible = items.filter(([, , , roles]) => can(roles));
    if (!visible.length) return "";
    return (group ? '<p class="nav-group">' + h(t(group)) + '</p>' : "") + visible.map(([path, symbol, label]) => {
      const topic = path === "reports" ? studentTopic : null;
      const href = topic ? "#workspace/" + url(topic.topic_id) : "#" + path;
      const isCurrent = current === path || (current === "topic" && path === "topics") ||
        (current === "workspace" && path === (currentStudentTopic ? "reports" : "supervision"));
      const routeLabel = t(path === "periods" && has("DEAN") ? "Lịch và công bố đợt" : label);
      const accessibleLabel = topic ? topic.topic_code + " · " + topic.title : routeLabel;
      const text = topic ? '<span class="nav-course-text"><strong>' + h(topic.topic_code) + '</strong><small>' +
        h(topic.title) + '</small></span>' : '<span>' + h(routeLabel) + '</span>';
      return '<a class="nav-link" data-route="' + path + '" href="' + h(href) + '" aria-label="' + h(accessibleLabel) +
        '" title="' + h(accessibleLabel) + '"' +
        (isCurrent ? ' aria-current="page"' : "") + '>' + icon(symbol) + text + '</a>';
    }).join("");
  }).join("");
  if (focusedRoute) nav.querySelector('[data-route="' + focusedRoute + '"]')?.focus({ preventScroll: true });
}

function loadStudentTopic() {
  const actor = state.actor;
  studentTopicRequest ??= get("/workspaces/current").then(topic => {
    if (state.actor !== actor) return false;
    const changed = studentTopic?.topic_id !== topic?.topic_id || studentTopic?.topic_code !== topic?.topic_code ||
      studentTopic?.title !== topic?.title;
    studentTopic = topic;
    return changed;
  }).finally(() => {
    if (state.actor === actor) studentTopicRequest = undefined;
  });
  return studentTopicRequest;
}

function accountHeader() {
  if (!state.actor) {
    accountActions.innerHTML = '<button type="button" class="button" id="login-button">' + h(t("Đăng nhập")) + '</button>';
    accountActions.querySelector("button").onclick = login;
    return;
  }
  const roles = state.actor.roles.map(role => t(roleNames[role] ?? role)).join(" · ");
  accountActions.innerHTML = '<a href="#notifications" class="header-inbox button secondary">' + icon("bell") +
    '<span class="header-inbox-label">' + h(t("Hộp thông báo")) + '</span><span class="alert-count" aria-hidden="true"></span></a>' +
    '<div class="header-user"><span class="user-symbol">' + icon("user") + '</span><span class="header-user-text"><strong>' +
    h(state.actor.fullName) + '</strong><small>' + h(roles) + '</small></span></div>' +
    '<button type="button" class="button secondary" id="logout">' + h(t("Đăng xuất")) + '</button>';
  updateUnreadIndicator();
  accountActions.querySelector("button").onclick = async () => {
    try { await post("/auth/logout"); await endSession(); }
    catch (error) { if (error.status === 401) await endSession(); else toast(error.message, true); }
  };
}

function updateUnreadIndicator() {
  const inbox = accountActions.querySelector(".header-inbox");
  if (!inbox) return;
  const count = inbox.querySelector(".alert-count");
  count.hidden = state.unread === 0;
  count.textContent = state.unread;
  inbox.setAttribute("aria-label", state.unread ?
    t("Hộp thông báo, {count} chưa đọc", { count: state.unread }) : t("Hộp thông báo"));
}

async function updateInbox() {
  if (!state.actor) return;
  const actor = state.actor.id;
  try {
    const inbox = await get("/notifications");
    if (state.actor?.id !== actor) return;
    state.unread = inbox.filter(row => !row.read_at).length;
    updateUnreadIndicator();
  } catch (error) {
    if (error.status === 401 && state.actor?.id === actor) await endSession(t("Phiên đăng nhập đã hết hạn."));
  }
}

function startStream() {
  stream?.close();
  if (!state.actor) return;
  stream = new EventSource("/api/v1/notifications/stream");
  stream.addEventListener("ready", updateInbox);
  stream.addEventListener("notification", async () => {
    await updateInbox();
    const changed = has("STUDENT") && await loadStudentTopic().catch(() => false);
    const [path, arg, tab] = route();
    if (path === "notifications" || (path === "workspace" && (changed || tab === "announcements")) ||
      (path === "reports" && changed)) await render();
    else if (changed) navigation(path, arg);
    toast(t("Bạn vừa nhận một thông báo mới."));
  });
  stream.addEventListener("revoked", async () => {
    await updateInbox();
    if (location.hash === "#notifications" || /^#workspace\/[^/]+\/announcements$/.test(location.hash)) await render();
  });
  stream.addEventListener("session-ended", () => endSession(t("Phiên đăng nhập đã được thu hồi.")));
  stream.addEventListener("error", updateInbox);
}

async function endSession(message) {
  stream?.close();
  stream = undefined;
  state.actor = null;
  state.unread = 0;
  studentTopic = null;
  studentTopicRequest = undefined;
  if (message) toast(message);
  location.hash = "#home";
  await render();
}

function login() {
  modal(t("Đăng nhập UET"), () => {
    const preset = select(t("Tài khoản mẫu"), "demo", [
      ["sv01", t("sv01 · Sinh viên")], ["sv02", t("sv02 · Sinh viên")], ["sv03", t("sv03 · Sinh viên")], ["gv01", t("gv01 · Giảng viên / Hội đồng")],
      ["gv02", t("gv02 · Giảng viên / Hội đồng")], ["hd01", t("hd01 · Hội đồng")], ["hd02", t("hd02 · Hội đồng")],
      ["hd03", t("hd03 · Hội đồng")], ["dean01", t("dean01 · Trưởng khoa")], ["admin01", t("admin01 · Quản trị viên")],
      ["admin02", t("admin02 · Quản trị viên")]
    ], { required: false, placeholder: t("Chọn tài khoản demo") });
    return form(field(t("Tên đăng nhập"), "username", { max: 64 }) + field(t("Mật khẩu"), "password", { type: "password" }),
      t("Đăng nhập"), async (element) => {
        const { username, password } = inputValues(element);
        state.actor = await post("/auth/login", { username, password });
        document.querySelector("#dialog").close();
        startStream();
        await render();
        toast(t("Đã đăng nhập."));
      }) + '<details class="demo-accounts"><summary>' + h(t("Tài khoản trình diễn")) + '</summary>' + preset + '</details>';
  });
  const content = document.querySelector("#dialog-content");
  content.querySelector('input[name="username"]').autocomplete = "username";
  content.querySelector('input[name="password"]').autocomplete = "current-password";
  content.querySelector("select").onchange = (event) => {
    if (!event.target.value) return;
    content.querySelector('input[name="username"]').value = event.target.value;
    content.querySelector('input[name="password"]').value = "Demo@123456";
  };
}

export function topicCard(topic) {
  return '<article class="topic-card"><div class="card-top"><span>' + icon("book") + h(topic.topic_code) + '</span>' + topicBadge(topic) +
    '</div><div class="card-content"><p class="card-area">' + h(topic.research_area) + '</p>' +
    '<h3><a href="#topic/' + url(topic.topic_id) + '">' + h(topic.title) + '</a></h3><p class="card-supervisor">' +
    icon("user") + h(topic.supervisor_name) + '</p></div><div class="card-bottom"><span>' +
    h(topic.period_name) + '</span><span>' + h(topic.current_approved_students) + '/' + h(topic.max_quota) + ' ' + h(t("sinh viên")) + '</span></div></article>';
}

function calendarPreview(period) {
  const milestones = period ? periodMilestones.map(([key, label]) => ({ label, when: parseDate(period[key]) }))
    .filter(({ when }) => when).sort((a, b) => a.when - b.when) : [];
  const now = Date.now();
  const upcoming = milestones.filter(({ when }) => when.getTime() >= now);
  const visible = upcoming.length ? upcoming.slice(0, 3) : milestones.slice(-3);
  const title = visible.length && !upcoming.length ? t("Mốc gần nhất") : t("Mốc sắp tới");
  const formatDay = new Intl.DateTimeFormat(getLocale(), { day: "2-digit", month: "2-digit", timeZone: "Asia/Ho_Chi_Minh" });
  const formatTime = new Intl.DateTimeFormat(getLocale(), { hour: "2-digit", minute: "2-digit", timeZone: "Asia/Ho_Chi_Minh" });
  const entries = visible.map(({ label, when }) => '<li><time class="milestone-date" datetime="' + when.toISOString() + '">' +
    h(formatDay.format(when)) + '</time><div><strong>' + h(t(label)) + '</strong><small>' + h(formatTime.format(when)) + '</small></div></li>');
  return '<aside class="calendar-preview panel" aria-labelledby="calendar-heading"><div class="calendar-title">' +
    icon("calendar") + '<h2 id="calendar-heading">' + title + '</h2></div>' +
    (entries.length ? '<ul class="milestones">' + entries.join("") + '</ul>' : '<p class="subtle">' + h(t("Chưa có mốc được công bố.")) + '</p>') +
    '<a class="calendar-link" href="#periods">' + h(t("Xem lịch NCKH")) + icon("arrow") + '</a></aside>';
}

async function loadHome() {
  const period = await get("/periods/current");
  const filter = period ? "?period=" + url(period.period_id) : "?period=none";
  const [catalog, open] = await Promise.all([get("/topics" + filter), get("/topics" + filter + "&status=APPROVED")]);
  return { period, catalog, open };
}

function home({ data: { period, catalog, open } }) {
  const metric = (symbol, number, label) => '<div class="metric"><span class="metric-icon">' + icon(symbol) +
    '</span><div><strong>' + h(number) + '</strong><small>' + h(label) + '</small></div></div>';
  const featured = [...catalog.items].sort((a, b) => Number(b.is_registration_open) - Number(a.is_registration_open)).slice(0, 3);
  const introduction = state.actor ? t("Xin chào, {name}.", { name: state.actor.fullName }) :
    t("Tìm đề tài và theo dõi các mốc nghiên cứu khoa học tại UET.");
  const periodSummary = period ? '<div class="hero-meta">' + h(t("Năm học")) + ' ' + h(period.academic_year) + periodBadges(period) + '</div>' : "";

  return '<div class="page-heading"><div><h1>' + h(t("Tổng quan")) + '</h1><p class="subtle">' + h(introduction) + '</p></div></div>' +
    '<div class="home-columns"><section class="hero" aria-labelledby="period-heading"><p class="hero-label">' + h(t("Đợt nghiên cứu hiện hành")) + '</p>' +
    '<h2 id="period-heading">' + h(period?.period_name ?? t("Chưa có đợt được công bố")) + '</h2>' + periodSummary +
    btnLink(t("Tra cứu đề tài"), "#topics", "") + '</section><div class="metrics">' +
    metric("book", catalog.total, t("Đề tài đã công bố")) + metric("check", open.total, t("Đề tài còn chỉ tiêu")) + '</div>' +
    calendarPreview(period) + '<section class="home-topics" aria-labelledby="topics-heading"><div class="section-bar">' +
    '<h2 id="topics-heading">' + h(t("Đề tài trong đợt")) + '</h2><a class="text-link" href="#topics">' + h(t("Tất cả đề tài")) + icon("arrow") + '</a></div>' +
    (featured.length ? '<div class="topic-grid">' + featured.map(topicCard).join("") + '</div>' :
      empty(t("Chưa có đề tài được công bố."))) + '</section></div>';
}

const formFieldSelector = "form input[name], form select[name], form textarea[name]";

function restoreFormFields(previous, focused = -1) {
  main.querySelectorAll(formFieldSelector).forEach((field, index) => {
    const old = previous[index];
    if (!old || old.name !== field.name || old.type !== field.type) return;
    if (field.type === "file") field.files = old.files;
    else if (field.type === "checkbox" || field.type === "radio") field.checked = old.checked;
    else if (field instanceof HTMLSelectElement) {
      const selected = new Set(Array.from(old.selectedOptions, option => option.value));
      for (const option of field.options) option.selected = selected.has(option.value);
    } else field.value = old.value;
    if (index === focused) field.focus({ preventScroll: true });
  });
}

function watchLiveView(id, view, context, load, initialData) {
  let snapshot = JSON.stringify(initialData);
  async function poll() {
    if (id !== renderId) return;
    try {
      if (document.hidden || dialog.open) return;
      const data = await load(context);
      if (id !== renderId || document.hidden || dialog.open) return;
      const next = JSON.stringify(data);
      if (next === snapshot) return;
      const fields = [...main.querySelectorAll(formFieldSelector)];
      const focused = fields.indexOf(document.activeElement);
      resetActions();
      main.innerHTML = view({ ...context, data });
      restoreFormFields(fields, focused);
      snapshot = next;
    } catch (error) {
      if (id === renderId && error instanceof ApiError && error.status === 401 && state.actor)
        await endSession(t("Phiên đăng nhập đã hết hạn."));
    } finally {
      if (id === renderId) liveRefreshTimer = setTimeout(poll, 5000);
    }
  }
  liveRefreshTimer = setTimeout(poll, 5000);
}

async function render({ retainFormFields = false } = {}) {
  const id = ++renderId;
  clearTimeout(liveRefreshTimer);
  const previous = retainFormFields ? [...main.querySelectorAll(formFieldSelector)] : [];
  let [path, arg, secondary] = route();
  let current = views[path] ? path : "home";
  openMenu(false);
  navigation(current, arg);
  accountHeader();
  resetActions();
  main.innerHTML = '<div class="loading" role="status">' + h(t("Đang tải dữ liệu…")) + '</div>';
  const roles = current === "workspace" ? ["STUDENT", "LECTURER"] : routes[current]?.[3];
  if (!can(roles)) {
    main.innerHTML = page(t("Quyền truy cập")) + empty(t("Hãy đăng nhập với vai trò phù hợp để sử dụng chức năng này.")) +
      (!state.actor ? action(t("Đăng nhập"), login, "") : "");
    return;
  }
  try {
    if (current === "reports") {
      await loadStudentTopic();
      if (id !== renderId) return;
      if (studentTopic) {
        current = "workspace";
        arg = url(studentTopic.topic_id);
        secondary = "";
        history.replaceState(history.state, "", "#workspace/" + arg);
      }
      navigation(current, arg);
    } else if (has("STUDENT")) {
      loadStudentTopic().then(changed => {
        if (changed && id === renderId) navigation(current, arg);
      }).catch(() => {
        // The course shortcut can fall back to the dedicated page if its lookup fails.
      });
    }
    const view = views[current];
    const context = { arg: arg ? decodeURIComponent(arg) : "", secondary: secondary ?? "", login, topicCard };
    const load = liveDataLoaders[current];
    const data = load ? await load(context) : undefined;
    if (id !== renderId) return;
    const result = await view({ ...context, data });
    if (id === renderId) {
      main.innerHTML = result;
      if (previous.length) restoreFormFields(previous);
      if (load) watchLiveView(id, view, context, load, data);
    }
  } catch (error) {
    if (id !== renderId) return;
    if (error instanceof ApiError && error.status === 401 && state.actor) await endSession(t("Phiên đăng nhập đã hết hạn."));
    else main.innerHTML = page(t("Không tải được dữ liệu"), error.message) + action(t("Tải lại"), render, "secondary");
  }
}

onRefresh(render);
window.addEventListener("hashchange", () => {
  window.scrollTo(0, 0);
  render();
  main.focus({ preventScroll: true });
});
try { state.actor = await get("/auth/me"); } catch (error) {
  if (!(error instanceof ApiError && error.status === 401)) toast(error.message, true);
}
startStream();
await render();
