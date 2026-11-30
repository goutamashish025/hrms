import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { EngagementService, PulseSurveyItem, EnpsAnalytics } from '../../../core/services/engagement.service';
import { TokenStorageService } from '../../../core/services/token-storage.service';

@Component({
  selector: 'app-pulse-surveys',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './pulse-surveys.html',
  styleUrls: ['./pulse-surveys.scss']
})
export class PulseSurveysComponent implements OnInit {
  private engagementService = inject(EngagementService);
  private tokenStorage = inject(TokenStorageService);

  userRole = '';
  isHrOrAdmin = false;

  surveys: PulseSurveyItem[] = [];
  analytics: EnpsAnalytics | null = null;

  loading = false;
  submitting = false;
  feedbackMessage = '';
  errorMessage = '';

  // Vote Modal
  selectedSurvey: PulseSurveyItem | null = null;
  selectedRating = 9;
  userComment = '';
  userDepartment = 'Engineering';

  ngOnInit(): void {
    this.userRole = this.tokenStorage.getItem('role') || '';
    this.isHrOrAdmin = ['HR_MANAGER', 'ADMIN'].includes(this.userRole.toUpperCase());

    const rawUser = this.tokenStorage.getItem('user');
    if (rawUser) {
      try {
        const u = JSON.parse(rawUser);
        if (u.department) this.userDepartment = u.department;
      } catch (e) {}
    }

    this.loadSurveys();
    this.loadAnalytics();
  }

  loadSurveys(): void {
    this.loading = true;
    this.engagementService.getActiveSurveys().subscribe({
      next: (res) => {
        this.loading = false;
        this.surveys = res.data || [];
      },
      error: (err) => {
        this.loading = false;
        console.error(err);
      }
    });
  }

  loadAnalytics(): void {
    this.engagementService.getEnpsAnalytics().subscribe({
      next: (res) => {
        if (res && res.data) {
          this.analytics = res.data;
        }
      },
      error: () => {}
    });
  }

  openVoteModal(s: PulseSurveyItem): void {
    this.selectedSurvey = s;
    this.selectedRating = 9;
    this.userComment = '';
  }

  submitVote(): void {
    if (!this.selectedSurvey) return;
    this.submitting = true;

    this.engagementService.submitResponse(
      this.selectedSurvey.id,
      this.selectedRating,
      this.userComment,
      this.userDepartment
    ).subscribe({
      next: () => {
        this.submitting = false;
        this.feedbackMessage = 'Thank you! Your anonymous pulse feedback has been cast and computed into eNPS.';
        this.selectedSurvey = null;
        this.loadSurveys();
        this.loadAnalytics();
      },
      error: () => {
        this.submitting = false;
        this.errorMessage = 'Failed to record response.';
      }
    });
  }

  getVerdictBadge(verdict: string): string {
    switch (verdict) {
      case 'EXCELLENT': return 'bg-success text-white';
      case 'HEALTHY': return 'bg-primary text-white';
      case 'NEEDS_ATTENTION': return 'bg-warning text-dark';
      default: return 'bg-danger text-white';
    }
  }
}
