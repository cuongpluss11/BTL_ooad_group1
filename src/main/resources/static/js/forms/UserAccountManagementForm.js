import { t } from "../i18n.js";
import { get, post, put } from "../api.js";
import {
  h,
  url,
  date,
  badge,
  statusOptions,
  page,
  panel,
  table,
  inline,
  action,
  modal,
  form,
  field,
  select,
  inputValues,
  done,
  reasonAction,
  roleNames,
  dateField
} from "../ui.js";

export async function renderUserAccounts({ arg }) {
  const query = new URLSearchParams(arg);
  const roles = Object.entries(roleNames).map(([code, name]) => [code, t(name)]);
  const rows = await get("/admin/accounts?" + query);
  const filters = form(
    field(t("Tên hoặc tài khoản"), "q", { value: query.get("q"), required: false }) +
      select(t("Vai trò"), "role", roles, { value: query.get("role"), placeholder: t("Tất cả"), required: false }) +
      select(t("Trạng thái"), "status", statusOptions("ACTIVE", "LOCKED"), {
        value: query.get("status"),
        placeholder: t("Tất cả"),
        required: false
      }),
    t("Lọc"),
    (element) => {
      location.hash = "#accounts/" + url(new URLSearchParams(inputValues(element)).toString());
    },
    "filter"
  );
  const controls = (row) => {
    const base = "/admin/accounts/" + url(row.account_id);
    const list = String(row.roles ?? "").split(",");
    const lock = row.status === "ACTIVE";
    return inline(
      action(t("Phân quyền"), () =>
        modal(t("Vai trò của ") + row.full_name, () =>
          form(
            select(t("Vai trò"), "roles", roles, { multiple: true, value: list }),
            t("Cập nhật vai trò"),
            async (element) => {
              const values = new FormData(element);
              await put(base + "/roles", { roles: values.getAll("roles") });
              await done();
            }
          )
        )
      ),
      action(
        lock ? t("Khóa ").trim() : t("Mở khóa"),
        () =>
          reasonAction((lock ? t("Khóa ") : t("Mở khóa ")) + row.username, (reason) =>
            post(base + (lock ? "/lock" : "/unlock"), reason)
          ),
        lock ? "danger small" : "secondary small"
      )
    );
  };
  return (
    page(t("Quản lý tài khoản"), t("Quản lý vai trò và trạng thái truy cập.")) +
    panel(filters) +
    table(
      [t("Tài khoản"), t("Vai trò"), t("Trạng thái"), t("Thao tác")],
      rows.map((row) => [
        "<strong>" +
          h(row.full_name) +
          '</strong><br><small class="subtle">' +
          h(row.username) +
          " · " +
          h(row.email) +
          "</small>",
        h(
          String(row.roles ?? "")
            .split(",")
            .map((role) => t(roleNames[role] ?? role))
            .join(" · ")
        ),
        badge(row.status),
        controls(row)
      ])
    )
  );
}

