import { t } from "../i18n.js";
import { get, post } from "../api.js";
import { h, url, date, page, panel, table, action, btnLink, modal, form, field, textarea, select, inputValues,
  done, confirmAction, empty, state } from "../ui.js";

export async function renderNotificationInbox() {
  const rows = await get("/notifications");
  state.unread = rows.filter(row => !row.read_at).length;
  return page(t("Hộp thông báo"), state.unread ?
    t("Thông báo chưa đọc: {count}", { count: state.unread }) : t("Bạn đã đọc tất cả thông báo hiện có.")) +
    (rows.length ? panel(rows.map(row => '<article class="entry"><div class="section-bar"><h3>' +
      h(row.research_chat_message_id ? t(row.title) : row.title) + '</h3><small class="subtle">' +
      date(row.sent_at) + '</small></div><p>' + h(row.content) + '</p>' + (row.research_chat_message_id ?
        btnLink(t("Mở hội thoại"), "#workspace/" + url(row.research_topic_id) + "/chat") + ' ' : '') +
      (row.read_at ? "" : action(t("Đánh dấu đã đọc"),
        async () => { await post("/notifications/" + url(row.notification_id) + "/read"); state.unread = Math.max(0, state.unread - 1); await done(); })) +
      '</article>').join("")) : empty(t("Chưa có thông báo.")));
}

export async function renderAnnouncements() {
  const rows = await get("/notifications/sent");
  const create = action(t("Gửi thông báo"), () => modal(t("Gửi thông báo chung"), () => form(
    field(t("Tiêu đề"), "title", { max: 200 }) + textarea(t("Nội dung"), "content") +
    select(t("Kênh gửi"), "channel", [["BOTH", t("Web và email")], ["WEB", t("Chỉ web")], ["EMAIL", t("Chỉ email")]]),
    t("Gửi đến tài khoản đang hoạt động"), async (element) => {
      await post("/notifications", inputValues(element)); await done(t("Đã đưa thông báo vào hàng đợi.")); })), "");
  return page(t("Thông báo chung"), t("Soạn, gửi và thu hồi thông báo trên cổng nghiên cứu."), create) +
    table([t("Tiêu đề"), t("Thời gian"), t("Trạng thái"), t("Thao tác")], rows.map(row => [
      h(row.title), date(row.sent_at), row.is_revoked ? '<span class="pill neutral">' + h(t("Đã thu hồi")) + '</span>' : '<span class="pill positive">' + h(t("Đã gửi")) + '</span>',
      row.is_revoked ? "" : action(t("Thu hồi"), () => confirmAction(t("Thu hồi thông báo"), t("Gỡ thông báo khỏi hộp thư web?"),
        () => post("/notifications/" + url(row.notification_id) + "/revoke"), t("Thu hồi")), "danger small")
    ]));
}
