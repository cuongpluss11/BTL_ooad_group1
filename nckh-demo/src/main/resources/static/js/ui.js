import { getLocale, t } from "./i18n.js";
import { fileLink } from "./api.js";
export const h = (value) =>
  String(value ?? "")
    .replaceAll("&", "&amp;")
    .replaceAll("<", "&lt;")
    .replaceAll(">", "&gt;")
    .replaceAll('"', "&quot;")
    .replaceAll("'", "&#39;");
export const url = encodeURIComponent;
export const roleNames = {
  STUDENT: "Sinh viên",
  LECTURER: "Giảng viên",
  COUNCIL_MEMBER: "Hội đồng",
  DEAN: "Trưởng khoa",
  ADMIN: "Quản trị viên"
};
const statuses = {
  ACTIVE: "Hoạt động",
  LOCKED: "Đã khóa",
  PENDING: "Chờ xử lý",
  PENDING_APPROVAL: "Chờ phê duyệt",
  APPROVED: "Đã duyệt",
  FULL_QUOTA: "Đủ chỉ tiêu",
  REJECTED: "Đã từ chối",
  CANCELLED: "Đã hủy",
  UNASSIGNED: "Đã hủy phân công",
  IN_PROGRESS: "Đang thực hiện",
  UNDER_EVALUATION: "Đang nghiệm thu",
  EVALUATED: "Đã chấm",
  UNDER_APPEAL: "Đang phúc khảo",
  UNDER_REVIEW: "Đang phúc khảo",
  RESOLVED: "Đã giải quyết",
  PUBLISHED: "Đã công bố",
  UPCOMING: "Sắp mở",
  OPEN: "Đang mở",
  CLOSED: "Đã đóng",
  PROPOSAL_OPEN: "Đang nhận đề xuất",
  REGISTRATION_OPEN: "Giai đoạn đăng ký",
  IN_EXECUTION: "Đang nghiên cứu",
  DEFENSE_PHASE: "Nghiệm thu",
  RESULTS_PUBLISHED: "Đã công bố điểm",
  SUMMARIZED: "Đã tổng hợp",
  CONFIRMED: "Đã xác nhận",
  ON_TIME: "Đúng hạn",
  LATE: "Nộp trễ",
  NOT_SUBMITTED: "Chưa nộp",
  COMPLETED: "Hoàn thành",
  FAILED_INTERVENTION_REQUIRED: "Cần xử lý",
  FAILED: "Thất bại",
  SUCCESS: "Thành công",
  DRAFT: "Bản nháp",
  NEW: "Mới tiếp nhận",
  ACCEPTING_REGISTRATIONS: "Đang nhận đăng ký",
  NO_REGISTRATION_SHIFT: "Chưa có ca đăng ký"
};
const positive = new Set([
  "APPROVED",
  "ACTIVE",
  "IN_PROGRESS",
  "ON_TIME",
  "COMPLETED",
  "OPEN",
  "CONFIRMED",
  "RESOLVED",
  "SUCCESS",
  "SUMMARIZED",
  "ACCEPTING_REGISTRATIONS"
]);
const negative = new Set(["REJECTED", "LOCKED", "FAILED", "FAILED_INTERVENTION_REQUIRED", "LATE", "NOT_SUBMITTED"]);
const warning = new Set(["PENDING", "PENDING_APPROVAL", "FULL_QUOTA", "UNDER_APPEAL", "UNDER_REVIEW", "NEW"]);
const statusLabel = (value) => t(statuses[value] ?? value ?? "—");
export const statusOptions = (...values) => values.map((value) => [value, statusLabel(value)]);
export const badge = (value) =>
  '<span class="pill ' +
  (positive.has(value) ? "positive" : negative.has(value) ? "negative" : warning.has(value) ? "warning" : "neutral") +
  '">' +
  h(statusLabel(value)) +
  "</span>";
export const topicBadge = (topic) =>
  badge(topic.status === "APPROVED" && topic.is_registration_open ? "ACCEPTING_REGISTRATIONS" : topic.status);

export function parseDate(value) {
  if (!value) return null;
  const raw = String(value);
  const hasTimezone = raw.endsWith("Z") || /[+-]\d\d:\d\d$/.test(raw);
  const parsed = new Date(hasTimezone ? raw : raw.replace(" ", "T") + "+07:00");
  return Number.isNaN(parsed.valueOf()) ? null : parsed;
}

export function date(value) {
  const parsed = parseDate(value);
  return parsed
    ? h(
        new Intl.DateTimeFormat(getLocale(), {
          dateStyle: "short",
          timeStyle: "short",
          timeZone: "Asia/Ho_Chi_Minh"
        }).format(parsed)
      )
    : h(value || "—");
}

