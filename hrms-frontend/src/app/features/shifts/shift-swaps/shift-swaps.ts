import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { ShiftSwapService, ShiftSwapItem, CreateSwapRequest } from '../../../core/services/shift-swap.service';
import { ShiftService, RosterEntry, Shift } from '../../../core/services/shift.service';
import { EmployeeService, EmployeeItem } from '../../../core/services/employee.service';
import { TokenStorageService } from '../../../core/services/token-storage.service';

@Component({
  selector: 'app-shift-swaps',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './shift-swaps.html',
  styleUrls: ['./shift-swaps.scss']
})
export class ShiftSwapsComponent implements OnInit {
  private swapService = inject(ShiftSwapService);
  private shiftService = inject(ShiftService);
  private employeeService = inject(EmployeeService);
  private tokenStorage = inject(TokenStorageService);

  activeTab: 'incoming' | 'my' | 'manager' = 'incoming';

  incomingRequests: ShiftSwapItem[] = [];
  myRequests: ShiftSwapItem[] = [];
  managerRequests: ShiftSwapItem[] = [];

  myRosters: RosterEntry[] = [];
  peers: EmployeeItem[] = [];
  shifts: Shift[] = [];

  // Modal
  showRequestModal = false;
  createForm: CreateSwapRequest = {
    requesterRosterId: 0,
    targetPeerId: 0,
    targetDate: new Date(Date.now() + 86400000).toISOString().substring(0, 10),
    targetShiftId: 1,
    reason: ''
  };

  userRole = '';
  isManagerOrAdmin = false;
  loading = false;
  submitting = false;

  successMessage = '';
  errorMessage = '';

  ngOnInit(): void {
    let r = this.tokenStorage.getItem('role') || '';
    if (!r) {
      const rawUser = this.tokenStorage.getItem('user');
      if (rawUser) {
        try { r = JSON.parse(rawUser).role || ''; } catch (e) {}
      }
    }
    this.userRole = (r || '').replace('ROLE_', '').toUpperCase().trim();
    this.isManagerOrAdmin = ['MANAGER', 'HR_MANAGER', 'ADMIN'].includes(this.userRole);

    this.loadIncoming();
    this.loadMyRequests();
    if (this.isManagerOrAdmin) {
      this.loadManagerRequests();
    }
    this.loadDependencies();
  }

  loadDependencies(): void {
    this.shiftService.getMyRoster().subscribe({
      next: (res: any) => { if (res?.data) this.myRosters = res.data; },
      error: (err: any) => console.error(err)
    });
    this.employeeService.getDirectory({ size: 100 }).subscribe({
      next: (res: any) => { if (res?.data?.content) this.peers = res.data.content; },
      error: (err: any) => console.error(err)
    });
    this.shiftService.getAllShifts().subscribe({
      next: (res: any) => { if (res?.data) this.shifts = res.data; },
      error: (err: any) => console.error(err)
    });
  }

  loadIncoming(): void {
    this.swapService.getIncomingRequests().subscribe({
      next: (res: any) => { if (res?.data) this.incomingRequests = res.data; },
      error: (err: any) => console.error(err)
    });
  }

  loadMyRequests(): void {
    this.swapService.getMyRequests().subscribe({
      next: (res: any) => { if (res?.data) this.myRequests = res.data; },
      error: (err: any) => console.error(err)
    });
  }

  loadManagerRequests(): void {
    this.swapService.getManagerPending().subscribe({
      next: (res: any) => { if (res?.data) this.managerRequests = res.data; },
      error: (err: any) => console.error(err)
    });
  }

  openRequestModal(): void {
    if (this.myRosters.length > 0) {
      this.createForm.requesterRosterId = this.myRosters[0].id;
    }
    if (this.peers.length > 0) {
      this.createForm.targetPeerId = this.peers[0].id;
    }
    if (this.shifts.length > 0 && this.shifts[0].id) {
      this.createForm.targetShiftId = this.shifts[0].id;
    }
    this.showRequestModal = true;
  }

  submitSwapRequest(): void {
    if (!this.createForm.requesterRosterId || !this.createForm.targetPeerId) {
      this.errorMessage = 'Please select your shift and target peer';
      return;
    }
    this.submitting = true;
    this.errorMessage = '';
    this.successMessage = '';

    this.swapService.createRequest(this.createForm).subscribe({
      next: () => {
        this.submitting = false;
        this.showRequestModal = false;
        this.successMessage = 'Shift swap request sent to peer for confirmation!';
        this.loadMyRequests();
      },
      error: (err) => {
        this.submitting = false;
        this.errorMessage = err?.error?.message || 'Failed to submit shift swap request.';
      }
    });
  }

  respondAsPeer(id: number, action: 'ACCEPT' | 'DECLINE'): void {
    this.swapService.respondAsPeer(id, action).subscribe({
      next: () => {
        this.successMessage = `You have ${action.toLowerCase()}ed the swap request.`;
        this.loadIncoming();
      },
      error: (err) => {
        this.errorMessage = err?.error?.message || 'Action failed.';
      }
    });
  }

  reviewAsManager(id: number, action: 'APPROVE' | 'REJECT'): void {
    this.swapService.reviewAsManager(id, action).subscribe({
      next: () => {
        this.successMessage = `Shift swap ${action.toLowerCase()}d and roster dynamically updated!`;
        this.loadManagerRequests();
      },
      error: (err) => {
        this.errorMessage = err?.error?.message || 'Manager action failed.';
      }
    });
  }
}
