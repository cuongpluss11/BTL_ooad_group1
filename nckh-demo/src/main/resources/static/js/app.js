import { ApiError, get, post } from "./api.js";
import { h, url, state, has, roleNames, main, onRefresh, resetActions, toast, modal, form, field, select, inputValues,
  action, btnLink, badge, empty, page } from "./ui.js";
import { researchViews } from "./research.js";
import { oversightViews } from "./oversight.js";

const links = [
  ["", [["home", "⌂", "Tổng quan"], ["topics", "⌕", "Tra cứu đề tài"], ["periods", "▦", "Lịch NCKH"]]],
  ["Sinh viên", [["profile", "◉", "Hồ sơ cá nhân", "STUDENT"], ["registrations", "▤", "Đăng ký của tôi", "STUDENT"],
    ["reports", "▣", "Nhóm và báo cáo", "STUDENT"], ["booking", "▦", "Đặt lịch hẹn", "STUDENT"], ["appeals", "◇", "Khiếu nại điểm", "STUDENT"]]],
  ["Giảng viên", [["supervision", "▣", "Đề tài hướng dẫn", "LECTURER"], ["applicants", "▤", "Hồ sơ đăng ký", "LECTURER"],
    ["tracking", "▣", "Theo dõi báo cáo", "LECTURER"], ["appointments", "▦", "Quản lý lịch hẹn", "LECTURER"]]],
  ["Hội đồng", [["approvals", "✓", "Phê duyệt đề tài", ["COUNCIL_MEMBER", "DEAN"]], ["defense", "◇", "Chấm nghiệm thu", "COUNCIL_MEMBER"],
    ["review", "◈", "Hội đồng phúc khảo", "COUNCIL_MEMBER"]]],
  ["Điều phối", [["councils", "♧", "Phân công hội đồng", "DEAN"], ["shifts", "▦", "Ca đăng ký", "ADMIN"],
    ["accounts", "◉", "Quản lý tài khoản", "ADMIN"], ["audit", "▤", "Nhật ký kiểm toán", "ADMIN"]]],
  ["Thông báo", [["notifications", "◌", "Hộp thông báo", []], ["announcements", "✉", "Thông báo chung", "ADMIN"]]]
];
const routes = Object.fromEntries(links.flatMap(([, items]) => items.map(item => [item[0], item])));
const views = { ...researchViews, ...oversightViews, home };
const accountActions = document.querySelector("#account-actions");
const sidebar = document.querySelector("#sidebar");
const menu = document.querySelector("#menu");
const nav = document.querySelector("#navigation");
let stream;
let renderId = 0;

function can(roles) {
  if (roles === undefined) return true;
  if (!state.actor) return false;
  return Array.isArray(roles) ? roles.length === 0 || roles.some(has) : has(roles);
}

function openMenu(open) {
  sidebar.classList.toggle("open", open);
  menu.setAttribute("aria-expanded", String(open));
}
menu.addEventListener("click", () => openMenu(!sidebar.classList.contains("open")));

function navigation(current) {
  nav.innerHTML = links.map(([group, items]) => {
    const visible = items.filter(([, , , roles]) => can(roles));
    if (!visible.length) return "";
    return (group ? '<p class="nav-group">' + h(group) + '</p>' : "") + visible.map(([path, icon, label]) => {
      const isCurrent = current === path || (current === "topic" && path === "topics") ||
        (current === "workspace" && path === (has("STUDENT") ? "reports" : "supervision"));
      return '<a class="nav-link" href="#' + path + '"' + (isCurrent ? ' aria-current="page"' : "") + '>' +
        '<span class="nav-icon" aria-hidden="true">' + h(icon) + '</span>' + h(label) + '</a>';
    }).join("");
  }).join("");
}

function accountHeader() {
  if (!state.actor) {
    accountActions.innerHTML = '<button class="button header-button" id="login-button">Đăng nhập</button>';
    accountActions.querySelector("button").onclick = login;
    return;
  }
  const roles = state.actor.roles.map(role => roleNames[role] ?? role).join(" · ");
  accountActions.innerHTML = '<a href="#notifications" class="button header-button secondary" aria-label="Hộp thông báo">Thông báo' +
    (state.unread ? ' <span class="alert-count">' + state.unread + '</span>' : "") + '</a><span class="header-user"><strong>' +
    h(state.actor.fullName) + '</strong><small>' + h(roles) + '</small></span><button class="button header-button" id="logout">Đăng xuất</button>';
  accountActions.querySelector("button").onclick = async () => {
    try { await post("/auth/logout"); await endSession(); }
    catch (error) { if (error.status === 401) await endSession(); else toast(error.message, true); }
  };
}

async function updateInbox() {
  if (!state.actor) return;
  const actor = state.actor.id;
  try {
    const inbox = await get("/notifications");
    if (state.actor?.id !== actor) return;
    state.unread = inbox.filter(row => !row.read_at).length;
    accountHeader();
  } catch (error) {
    if (error.status === 401 && state.actor?.id === actor) await endSession("Phiên đăng nhập đã hết hạn.");
  }
}

