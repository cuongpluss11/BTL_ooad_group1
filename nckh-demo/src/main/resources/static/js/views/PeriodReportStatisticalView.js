import { t } from "../i18n.js";
import { fileLink, get, post } from "../api.js";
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
  info,
  toast
} from "../ui.js";

function renderStatusChart(data) {
  const series = [
    [t("Chờ phê duyệt"), data.pending_topics ?? 0, "#94a3b8"],
    [t("Đã duyệt / mở ĐK"), data.approved_topics ?? 0, "#3b82f6"],
    [t("Đang thực hiện"), data.in_progress_topics ?? 0, "#0284c7"],
    [t("Đang nghiệm thu"), data.under_evaluation_topics ?? 0, "#d97706"],
    [t("Đã đánh giá"), data.evaluated_topics ?? 0, "#16a34a"],
    [t("Đang phúc khảo"), data.under_appeal_topics ?? 0, "#ea580c"],
    [t("Từ chối"), data.rejected_topics ?? 0, "#dc2626"]
  ];
  const maxVal = Math.max(1, ...series.map(([, count]) => count));
  const rowHeight = 32;
  const svgHeight = series.length * rowHeight + 16;
  const bars = series
    .map(([label, count, color], idx) => {
      const y = 8 + idx * rowHeight;
      const barWidth = Math.round((count / maxVal) * 260);
      return (
        '<text x="0" y="' +
        (y + 18) +
        '" class="chart-label">' +
        h(label) +
        '</text><rect x="175" y="' +
        (y + 4) +
        '" width="' +
        Math.max(barWidth, count > 0 ? 6 : 0) +
        '" height="18" rx="4" fill="' +
        color +
        '"></rect><text x="' +
        (183 + barWidth) +
        '" y="' +
        (y + 18) +
        '" class="chart-value">' +
        h(count) +
        "</text>"
      );
    })
    .join("");
  return (
    '<div class="report-chart-wrap"><h3>' +
    h(t("Biểu đồ phân bố trạng thái đề tài")) +
    '</h3><svg class="report-chart" viewBox="0 0 490 ' +
    svgHeight +
    '" role="img" aria-label="' +
    h(t("Biểu đồ phân bố trạng thái đề tài")) +
    '">' +
    bars +
    "</svg></div>"
  );
}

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
  const metricOptions = [
    ["topics", t("Phân bố đề tài")],
    ["scores", t("Điểm nghiệm thu trung bình")],
    ["students", t("Sinh viên tham gia")],
    ["reports", t("Báo cáo đã nộp")],
    ["appeals", t("Đơn phúc khảo")]
  ];
  const exportForm = form(
    '<fieldset class="study-year-options"><legend>' +
      h(t("Chỉ tiêu thống kê xuất báo cáo")) +
      "</legend>" +
      metricOptions
        .map(
          ([key, label]) =>
            '<label><input type="checkbox" name="metrics" value="' + key + '" checked> ' + h(label) + "</label>"
        )
        .join("") +
      "</fieldset>" +
      select(
        t("Định dạng xuất file"),
        "format",
        [
          ["csv", "CSV (Excel)"],
          ["json", "JSON"]
        ],
        { value: "csv" }
      ),
    t("Xuất báo cáo"),
    (element) => {
      const fd = new FormData(element);
      const metrics = fd.getAll("metrics");
      if (!metrics.length) {
        toast(t("Vui lòng chọn ít nhất một chỉ tiêu thống kê."), true);
        return;
      }
      const params = new URLSearchParams();
      params.set("format", fd.get("format") || "csv");
      metrics.forEach((m) => params.append("metrics", m));
      window.location.href = fileLink("/periods/" + url(selectedId) + "/report?" + params.toString());
      toast(t("Đang tải xuống báo cáo đợt NCKH."));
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
    page(t("Tổng hợp đợt NCKH"), t("Xem số liệu tổng hợp, biểu đồ, xuất báo cáo và chốt kết thúc đợt nghiên cứu."), finalizeBtn) +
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
        ]) +
        renderStatusChart(data)
    ) +
    panel("<h3>" + h(t("Xuất báo cáo thống kê")) + "</h3>" + exportForm)
  );
}
