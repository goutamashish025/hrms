import { Routes } from '@angular/router';
import { Login } from './features/login/login';
import { Register } from './features/register/register';
import { Dashboard } from './features/dashboard/dashboard.component';
import { authGuard } from './guards/auth-guard';
import { LayoutComponent } from './layouts/layout/layout.component';
import { ApplyLeaveComponent } from './features/leave/apply-leave/apply-leave';
import { MyLeaves } from './features/leave/my-leaves/my-leaves';
import { Attendance } from './features/attendance/attendance';
import { ManagerRequests } from './features/manager-requests/manager-requests';
import { ApplyWfh } from './features/attendance/apply-wfh/apply-wfh';
import { MyRequests } from './features/requests/my-requests/my-requests';
import { TeamManagementComponent } from './features/team/team-management/team-management';
import { EmployeeDirectoryComponent } from './features/employee/employee-directory/employee-directory';
import { PayrollManagementComponent } from './features/payroll/payroll-management/payroll-management';
import { MyPayslipsComponent } from './features/payroll/my-payslips/my-payslips';
import { ShiftManagementComponent } from './features/shifts/shift-management/shift-management';
import { MyScheduleComponent } from './features/shifts/my-schedule/my-schedule';
import { DocumentVaultComponent } from './features/documents/document-vault/document-vault';
import { AssetManagementComponent } from './features/assets/asset-management/asset-management';
import { HelpdeskTicketsComponent } from './features/helpdesk/helpdesk-tickets/helpdesk-tickets';
import { EmployeeOnboardingComponent } from './features/employee/employee-onboarding/employee-onboarding';
import { ExitManagementComponent } from './features/lifecycle/exit-management/exit-management';
import { PerformanceReviewsComponent } from './features/performance/performance-reviews/performance-reviews';
import { RecruitmentBoardComponent } from './features/recruitment/recruitment-board/recruitment-board';
import { ExecutiveAnalyticsComponent } from './features/analytics/executive-analytics/executive-analytics';
import { ExpenseManagementComponent } from './features/expenses/expense-management/expense-management';
import { LmsCatalogComponent } from './features/lms/lms-catalog/lms-catalog';
import { OrgChartComponent } from './features/organization/org-chart/org-chart';
import { CompensationMatrixComponent } from './features/compensation/compensation-matrix/compensation-matrix';
import { OfficialLettersComponent } from './features/letters/official-letters/official-letters';
import { PulseSurveysComponent } from './features/engagement/pulse-surveys/pulse-surveys';
import { GeofenceAttendanceComponent } from './features/attendance/geofence-attendance/geofence-attendance';
import { BranchesComponent } from './features/organization/branches/branches';
import { AuditLogsComponent } from './features/security/audit-logs/audit-logs';
import { SuccessionPlanningComponent } from './features/talent/succession-planning/succession-planning';
import { TeamHubComponent } from './features/team/team-hub/team-hub';
import { ShiftSwapsComponent } from './features/shifts/shift-swaps/shift-swaps';
import { PeerReviewsComponent } from './features/performance/peer-reviews/peer-reviews';
import { ExpenseApprovalsComponent } from './features/expenses/expense-approvals/expense-approvals';
import { OnboardingChecklistComponent } from './features/employee/onboarding-checklist/onboarding-checklist';
import { KudosRewardsComponent } from './features/engagement/kudos-rewards/kudos-rewards';
import { DeskBookingComponent } from './features/workplace/desk-booking/desk-booking';
import { CandidatePipelineComponent } from './features/recruitment/candidate-pipeline/candidate-pipeline';
import { WhistleblowerHotlineComponent } from './features/governance/whistleblower-hotline/whistleblower-hotline';
import { MyFinanceComponent } from './features/compensation/my-finance/my-finance';
import { HolidayCalendarComponent } from './features/leave/holiday-calendar/holiday-calendar';
import { TaxDeclarationComponent } from './features/finance/tax-declaration/tax-declaration';
import { MyProfileComponent } from './features/employee/my-profile/my-profile';
import { CompanyWallComponent } from './features/organization/company-wall/company-wall';

export const routes: Routes = [
  { path: '', redirectTo: 'login', pathMatch: 'full' },

  // public routes
  { path: 'login', component: Login },
  { path: 'register', component: Register },

  // protected routes with layout (sidebar + navbar)
  {
    path: '',
    component: LayoutComponent,
    canActivate: [authGuard],
    children: [
      { path: 'dashboard', component: Dashboard },
      { path: 'employee-directory', component: EmployeeDirectoryComponent },
      { path: 'payroll', component: PayrollManagementComponent },
      { path: 'my-payslips', component: MyPayslipsComponent },
      { path: 'my-finance', component: MyFinanceComponent },
      { path: 'tax-declaration', component: TaxDeclarationComponent },
      { path: 'my-profile', component: MyProfileComponent },
      { path: 'company-wall', component: CompanyWallComponent },
      { path: 'shifts', component: ShiftManagementComponent },
      { path: 'my-schedule', component: MyScheduleComponent },
      { path: 'documents', component: DocumentVaultComponent },
      { path: 'assets', component: AssetManagementComponent },
      { path: 'helpdesk', component: HelpdeskTicketsComponent },
      { path: 'employee-onboarding', component: EmployeeOnboardingComponent },
      { path: 'exit-management', component: ExitManagementComponent },
      { path: 'performance', component: PerformanceReviewsComponent },
      { path: 'recruitment', component: RecruitmentBoardComponent },
      { path: 'analytics', component: ExecutiveAnalyticsComponent },
      { path: 'expenses', component: ExpenseManagementComponent },
      { path: 'lms', component: LmsCatalogComponent },
      { path: 'org-chart', component: OrgChartComponent },
      { path: 'compensation', component: CompensationMatrixComponent },
      { path: 'letters', component: OfficialLettersComponent },
      { path: 'apply-leave', component: ApplyLeaveComponent },
      { path: 'holiday-calendar', component: HolidayCalendarComponent },
      { path: 'my-leaves', component: MyLeaves },
      { path: 'attendance', component: Attendance },
      { path: 'leave-requests', component: ManagerRequests, data: { type: 'leave' } },
      { path: 'wfh-requests', component: ManagerRequests, data: { type: 'wfh' } },
      { path: 'apply-wfh', component: ApplyWfh },
      { path: 'my-requests', component: MyRequests },
      { path: 'teams', component: TeamManagementComponent },
      { path: 'my-team', component: TeamHubComponent },
      { path: 'engagement', component: PulseSurveysComponent },
      { path: 'geofence-attendance', component: GeofenceAttendanceComponent },
      { path: 'branches', component: BranchesComponent },
      { path: 'audit-logs', component: AuditLogsComponent },
      { path: 'succession', component: SuccessionPlanningComponent },
      { path: 'shift-swaps', component: ShiftSwapsComponent },
      { path: 'peer-reviews', component: PeerReviewsComponent },
      { path: 'expense-approvals', component: ExpenseApprovalsComponent },
      { path: 'onboarding-checklist', component: OnboardingChecklistComponent },
      { path: 'kudos', component: KudosRewardsComponent },
      { path: 'desk-booking', component: DeskBookingComponent },
      { path: 'candidate-pipeline', component: CandidatePipelineComponent },
      { path: 'whistleblower', component: WhistleblowerHotlineComponent },
    ],
  },

  { path: '**', redirectTo: 'login' },
];
