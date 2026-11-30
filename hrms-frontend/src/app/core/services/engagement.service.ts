import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface PulseSurveyItem {
  id: number;
  title: string;
  question: string;
  category: string;
  active: boolean;
  responseCount: number;
  averageScore: number;
  expiresAt: string;
}

export interface DepartmentSentiment {
  department: string;
  averageRating: number;
  responseCount: number;
  departmentEnps: number;
}

export interface EnpsAnalytics {
  totalResponses: number;
  promotersCount: number;
  passivesCount: number;
  detractorsCount: number;
  promoterPercentage: number;
  detractorPercentage: number;
  enpsScore: number;
  sentimentVerdict: string;
  departmentBreakdown: DepartmentSentiment[];
}

@Injectable({
  providedIn: 'root'
})
export class EngagementService {
  private apiUrl = 'http://localhost:8080/api/engagement';

  constructor(private http: HttpClient) {}

  getActiveSurveys(): Observable<any> {
    return this.http.get<any>(`${this.apiUrl}/surveys`);
  }

  submitResponse(surveyId: number, rating: number, comment?: string, department?: string): Observable<any> {
    return this.http.post<any>(`${this.apiUrl}/surveys/submit`, { surveyId, rating, comment, department });
  }

  getEnpsAnalytics(): Observable<any> {
    return this.http.get<any>(`${this.apiUrl}/enps-analytics`);
  }
}
