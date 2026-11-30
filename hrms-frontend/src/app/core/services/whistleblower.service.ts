import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface FileReportRequest {
  category: 'POSH_HARASSMENT' | 'FINANCIAL_FRAUD' | 'DISCRIMINATION' | 'WORKPLACE_SAFETY' | 'ETHICS_VIOLATION';
  incidentDate: string; // YYYY-MM-DD
  description: string;
  priority: 'LOW' | 'MEDIUM' | 'HIGH' | 'URGENT';
}

export interface ReportPublicStatus {
  caseToken: string;
  category: string;
  incidentDate: string;
  priority: string;
  investigationStatus: 'PENDING_TRIAGE' | 'UNDER_INVESTIGATION' | 'EVIDENCE_COLLECTING' | 'RESOLVED' | 'DISMISSED';
  assignedOfficer?: string;
  resolutionSummary?: string;
  createdAt: string;
  resolvedAt?: string;
}

export interface ConfidentialReportItem {
  id: number;
  caseToken: string;
  category: string;
  incidentDate: string;
  description: string;
  priority: string;
  investigationStatus: string;
  investigationNotes?: string;
  assignedOfficer?: string;
  resolutionSummary?: string;
  createdAt: string;
  resolvedAt?: string;
}

export interface UpdateInvestigationRequest {
  status: 'UNDER_INVESTIGATION' | 'EVIDENCE_COLLECTING' | 'RESOLVED' | 'DISMISSED';
  notes: string;
  resolutionSummary?: string;
}

@Injectable({
  providedIn: 'root'
})
export class WhistleblowerService {
  private apiUrl = 'http://localhost:8080/api/whistleblower';

  constructor(private http: HttpClient) {}

  fileReport(req: FileReportRequest): Observable<any> {
    return this.http.post<any>(`${this.apiUrl}/file`, req);
  }

  trackReport(caseToken: string): Observable<any> {
    return this.http.get<any>(`${this.apiUrl}/track/${caseToken}`);
  }

  getConfidentialReports(): Observable<any> {
    return this.http.get<any>(`${this.apiUrl}/confidential-reports`);
  }

  updateInvestigation(id: number, req: UpdateInvestigationRequest): Observable<any> {
    return this.http.post<any>(`${this.apiUrl}/reports/${id}/investigate`, req);
  }
}
