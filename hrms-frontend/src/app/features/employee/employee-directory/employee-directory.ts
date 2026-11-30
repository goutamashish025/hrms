import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { EmployeeService, EmployeeItem } from '../../../core/services/employee.service';
import { TokenStorageService } from '../../../core/services/token-storage.service';

@Component({
  selector: 'app-employee-directory',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './employee-directory.html',
  styleUrls: ['./employee-directory.scss']
})
export class EmployeeDirectoryComponent implements OnInit {
  private employeeService = inject(EmployeeService);
  private tokenStorage = inject(TokenStorageService);

  // Data
  employees: EmployeeItem[] = [];
  departments: string[] = [];
  currentUserRole = '';
  isHrOrAdmin = false;

  // Filters & Search
  searchTerm = '';
  selectedDepartment = '';
  selectedRole = '';
  selectedStatus = '';

  // Pagination
  currentPage = 0;
  pageSize = 8;
  totalElements = 0;
  totalPages = 0;
  loading = false;

  // View Mode: 'grid' | 'table'
  viewMode: 'grid' | 'table' = 'grid';

  // Profile Modal
  selectedEmployee: EmployeeItem | null = null;
  showProfileModal = false;

  // Edit Mode inside Modal
  editMode = false;
  editForm: any = {};
  saving = false;
  feedbackMessage = '';
  errorMessage = '';

  ngOnInit(): void {
    let r = this.tokenStorage.getItem('role') || '';
    if (!r) {
      const rawUser = this.tokenStorage.getItem('user');
      if (rawUser) {
        try {
          const u = JSON.parse(rawUser);
          r = u.role || '';
        } catch (e) {}
      }
    }
    this.currentUserRole = (r || '').replace('ROLE_', '').toUpperCase().trim();
    this.isHrOrAdmin = this.currentUserRole === 'HR_MANAGER' || this.currentUserRole === 'ADMIN';

    this.loadDepartments();
    this.loadEmployees();
  }

  loadDepartments(): void {
    this.employeeService.getDepartments().subscribe({
      next: (res) => {
        if (res && res.data) {
          this.departments = res.data;
        }
      },
      error: (err) => console.error('Failed to load departments', err)
    });
  }

  loadEmployees(): void {
    this.loading = true;
    const activeParam = this.selectedStatus === 'ACTIVE' ? true : (this.selectedStatus === 'INACTIVE' ? false : undefined);

    this.employeeService.getDirectory({
      search: this.searchTerm,
      department: this.selectedDepartment,
      role: this.selectedRole,
      active: activeParam,
      page: this.currentPage,
      size: this.pageSize
    }).subscribe({
      next: (res) => {
        this.loading = false;
        if (res && res.data) {
          this.employees = res.data.content || [];
          this.totalElements = res.data.totalElements || 0;
          this.totalPages = res.data.totalPages || 0;
        }
      },
      error: (err) => {
        this.loading = false;
        console.error('Failed to load employee directory', err);
      }
    });
  }

  onSearchChange(): void {
    this.currentPage = 0;
    this.loadEmployees();
  }

  onFilterChange(): void {
    this.currentPage = 0;
    this.loadEmployees();
  }

  resetFilters(): void {
    this.searchTerm = '';
    this.selectedDepartment = '';
    this.selectedRole = '';
    this.selectedStatus = '';
    this.currentPage = 0;
    this.loadEmployees();
  }

  goToPage(page: number): void {
    if (page >= 0 && page < this.totalPages) {
      this.currentPage = page;
      this.loadEmployees();
    }
  }

  openProfile(emp: EmployeeItem): void {
    this.selectedEmployee = emp;
    this.editMode = false;
    this.feedbackMessage = '';
    this.errorMessage = '';
    this.showProfileModal = true;
  }

  closeProfileModal(): void {
    this.showProfileModal = false;
    this.selectedEmployee = null;
    this.editMode = false;
  }

  startEdit(): void {
    if (!this.selectedEmployee) return;
    this.editForm = {
      firstName: this.selectedEmployee.firstName,
      lastName: this.selectedEmployee.lastName,
      phone: this.selectedEmployee.phone,
      designation: this.selectedEmployee.designation,
      department: this.selectedEmployee.department,
      role: this.selectedEmployee.role,
      active: this.selectedEmployee.active,
      dateOfJoining: this.selectedEmployee.dateOfJoining,
      dateOfBirth: this.selectedEmployee.dateOfBirth,
      salary: this.selectedEmployee.salary,
      managerId: this.selectedEmployee.managerId || 0
    };
    this.editMode = true;
  }

  cancelEdit(): void {
    this.editMode = false;
  }

  saveEmployee(): void {
    if (!this.selectedEmployee) return;
    this.saving = true;
    this.feedbackMessage = '';
    this.errorMessage = '';

    this.employeeService.updateEmployee(this.selectedEmployee.id, this.editForm).subscribe({
      next: (res) => {
        this.saving = false;
        this.feedbackMessage = 'Employee details updated successfully!';
        if (res && res.data) {
          this.selectedEmployee = res.data;
        }
        this.editMode = false;
        this.loadEmployees();
      },
      error: (err) => {
        this.saving = false;
        this.errorMessage = err?.error?.message || 'Failed to update employee details';
      }
    });
  }

  toggleStatus(emp: EmployeeItem): void {
    this.employeeService.toggleActiveStatus(emp.id).subscribe({
      next: (res) => {
        emp.active = res.data;
        if (this.selectedEmployee && this.selectedEmployee.id === emp.id) {
          this.selectedEmployee.active = res.data;
        }
      },
      error: (err) => console.error('Failed to toggle status', err)
    });
  }
}
