import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import {
  AtsPipelineService,
  PipelineCandidate,
  PipelineSummary,
  SubmitScorecardRequest
} from '../../../core/services/ats-pipeline.service';
import { TokenStorageService } from '../../../core/services/token-storage.service';
import { ToastService } from '../../../core/services/toast.service';

@Component({
  selector: 'app-candidate-pipeline',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './candidate-pipeline.html',
  styleUrls: ['./candidate-pipeline.scss']
})
export class CandidatePipelineComponent implements OnInit {
  private pipelineService = inject(AtsPipelineService);
  private tokenStorage = inject(TokenStorageService);
  private toastService = inject(ToastService);

  candidates: PipelineCandidate[] = [];
  summary: PipelineSummary | null = null;
  loading = false;
  submitting = false;
  successMessage = '';
  errorMessage = '';

  stages = [
    { key: 'PHONE_SCREEN', title: 'Phone Screen', icon: 'fas fa-phone-alt', color: '#6366f1' },
    { key: 'TECH_ROUND_1', title: 'Tech Round 1', icon: 'fas fa-code', color: '#0ea5e9' },
    { key: 'SYSTEM_DESIGN', title: 'System Design', icon: 'fas fa-cubes', color: '#f59e0b' },
    { key: 'LEADERSHIP_FIT', title: 'Leadership Fit', icon: 'fas fa-users-cog', color: '#8b5cf6' },
    { key: 'OFFER_STAGE', title: 'Offer Stage', icon: 'fas fa-award', color: '#10b981' }
  ];

  // Scorecard modal
  showScorecardModal = false;
  selectedCandidate: PipelineCandidate | null = null;
  scorecardForm: SubmitScorecardRequest = {
    interviewId: 0,
    technicalScore: 4.5,
    problemSolvingScore: 4.5,
    communicationScore: 4.0,
    recommendation: 'STRONG_HIRE',
    interviewerFeedback: ''
  };

  ngOnInit(): void {
    this.loadData();
  }

  loadData(): void {
    this.loading = true;
    this.loadSummary();
    this.pipelineService.getPipeline().subscribe({
      next: (res) => {
        this.loading = false;
        this.candidates = res.data || [];
      },
      error: (err) => {
        this.loading = false;
        console.error(err);
      }
    });
  }

  loadSummary(): void {
    this.pipelineService.getSummary().subscribe({
      next: (res) => {
        if (res && res.data) {
          this.summary = res.data;
        }
      },
      error: () => {}
    });
  }

  getCandidatesByStage(stageKey: string): PipelineCandidate[] {
    return this.candidates.filter(c => c.stage === stageKey);
  }

  openScorecardModal(cand: PipelineCandidate): void {
    this.selectedCandidate = cand;
    this.scorecardForm = {
      interviewId: cand.interviewId,
      technicalScore: cand.overallScore ? Math.round(cand.overallScore * 10) / 10 : 4.5,
      problemSolvingScore: 4.5,
      communicationScore: 4.0,
      recommendation: (cand.recommendation as any) || 'STRONG_HIRE',
      interviewerFeedback: cand.interviewerFeedback || ''
    };
    this.showScorecardModal = true;
  }

  closeScorecardModal(): void {
    this.showScorecardModal = false;
    this.selectedCandidate = null;
  }

  get computedScorecardAverage(): number {
    const avg = (this.scorecardForm.technicalScore + this.scorecardForm.problemSolvingScore + this.scorecardForm.communicationScore) / 3;
    return Math.round(avg * 10) / 10;
  }

  submitScorecard(): void {
    this.submitting = true;
    this.errorMessage = '';
    this.pipelineService.submitScorecard(this.scorecardForm).subscribe({
      next: (res) => {
        this.submitting = false;
        this.showScorecardModal = false;
        this.successMessage = `Scorecard recorded for ${this.selectedCandidate?.candidateName}!`;
        this.loadData();
        setTimeout(() => this.successMessage = '', 5000);
      },
      error: (err) => {
        this.submitting = false;
        this.errorMessage = err.error?.message || 'Failed to submit scorecard';
      }
    });
  }

  advanceToNextStage(cand: PipelineCandidate): void {
    const currentIndex = this.stages.findIndex(s => s.key === cand.stage);
    if (currentIndex >= this.stages.length - 1) {
      this.toastService.info('Candidate is already at final Offer Stage!', 'Pipeline');
      return;
    }
    const nextStage = this.stages[currentIndex + 1].key;

    if (!confirm(`Advance ${cand.candidateName} to ${this.stages[currentIndex + 1].title}?`)) {
      return;
    }

    this.pipelineService.advanceStage(cand.interviewId, nextStage).subscribe({
      next: (res) => {
        this.successMessage = `🎉 ${cand.candidateName} advanced to ${this.stages[currentIndex + 1].title}!`;
        this.loadData();
        setTimeout(() => this.successMessage = '', 5000);
      },
      error: (err) => {
        this.errorMessage = err.error?.message || 'Failed to advance stage';
        setTimeout(() => this.errorMessage = '', 5000);
      }
    });
  }

  getRecommendationBadge(rec?: string): string {
    switch (rec) {
      case 'STRONG_HIRE': return 'bg-success text-white';
      case 'HIRE': return 'bg-primary text-white';
      case 'WEAK_HIRE': return 'bg-warning text-dark';
      case 'NO_HIRE': return 'bg-danger text-white';
      default: return 'bg-light text-secondary border';
    }
  }

  getMatchScoreClass(score: number): string {
    if (score >= 90) return 'text-success bg-success bg-opacity-10 border border-success border-opacity-25';
    if (score >= 80) return 'text-primary bg-primary bg-opacity-10 border border-primary border-opacity-25';
    return 'text-warning bg-warning bg-opacity-10 border border-warning border-opacity-25';
  }
}
