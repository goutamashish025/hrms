import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface OnboardingTaskItem {
  id: number;
  employeeId: number;
  employeeName: string;
  employeeCode: string;
  category: string;
  title: string;
  description: string;
  assignedRole: string;
  dueDayOffset: number;
  completed: boolean;
  completedAt?: string;
  verifiedBy?: string;
}

export interface EmployeeOnboardingProgress {
  employeeId: number;
  employeeName: string;
  employeeCode: string;
  designation: string;
  department: string;
  totalTasks: number;
  completedTasks: number;
  completionPercentage: number;
  tasks: OnboardingTaskItem[];
}

@Injectable({
  providedIn: 'root'
})
export class OnboardingTaskService {
  private apiUrl = 'http://localhost:8080/api/onboarding-tasks';

  constructor(private http: HttpClient) {}

  getMyTasks(): Observable<any> {
    return this.http.get<any>(`${this.apiUrl}/my-tasks`);
  }

  getEmployeeTasks(employeeId: number): Observable<any> {
    return this.http.get<any>(`${this.apiUrl}/employee/${employeeId}`);
  }

  toggleTask(taskId: number, completed: boolean, verifiedBy: string = 'User Sign-off'): Observable<any> {
    return this.http.post<any>(`${this.apiUrl}/${taskId}/toggle`, { completed, verifiedBy });
  }
}
