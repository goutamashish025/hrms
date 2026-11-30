import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface ShiftSwapItem {
  id: number;
  requesterId: number;
  requesterName: string;
  requesterCode: string;
  requesterDate: string;
  requesterShiftName: string;
  requesterShiftCode: string;
  targetPeerId: number;
  targetPeerName: string;
  targetPeerCode: string;
  targetDate: string;
  targetShiftName: string;
  targetShiftCode: string;
  reason: string;
  peerStatus: 'PENDING_PEER' | 'PEER_ACCEPTED' | 'PEER_DECLINED';
  managerStatus: 'PENDING_MANAGER' | 'APPROVED' | 'REJECTED';
  peerComment?: string;
  managerComment?: string;
  createdAt: string;
}

export interface CreateSwapRequest {
  requesterRosterId: number;
  targetPeerId: number;
  targetDate: string;
  targetShiftId: number;
  reason: string;
}

@Injectable({
  providedIn: 'root'
})
export class ShiftSwapService {
  private apiUrl = 'http://localhost:8080/api/shift-swaps';

  constructor(private http: HttpClient) {}

  getMyRequests(): Observable<any> {
    return this.http.get<any>(`${this.apiUrl}/my-requests`);
  }

  getIncomingRequests(): Observable<any> {
    return this.http.get<any>(`${this.apiUrl}/incoming`);
  }

  getManagerPending(): Observable<any> {
    return this.http.get<any>(`${this.apiUrl}/manager-pending`);
  }

  createRequest(data: CreateSwapRequest): Observable<any> {
    return this.http.post<any>(`${this.apiUrl}/request`, data);
  }

  respondAsPeer(id: number, action: 'ACCEPT' | 'DECLINE', comment: string = ''): Observable<any> {
    return this.http.post<any>(`${this.apiUrl}/${id}/peer-respond`, { action, comment });
  }

  reviewAsManager(id: number, action: 'APPROVE' | 'REJECT', comment: string = ''): Observable<any> {
    return this.http.post<any>(`${this.apiUrl}/${id}/manager-review`, { action, comment });
  }
}
