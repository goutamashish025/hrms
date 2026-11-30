import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { AttendanceService } from '../../core/services/attendance.service';
import { AttendanceRegularizationService, AttendanceRegularizationItem } from '../../core/services/attendance-regularization.service';
import { ToastService } from '../../core/services/toast.service';

@Component({
  selector: 'app-attendance',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './attendance.html',
  styleUrls: ['./attendance.scss']
})
export class Attendance implements OnInit {

  attendanceList: any[] = [];
  filteredAttendance: any[] = [];
  todayRecord: any = null;

  availableMonths: string[] = [];
  selectedMonth: string = '';

  // Regularizations
  regularizations: AttendanceRegularizationItem[] = [];
  showRegularizeModal = false;
  submittingRegularize = false;
  regularizeForm = {
    date: new Date().toISOString().split('T')[0],
    checkIn: '09:30',
    checkOut: '18:30',
    reason: 'Biometric device error / missed punch'
  };

  constructor(
    private attendanceService: AttendanceService,
    private regularizationService: AttendanceRegularizationService,
    private toastService: ToastService
  ) {}

  ngOnInit(): void {
    this.loadAttendance();
    this.loadRegularizations();
  }

  loadRegularizations() {
    this.regularizationService.getMyRegularizations().subscribe({
      next: (res: any) => {
        if (res && res.data) {
          this.regularizations = res.data;
        }
      },
      error: (e) => console.error('Failed to load regularizations', e)
    });
  }

  openRegularizeModal() {
    this.regularizeForm = {
      date: new Date().toISOString().split('T')[0],
      checkIn: '09:30',
      checkOut: '18:30',
      reason: 'Biometric device error / missed punch'
    };
    this.showRegularizeModal = true;
  }

  closeRegularizeModal() {
    this.showRegularizeModal = false;
  }

  submitRegularize() {
    if (!this.regularizeForm.date || !this.regularizeForm.checkIn || !this.regularizeForm.checkOut) {
      this.toastService.warning('Please provide date and both in/out times', 'Fields Required');
      return;
    }

    this.submittingRegularize = true;
    this.regularizationService.applyRegularization(this.regularizeForm).subscribe({
      next: () => {
        this.submittingRegularize = false;
        this.showRegularizeModal = false;
        this.toastService.success('Attendance regularization submitted for manager approval!', 'Submitted');
        this.loadRegularizations();
      },
      error: (err) => {
        this.submittingRegularize = false;
        this.toastService.error(err?.error?.message || 'Failed to submit regularization', 'Error');
      }
    });
  }

  loadAttendance() {
    this.attendanceService.getMyAttendance().subscribe((res: any) => {
      this.attendanceList = res;

      const today = new Date().toISOString().split('T')[0];

      this.todayRecord = this.attendanceList.find(
        (a: any) => a.date === today
      );

      const currentMonth = today.substring(0, 7);
      const monthsWithData = Array.from(
        new Set(this.attendanceList.map((a: any) => a.date.substring(0, 7)))
      );

      this.availableMonths = Array.from(new Set([currentMonth, ...monthsWithData]))
        .sort()
        .reverse();

      this.selectedMonth = this.availableMonths[0] || currentMonth;
      this.applyMonthFilter();
    });
  }

  onMonthChange() {
    this.applyMonthFilter();
  }

  applyMonthFilter() {
    this.filteredAttendance = this.attendanceList.filter(
      (a: any) => a.date.startsWith(this.selectedMonth)
    );
  }

  monthLabel(month: string): string {
    const [year, monthNum] = month.split('-');
    const date = new Date(Number(year), Number(monthNum) - 1, 1);
    return date.toLocaleString('default', { month: 'long', year: 'numeric' });
  }

  checkIn() {
    this.attendanceService.checkIn().subscribe({
      next: () => {
        this.toastService.success('Checked in successfully! Have a productive day.', 'Clock In');
        this.loadAttendance();
      },
      error: (err) => {
        this.toastService.error(err?.error?.message || 'Check-in failed', 'Attendance Error');
      }
    });
  }

  checkOut() {
    this.attendanceService.checkOut().subscribe({
      next: () => {
        this.toastService.success('Checked out successfully! See you tomorrow.', 'Clock Out');
        this.loadAttendance();
      },
      error: (err) => {
        this.toastService.error(err?.error?.message || 'Check-out failed', 'Attendance Error');
      }
    });
  }
}