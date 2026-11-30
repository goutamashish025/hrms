import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface ExpenseClaimItem {
  id: number;
  employeeId: number;
  employeeName: string;
  employeeCode: string;
  department: string;
  title: string;
  category: 'TRAVEL' | 'MEALS' | 'BROADBAND' | 'EQUIPMENT' | 'MEDICAL' | 'OTHER';
  amount: number;
  expenseDate: string;
  description: string;
  receiptFileName?: string;
  receiptUrl?: string;
  status: 'PENDING_MANAGER' | 'PENDING_FINANCE' | 'APPROVED' | 'REJECTED' | 'DISBURSED';
  managerApprovalNotes?: string;
  financeApprovalNotes?: string;
  payrollMonth?: number;
  payrollYear?: number;
  createdAt: string;
}

export interface CreateExpenseClaimRequest {
  title: string;
  category: string;
  amount: number;
  expenseDate: string;
  description: string;
  receiptFileName?: string;
}

export interface ApproveExpenseRequest {
  notes?: string;
  payrollMonth?: number;
  payrollYear?: number;
}

export interface RejectExpenseRequest {
  reason: string;
}

@Injectable({
  providedIn: 'root'
})
export class ExpenseService {
  private apiUrl = 'http://localhost:8080/api/expenses';

  constructor(private http: HttpClient) {}

  submitClaim(req: CreateExpenseClaimRequest): Observable<any> {
    return this.http.post<any>(this.apiUrl, req);
  }

  getMyClaims(): Observable<any> {
    return this.http.get<any>(`${this.apiUrl}/my`);
  }

  getManagerQueue(): Observable<any> {
    return this.http.get<any>(`${this.apiUrl}/manager-queue`);
  }

  getFinanceQueue(): Observable<any> {
    return this.http.get<any>(`${this.apiUrl}/finance-queue`);
  }

  approveByManager(id: number, req?: ApproveExpenseRequest): Observable<any> {
    return this.http.put<any>(`${this.apiUrl}/${id}/manager-approve`, req || {});
  }

  approveByFinance(id: number, req?: ApproveExpenseRequest): Observable<any> {
    return this.http.put<any>(`${this.apiUrl}/${id}/finance-approve`, req || {});
  }

  rejectClaim(id: number, reason: string): Observable<any> {
    return this.http.put<any>(`${this.apiUrl}/${id}/reject`, { reason });
  }
}
