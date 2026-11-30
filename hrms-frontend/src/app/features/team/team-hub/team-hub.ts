import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import {
  TeamHubService,
  TeamHubOverview,
  TeamMemberCard,
  TeamAttendanceLog,
  TeamLeaveRecord,
  TeamWfhRecord
} from '../../../core/services/team-hub.service';
import { TokenStorageService } from '../../../core/services/token-storage.service';

@Component({
  selector: 'app-team-hub',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './team-hub.html',
  styleUrls: ['./team-hub.scss']
})
export class TeamHubComponent implements OnInit {
  private teamHubService = inject(TeamHubService);
  private tokenStorage = inject(TokenStorageService);

  activeTab: 'roster' | 'attendance' | 'leaves' | 'wfh' | 'balances' = 'roster';

  overview: TeamHubOverview | null = null;
  attendanceLogs: TeamAttendanceLog[] = [];
  leaveRecords: TeamLeaveRecord[] = [];
  wfhRecords: TeamWfhRecord[] = [];

  // Filters
  selectedDate: string = new Date().toISOString().substring(0, 10);
  selectedLeaveFilter: string = 'ALL';
  selectedWfhFilter: string = 'ALL';
  memberSearchTerm: string = '';

  loading: boolean = false;
  actionProcessingId: number | null = null;

  successMessage: string = '';
  errorMessage: string = '';

  userRole: string = '';

  ngOnInit(): void {
    let r = this.tokenStorage.getItem('role') || '';
    if (!r) {
      const rawUser = this.tokenStorage.getItem('user');
      if (rawUser) {
        try {
          r = JSON.parse(rawUser).role || '';
        } catch (e) {}
      }
    }
    this.userRole = (r || '').replace('ROLE_', '').toUpperCase().trim();

    this.loadOverview();
    this.loadAttendance();
    this.loadLeaves();
    this.loadWfh();
  }

  loadOverview(): void {
    this.loading = true;
    this.teamHubService.getOverview().subscribe({
      next: (res) => {
        this.loading = false;
        if (res?.data) {
          this.overview = res.data;
        }
      },
      error: (err) => {
        this.loading = false;
        console.error('Failed to load team overview', err);
      }
    });
  }

  loadAttendance(): void {
    this.teamHubService.getAttendance(this.selectedDate).subscribe({
      next: (res) => {
        if (res?.data) {
          this.attendanceLogs = res.data;
        }
      },
      error: (err) => console.error('Failed to load attendance', err)
    });
  }

  loadLeaves(): void {
    this.teamHubService.getLeaves(this.selectedLeaveFilter).subscribe({
      next: (res) => {
        if (res?.data) {
          this.leaveRecords = res.data;
        }
      },
      error: (err) => console.error('Failed to load team leaves', err)
    });
  }

  loadWfh(): void {
    this.teamHubService.getWfh(this.selectedWfhFilter).subscribe({
      next: (res) => {
        if (res?.data) {
          this.wfhRecords = res.data;
        }
      },
      error: (err) => console.error('Failed to load team WFH', err)
    });
  }

  handleLeaveAction(id: number, action: 'APPROVE' | 'REJECT'): void {
    this.actionProcessingId = id;
    this.errorMessage = '';
    this.successMessage = '';

    this.teamHubService.actionLeave(id, action).subscribe({
      next: () => {
        this.actionProcessingId = null;
        this.successMessage = `Leave request successfully ${action.toLowerCase()}d!`;
        this.loadOverview();
        this.loadLeaves();
      },
      error: (err) => {
        this.actionProcessingId = null;
        this.errorMessage = err?.error?.message || `Failed to ${action.toLowerCase()} leave request.`;
      }
    });
  }

  handleWfhAction(id: number, action: 'APPROVE' | 'REJECT'): void {
    this.actionProcessingId = id;
    this.errorMessage = '';
    this.successMessage = '';

    this.teamHubService.actionWfh(id, action).subscribe({
      next: () => {
        this.actionProcessingId = null;
        this.successMessage = `WFH request successfully ${action.toLowerCase()}d!`;
        this.loadOverview();
        this.loadWfh();
      },
      error: (err) => {
        this.actionProcessingId = null;
        this.errorMessage = err?.error?.message || `Failed to ${action.toLowerCase()} WFH request.`;
      }
    });
  }

  get filteredMembers(): TeamMemberCard[] {
    if (!this.overview?.members) return [];
    if (!this.memberSearchTerm.trim()) return this.overview.members;
    const term = this.memberSearchTerm.toLowerCase();
    return this.overview.members.filter(m =>
      m.firstName.toLowerCase().includes(term) ||
      m.lastName.toLowerCase().includes(term) ||
      m.employeeCode.toLowerCase().includes(term) ||
      m.designation.toLowerCase().includes(term)
    );
  }

  getStatusBadge(status: string): { text: string; class: string; icon: string } {
    switch (status) {
      case 'IN_OFFICE':
        return { text: 'In Office', class: 'bg-success text-white', icon: 'fa-building' };
      case 'WORK_FROM_HOME':
        return { text: 'WFH Active', class: 'bg-info text-white', icon: 'fa-laptop-house' };
      case 'ON_LEAVE':
        return { text: 'On Leave', class: 'bg-warning text-dark', icon: 'fa-calendar-minus' };
      default:
        return { text: 'Not Checked In', class: 'bg-secondary text-white', icon: 'fa-clock' };
    }
  }

  getLeaveStatusBadge(status: string): string {
    switch (status) {
      case 'APPROVED': return 'badge bg-success';
      case 'PENDING': return 'badge bg-warning text-dark';
      case 'REJECTED': return 'badge bg-danger';
      default: return 'badge bg-secondary';
    }
  }
}
