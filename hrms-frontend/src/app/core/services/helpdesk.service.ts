import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface TicketSummary {
  id: number;
  ticketNumber: string;
  title: string;
  category: string;
  priority: 'LOW' | 'MEDIUM' | 'HIGH' | 'URGENT';
  status: 'OPEN' | 'IN_PROGRESS' | 'RESOLVED' | 'CLOSED';
  requesterId: number;
  requesterName: string;
  requesterCode: string;
  requesterDept: string;
  assignedToId?: number;
  assignedToName?: string;
  description: string;
  resolutionNotes?: string;
  createdAt: string;
  updatedAt?: string;
  resolvedAt?: string;
  commentCount?: number;
}

export interface TicketComment {
  id: number;
  authorId: number;
  authorName: string;
  authorRole: string;
  message: string;
  internalOnly: boolean;
  createdAt: string;
}

export interface TicketDetail extends TicketSummary {
  comments: TicketComment[];
}

export interface HelpdeskStats {
  totalTickets: number;
  openTickets: number;
  inProgressTickets: number;
  resolvedTickets: number;
  urgentTickets: number;
}

export interface CreateTicketRequest {
  title: string;
  category: string;
  priority: string;
  description: string;
}

export interface UpdateTicketStatusRequest {
  status: string;
  assignedToId?: number;
  resolutionNotes?: string;
}

export interface AddCommentRequest {
  message: string;
  internalOnly?: boolean;
}

@Injectable({
  providedIn: 'root'
})
export class HelpdeskService {
  private baseUrl = 'http://localhost:8080/api/helpdesk';

  constructor(private http: HttpClient) {}

  getStats(): Observable<any> {
    return this.http.get<any>(`${this.baseUrl}/stats`);
  }

  getAllTickets(category?: string, status?: string, priority?: string): Observable<any> {
    let params = new HttpParams();
    if (category && category !== 'ALL') params = params.set('category', category);
    if (status && status !== 'ALL') params = params.set('status', status);
    if (priority && priority !== 'ALL') params = params.set('priority', priority);
    return this.http.get<any>(`${this.baseUrl}/all`, { params });
  }

  getMyTickets(): Observable<any> {
    return this.http.get<any>(`${this.baseUrl}/my-tickets`);
  }

  getTicketDetail(id: number): Observable<any> {
    return this.http.get<any>(`${this.baseUrl}/${id}`);
  }

  createTicket(req: CreateTicketRequest): Observable<any> {
    return this.http.post<any>(this.baseUrl, req);
  }

  updateTicketStatus(id: number, req: UpdateTicketStatusRequest): Observable<any> {
    return this.http.put<any>(`${this.baseUrl}/${id}/status`, req);
  }

  addComment(id: number, req: AddCommentRequest): Observable<any> {
    return this.http.post<any>(`${this.baseUrl}/${id}/comments`, req);
  }
}
