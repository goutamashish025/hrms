import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import {
  ExpenseApprovalService,
  MultiTierExpenseItem,
  ExpenseSummaryStats
} from '../../../core/services/expense-approval.service';
import { TokenStorageService } from '../../../core/services/token-storage.service';

@Component({
  selector: 'app-expense-approvals',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './expense-approvals.html',
  styleUrls: ['./expense-approvals.scss']
})
export class ExpenseApprovalsComponent implements OnInit {
  private expenseApprovalService = inject(ExpenseApprovalService);
  private tokenStorage = inject(TokenStorageService);

  claims: MultiTierExpenseItem[] = [];
  stats: ExpenseSummaryStats | null = null;
  activeStage: string = 'ALL';

  userRole = '';
  isManager = false;
  isFinanceOrAdmin = false;

  successMessage = '';
  errorMessage = '';

  // Batch Disburse
  payrollMonth = new Date().getMonth() + 1;
  payrollYear = new Date().getFullYear();

  ngOnInit(): void {
    let r = this.tokenStorage.getItem('role') || '';
    if (!r) {
      const rawUser = this.tokenStorage.getItem('user');
      if (rawUser) {
        try { r = JSON.parse(rawUser).role || ''; } catch (e) {}
      }
    }
    this.userRole = (r || '').replace('ROLE_', '').toUpperCase().trim();
    this.isManager = ['MANAGER', 'ADMIN', 'HR_MANAGER'].includes(this.userRole);
    this.isFinanceOrAdmin = ['ADMIN', 'HR_MANAGER'].includes(this.userRole);

    this.loadStats();
    this.loadClaims();
  }

  loadStats(): void {
    this.expenseApprovalService.getStats().subscribe({
      next: (res) => { if (res?.data) this.stats = res.data; },
      error: (err) => console.error(err)
    });
  }

  loadClaims(): void {
    this.expenseApprovalService.getClaims(this.activeStage).subscribe({
      next: (res) => { if (res?.data) this.claims = res.data; },
      error: (err) => console.error(err)
    });
  }

  processClaim(id: number, action: 'APPROVE' | 'REJECT', role: 'MANAGER' | 'FINANCE'): void {
    const notes = prompt(`Enter ${action.toLowerCase()} notes:`) || '';
    this.expenseApprovalService.processApproval(id, { action, notes, approvalRole: role }).subscribe({
      next: () => {
        this.successMessage = `Expense claim ${action.toLowerCase()}d successfully!`;
        this.loadStats();
        this.loadClaims();
      },
      error: (err) => {
        this.errorMessage = err?.error?.message || 'Failed to process claim.';
      }
    });
  }

  batchDisburse(): void {
    if (!confirm(`Reimburse all approved expense claims into Payroll for ${this.payrollMonth}/${this.payrollYear}?`)) return;

    this.expenseApprovalService.batchDisburse(this.payrollMonth, this.payrollYear).subscribe({
      next: (res) => {
        this.successMessage = res.message || 'Approved claims disbursed to payroll!';
        this.loadStats();
        this.loadClaims();
      },
      error: (err) => {
        this.errorMessage = err?.error?.message || 'Failed to batch disburse.';
      }
    });
  }

  getStatusBadge(status: string): string {
    switch (status) {
      case 'PENDING_MANAGER': return 'badge bg-warning text-dark';
      case 'PENDING_FINANCE': return 'badge bg-info text-white';
      case 'APPROVED': return 'badge bg-success';
      case 'DISBURSED': return 'badge bg-primary';
      case 'REJECTED': return 'badge bg-danger';
      default: return 'badge bg-secondary';
    }
  }
}
