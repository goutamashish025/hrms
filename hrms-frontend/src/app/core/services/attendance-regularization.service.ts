import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';

export interface WorkHoursSummary {
  date: string;
  checkIn: string;
  checkOut: string;
  grossHoursDisplay: string;
  grossHours: number;
  progressPercent: number;
  status: 'FULL_DAY' | 'HALF_DAY' | 'SHORT_HOURS' | 'NOT_PUNCHED';
  statusColor: 'success' | 'warning' | 'danger' | 'secondary';
  complianceNote: string;
}

export interface AttendanceRegularizationItem {
  id?: number;
  employee?: any;
  regularizationDate: string;
  requestedCheckIn: string;
  requestedCheckOut: string;
  reason: string;
  status?: string;
  approvedBy?: any;
  managerNotes?: string;
  appliedAt?: string;
}

@Injectable({
  providedIn: 'root'
})
export class AttendanceRegularizationService {
  private http = inject(HttpClient);
  private baseUrl = `${environment.apiUrl}/attendance`;

  getTodayWorkHours(): Observable<any> {
    return this.http.get(`${this.baseUrl}/today-work-hours`);
  }

  applyRegularization(data: { date: string; checkIn: string; checkOut: string; reason: string }): Observable<any> {
    return this.http.post(`${this.baseUrl}/regularize`, data);
  }

  getMyRegularizations(): Observable<any> {
    return this.http.get(`${this.baseUrl}/regularizations/my`);
  }

  getPendingRegularizations(): Observable<any> {
    return this.http.get(`${this.baseUrl}/regularizations/pending`);
  }

  approve(id: number): Observable<any> {
    return this.http.put(`${this.baseUrl}/regularizations/${id}/approve`, {});
  }

  reject(id: number, notes?: string): Observable<any> {
    const url = notes
      ? `${this.baseUrl}/regularizations/${id}/reject?notes=${encodeURIComponent(notes)}`
      : `${this.baseUrl}/regularizations/${id}/reject`;
    return this.http.put(url, {});
  }
}
