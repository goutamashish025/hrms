import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import {
  Review360Service,
  Review360Item,
  CompetencyRadarSummary,
  SubmitFeedbackRequest,
  InitiateCycleRequest
} from '../../../core/services/review-360.service';
import { EmployeeService, EmployeeItem } from '../../../core/services/employee.service';
import { TokenStorageService } from '../../../core/services/token-storage.service';

@Component({
  selector: 'app-peer-reviews',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './peer-reviews.html',
  styleUrls: ['./peer-reviews.scss']
})
export class PeerReviewsComponent implements OnInit {
  private reviewService = inject(Review360Service);
  private employeeService = inject(EmployeeService);
  private tokenStorage = inject(TokenStorageService);

  pendingReviews: Review360Item[] = [];
  selectedReviewForFeedback: Review360Item | null = null;
  radarSummary: CompetencyRadarSummary | null = null;

  feedbackForm: SubmitFeedbackRequest = {
    reviewId: 0,
    technicalScore: 4.5,
    communicationScore: 4.0,
    leadershipScore: 4.0,
    executionScore: 4.5,
    strengths: '',
    areasForGrowth: ''
  };

  // Initiate Cycle Modal
  showInitiateModal = false;
  employees: EmployeeItem[] = [];
  initiateForm: InitiateCycleRequest = {
    reviewCycle: 'Q4 2026 Enterprise 360',
    revieweeId: 0,
    peerReviewerIds: []
  };

  userRole = '';
  currentUserId: number = 1;
  isManagerOrAdmin = false;
  submitting = false;

  successMessage = '';
  errorMessage = '';

  ngOnInit(): void {
    let r = this.tokenStorage.getItem('role') || '';
    const rawUser = this.tokenStorage.getItem('user');
    if (rawUser) {
      try {
        const u = JSON.parse(rawUser);
        r = u.role || r;
        this.currentUserId = u.id || 1;
      } catch (e) {}
    }
    this.userRole = (r || '').replace('ROLE_', '').toUpperCase().trim();
    this.isManagerOrAdmin = ['MANAGER', 'HR_MANAGER', 'ADMIN'].includes(this.userRole);

    this.loadPendingReviews();
    this.loadRadar(this.currentUserId);
    this.loadEmployees();
  }

  loadPendingReviews(): void {
    this.reviewService.getMyPendingReviews().subscribe({
      next: (res) => {
        if (res?.data) {
          this.pendingReviews = res.data;
          if (this.pendingReviews.length > 0 && !this.selectedReviewForFeedback) {
            this.openFeedbackModal(this.pendingReviews[0]);
          }
        }
      },
      error: (err) => console.error(err)
    });
  }

  loadRadar(empId: number): void {
    this.reviewService.getRadar(empId).subscribe({
      next: (res) => { if (res?.data) this.radarSummary = res.data; },
      error: (err) => console.error(err)
    });
  }

  loadEmployees(): void {
    this.employeeService.getDirectory({ size: 100 }).subscribe({
      next: (res) => {
        if (res?.data?.content) {
          this.employees = res.data.content;
          if (this.employees.length > 0) {
            this.initiateForm.revieweeId = this.employees[0].id;
          }
        }
      },
      error: (err) => console.error(err)
    });
  }

  openFeedbackModal(rev: Review360Item): void {
    this.selectedReviewForFeedback = rev;
    this.feedbackForm = {
      reviewId: rev.id,
      technicalScore: 4.5,
      communicationScore: 4.0,
      leadershipScore: 4.0,
      executionScore: 4.5,
      strengths: 'Outstanding problem solving and reliable code delivery',
      areasForGrowth: 'Could enhance cross-team documentation and strategic sharing'
    };
  }

  submitFeedback(): void {
    if (!this.selectedReviewForFeedback) return;
    this.submitting = true;
    this.errorMessage = '';
    this.successMessage = '';

    this.reviewService.submitFeedback(this.feedbackForm).subscribe({
      next: () => {
        this.submitting = false;
        this.selectedReviewForFeedback = null;
        this.successMessage = '360 peer feedback submitted with AI consensus synthesis!';
        this.loadPendingReviews();
        this.loadRadar(this.currentUserId);
      },
      error: (err) => {
        this.submitting = false;
        this.errorMessage = err?.error?.message || 'Failed to submit feedback.';
      }
    });
  }

  submitInitiateCycle(): void {
    if (!this.initiateForm.revieweeId) {
      this.errorMessage = 'Please select a reviewee';
      return;
    }
    this.reviewService.initiateCycle(this.initiateForm).subscribe({
      next: () => {
        this.showInitiateModal = false;
        this.successMessage = '360 review cycle successfully initiated!';
        this.loadPendingReviews();
      },
      error: (err) => {
        this.errorMessage = err?.error?.message || 'Failed to initiate review cycle.';
      }
    });
  }

  getOverallScoreBadge(score: number): string {
    if (score >= 4.5) return 'bg-success text-white';
    if (score >= 3.5) return 'bg-primary text-white';
    return 'bg-warning text-dark';
  }
}
