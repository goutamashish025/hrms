import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface OnboardEmployeeRequest {
  firstName: string;
  lastName: string;
  email: string;
  phone: string;
  dateOfBirth?: string;
  dateOfJoining?: string;
  department: string;
  designation: string;
  role: string;
  managerId?: number;
  salary?: number;
  shiftId?: number;
  password?: string;
}

export interface ResignationRequest {
  proposedLastWorkingDay?: string;
  noticePeriodDays?: number;
  reason: string;
  feedback?: string;
}

export interface ClearanceUpdateRequest {
  departmentType: 'MANAGER' | 'IT' | 'FINANCE' | 'HR';
  cleared: boolean;
  notes?: string;
  finalSettlementAmount?: number;
  officialLastWorkingDay?: string;
}

export interface EmployeeExitItem {
  id: number;
  employeeId: number;
  employeeCode: string;
  employeeName: string;
  employeeEmail: string;
  department: string;
  designation: string;
  dateOfJoining: string;
  resignationDate: string;
  proposedLastWorkingDay: string;
  officialLastWorkingDay?: string;
  noticePeriodDays: number;
  reason: string;
  feedback?: string;
  status: 'SUBMITTED' | 'IN_NOTICE' | 'CLEARANCE_PENDING' | 'RELIEVED' | 'REJECTED' | 'WITHDRAWN';

  managerClearance: boolean;
  managerClearanceNotes?: string;

  itClearance: boolean;
  itClearanceNotes?: string;

  financeClearance: boolean;
  financeClearanceNotes?: string;

  hrClearance: boolean;
  hrClearanceNotes?: string;

  finalSettlementAmount?: number;
  relievingLetterIssued: boolean;

  approvedByName?: string;
  createdAt: string;
  relievedAt?: string;
}

export interface RelievingLetter {
  letterNumber: string;
  employeeName: string;
  employeeCode: string;
  designation: string;
  department: string;
  dateOfJoining: string;
  dateOfRelieving: string;
  reason: string;
  authorizedSignatory: string;
  companyName: string;
  issueDate: string;
}

@Injectable({
  providedIn: 'root'
})
export class LifecycleService {
  private baseUrl = 'http://localhost:8080/api/lifecycle';

  constructor(private http: HttpClient) {}

  onboardEmployee(req: OnboardEmployeeRequest): Observable<any> {
    return this.http.post<any>(`${this.baseUrl}/onboard`, req);
  }

  submitResignation(req: ResignationRequest): Observable<any> {
    return this.http.post<any>(`${this.baseUrl}/resignation`, req);
  }

  getMyExit(): Observable<any> {
    return this.http.get<any>(`${this.baseUrl}/my-exit`);
  }

  getAllExits(status?: string): Observable<any> {
    let params = new HttpParams();
    if (status && status !== 'ALL') params = params.set('status', status);
    return this.http.get<any>(`${this.baseUrl}/exits`, { params });
  }

  updateClearance(id: number, req: ClearanceUpdateRequest): Observable<any> {
    return this.http.put<any>(`${this.baseUrl}/exits/${id}/clearance`, req);
  }

  finalizeRelief(id: number): Observable<any> {
    return this.http.post<any>(`${this.baseUrl}/exits/${id}/relieve`, {});
  }

  getRelievingLetter(id: number): Observable<any> {
    return this.http.get<any>(`${this.baseUrl}/exits/${id}/relieving-letter`);
  }
}
