import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ShiftService, Shift, RosterEntry, AssignShiftRequest, BulkShiftAssignRequest } from '../../../core/services/shift.service';
import { TokenStorageService } from '../../../core/services/token-storage.service';
import { EmployeeService } from '../../../core/services/employee.service';

interface WeekDay {
  date: string; // YYYY-MM-DD
  dayName: string; // e.g. "Mon"
  dayNumber: number; // e.g. 21
  isToday: boolean;
}

interface EmployeeRow {
  employeeId: number;
  employeeCode: string;
  employeeName: string;
  department: string;
  // map from date string -> RosterEntry
  rosterMap: { [dateStr: string]: RosterEntry | undefined };
}

@Component({
  selector: 'app-shift-management',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './shift-management.html',
  styleUrls: ['./shift-management.scss']
})
export class ShiftManagementComponent implements OnInit {
  private shiftService = inject(ShiftService);
  private tokenStorage = inject(TokenStorageService);
  private employeeService = inject(EmployeeService);

  userRole = '';
  isManagerOrAdmin = false;

  shifts: Shift[] = [];
  weekDays: WeekDay[] = [];
  currentWeekStart: Date = new Date();

  // Grid Data
  employeeRows: EmployeeRow[] = [];
  filteredRows: EmployeeRow[] = [];

  // Filter & Search
  searchTerm = '';
  selectedDepartment = 'ALL';
  departments: string[] = [];

  // State
  loading = false;
  successMessage = '';
  errorMessage = '';

  // Single Assignment Modal
  showAssignModal = false;
  assignTarget: { employeeId: number; employeeName: string; date: string; currentShiftId?: number; notes?: string } = {
    employeeId: 0,
    employeeName: '',
    date: '',
    currentShiftId: undefined,
    notes: ''
  };

  // Bulk Assignment Modal
  showBulkModal = false;
  bulkForm: BulkShiftAssignRequest = {
    department: 'ALL',
    shiftId: 1,
    startDate: '',
    endDate: '',
    notes: ''
  };

  ngOnInit(): void {
    this.userRole = this.tokenStorage.getItem('role') || '';
    this.isManagerOrAdmin = ['HR_MANAGER', 'ADMIN', 'MANAGER'].includes(this.userRole.toUpperCase());

    this.initWeek(new Date());
    this.loadShifts();
    this.loadDepartments();
    this.loadRoster();
  }

  // Calculate Monday of the given date
  initWeek(refDate: Date): void {
    const d = new Date(refDate);
    const day = d.getDay();
    const diff = d.getDate() - day + (day === 0 ? -6 : 1); // adjust when day is Sunday
    this.currentWeekStart = new Date(d.setDate(diff));

    this.weekDays = [];
    const todayStr = this.formatDate(new Date());

    for (let i = 0; i < 7; i++) {
      const current = new Date(this.currentWeekStart);
      current.setDate(this.currentWeekStart.getDate() + i);
      const dateStr = this.formatDate(current);
      const dayNames = ['Sun', 'Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat'];

      this.weekDays.push({
        date: dateStr,
        dayName: dayNames[current.getDay()],
        dayNumber: current.getDate(),
        isToday: dateStr === todayStr
      });
    }

    // Set defaults for bulk assign
    this.bulkForm.startDate = this.weekDays[0].date;
    this.bulkForm.endDate = this.weekDays[6].date;
  }

  formatDate(d: Date): string {
    const year = d.getFullYear();
    const month = String(d.getMonth() + 1).padStart(2, '0');
    const day = String(d.getDate()).padStart(2, '0');
    return `${year}-${month}-${day}`;
  }

  prevWeek(): void {
    const newStart = new Date(this.currentWeekStart);
    newStart.setDate(newStart.getDate() - 7);
    this.initWeek(newStart);
    this.loadRoster();
  }

  nextWeek(): void {
    const newStart = new Date(this.currentWeekStart);
    newStart.setDate(newStart.getDate() + 7);
    this.initWeek(newStart);
    this.loadRoster();
  }

  thisWeek(): void {
    this.initWeek(new Date());
    this.loadRoster();
  }

  get weekDisplayRange(): string {
    if (this.weekDays.length === 0) return '';
    const start = this.weekDays[0].date;
    const end = this.weekDays[6].date;
    return `${start} to ${end}`;
  }

  loadShifts(): void {
    this.shiftService.getAllShifts().subscribe({
      next: (res) => {
        if (res.data) {
          this.shifts = res.data;
          if (this.shifts.length > 0 && !this.bulkForm.shiftId) {
            this.bulkForm.shiftId = this.shifts[0].id!;
          }
        }
      },
      error: (err) => console.error('Failed to load shifts', err)
    });
  }

