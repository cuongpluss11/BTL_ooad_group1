import { t } from "../i18n.js";
import { api, get, post, put, multipart } from "../api.js";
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
  textarea,
  select,
  upload,
  inputValues,
  done,
  reasonAction,
  description,
  state,
  attachmentLinks
} from "../ui.js";

const configDescriptions = {
  auth_failed_window_minutes: "Khoảng thời gian tính số lần đăng nhập sai (phút)",
  auth_max_failed_attempts: "Số lần đăng nhập sai trước khi khóa",
  auth_lockout_minutes: "Thời gian khóa đăng nhập (phút)"
};

export async function renderSystemConfig() {
  const rows = await get("/admin/configs");
  const edit = (row) =>
    action(
      t("Chỉnh sửa"),
      () =>
        modal(row.config_key, () =>
          form(
            description(row.description ?? "") +
              field(t("Giá trị cấu hình"), "value", {
                value: row.config_value,
                type: row.data_type === "INTEGER" ? "number" : "text",
                max: 255
              }),
            t("Lưu cấu hình"),
            async (element) => {
              await put("/admin/configs/" + url(row.config_key), inputValues(element));
              await done(t("Đã cập nhật cấu hình hệ thống."));
            }
          )
        ),
      "small"
    );
  return (
    page(t("Cấu hình hệ thống"), t("Điều chỉnh cấu hình vận hành. Mọi thay đổi đều được ghi nhật ký.")) +
    table(
      [t("Khóa tham số"), t("Kiểu dữ liệu"), t("Giá trị hiện hành"), t("Mô tả"), t("Thao tác")],
      rows.map((row) => [
        "<code>" + h(row.config_key) + "</code>",
        h(row.data_type),
        "<strong>" + h(row.config_value) + "</strong>",
        h(t(configDescriptions[row.config_key] ?? row.description ?? "—")),
        edit(row)
      ])
    )
  );
}

export async function renderErrorReport() {
  const fields =
    field(t("Email liên hệ"), "senderEmail", { type: "email", max: 150, required: !state.actor }) +
    field(t("Tiêu đề lỗi"), "title", { max: 200 }) +
    textarea(t("Mô tả chi tiết lỗi"), "errorDescription") +
    (state.actor ? upload(t("Tệp minh chứng (tùy chọn · tối đa 10 MB)"), false, ".pdf,.png,.jpg,.jpeg,.zip") : "");
  const submitForm = form(fields, t("Gửi báo cáo lỗi"), async (element) => {
    const { file, senderEmail, title, errorDescription } = inputValues(element);
    const payload = { senderEmail: senderEmail || null, title, errorDescription };
    if (file && file.size > 0) {
      await api("/error-reports", { method: "POST", body: multipart(payload, file) });
    } else {
      await post("/error-reports", payload);
    }
    element.reset();
    await done(t("Đã gửi báo cáo lỗi đến quản trị viên."));
  });
  return (
    page(t("Báo cáo lỗi hệ thống"), t("Gửi phản ánh sự cố kỹ thuật, kể cả khi chưa đăng nhập.")) + panel(submitForm)
  );
}

export function renderErrorReportManagement({ arg, data: rows }) {
  const query = new URLSearchParams(arg);
  const statusFilter = query.get("status") ?? "";
  const filters = form(
    select(t("Trạng thái"), "status", statusOptions("NEW", "IN_PROGRESS", "RESOLVED", "REJECTED"), {
      value: statusFilter,
      placeholder: t("Tất cả"),
      required: false
    }),
    t("Lọc"),
    (element) => {
      const value = inputValues(element).status;
      location.hash = "#errorReports" + (value ? "/" + url("status=" + value) : "");
    },
    "filter"
  );
  const controls = (row) => {
    const base = "/admin/error-reports/" + url(row.report_id);
    const items = [];
    if (row.attachment_file_id)
      items.push(attachmentLinks(t("Tệp đính kèm"), base + "/files/" + url(row.attachment_file_id)));
    if (row.status === "NEW") {
      items.push(
        action(
          t("Tiếp nhận"),
          async () => {
            await post(base + "/take");
            await done(t("Đã tiếp nhận báo cáo lỗi."));
          },
          "small"
        )
      );
    }
    if (["NEW", "IN_PROGRESS"].includes(row.status)) {
      items.push(
        action(
          t("Giải quyết"),
          () =>
            modal(t("Giải quyết báo cáo lỗi"), () =>
              form(textarea(t("Kết quả xử lý"), "resolution"), t("Đánh dấu đã giải quyết"), async (element) => {
                await post(base + "/resolve", inputValues(element));
                await done(t("Đã cập nhật kết quả xử lý."));
              })
            ),
          "small"
        )
      );
      items.push(
        action(
          t("Từ chối"),
          () => reasonAction(t("Từ chối báo cáo lỗi"), (reason) => post(base + "/reject", reason)),
          "danger small"
        )
      );
    }
    return inline(...items);
  };
  return (
    page(t("Xử lý báo cáo lỗi"), t("Tiếp nhận, xử lý hoặc từ chối báo cáo lỗi từ người dùng.")) +
    panel(filters) +
    table(
      [t("Tiêu đề và mô tả"), t("Người gửi"), t("Thời gian"), t("Trạng thái"), t("Thao tác")],
      rows.map((row) => [
        "<strong>" +
          h(row.title) +
          '</strong><br><small class="subtle">' +
          h(row.error_description) +
          "</small>" +
          (row.admin_resolution
            ? "<br><small>" + h(t("Kết quả xử lý")) + ": " + h(row.admin_resolution) + "</small>"
            : "") +
          (row.rejection_reason ? "<br><small>" + h(t("Lý do")) + ": " + h(row.rejection_reason) + "</small>" : ""),
        h(row.reporter_name ?? t("Khách ẩn danh")) + '<br><small class="subtle">' + h(row.sender_email) + "</small>",
        date(row.created_at),
        badge(row.status),
        controls(row)
      ])
    )
  );
}
