import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import {
  CompensationService,
  SalaryGrade,
  CompaRatioEmployee,
  MeritCycle,
  AllocateHikeRequest
} from '../../../core/services/compensation.service';
import { EmployeeService } from '../../../core/services/employee.service';
import { TokenStorageService } from '../../../core/services/token-storage.service';

@Component({
  selector: 'app-compensation-matrix',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './compensation-matrix.html',
  styleUrls: ['./compensation-matrix.scss']
})
export class CompensationMatrixComponent implements OnInit {
  private compensationService = inject(CompensationService);
  private employeeService = inject(EmployeeService);
  private tokenStorage = inject(TokenStorageService);

  userRole = '';
  isHrOrAdmin = false;

  activeTab: 'compa' | 'merit' | 'grades' = 'compa';
  selectedDepartment = 'ALL';
  selectedEquity = 'ALL';
  departments: string[] = [];

  grades: SalaryGrade[] = [];
  compaEmployees: CompaRatioEmployee[] = [];
  meritCycle: MeritCycle | null = null;

  loading = false;
  submitting = false;
  feedbackMessage = '';
  errorMessage = '';

  // Allocate Hike Modal
  selectedEmployeeForHike: CompaRatioEmployee | null = null;
  showHikeModal = false;
  hikePercent = 10;
  hikeJustification = 'Annual merit calibration and compa-ratio alignment.';

  ngOnInit(): void {
    this.userRole = this.tokenStorage.getItem('role') || '';
    this.isHrOrAdmin = ['HR_MANAGER', 'ADMIN', 'MANAGER'].includes(this.userRole.toUpperCase());

    this.loadDepartments();
    this.loadGrades();
    this.loadCompaMatrix();
  }

  loadDepartments(): void {
    this.employeeService.getDepartments().subscribe({
      next: (res) => {
        if (res && res.data) {
          this.departments = res.data;
        }
      },
      error: () => {}
    });
  }

  loadGrades(): void {
    this.compensationService.getGrades().subscribe({
      next: (res) => {
        this.grades = res.data || [];
      },
      error: () => {}
    });
  }

  loadCompaMatrix(): void {
    this.loading = true;
    this.compensationService.getCompaMatrix(this.selectedDepartment, this.selectedEquity).subscribe({
      next: (res) => {
        this.loading = false;
        this.compaEmployees = res.data || [];
      },
      error: (err) => {
        this.loading = false;
        console.error(err);
      }
    });
  }

  loadMeritCycle(): void {
    this.loading = true;
    const dept = this.selectedDepartment === 'ALL' ? 'Engineering' : this.selectedDepartment;
    this.compensationService.getMeritCycle(dept).subscribe({
      next: (res) => {
        this.loading = false;
        this.meritCycle = res.data;
      },
      error: (err) => {
        this.loading = false;
        console.error(err);
      }
    });
  }

  setTab(tab: 'compa' | 'merit' | 'grades'): void {
    this.activeTab = tab;
    this.feedbackMessage = '';
    this.errorMessage = '';
    if (tab === 'compa') this.loadCompaMatrix();
    if (tab === 'merit') this.loadMeritCycle();
    if (tab === 'grades') this.loadGrades();
  }

  filterEquity(equity: string): void {
    this.selectedEquity = equity;
    this.loadCompaMatrix();
  }

  filterDepartment(dept: string): void {
    this.selectedDepartment = dept;
    if (this.activeTab === 'compa') this.loadCompaMatrix();
    if (this.activeTab === 'merit') this.loadMeritCycle();
  }

  openHikeModal(emp: CompaRatioEmployee): void {
    this.selectedEmployeeForHike = emp;
    this.hikePercent = emp.compaRatio < 85 ? 12 : 8;
    this.showHikeModal = true;
  }

  submitHike(): void {
    if (!this.selectedEmployeeForHike) return;
    this.submitting = true;

    const req: AllocateHikeRequest = {
      employeeId: this.selectedEmployeeForHike.employeeId,
      hikePercentage: this.hikePercent,
      justification: this.hikeJustification
    };

    this.compensationService.allocateHike(req).subscribe({
      next: (res) => {
        this.submitting = false;
        this.feedbackMessage = `Merit increment of ${this.hikePercent}% applied to ${this.selectedEmployeeForHike?.fullName}!`;
        this.showHikeModal = false;
        if (this.activeTab === 'compa') this.loadCompaMatrix();
        if (this.activeTab === 'merit') this.loadMeritCycle();
      },
      error: () => {
        this.submitting = false;
        this.errorMessage = 'Failed to allocate salary increment.';
      }
    });
  }

  getEquityBadgeClass(status: string): string {
    switch (status) {
      case 'UNDERPAID_CRITICAL': return 'bg-danger-subtle text-danger border border-danger';
      case 'BALANCED': return 'bg-success-subtle text-success border border-success';
      case 'OVERPAID': return 'bg-warning-subtle text-warning border border-warning';
      default: return 'bg-secondary-subtle text-secondary';
    }
  }

  getFlightRiskBadge(level: string): string {
    switch (level) {
      case 'HIGH': return 'bg-danger text-white';
      case 'MEDIUM': return 'bg-warning text-dark';
      default: return 'bg-light text-muted border';
    }
  }
}