const auditLabels = {
  LOGIN_FAILED: "Đăng nhập thất bại",
  LOGIN_SUCCEEDED: "Đăng nhập thành công",
  ACCOUNT_LOCKED: "Khóa tài khoản",
  ACCOUNT_UNLOCKED: "Mở khóa tài khoản",
  TOPIC_APPROVED: "Phê duyệt đề tài",
  DEFENSE_SCORED: "Chấm nghiệm thu",
  DEFENSE_FINALIZED: "Chốt điểm nghiệm thu",
  APPEAL_FINALIZED: "Chốt phúc khảo",
  SHIFT_CLOSED: "Đóng ca",
  FILE_MALWARE_BLOCKED: "Chặn tệp mã độc",
  ANNOUNCEMENT_SENT: "Gửi thông báo",
  ANNOUNCEMENT_REVOKED: "Thu hồi thông báo",
  ACCESS_DENIED: "Từ chối quyền",
  OBJECT_ACCESS_DENIED: "Từ chối quyền đối tượng",
  UNAUTHENTICATED_ACCESS: "Truy cập chưa xác thực",
  FACULTY_SYNC_COMPLETED: "Đồng bộ Khoa thành công",
  FACULTY_SYNC_FAILED: "Lỗi đồng bộ Khoa",
  ERROR_REPORT_SUBMITTED: "Gửi báo cáo lỗi",
  ERROR_REPORT_TAKEN: "Tiếp nhận báo cáo lỗi",
  ERROR_REPORT_RESOLVED: "Giải quyết báo cáo lỗi",
  ERROR_REPORT_REJECTED: "Từ chối báo cáo lỗi",
  SYSTEM_CONFIG_UPDATED: "Cập nhật cấu hình hệ thống",
  PERIOD_SUMMARIZED: "Tổng hợp đợt NCKH",
  PERIOD_REPORT_EXPORTED: "Xuất báo cáo đợt NCKH",
  REPORT_ASSIGNMENT_CREATED: "Tạo mục báo cáo",
  REPORT_ASSIGNMENT_SUBMITTED: "Nộp tệp báo cáo",
  LOGIN_BLOCKED: "Chặn đăng nhập khi đang khóa",
  ACCOUNT_ROLES_UPDATED: "Đổi vai trò tài khoản",
  PROFILE_UPDATED: "Cập nhật hồ sơ sinh viên",
  ACADEMIC_PROFILE_SYNCED: "Đồng bộ học vụ",
  TOPIC_PROPOSED: "Đề xuất đề tài",
  TOPIC_UPDATED: "Cập nhật đề tài",
  TOPIC_REJECTED: "Từ chối đề tài",
  TOPIC_REGISTERED: "Đăng ký đề tài",
  TOPIC_GUIDANCE_REMOVED: "Xóa tài liệu hướng dẫn",
  PERIOD_PUBLISHED: "Công bố đợt nghiên cứu",
  PERIOD_PHASE_CHANGED: "Chuyển giai đoạn đợt",
  SHIFT_CREATED: "Tạo ca đăng ký",
  SHIFT_OPENED: "Mở ca",
  SHIFT_CANCELLED: "Hủy ca",
  SHIFT_TOPIC_UPDATED: "Sửa đề tài trong ca",
  COUNCIL_ASSIGNED: "Phân công hội đồng",
  APPEAL_SUBMITTED: "Gửi khiếu nại",
  APPEAL_SCORED: "Chấm phúc khảo",
  REPORT_SUBMITTED: "Nộp báo cáo",
  REPORT_EVALUATED: "Chấm báo cáo",
  REPORT_REMINDER_SENT: "Nhắc nộp báo cáo",
  RESEARCH_GROUP_MATERIAL_ADDED: "Thêm tài liệu cho nhóm",
  RESEARCH_GROUP_MATERIAL_REMOVED: "Gỡ tài liệu khỏi nhóm",
  FILE_UPLOADED: "Tải tệp lên",
  FILE_MISSING_AFTER_RESTORE: "Phát hiện thiếu tệp",
  ATTACHMENT_INTEGRITY_FAILED: "Phát hiện tệp bị hỏng",
  SCANNER_UNAVAILABLE: "Không quét được tệp",
  FACULTY_SYNC_REQUEUED: "Gửi lại danh sách sang Khoa",
  SYSTEM_FACULTY_SYNC_RECOVERED: "Khôi phục đồng bộ Khoa",
  SYSTEM_JOB_FALLBACK_RECOVERY: "Chạy bù việc bị gián đoạn"
};

export async function renderAccountAudit({ arg = "" } = {}) {
  const query = new URLSearchParams(arg);
  const qs = query.toString();
  const rows = await get("/admin/audit" + (qs ? "?" + qs : ""));
  const actions = Object.entries(auditLabels).map(([code, label]) => [code, t(label)]);
  const filters = form(
    select(t("Thao tác"), "action", actions, {
      value: query.get("action"),
      placeholder: t("Tất cả"),
      required: false
    }) +
      dateField(t("Từ thời điểm"), "from", false) +
      dateField(t("Đến thời điểm"), "to", false),
    t("Lọc"),
    (element) => {
      const values = inputValues(element);
      const next = new URLSearchParams();
      if (values.action) next.set("action", values.action);
      if (values.from) next.set("from", values.from);
      if (values.to) next.set("to", values.to);
      location.hash = "#audit" + (next.toString() ? "/" + url(next.toString()) : "");
    },
    "filter"
  );
  return (
    page(t("Nhật ký kiểm toán"), t("Nhật ký chỉ đọc. Điểm và nhận xét chuyên môn được ẩn với quản trị viên.")) +
    panel(filters) +
    table(
      [t("Thời gian"), t("Thao tác"), t("Tài khoản"), t("Kết quả"), t("Dữ liệu")],
      rows.map((row) => [
        date(row.timestamp),
        h(t(auditLabels[row.action_name] ?? row.action_name)) +
          '<br><small class="subtle">' +
          h(row.target_entity_name) +
          "</small>",
        h(row.username ?? row.actor_id ?? (row.actor_type === "UNAUTHENTICATED" ? t("Chưa đăng nhập") : t("Hệ thống"))),
        badge(row.outcome),
        row.new_data_value ? '<pre class="audit">' + h(JSON.stringify(row.new_data_value, null, 2)) + "</pre>" : "—"
      ])
    )
  );
}
