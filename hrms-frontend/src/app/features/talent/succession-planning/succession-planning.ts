import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { SuccessionService, SuccessionPlanItem, AddSuccessorRequest } from '../../../core/services/succession.service';
import { EmployeeService, EmployeeItem } from '../../../core/services/employee.service';
import { TokenStorageService } from '../../../core/services/token-storage.service';

@Component({
  selector: 'app-succession-planning',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './succession-planning.html',
  styleUrls: ['./succession-planning.scss']
})
export class SuccessionPlanningComponent implements OnInit {
  private successionService = inject(SuccessionService);
  private employeeService = inject(EmployeeService);
  private tokenStorage = inject(TokenStorageService);

  plans: SuccessionPlanItem[] = [];
  employees: EmployeeItem[] = [];

  userRole: string = '';
  isHrOrAdmin: boolean = false;
  loading: boolean = false;

  // Add Successor Modal State
  showAddModal: boolean = false;
  selectedPlan: SuccessionPlanItem | null = null;
  addForm: AddSuccessorRequest = {
    planId: 0,
    candidateId: 0,
    readinessLevel: 'READY_NOW',
    developmentNeeds: ''
  };
  savingSuccessor: boolean = false;

  successMessage: string = '';
  errorMessage: string = '';

  ngOnInit(): void {
    let r = this.tokenStorage.getItem('role') || '';
    if (!r) {
      const rawUser = this.tokenStorage.getItem('user');
      if (rawUser) {
        try {
          r = JSON.parse(rawUser).role || '';
        } catch (e) {}
      }
    }
    this.userRole = (r || '').replace('ROLE_', '').toUpperCase().trim();
    this.isHrOrAdmin = this.userRole === 'HR_MANAGER' || this.userRole === 'ADMIN';

    if (this.isHrOrAdmin) {
      this.loadPlans();
      this.loadEmployees();
    }
  }

  loadPlans(): void {
    this.loading = true;
    this.successionService.getPlans().subscribe({
      next: (res) => {
        this.loading = false;
        if (res?.data) {
          this.plans = res.data;
        }
      },
      error: (err) => {
        this.loading = false;
        console.error('Failed to load succession plans', err);
      }
    });
  }

  loadEmployees(): void {
    this.employeeService.getDirectory({ size: 100 }).subscribe({
      next: (res) => {
        if (res?.data?.content) {
          this.employees = res.data.content;
        }
      },
      error: (err) => console.error('Failed to load employees', err)
    });
  }

  openAddModal(plan: SuccessionPlanItem): void {
    this.selectedPlan = plan;
    this.addForm = {
      planId: plan.id,
      candidateId: this.employees.length > 0 ? this.employees[0].id : 0,
      readinessLevel: 'READY_NOW',
      developmentNeeds: 'Executive presence and cross-functional leadership exposure'
    };
    this.showAddModal = true;
  }

  closeAddModal(): void {
    this.showAddModal = false;
    this.selectedPlan = null;
  }

  submitAddSuccessor(): void {
    if (!this.addForm.candidateId) {
      this.errorMessage = 'Please select a candidate';
      return;
    }
    this.savingSuccessor = true;
    this.errorMessage = '';
    this.successMessage = '';

    this.successionService.addSuccessor(this.addForm).subscribe({
      next: (res) => {
        this.savingSuccessor = false;
        this.closeAddModal();
        this.successMessage = 'Candidate successfully assigned to succession talent pipeline!';
        this.loadPlans();
      },
      error: (err) => {
        this.savingSuccessor = false;
        this.errorMessage = err?.error?.message || 'Failed to add successor to bench.';
      }
    });
  }

  getBenchBadgeClass(bench: string): string {
    switch (bench) {
      case 'STRONG': return 'bg-success text-white';
      case 'MODERATE': return 'bg-warning text-dark';
      case 'CRITICAL_RISK': return 'bg-danger text-white';
      default: return 'bg-secondary text-white';
    }
  }

  getReadinessBadge(level: string): { text: string; class: string } {
    switch (level) {
      case 'READY_NOW':
        return { text: 'Ready Now (<3 mo)', class: 'bg-success-subtle text-success border border-success' };
      case 'READY_1_YEAR':
        return { text: 'Ready in 1 Year', class: 'bg-primary-subtle text-primary border border-primary' };
      case 'READY_2_YEARS':
        return { text: 'Ready in 2 Years', class: 'bg-warning-subtle text-warning border border-warning' };
      default:
        return { text: level, class: 'bg-secondary-subtle text-secondary' };
    }
  }

  getFlightRiskBadge(risk: string): string {
    switch (risk?.toUpperCase()) {
      case 'LOW': return 'badge bg-success-subtle text-success';
      case 'MEDIUM': return 'badge bg-warning-subtle text-warning';
      case 'HIGH': return 'badge bg-danger-subtle text-danger';
      default: return 'badge bg-secondary-subtle text-secondary';
    }
  }
}
