import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';

export interface CelebrationItem {
  employeeId: number;
  employeeName: string;
  employeeCode: string;
  department: string;
  designation: string;
  avatarUrl: string;
  celebrationType: 'BIRTHDAY' | 'ANNIVERSARY';
  eventDate: string;
  daysUntil: number;
  dateDisplay: string;
  milestoneText: string;
  badge: string;
  isToday: boolean;
}

export interface WishPayload {
  targetUserId: number;
  wishType: 'BIRTHDAY' | 'ANNIVERSARY';
  message: string;
}

@Injectable({
  providedIn: 'root'
})
export class CelebrationService {
  private http = inject(HttpClient);
  private baseUrl = `${environment.apiUrl}/celebrations`;

  getUpcomingCelebrations(): Observable<any> {
    return this.http.get(`${this.baseUrl}/upcoming`);
  }

  sendWish(payload: WishPayload): Observable<any> {
    return this.http.post(`${this.baseUrl}/wish`, payload);
  }
}
