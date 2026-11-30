import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { LifecycleService, OnboardEmployeeRequest } from '../../../core/services/lifecycle.service';
import { ShiftService, Shift } from '../../../core/services/shift.service';
import { EmployeeService } from '../../../core/services/employee.service';
import { TokenStorageService } from '../../../core/services/token-storage.service';

@Component({
  selector: 'app-employee-onboarding',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './employee-onboarding.html',
  styleUrls: ['./employee-onboarding.scss']
})
export class EmployeeOnboardingComponent implements OnInit {
  private lifecycleService = inject(LifecycleService);
  private shiftService = inject(ShiftService);
  private employeeService = inject(EmployeeService);
  private tokenStorage = inject(TokenStorageService);
  private router = inject(Router);

  userRole = '';
  isHrOrAdmin = false;

  submitting = false;
  successMessage = '';
  errorMessage = '';

  shifts: Shift[] = [];
  departments: string[] = [
    'Engineering', 'Cloud', 'Product', 'Sales',
    'Marketing', 'Customer Success', 'Implementation', 'Learning & Development'
  ];
  managers: any[] = [];

  form: OnboardEmployeeRequest = {
    firstName: '',
    lastName: '',
    email: '',
    phone: '',
    dateOfBirth: '1998-05-15',
    dateOfJoining: new Date().toISOString().substring(0, 10),
    department: 'Engineering',
    designation: 'Software Engineer',
    role: 'EMPLOYEE',
    managerId: undefined,
    salary: 65000,
    shiftId: undefined,
    password: 'Admin@123'
  };

  ngOnInit(): void {
    this.userRole = this.tokenStorage.getItem('role') || '';
    this.isHrOrAdmin = ['HR_MANAGER', 'ADMIN'].includes(this.userRole.toUpperCase());

    this.loadShifts();
    this.loadManagers();
    this.loadDepartments();
  }

  loadShifts(): void {
    this.shiftService.getAllShifts().subscribe({
      next: (res) => {
        if (res.data) {
          this.shifts = res.data;
          if (this.shifts.length > 0) {
            this.form.shiftId = this.shifts[0].id;
          }
        }
      },
      error: (err) => console.error(err)
    });
  }

  loadManagers(): void {
    this.employeeService.getDirectory({ role: 'MANAGER', size: 100 }).subscribe({
      next: (res) => {
        if (res.data?.content) {
          this.managers = res.data.content;
          if (this.managers.length > 0) {
            this.form.managerId = this.managers[0].id;
          }
        }
      },
      error: (err) => console.error(err)
    });
  }

  loadDepartments(): void {
    this.employeeService.getDepartments().subscribe({
      next: (res) => {
        if (res.data && res.data.length > 0) {
          this.departments = res.data;
        }
      },
      error: (err) => console.error(err)
    });
  }

  get annualCtc(): number {
    return (this.form.salary || 0) * 12;
  }

  submitOnboarding(): void {
    if (!this.form.firstName.trim() || !this.form.lastName.trim() || !this.form.email.trim() || !this.form.phone.trim()) {
      this.errorMessage = 'Please complete all required fields (Name, Email, Phone).';
      return;
    }

    this.submitting = true;
    this.errorMessage = '';

    this.lifecycleService.onboardEmployee(this.form).subscribe({
      next: (res) => {
        this.submitting = false;
        const code = res.data?.employeeCode || 'New Staff';
        this.successMessage = `🎉 Success! Employee ${this.form.firstName} ${this.form.lastName} onboarded as ${code}. Leave balances & shift provisioned.`;
        setTimeout(() => {
          this.router.navigate(['/employee-directory']);
        }, 2500);
      },
      error: (err) => {
        this.submitting = false;
        this.errorMessage = err.error?.message || 'Failed to onboard employee. Please verify details.';
        console.error(err);
      }
    });
  }
}
