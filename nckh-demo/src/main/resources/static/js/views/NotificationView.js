import { t } from "../i18n.js";
import { get, post } from "../api.js";
import {
  h,
  url,
  date,
  page,
  panel,
  table,
  action,
  btnLink,
  modal,
  form,
  field,
  textarea,
  select,
  inputValues,
  done,
  confirmAction,
  empty,
  state,
  has
} from "../ui.js";

const legacyTargets = {
  "Có đăng ký đề tài mới": "#applicants",
  "Đăng ký đề tài được chấp thuận": "#registrations",
  "Đăng ký đề tài bị từ chối": "#registrations",
  "Đã hủy phân công": "#registrations",
  "Đề tài đã đủ chỉ tiêu": "#registrations",
  "Đề xuất nghiên cứu mới": "#approvals",
  "Đề tài đã được phê duyệt": "#supervision",
  "Đề tài bị từ chối": "#supervision",
  "Đã công bố đợt nghiên cứu": "#periods",
  "Đợt nghiên cứu đã tổng hợp": "#periods",
  "Đã lên lịch ca đăng ký": "#periods",
  "Ca đăng ký đã mở": "#topics",
  "Ca đăng ký đã đóng": "#shifts",
  "Có báo cáo nghiên cứu mới": "#tracking",
  "Báo cáo đã được nhận xét": "#reports",
  "Nhắc nộp báo cáo quá hạn": "#reports",
  "Có đơn phúc khảo mới": "#councils/APPEAL",
  "Đã có kết quả phúc khảo": "#appeals",
  "Yêu cầu lịch hẹn mới": "#appointments",
  "Báo cáo lỗi hệ thống mới": "#errorReports",
  "Báo cáo lỗi đã được xử lý": "#reportError",
  "Báo cáo lỗi bị từ chối": "#reportError",
  "Cảnh báo đăng nhập": "#audit",
  "Cảnh báo truy cập bị từ chối": "#audit",
  "Phát hiện tệp mã độc": "#audit",
  "Lỗi đồng bộ Hệ thống Khoa": "#shifts"
};

