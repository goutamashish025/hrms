import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';

export interface CompanyHoliday {
  id?: number;
  name: string;
  holidayDate: string;
  dayOfWeek?: string;
  type: string; // 'National' | 'Public' | 'Optional'
  description?: string;
}

@Injectable({
  providedIn: 'root'
})
export class HolidayService {
  private http = inject(HttpClient);
  private baseUrl = `${environment.apiUrl}/holidays`;

  getHolidays(): Observable<any> {
    return this.http.get(this.baseUrl);
  }

  getUpcomingHolidays(): Observable<any> {
    return this.http.get(`${this.baseUrl}/upcoming`);
  }

  addHoliday(holiday: CompanyHoliday): Observable<any> {
    return this.http.post(this.baseUrl, holiday);
  }

  updateHoliday(id: number, holiday: CompanyHoliday): Observable<any> {
    return this.http.put(`${this.baseUrl}/${id}`, holiday);
  }

  deleteHoliday(id: number): Observable<any> {
    return this.http.delete(`${this.baseUrl}/${id}`);
  }
}
