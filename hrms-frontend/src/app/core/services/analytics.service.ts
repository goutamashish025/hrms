import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface DepartmentAnalytics {
  department: string;
  headcount: number;
  totalSalary: number;
  averageSalary: number;
  workforcePercentage: number;
}

export interface ReasonCount {
  reason: string;
  count: number;
}

export interface AttritionAnalytics {
  turnoverRatePercentage: number;
  totalExits: number;
  averageNoticePeriodDays: number;
  topExitReasons: ReasonCount[];
}

export interface ExecutiveDashboard {
  totalHeadcount: number;
  activeStaff: number;
  separatedStaff: number;
  monthlyPayrollDisbursed: number;
  averageSalary: number;
  openJobRequisitions: number;
  candidatesInPipeline: number;
  retentionRatePercentage: number;
  departmentBreakdown: DepartmentAnalytics[];
  attritionAnalytics: AttritionAnalytics;
}

export interface StatutoryRow {
  employeeCode: string;
  employeeName: string;
  department: string;
  grossSalary: number;
  basicPay: number;
  pfDeduction: number;
  employerPf: number;
  professionalTax: number;
  tdsDeduction: number;
  netDisbursed: number;
}

export interface StatutoryReport {
  month: number;
  year: number;
  coveredEmployeesCount: number;
  totalGrossSalary: number;
  totalEmployeePf: number;
  totalEmployerPf: number;
  totalProfessionalTax: number;
  totalTds: number;
  totalComplianceRemittance: number;
  records: StatutoryRow[];
}

export interface AnnouncementItem {
  id: number;
  title: string;
  content: string;
  category: 'POLICY_UPDATE' | 'URGENT_NOTICE' | 'CELEBRATION' | 'GENERAL';
  priority: 'NORMAL' | 'HIGH' | 'CRITICAL';
  targetDepartment: string;
  authorName: string;
  pinned: boolean;
  publishedAt: string;
  expiresAt?: string;
}

export interface CreateAnnouncementRequest {
  title: string;
  content: string;
  category: string;
  priority: string;
  targetDepartment?: string;
  pinned: boolean;
  expiresAt?: string;
}

@Injectable({
  providedIn: 'root'
})
export class AnalyticsService {
  private baseUrl = 'http://localhost:8080/api/analytics';
  private annUrl = 'http://localhost:8080/api/announcements';

  constructor(private http: HttpClient) {}

  getExecutiveDashboard(): Observable<any> {
    return this.http.get<any>(`${this.baseUrl}/executive`);
  }

  getStatutoryCompliance(month = 11, year = 2026): Observable<any> {
    const params = new HttpParams()
      .set('month', month.toString())
      .set('year', year.toString());
    return this.http.get<any>(`${this.baseUrl}/compliance`, { params });
  }

  exportComplianceCsvUrl(month = 11, year = 2026): string {
    return `${this.baseUrl}/compliance/export?month=${month}&year=${year}`;
  }

  getAllAnnouncements(): Observable<any> {
    return this.http.get<any>(this.annUrl);
  }

  createAnnouncement(req: CreateAnnouncementRequest): Observable<any> {
    return this.http.post<any>(this.annUrl, req);
  }

  deleteAnnouncement(id: number): Observable<any> {
    return this.http.delete<any>(`${this.annUrl}/${id}`);
  }
}
