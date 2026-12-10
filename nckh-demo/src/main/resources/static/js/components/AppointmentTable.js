import { t } from "../i18n.js";
import { post } from "../api.js";
import { h, url, date, parseDate, badge, table, inline, action, confirmAction, reasonAction } from "../ui.js";

export function renderAppointmentsTable(rows, lecturer) {
  const endpoint = (row, actionName) => "/appointments/" + url(row.appointment_id) + "/" + actionName;
  return table(
    [
      t("Đề tài"),
      lecturer ? t("Sinh viên") : t("Giảng viên"),
      t("Thời gian"),
      t("Nội dung"),
      t("Trạng thái"),
      t("Thao tác")
    ],
    rows.map((row) => [
      h(row.title),
      h(lecturer ? row.student_name : row.lecturer_name),
      date(row.start_time) + "<br>" + date(row.end_time),
      h(row.discussion_content) + '<br><small class="subtle">' + h(row.location_or_meeting_link) + "</small>",
      badge(row.status) + (row.rejection_reason ? "<br>" + h(row.rejection_reason) : ""),
      row.status === "CONFIRMED"
        ? action(
            t("Hủy lịch"),
            () => reasonAction(t("Hủy lịch hẹn"), (reason) => post(endpoint(row, "cancel"), reason)),
            "danger small"
          )
        : row.status === "PENDING" && lecturer
          ? inline(
              parseDate(row.start_time) > new Date()
                ? action(
                    t("Xác nhận"),
                    () =>
                      confirmAction(
                        t("Xác nhận lịch hẹn"),
                        t("Chấp nhận lịch hẹn với ") + row.student_name + "?",
                        () => post(endpoint(row, "confirm")),
                        t("Xác nhận")
                      ),
                    "small"
                  )
                : "",
              action(
                t("Từ chối"),
                () => reasonAction(t("Từ chối lịch hẹn"), (reason) => post(endpoint(row, "reject"), reason)),
                "danger small"
              )
            )
          : ""
    ])
  );
}
