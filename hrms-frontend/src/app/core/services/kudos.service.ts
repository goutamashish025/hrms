import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface KudoFeedItem {
  id: number;
  senderId: number;
  senderName: string;
  senderCode: string;
  receiverId: number;
  receiverName: string;
  receiverCode: string;
  receiverDepartment: string;
  badge: string;
  message: string;
  pointsAwarded: number;
  likesCount: number;
  createdAt: string;
}

export interface RewardItem {
  id: number;
  name: string;
  category: string;
  costPoints: number;
  icon: string;
  description: string;
  stockQuantity: number;
  active: boolean;
}

export interface LeaderboardUser {
  userId: number;
  name: string;
  code: string;
  department: string;
  totalKudosReceived: number;
  totalPointsEarned: number;
  topBadge: string;
}

export interface KudosWalletSummary {
  balancePoints: number;
  totalPointsEarned: number;
  totalPointsSpent: number;
  kudosReceivedCount: number;
  kudosGivenCount: number;
}

export interface SendKudosRequest {
  receiverId: number;
  badge: string;
  message: string;
  points: number;
}

@Injectable({
  providedIn: 'root'
})
export class KudosService {
  private apiUrl = 'http://localhost:8080/api/kudos';

  constructor(private http: HttpClient) {}

  getFeed(): Observable<any> {
    return this.http.get<any>(`${this.apiUrl}/feed`);
  }

  sendKudos(req: SendKudosRequest): Observable<any> {
    return this.http.post<any>(`${this.apiUrl}/send`, req);
  }

  likeKudo(id: number): Observable<any> {
    return this.http.post<any>(`${this.apiUrl}/${id}/like`, {});
  }

  getRewards(): Observable<any> {
    return this.http.get<any>(`${this.apiUrl}/rewards`);
  }

  redeemItem(rewardItemId: number): Observable<any> {
    return this.http.post<any>(`${this.apiUrl}/redeem`, { rewardItemId });
  }

  getWallet(): Observable<any> {
    return this.http.get<any>(`${this.apiUrl}/wallet`);
  }

  getLeaderboard(): Observable<any> {
    return this.http.get<any>(`${this.apiUrl}/leaderboard`);
  }
}
