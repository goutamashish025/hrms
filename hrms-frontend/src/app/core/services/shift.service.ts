import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface Shift {
  id?: number;
  name: string;
  shiftCode: string;
  startTime: string; // e.g. "09:00:00"
  endTime: string;   // e.g. "18:00:00"
  graceTimeMinutes: number;
  nightShift: boolean;
  color: string;
  description?: string;
}

export interface RosterEntry {
  id: number;
  employeeId: number;
  employeeCode: string;
  employeeName: string;
  department: string;
  shiftId: number;
  shiftName: string;
  shiftCode: string;
  startTime: string;
  endTime: string;
  color: string;
  nightShift: boolean;
  assignedDate: string; // "YYYY-MM-DD"
  notes?: string;
}

export interface AssignShiftRequest {
  employeeId: number;
  shiftId: number;
  assignedDate: string;
  notes?: string;
}

export interface BulkShiftAssignRequest {
  department?: string;
  shiftId: number;
  startDate: string;
  endDate: string;
  employeeIds?: number[];
  notes?: string;
}

@Injectable({
  providedIn: 'root'
})
export class ShiftService {
  private baseUrl = 'http://localhost:8080/api/shifts';

  constructor(private http: HttpClient) {}

  getAllShifts(): Observable<any> {
    return this.http.get<any>(this.baseUrl);
  }

  createOrUpdateShift(shift: Shift): Observable<any> {
    return this.http.post<any>(this.baseUrl, shift);
  }

  getRosterCalendar(startDate?: string, endDate?: string, department?: string): Observable<any> {
    let params = new HttpParams();
    if (startDate) params = params.set('startDate', startDate);
    if (endDate) params = params.set('endDate', endDate);
    if (department) params = params.set('department', department);
    return this.http.get<any>(`${this.baseUrl}/calendar`, { params });
  }

  getMyRoster(startDate?: string, endDate?: string): Observable<any> {
    let params = new HttpParams();
    if (startDate) params = params.set('startDate', startDate);
    if (endDate) params = params.set('endDate', endDate);
    return this.http.get<any>(`${this.baseUrl}/my-roster`, { params });
  }

  assignShift(request: AssignShiftRequest): Observable<any> {
    return this.http.post<any>(`${this.baseUrl}/assign`, request);
  }

  bulkAssignShifts(request: BulkShiftAssignRequest): Observable<any> {
    return this.http.post<any>(`${this.baseUrl}/bulk-assign`, request);
  }

  deleteAssignment(id: number): Observable<any> {
    return this.http.delete<any>(`${this.baseUrl}/roster/${id}`);
  }
}
