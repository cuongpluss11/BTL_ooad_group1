import { t } from "../i18n.js";
import { api, get, parseJson } from "../api.js";
import {
  h,
  url,
  state,
  has,
  date,
  badge,
  page,
  table,
  btnLink,
  action,
  description,
  inline,
  modal,
  form,
  textarea,
  inputValues,
  done
} from "../ui.js";
import { registrationTopicHeading } from "../components/topicDisplay.js";

export function renderAdmissionCriteria(detail) {
  const years = parseJson(detail.eligible_study_years, []);
  const rows = [];
  if (detail.minimum_gpa != null) rows.push(t("GPA tối thiểu") + " · " + detail.minimum_gpa);
  if (years.length) rows.push(t("Năm học được tuyển") + " · " + years.join(", "));
  return rows.length ? "<ul>" + rows.map((row) => "<li>" + h(row) + "</li>").join("") + "</ul>" : "";
}

export function renderEligibilityWarning(eligibility) {
  if (!eligibility?.warnings.length) return "";
  const { warnings, studyYear } = eligibility;
  return (
    '<div class="eligibility-warning" role="status"><strong>' +
    h(t("Bạn chưa đủ điều kiện theo tiêu chí của đề tài.")) +
    "</strong><ul>" +
    warnings.map((message) => "<li>" + h(t(message)) + "</li>").join("") +
    "</ul>" +
    (studyYear == null ? "" : description(t("Năm học hiện tại") + " · " + studyYear)) +
    "</div>"
  );
}

export function renderRegistrationNotice(eligibility) {
  if (!eligibility?.blockedReason) return "";
  return (
    '<div class="eligibility-warning" role="status">' +
    description(t(eligibility.blockedReason)) +
    btnLink(t("Đăng ký của tôi"), "#registrations") +
    "</div>"
  );
}

export function renderRegistrationAction(detail, topicId, login) {
  const register = async () => {
    if (!state.actor) {
      login();
      return;
    }
    const path = "/registrations/topics/" + url(topicId);
    const key = crypto.randomUUID();
    const open = (eligibility) => {
      if (eligibility.blockedReason) {
        modal(t("Đăng ký đề tài"), () => renderRegistrationNotice(eligibility));
        return;
      }
      const exception = eligibility.warnings.length > 0;
      modal(t("Đăng ký đề tài"), () => {
        const prompt = description(t("Gửi hồ sơ hiện tại của bạn cho giảng viên hướng dẫn?"));
        const reason = exception
          ? description(
              t("Hãy chia sẻ nguyện vọng, lý do bạn muốn tham gia và cách bạn dự định đáp ứng yêu cầu của đề tài.")
            ) + textarea(t("Nguyện vọng đăng ký ngoại lệ"), "exceptionReason", "", true, 2000)
          : "";
        return form(
          prompt + renderEligibilityWarning(eligibility) + reason,
          t(exception ? "Gửi đăng ký ngoại lệ" : "Gửi đăng ký"),
          async (element) => {
            try {
              await api(path, { method: "POST", key, body: inputValues(element) });
              await done(t("Đã gửi đăng ký đề tài."));
            } catch (error) {
              if (error.status === 409 || (error.status === 422 && !exception)) {
                const latest = await get(path + "/eligibility");
                if (latest.blockedReason || (error.status === 422 && latest.warnings.length)) {
                  open(latest);
                  return;
                }
              }
              throw error;
            }
          }
        );
      });
    };
    open(await get(path + "/eligibility"));
  };
  return detail.is_registration_open &&
    detail.status === "APPROVED" &&
    !detail.eligibility?.blockedReason &&
    (!state.actor || has("STUDENT"))
    ? action(t(detail.eligibility?.warnings.length ? "Đăng ký ngoại lệ" : "Đăng ký đề tài"), register, "")
    : "";
}

export function renderTopicRegistrations({ arg, data: rows }) {
  const selected = rows.find((row) => row.registration_id === arg);
  const controls = inline(
    selected ? btnLink(t("Tất cả hồ sơ"), "#registrations") : "",
    btnLink(t("Tra cứu đề tài"), "#topics", "")
  );
  return (
    page(t("Đăng ký của tôi"), t("Theo dõi tình trạng hồ sơ đã nộp."), controls) +
    table(
      [t("Đề tài"), t("Ngày gửi"), t("Trạng thái"), t("Phản hồi")],
      (selected ? [selected] : rows).map((row) => [
        registrationTopicHeading(row),
        date(row.registered_at),
        inline(
          badge(row.status),
          row.exception_reason ? '<span class="pill neutral">' + h(t("Ngoại lệ")) + "</span>" : ""
        ),
        (row.review_note ? '<p class="workspace-text">' + h(row.review_note) + "</p>" : "") +
          (row.rejection_or_cancel_reason ? "<p>" + h(t(row.rejection_or_cancel_reason)) + "</p>" : "") +
          (row.exception_reason
            ? "<details><summary>" +
              h(t("Nguyện vọng đăng ký ngoại lệ")) +
              '</summary><p class="workspace-text">' +
              h(row.exception_reason) +
              "</p></details>"
            : "") +
          (row.status === "APPROVED"
            ? btnLink(t("Mở đề tài"), "#workspace/" + url(row.topic_id))
            : row.review_note || row.rejection_or_cancel_reason || row.exception_reason
              ? ""
              : "—")
      ])
    )
  );
}
