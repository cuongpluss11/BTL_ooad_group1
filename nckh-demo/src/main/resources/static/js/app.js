import { getLanguage, readPreference, savePreference, setLanguage, t } from "./i18n.js";
import { ApiError, get, post } from "./api.js";
import {
  h,
  url,
  state,
  has,
  roleNames,
  main,
  onRefresh,
  resetActions,
  toast,
  action,
  empty,
  page,
  icon
} from "./ui.js";
import { bindSignInForm, openSignInForm } from "./forms/SignInForm.js";
import { renderGuestLanding } from "./views/GuestLandingView.js";
import { bindResearchChat } from "./views/ResearchChatView.js";
import { renderHome, loadHome } from "./views/HomeView.js";
import { notificationTarget } from "./views/NotificationView.js";
import { researchViews } from "./research.js";
import { oversightViews } from "./oversight.js";

const links = [
  [
    "",
    [
      ["home", "home", "Tổng quan"],
      ["topics", "book", "Tra cứu đề tài"],
      ["periods", "calendar", "Lịch NCKH"],
      ["reportError", "mail", "Báo cáo lỗi"]
    ]
  ],
  [
    "Sinh viên",
    [
      ["profile", "user", "Hồ sơ cá nhân", "STUDENT"],
      ["registrations", "file", "Đăng ký của tôi", "STUDENT"],
      ["reports", "book", "Đề tài của tôi", "STUDENT"],
      ["results", "check", "Kết quả đánh giá", "STUDENT"],
      ["booking", "clock", "Đặt lịch hẹn", "STUDENT"],
      ["appeals", "review", "Khiếu nại điểm", "STUDENT"]
    ]
  ],
  [
    "Giảng viên",
    [
      ["supervision", "book", "Đề tài hướng dẫn", "LECTURER"],
      ["applicants", "group", "Hồ sơ đăng ký", "LECTURER"],
      ["tracking", "file", "Theo dõi báo cáo", "LECTURER"],
      ["appointments", "clock", "Quản lý lịch hẹn", "LECTURER"]
    ]
  ],
  [
    "Hội đồng",
    [
      ["approvals", "check", "Phê duyệt đề tài", ["COUNCIL_MEMBER", "DEAN"]],
      ["defense", "file", "Chấm nghiệm thu", "COUNCIL_MEMBER"],
      ["review", "review", "Hội đồng phúc khảo", "COUNCIL_MEMBER"]
    ]
  ],
  [
    "Trưởng khoa",
    [
      ["councils", "group", "Phân công hội đồng", "DEAN"],
      ["summary", "check", "Tổng hợp đợt NCKH", "DEAN"]
    ]
  ],
  [
    "Quản trị",
    [
      ["shifts", "calendar", "Ca đăng ký", "ADMIN"],
      ["accounts", "user", "Quản lý tài khoản", "ADMIN"],
      ["configs", "file", "Cấu hình hệ thống", "ADMIN"],
      ["errorReports", "review", "Xử lý báo cáo lỗi", "ADMIN"],
      ["audit", "file", "Nhật ký kiểm toán", "ADMIN"],
      ["announcements", "mail", "Thông báo chung", "ADMIN"]
    ]
  ],
  ["Thông báo", [["notifications", "bell", "Hộp thông báo", []]]]
];
const routes = Object.fromEntries(links.flatMap(([, items]) => items.map((item) => [item[0], item])));
const views = { ...researchViews, ...oversightViews, home: renderHome };
const liveDataLoaders = {
  home: loadHome,
  periods: () => get("/periods/current"),
  topics: ({ arg }) => Promise.all([get("/topics?" + new URLSearchParams(arg)), get("/periods")]),
  topic: async ({ arg }) => {
    const detail = await get("/topics/" + url(arg));
    const eligibility =
      has("STUDENT") && detail.is_registration_open && detail.status === "APPROVED"
        ? await get("/registrations/topics/" + url(arg) + "/eligibility")
        : null;
    return { ...detail, eligibility };
  },
  registrations: () => get("/registrations"),
  applicants: () => get("/registrations/applicants"),
  reports: () => get("/reports/groups"),
  results: () => get("/evaluations/results"),
  workspace: ({ arg }) => get("/workspaces/" + url(arg)),
  supervision: () => Promise.all([get("/topics/supervision"), get("/periods")]),
  tracking: () => get("/reports/tracking"),
  booking: () => Promise.all([get("/appointments"), get("/reports/groups")]),
  appointments: () => get("/appointments/supervision"),
  approvals: () => get("/evaluations/pending"),
  defense: () => get("/evaluations/assigned"),
  review: () => get("/appeals/assigned"),
  appeals: () => Promise.all([get("/appeals"), get("/reports/groups")]),
  councils: ({ arg }) => get("/councils/candidates?type=" + (arg === "APPEAL" ? "APPEAL" : "DEFENSE")),
  errorReports: ({ arg }) => {
    const status = new URLSearchParams(arg).get("status");
    return get("/admin/error-reports" + (status ? "?status=" + url(status) : ""));
  },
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
  const studentWorkspace = currentStudentTopic || (has("STUDENT") && !has("LECTURER"));
  const focusedRoute = nav.contains(document.activeElement) ? document.activeElement.dataset.route : null;
  nav.innerHTML = links
    .map(([group, items]) => {
      const visible = items.filter(([, , , roles]) => can(roles));
      if (!visible.length) return "";
      return (
        (group ? '<p class="nav-group">' + h(t(group)) + "</p>" : "") +
        visible
          .map(([path, symbol, label]) => {
            const topic = path === "reports" ? studentTopic : null;
            const href = topic ? "#workspace/" + url(topic.topic_id) : "#" + path;
            const isCurrent =
              current === path ||
              (current === "topic" && path === "topics") ||
              (current === "workspace" && path === (studentWorkspace ? "reports" : "supervision"));
            const routeLabel = t(path === "periods" && has("DEAN") ? "Lịch và công bố đợt" : label);
            const accessibleLabel = topic ? topic.topic_code + " · " + topic.title : routeLabel;
            const text = topic
              ? '<span class="nav-course-text"><strong>' +
                h(topic.topic_code) +
                "</strong><small>" +
                h(topic.title) +
                "</small></span>"
              : "<span>" + h(routeLabel) + "</span>";
            return (
              '<a class="nav-link" data-route="' +
              path +
              '" href="' +
              h(href) +
              '" aria-label="' +
              h(accessibleLabel) +
              '" title="' +
              h(accessibleLabel) +
              '"' +
              (isCurrent ? ' aria-current="page"' : "") +
              ">" +
              icon(symbol) +
              text +
              "</a>"
            );
          })
          .join("")
      );
    })
    .join("");
  if (focusedRoute) nav.querySelector('[data-route="' + focusedRoute + '"]')?.focus({ preventScroll: true });
}

