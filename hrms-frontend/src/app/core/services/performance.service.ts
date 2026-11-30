import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface GoalItem {
  id: number;
  employeeId: number;
  employeeName: string;
  employeeCode: string;
  department: string;
  title: string;
  description: string;
  category: 'INDIVIDUAL' | 'TEAM' | 'COMPANY_OKR';
  quarter: string;
  progressPercentage: number;
  status: 'NOT_STARTED' | 'IN_PROGRESS' | 'COMPLETED' | 'BLOCKED';
  dueDate?: string;
  managerFeedback?: string;
  createdAt: string;
}

export interface CreateGoalRequest {
  title: string;
  description?: string;
  category: string;
  quarter: string;
  progressPercentage: number;
  dueDate?: string;
}

export interface UpdateGoalProgressRequest {
  progressPercentage: number;
  status?: string;
  managerFeedback?: string;
}

export interface AppraisalReviewItem {
  id: number;
  employeeId: number;
  employeeName: string;
  employeeCode: string;
  department: string;
  designation: string;
  reviewerId?: number;
  reviewerName?: string;
  cycleYear: number;
  cycleType: string;
  selfRating?: number;
  selfComments?: string;
  managerRating?: number;
  managerFeedback?: string;
  technicalScore?: number;
  deliveryScore?: number;
  leadershipScore?: number;
  finalScore?: number;
  performanceBand?: string;
  recommendedHikePercentage?: number;
  promotionRecommended: boolean;
  status: 'SELF_REVIEW_PENDING' | 'MANAGER_REVIEW_PENDING' | 'HR_CALIBRATION' | 'COMPLETED';
  createdAt: string;
  completedAt?: string;
}

export interface SubmitSelfReviewRequest {
  selfRating: number;
  selfComments: string;
}

export interface ManagerEvaluationRequest {
  managerRating: number;
  managerFeedback: string;
  technicalScore: number;
  deliveryScore: number;
  leadershipScore: number;
  recommendedHikePercentage?: number;
  promotionRecommended: boolean;
  performanceBand?: string;
}

@Injectable({
  providedIn: 'root'
})
export class PerformanceService {
  private baseUrl = 'http://localhost:8080/api/performance';

  constructor(private http: HttpClient) {}

  getMyGoals(): Observable<any> {
    return this.http.get<any>(`${this.baseUrl}/goals/my`);
  }

  getAllGoals(): Observable<any> {
    return this.http.get<any>(`${this.baseUrl}/goals/all`);
  }

  createGoal(req: CreateGoalRequest): Observable<any> {
    return this.http.post<any>(`${this.baseUrl}/goals`, req);
  }

  updateGoalProgress(id: number, req: UpdateGoalProgressRequest): Observable<any> {
    return this.http.put<any>(`${this.baseUrl}/goals/${id}/progress`, req);
  }

  deleteGoal(id: number): Observable<any> {
    return this.http.delete<any>(`${this.baseUrl}/goals/${id}`);
  }

  getMyActiveAppraisal(year = 2026): Observable<any> {
    const params = new HttpParams().set('year', year.toString());
    return this.http.get<any>(`${this.baseUrl}/appraisals/my`, { params });
  }

  getAllAppraisals(year = 2026): Observable<any> {
    const params = new HttpParams().set('year', year.toString());
    return this.http.get<any>(`${this.baseUrl}/appraisals/all`, { params });
  }

  submitSelfReview(id: number, req: SubmitSelfReviewRequest): Observable<any> {
    return this.http.post<any>(`${this.baseUrl}/appraisals/${id}/self-review`, req);
  }

  evaluateAppraisal(id: number, req: ManagerEvaluationRequest): Observable<any> {
    return this.http.post<any>(`${this.baseUrl}/appraisals/${id}/evaluate`, req);
  }
}
