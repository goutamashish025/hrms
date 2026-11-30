import { Component, Input, inject, OnInit } from '@angular/core';
import { Router, NavigationEnd, RouterLink, RouterLinkActive } from '@angular/router';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { TokenStorageService } from '../../core/services/token-storage.service';
import { AuthService } from '../../core/services/auth';
import { filter } from 'rxjs/operators';

export interface NavItem {
  label: string;
  route: string;
  icon: string;
  iconColor?: string;
  badge?: string;
  badgeClass?: string;
  roles?: string[]; // If undefined, accessible to all
  keywords?: string; // Additional search keywords
}

export interface NavSection {
  id: string;
  title: string;
  icon: string;
  isOpen: boolean;
  minRole?: 'MANAGER' | 'HR_MANAGER' | 'ADMIN';
  items: NavItem[];
}

@Component({
  selector: 'app-sidebar',
  standalone: true,
  imports: [RouterLink, RouterLinkActive, CommonModule, FormsModule],
  templateUrl: './sidebar.component.html',
  styleUrls: ['./sidebar.component.scss']
})
export class SidebarComponent implements OnInit {
  private tokenStorage = inject(TokenStorageService);
  private authService = inject(AuthService);
  private router = inject(Router);

  @Input() collapsed = false;
  role: string = 'EMPLOYEE';
  fullName: string = 'User';
  employeeCode: string = '';
  initials: string = 'U';

  // Quick search filter
  searchQuery: string = '';

