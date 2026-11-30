import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface JobOpeningItem {
  id: number;
  jobCode: string;
  title: string;
  department: string;
  employmentType: string;
  experienceLevel: string;
  openPositions: number;
  minSalary?: number;
  maxSalary?: number;
  location: string;
  description?: string;
  requirements?: string;
  status: 'DRAFT' | 'ACTIVE' | 'ON_HOLD' | 'CLOSED';
  hiringManagerId?: number;
  hiringManagerName?: string;
  candidateCount: number;
  createdAt: string;
}

export interface CreateJobOpeningRequest {
  title: string;
  department: string;
  employmentType: string;
  experienceLevel: string;
  openPositions: number;
  minSalary?: number;
  maxSalary?: number;
  location?: string;
  description?: string;
  requirements?: string;
  hiringManagerId?: number;
}

export interface CandidateItem {
  id: number;
  jobOpeningId: number;
  jobTitle: string;
  jobDepartment: string;
  candidateName: string;
  email: string;
  phone: string;
  currentCompany?: string;
  experienceYears: number;
  resumeUrl?: string;
  source: string;
  stage: 'APPLIED' | 'SCREENING' | 'TECH_ROUND_1' | 'TECH_ROUND_2' | 'HR_ROUND' | 'OFFERED' | 'HIRED' | 'REJECTED';
  rating: number;
  notes?: string;
  offeredCtc?: number;
  appliedAt: string;
}

export interface CreateCandidateRequest {
  jobOpeningId: number;
  candidateName: string;
  email: string;
  phone: string;
  currentCompany?: string;
  experienceYears?: number;
  source?: string;
  notes?: string;
}

export interface UpdateCandidateStageRequest {
  stage: string;
  rating?: number;
  notes?: string;
  offeredCtc?: number;
}

@Injectable({
  providedIn: 'root'
})
export class RecruitmentService {
  private baseUrl = 'http://localhost:8080/api/recruitment';

  constructor(private http: HttpClient) {}

  getAllJobs(status?: string, department?: string): Observable<any> {
    let params = new HttpParams();
    if (status && status !== 'ALL') params = params.set('status', status);
    if (department && department !== 'ALL') params = params.set('department', department);
    return this.http.get<any>(`${this.baseUrl}/jobs`, { params });
  }

  createJob(req: CreateJobOpeningRequest): Observable<any> {
    return this.http.post<any>(`${this.baseUrl}/jobs`, req);
  }

  updateJobStatus(id: number, status: string): Observable<any> {
    const params = new HttpParams().set('status', status);
    return this.http.patch<any>(`${this.baseUrl}/jobs/${id}/status`, {}, { params });
  }

  getAllCandidates(stage?: string): Observable<any> {
    let params = new HttpParams();
    if (stage && stage !== 'ALL') params = params.set('stage', stage);
    return this.http.get<any>(`${this.baseUrl}/candidates`, { params });
  }

  createCandidate(req: CreateCandidateRequest): Observable<any> {
    return this.http.post<any>(`${this.baseUrl}/candidates`, req);
  }

  updateCandidateStage(id: number, req: UpdateCandidateStageRequest): Observable<any> {
    return this.http.put<any>(`${this.baseUrl}/candidates/${id}/stage`, req);
  }

  hireAndOnboardCandidate(id: number): Observable<any> {
    return this.http.post<any>(`${this.baseUrl}/candidates/${id}/hire`, {});
  }
}
