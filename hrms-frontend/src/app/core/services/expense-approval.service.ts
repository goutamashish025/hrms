import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface MultiTierExpenseItem {
  id: number;
  employeeId: number;
  employeeName: string;
  employeeCode: string;
  department: string;
  title: string;
  category: string;
  grossAmount: number;
  gstAmount: number;
  netAmount: number;
  expenseDate: string;
  description: string;
  receiptFileName?: string;
  status: string;
  currentApprovalStage: string;
  managerNotes?: string;
  financeNotes?: string;
  payrollMonth?: number;
  payrollYear?: number;
  createdAt: string;
}

export interface ExpenseSummaryStats {
  totalPendingManager: number;
  totalPendingFinance: number;
  totalApprovedForPayroll: number;
  totalDisbursedYtd: number;
  pendingCount: number;
}

export interface ProcessApprovalRequest {
  action: 'APPROVE' | 'REJECT';
  notes: string;
  approvalRole: 'MANAGER' | 'FINANCE';
}

@Injectable({
  providedIn: 'root'
})
export class ExpenseApprovalService {
  private apiUrl = 'http://localhost:8080/api/expenses/multi-tier';

  constructor(private http: HttpClient) {}

  getClaims(stage: string = 'ALL'): Observable<any> {
    const params = new HttpParams().set('stage', stage);
    return this.http.get<any>(`${this.apiUrl}/claims`, { params });
  }

  processApproval(id: number, req: ProcessApprovalRequest): Observable<any> {
    return this.http.post<any>(`${this.apiUrl}/claims/${id}/process`, req);
  }

  batchDisburse(payrollMonth: number, payrollYear: number): Observable<any> {
    return this.http.post<any>(`${this.apiUrl}/batch-disburse`, { payrollMonth, payrollYear });
  }

  getStats(): Observable<any> {
    return this.http.get<any>(`${this.apiUrl}/stats`);
  }
}
