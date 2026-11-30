import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import {
  LmsService,
  CourseItem,
  EnrollmentItem,
  LmsStats,
  CreateCourseRequest,
  AssignCourseRequest
} from '../../../core/services/lms.service';
import { EmployeeService, EmployeeItem } from '../../../core/services/employee.service';
import { TokenStorageService } from '../../../core/services/token-storage.service';

@Component({
  selector: 'app-lms-catalog',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './lms-catalog.html',
  styleUrls: ['./lms-catalog.scss']
})
export class LmsCatalogComponent implements OnInit {
  private lmsService = inject(LmsService);
  private employeeService = inject(EmployeeService);
  private tokenStorage = inject(TokenStorageService);

  userRole = '';
  isManagerOrAbove = false;
  isHrOrAdmin = false;

  activeTab: 'my-learning' | 'catalog' | 'assign' = 'my-learning';
  selectedCategory = 'ALL';

  stats: LmsStats | null = null;
  courses: CourseItem[] = [];
  myEnrollments: EnrollmentItem[] = [];
  employees: EmployeeItem[] = [];

  loading = false;
  submitting = false;
  feedbackMessage = '';
  errorMessage = '';

  // Certificate Modal
  selectedEnrollmentForCert: EnrollmentItem | null = null;
  showCertModal = false;

  // Study / Quiz Simulation Modal
  selectedEnrollmentForStudy: EnrollmentItem | null = null;
  showStudyModal = false;
  studyProgress = 50;

  // Assign Modal
  showAssignModal = false;
  assignForm: AssignCourseRequest = {
    courseId: 1,
    employeeId: 1,
    deadline: new Date(Date.now() + 21 * 24 * 60 * 60 * 1000).toISOString().substring(0, 10)
  };

  // Create Course Modal
  showCreateCourseModal = false;
  newCourse: CreateCourseRequest = {
    title: '',
    category: 'TECHNICAL',
    description: '',
    durationMinutes: 60,
    mandatory: false,
    targetDepartment: 'ALL',
    instructorName: 'Enterprise Academy',
    syllabus: 'Module 1: Fundamentals\nModule 2: Practical Labs\nModule 3: Assessment'
  };

  ngOnInit(): void {
    this.userRole = this.tokenStorage.getItem('role') || '';
    this.isManagerOrAbove = ['MANAGER', 'HR_MANAGER', 'ADMIN'].includes(this.userRole.toUpperCase());
    this.isHrOrAdmin = ['HR_MANAGER', 'ADMIN'].includes(this.userRole.toUpperCase());

    this.loadStats();
    this.loadMyEnrollments();
    this.loadCourses();

    if (this.isManagerOrAbove) {
      this.loadEmployeesForAssignment();
    }
  }

  setTab(tab: 'my-learning' | 'catalog' | 'assign'): void {
    this.activeTab = tab;
    this.feedbackMessage = '';
    this.errorMessage = '';
    if (tab === 'my-learning') this.loadMyEnrollments();
    if (tab === 'catalog') this.loadCourses();
  }

  loadStats(): void {
    this.lmsService.getStats().subscribe({
      next: (res) => {
        if (res && res.data) {
          this.stats = res.data;
        }
      },
      error: () => {}
    });
  }

  loadMyEnrollments(): void {
    this.loading = true;
    this.lmsService.getMyEnrollments().subscribe({
      next: (res) => {
        this.loading = false;
        this.myEnrollments = res.data || [];
      },
      error: (err) => {
        this.loading = false;
        console.error(err);
      }
    });
  }

  loadCourses(): void {
    this.loading = true;
    this.lmsService.getAllCourses(this.selectedCategory).subscribe({
      next: (res) => {
        this.loading = false;
        this.courses = res.data || [];
      },
      error: (err) => {
        this.loading = false;
        console.error(err);
      }
    });
  }

  filterCategory(cat: string): void {
    this.selectedCategory = cat;
    this.loadCourses();
  }

  loadEmployeesForAssignment(): void {
    this.employeeService.getDirectory({ size: 100 }).subscribe({
      next: (res) => {
        this.employees = res.data?.content || [];
        if (this.employees.length > 0) {
          this.assignForm.employeeId = this.employees[0].id;
        }
      },
      error: () => {}
    });
  }

  enrollInCourse(course: CourseItem): void {
    this.submitting = true;
    this.lmsService.enrollSelf(course.id).subscribe({
      next: () => {
        this.submitting = false;
        this.feedbackMessage = `Successfully enrolled in "${course.title}"!`;
        this.loadMyEnrollments();
        this.setTab('my-learning');
      },
      error: (err) => {
        this.submitting = false;
        this.errorMessage = err?.error?.message || 'Failed to enroll in course.';
      }
    });
  }

  openStudyModal(enrollment: EnrollmentItem): void {
    this.selectedEnrollmentForStudy = enrollment;
    this.studyProgress = Math.min(100, (enrollment.progressPercentage || 0) + 25);
    this.showStudyModal = true;
  }

  completeStudyModule(): void {
    if (!this.selectedEnrollmentForStudy) return;
    this.submitting = true;

    this.lmsService.updateProgress(this.selectedEnrollmentForStudy.id, {
      progressPercentage: 100,
      score: 95
    }).subscribe({
      next: (res) => {
        this.submitting = false;
        this.feedbackMessage = `Module completed! Certificate generated with score 95%.`;
        this.showStudyModal = false;
        this.loadMyEnrollments();
        this.loadStats();
      },
      error: () => {
        this.submitting = false;
        this.errorMessage = 'Failed to update course progress.';
      }
    });
  }

  viewCertificate(enrollment: EnrollmentItem): void {
    this.selectedEnrollmentForCert = enrollment;
    this.showCertModal = true;
  }

  submitAssignment(): void {
    this.submitting = true;
    this.lmsService.assignCourse(this.assignForm).subscribe({
      next: () => {
        this.submitting = false;
        this.feedbackMessage = 'Training module successfully assigned to employee!';
        this.showAssignModal = false;
        this.loadStats();
      },
      error: () => {
        this.submitting = false;
        this.errorMessage = 'Failed to assign course.';
      }
    });
  }

  submitNewCourse(): void {
    if (!this.newCourse.title || !this.newCourse.description) {
      this.errorMessage = 'Course title and description are required.';
      return;
    }

    this.submitting = true;
    this.lmsService.createCourse(this.newCourse).subscribe({
      next: () => {
        this.submitting = false;
        this.feedbackMessage = 'Course created and published to Academy catalog!';
        this.showCreateCourseModal = false;
        this.loadCourses();
        this.loadStats();
      },
      error: () => {
        this.submitting = false;
        this.errorMessage = 'Failed to create course.';
      }
    });
  }

  getCategoryBadgeClass(category: string): string {
    switch (category) {
      case 'COMPLIANCE': return 'bg-danger-subtle text-danger border';
      case 'TECHNICAL': return 'bg-primary-subtle text-primary border';
      case 'LEADERSHIP': return 'bg-warning-subtle text-warning border';
      case 'SOFT_SKILLS': return 'bg-success-subtle text-success border';
      default: return 'bg-secondary-subtle text-secondary';
    }
  }
}
