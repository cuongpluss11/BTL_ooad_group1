import { getLocale, t } from "../i18n.js";
import { get, post } from "../api.js";
import {
  h,
  url,
  page,
  action,
  modal,
  form,
  field,
  textarea,
  select,
  inputValues,
  done,
  description,
  dateField,
  parseDate
} from "../ui.js";
import { renderAppointmentsTable } from "../components/AppointmentTable.js";

function formatSlotLabel(slot) {
  const start = parseDate(slot.start_time);
  const end = parseDate(slot.end_time);
  if (!start || !end) return h(slot.start_time + " – " + slot.end_time);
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

export function renderAppointmentBooking({ arg, data: [rows, groups] }) {
  const selected = groups.find((row) => row.topic_id === arg);
  const book = groups.length
    ? action(
        t("Đặt lịch hẹn"),
        () =>
          modal(t("Chọn nhóm nghiên cứu"), () =>
            form(
              select(
                t("Nhóm đề tài"),
                "topic",
                groups.map((row) => [row.topic_id, row.title]),
                { value: selected?.topic_id ?? "" }
              ),
              t("Tiếp tục"),
              async (element) => {
                const group = groups.find((row) => row.topic_id === inputValues(element).topic);
                const note = await get("/appointments/schedule-note/" + url(group.supervisor_id));
                const slots = note.slots ?? [];
                const slotsHtml = slots.length
                  ? '<div class="slot-section"><p class="slot-heading">' +
                    h(t("Chọn nhanh khung giờ rảnh của giảng viên")) +
                    "</p>" +
                    '<div class="slot-chips">' +
                    slots
                      .map(
                        (slot, idx) =>
                          '<button type="button" class="slot-chip" data-slot-index="' +
                          idx +
                          '" aria-pressed="false">' +
                          formatSlotLabel(slot) +
                          "</button>"
                      )
                      .join("") +
                    "</div></div>"
                  : description(t("Giảng viên chưa thêm khung giờ cố định, bạn có thể tự chọn ngày và giờ bên dưới."));

                modal(
                  t("Đặt lịch với ") + group.supervisor_name,
                  () =>
                    description(note.general_schedule_note || t("Giảng viên chưa công bố lịch rảnh.")) +
                    slotsHtml +
                    form(
                      '<div class="form-grid">' +
                        dateField(t("Bắt đầu"), "startTime") +
                        dateField(t("Kết thúc"), "endTime") +
                        "</div>" +
                        select(t("Hình thức"), "meetingMode", [
                          ["OFFLINE", t("Trực tiếp")],
                          ["ONLINE", t("Trực tuyến")]
                        ]) +
                        field(t("Địa điểm hoặc đường dẫn"), "location", { max: 255 }) +
                        textarea(t("Nội dung trao đổi"), "content"),
                      t("Gửi yêu cầu"),
                      async (entry) => {
                        await post("/appointments", {
                          ...inputValues(entry),
                          topicId: group.topic_id,
                          lecturerId: group.supervisor_id
                        });
                        await done(t("Đã gửi yêu cầu lịch hẹn."));
                      }
                    )
                );

                if (slots.length) {
                  const dialog = document.querySelector("#dialog-content");
                  const startInput = dialog.querySelector('input[name="startTime"]');
                  const endInput = dialog.querySelector('input[name="endTime"]');
                  const chips = dialog.querySelectorAll(".slot-chip");
                  chips.forEach((chip) => {
                    chip.onclick = () => {
                      const slot = slots[Number(chip.dataset.slotIndex)];
                      startInput.value = String(slot.start_time).slice(0, 16);
                      endInput.value = String(slot.end_time).slice(0, 16);
                      chips.forEach((item) => {
                        const active = item === chip;
                        item.classList.toggle("active", active);
                        item.setAttribute("aria-pressed", String(active));
                      });
                    };
                  });
                }
              }
            )
          ),
        ""
      )
    : "";
  return (
    page(t("Đặt lịch hẹn"), t("Đặt hẹn với giảng viên hướng dẫn của nhóm, theo giờ Việt Nam."), book) +
    renderAppointmentsTable(rows, false)
  );
}
