import { t } from "../i18n.js";
import { fileLink, get, post, parseJson, requestMultipart } from "../api.js";
import {
  h,
  url,
  page,
  panel,
  info,
  action,
  form,
  field,
  textarea,
  upload,
  inputValues,
  done,
  downloadLink,
  inline,
  modal
} from "../ui.js";

const arrayValues = (str) =>
  String(str ?? "")
    .split(",")
    .map((item) => item.trim())
    .filter(Boolean);

export async function renderStudentProfile() {
  const row = await get("/profile");
  const sync = action(
    t("Đồng bộ từ Nhà trường"),
    async () => {
      const profile = await post("/profile/sync");
      await done(t(profile.warning ?? "Đã đồng bộ thông tin học vụ."));
    },
    ""
  );
  const cv = row.cv_file_id ? "/profile/cv/" + url(row.cv_file_id) : null;
  const cvActions = cv
    ? inline(
        action(t("Xem trước CV"), () =>
          modal(
            t("Xem trước CV"),
            () =>
              '<iframe class="cv-preview" src="' +
              h(fileLink(cv + "/preview")) +
              '" title="' +
              h(t("Xem trước CV")) +
              '"></iframe>' +
              downloadLink(t("Tải CV"), cv)
          )
        ),
        downloadLink(t("Tải CV"), cv)
      )
    : t("Chưa tải lên");
  const edit = form(
    field(t("Số điện thoại"), "phoneNumber", { value: row.phone_number, required: false, max: 20 }) +
      field(t("Kỹ năng (phân cách bằng dấu phẩy)"), "skills", {
        value: parseJson(row.skills_json, []).join(", "),
        required: false
      }) +
      field(t("Hướng nghiên cứu quan tâm"), "researchInterests", {
        value: parseJson(row.research_interests_json, []).join(", "),
        required: false
      }) +
      textarea(t("Kinh nghiệm"), "experiences", row.experiences, false) +
      upload(t("CV tùy chọn · tối đa 5 MB"), false, ".pdf,.png,.jpg,.jpeg"),
    t("Lưu hồ sơ"),
    async (element) => {
      const values = inputValues(element);
      const data = {
        phoneNumber: values.phoneNumber,
        skills: arrayValues(values.skills),
        experiences: values.experiences,
        researchInterests: arrayValues(values.researchInterests)
      };
      await requestMultipart("/profile", data, values.file, "PUT");
      await done(t("Đã cập nhật hồ sơ."));
    }
  );
  return (
    page(t("Hồ sơ cá nhân"), t("Thông tin học vụ được cập nhật từ dữ liệu Nhà trường."), sync) +
    panel(
      info([
        [t("Sinh viên"), h(row.full_name)],
        [t("Mã sinh viên"), h(row.student_code)],
        [t("Lớp"), h(row.class_name ?? "—")],
        [t("Khóa"), h(row.academic_year ?? "—")],
        ["GPA", h(row.gpa ?? "—")],
        ["CPA", h(row.cpa ?? "—")],
        ["Email", h(row.email)],
        ["CV", cvActions]
      ])
    ) +
    panel("<h2>" + h(t("Thông tin tự khai")) + "</h2>" + edit)
  );
}
