import { getLocale, t } from "../i18n.js";
import { get, put } from "../api.js";
import { h, page, action, modal, form, textarea, inputValues, done, parseDate, toast } from "../ui.js";
import { renderAppointmentsTable } from "../components/AppointmentTable.js";

function formatSlot(slot) {
  const start = parseDate(slot.startTime);
  const end = parseDate(slot.endTime);
  if (!start || !end) return h(slot.startTime + " – " + slot.endTime);
  const day = new Intl.DateTimeFormat(getLocale(), {
    weekday: "short",
    day: "2-digit",
    month: "2-digit",
    year: "numeric",
    timeZone: "Asia/Ho_Chi_Minh"
  }).format(start);
  const timeFmt = new Intl.DateTimeFormat(getLocale(), {
    hour: "2-digit",
    minute: "2-digit",
    hour12: false,
    timeZone: "Asia/Ho_Chi_Minh"
  });
  return h(day + " · " + timeFmt.format(start) + " – " + timeFmt.format(end));
}

function defaultDate() {
  return new Intl.DateTimeFormat("en-CA", { timeZone: "Asia/Ho_Chi_Minh" }).format(new Date(Date.now() + 86400000));
}

export function renderAppointmentManagement({ data: rows }) {
  const note = action(t("Cập nhật lịch rảnh"), async () => {
    const current = await get("/appointments/schedule-note");
    const slots = (current.slots ?? []).map((s) => ({ startTime: s.start_time, endTime: s.end_time }));

    modal(t("Lịch làm việc chung"), () =>
      form(
        textarea(t("Ghi chú lịch rảnh"), "note", current.general_schedule_note ?? "", false) +
          '<div class="slot-section"><p class="slot-heading">' +
          h(t("Khung giờ rảnh theo ngày, giờ")) +
          "</p>" +
          '<div id="slot-list" class="slot-list"></div>' +
          '<div class="slot-picker-grid">' +
          '<label class="field"><span>' +
          h(t("Ngày")) +
          '</span><input id="slot-date" type="date" value="' +
          defaultDate() +
          '"></label>' +
          '<label class="field"><span>' +
          h(t("Từ giờ")) +
          '</span><input id="slot-start" type="time" value="09:00"></label>' +
          '<label class="field"><span>' +
          h(t("Đến giờ")) +
          '</span><input id="slot-end" type="time" value="10:30"></label>' +
          '<button type="button" class="button secondary small" id="add-slot">' +
          h(t("Thêm khung giờ")) +
          "</button>" +
          "</div></div>",
        t("Lưu lịch"),
        async (element) => {
          await put("/appointments/schedule-note", { note: inputValues(element).note, slots });
          await done();
        }
      )
    );

    const dialog = document.querySelector("#dialog-content");
    const listEl = dialog.querySelector("#slot-list");
    const renderSlots = () => {
      if (!slots.length) {
        listEl.innerHTML = '<p class="subtle slot-empty">' + h(t("Chưa có khung giờ rảnh theo ngày.")) + "</p>";
        return;
      }
      listEl.innerHTML = slots
        .map(
          (slot, idx) =>
            '<div class="slot-row"><span>' +
            formatSlot(slot) +
            "</span>" +
            '<button type="button" class="button danger small" data-remove-slot="' +
            idx +
            '">' +
            h(t("Xóa")) +
            "</button></div>"
        )
        .join("");
      listEl.querySelectorAll("[data-remove-slot]").forEach((btn) => {
        btn.onclick = () => {
          slots.splice(Number(btn.dataset.removeSlot), 1);
          renderSlots();
        };
      });
    };
    renderSlots();

    dialog.querySelector("#add-slot").onclick = () => {
      const dateVal = dialog.querySelector("#slot-date").value;
      const startVal = dialog.querySelector("#slot-start").value;
      const endVal = dialog.querySelector("#slot-end").value;
      if (!dateVal || !startVal || !endVal || endVal <= startVal) {
        toast(t("Chọn ngày và giờ kết thúc sau giờ bắt đầu."), true);
        return;
      }
      const next = { startTime: dateVal + "T" + startVal + ":00", endTime: dateVal + "T" + endVal + ":00" };
      if (!slots.some((s) => s.startTime === next.startTime && s.endTime === next.endTime)) {
        slots.push(next);
        slots.sort((a, b) => a.startTime.localeCompare(b.startTime) || a.endTime.localeCompare(b.endTime));
      }
      renderSlots();
    };
  });
  return (
    page(t("Quản lý lịch hẹn"), t("Xác nhận, từ chối hoặc hủy lịch với sinh viên."), note) +
    renderAppointmentsTable(rows, true)
  );
}
