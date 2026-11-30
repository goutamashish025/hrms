import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import {
  ExpenseService,
  ExpenseClaimItem,
  CreateExpenseClaimRequest,
  ApproveExpenseRequest
} from '../../../core/services/expense.service';
import { TokenStorageService } from '../../../core/services/token-storage.service';

@Component({
  selector: 'app-expense-management',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './expense-management.html',
  styleUrls: ['./expense-management.scss']
})
export class ExpenseManagementComponent implements OnInit {
  private expenseService = inject(ExpenseService);
  private tokenStorage = inject(TokenStorageService);

  userRole = '';
  isManagerOrAbove = false;
  isHrOrAdmin = false;

  activeTab: 'my' | 'manager' | 'finance' = 'my';

  myClaims: ExpenseClaimItem[] = [];
  managerQueue: ExpenseClaimItem[] = [];
  financeQueue: ExpenseClaimItem[] = [];

  loading = false;
  submitting = false;
  feedbackMessage = '';
  errorMessage = '';

  // New Claim Modal
  showNewClaimModal = false;
  newClaim: CreateExpenseClaimRequest = {
    title: '',
    category: 'TRAVEL',
    amount: 0,
    expenseDate: new Date().toISOString().substring(0, 10),
    description: '',
    receiptFileName: 'receipt_invoice.pdf'
  };

  // Approval / Reject Modals
  selectedClaim: ExpenseClaimItem | null = null;
  showApprovalModal = false;
  showRejectModal = false;
  approvalNotes = '';
  rejectionReason = '';
  targetPayrollMonth = 11;
  targetPayrollYear = 2026;

  ngOnInit(): void {
    this.userRole = this.tokenStorage.getItem('role') || '';
    this.isManagerOrAbove = ['MANAGER', 'HR_MANAGER', 'ADMIN'].includes(this.userRole.toUpperCase());
    this.isHrOrAdmin = ['HR_MANAGER', 'ADMIN'].includes(this.userRole.toUpperCase());

    this.loadMyClaims();
    if (this.isManagerOrAbove) {
      this.loadManagerQueue();
    }
    if (this.isHrOrAdmin) {
      this.loadFinanceQueue();
    }
  }

  setTab(tab: 'my' | 'manager' | 'finance'): void {
    this.activeTab = tab;
    this.feedbackMessage = '';
    this.errorMessage = '';
    if (tab === 'my') this.loadMyClaims();
    if (tab === 'manager') this.loadManagerQueue();
    if (tab === 'finance') this.loadFinanceQueue();
  }

  loadMyClaims(): void {
    this.loading = true;
    this.expenseService.getMyClaims().subscribe({
      next: (res) => {
        this.loading = false;
        this.myClaims = res.data || [];
      },
      error: (err) => {
        this.loading = false;
        console.error(err);
      }
    });
  }

  loadManagerQueue(): void {
    this.loading = true;
    this.expenseService.getManagerQueue().subscribe({
      next: (res) => {
        this.loading = false;
        this.managerQueue = res.data || [];
      },
      error: (err) => {
        this.loading = false;
        console.error(err);
      }
    });
  }

  loadFinanceQueue(): void {
    this.loading = true;
    this.expenseService.getFinanceQueue().subscribe({
      next: (res) => {
        this.loading = false;
        this.financeQueue = res.data || [];
      },
      error: (err) => {
        this.loading = false;
        console.error(err);
      }
    });
  }

  openNewClaimModal(): void {
    this.newClaim = {
      title: '',
      category: 'TRAVEL',
      amount: 0,
      expenseDate: new Date().toISOString().substring(0, 10),
      description: '',
      receiptFileName: 'receipt_invoice.pdf'
    };
    this.showNewClaimModal = true;
  }

  submitClaim(): void {
    if (!this.newClaim.title || !this.newClaim.amount || this.newClaim.amount <= 0) {
      this.errorMessage = 'Please provide a valid expense title and amount.';
      return;
    }

    this.submitting = true;
    this.expenseService.submitClaim(this.newClaim).subscribe({
      next: () => {
        this.submitting = false;
        this.feedbackMessage = 'Expense claim submitted successfully for approval!';
        this.showNewClaimModal = false;
        this.loadMyClaims();
      },
      error: (err) => {
        this.submitting = false;
        this.errorMessage = err?.error?.message || 'Failed to submit expense claim.';
      }
    });
  }

  openApproveModal(claim: ExpenseClaimItem): void {
    this.selectedClaim = claim;
    this.approvalNotes = 'Verified expense invoice. Approved.';
    this.showApprovalModal = true;
  }

  confirmApprove(): void {
    if (!this.selectedClaim) return;
    this.submitting = true;

    if (this.activeTab === 'manager') {
      this.expenseService.approveByManager(this.selectedClaim.id, { notes: this.approvalNotes }).subscribe({
        next: () => {
          this.submitting = false;
          this.feedbackMessage = 'Claim approved and forwarded to Finance!';
          this.showApprovalModal = false;
          this.loadManagerQueue();
        },
        error: (err) => {
          this.submitting = false;
          this.errorMessage = 'Failed to approve claim.';
        }
      });
    } else {
      const req: ApproveExpenseRequest = {
        notes: this.approvalNotes,
        payrollMonth: this.targetPayrollMonth,
        payrollYear: this.targetPayrollYear
      };
      this.expenseService.approveByFinance(this.selectedClaim.id, req).subscribe({
        next: () => {
          this.submitting = false;
          this.feedbackMessage = 'Claim cleared and routed to Payroll disbursement!';
          this.showApprovalModal = false;
          this.loadFinanceQueue();
        },
        error: (err) => {
          this.submitting = false;
          this.errorMessage = 'Failed to process finance clearance.';
        }
      });
    }
  }

  openRejectModal(claim: ExpenseClaimItem): void {
    this.selectedClaim = claim;
    this.rejectionReason = 'Receipt mismatch or exceeds standard policy entitlement.';
    this.showRejectModal = true;
  }

  confirmReject(): void {
    if (!this.selectedClaim) return;
    this.submitting = true;
    this.expenseService.rejectClaim(this.selectedClaim.id, this.rejectionReason).subscribe({
      next: () => {
        this.submitting = false;
        this.feedbackMessage = 'Expense claim rejected.';
        this.showRejectModal = false;
        if (this.activeTab === 'manager') this.loadManagerQueue();
        if (this.activeTab === 'finance') this.loadFinanceQueue();
      },
      error: (err) => {
        this.submitting = false;
        this.errorMessage = 'Failed to reject claim.';
      }
    });
  }

  getStatusBadgeClass(status: string): string {
    switch (status) {
      case 'PENDING_MANAGER': return 'bg-warning-subtle text-warning border';
      case 'PENDING_FINANCE': return 'bg-info-subtle text-info border';
      case 'APPROVED': return 'bg-success-subtle text-success border';
      case 'REJECTED': return 'bg-danger-subtle text-danger border';
      case 'DISBURSED': return 'bg-primary-subtle text-primary border';
      default: return 'bg-secondary-subtle text-secondary';
    }
  }

  getCategoryIcon(cat: string): string {
    switch (cat) {
      case 'TRAVEL': return 'fas fa-plane';
      case 'MEALS': return 'fas fa-utensils';
      case 'BROADBAND': return 'fas fa-wifi';
      case 'EQUIPMENT': return 'fas fa-laptop';
      case 'MEDICAL': return 'fas fa-heartbeat';
      default: return 'fas fa-receipt';
    }
  }
}
