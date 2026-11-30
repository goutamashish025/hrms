import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import {
  OnboardingTaskService,
  EmployeeOnboardingProgress,
  OnboardingTaskItem
} from '../../../core/services/onboarding-task.service';
import { EmployeeService, EmployeeItem } from '../../../core/services/employee.service';
import { TokenStorageService } from '../../../core/services/token-storage.service';

@Component({
  selector: 'app-onboarding-checklist',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './onboarding-checklist.html',
  styleUrls: ['./onboarding-checklist.scss']
})
export class OnboardingChecklistComponent implements OnInit {
  private taskService = inject(OnboardingTaskService);
  private employeeService = inject(EmployeeService);
  private tokenStorage = inject(TokenStorageService);

  progress: EmployeeOnboardingProgress | null = null;
  employees: EmployeeItem[] = [];
  selectedEmployeeId: number = 0;

  userRole = '';
  isHrOrAdmin = false;
  loading = false;

  successMessage = '';
  errorMessage = '';

  ngOnInit(): void {
    let r = this.tokenStorage.getItem('role') || '';
    const rawUser = this.tokenStorage.getItem('user');
    let currentId = 1;
    if (rawUser) {
      try {
        const u = JSON.parse(rawUser);
        r = u.role || r;
        currentId = u.id || 1;
      } catch (e) {}
    }
    this.userRole = (r || '').replace('ROLE_', '').toUpperCase().trim();
    this.isHrOrAdmin = ['HR_MANAGER', 'ADMIN'].includes(this.userRole);

    this.selectedEmployeeId = currentId;
    this.loadTasks(this.selectedEmployeeId);

    if (this.isHrOrAdmin) {
      this.loadEmployeeList();
    }
  }

  loadEmployeeList(): void {
    this.employeeService.getDirectory({ size: 100 }).subscribe({
      next: (res) => {
        if (res?.data?.content) {
          this.employees = res.data.content;
        }
      },
      error: (err) => console.error(err)
    });
  }

  loadTasks(empId: number): void {
    this.loading = true;
    this.taskService.getEmployeeTasks(empId).subscribe({
      next: (res) => {
        this.loading = false;
        if (res?.data) {
          this.progress = res.data;
        }
      },
      error: (err) => {
        this.loading = false;
        console.error(err);
      }
    });
  }

  onEmployeeChange(): void {
    if (this.selectedEmployeeId) {
      this.loadTasks(this.selectedEmployeeId);
    }
  }

  toggleTask(task: OnboardingTaskItem): void {
    const newState = !task.completed;
    const verifier = this.isHrOrAdmin ? 'HR / Manager Verified' : 'Employee Self Sign-off';

    this.taskService.toggleTask(task.id, newState, verifier).subscribe({
      next: (res) => {
        task.completed = newState;
        task.verifiedBy = verifier;
        task.completedAt = newState ? new Date().toISOString() : undefined;
        this.successMessage = `Task "${task.title}" updated!`;
        this.loadTasks(this.selectedEmployeeId);
        setTimeout(() => this.successMessage = '', 3000);
      },
      error: (err) => {
        this.errorMessage = err?.error?.message || 'Failed to update task.';
      }
    });
  }

  getCategoryBadge(cat: string): { label: string; icon: string; class: string } {
    switch (cat) {
      case 'DOCUMENTATION':
        return { label: 'Paperwork & NDA', icon: 'fa-file-signature', class: 'bg-primary' };
      case 'IT_HARDWARE':
        return { label: 'Hardware & Token', icon: 'fa-laptop-code', class: 'bg-dark' };
      case 'ACCESS_SECURITY':
        return { label: 'Cloud & SSO Access', icon: 'fa-key', class: 'bg-danger' };
      case 'TRAINING_COMPLIANCE':
        return { label: 'LMS Compliance', icon: 'fa-graduation-cap', class: 'bg-warning text-dark' };
      default:
        return { label: 'Team & Mentorship', icon: 'fa-handshake', class: 'bg-success' };
    }
  }
}
