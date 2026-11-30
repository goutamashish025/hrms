import { Injectable, inject } from '@angular/core';
import { ApiService } from './api.service';
import { Observable } from 'rxjs';

export interface LeaveBalanceItem {
  leaveTypeName: string;
  remainingLeaves: number;
  totalAllocated: number;
  usedLeaves: number;
}

export interface EmployeeStatusItem {
  id: number;
  name: string;
  employeeCode: string;
  department: string;
  designation: string;
  subtitle: string;
  badge: string;
  avatarUrl: string;
}

export interface HolidayItem {
  id: number;
  name: string;
  date: string;
  dayOfWeek: string;
  day: string;
  month: string;
  type: string;
}

export interface DashboardStats {
  welcomeName: string;
  employeeCode: string;
  designation: string;
  department: string;
  role: string;
  totalRemainingLeaveBalance: number;
  leaveBalances: LeaveBalanceItem[];
  onLeaveTodayCount: number;
  onLeaveTodayList: EmployeeStatusItem[];
  workingRemotelyTodayCount: number;
  workingRemotelyTodayList: EmployeeStatusItem[];
  birthdaysTodayCount: number;
  birthdaysTodayList: EmployeeStatusItem[];
  workAnniversariesTodayCount: number;
  workAnniversariesTodayList: EmployeeStatusItem[];
  upcomingHolidays: HolidayItem[];
  todayAttendance: any;
}

@Injectable({ providedIn: 'root' })
export class DashboardService {
  private api = inject(ApiService);

  getStats(): Observable<{ status: string; message: string; data: DashboardStats }> {
    return this.api.get('/dashboard/stats') as Observable<any>;
  }
}
