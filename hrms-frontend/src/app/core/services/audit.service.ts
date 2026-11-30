import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface AuditLogItem {
  id: number;
  actorEmail: string;
  actorRole: string;
  actionType: string;
  entityType: string;
  entityId: number;
  details: string;
  ipAddress: string;
  timestamp: string;
}

@Injectable({
  providedIn: 'root'
})
export class AuditService {
  private apiUrl = 'http://localhost:8080/api/audit';

  constructor(private http: HttpClient) {}

  getLogs(actionType?: string): Observable<any> {
    let params = new HttpParams();
    if (actionType && actionType !== 'ALL') {
      params = params.set('actionType', actionType);
    }
    return this.http.get<any>(`${this.apiUrl}/logs`, { params });
  }
}
