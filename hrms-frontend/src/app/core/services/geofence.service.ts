import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface OfficeBranchItem {
  id: number;
  branchName: string;
  city: string;
  country: string;
  latitude: number;
  longitude: number;
  radiusMeters: number;
  currencyCode: string;
  isHq: boolean;
  timezone: string;
  employeeCount: number;
}

export interface GeofenceCheckInRequest {
  branchId: number;
  userLatitude: number;
  userLongitude: number;
  punchType: 'CHECK_IN' | 'CHECK_OUT';
  selfieData?: string;
}

export interface PunchRecordItem {
  id: number;
  employeeId: number;
  employeeName: string;
  employeeCode: string;
  branchName: string;
  punchType: string;
  latitude: number;
  longitude: number;
  distanceMeters: number;
  withinGeofence: boolean;
  workHoursToday: number;
  overtimeHours: number;
  compOffEarned: number;
  punchTime: string;
}

@Injectable({
  providedIn: 'root'
})
export class GeofenceService {
  private apiUrl = 'http://localhost:8080/api/geofence';

  constructor(private http: HttpClient) {}

  getBranches(): Observable<any> {
    return this.http.get<any>(`${this.apiUrl}/branches`);
  }

  punch(req: GeofenceCheckInRequest): Observable<any> {
    return this.http.post<any>(`${this.apiUrl}/punch`, req);
  }

  getMyPunches(): Observable<any> {
    return this.http.get<any>(`${this.apiUrl}/my-punches`);
  }

  getAllPunches(): Observable<any> {
    return this.http.get<any>(`${this.apiUrl}/all-punches`);
  }
}
