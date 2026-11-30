import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import {
  FinanceService,
  MyFinanceSummary,
  GiveSalaryRaiseRequest,
  SalaryIncrement
} from '../../../core/services/finance.service';
import { EmployeeService, EmployeeItem } from '../../../core/services/employee.service';
import { TokenStorageService } from '../../../core/services/token-storage.service';
import { LetterService, OfficialLetterItem } from '../../../core/services/letter.service';
import { ToastService } from '../../../core/services/toast.service';

@Component({
  selector: 'app-my-finance',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './my-finance.html',
  styleUrls: ['./my-finance.scss']
})
export class MyFinanceComponent implements OnInit {
  private financeService = inject(FinanceService);
  private employeeService = inject(EmployeeService);
  private tokenStorage = inject(TokenStorageService);
  private letterService = inject(LetterService);
  private toastService = inject(ToastService);

  userRole = '';
  isHrOrAdmin = false;

  summary: MyFinanceSummary | null = null;
  employees: EmployeeItem[] = [];

  activeTab: 'overview' | 'breakdown' | 'projection' | 'hikes' | 'payslips' | 'raise' = 'overview';

  loading = false;
  submitting = false;
  feedbackMessage = '';
  errorMessage = '';

  // Give Salary Raise Form (HR/Admin)
  raiseForm: GiveSalaryRaiseRequest = {
    employeeId: 0,
    revisedSalary: 75000,
    effectiveDate: '2026-10-01', // Defaults to October as requested!
    revisedDesignation: 'Senior Technical Lead',
    reason: 'Annual Performance Merit Revision',
    generateLetter: true
  };

  // View Payslip Modal
  selectedPayslip: any = null;
  showPayslipModal = false;

  // View Letter Modal
  selectedLetter: OfficialLetterItem | null = null;
  showLetterModal = false;

  ngOnInit(): void {
    this.userRole = this.tokenStorage.getItem('role') || '';
    this.isHrOrAdmin = ['HR_MANAGER', 'ADMIN'].includes(this.userRole.toUpperCase());

    this.loadSummary();
    if (this.isHrOrAdmin) {
      this.loadEmployees();
    }
  }

  loadSummary(): void {
    this.loading = true;
    this.financeService.getMyFinanceSummary().subscribe({
      next: (res) => {
        this.loading = false;
        this.summary = res.data || null;
      },
      error: (err) => {
        this.loading = false;
        console.error('Failed to load finance summary', err);
      }
    });
  }

  loadEmployees(): void {
    this.employeeService.getDirectory({ size: 100, active: true }).subscribe({
      next: (res) => {
        this.employees = res.data?.content || [];
        if (this.employees.length > 0 && !this.raiseForm.employeeId) {
          this.raiseForm.employeeId = this.employees[0].id;
        }
      },
      error: () => {}
    });
  }

  submitSalaryRaise(): void {
    if (!this.raiseForm.employeeId) {
      this.errorMessage = 'Please select an employee.';
      return;
    }
    if (!this.raiseForm.revisedSalary || this.raiseForm.revisedSalary <= 0) {
      this.errorMessage = 'Please enter a valid revised salary amount.';
      return;
    }

    this.submitting = true;
    this.errorMessage = '';
    this.feedbackMessage = '';

    this.financeService.giveSalaryRaise(this.raiseForm).subscribe({
      next: (res) => {
        this.submitting = false;
        const hike = res.data;
        this.feedbackMessage = `🎉 Salary raise applied successfully for ${hike.employeeName}! Revised CTC: ₹${hike.revisedSalary?.toLocaleString()} (Hiked by +${hike.hikePercentage}% effective from ${hike.effectiveDate}). October & future payrolls adjusted!`;
        this.loadSummary();
        this.activeTab = 'overview';
        setTimeout(() => this.feedbackMessage = '', 7000);
      },
      error: (err) => {
        this.submitting = false;
        this.errorMessage = err.error?.message || 'Failed to submit salary raise.';
      }
    });
  }

  openPayslip(p: any): void {
    this.selectedPayslip = p;
    this.showPayslipModal = true;
  }

  closePayslip(): void {
    this.showPayslipModal = false;
    this.selectedPayslip = null;
  }

  printPayslip(): void {
    window.print();
  }

  openLetter(ref: string): void {
    if (!ref) return;
    this.letterService.getMyLetters().subscribe({
      next: (res) => {
        const found = (res.data || []).find((l: any) => l.referenceNumber === ref);
        if (found) {
          this.selectedLetter = found;
          this.showLetterModal = true;
        } else {
          this.toastService.warning('Letter record not found: ' + ref, 'Document Search');
        }
      },
      error: () => {
        this.toastService.error('Could not retrieve letter details from the archive.', 'Network Notice');
      }
    });
  }

  closeLetter(): void {
    this.showLetterModal = false;
    this.selectedLetter = null;
  }

  printLetter(): void {
    window.print();
  }

  getMonthName(monthNum: number): string {
    const months = ['', 'January', 'February', 'March', 'April', 'May', 'June', 'July', 'August', 'September', 'October', 'November', 'December'];
    return months[monthNum] || `Month ${monthNum}`;
  }
}
