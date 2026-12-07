import { t } from "../i18n.js";
import { api } from "../api.js";
import { h, url, state, has, date, badge, page, table, btnLink, action, confirmAction } from "../ui.js";
import { registrationTopicHeading } from "../components/topicDisplay.js";

export function renderRegistrationAction(detail, topicId, login) {
  const register = () => {
    if (!state.actor) { login(); return; }
    const key = crypto.randomUUID();
    confirmAction(t("Đăng ký đề tài"), t("Gửi hồ sơ hiện tại của bạn cho giảng viên hướng dẫn?"),
      () => api("/registrations/topics/" + url(topicId), { method: "POST", key }), t("Gửi đăng ký"));
  };
  return detail.is_registration_open && detail.status === "APPROVED" && (!state.actor || has("STUDENT")) ?
    action(t("Đăng ký đề tài"), register, "") : "";
}

export function renderTopicRegistrations({ data: rows }) {
  return page(t("Đăng ký của tôi"), t("Theo dõi tình trạng hồ sơ đã nộp."), btnLink(t("Tra cứu đề tài"), "#topics", "")) +
    table([t("Đề tài"), t("Ngày gửi"), t("Trạng thái"), t("Phản hồi")], rows.map(row =>
      [registrationTopicHeading(row), date(row.registered_at), badge(row.status), h(t(row.rejection_or_cancel_reason ?? "—"))]));
}
