import { t } from "../i18n.js";
import { monthCalendar } from "../components/MonthCalendar.js";
import { post } from "../api.js";
import {
  h,
  has,
  date,
  badge,
  page,
  table,
  inline,
  action,
  modal,
  form,
  field,
  inputValues,
  done,
  empty,
  info,
  dateField
} from "../ui.js";

export const periodMilestones = [
  ["proposal_start_date", "Bắt đầu nhận đề xuất"],
  ["proposal_end_date", "Hạn đề xuất"],
  ["approval_end_date", "Hạn phê duyệt"],
  ["registration_start_date", "Bắt đầu đăng ký"],
  ["registration_end_date", "Hạn đăng ký"],
  ["report_deadline", "Hạn báo cáo"],
  ["defense_date", "Nghiệm thu"],
  ["result_publish_date", "Công bố điểm"]
];

export function renderPeriodBadges(period) {
  const phase = badge(period.status);
  if (period.status !== "REGISTRATION_OPEN") return phase;
  const shifts = period.registration_shifts ?? [];
  const status = ["OPEN", "UPCOMING", "CLOSED", "CANCELLED"].find((value) =>
    shifts.some((shift) => shift.status === value)
  );
  return phase + badge(status ?? "NO_REGISTRATION_SHIFT");
}

export function renderPeriodSchedule({ data: period }) {
  const create = has("DEAN")
    ? action(
        t("Công bố đợt"),
        () =>
          modal(t("Công bố đợt nghiên cứu"), () =>
            form(
              field(t("Tên đợt"), "name", { max: 150 }) +
                field(t("Năm học"), "academicYear", { value: "2026–2027", max: 32 }) +
                '<div class="form-grid">' +
                dateField(t("Bắt đầu nhận đề xuất"), "proposalStart") +
                dateField(t("Hạn đề xuất"), "proposalEnd") +
                dateField(t("Hạn phê duyệt"), "approvalEnd") +
                dateField(t("Bắt đầu đăng ký"), "registrationStart") +
                dateField(t("Hạn đăng ký"), "registrationEnd") +
                dateField(t("Hạn báo cáo"), "reportDeadline") +
                dateField(t("Ngày nghiệm thu"), "defenseDate") +
                dateField(t("Công bố kết quả"), "resultPublishDate") +
                "</div>",
              t("Công bố"),
              async (element) => {
                await post("/periods", inputValues(element));
                await done(t("Đã công bố đợt nghiên cứu."));
              }
            )
          ),
        ""
      )
    : "";
  const header = page(t("Lịch NCKH"), t("Các mốc của đợt hiện hành theo giờ Việt Nam (UTC+7)."), create);
  if (!period) return header + empty(t("Chưa có đợt nghiên cứu đã công bố."));
  const shifts = period.registration_shifts ?? [];
  return (
    header +
    '<div class="month-layout"><div>' +
    '<section class="panel period-panel"><div class="section-bar"><div><h2>' +
    h(period.period_name) +
    '</h2><p class="subtle">' +
    h(t("Năm học")) +
    " " +
    h(period.academic_year) +
    "</p></div>" +
    inline(renderPeriodBadges(period)) +
    "</div>" +
    info(periodMilestones.map(([key, label]) => [t(label), date(period[key])])) +
    "</section>" +
    '<div class="section-bar"><h2>' +
    h(t("Ca đăng ký")) +
    "</h2></div>" +
    (shifts.length
      ? table(
          [t("Tên ca"), t("Mở theo lịch"), t("Đóng theo lịch"), t("Trạng thái")],
          shifts.map((shift) => [
            h(shift.shift_name),
            date(shift.open_time),
            date(shift.close_time),
            badge(shift.status)
          ])
        )
      : empty(t("Chưa có ca đăng ký"))) +
    "</div>" +
    monthCalendar([
      ...periodMilestones.map(([key, label]) => [
        period[key],
        t(label),
        key.includes("start") ? "opening" : key.includes("end") || key.includes("deadline") ? "closing" : "milestone"
      ]),
      ...shifts
        .filter((shift) => shift.status !== "CANCELLED")
        .flatMap((shift) => [
          [shift.open_time, t("Mở theo lịch") + " · " + shift.shift_name, "opening"],
          [shift.close_time, t("Đóng theo lịch") + " · " + shift.shift_name, "closing"]
        ])
    ]) +
    "</div>"
  );
}
