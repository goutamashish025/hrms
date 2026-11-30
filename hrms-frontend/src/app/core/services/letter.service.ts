import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface OfficialLetterItem {
  id: number;
  employeeId: number;
  employeeName: string;
  employeeCode: string;
  department: string;
  referenceNumber: string;
  letterType: 'PROMOTION' | 'COMPENSATION_HIKE' | 'TRANSFER' | 'EXPERIENCE';
  subject: string;
  bodyHtml: string;
  revisedDesignation?: string;
  revisedSalary?: number;
  verificationHash: string;
  issuedByName: string;
  issuedAt: string;
}

export interface GenerateLetterRequest {
  employeeId: number;
  letterType: string;
  revisedDesignation?: string;
  revisedSalary?: number;
  newDepartment?: string;
  effectiveDate?: string;
  notes?: string;
}

@Injectable({
  providedIn: 'root'
})
export class LetterService {
  private apiUrl = 'http://localhost:8080/api/letters';

  constructor(private http: HttpClient) {}

  generateLetter(req: GenerateLetterRequest): Observable<any> {
    return this.http.post<any>(`${this.apiUrl}/generate`, req);
  }

  getAllLetters(): Observable<any> {
    return this.http.get<any>(this.apiUrl);
  }

  getMyLetters(): Observable<any> {
    return this.http.get<any>(`${this.apiUrl}/my-letters`);
  }

  getEmployeeLetters(employeeId: number): Observable<any> {
    return this.http.get<any>(`${this.apiUrl}/employee/${employeeId}`);
  }

  getLetterById(id: number): Observable<any> {
    return this.http.get<any>(`${this.apiUrl}/${id}`);
  }
}