function startStream() {
  stream?.close();
  if (!state.actor) return;
  stream = new EventSource("/api/v1/notifications/stream");
  stream.addEventListener("ready", updateInbox);
  stream.addEventListener("notification", async () => {
    await updateInbox();
    if (location.hash === "#notifications" || /^#workspace\/[^/]+\/announcements$/.test(location.hash)) await render();
    toast("Bạn vừa nhận một thông báo mới.");
  });
  stream.addEventListener("revoked", async () => {
    await updateInbox();
    if (location.hash === "#notifications" || /^#workspace\/[^/]+\/announcements$/.test(location.hash)) await render();
  });
  stream.addEventListener("session-ended", () => endSession("Phiên đăng nhập đã được thu hồi."));
  stream.addEventListener("error", updateInbox);
}

async function endSession(message) {
  stream?.close();
  stream = undefined;
  state.actor = null;
  state.unread = 0;
  if (message) toast(message);
  location.hash = "#home";
  await render();
}

function login() {
  modal("Đăng nhập UET", () => {
    const preset = select("Tài khoản mẫu", "demo", [
      ["sv01", "sv01 · Sinh viên"], ["sv02", "sv02 · Sinh viên"], ["sv03", "sv03 · Sinh viên"], ["gv01", "gv01 · Giảng viên / Hội đồng"],
      ["gv02", "gv02 · Giảng viên / Hội đồng"], ["hd01", "hd01 · Hội đồng"], ["hd02", "hd02 · Hội đồng"],
      ["hd03", "hd03 · Hội đồng"], ["dean01", "dean01 · Trưởng khoa"], ["admin01", "admin01 · Quản trị viên"],
      ["admin02", "admin02 · Quản trị viên"]
    ], { required: false, placeholder: "Chọn tài khoản demo" });
    return form(field("Tên đăng nhập", "username", { max: 64 }) + field("Mật khẩu", "password", { type: "password" }),
      "Đăng nhập", async (element) => {
        const { username, password } = inputValues(element);
        state.actor = await post("/auth/login", { username, password });
        document.querySelector("#dialog").close();
        startStream();
        accountHeader();
        await render();
        toast("Đã đăng nhập.");
      }) + '<details class="demo-accounts"><summary>Tài khoản trình diễn</summary>' + preset + '</details>';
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
  return '<article class="topic-card"><div class="card-top"><span>' + h(topic.topic_code) + '</span>' + badge(topic.status) +
    '</div><h3><a href="#topic/' + url(topic.topic_id) + '">' + h(topic.title) + '</a></h3><p class="subtle">' +
    h(topic.research_area) + '</p><p>' + h(topic.supervisor_name) + '</p><div class="card-bottom"><span>' +
    h(topic.period_name) + '</span><span>' + h(topic.current_approved_students) + '/' + h(topic.max_quota) + ' sinh viên</span></div></article>';
}

async function home() {
  const period = await get("/periods/current");
  const filter = period ? "?period=" + url(period.period_id) : "?period=none";
  const [catalog, open] = await Promise.all([get("/topics" + filter), get("/topics" + filter + "&status=APPROVED")]);
  const metric = (icon, number, label) => '<div class="metric"><span class="metric-icon" aria-hidden="true">' + icon +
    '</span><div><strong>' + h(number) + '</strong><small>' + h(label) + '</small></div></div>';
  const featured = [...catalog.items].sort((a, b) => Number(b.is_registration_open) - Number(a.is_registration_open)).slice(0, 3);
  const buttons = btnLink("Tra cứu đề tài", "#topics", "") +
    (state.actor ? btnLink("Lịch NCKH", "#periods", "secondary") : action("Đăng nhập", login, "secondary"));
  return '<section class="hero"><p class="eyebrow">SINH VIÊN NGHIÊN CỨU KHOA HỌC</p><h1>Cổng nghiên cứu sinh viên</h1>' +
    '<p>' + (state.actor ? "Xin chào " + h(state.actor.fullName) + ". Theo dõi công việc nghiên cứu của bạn tại đây." :
      "Tìm đề tài, gặp giảng viên hướng dẫn và theo dõi hành trình nghiên cứu tại UET.") +
    '</p><div class="hero-actions">' + buttons + '</div></section><div class="metrics">' +
    metric("▦", period ? 1 : 0, "Đợt hiện hành") + metric("▣", catalog.total, "Đề tài công bố") +
    metric("✓", open.total, "Đề tài còn chỉ tiêu") + '</div>' +
    '<section><div class="section-bar"><div><h2>Đề tài nghiên cứu</h2><p class="subtle">Ưu tiên các đề tài đang nhận đăng ký</p></div>' +
    btnLink("Xem danh mục", "#topics") + '</div>' + (featured.length ? '<div class="topic-grid">' +
      featured.map(topicCard).join("") + '</div>' : empty("Chưa có đề tài được công bố.")) + '</section>';
}

async function render() {
  const id = ++renderId;
  const [path, arg, secondary] = (location.hash.slice(1) || "home").split("/");
  const current = views[path] ? path : "home";
  openMenu(false);
  navigation(current);
  accountHeader();
  resetActions();
  main.innerHTML = '<div class="loading" role="status">Đang tải dữ liệu…</div>';
  const roles = current === "workspace" ? ["STUDENT", "LECTURER"] : routes[current]?.[3];
  if (!can(roles)) {
    main.innerHTML = page("Quyền truy cập") + empty("Hãy đăng nhập với vai trò phù hợp để sử dụng chức năng này.") +
      (!state.actor ? action("Đăng nhập", login, "") : "");
    return;
  }
  try {
    const result = await views[current]({ arg: arg ? decodeURIComponent(arg) : "", secondary: secondary ?? "", login, topicCard });
    if (id === renderId) main.innerHTML = result;
  } catch (error) {
    if (id !== renderId) return;
    if (error instanceof ApiError && error.status === 401 && state.actor) await endSession("Phiên đăng nhập đã hết hạn.");
    else main.innerHTML = page("Không tải được dữ liệu", error.message) + action("Tải lại", render, "secondary");
  }
}

onRefresh(render);
window.addEventListener("hashchange", render);
try { state.actor = await get("/auth/me"); } catch (error) {
  if (!(error instanceof ApiError && error.status === 401)) toast(error.message, true);
}
startStream();
await render();
