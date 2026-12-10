import { t } from "../i18n.js";
import { action, modal, form, field, textarea, inputValues, done } from "../ui.js";

export function renderScoreAction(row, title, request, required = true) {
  return action(
    t("Nhập điểm"),
    () =>
      modal(title, () =>
        form(
          field(t("Điểm (0–10)"), "score", { type: "number", min: 0, max: 10, step: ".01", value: row.score }) +
            textarea(t("Nhận xét"), "comment", row.comment, required),
          t("Lưu phiếu điểm"),
          async (element) => {
            const { score, comment } = inputValues(element);
            await request({ score: Number(score), comment, version: row.version ?? null });
            await done(t("Đã lưu phiếu điểm."));
          }
        )
      ),
    "small"
  );
}
