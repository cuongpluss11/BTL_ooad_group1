import { renderTopicApproval } from "./forms/TopicApprovalForm.js";
import { renderDefenseEvaluation } from "./forms/DefenseEvaluationForm.js";
import { renderAppealResolution } from "./forms/AppealResolutionForm.js";
import { renderCouncilAssignment } from "./forms/CouncilAssignmentForm.js";
import { renderRegistrationShiftManagement } from "./forms/RegistrationShiftManagementForm.js";
import { renderUserAccounts, renderAccountAudit } from "./forms/UserAccountManagementForm.js";
import { renderNotificationInbox, renderAnnouncements } from "./views/NotificationView.js";
import {
  renderErrorReport,
  renderErrorReportManagement,
  renderSystemConfig
} from "./forms/SystemConfigAndErrorForm.js";
import { renderPeriodReport } from "./views/PeriodReportStatisticalView.js";

export const oversightViews = {
  approvals: renderTopicApproval,
  defense: renderDefenseEvaluation,
  review: renderAppealResolution,
  councils: renderCouncilAssignment,
  shifts: renderRegistrationShiftManagement,
  accounts: renderUserAccounts,
  audit: renderAccountAudit,
  notifications: renderNotificationInbox,
  announcements: renderAnnouncements,
  reportError: renderErrorReport,
  errorReports: renderErrorReportManagement,
  configs: renderSystemConfig,
  summary: renderPeriodReport
};