  // Clean, logically grouped navigation sections
  sections: NavSection[] = [
    {
      id: 'core',
      title: 'Workspace & Directory',
      icon: 'fas fa-compass',
      isOpen: true,
      items: [
        { label: 'Dashboard', route: '/dashboard', icon: 'fas fa-th-large', keywords: 'home overview analytics' },
        { label: 'My Profile (Me 360)', route: '/my-profile', icon: 'fas fa-id-card', iconColor: 'text-primary', badge: 'Me', badgeClass: 'bg-primary', keywords: 'profile statutory banking pan aadhaar details personal' },
        { label: 'Company Wall & Pulse', route: '/company-wall', icon: 'fas fa-bullhorn', iconColor: 'text-danger', badge: 'Pulse', badgeClass: 'bg-danger', keywords: 'social wall feed announcements celebrations kudos buzz' },
        { label: 'My Team & Peers', route: '/my-team', icon: 'fas fa-users-rays', iconColor: 'text-info', badge: 'Teammates', badgeClass: 'bg-info', keywords: 'squad coworkers peers manager direct reports team' },
        { label: 'Employee Directory', route: '/employee-directory', icon: 'fas fa-address-book', keywords: 'colleagues staff people contacts' },
        { label: 'Org Topology', route: '/org-chart', icon: 'fas fa-sitemap', keywords: 'hierarchy tree reporting structure' },
        { label: 'Document Vault', route: '/documents', icon: 'fas fa-folder-open', keywords: 'files forms contracts uploads' },
        { label: 'Desk & Room Booking', route: '/desk-booking', icon: 'fas fa-building-user', badge: 'Hot Desk', badgeClass: 'bg-info', keywords: 'seat office space reservation conference' }
      ]
    },
    {
      id: 'time',
      title: 'Time & Attendance',
      icon: 'fas fa-user-clock',
      isOpen: false,
      items: [
        { label: 'My Attendance', route: '/attendance', icon: 'fas fa-clock', keywords: 'checkin punch clock in time tracking' },
        { label: 'Geofence & Overtime', route: '/geofence-attendance', icon: 'fas fa-satellite', badge: 'GPS', badgeClass: 'bg-primary', keywords: 'location mobile overtime punch' },
        { label: 'Apply Work From Home', route: '/apply-wfh', icon: 'fas fa-laptop-house', keywords: 'remote work wfh request' },
        { label: 'My Leaves', route: '/my-leaves', icon: 'fas fa-calendar-alt', keywords: 'time off vacation sick balance' },
        { label: 'Apply Leave', route: '/apply-leave', icon: 'fas fa-calendar-plus', keywords: 'request holiday sick vacation' },
        { label: 'Holiday Calendar', route: '/holiday-calendar', icon: 'fas fa-umbrella-beach', badge: '2026', badgeClass: 'bg-warning text-dark', keywords: 'diwali christmas holidays national calendar festivals off' },
        { label: 'My Work Schedule', route: '/my-schedule', icon: 'fas fa-calendar-day', keywords: 'roster shifts calendar timetable' },
        { label: 'Shift Swapping', route: '/shift-swaps', icon: 'fas fa-arrows-rotate', keywords: 'exchange shift swap trade' },
        { label: 'My Active Requests', route: '/my-requests', icon: 'fas fa-tasks', keywords: 'status tracking pending approval' }
      ]
    },
    {
      id: 'finance',
      title: 'Finance & Compensation',
      icon: 'fas fa-wallet',
      isOpen: true,
      items: [
        { label: 'My Finance Hub', route: '/my-finance', icon: 'fas fa-wallet', iconColor: 'text-success', badge: 'Hikes & CTC', badgeClass: 'bg-success', keywords: 'salary hike increment payslip tax ctc raise compensation' },
        { label: 'Tax Declaration', route: '/tax-declaration', icon: 'fas fa-calculator', iconColor: 'text-warning', badge: '80C / Regime', badgeClass: 'bg-warning text-dark', keywords: 'income tax 80c 80d hra regime simulator old new' },
        { label: 'My Payslips', route: '/my-payslips', icon: 'fas fa-receipt', keywords: 'salary slip pdf earnings deductions' },
        { label: 'Expenses & Claims', route: '/expenses', icon: 'fas fa-receipt', keywords: 'reimbursement travel receipts claims' },
        { label: 'Official Letters & Orders', route: '/letters', icon: 'fas fa-file-contract', badge: 'Signed', badgeClass: 'bg-primary', keywords: 'hike letter promotion document certificate experience' },
        { label: 'Kudos & Rewards Hub', route: '/kudos', icon: 'fas fa-award', iconColor: 'text-warning', badge: 'Perks', badgeClass: 'bg-warning text-dark', keywords: 'recognition points gift cards incentives' }
      ]
    },
    {
      id: 'growth',
      title: 'Growth & Talent',
      icon: 'fas fa-rocket',
      isOpen: false,
      items: [
        { label: 'Performance & OKRs', route: '/performance', icon: 'fas fa-chart-line', keywords: 'goals kpi reviews appraisal' },
        { label: '360 Peer Reviews', route: '/peer-reviews', icon: 'fas fa-arrows-split-up-and-left', keywords: 'feedback survey appraisal peer' },
        { label: 'LMS Academy & Courses', route: '/lms', icon: 'fas fa-graduation-cap', keywords: 'training learning certifications skills' },
        { label: 'Pulse Surveys & eNPS', route: '/engagement', icon: 'fas fa-heartbeat', keywords: 'employee satisfaction engagement feedback' },
        { label: 'Onboarding Checklist', route: '/onboarding-checklist', icon: 'fas fa-list-check', keywords: 'welcome induction orientation tasks' },
        { label: 'Resignation & Exit', route: '/exit-management', icon: 'fas fa-sign-out-alt', keywords: 'relieving clearance handover' }
      ]
    },
    {
      id: 'team',
      title: 'Team Operations',
      icon: 'fas fa-users-rays',
      isOpen: false,
      minRole: 'MANAGER',
      items: [
        { label: 'My Team 360 Hub', route: '/my-team', icon: 'fas fa-users-rays', iconColor: 'text-info', badge: 'Team View', badgeClass: 'bg-info', keywords: 'direct reports squad team attendance roster' },
        { label: 'Leave Requests', route: '/leave-requests', icon: 'fas fa-calendar-check', keywords: 'team approval pending leave requests' },
        { label: 'WFH Requests', route: '/wfh-requests', icon: 'fas fa-house-laptop', keywords: 'remote approvals pending' },
        { label: 'Shift Roster', route: '/shifts', icon: 'fas fa-business-time', keywords: 'shift schedule planning roster assignment' },
        { label: 'Team Management', route: '/teams', icon: 'fas fa-users-cog', keywords: 'departments units groups leads' },
        { label: 'Succession Planning', route: '/succession', icon: 'fas fa-chess-king', keywords: 'talent 9box leadership pipeline' },
        { label: 'Assets & Hardware', route: '/assets', icon: 'fas fa-laptop-code', keywords: 'inventory laptops equipment allocation' },
        { label: 'HR & IT Helpdesk', route: '/helpdesk', icon: 'fas fa-headset', keywords: 'tickets support issues help request' }
      ]
    },
    {
      id: 'enterprise',
      title: 'Enterprise Governance',
      icon: 'fas fa-landmark',
      isOpen: false,
      minRole: 'HR_MANAGER',
      items: [
        { label: 'Executive Analytics', route: '/analytics', icon: 'fas fa-chart-pie', keywords: 'bi headcount attrition turnover stats' },
        { label: 'Recruitment Board', route: '/recruitment', icon: 'fas fa-users-viewfinder', keywords: 'hiring jobs requisitions candidates' },
        { label: 'ATS 2.0 Pipeline', route: '/candidate-pipeline', icon: 'fas fa-sitemap', badge: 'Kanban', badgeClass: 'bg-primary', keywords: 'interview stages pipeline ats jobs' },
        { label: 'Onboard Employee', route: '/employee-onboarding', icon: 'fas fa-user-plus', keywords: 'new hire create employee account' },
        { label: 'Payroll Processing', route: '/payroll', icon: 'fas fa-file-invoice-dollar', badge: 'Salary Engine', badgeClass: 'bg-danger', keywords: 'generate payroll salary payslips run' },
        { label: 'Multi-Tier Expense Approvals', route: '/expense-approvals', icon: 'fas fa-money-check-dollar', keywords: 'finance review audit claims approve' },
        { label: 'Compensation & Bands', route: '/compensation', icon: 'fas fa-balance-scale', keywords: 'salary grades pay bands benchmarking' },
        { label: 'Global Branches & FX', route: '/branches', icon: 'fas fa-globe-americas', keywords: 'locations entities currency fx' },
        { label: 'Whistleblower & POSH', route: '/whistleblower', icon: 'fas fa-shield-halved', iconColor: 'text-danger', badge: 'POSH', badgeClass: 'bg-danger', keywords: 'ethics compliance harassment confidential complaints' },
        { label: 'SOC2 Security Logs', route: '/audit-logs', icon: 'fas fa-fingerprint', keywords: 'audit compliance logs trails security' }
      ]
    }
  ];

