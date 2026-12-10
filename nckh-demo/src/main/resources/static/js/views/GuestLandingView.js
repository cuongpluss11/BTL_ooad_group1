import { t } from "../i18n.js";
import { h, icon } from "../ui.js";
import { renderSignInForm } from "../forms/SignInForm.js";

export function renderGuestLanding(onSignedIn) {
  return (
    '<div class="guest-landing"><div class="guest-layout">' +
    '<section class="guest-intro" aria-labelledby="guest-heading"><p class="guest-campus">' +
    h(t("Trường Đại học Công nghệ")) +
    "</p>" +
    '<h1 id="guest-heading">' +
    h(t("Nghiên cứu khoa học")) +
    '</h1><p class="guest-description">' +
    h(t("Tìm đề tài, theo dõi lịch nghiên cứu và làm việc cùng nhóm hướng dẫn tại UET.")) +
    "</p>" +
    '<nav class="guest-links" aria-label="' +
    h(t("Điều hướng chính")) +
    '">' +
    '<a href="#topics">' +
    icon("book") +
    h(t("Tra cứu đề tài")) +
    icon("arrow") +
    "</a>" +
    '<a href="#periods">' +
    icon("calendar") +
    h(t("Lịch NCKH")) +
    icon("arrow") +
    "</a></nav></section>" +
    '<section class="guest-sign-in" aria-labelledby="guest-sign-in-heading"><h2 id="guest-sign-in-heading">' +
    h(t("Đăng nhập")) +
    '</h2><p class="subtle">' +
    h(t("Sử dụng tài khoản demo của hệ thống.")) +
    "</p>" +
    renderSignInForm(onSignedIn) +
    '</section></div></div><footer class="guest-footer"><span>' +
    h(t("Trường Đại học Công nghệ")) +
    " · " +
    h(t("Đại học Quốc gia Hà Nội")) +
    '</span><a href="#reportError">' +
    h(t("Báo cáo lỗi")) +
    "</a></footer>"
  );
}