async function loadStudentTopic(afterEvent = false) {
  const actor = state.actor;
  if (afterEvent && studentTopicRequest) await studentTopicRequest.catch(() => {});
  if (state.actor !== actor) return false;
  studentTopicRequest ??= get("/workspaces/shortcut")
    .then((topic) => {
      if (state.actor !== actor) return false;
      const changed =
        studentTopic?.topic_id !== topic?.topic_id ||
        studentTopic?.topic_code !== topic?.topic_code ||
        studentTopic?.title !== topic?.title;
      studentTopic = topic;
      return changed;
    })
    .finally(() => {
      if (state.actor === actor) studentTopicRequest = undefined;
    });
  return studentTopicRequest;
}

async function syncStudentShortcut(afterEvent = false) {
  if (!has("STUDENT")) return;
  if (await loadStudentTopic(afterEvent).catch(() => false)) {
    const [path, arg] = route();
    navigation(path, arg);
  }
}

function accountHeader() {
  if (!state.actor) {
    accountActions.innerHTML =
      '<button type="button" class="button" id="login-button">' + h(t("Đăng nhập")) + "</button>";
    accountActions.querySelector("button").onclick = login;
    return;
  }
  const roles = state.actor.roles.map((role) => t(roleNames[role] ?? role)).join(" · ");
  accountActions.innerHTML =
    '<a href="#notifications" class="header-inbox button secondary">' +
    icon("bell") +
    '<span class="header-inbox-label">' +
    h(t("Hộp thông báo")) +
    '</span><span class="alert-count" aria-hidden="true"></span></a>' +
    '<div class="header-user"><span class="user-symbol">' +
    icon("user") +
    '</span><span class="header-user-text"><strong>' +
    h(state.actor.fullName) +
    "</strong><small>" +
    h(roles) +
    "</small></span></div>" +
    '<button type="button" class="button secondary" id="logout">' +
    h(t("Đăng xuất")) +
    "</button>";
  updateUnreadIndicator();
  accountActions.querySelector("button").onclick = async () => {
    try {
      await post("/auth/logout");
      await endSession();
    } catch (error) {
      if (error.status === 401) await endSession();
      else toast(error.message, true);
    }
  };
}