  ngOnInit() {
    this.role = (this.tokenStorage.getItem('role') || 'EMPLOYEE').toUpperCase();
    const rawUser = this.tokenStorage.getItem('user');
    if (rawUser) {
      try {
        const u = JSON.parse(rawUser);
        const f = u.firstName || '';
        const l = u.lastName || '';
        this.fullName = (f + ' ' + l).trim() || 'Employee';
        this.employeeCode = u.employee_code || '';
        this.initials = ((f ? f[0] : '') + (l ? l[0] : '')).toUpperCase() || 'HR';
      } catch (e) {
        // fallback
      }
    }

    // Auto-expand section containing current URL
    this.autoExpandActiveSection(this.router.url);
    this.router.events.pipe(
      filter(event => event instanceof NavigationEnd)
    ).subscribe((event: any) => {
      this.autoExpandActiveSection(event.urlAfterRedirects || event.url);
    });
  }

  isSectionVisible(section: NavSection): boolean {
    if (!section.minRole) return true;
    if (section.minRole === 'MANAGER') {
      return this.role === 'MANAGER' || this.role === 'HR_MANAGER' || this.role === 'ADMIN';
    }
    if (section.minRole === 'HR_MANAGER' || section.minRole === 'ADMIN') {
      return this.role === 'HR_MANAGER' || this.role === 'ADMIN';
    }
    return false;
  }

  isItemVisible(item: NavItem): boolean {
    if (!item.roles || item.roles.length === 0) return true;
    return item.roles.includes(this.role);
  }

  toggleSection(section: NavSection): void {
    section.isOpen = !section.isOpen;
  }

  autoExpandActiveSection(currentUrl: string): void {
    if (!currentUrl) return;
    for (const sec of this.sections) {
      if (this.isSectionVisible(sec)) {
        const hasMatch = sec.items.some(item => currentUrl.startsWith(item.route));
        if (hasMatch) {
          sec.isOpen = true;
        }
      }
    }
  }

  // Real-time search filter
  get filteredItems(): { sectionTitle: string; item: NavItem }[] {
    const q = this.searchQuery.trim().toLowerCase();
    if (!q) return [];

    const matches: { sectionTitle: string; item: NavItem }[] = [];
    for (const sec of this.sections) {
      if (!this.isSectionVisible(sec)) continue;
      for (const it of sec.items) {
        if (!this.isItemVisible(it)) continue;
        const text = `${it.label} ${it.keywords || ''} ${it.route} ${sec.title}`.toLowerCase();
        if (text.includes(q)) {
          matches.push({ sectionTitle: sec.title, item: it });
        }
      }
    }
    return matches;
  }

  clearSearch(): void {
    this.searchQuery = '';
  }

  logout(): void {
    const maybeObs: any = this.authService.logout();
    if (maybeObs && typeof maybeObs.subscribe === 'function') {
      maybeObs.subscribe({
        next: () => this.clearSession(),
        error: () => this.clearSession()
      });
      return;
    }
    this.clearSession();
  }

  private clearSession(): void {
    this.tokenStorage.removeItem('token');
    this.tokenStorage.removeItem('role');
    this.tokenStorage.removeItem('user');
    this.router.navigate(['/login']);
  }
}
