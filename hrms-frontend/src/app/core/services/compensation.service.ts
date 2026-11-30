import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface SalaryGrade {
  id: number;
  gradeCode: string;
  gradeName: string;
  minSalary: number;
  midSalary: number;
  maxSalary: number;
  experienceYearsMin: number;
  experienceYearsMax: number;
  description: string;
}

export interface CompaRatioEmployee {
  employeeId: number;
  fullName: string;
  employeeCode: string;
  department: string;
  designation: string;
  salary: number;
  gradeCode: string;
  gradeName: string;
  gradeMidpoint: number;
  compaRatio: number;
  equityStatus: 'UNDERPAID_CRITICAL' | 'BALANCED' | 'OVERPAID';
  appraisalBand: string;
  appraisalScore: number;
  recommendedAdjustment: number;
  flightRiskLevel: 'HIGH' | 'MEDIUM' | 'LOW';
}

export interface MeritCycle {
  department: string;
  eligibleEmployees: number;
  totalCurrentSalary: number;
  allocatedPoolPercentage: number;
  poolBudgetAmount: number;
  plannedHikesTotal: number;
  remainingBudget: number;
  employees: CompaRatioEmployee[];
}

export interface AllocateHikeRequest {
  employeeId: number;
  hikePercentage: number;
  justification?: string;
}

@Injectable({
  providedIn: 'root'
})
export class CompensationService {
  private apiUrl = 'http://localhost:8080/api/compensation';

  constructor(private http: HttpClient) {}

  getGrades(): Observable<any> {
    return this.http.get<any>(`${this.apiUrl}/grades`);
  }

  getCompaMatrix(department?: string, equityStatus?: string): Observable<any> {
    let params = new HttpParams();
    if (department && department !== 'ALL') {
      params = params.set('department', department);
    }
    if (equityStatus && equityStatus !== 'ALL') {
      params = params.set('equityStatus', equityStatus);
    }
    return this.http.get<any>(`${this.apiUrl}/compa-matrix`, { params });
  }

  getMeritCycle(department?: string): Observable<any> {
    let params = new HttpParams();
    if (department) {
      params = params.set('department', department);
    }
    return this.http.get<any>(`${this.apiUrl}/merit-cycle`, { params });
  }

  allocateHike(req: AllocateHikeRequest): Observable<any> {
    return this.http.post<any>(`${this.apiUrl}/allocate-hike`, req);
  }
}
