import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface Review360Item {
  id: number;
  reviewCycle: string;
  revieweeId: number;
  revieweeName: string;
  revieweeCode: string;
  revieweeDepartment: string;
  revieweeDesignation: string;
  reviewerId: number;
  reviewerName: string;
  reviewerCode: string;
  reviewerType: 'SELF' | 'MANAGER' | 'PEER' | 'DIRECT_REPORT';
  technicalScore?: number;
  communicationScore?: number;
  leadershipScore?: number;
  executionScore?: number;
  overallScore?: number;
  strengths?: string;
  areasForGrowth?: string;
  aiConsensusFeedback?: string;
  status: 'PENDING' | 'SUBMITTED';
  submittedAt?: string;
}

export interface CompetencyRadarSummary {
  employeeName: string;
  reviewCycle: string;
  avgTechnical: number;
  avgCommunication: number;
  avgLeadership: number;
  avgExecution: number;
  aggregateScore: number;
  totalReviewsReceived: number;
  topStrengths: string[];
  growthThemes: string[];
  executiveAiSummary: string;
}

export interface SubmitFeedbackRequest {
  reviewId: number;
  technicalScore: number;
  communicationScore: number;
  leadershipScore: number;
  executionScore: number;
  strengths: string;
  areasForGrowth: string;
}

export interface InitiateCycleRequest {
  reviewCycle: string;
  revieweeId: number;
  peerReviewerIds: number[];
}

@Injectable({
  providedIn: 'root'
})
export class Review360Service {
  private apiUrl = 'http://localhost:8080/api/reviews-360';

  constructor(private http: HttpClient) {}

  getMyPendingReviews(): Observable<any> {
    return this.http.get<any>(`${this.apiUrl}/my-pending-reviews`);
  }

  submitFeedback(req: SubmitFeedbackRequest): Observable<any> {
    return this.http.post<any>(`${this.apiUrl}/submit-feedback`, req);
  }

  getRadar(employeeId: number, cycle: string = 'Q4 2026 Enterprise 360'): Observable<any> {
    const params = new HttpParams().set('cycle', cycle);
    return this.http.get<any>(`${this.apiUrl}/employee/${employeeId}/radar`, { params });
  }

  getEmployeeReviews(employeeId: number): Observable<any> {
    return this.http.get<any>(`${this.apiUrl}/employee/${employeeId}/all`);
  }

  initiateCycle(req: InitiateCycleRequest): Observable<any> {
    return this.http.post<any>(`${this.apiUrl}/initiate`, req);
  }
}