  loadDepartments(): void {
    this.employeeService.getDepartments().subscribe({
      next: (res) => {
        if (res.data) this.departments = res.data;
      },
      error: (err) => console.error('Failed to load departments', err)
    });
  }

  loadRoster(): void {
    this.loading = true;
    this.errorMessage = '';
    const startDate = this.weekDays[0].date;
    const endDate = this.weekDays[6].date;
    const dept = this.selectedDepartment === 'ALL' ? undefined : this.selectedDepartment;

    this.shiftService.getRosterCalendar(startDate, endDate, dept).subscribe({
      next: (res) => {
        this.loading = false;
        const entries: RosterEntry[] = res.data || [];
        this.buildRosterGrid(entries);
      },
      error: (err) => {
        this.loading = false;
        this.errorMessage = 'Failed to load shift roster. Please ensure backend is running.';
        console.error(err);
      }
    });
  }

  buildRosterGrid(entries: RosterEntry[]): void {
    const empMap = new Map<number, EmployeeRow>();

    for (const e of entries) {
      if (!empMap.has(e.employeeId)) {
        empMap.set(e.employeeId, {
          employeeId: e.employeeId,
          employeeCode: e.employeeCode || `EMP${e.employeeId}`,
          employeeName: e.employeeName,
          department: e.department || 'General',
          rosterMap: {}
        });
      }
      const row = empMap.get(e.employeeId)!;
      row.rosterMap[e.assignedDate] = e;
    }

    this.employeeRows = Array.from(empMap.values());
    this.applyFilter();
  }

  applyFilter(): void {
    let rows = this.employeeRows;

    if (this.selectedDepartment && this.selectedDepartment !== 'ALL') {
      rows = rows.filter(r => r.department.toLowerCase() === this.selectedDepartment.toLowerCase());
    }

    if (this.searchTerm.trim()) {
      const term = this.searchTerm.toLowerCase();
      rows = rows.filter(r =>
        r.employeeName.toLowerCase().includes(term) ||
        r.employeeCode.toLowerCase().includes(term) ||
        r.department.toLowerCase().includes(term)
      );
    }

    this.filteredRows = rows;
  }

  // Open single assign modal
  openAssignModal(row: EmployeeRow, date: string): void {
    const currentEntry = row.rosterMap[date];
    this.assignTarget = {
      employeeId: row.employeeId,
      employeeName: row.employeeName,
      date: date,
      currentShiftId: currentEntry ? currentEntry.shiftId : (this.shifts[0]?.id || 1),
      notes: currentEntry?.notes || ''
    };
    this.showAssignModal = true;
  }

  submitSingleAssign(): void {
    if (!this.assignTarget.currentShiftId) return;

    const req: AssignShiftRequest = {
      employeeId: this.assignTarget.employeeId,
      shiftId: this.assignTarget.currentShiftId,
      assignedDate: this.assignTarget.date,
      notes: this.assignTarget.notes
    };

    this.shiftService.assignShift(req).subscribe({
      next: (res) => {
        this.showAssignModal = false;
        this.setFeedback('Shift updated successfully for ' + this.assignTarget.employeeName);
        this.loadRoster();
      },
      error: (err) => {
        this.errorMessage = 'Failed to assign shift.';
        console.error(err);
      }
    });
  }

  openBulkModal(): void {
    this.bulkForm.department = this.selectedDepartment === 'ALL' ? 'ALL' : this.selectedDepartment;
    this.bulkForm.startDate = this.weekDays[0].date;
    this.bulkForm.endDate = this.weekDays[6].date;
    this.showBulkModal = true;
  }

  submitBulkAssign(): void {
    if (!this.bulkForm.shiftId || !this.bulkForm.startDate || !this.bulkForm.endDate) return;

    this.loading = true;
    this.shiftService.bulkAssignShifts(this.bulkForm).subscribe({
      next: (res) => {
        this.loading = false;
        this.showBulkModal = false;
        this.setFeedback(res.message || 'Bulk shifts assigned successfully.');
        this.loadRoster();
      },
      error: (err) => {
        this.loading = false;
        this.errorMessage = 'Bulk assignment failed. Please try again.';
        console.error(err);
      }
    });
  }

  setFeedback(msg: string): void {
    this.successMessage = msg;
    setTimeout(() => this.successMessage = '', 4500);
  }
}
