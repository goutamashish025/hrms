import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';

export interface EmployeeItem {
  id: number;
  employeeCode: string;
  firstName: string;
  lastName: string;
  fullName: string;
  email: string;
  phone: string;
  designation: string;
  department: string;
  role: string;
  active: boolean;
  dateOfJoining?: string;
  dateOfBirth?: string;
  managerId?: number;
  managerName?: string;
  managerEmail?: string;
  salary?: number;
  avatarUrl: string;
}

export interface PageResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  size: number;
  number: number;
  first: boolean;
  last: boolean;
}

@Injectable({ providedIn: 'root' })
export class EmployeeService {
  private http = inject(HttpClient);
  private baseUrl = `${environment.apiUrl}/users`;

  getDirectory(params: {
    search?: string;
    department?: string;
    role?: string;
    active?: boolean;
    page?: number;
    size?: number;
  }): Observable<{ status: string; message: string; data: PageResponse<EmployeeItem> }> {
    let httpParams = new HttpParams();

    if (params.search) httpParams = httpParams.set('search', params.search);
    if (params.department) httpParams = httpParams.set('department', params.department);
    if (params.role) httpParams = httpParams.set('role', params.role);
    if (params.active !== undefined) httpParams = httpParams.set('active', params.active.toString());
    if (params.page !== undefined) httpParams = httpParams.set('page', params.page.toString());
    if (params.size !== undefined) httpParams = httpParams.set('size', params.size.toString());

    return this.http.get<any>(`${this.baseUrl}/directory`, { params: httpParams });
  }

  getDepartments(): Observable<{ status: string; message: string; data: string[] }> {
    return this.http.get<any>(`${this.baseUrl}/departments`);
  }

  getProfile(id: number): Observable<{ status: string; message: string; data: EmployeeItem }> {
    return this.http.get<any>(`${this.baseUrl}/${id}/profile`);
  }

  updateEmployee(id: number, data: any): Observable<{ status: string; message: string; data: EmployeeItem }> {
    return this.http.put<any>(`${this.baseUrl}/${id}`, data);
  }

  toggleActiveStatus(id: number): Observable<{ status: string; message: string; data: boolean }> {
    return this.http.patch<any>(`${this.baseUrl}/${id}/toggle-status`, {});
  }
}