function updateUnreadIndicator() {
  const inbox = accountActions.querySelector(".header-inbox");
  if (!inbox) return;
  const count = inbox.querySelector(".alert-count");
  count.hidden = state.unread === 0;
  count.textContent = state.unread;
  inbox.setAttribute(
    "aria-label",
    state.unread ? t("Hộp thông báo, {count} chưa đọc", { count: state.unread }) : t("Hộp thông báo")
  );
}

async function updateInbox() {
  if (!state.actor) return;
  const actor = state.actor.id;
  try {
    const inbox = await get("/notifications");
    if (state.actor?.id !== actor) return;
    state.unread = inbox.filter((row) => !row.read_at).length;
    updateUnreadIndicator();
    return inbox;
  } catch (error) {
    if (error.status === 401 && state.actor?.id === actor) await endSession(t("Phiên đăng nhập đã hết hạn."));
  }
}

async function syncSessionPanels(afterEvent = false) {
  const [inbox] = await Promise.all([updateInbox(), syncStudentShortcut(afterEvent)]);
  if (inbox && route()[0] === "notifications" && !dialog.open) await render();
  return inbox;
}

function startStream() {
  stream?.close();
  if (!state.actor) return;
  stream = new EventSource("/api/v1/notifications/stream");
  stream.addEventListener("ready", () => syncSessionPanels(true));
  stream.addEventListener("notification", async (event) => {
    const inbox = await syncSessionPanels(true);
    if (!inbox) return;
    const notification = inbox.find((row) => row.notification_id === event.data);
    if (!notification) return;
    const target = notificationTarget(notification);
    if (notification?.research_chat_message_id) {
      const [path, arg, tab] = route();
      if (path === "workspace" && arg === url(notification.research_topic_id) && tab === "chat") {
        main.querySelector("[data-chat-endpoint]")?.dispatchEvent(new Event("research-chat-notification"));
      }
    }
    const chat = notification.research_chat_message_id;
    toast(t(chat ? "Bạn vừa nhận một tin nhắn mới." : "Bạn vừa nhận một thông báo mới."), false, {
      href: target,
      label: t(chat ? "Mở hội thoại" : target.startsWith("#notifications/") ? "Xem nội dung" : "Mở mục liên quan")
    });
  });
  stream.addEventListener("revoked", () => syncSessionPanels(true));
  stream.addEventListener("session-ended", () => endSession(t("Phiên đăng nhập đã được thu hồi.")));
  stream.addEventListener("error", () => syncSessionPanels());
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

async function signedIn(actor) {
  state.actor = actor;
  startStream();
  await render();
}

function login() {
  openSignInForm(signedIn);
}

const formFieldSelector = "form input[name], form select[name], form textarea[name]";

function restoreFormFields(previous, focused = -1) {
  main.querySelectorAll(formFieldSelector).forEach((field, index) => {
    const old = previous[index];
    if (!old || old.name !== field.name || old.type !== field.type) return;
    if (field.type === "file") field.files = old.files;
    else if (field.type === "checkbox" || field.type === "radio") field.checked = old.checked;
    else if (field instanceof HTMLSelectElement) {
      const selected = new Set(Array.from(old.selectedOptions, (option) => option.value));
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
      const content = view({ ...context, data });
      main.innerHTML = content;
      restoreFormFields(fields, focused);
      updateUnreadIndicator();
      snapshot = next;
    } catch (error) {
      if (id === renderId && error instanceof ApiError && error.status === 401 && state.actor)
        await endSession(t("Phiên đăng nhập đã hết hạn."));
      else if (id === renderId && error.status === 403 && route()[0] === "workspace" && has("STUDENT")) {
        await syncStudentShortcut(true);
        if (id === renderId) location.hash = "#reports";
      }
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
  const [path, arg, secondary] = route();
  const current = views[path] ? path : "home";
  openMenu(false);
  const guestLanding = current === "home" && !state.actor;
  shell.classList.toggle("guest-shell", guestLanding);
  resetActions();
  if (guestLanding) {
    accountActions.replaceChildren();
    main.innerHTML = renderGuestLanding(signedIn);
    bindSignInForm(main);
    if (previous.length) restoreFormFields(previous);
    return;
  }
  navigation(current, arg);
  accountHeader();
  main.innerHTML = '<div class="loading" role="status">' + h(t("Đang tải dữ liệu…")) + "</div>";
  const roles = current === "workspace" ? ["STUDENT", "LECTURER"] : routes[current]?.[3];
  if (!can(roles)) {
    main.innerHTML =
      page(t("Quyền truy cập")) +
      empty(t("Đăng nhập bằng tài khoản có vai trò phù hợp để sử dụng chức năng này.")) +
      (!state.actor ? action(t("Đăng nhập"), login, "") : "");
    return;
  }
  try {
    syncStudentShortcut();
    const view = views[current];
    const context = { arg: arg ? decodeURIComponent(arg) : "", secondary: secondary ?? "", login };
    const load = current === "notifications" ? () => get("/notifications") : liveDataLoaders[current];
    const data = load ? await load(context) : undefined;
    if (id !== renderId) return;
    const result = await view({ ...context, data });
    if (id === renderId) {
      main.innerHTML = result;
      if (current === "workspace" && secondary === "chat") bindResearchChat(main);
      if (previous.length) restoreFormFields(previous);
      updateUnreadIndicator();
      if (load && !(current === "workspace" && secondary === "chat")) watchLiveView(id, view, context, load, data);
    }
  } catch (error) {
    if (id !== renderId) return;
    if (error instanceof ApiError && error.status === 401 && state.actor)
      await endSession(t("Phiên đăng nhập đã hết hạn."));
    else main.innerHTML = page(t("Không tải được dữ liệu"), error.message) + action(t("Tải lại"), render, "secondary");
  }
}

onRefresh(render);
window.addEventListener("hashchange", () => {
  window.scrollTo(0, 0);
  render();
  main.focus({ preventScroll: true });
});
document.addEventListener("visibilitychange", () => {
  if (!document.hidden && state.actor) syncSessionPanels(true);
});
setInterval(() => {
  if (document.hidden || !state.actor) return;
  syncStudentShortcut();
  if (stream?.readyState !== EventSource.OPEN) updateInbox();
}, 5000);
try {
  state.actor = await get("/auth/me");
} catch (error) {
  if (!(error instanceof ApiError && error.status === 401)) toast(error.message, true);
}
startStream();
await render();
