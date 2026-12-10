import { t } from "../i18n.js";
import { post } from "../api.js";
import { h, toast, modal, form, field, select, inputValues } from "../ui.js";

const studentAccounts = [
  ["24020052", "Nguyễn Mạnh Cường"],
  ["24020196", "Nguyễn Tuấn Lâm"],
  ["24020214", "Hoàng Xuân Lực"],
  ["24020097", "Vũ Việt Dũng"],
  ["24020025", "Tạ Duy Anh"]
];

export function renderSignInForm(onSignedIn) {
  const preset = select(
    t("Tài khoản mẫu"),
    "demo",
    [
      ...studentAccounts.map(([code, name]) => [code, name + " · " + code]),
      ["gv01", t("gv01 · Giảng viên / Hội đồng")],
      ["gv02", t("gv02 · Giảng viên / Hội đồng")],
      ["hd01", t("hd01 · Hội đồng")],
      ["hd02", t("hd02 · Hội đồng")],
      ["hd03", t("hd03 · Hội đồng")],
      ["dean01", t("dean01 · Trưởng khoa")],
      ["admin01", t("admin01 · Quản trị viên")],
      ["admin02", t("admin02 · Quản trị viên")]
    ],
    { required: false, placeholder: t("Chọn tài khoản demo") }
  );
  return (
    '<div class="sign-in-fields">' +
    form(
      field(t("Tên đăng nhập"), "username", { max: 64 }) + field(t("Mật khẩu"), "password", { type: "password" }),
      t("Đăng nhập"),
      async (element) => {
        const { username, password } = inputValues(element);
        const actor = await post("/auth/login", { username, password });
        element.closest("dialog")?.close();
        await onSignedIn(actor);
        toast(t("Đã đăng nhập."));
      }
    ) +
    '<details class="demo-accounts"><summary>' +
    h(t("Tài khoản trình diễn")) +
    "</summary>" +
    preset +
    "</details></div>"
  );
}

export function bindSignInForm(container) {
  const region = container.querySelector(".sign-in-fields");
  if (!region) return;
  const username = region.querySelector('input[name="username"]');
  const password = region.querySelector('input[name="password"]');
  username.autocomplete = "username";
  password.autocomplete = "current-password";
  region.querySelector('select[name="demo"]').onchange = (event) => {
    if (!event.target.value) return;
    username.value = event.target.value;
    password.value = "Demo@123456";
  };
}

export function openSignInForm(onSignedIn) {
  modal(t("Đăng nhập UET"), () => renderSignInForm(onSignedIn));
  bindSignInForm(document.querySelector("#dialog-content"));
}