export function notificationTarget(row) {
  if (row.target_path === "#notifications") return "#notifications/" + url(row.notification_id);
  if (/^#[a-zA-Z]+(?:\/[\w-]+){0,2}$/.test(row.target_path ?? "")) return row.target_path;
  if (row.research_topic_id) {
    return "#workspace/" + url(row.research_topic_id) + (row.research_chat_message_id ? "/chat" : "/announcements");
  }
  if (row.title === "Ca đăng ký đã bị hủy") return has("STUDENT") ? "#registrations" : "#applicants";
  if (Object.hasOwn(legacyTargets, row.title)) return legacyTargets[row.title];
  if (row.title?.includes("lịch hẹn") || row.title?.startsWith("Lịch hẹn"))
    return has("STUDENT") ? "#booking" : "#appointments";
  return "#notifications/" + url(row.notification_id);
}

export function renderNotificationInbox({ arg, data: rows }) {
  state.unread = rows.filter((row) => !row.read_at).length;
  const selected = rows.find((row) => row.notification_id === arg);
  if (selected && !selected.read_at) {
    post("/notifications/" + url(selected.notification_id) + "/read")
      .then(() => {
        selected.read_at = new Date().toISOString();
        state.unread = Math.max(0, state.unread - 1);
      })
      .catch(() => {});
  }
  const displayed = selected ? [selected] : rows;
  return (
    page(
      t("Hộp thông báo"),
      state.unread
        ? t("Thông báo chưa đọc: {count}", { count: state.unread })
        : t("Bạn đã đọc tất cả thông báo hiện có."),
      selected ? btnLink(t("Hộp thông báo"), "#notifications") : ""
    ) +
    (displayed.length
      ? panel(
          displayed
            .map((row) => {
              const target = notificationTarget(row);
              const self = target === "#notifications" || target.startsWith("#notifications/");
              const href = self ? "#notifications/" + url(row.notification_id) : target;
              const openLabel = t(
                row.research_chat_message_id ? "Mở hội thoại" : self ? "Xem nội dung" : "Mở mục liên quan"
              );
              const open =
                self && selected
                  ? ""
                  : row.read_at
                    ? btnLink(openLabel, href) + " "
                    : action(openLabel, async () => {
                        await post("/notifications/" + url(row.notification_id) + "/read");
                        location.hash = href;
                      }) + " ";
              const statusPill = row.read_at
                ? '<span class="pill neutral">' + h(t("Đã đọc")) + "</span>"
                : '<span class="pill positive">' + h(t("Chưa đọc")) + "</span>";
              return (
                '<article class="entry' +
                (row.read_at ? "" : " entry-unread") +
                '"><div class="section-bar"><h3>' +
                h(t(row.title)) +
                " " +
                statusPill +
                '</h3><small class="subtle">' +
                date(row.sent_at) +
                "</small></div><p>" +
                h(row.content) +
                "</p>" +
                open +
                (row.read_at
                  ? ""
                  : action(t("Đánh dấu đã đọc"), async () => {
                      await post("/notifications/" + url(row.notification_id) + "/read");
                      await done();
                    })) +
                "</article>"
              );
            })
            .join("")
        )
      : empty(t("Bạn chưa có thông báo mới nào.")))
  );
}

export async function renderAnnouncements() {
  const rows = await get("/notifications/sent");
  const roleGroups = [
    ["STUDENT", t("Sinh viên")],
    ["LECTURER", t("Giảng viên")],
    ["COUNCIL_MEMBER", t("Thành viên hội đồng")],
    ["DEAN", t("Trưởng khoa")],
    ["ADMIN", t("Quản trị viên")]
  ];
  const create = action(
    t("Gửi thông báo"),
    () =>
      modal(t("Gửi thông báo chung"), () =>
        form(
          field(t("Tiêu đề"), "title", { max: 200 }) +
            textarea(t("Nội dung"), "content") +
            select(t("Nhóm người nhận (bỏ trống để gửi toàn hệ thống)"), "targetRoles", roleGroups, {
              multiple: true,
              required: false
            }) +
            select(t("Kênh gửi"), "channel", [
              ["BOTH", t("Web và email")],
              ["WEB", t("Chỉ web")],
              ["EMAIL", t("Chỉ email")]
            ]),
          t("Gửi thông báo"),
          async (element) => {
            const values = new FormData(element);
            const targetRoles = values.getAll("targetRoles").filter(Boolean);
            await post("/notifications", {
              title: values.get("title"),
              content: values.get("content"),
              channel: values.get("channel"),
              targetRoles: targetRoles.length ? targetRoles : null
            });
            await done(t("Đã đưa thông báo vào hàng đợi."));
          }
        )
      ),
    ""
  );
  return (
    page(t("Thông báo chung"), t("Soạn, gửi theo nhóm người dùng và thu hồi thông báo trên cổng nghiên cứu."), create) +
    table(
      [t("Tiêu đề"), t("Thời gian"), t("Trạng thái"), t("Thao tác")],
      rows.map((row) => [
        h(row.title),
        date(row.sent_at),
        row.is_revoked
          ? '<span class="pill neutral">' + h(t("Đã thu hồi")) + "</span>"
          : '<span class="pill positive">' + h(t("Đã gửi")) + "</span>",
        row.is_revoked
          ? ""
          : action(
              t("Thu hồi"),
              () =>
                confirmAction(
                  t("Thu hồi thông báo"),
                  t("Gỡ thông báo khỏi hộp thư web?"),
                  () => post("/notifications/" + url(row.notification_id) + "/revoke"),
                  t("Thu hồi")
                ),
              "danger small"
            )
      ])
    )
  );
}
