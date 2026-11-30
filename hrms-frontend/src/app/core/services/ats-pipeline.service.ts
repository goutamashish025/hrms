import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface PipelineCandidate {
  interviewId: number;
  candidateId: number;
  candidateName: string;
  candidateEmail: string;
  candidatePhone: string;
  openingId: number;
  openingTitle: string;
  department: string;
  stage: 'PHONE_SCREEN' | 'TECH_ROUND_1' | 'SYSTEM_DESIGN' | 'LEADERSHIP_FIT' | 'OFFER_STAGE';
  matchScore: number;
  interviewerName: string;
  scheduledAt: string;
  status: string;
  overallScore?: number;
  recommendation?: string;
  interviewerFeedback?: string;
}

export interface SubmitScorecardRequest {
  interviewId: number;
  technicalScore: number;
  problemSolvingScore: number;
  communicationScore: number;
  recommendation: 'STRONG_HIRE' | 'HIRE' | 'WEAK_HIRE' | 'NO_HIRE';
  interviewerFeedback: string;
}

export interface PipelineSummary {
  phoneScreenCount: number;
  techRound1Count: number;
  systemDesignCount: number;
  leadershipFitCount: number;
  offerStageCount: number;
  totalInPipeline: number;
}

@Injectable({
  providedIn: 'root'
})
export class AtsPipelineService {
  private apiUrl = 'http://localhost:8080/api/ats-pipeline';

  constructor(private http: HttpClient) {}

  getPipeline(openingId?: number): Observable<any> {
    let params = new HttpParams();
    if (openingId) {
      params = params.set('openingId', openingId.toString());
    }
    return this.http.get<any>(`${this.apiUrl}/candidates`, { params });
  }

  submitScorecard(req: SubmitScorecardRequest): Observable<any> {
    return this.http.post<any>(`${this.apiUrl}/scorecard`, req);
  }

  advanceStage(interviewId: number, nextStage: string): Observable<any> {
    const params = new HttpParams().set('nextStage', nextStage);
    return this.http.post<any>(`${this.apiUrl}/${interviewId}/advance`, {}, { params });
  }

  getSummary(): Observable<any> {
    return this.http.get<any>(`${this.apiUrl}/summary`);
  }
}
