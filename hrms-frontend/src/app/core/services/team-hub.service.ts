import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface TeamMemberCard {
  id: number;
  employeeCode: string;
  firstName: string;
  lastName: string;
  email: string;
  phone: string;
  designation: string;
  department: string;
  dateOfJoining: string;
  active: boolean;
  todayStatus: 'IN_OFFICE' | 'WORK_FROM_HOME' | 'ON_LEAVE' | 'NOT_CHECKED_IN';
  checkInTime: string;
  checkOutTime: string;
  hoursWorkedToday: number;
  casualLeaveRemaining: number;
  sickLeaveRemaining: number;
  paidLeaveRemaining: number;
}

export interface TeamHubOverview {
  totalMembers: number;
  presentToday: number;
  wfhToday: number;
  onLeaveToday: number;
  notCheckedInToday: number;
  pendingLeaveRequests: number;
  pendingWfhRequests: number;
  managerName: string;
  managerDepartment: string;
  members: TeamMemberCard[];
}

export interface TeamAttendanceLog {
  id: number;
  employeeId: number;
  employeeName: string;
  employeeCode: string;
  department: string;
  date: string;
  checkIn: string;
  checkOut: string;
  status: string;
  hoursWorked: number;
  withinGeofence: boolean;
}

export interface TeamLeaveRecord {
  id: number;
  employeeId: number;
  employeeName: string;
  employeeCode: string;
  leaveType: string;
  startDate: string;
  endDate: string;
  days: number;
  reason: string;
  status: 'PENDING' | 'APPROVED' | 'REJECTED' | 'CANCELLED';
  appliedAt: string;
  managerRemarks?: string;
}

export interface TeamWfhRecord {
  id: number;
  employeeId: number;
  employeeName: string;
  employeeCode: string;
  date: string;
  reason: string;
  status: 'PENDING' | 'APPROVED' | 'REJECTED';
  appliedAt: string;
  managerRemarks?: string;
}

@Injectable({
  providedIn: 'root'
})
export class TeamHubService {
  private apiUrl = 'http://localhost:8080/api/team-hub';

  constructor(private http: HttpClient) {}

  getOverview(): Observable<any> {
    return this.http.get<any>(`${this.apiUrl}/overview`);
  }

  getAttendance(date?: string): Observable<any> {
    let params = new HttpParams();
    if (date) params = params.set('date', date);
    return this.http.get<any>(`${this.apiUrl}/attendance`, { params });
  }

  getLeaves(status?: string): Observable<any> {
    let params = new HttpParams();
    if (status && status !== 'ALL') params = params.set('status', status);
    return this.http.get<any>(`${this.apiUrl}/leaves`, { params });
  }

  getWfh(status?: string): Observable<any> {
    let params = new HttpParams();
    if (status && status !== 'ALL') params = params.set('status', status);
    return this.http.get<any>(`${this.apiUrl}/wfh`, { params });
  }

  actionLeave(id: number, action: 'APPROVE' | 'REJECT', remarks: string = ''): Observable<any> {
    return this.http.post<any>(`${this.apiUrl}/leaves/${id}/action`, { action, remarks });
  }

  actionWfh(id: number, action: 'APPROVE' | 'REJECT', remarks: string = ''): Observable<any> {
    return this.http.post<any>(`${this.apiUrl}/wfh/${id}/action`, { action, remarks });
  }
}
