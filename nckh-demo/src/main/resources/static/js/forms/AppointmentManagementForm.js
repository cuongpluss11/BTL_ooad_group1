import { t } from "../i18n.js";
import { get, put } from "../api.js";
import { page, action, modal, form, textarea, inputValues, done } from "../ui.js";
import { renderAppointmentsTable } from "../components/AppointmentTable.js";

export async function renderAppointmentManagement() {
  const rows = await get("/appointments/supervision");
  const note = action(t("Cập nhật lịch rảnh"), () => modal(t("Lịch làm việc chung"), () =>
    form(textarea(t("Ghi chú lịch rảnh"), "note", "", false), t("Lưu lịch"), async (element) => {
      await put("/appointments/schedule-note", inputValues(element)); await done();
    })), "");
  return page(t("Quản lý lịch hẹn"), t("Xác nhận, từ chối hoặc hủy lịch với sinh viên."), note) + renderAppointmentsTable(rows, true);
}
