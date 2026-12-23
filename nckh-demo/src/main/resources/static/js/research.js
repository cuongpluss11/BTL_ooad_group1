import { renderTopicSearch, renderTopicDetail } from "./forms/TopicSearchForm.js";
import { renderPeriodSchedule } from "./forms/PeriodScheduleForm.js";
import { renderStudentProfile } from "./forms/StudentProfileForm.js";
import { renderTopicRegistrations } from "./forms/TopicRegistrationForm.js";
import { renderTopicSupervision } from "./forms/TopicSupervisionForm.js";
import { renderApplicantApproval } from "./forms/ApplicantApprovalForm.js";
import { renderMyResearch, renderResearchWorkspace } from "./views/ResearchWorkspaceView.js";
import { renderReportTracking } from "./forms/ReportTrackingForm.js";
import { renderGradeAppealSubmission } from "./forms/GradeAppealSubmissionForm.js";
import { renderAppointmentBooking } from "./forms/AppointmentBookingForm.js";
import { renderAppointmentManagement } from "./forms/AppointmentManagementForm.js";
import { renderStudentResults } from "./views/EvaluationResultView.js";

export const researchViews = {
  topics: renderTopicSearch,
  topic: renderTopicDetail,
  periods: renderPeriodSchedule,
  profile: renderStudentProfile,
  registrations: renderTopicRegistrations,
  supervision: renderTopicSupervision,
  applicants: renderApplicantApproval,
  reports: renderMyResearch,
  workspace: renderResearchWorkspace,
  results: renderStudentResults,
  tracking: renderReportTracking,
  appeals: renderGradeAppealSubmission,
  booking: renderAppointmentBooking,
  appointments: renderAppointmentManagement
};
