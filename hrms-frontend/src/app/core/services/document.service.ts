import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface DocumentItem {
  id: number;
  employeeId: number;
  employeeCode: string;
  employeeName: string;
  department: string;
  docType: string;
  fileName: string;
  originalFileName: string;
  contentType: string;
  fileSize: number;
  status: 'PENDING_VERIFICATION' | 'VERIFIED' | 'REJECTED';
  verificationNotes?: string;
  verifiedByName?: string;
  verifiedAt?: string;
  uploadedAt: string;
}

export interface VerifyDocumentRequest {
  status: 'VERIFIED' | 'REJECTED';
  notes?: string;
}

@Injectable({
  providedIn: 'root'
})
export class DocumentService {
  private baseUrl = 'http://localhost:8080/api/documents';

  constructor(private http: HttpClient) {}

  getMyDocuments(): Observable<any> {
    return this.http.get<any>(`${this.baseUrl}/my-documents`);
  }

  getAllDocuments(status?: string, employeeId?: number): Observable<any> {
    let params = new HttpParams();
    if (status && status !== 'ALL') params = params.set('status', status);
    if (employeeId) params = params.set('employeeId', employeeId.toString());
    return this.http.get<any>(`${this.baseUrl}/all`, { params });
  }

  uploadDocument(formData: FormData): Observable<any> {
    return this.http.post<any>(`${this.baseUrl}/upload`, formData);
  }

  verifyDocument(id: number, request: VerifyDocumentRequest): Observable<any> {
    return this.http.post<any>(`${this.baseUrl}/${id}/verify`, request);
  }

  deleteDocument(id: number): Observable<any> {
    return this.http.delete<any>(`${this.baseUrl}/${id}`);
  }
}
