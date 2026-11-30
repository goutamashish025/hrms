import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface GiveSalaryRaiseRequest {
  employeeId: number;
  revisedSalary: number;
  effectiveDate: string; // YYYY-MM-DD
  revisedDesignation?: string;
  reason?: string;
  generateLetter?: boolean;
}

export interface SalaryIncrement {
  id: number;
  employeeId: number;
  employeeName: string;
  employeeCode: string;
  previousSalary: number;
  revisedSalary: number;
  hikeAmount: number;
  hikePercentage: number;
  effectiveDate: string;
  effectiveMonth: number;
  effectiveYear: number;
  reason: string;
  revisedDesignation?: string;
  letterReference?: string;
  approvedByName: string;
  createdAt: string;
}

export interface EarningsBreakdown {
  basic: number;
  hra: number;
  special: number;
  conveyance: number;
  gross: number;
}

export interface DeductionsBreakdown {
  pf: number;
  professionalTax: number;
  taxDeduction: number;
  totalDeductions: number;
}

export interface AnnualTaxProjection {
  annualGross: number;
  standardDeduction: number;
  section80cPf: number;
  taxableIncome: number;
  projectedAnnualTax: number;
  projectedAnnualTakeHome: number;
}

export interface MyFinanceSummary {
  employeeId: number;
  employeeName: string;
  employeeCode: string;
  department: string;
  designation: string;
  monthlyGrossSalary: number;
  monthlyNetTakeHome: number;
  annualCtc: number;
  annualTakeHome: number;
  earnings: EarningsBreakdown;
  deductions: DeductionsBreakdown;
  taxProjection: AnnualTaxProjection;
  latestHike?: SalaryIncrement;
  allIncrements: SalaryIncrement[];
  recentPayslips: any[];
  officialLetters: any[];
}

@Injectable({
  providedIn: 'root'
})
export class FinanceService {
  private apiUrl = 'http://localhost:8080/api/finance';

  constructor(private http: HttpClient) {}

  getMyFinanceSummary(): Observable<any> {
    return this.http.get<any>(`${this.apiUrl}/my-summary`);
  }

  giveSalaryRaise(req: GiveSalaryRaiseRequest): Observable<any> {
    return this.http.post<any>(`${this.apiUrl}/raise`, req);
  }

  getMyIncrements(): Observable<any> {
    return this.http.get<any>(`${this.apiUrl}/my-increments`);
  }

  getEmployeeIncrements(employeeId: number): Observable<any> {
    return this.http.get<any>(`${this.apiUrl}/increments/${employeeId}`);
  }
}
