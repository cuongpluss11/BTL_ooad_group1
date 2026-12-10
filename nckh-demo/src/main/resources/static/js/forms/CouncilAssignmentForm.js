import { t } from "../i18n.js";
import { post } from "../api.js";
import {
  date,
  page,
  panel,
  table,
  inline,
  btnLink,
  action,
  modal,
  form,
  field,
  select,
  done,
  dateField,
  numberField
} from "../ui.js";
import { topicHeading, topicOptions } from "../components/topicDisplay.js";

export function renderCouncilAssignment({ arg, data }) {
  const type = arg === "APPEAL" ? "APPEAL" : "DEFENSE";
  const tabs = inline(
    btnLink(t("Hội đồng nghiệm thu"), "#councils", type === "DEFENSE" ? "small" : "secondary small"),
    btnLink(t("Hội đồng phúc khảo"), "#councils/APPEAL", type === "APPEAL" ? "small" : "secondary small")
  );
  const assign = data.topics.length
    ? action(
        t("Phân công"),
        () =>
          modal(t("Phân công hội đồng"), () =>
            form(
              select(t("Đề tài"), "topicId", topicOptions(data.topics), { placeholder: t("Chọn đề tài") }) +
                select(
                  t("Thành viên hội đồng"),
                  "memberIds",
                  data.members.map((row) => [row.account_id, row.full_name]),
                  { multiple: true }
                ) +
                (type === "DEFENSE"
                  ? '<div class="form-grid">' +
                    numberField(t("Thứ tự phiên"), "sessionOrder", "", 1, 1000, false) +
                    dateField(t("Giờ nghiệm thu (UTC+7)"), "defenseTime", false) +
                    "</div>" +
                    field(t("Phòng hoặc đường dẫn"), "roomOrLink", { required: false, max: 255 })
                  : ""),
              t("Lưu phân công"),
              async (element) => {
                const values = new FormData(element);
                await post("/councils/assignments", {
                  topicId: values.get("topicId"),
                  type,
                  memberIds: values.getAll("memberIds"),
                  sessionOrder: values.get("sessionOrder") ? Number(values.get("sessionOrder")) : null,
                  defenseTime: values.get("defenseTime") || null,
                  roomOrLink: values.get("roomOrLink") || null
                });
                await done(t("Đã phân công hội đồng."));
              }
            )
          ),
        ""
      )
    : "";
  return (
    page(
      t("Phân công hội đồng"),
      t("Phân công thành viên cho đề tài đủ điều kiện nghiệm thu hoặc phúc khảo."),
      assign
    ) +
    panel(tabs) +
    table(
      [t("Đề tài chưa phân công"), type === "DEFENSE" ? t("Mốc nghiệm thu") : t("Đơn phúc khảo")],
      data.topics.map((row) => [topicHeading(row), type === "DEFENSE" ? date(row.defense_date) : t("Chờ phân công")])
    )
  );
}
