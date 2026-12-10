import { t } from "../i18n.js";
import { get, post } from "../api.js";
import {
  h,
  url,
  badge,
  page,
  panel,
  action,
  form,
  select,
  inputValues,
  done,
  confirmAction,
  empty,
  info
} from "../ui.js";

export async function renderPeriodReport({ arg = "" } = {}) {
  const periods = await get("/periods");
  if (!periods.length)
    return (
      page(t("Tổng hợp đợt NCKH"), t("Tổng hợp số liệu và chốt trạng thái đợt nghiên cứu.")) +
      empty(t("Chưa có đợt nghiên cứu đã công bố."))
    );
  const selectedId = periods.some((p) => p.period_id === arg) ? arg : periods[0].period_id;
  const data = await get("/periods/" + url(selectedId) + "/summary");
  const picker = form(
    select(
      t("Chọn đợt nghiên cứu"),
      "periodId",
      periods.map((p) => [p.period_id, p.period_name + " (" + p.academic_year + ")"]),
      { value: selectedId }
    ),
    t("Xem tổng hợp"),
    (element) => {
      location.hash = "#summary/" + url(inputValues(element).periodId);
    },
    "filter"
  );
  const finalizeBtn = data.can_summarize
    ? action(
        t("Chốt tổng hợp đợt"),
        () =>
          confirmAction(
            t("Chốt tổng hợp đợt nghiên cứu"),
            t("Chuyển đợt sang trạng thái Đã tổng hợp (SUMMARIZED)? Thao tác này không thể hoàn tác."),
            async () => {
              await post("/periods/" + url(selectedId) + "/summarize");
              await done(t("Đã tổng hợp đợt nghiên cứu."));
            },
            t("Chốt tổng hợp đợt")
          ),
        ""
      )
    : "";
  return (
    page(t("Tổng hợp đợt NCKH"), t("Xem số liệu tổng hợp và chốt trạng thái kết thúc đợt nghiên cứu."), finalizeBtn) +
    panel(picker) +
    panel(
      '<div class="section-bar"><div><h2>' +
        h(data.period.period_name) +
        '</h2><p class="subtle">' +
        h(t("Năm học")) +
        " " +
        h(data.period.academic_year) +
        "</p></div>" +
        badge(data.period.status) +
        "</div>" +
        info([
          [t("Tổng số đề tài"), h(data.total_topics)],
          [t("Đề tài đã chấm nghiệm thu"), h(data.evaluated_topics)],
          [
            t("Đề tài đang thực hiện / nghiệm thu"),
            h((data.in_progress_topics ?? 0) + (data.under_evaluation_topics ?? 0))
          ],
          [t("Đề tài đang phúc khảo"), h(data.under_appeal_topics)],
          [
            t("Điểm nghiệm thu trung bình"),
            data.average_defense_score == null ? "—" : h(data.average_defense_score) + " / 10"
          ],
          [t("Sinh viên tham gia"), h(data.active_students)],
          [t("Báo cáo đã nộp"), h(data.submitted_reports)],
          [t("Đơn phúc khảo chưa xử lý"), h(data.open_appeals)]
        ])
    )
  );
}
