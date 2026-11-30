import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface SuccessorCandidateItem {
  id: number;
  candidateId: number;
  candidateName: string;
  candidateCode: string;
  candidateDepartment: string;
  currentDesignation: string;
  readinessLevel: 'READY_NOW' | 'READY_1_YEAR' | 'READY_2_YEARS';
  performanceRating: string;
  flightRisk: string;
  developmentNeeds: string;
}

export interface SuccessionPlanItem {
  id: number;
  criticalRoleTitle: string;
  department: string;
  incumbentId?: number;
  incumbentName: string;
  incumbentCode: string;
  benchStrength: 'STRONG' | 'MODERATE' | 'CRITICAL_RISK';
  vacancyImpactScore: number;
  emergencyInterimPlan: string;
  successors: SuccessorCandidateItem[];
  createdAt: string;
}

export interface CreateSuccessionPlanRequest {
  criticalRoleTitle: string;
  department: string;
  incumbentId?: number;
  vacancyImpactScore?: number;
  emergencyInterimPlan?: string;
}

export interface AddSuccessorRequest {
  planId: number;
  candidateId: number;
  readinessLevel: string;
  developmentNeeds?: string;
}

@Injectable({
  providedIn: 'root'
})
export class SuccessionService {
  private apiUrl = 'http://localhost:8080/api/succession';

  constructor(private http: HttpClient) {}

  getPlans(): Observable<any> {
    return this.http.get<any>(`${this.apiUrl}/plans`);
  }

  createPlan(req: CreateSuccessionPlanRequest): Observable<any> {
    return this.http.post<any>(`${this.apiUrl}/plans`, req);
  }

  addSuccessor(req: AddSuccessorRequest): Observable<any> {
    return this.http.post<any>(`${this.apiUrl}/add-successor`, req);
  }
}
