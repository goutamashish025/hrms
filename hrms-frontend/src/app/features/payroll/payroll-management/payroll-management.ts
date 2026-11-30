import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { PayrollService, PayrollSummary, PayrollRecordItem } from '../../../core/services/payroll.service';
import { TokenStorageService } from '../../../core/services/token-storage.service';

@Component({
  selector: 'app-payroll-management',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './payroll-management.html',
  styleUrls: ['./payroll-management.scss']
})
export class PayrollManagementComponent implements OnInit {
  private payrollService = inject(PayrollService);
  private tokenStorage = inject(TokenStorageService);

  userRole = '';
  isHrOrAdmin = false;

  // Selected Period
  selectedMonth = 11;
  selectedYear = 2026;

  months = [
    { value: 1, label: 'January' },
    { value: 2, label: 'February' },
    { value: 3, label: 'March' },
    { value: 4, label: 'April' },
    { value: 5, label: 'May' },
    { value: 6, label: 'June' },
    { value: 7, label: 'July' },
    { value: 8, label: 'August' },
    { value: 9, label: 'September' },
    { value: 10, label: 'October' },
    { value: 11, label: 'November' },
    { value: 12, label: 'December' }
  ];

  years = [2024, 2025, 2026, 2027];

  summary: PayrollSummary | null = null;
  filteredRecords: PayrollRecordItem[] = [];

  loading = false;
  processing = false;
  markingPaid = false;
  searchTerm = '';
  selectedDepartment = '';
  departments: string[] = [];

  feedbackMessage = '';
  errorMessage = '';

  // Payslip Modal
  selectedPayslip: PayrollRecordItem | null = null;
  showPayslipModal = false;

  ngOnInit(): void {
    this.userRole = this.tokenStorage.getItem('role') || '';
    this.isHrOrAdmin = this.userRole === 'HR_MANAGER' || this.userRole === 'ADMIN';

    const now = new Date();
    this.selectedMonth = now.getMonth() + 1;
    this.selectedYear = now.getFullYear();

    if (this.isHrOrAdmin) {
      this.loadPayrollData();
    }
  }

  loadPayrollData(): void {
    this.loading = true;
    this.feedbackMessage = '';
    this.errorMessage = '';

    this.payrollService.getSummary(this.selectedMonth, this.selectedYear).subscribe({
      next: (res) => {
        this.loading = false;
        if (res && res.data) {
          this.summary = res.data;
          this.extractDepartments();
          this.applyFilters();
        }
      },
      error: (err) => {
        this.loading = false;
        console.error('Failed to load payroll summary', err);
      }
    });
  }

  extractDepartments(): void {
    if (this.summary && this.summary.records) {
      const depts = new Set(this.summary.records.map((r) => r.department).filter(Boolean));
      this.departments = Array.from(depts).sort();
    }
  }

  applyFilters(): void {
    if (!this.summary || !this.summary.records) {
      this.filteredRecords = [];
      return;
    }

    const term = this.searchTerm.toLowerCase().trim();
    this.filteredRecords = this.summary.records.filter((r) => {
      const matchSearch =
        !term ||
        r.employeeName.toLowerCase().includes(term) ||
        (r.employeeCode && r.employeeCode.toLowerCase().includes(term)) ||
        (r.designation && r.designation.toLowerCase().includes(term));

      const matchDept = !this.selectedDepartment || r.department === this.selectedDepartment;

      return matchSearch && matchDept;
    });
  }

  runPayrollBatch(): void {
    if (!confirm(`Are you sure you want to process the payroll batch for ${this.getMonthName(this.selectedMonth)} ${this.selectedYear}?`)) {
      return;
    }

    this.processing = true;
    this.feedbackMessage = '';
    this.errorMessage = '';

    this.payrollService.processPayroll(this.selectedMonth, this.selectedYear).subscribe({
      next: (res) => {
        this.processing = false;
        this.feedbackMessage = `Successfully processed payroll batch for ${res.data.totalEmployees} employees!`;
        this.summary = res.data;
        this.extractDepartments();
        this.applyFilters();
      },
      error: (err) => {
        this.processing = false;
        this.errorMessage = err?.error?.message || 'Failed to process payroll batch.';
      }
    });
  }

  markAllPaid(): void {
    if (!confirm(`Mark all payroll records as PAID / DISBURSED for ${this.getMonthName(this.selectedMonth)} ${this.selectedYear}?`)) {
      return;
    }

    this.markingPaid = true;
    this.payrollService.markPaid(this.selectedMonth, this.selectedYear).subscribe({
      next: (res) => {
        this.markingPaid = false;
        this.feedbackMessage = `All salaries for ${this.getMonthName(this.selectedMonth)} ${this.selectedYear} have been marked as PAID!`;
        this.summary = res.data;
        this.applyFilters();
      },
      error: (err) => {
        this.markingPaid = false;
        this.errorMessage = err?.error?.message || 'Failed to mark payroll as paid.';
      }
    });
  }

  viewPayslip(record: PayrollRecordItem): void {
    this.selectedPayslip = record;
    this.showPayslipModal = true;
  }

  closePayslipModal(): void {
    this.showPayslipModal = false;
    this.selectedPayslip = null;
  }

  printPayslip(): void {
    const el = document.getElementById('printablePayslipContent');
    if (!el) {
      window.print();
      return;
    }

    const printWin = window.open('', '_blank', 'width=850,height=900');
    if (!printWin) {
      window.print();
      return;
    }

    const title = `Payslip_${this.selectedPayslip?.employeeCode || 'Employee'}_${this.selectedPayslip?.monthLabel || 'Month'}`.replace(/\s+/g, '_');

    printWin.document.write(`
      <!DOCTYPE html>
      <html>
        <head>
          <title>${title}</title>
          <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css">
          <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css">
          <style>
            @page {
              size: A4 portrait;
              margin: 15mm;
            }
            body {
              font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Helvetica, Arial, sans-serif;
              background: #ffffff !important;
              color: #111827;
              padding: 10px;
              margin: 0;
            }
            .brand-box {
              width: 44px;
              height: 44px;
              display: flex;
              align-items: center;
              justify-content: center;
              border-radius: 8px;
            }
            * {
              -webkit-print-color-adjust: exact !important;
              print-color-adjust: exact !important;
            }
          </style>
        </head>
        <body>
          <div class="container-fluid p-0">
            ${el.innerHTML}
          </div>
        </body>
      </html>
    `);

    printWin.document.close();
    printWin.focus();

    setTimeout(() => {
      printWin.print();
      printWin.close();
    }, 450);
  }

  getMonthName(m: number): string {
    const found = this.months.find((item) => item.value === m);
    return found ? found.label : `Month ${m}`;
  }
}
