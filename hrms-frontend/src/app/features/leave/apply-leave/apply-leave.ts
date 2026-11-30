import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { LeaveService } from '../../../core/services/leave.service';
import { CompOffService } from '../../../core/services/comp-off.service';
import { ToastService } from '../../../core/services/toast.service';

export interface LeaveBalanceItem {
  leaveTypeId: number;
  leaveTypeName: string;
  totalAllocated: number;
  usedLeaves: number;
  remainingLeaves: number;
  badgeClass: string;
}

export interface TeammateLeaveItem {
  id: number;
  employeeName: string;
  employeeCode: string;
  department: string;
  designation: string;
  leaveType: string;
  startDate: string;
  endDate: string;
  totalDays: number;
  status: string;
}

@Component({
  selector: 'app-apply-leave',
  standalone: true,
  templateUrl: './apply-leave.html',
  styleUrls: ['./apply-leave.scss'],
  imports: [FormsModule, CommonModule, RouterLink]
})
export class ApplyLeaveComponent implements OnInit {
  private leaveService = inject(LeaveService);
  private compOffService = inject(CompOffService);
  private toastService = inject(ToastService);

  leaveTypes: any[] = [];
  balances: LeaveBalanceItem[] = [];

  // Comp-off grant request modal (Keka style)
  showCompOffModal = false;
  submittingCompOff = false;
  compOffForm = {
    workedDate: new Date().toISOString().split('T')[0],
    days: 1.0,
    reason: 'Weekend emergency production support'
  };

  leave: any = {
    leaveTypeId: '',
    startDate: '',
    endDate: '',
    isHalfDay: false,
    reason: ''
  };

  // Teammates on leave insights
  teammatesOnLeave: TeammateLeaveItem[] = [];
  loadingTeammates: boolean = false;
  hasCheckedTeammates: boolean = false;

  submitting: boolean = false;

  ngOnInit(): void {
    this.loadLeaveTypes();
    this.loadBalances();
  }

  loadLeaveTypes(): void {
    this.leaveService.getLeaveTypes().subscribe({
      next: (res: any) => {
        this.leaveTypes = res.data || res;
        if (this.leaveTypes.length > 0 && !this.leave.leaveTypeId) {
          this.leave.leaveTypeId = this.leaveTypes[0].id;
        }
      },
      error: (err) => console.error('Error loading leave types', err)
    });
  }

  loadBalances(): void {
    this.leaveService.getMyBalances().subscribe({
      next: (res: any) => {
        this.balances = res.data || res || [];
      },
      error: (err) => console.error('Error loading balances', err)
    });
  }

  get selectedBalance(): LeaveBalanceItem | undefined {
    if (!this.leave.leaveTypeId) return undefined;
    return this.balances.find(b => String(b.leaveTypeId) === String(this.leave.leaveTypeId));
  }

  get requestedDays(): number {
    if (this.leave.isHalfDay) return 0.5;
    if (!this.leave.startDate || !this.leave.endDate) return 0;
    const start = new Date(this.leave.startDate);
    const end = new Date(this.leave.endDate);
    if (isNaN(start.getTime()) || isNaN(end.getTime()) || end < start) return 0;
    const diffTime = Math.abs(end.getTime() - start.getTime());
    return Math.ceil(diffTime / (1000 * 60 * 60 * 24)) + 1;
  }

  get projectedBalance(): number {
    const bal = this.selectedBalance;
    if (!bal) return 0;
    return Math.max(0, bal.remainingLeaves - this.requestedDays);
  }

  get isInsufficientBalance(): boolean {
    const bal = this.selectedBalance;
    if (!bal || this.requestedDays <= 0) return false;
    return this.requestedDays > bal.remainingLeaves;
  }

  onDatesChanged(): void {
    if (this.leave.isHalfDay && this.leave.startDate) {
      this.leave.endDate = this.leave.startDate;
    }
    this.checkTeammatesOnLeave();
  }

  checkTeammatesOnLeave(): void {
    if (!this.leave.startDate || !this.leave.endDate) {
      this.teammatesOnLeave = [];
      this.hasCheckedTeammates = false;
      return;
    }

    if (new Date(this.leave.endDate) < new Date(this.leave.startDate)) {
      return;
    }

    this.loadingTeammates = true;
    this.hasCheckedTeammates = true;

    this.leaveService.getTeammatesOnLeave(this.leave.startDate, this.leave.endDate).subscribe({
      next: (res: any) => {
        this.teammatesOnLeave = res.data || res || [];
        this.loadingTeammates = false;
      },
      error: (err) => {
        console.error('Error checking teammate leaves', err);
        this.loadingTeammates = false;
      }
    });
  }

  submit(): void {
    if (!this.leave.leaveTypeId) {
      this.toastService.warning('Please select a leave category', 'Missing Information');
      return;
    }

    if (!this.leave.startDate || !this.leave.endDate) {
      this.toastService.warning('Please select both start and end dates', 'Missing Dates');
      return;
    }

    if (new Date(this.leave.endDate) < new Date(this.leave.startDate)) {
      this.toastService.error('End date cannot be earlier than start date', 'Invalid Dates');
      return;
    }

    if (!this.leave.reason || this.leave.reason.trim().length < 3) {
      this.toastService.warning('Please provide a reason for taking leave', 'Reason Required');
      return;
    }

    if (this.isInsufficientBalance) {
      this.toastService.error(
        `Insufficient leave balance! You requested ${this.requestedDays} days but only have ${this.selectedBalance?.remainingLeaves} days remaining.`,
        'Balance Exceeded'
      );
      return;
    }

    this.submitting = true;
    this.leaveService.applyLeave(this.leave).subscribe({
      next: () => {
        this.submitting = false;
        this.toastService.success(
          `Leave request for ${this.requestedDays} days submitted successfully for approval!`,
          'Leave Applied'
        );

        // Reset form
        this.leave = {
          leaveTypeId: this.leaveTypes[0]?.id || '',
          startDate: '',
          endDate: '',
          isHalfDay: false,
          reason: ''
        };
        this.teammatesOnLeave = [];
        this.hasCheckedTeammates = false;
        this.loadBalances();
      },
      error: (err) => {
        this.submitting = false;
        this.toastService.error(
          err?.error?.message || 'Error occurred while submitting leave request',
          'Application Error'
        );
      }
    });
  }

  openCompOffModal(): void {
    this.compOffForm = {
      workedDate: new Date().toISOString().split('T')[0],
      days: 1.0,
      reason: 'Weekend emergency production support'
    };
    this.showCompOffModal = true;
  }

  closeCompOffModal(): void {
    this.showCompOffModal = false;
  }

  submitCompOff(): void {
    if (!this.compOffForm.workedDate || !this.compOffForm.reason) {
      this.toastService.warning('Please specify the date worked and reason', 'Fields Required');
      return;
    }

    this.submittingCompOff = true;
    this.compOffService.apply(this.compOffForm).subscribe({
      next: () => {
        this.submittingCompOff = false;
        this.showCompOffModal = false;
        this.toastService.success(
          `Compensatory Off grant of ${this.compOffForm.days} day(s) requested! It will credit to your leave balance upon manager approval.`,
          'Comp-Off Requested'
        );
      },
      error: (err) => {
        this.submittingCompOff = false;
        this.toastService.error(err?.error?.message || 'Failed to submit comp-off request', 'Error');
      }
    });
  }
}
