import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';

export interface CompOffGrantItem {
  id?: number;
  employee?: any;
  workedDate: string;
  compOffDays: number;
  reason: string;
  status: 'PENDING' | 'APPROVED' | 'REJECTED';
  approvedBy?: any;
  processedAt?: string;
  appliedAt?: string;
}

@Injectable({
  providedIn: 'root'
})
export class CompOffService {
  private http = inject(HttpClient);
  private baseUrl = `${environment.apiUrl}/comp-off`;

  apply(payload: { workedDate: string; days?: number; reason: string }): Observable<any> {
    return this.http.post(`${this.baseUrl}/apply`, payload);
  }

  getMyCompOffGrants(): Observable<any> {
    return this.http.get(`${this.baseUrl}/my`);
  }

  getPendingCompOffGrants(): Observable<any> {
    return this.http.get(`${this.baseUrl}/pending`);
  }

  approve(id: number): Observable<any> {
    return this.http.put(`${this.baseUrl}/${id}/approve`, {});
  }

  reject(id: number, notes?: string): Observable<any> {
    const url = notes ? `${this.baseUrl}/${id}/reject?notes=${encodeURIComponent(notes)}` : `${this.baseUrl}/${id}/reject`;
    return this.http.put(url, {});
  }
}
