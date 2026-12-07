import { t } from "../i18n.js";
import { get, post } from "../api.js";
import { url, page, action, modal, form, field, textarea, select, inputValues, done, description,
  dateField } from "../ui.js";
import { renderAppointmentsTable } from "../components/AppointmentTable.js";

export async function renderAppointmentBooking({ arg }) {
  const [rows, groups] = await Promise.all([get("/appointments"), get("/reports/groups")]);
  const selected = groups.find(row => row.topic_id === arg);
  const book = groups.length ? action(t("Đặt lịch hẹn"), () => modal(t("Chọn nhóm nghiên cứu"), () => form(
    select(t("Nhóm đề tài"), "topic", groups.map(row => [row.topic_id, row.title]), { value: selected?.topic_id ?? "" }),
    t("Tiếp tục"), async (element) => {
      const group = groups.find(row => row.topic_id === inputValues(element).topic);
      const note = await get("/appointments/schedule-note/" + url(group.supervisor_id));
      modal(t("Đặt lịch với ") + group.supervisor_name, () => description(note.general_schedule_note ?? t("Giảng viên chưa công bố lịch rảnh.")) +
        form('<div class="form-grid">' + dateField(t("Bắt đầu"), "startTime") + dateField(t("Kết thúc"), "endTime") + '</div>' +
          select(t("Hình thức"), "meetingMode", [["OFFLINE", t("Trực tiếp")], ["ONLINE", t("Trực tuyến")]]) +
          field(t("Địa điểm hoặc đường dẫn"), "location", { max: 255 }) + textarea(t("Nội dung trao đổi"), "content"),
          t("Gửi yêu cầu"), async (entry) => {
            await post("/appointments", { ...inputValues(entry), topicId: group.topic_id, lecturerId: group.supervisor_id });
            await done(t("Đã gửi yêu cầu lịch hẹn."));
          }));
    })), "") : "";
  return page(t("Đặt lịch hẹn"), t("Đặt hẹn với giảng viên hướng dẫn của nhóm, theo giờ Việt Nam."), book) + renderAppointmentsTable(rows, false);
}
