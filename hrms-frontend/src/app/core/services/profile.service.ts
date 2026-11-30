import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';

export interface Profile360 {
  id: number;
  employeeCode: string;
  firstName: string;
  lastName: string;
  email: string;
  phone: string;
  designation: string;
  department: string;
  role: string;
  salary: number;
  dateOfJoining: string;
  dateOfBirth: string;

  managerId?: number;
  managerName?: string;
  managerEmail?: string;

  // Banking
  bankAccountNumber: string;
  bankName: string;
  ifscCode: string;
  accountHolderName: string;

  // Statutory & Compliance
  panNumber: string;
  aadhaarNumber: string;
  uanNumber: string;
  pfNumber: string;

  // Personal & Emergency
  bloodGroup: string;
  maritalStatus: string;
  emergencyContactName: string;
  emergencyContactPhone: string;
  emergencyContactRelation: string;
  currentAddress: string;
  permanentAddress: string;
}

@Injectable({
  providedIn: 'root'
})
export class ProfileService {
  private http = inject(HttpClient);
  private baseUrl = `${environment.apiUrl}/profile`;

  getMyProfile(): Observable<any> {
    return this.http.get(`${this.baseUrl}/me`);
  }

  updateMyProfile(profile: Partial<Profile360>): Observable<any> {
    return this.http.put(`${this.baseUrl}/me`, profile);
  }
}
