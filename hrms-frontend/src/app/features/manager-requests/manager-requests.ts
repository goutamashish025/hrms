import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute } from '@angular/router';
import { ManagerRequestService } from '../../core/services/manager-request.service';
import { AttendanceRegularizationService } from '../../core/services/attendance-regularization.service';
import { CompOffService } from '../../core/services/comp-off.service';
import { ToastService } from '../../core/services/toast.service';

@Component({
  selector: 'app-manager-requests',
  templateUrl: './manager-requests.html',
  styleUrl: './manager-requests.scss',
  standalone: true,
  imports: [CommonModule]
})
export class ManagerRequests implements OnInit {

  requests: any[] = [];
  requestType: 'leave' | 'wfh' | 'regularization' | 'compoff' = 'leave';

  private managerRequestService = inject(ManagerRequestService);
  private regularizationService = inject(AttendanceRegularizationService);
  private compOffService = inject(CompOffService);
  private route = inject(ActivatedRoute);
  private toastService = inject(ToastService);

  ngOnInit() {
    this.requestType = (this.route.snapshot.data['type'] as any) || 'leave';
    this.loadRequests();
  }

  setType(type: 'leave' | 'wfh' | 'regularization' | 'compoff') {
    this.requestType = type;
    this.loadRequests();
  }

  loadRequests() {
    this.requests = [];
    if (this.requestType === 'regularization') {
      this.regularizationService.getPendingRegularizations().subscribe({
        next: (res: any) => {
          this.requests = res.data || [];
        },
        error: (err) => console.error('Failed to load pending regularizations', err)
      });
    } else if (this.requestType === 'compoff') {
      this.compOffService.getPendingCompOffGrants().subscribe({
        next: (res: any) => {
          this.requests = res.data || [];
        },
        error: (err) => console.error('Failed to load pending comp-off', err)
      });
    } else {
      this.managerRequestService.getPending(this.requestType).subscribe({
        next: (res: any) => {
          this.requests = res.data || res;
        },
        error: (err) => console.error('API ERROR ❌', err)
      });
    }
  }

  approve(id: number) {
    if (this.requestType === 'regularization') {
      this.regularizationService.approve(id).subscribe({
        next: () => {
          this.toastService.success(`Attendance Regularization #${id} approved! Attendance log updated.`, 'Regularization Approved');
          this.loadRequests();
        },
        error: (err) => this.toastService.error(err?.error?.message || 'Failed to approve regularization', 'Error')
      });
    } else if (this.requestType === 'compoff') {
      this.compOffService.approve(id).subscribe({
        next: () => {
          this.toastService.success(`Compensatory Off #${id} approved! Leave balance credited.`, 'Comp-Off Approved');
          this.loadRequests();
        },
        error: (err) => this.toastService.error(err?.error?.message || 'Failed to approve comp-off', 'Error')
      });
    } else {
      this.managerRequestService.approve(this.requestType, id).subscribe({
        next: () => {
          this.toastService.success(`Request #${id} approved successfully!`, 'Request Approved');
          this.loadRequests();
        },
        error: (err) => {
          this.toastService.error(err?.error?.message || 'Failed to approve request', 'Approval Error');
        }
      });
    }
  }

  reject(id: number) {
    if (this.requestType === 'regularization') {
      this.regularizationService.reject(id).subscribe({
        next: () => {
          this.toastService.warning(`Attendance Regularization #${id} has been rejected.`, 'Rejected');
          this.loadRequests();
        },
        error: (err) => this.toastService.error(err?.error?.message || 'Failed to reject regularization', 'Error')
      });
    } else if (this.requestType === 'compoff') {
      this.compOffService.reject(id).subscribe({
        next: () => {
          this.toastService.warning(`Comp-Off grant #${id} has been rejected.`, 'Rejected');
          this.loadRequests();
        },
        error: (err) => this.toastService.error(err?.error?.message || 'Failed to reject comp-off', 'Error')
      });
    } else {
      this.managerRequestService.reject(this.requestType, id).subscribe({
        next: () => {
          this.toastService.warning(`Request #${id} has been rejected.`, 'Request Rejected');
          this.loadRequests();
        },
        error: (err) => {
          this.toastService.error(err?.error?.message || 'Failed to reject request', 'Rejection Error');
        }
      });
    }
  }
}