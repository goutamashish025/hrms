import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { PayrollService, PayrollRecordItem } from '../../../core/services/payroll.service';

@Component({
  selector: 'app-my-payslips',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './my-payslips.html',
  styleUrls: ['./my-payslips.scss']
})
export class MyPayslipsComponent implements OnInit {
  private payrollService = inject(PayrollService);

  payslips: PayrollRecordItem[] = [];
  loading = false;

  selectedPayslip: PayrollRecordItem | null = null;
  showPayslipModal = false;

  ngOnInit(): void {
    this.loadMyPayslips();
  }

  loadMyPayslips(): void {
    this.loading = true;
    this.payrollService.getMyPayslips().subscribe({
      next: (res) => {
        this.loading = false;
        if (res && res.data) {
          this.payslips = res.data;
        }
      },
      error: (err) => {
        this.loading = false;
        console.error('Failed to load payslips', err);
      }
    });
  }

  viewPayslip(item: PayrollRecordItem): void {
    this.selectedPayslip = item;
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
}
