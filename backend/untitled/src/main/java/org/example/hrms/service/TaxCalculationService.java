package org.example.hrms.service;

import org.example.hrms.model.IncomeTaxDeclaration;
import org.springframework.stereotype.Service;

@Service
public class TaxCalculationService {

    public IncomeTaxDeclaration calculateTaxes(IncomeTaxDeclaration dec, double annualGross) {
        dec.setGrossAnnualSalary(annualGross);

        // 1. Calculate Old Regime Deductions
        double stdDedOld = 50000.0;
        double sec80c = Math.min(150000.0, dec.getSection80c() != null ? dec.getSection80c() : 0.0);
        double sec80d = Math.min(50000.0, dec.getSection80d() != null ? dec.getSection80d() : 0.0);
        double sec24b = Math.min(200000.0, dec.getHomeLoanInterest24b() != null ? dec.getHomeLoanInterest24b() : 0.0);
        double sec80ccd = Math.min(50000.0, dec.getNps80ccd1b() != null ? dec.getNps80ccd1b() : 0.0);

        // HRA Estimate: up to 40% of basic or actual rent minus 10%
        double rent = dec.getHraAnnualRentPaid() != null ? dec.getHraAnnualRentPaid() : 0.0;
        double basicSalary = annualGross * 0.50; // Standard 50% basic
        double hraExemption = 0.0;
        if (rent > 0) {
            double rentMinus10Percent = Math.max(0, rent - (0.10 * basicSalary));
            double maxHraLimit = 0.40 * basicSalary;
            hraExemption = Math.min(rentMinus10Percent, maxHraLimit);
        }

        double totalDeductionsOld = stdDedOld + sec80c + sec80d + sec24b + sec80ccd + hraExemption;
        dec.setTotalOldDeductions(Math.round(totalDeductionsOld * 100.0) / 100.0);

        // 2. Taxable Income Old
        double taxableOld = Math.max(0, annualGross - totalDeductionsOld);
        dec.setTaxableIncomeOld(Math.round(taxableOld * 100.0) / 100.0);

        // 3. Taxable Income New (Standard Deduction of 75,000)
        double stdDedNew = 75000.0;
        double taxableNew = Math.max(0, annualGross - stdDedNew);
        dec.setTaxableIncomeNew(Math.round(taxableNew * 100.0) / 100.0);

        // 4. Compute Tax Under Old Regime
        double taxOld = computeOldRegimeTax(taxableOld);
        dec.setTaxPayableOld(Math.round(taxOld * 100.0) / 100.0);

        // 5. Compute Tax Under New Regime
        double taxNew = computeNewRegimeTax(taxableNew);
        dec.setTaxPayableNew(Math.round(taxNew * 100.0) / 100.0);

        // 6. Savings & Recommendation
        double savings = Math.abs(taxOld - taxNew);
        dec.setTaxSavings(Math.round(savings * 100.0) / 100.0);

        String recommendation = taxNew <= taxOld ? "NEW" : "OLD";
        dec.setRecommendedRegime(recommendation);

        return dec;
    }

    private double computeOldRegimeTax(double income) {
        if (income <= 500000.0) {
            return 0.0; // Section 87A rebate
        }
        double tax = 0.0;
        if (income > 1000000.0) {
            tax += (income - 1000000.0) * 0.30;
            tax += 500000.0 * 0.20; // 5L to 10L
            tax += 250000.0 * 0.05; // 2.5L to 5L
        } else if (income > 500000.0) {
            tax += (income - 500000.0) * 0.20;
            tax += 250000.0 * 0.05; // 2.5L to 5L
        } else if (income > 250000.0) {
            tax += (income - 250000.0) * 0.05;
        }

        // Add 4% Health & Education Cess
        return tax * 1.04;
    }

    private double computeNewRegimeTax(double income) {
        if (income <= 700000.0) {
            return 0.0; // Section 87A rebate under New Regime
        }
        double tax = 0.0;
        if (income > 1500000.0) {
            tax += (income - 1500000.0) * 0.30;
            tax += 300000.0 * 0.20; // 12L to 15L
            tax += 200000.0 * 0.15; // 10L to 12L
            tax += 300000.0 * 0.10; // 7L to 10L
            tax += 400000.0 * 0.05; // 3L to 7L
        } else if (income > 1200000.0) {
            tax += (income - 1200000.0) * 0.20;
            tax += 200000.0 * 0.15;
            tax += 300000.0 * 0.10;
            tax += 400000.0 * 0.05;
        } else if (income > 1000000.0) {
            tax += (income - 1000000.0) * 0.15;
            tax += 300000.0 * 0.10;
            tax += 400000.0 * 0.05;
        } else if (income > 700000.0) {
            tax += (income - 700000.0) * 0.10;
            tax += 400000.0 * 0.05;
        } else if (income > 300000.0) {
            tax += (income - 300000.0) * 0.05;
        }

        // Add 4% Cess
        return tax * 1.04;
    }
}
