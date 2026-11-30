import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface OrgNode {
  id: number;
  employeeCode: string;
  fullName: string;
  designation: string;
  department: string;
  email: string;
  avatarUrl: string;
  role: string;
  salary?: number;
  directReportCount: number;
  children: OrgNode[];
  expanded?: boolean;
}

export interface SpanOfControlMetrics {
  totalEmployees: number;
  totalManagers: number;
  averageSpanOfControl: number;
  maxDirectReports: number;
  hierarchyDepth: number;
  orphanedCount: number;
}

export interface TransferManagerRequest {
  employeeId: number;
  newManagerId: number;
  newDepartment?: string;
  effectiveDate?: string;
  reason?: string;
}

@Injectable({
  providedIn: 'root'
})
export class OrgChartService {
  private apiUrl = 'http://localhost:8080/api/org-chart';

  constructor(private http: HttpClient) {}

  getTree(department?: string): Observable<any> {
    let params = new HttpParams();
    if (department && department !== 'ALL') {
      params = params.set('department', department);
    }
    return this.http.get<any>(`${this.apiUrl}/tree`, { params });
  }

  getSpanMetrics(): Observable<any> {
    return this.http.get<any>(`${this.apiUrl}/span-metrics`);
  }

  transferReporting(req: TransferManagerRequest): Observable<any> {
    return this.http.post<any>(`${this.apiUrl}/transfer`, req);
  }
}
