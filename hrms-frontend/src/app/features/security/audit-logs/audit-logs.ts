import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { AuditService, AuditLogItem } from '../../../core/services/audit.service';
import { TokenStorageService } from '../../../core/services/token-storage.service';

@Component({
  selector: 'app-audit-logs',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './audit-logs.html',
  styleUrls: ['./audit-logs.scss']
})
export class AuditLogsComponent implements OnInit {
  private auditService = inject(AuditService);
  private tokenStorage = inject(TokenStorageService);

  logs: AuditLogItem[] = [];
  filteredLogs: AuditLogItem[] = [];

  userRole: string = '';
  isHrOrAdmin: boolean = false;
  loading: boolean = false;

  selectedAction: string = 'ALL';
  searchTerm: string = '';

  actionTypes: string[] = [
    'ALL',
    'SALARY_VIEW',
    'SALARY_UPDATE',
    'COMPA_HIKE',
    'MANAGER_TRANSFER',
    'LOGIN',
    'DATA_EXPORT',
    'TERMINATION'
  ];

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
    this.isHrOrAdmin = this.userRole === 'HR_MANAGER' || this.userRole === 'ADMIN';

    if (this.isHrOrAdmin) {
      this.loadLogs();
    }
  }

  loadLogs(): void {
    this.loading = true;
    this.auditService.getLogs(this.selectedAction).subscribe({
      next: (res) => {
        this.loading = false;
        if (res?.data) {
          this.logs = res.data;
          this.applyFilter();
        }
      },
      error: (err) => {
        this.loading = false;
        console.error('Failed to load audit logs', err);
      }
    });
  }

  filterByAction(action: string): void {
    this.selectedAction = action;
    this.loadLogs();
  }

  applyFilter(): void {
    if (!this.searchTerm.trim()) {
      this.filteredLogs = [...this.logs];
      return;
    }
    const term = this.searchTerm.toLowerCase();
    this.filteredLogs = this.logs.filter(l =>
      l.actorEmail?.toLowerCase().includes(term) ||
      l.details?.toLowerCase().includes(term) ||
      l.ipAddress?.includes(term) ||
      l.actionType?.toLowerCase().includes(term)
    );
  }

  getActionBadgeClass(action: string): string {
    switch (action) {
      case 'SALARY_VIEW':
      case 'SALARY_UPDATE':
        return 'bg-warning-subtle text-warning border border-warning';
      case 'COMPA_HIKE':
        return 'bg-success-subtle text-success border border-success';
      case 'MANAGER_TRANSFER':
        return 'bg-info-subtle text-info border border-info';
      case 'TERMINATION':
        return 'bg-danger-subtle text-danger border border-danger';
      case 'DATA_EXPORT':
        return 'bg-secondary-subtle text-secondary border border-secondary';
      default:
        return 'bg-primary-subtle text-primary border border-primary';
    }
  }
}
