import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { WfhService } from '../../../core/services/wfh.service';
import { ToastService } from '../../../core/services/toast.service';

@Component({
  selector: 'app-apply-wfh',
  standalone: true,
  imports: [FormsModule, CommonModule],
  templateUrl: './apply-wfh.html',
  styleUrl: './apply-wfh.scss'
})
export class ApplyWfh {

  wfh: any = {
    date: '',
    type: 'WFH',
    reason: ''
  };

  constructor(
    private wfhService: WfhService,
    private toastService: ToastService
  ) {}

  submit() {
    if (!this.wfh.date || !this.wfh.reason) {
      this.toastService.warning('Please enter both the date and reason for WFH', 'Missing Information');
      return;
    }

    this.wfhService.submitWfhRequest(this.wfh).subscribe({
      next: (res) => {
        this.toastService.success('Work From Home request submitted successfully for approval!', 'WFH Submitted');

        // reset form
        this.wfh = {
          date: '',
          type: 'WFH',
          reason: ''
        };
      },
      error: (err) => {
        this.toastService.error(err?.error?.message || 'Failed to submit WFH request', 'Submission Error');
      }
    });
  }
}