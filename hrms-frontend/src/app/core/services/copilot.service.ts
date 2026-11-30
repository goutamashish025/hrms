import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface CopilotRiskItem {
  employeeName: string;
  employeeCode: string;
  department: string;
  designation: string;
  compaRatio: number;
  performanceBand: string;
  riskReason: string;
  suggestedRemedy: string;
}

export interface CopilotQueryResponse {
  answer: string;
  intent: string;
  primaryAction: string;
  actionUrl: string;
  suggestions: string[];
  riskItems: CopilotRiskItem[];
}

@Injectable({
  providedIn: 'root'
})
export class CopilotService {
  private apiUrl = 'http://localhost:8080/api/copilot';

  constructor(private http: HttpClient) {}

  ask(query: string): Observable<any> {
    return this.http.post<any>(`${this.apiUrl}/query`, { query });
  }
}