const iconPaths = {
  home: '<rect x="3" y="3" width="7" height="7" rx="1"/><rect x="14" y="3" width="7" height="7" rx="1"/><rect x="3" y="14" width="7" height="7" rx="1"/><rect x="14" y="14" width="7" height="7" rx="1"/>',
  book: '<path d="M6 3h14v18H6a2 2 0 0 1 0-4h14M6 3a2 2 0 0 0-2 2v14M8 7h8m-8 4h6"/>',
  calendar: '<rect x="3" y="5" width="18" height="16" rx="2"/><path d="M7 3v4m10-4v4M3 10h18m-13 5h2m4 0h2"/>',
  user: '<circle cx="12" cy="8" r="3.5"/><path d="M5 21v-2a5 5 0 0 1 5-5h4a5 5 0 0 1 5 5v2"/>',
  file: '<path d="M6 3h8l5 5v13H6zM14 3v6h5m-9 4h5m-5 4h5"/>',
  clock: '<circle cx="12" cy="12" r="9"/><path d="M12 7v5l3 2"/>',
  check: '<circle cx="12" cy="12" r="9"/><path d="m8 12 3 3 5-6"/>',
  review: '<path d="M5 4h14v12H9l-4 4zM9 8h6m-6 4h4"/>',
  group:
    '<circle cx="9" cy="8" r="3"/><path d="M3 20v-2a4 4 0 0 1 4-4h4a4 4 0 0 1 4 4v2m1-15a3 3 0 0 1 0 6m1 3a4 4 0 0 1 4 4v2"/>',
  bell: '<path d="M18 9a6 6 0 0 0-12 0c0 6-2 6-2 8h16c0-2-2-2-2-8m-8 11a2 2 0 0 0 4 0"/>',
  mail: '<rect x="3" y="5" width="18" height="14" rx="2"/><path d="m4 7 8 6 8-6"/>',
  arrow: '<path d="M4 12h15m-6-6 6 6-6 6"/>'
};

export const icon = (name) =>
  '<svg class="ui-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" ' +
  'stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">' +
  iconPaths[name] +
  "</svg>";

export const state = { actor: null, unread: 0 };
export const has = (role) => state.actor?.roles.includes(role) ?? false;
export const main = document.querySelector("main");
const dialog = document.querySelector("#dialog");
const popupContent = document.querySelector("#dialog-content");
let toastTimer;
let refreshPage;
let key = 0;
const pageActions = new Map();
const dialogActions = new Map();
let active = pageActions;

export function onRefresh(handler) {
  refreshPage = handler;
}
export function refresh() {
  return refreshPage?.();
}
export function resetActions() {
  pageActions.clear();
  active = pageActions;
}

export function toast(message, error = false, link) {
  const node = document.querySelector("#toast");
  node.textContent = message;
  if (link) {
    const anchor = document.createElement("a");
    anchor.href = link.href;
    anchor.textContent = link.label;
    anchor.addEventListener("click", () => {
      node.hidden = true;
    });
    node.append(" ", anchor);
  }
  node.dataset.error = String(error);
  node.hidden = false;
  clearTimeout(toastTimer);
  toastTimer = setTimeout(
    () => {
      node.hidden = true;
    },
    link ? 8000 : 4200
  );
}

function register(callback) {
  const id = "a" + ++key;
  active.set(id, callback);
  return id;
}

export function action(label, callback, tone = "secondary small") {
  return (
    '<button type="button" class="button ' +
    h(tone) +
    '" data-click="' +
    register(callback) +
    '">' +
    h(label) +
    "</button>"
  );
}

export function form(fields, label, callback, className = "") {
  return (
    '<form class="' +
    h(className) +
    '" data-submit="' +
    register(callback) +
    '">' +
    fields +
    '<button type="submit" class="button">' +
    h(label) +
    "</button></form>"
  );
}

export function field(label, name, { type = "text", value = "", required = true, max, min, step, accept } = {}) {
  const input =
    '<input name="' +
    h(name) +
    '" type="' +
    h(type) +
    '" value="' +
    (type === "file" ? "" : h(value)) +
    '"' +
    (required ? " required" : "") +
    (max != null ? " " + (type === "number" ? "max" : "maxlength") + '="' + h(max) + '"' : "") +
    (min != null ? ' min="' + h(min) + '"' : "") +
    (step != null ? ' step="' + h(step) + '"' : "") +
    (accept ? ' accept="' + h(accept) + '"' : "") +
    ">";
  return '<label class="field"><span>' + h(label) + "</span>" + input + "</label>";
}

export const dateField = (label, name, required = true) => field(label, name, { type: "datetime-local", required });
export const numberField = (label, name, value, min, max, required = true) =>
  field(label, name, { type: "number", value, min, max, required });

export function textarea(label, name, value = "", required = true, max = 10000) {
  return (
    '<label class="field"><span>' +
    h(label) +
    '</span><textarea name="' +
    h(name) +
    '" maxlength="' +
    h(max) +
    '"' +
    (required ? " required" : "") +
    ">" +
    h(value) +
    "</textarea></label>"
  );
}

