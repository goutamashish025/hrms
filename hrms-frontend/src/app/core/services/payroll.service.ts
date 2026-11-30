import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';

export interface PayrollRecordItem {
  id: number;
  employeeId: number;
  employeeCode: string;
  employeeName: string;
  email: string;
  designation: string;
  department: string;
  month: number;
  year: number;
  monthLabel: string;
  paymentDate: string;
  basicPay: number;
  hra: number;
  specialAllowance: number;
  conveyanceAllowance: number;
  grossSalary: number;
  pfDeduction: number;
  professionalTax: number;
  lossOfPayDays: number;
  lossOfPayAmount: number;
  totalDeductions: number;
  netSalary: number;
  status: 'DRAFT' | 'PROCESSED' | 'PAID';
  notes: string;
}

export interface PayrollSummary {
  month: number;
  year: number;
  monthLabel: string;
  totalEmployees: number;
  totalGrossSalary: number;
  totalDeductions: number;
  totalNetDisbursed: number;
  isProcessed: boolean;
  isAllPaid: boolean;
  records: PayrollRecordItem[];
}

@Injectable({ providedIn: 'root' })
export class PayrollService {
  private http = inject(HttpClient);
  private baseUrl = `${environment.apiUrl}/payroll`;

  getSummary(month: number, year: number): Observable<{ status: string; message: string; data: PayrollSummary }> {
    const params = new HttpParams().set('month', month.toString()).set('year', year.toString());
    return this.http.get<any>(`${this.baseUrl}/summary`, { params });
  }

  processPayroll(month: number, year: number, notes?: string): Observable<{ status: string; message: string; data: PayrollSummary }> {
    return this.http.post<any>(`${this.baseUrl}/process`, { month, year, notes });
  }

  markPaid(month: number, year: number): Observable<{ status: string; message: string; data: PayrollSummary }> {
    const params = new HttpParams().set('month', month.toString()).set('year', year.toString());
    return this.http.patch<any>(`${this.baseUrl}/mark-paid`, {}, { params });
  }

  getMyPayslips(): Observable<{ status: string; message: string; data: PayrollRecordItem[] }> {
    return this.http.get<any>(`${this.baseUrl}/my-payslips`);
  }

  getPayslip(id: number): Observable<{ status: string; message: string; data: PayrollRecordItem }> {
    return this.http.get<any>(`${this.baseUrl}/${id}`);
  }
}
