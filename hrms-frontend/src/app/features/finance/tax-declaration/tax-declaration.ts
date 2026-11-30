import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { TaxService, TaxDeclaration } from '../../../core/services/tax.service';
import { ToastService } from '../../../core/services/toast.service';

@Component({
  selector: 'app-tax-declaration',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './tax-declaration.html',
  styleUrls: ['./tax-declaration.scss']
})
export class TaxDeclarationComponent implements OnInit {
  private taxService = inject(TaxService);
  private toast = inject(ToastService);

  loading = true;
  saving = false;
  selectedFinancialYear = '2026-2027';
  financialYears = ['2026-2027', '2025-2026'];

  declaration: TaxDeclaration = {
    financialYear: '2026-2027',
    selectedRegime: 'NEW',
    grossAnnualSalary: 900000,
    standardDeduction: 75000,
    section80c: 150000,
    section80d: 25000,
    hraAnnualRentPaid: 180000,
    hraExemptionCalculated: 0,
    landlordPan: '',
    homeLoanInterest24b: 0,
    nps80ccd1b: 50000,
    totalOldRegimeDeductions: 0,
    taxableIncomeOldRegime: 0,
    taxableIncomeNewRegime: 0,
    estimatedTaxOldRegime: 0,
    estimatedTaxNewRegime: 0,
    taxSavedWithOldRegime: 0,
    recommendedRegime: 'NEW',
    submissionStatus: 'DRAFT'
  };

  ngOnInit(): void {
    this.loadDeclaration();
  }

  loadDeclaration(): void {
    this.loading = true;
    this.taxService.getDeclaration(this.selectedFinancialYear).subscribe({
      next: (res) => {
        this.loading = false;
        if (res && res.data) {
          this.declaration = res.data;
          this.recalculateClientSide();
        }
      },
      error: (err) => {
        this.loading = false;
        console.error('Failed to load tax declaration', err);
        this.toast.error('Failed to load tax declaration details', 'Tax Portal');
      }
    });
  }

  selectRegime(regime: 'OLD' | 'NEW'): void {
    this.declaration.selectedRegime = regime;
    this.toast.info(`Switched active declaration to ${regime === 'NEW' ? 'New Tax Regime (Section 115BAC)' : 'Old Tax Regime with Deductions'}`, 'Regime Selected');
  }

  onInputChange(): void {
    this.recalculateClientSide();
  }

  recalculateClientSide(): void {
    const gross = this.declaration.grossAnnualSalary || 0;

    // 1. Old Regime
    // Standard deduction for old regime is 50,000
    const stdOld = 50000;
    const c80 = Math.min(this.declaration.section80c || 0, 150000);
    const d80 = Math.min(this.declaration.section80d || 0, 75000);
    const loan24 = Math.min(this.declaration.homeLoanInterest24b || 0, 200000);
    const nps = Math.min(this.declaration.nps80ccd1b || 0, 50000);

    // Basic HRA approximation (40% of basic, basic assumed 50% of gross)
    const basicPay = gross * 0.50;
    const rentPaid = this.declaration.hraAnnualRentPaid || 0;
    const rentOver10Pct = Math.max(0, rentPaid - (basicPay * 0.10));
    const hraCap = basicPay * 0.40;
    const hraExempt = Math.min(rentPaid > 0 ? rentOver10Pct : 0, hraCap);
    this.declaration.hraExemptionCalculated = Math.round(hraExempt);

    const totalDeductions = stdOld + c80 + d80 + loan24 + nps + hraExempt;
    this.declaration.totalOldRegimeDeductions = Math.round(totalDeductions);

    const taxableOld = Math.max(0, gross - totalDeductions);
    this.declaration.taxableIncomeOldRegime = Math.round(taxableOld);

    // Old Regime Tax computation
    let taxOld = 0;
    if (taxableOld <= 250000) {
      taxOld = 0;
    } else if (taxableOld <= 500000) {
      taxOld = (taxableOld - 250000) * 0.05;
    } else if (taxableOld <= 1000000) {
      taxOld = 12500 + (taxableOld - 500000) * 0.20;
    } else {
      taxOld = 12500 + 100000 + (taxableOld - 1000000) * 0.30;
    }
    // Rebate 87A for Old Regime if taxable <= 500,000
    if (taxableOld <= 500000) taxOld = 0;
    taxOld = taxOld * 1.04; // 4% cess
    this.declaration.estimatedTaxOldRegime = Math.round(taxOld);

    // 2. New Regime (FY 2026-27 / FY 2024-25 Budget: Standard Deduction 75,000)
    const stdNew = 75000;
    const taxableNew = Math.max(0, gross - stdNew);
    this.declaration.taxableIncomeNewRegime = Math.round(taxableNew);

    let taxNew = 0;
    if (taxableNew <= 300000) {
      taxNew = 0;
    } else if (taxableNew <= 700000) {
      taxNew = (taxableNew - 300000) * 0.05;
    } else if (taxableNew <= 1000000) {
      taxNew = 20000 + (taxableNew - 700000) * 0.10;
    } else if (taxableNew <= 1200000) {
      taxNew = 50000 + (taxableNew - 1000000) * 0.15;
    } else if (taxableNew <= 1500000) {
      taxNew = 80000 + (taxableNew - 1200000) * 0.20;
    } else {
      taxNew = 140000 + (taxableNew - 1500000) * 0.30;
    }
    // Rebate 87A for New Regime if taxable <= 700,000
    if (taxableNew <= 700000) taxNew = 0;
    taxNew = taxNew * 1.04; // 4% cess
    this.declaration.estimatedTaxNewRegime = Math.round(taxNew);

    // Difference and Recommendation
    this.declaration.taxSavedWithOldRegime = Math.round(taxNew - taxOld);
    this.declaration.recommendedRegime = taxOld < taxNew ? 'OLD' : 'NEW';
  }

  save(status: 'DRAFT' | 'SUBMITTED'): void {
    this.saving = true;
    this.declaration.submissionStatus = status;

    this.taxService.saveDeclaration(this.declaration).subscribe({
      next: (res) => {
        this.saving = false;
        if (res && res.data) {
          this.declaration = res.data;
        }
        if (status === 'SUBMITTED') {
          this.toast.success('Tax declaration submitted successfully for HR & Payroll processing!', 'Submission Completed');
        } else {
          this.toast.info('Tax declaration saved as draft.', 'Draft Saved');
        }
      },
      error: (err) => {
        this.saving = false;
        console.error('Failed to save declaration', err);
        this.toast.error('Failed to save declaration. Please try again.', 'Error');
      }
    });
  }
}