export function select(label, name, options, { value = "", multiple = false, required = true, placeholder } = {}) {
  const chosen = Array.isArray(value) ? value : [value];
  let html =
    '<label class="field"><span>' +
    h(label) +
    '</span><select name="' +
    h(name) +
    '"' +
    (multiple ? ' multiple size="4"' : "") +
    (required ? " required" : "") +
    ">";
  if (placeholder != null) html += '<option value="">' + h(placeholder) + "</option>";
  for (const [id, text] of options)
    html += '<option value="' + h(id) + '"' + (chosen.includes(id) ? " selected" : "") + ">" + h(text) + "</option>";
  return html + "</select></label>";
}

export const upload = (label, required = true, accept = ".pdf,.docx,.zip,.rar") =>
  field(label, "file", { type: "file", required, accept });
export const inputValues = (element) => Object.fromEntries(new FormData(element).entries());
export const table = (headers, rows) =>
  rows.length
    ? '<div class="table-wrap"><table><thead><tr>' +
      headers.map((label) => '<th scope="col">' + h(label) + "</th>").join("") +
      "</tr></thead><tbody>" +
      rows.map((row) => "<tr>" + row.map((cell) => "<td>" + cell + "</td>").join("") + "</tr>").join("") +
      "</tbody></table></div>"
    : empty(t("Chưa có dữ liệu trong mục này."));
export const panel = (content) => '<section class="panel">' + content + "</section>";
export const empty = (message) => '<div class="empty">' + h(message) + "</div>";
export const inline = (...items) => '<div class="inline">' + items.filter(Boolean).join("") + "</div>";
export const info = (items) =>
  '<dl class="details">' +
  items.map(([name, value]) => "<div><dt>" + h(name) + "</dt><dd>" + value + "</dd></div>").join("") +
  "</dl>";
export const btnLink = (label, href, tone = "secondary small") =>
  '<a class="button ' + h(tone) + '" href="' + h(href) + '">' + h(label) + "</a>";
export const downloadLink = (label, path) => btnLink(label, fileLink(path));
export const attachmentLinks = (label, path) =>
  inline(
    '<a class="button secondary small" target="_blank" rel="noopener" href="' +
      h(fileLink(path + "?preview=true")) +
      '">' + h(t("Xem trước")) + "</a>",
    downloadLink(label, path)
  );
export const topicLink = (row) => '<a href="#topic/' + url(row.topic_id) + '">' + h(row.title) + "</a>";
export const description = (value) => '<p class="subtle">' + h(value) + "</p>";

export function page(title, caption = "", right = "") {
  return (
    '<p class="crumb"><a href="#home">' +
    h(t("Tổng quan")) +
    "</a><span>/</span>" +
    h(title) +
    '</p><div class="page-heading"><div><h1>' +
    h(title) +
    "</h1>" +
    (caption ? description(caption) : "") +
    "</div>" +
    right +
    "</div>"
  );
}

export function modal(title, body) {
  if (dialog.open) dialog.close();
  dialogActions.clear();
  active = dialogActions;
  document.querySelector("#dialog-title").textContent = title;
  try {
    popupContent.innerHTML = body();
  } finally {
    active = pageActions;
  }
  dialog.showModal();
}

export async function done(message = t("Đã lưu thay đổi.")) {
  if (dialog.open) dialog.close();
  toast(message);
  await refresh();
}

export function confirmAction(title, descriptionText, request, label = t("Xác nhận")) {
  modal(
    title,
    () =>
      "<p>" +
      h(descriptionText) +
      "</p>" +
      form("", label, async () => {
        await request();
        await done();
      })
  );
}

export function reasonAction(title, request) {
  modal(title, () =>
    form(textarea(t("Lý do"), "reason"), t("Xác nhận"), async (element) => {
      await request(inputValues(element));
      await done();
    })
  );
}

document.querySelector("#close-dialog").addEventListener("click", () => dialog.close());

for (const [area, handlers] of [
  [main, pageActions],
  [popupContent, dialogActions]
]) {
  area.addEventListener("click", async (event) => {
    const button = event.target.closest("[data-click]");
    if (!button || button.disabled) return;
    button.disabled = true;
    try {
      await handlers.get(button.dataset.click)?.();
    } catch (error) {
      toast(error.message, true);
    } finally {
      button.disabled = false;
    }
  });

  area.addEventListener("submit", async (event) => {
    const element = event.target.closest("[data-submit]");
    if (!element) return;
    event.preventDefault();
    if (!element.reportValidity()) return;
    element.querySelector(".error")?.remove();
    const submit = event.submitter;
    if (submit) submit.disabled = true;
    try {
      await handlers.get(element.dataset.submit)?.(element);
    } catch (error) {
      const node = document.createElement("p");
      node.className = "error";
      node.setAttribute("role", "alert");
      node.textContent = error.message;
      element.append(node);
    } finally {
      if (submit) submit.disabled = false;
    }
  });
}
