import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface CourseItem {
  id: number;
  title: string;
  category: 'COMPLIANCE' | 'TECHNICAL' | 'LEADERSHIP' | 'SOFT_SKILLS';
  description: string;
  durationMinutes: number;
  mandatory: boolean;
  targetDepartment: string;
  thumbnailUrl?: string;
  syllabus: string;
  instructorName: string;
  createdAt: string;
}

export interface EnrollmentItem {
  id: number;
  courseId: number;
  courseTitle: string;
  category: string;
  durationMinutes: number;
  mandatory: boolean;
  instructorName: string;
  employeeId: number;
  employeeName: string;
  status: 'ENROLLED' | 'IN_PROGRESS' | 'COMPLETED';
  progressPercentage: number;
  deadline?: string;
  score?: number;
  certificateId?: string;
  enrolledAt: string;
  completedAt?: string;
}

export interface CreateCourseRequest {
  title: string;
  category: string;
  description: string;
  durationMinutes: number;
  mandatory: boolean;
  targetDepartment?: string;
  syllabus?: string;
  instructorName?: string;
}

export interface AssignCourseRequest {
  courseId: number;
  employeeId: number;
  deadline?: string;
}

export interface UpdateProgressRequest {
  progressPercentage: number;
  score?: number;
}

export interface LmsStats {
  totalCourses: number;
  totalEnrollments: number;
  completedCount: number;
  inProgressCount: number;
  overallCompletionRate: number;
}

@Injectable({
  providedIn: 'root'
})
export class LmsService {
  private apiUrl = 'http://localhost:8080/api/lms';

  constructor(private http: HttpClient) {}

  getAllCourses(category?: string): Observable<any> {
    let params = new HttpParams();
    if (category && category !== 'ALL') {
      params = params.set('category', category);
    }
    return this.http.get<any>(`${this.apiUrl}/courses`, { params });
  }

  createCourse(req: CreateCourseRequest): Observable<any> {
    return this.http.post<any>(`${this.apiUrl}/courses`, req);
  }

  getMyEnrollments(): Observable<any> {
    return this.http.get<any>(`${this.apiUrl}/my-courses`);
  }

  enrollSelf(courseId: number): Observable<any> {
    return this.http.post<any>(`${this.apiUrl}/enroll/${courseId}`, {});
  }

  assignCourse(req: AssignCourseRequest): Observable<any> {
    return this.http.post<any>(`${this.apiUrl}/assign`, req);
  }

  updateProgress(enrollmentId: number, req: UpdateProgressRequest): Observable<any> {
    return this.http.put<any>(`${this.apiUrl}/progress/${enrollmentId}`, req);
  }

  getStats(): Observable<any> {
    return this.http.get<any>(`${this.apiUrl}/stats`);
  }
}
