import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface WorkplaceDesk {
  id: number;
  branchId: number;
  branchName: string;
  deskCode: string;
  floorNumber: number;
  deskType: string;
  status: string;
  isReserved: boolean;
  reservedByName?: string;
  reservedByCode?: string;
  reservationSlot?: string;
  reservationId?: number;
}

export interface ReserveDeskRequest {
  deskId: number;
  date: string; // YYYY-MM-DD
  slot: 'FULL_DAY' | 'MORNING' | 'AFTERNOON';
}

export interface DeskReservationHistory {
  id: number;
  deskId: number;
  deskCode: string;
  branchName: string;
  deskType: string;
  floorNumber: number;
  reservationDate: string;
  slot: string;
  status: string;
  createdAt: string;
}

export interface RoomReservation {
  id: number;
  roomId: number;
  roomName: string;
  bookedByName: string;
  date: string;
  startTime: string;
  endTime: string;
  meetingTitle: string;
  attendeeCount: number;
  status: string;
}

export interface MeetingRoom {
  id: number;
  branchId: number;
  branchName: string;
  roomName: string;
  capacity: number;
  features: string;
  status: string;
  todayReservations: RoomReservation[];
}

export interface ReserveRoomRequest {
  roomId: number;
  date: string;
  startTime: string; // HH:mm:ss
  endTime: string;   // HH:mm:ss
  meetingTitle: string;
  attendeeCount: number;
}

@Injectable({
  providedIn: 'root'
})
export class DeskBookingService {
  private apiUrl = 'http://localhost:8080/api/desks';

  constructor(private http: HttpClient) {}

  getDesks(branchId: number, floor?: number, date?: string): Observable<any> {
    let params = new HttpParams();
    if (floor !== undefined && floor !== null) {
      params = params.set('floor', floor.toString());
    }
    if (date) {
      params = params.set('date', date);
    }
    return this.http.get<any>(`${this.apiUrl}/branch/${branchId}`, { params });
  }

  reserveDesk(req: ReserveDeskRequest): Observable<any> {
    return this.http.post<any>(`${this.apiUrl}/reserve`, req);
  }

  cancelReservation(reservationId: number): Observable<any> {
    return this.http.delete<any>(`${this.apiUrl}/reserve/${reservationId}`);
  }

  getMyReservations(): Observable<any> {
    return this.http.get<any>(`${this.apiUrl}/my-reservations`);
  }

  getRooms(branchId: number, date?: string): Observable<any> {
    let params = new HttpParams();
    if (date) {
      params = params.set('date', date);
    }
    return this.http.get<any>(`${this.apiUrl}/rooms/branch/${branchId}`, { params });
  }

  reserveRoom(req: ReserveRoomRequest): Observable<any> {
    return this.http.post<any>(`${this.apiUrl}/rooms/reserve`, req);
  }
}
