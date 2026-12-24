import { t } from "../i18n.js";
import { get, post } from "../api.js";
import {
  h,
  url,
  date,
  badge,
  page,
  table,
  inline,
  action,
  modal,
  form,
  field,
  select,
  inputValues,
  done,
  confirmAction,
  reasonAction,
  info,
  dateField,
  numberField
} from "../ui.js";
import { topicOptions } from "../components/topicDisplay.js";

export function renderRegistrationShiftManagement({ data: [rows, periods, tasks] }) {
  const available = periods.filter((row) => ["PUBLISHED", "PROPOSAL_OPEN", "REGISTRATION_OPEN"].includes(row.status));
  const create = action(
    t("Tạo ca đăng ký"),
    () =>
      modal(t("Tạo ca đăng ký"), () =>
        form(
          select(
            t("Đợt nghiên cứu"),
            "periodId",
            available.map((row) => [row.period_id, row.period_name]),
            { placeholder: t("Chọn đợt") }
          ),
          t("Chọn giờ và đề tài"),
          async (element) => {
            const periodId = inputValues(element).periodId;
            const p = available.find((row) => row.period_id === periodId);
            const eligible = await get("/admin/periods/" + url(periodId) + "/eligible-topics");
            modal(
              t("Ca đăng ký · ") + p.period_name,
              () =>
                info([
                  [t("Bắt đầu đăng ký"), date(p.registration_start_date)],
                  [t("Hạn đăng ký"), date(p.registration_end_date)]
                ]) +
                "<br>" +
                form(
                  field(t("Tên ca"), "shiftName", { max: 150 }) +
                    '<div class="form-grid">' +
                    dateField(t("Mở ca (UTC+7)"), "openTime") +
                    dateField(t("Đóng ca (UTC+7)"), "closeTime") +
                    "</div>" +
                    numberField(t("Số sinh viên tối thiểu mỗi đề tài"), "minStudentQuota", 1, 1, 5) +
                    select(t("Đề tài (có thể thêm sau)"), "topicIds", topicOptions(eligible), {
                      multiple: true,
                      required: false
                    }),
                  t("Tạo ca"),
                  async (entry) => {
                    const data = new FormData(entry);
                    await post("/admin/shifts", {
                      periodId,
                      shiftName: data.get("shiftName"),
                      openTime: data.get("openTime"),
                      closeTime: data.get("closeTime"),
                      minStudentQuota: Number(data.get("minStudentQuota")),
                      topicIds: data.getAll("topicIds")
                    });
                    await done(t("Đã tạo ca đăng ký."));
                  }
                )
            );
          }
        )
      ),
    ""
  );
  const control = (row) => {
    if (!["OPEN", "UPCOMING"].includes(row.status)) return "";
    const path = "/admin/shifts/" + url(row.shift_id);
    return inline(
      action(t("Đề tài / chỉ tiêu"), async () => {
        const eligible = await get("/admin/periods/" + url(row.period_id) + "/eligible-topics");
        const optionsWithQuota = eligible.map((topic) => [
          topic.topic_id,
          (topic.topic_code ? topic.topic_code + " · " : "") +
            topic.title +
            " (" +
            topic.current_approved_students +
            "/" +
            topic.max_quota +
            " SV)"
        ]);
        modal(t("Đưa đề tài vào ca hoặc sửa chỉ tiêu"), () =>
          form(
            select(t("Đề tài"), "topicId", optionsWithQuota, { placeholder: t("Chọn đề tài") }) +
              numberField(t("Chỉ tiêu mới (tùy chọn)"), "maxQuota", "", 1, 5, false),
            t("Cập nhật"),
            async (element) => {
              const { topicId, maxQuota } = inputValues(element);
              await post(path + "/topics", { topicId, maxQuota: maxQuota ? Number(maxQuota) : null });
              await done();
            }
          )
        );
      }),
      row.status === "OPEN"
        ? action(t("Đóng ca"), () =>
            confirmAction(
              t("Đóng ca đăng ký"),
              t("Đóng ca, chốt các nhóm đủ số sinh viên và gửi danh sách sang Khoa?"),
              () => post(path + "/close"),
              t("Đóng ca")
            )
          )
        : "",
      action(
        t("Hủy ca"),
        () => reasonAction(t("Hủy ca đăng ký"), (reason) => post(path + "/cancel", reason)),
        "danger small"
      )
    );
  };
  return (
    page(t("Ca đăng ký"), t("Tạo ca, chỉnh chỉ tiêu và xem tình trạng gửi danh sách sang Khoa."), create) +
    table(
      [t("Ca đăng ký"), t("Lịch mở / đóng (UTC+7)"), t("Đề tài"), t("Trạng thái"), t("Thao tác")],
      rows.map((row) => [
        "<strong>" + h(row.shift_name) + '</strong><br><small class="subtle">' + h(row.period_name) + "</small>",
        date(row.open_time) + "<br>" + date(row.close_time),
        h(row.topic_count),
        badge(row.status),
        control(row)
      ])
    ) +
    '<div class="section-bar"><h2>' +
    h(t("Đồng bộ với Khoa")) +
    "</h2>" +
    action(t("Tải lại trạng thái"), () => done(t("Đã cập nhật trạng thái."))) +
    "</div>" +
    table(
      [t("Mã yêu cầu"), t("Trạng thái"), t("Số lần thử lại"), t("Lần tiếp theo"), t("Thao tác")],
      tasks.map((task) => [
        "<small>" + h(task.idempotency_key) + "</small>",
        badge(task.status),
        h(task.retry_count),
        date(task.next_retry_at),
        task.status === "FAILED_INTERVENTION_REQUIRED"
          ? action(t("Thử lại"), async () => {
              await post("/admin/faculty-sync/" + url(task.task_id) + "/retry");
              await done(t("Đã yêu cầu gửi lại sang Khoa."));
            })
          : ""
      ])
    )
  );
}
