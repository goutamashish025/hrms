import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import {
  PerformanceService,
  GoalItem,
  AppraisalReviewItem,
  CreateGoalRequest,
  SubmitSelfReviewRequest,
  ManagerEvaluationRequest
} from '../../../core/services/performance.service';
import { TokenStorageService } from '../../../core/services/token-storage.service';

@Component({
  selector: 'app-performance-reviews',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './performance-reviews.html',
  styleUrls: ['./performance-reviews.scss']
})
export class PerformanceReviewsComponent implements OnInit {
  private perfService = inject(PerformanceService);
  private tokenStorage = inject(TokenStorageService);

  userRole = '';
  isHrOrAdmin = false;

  activeTab: 'goals' | 'appraisals' | 'queue' = 'goals';

  myGoals: GoalItem[] = [];
  allGoals: GoalItem[] = [];
  myAppraisal: AppraisalReviewItem | null = null;
  allAppraisals: AppraisalReviewItem[] = [];

  loading = false;
  successMessage = '';
  errorMessage = '';

  // New Goal Modal
  showGoalModal = false;
  newGoal: CreateGoalRequest = {
    title: '',
    description: '',
    category: 'INDIVIDUAL',
    quarter: 'Q4-2026',
    progressPercentage: 20,
    dueDate: new Date(Date.now() + 30 * 86400000).toISOString().substring(0, 10)
  };

  // Self Review Modal
  showSelfReviewModal = false;
  selfReviewForm: SubmitSelfReviewRequest = {
    selfRating: 4.5,
    selfComments: ''
  };

  // Manager Evaluation Modal
  showEvalModal = false;
  targetAppraisal: AppraisalReviewItem | null = null;
  evalForm: ManagerEvaluationRequest = {
    managerRating: 4.5,
    managerFeedback: '',
    technicalScore: 4.5,
    deliveryScore: 4.5,
    leadershipScore: 4.0,
    recommendedHikePercentage: 12.0,
    promotionRecommended: false
  };

  ngOnInit(): void {
    this.userRole = this.tokenStorage.getItem('role') || '';
    this.isHrOrAdmin = ['HR_MANAGER', 'ADMIN', 'MANAGER'].includes(this.userRole.toUpperCase());

    this.loadMyGoals();
    this.loadMyAppraisal();

    if (this.isHrOrAdmin) {
      this.loadAllAppraisals();
      this.loadAllGoals();
    }
  }

  loadMyGoals(): void {
    this.perfService.getMyGoals().subscribe({
      next: (res) => { this.myGoals = res.data || []; },
      error: (err) => console.error(err)
    });
  }

  loadAllGoals(): void {
    this.perfService.getAllGoals().subscribe({
      next: (res) => { this.allGoals = res.data || []; },
      error: (err) => console.error(err)
    });
  }

  loadMyAppraisal(): void {
    this.perfService.getMyActiveAppraisal(2026).subscribe({
      next: (res) => {
        this.myAppraisal = res.data;
        if (this.myAppraisal?.selfRating) {
          this.selfReviewForm.selfRating = this.myAppraisal.selfRating;
          this.selfReviewForm.selfComments = this.myAppraisal.selfComments || '';
        }
      },
      error: (err) => console.error(err)
    });
  }

  loadAllAppraisals(): void {
    this.loading = true;
    this.perfService.getAllAppraisals(2026).subscribe({
      next: (res) => {
        this.loading = false;
        this.allAppraisals = res.data || [];
      },
      error: (err) => {
        this.loading = false;
        console.error(err);
      }
    });
  }

  submitNewGoal(): void {
    if (!this.newGoal.title.trim()) return;

    this.perfService.createGoal(this.newGoal).subscribe({
      next: (res) => {
        this.showGoalModal = false;
        this.setFeedback('Goal / OKR created successfully.');
        this.loadMyGoals();
        if (this.isHrOrAdmin) this.loadAllGoals();
        this.newGoal = { title: '', description: '', category: 'INDIVIDUAL', quarter: 'Q4-2026', progressPercentage: 20 };
      },
      error: (err) => {
        this.errorMessage = 'Failed to create goal.';
        console.error(err);
      }
    });
  }

  updateProgress(goal: GoalItem, newProg: number): void {
    goal.progressPercentage = newProg;
    const status = newProg >= 100 ? 'COMPLETED' : 'IN_PROGRESS';
    this.perfService.updateGoalProgress(goal.id, { progressPercentage: newProg, status }).subscribe({
      next: (res) => {
        goal.status = res.data?.status || status;
      },
      error: (err) => console.error(err)
    });
  }

  submitSelfAppraisal(): void {
    if (!this.myAppraisal) return;

    this.perfService.submitSelfReview(this.myAppraisal.id, this.selfReviewForm).subscribe({
      next: (res) => {
        this.showSelfReviewModal = false;
        this.myAppraisal = res.data;
        this.setFeedback('Self-review submitted to your reporting manager.');
        if (this.isHrOrAdmin) this.loadAllAppraisals();
      },
      error: (err) => {
        this.errorMessage = 'Failed to submit self review.';
        console.error(err);
      }
    });
  }

  openEvalModal(app: AppraisalReviewItem): void {
    this.targetAppraisal = app;
    this.evalForm = {
      managerRating: app.managerRating || 4.2,
      managerFeedback: app.managerFeedback || '',
      technicalScore: app.technicalScore || 4.0,
      deliveryScore: app.deliveryScore || 4.0,
      leadershipScore: app.leadershipScore || 4.0,
      recommendedHikePercentage: app.recommendedHikePercentage || 12.0,
      promotionRecommended: app.promotionRecommended || false
    };
    this.showEvalModal = true;
  }

  submitEvaluation(): void {
    if (!this.targetAppraisal) return;

    this.perfService.evaluateAppraisal(this.targetAppraisal.id, this.evalForm).subscribe({
      next: (res) => {
        this.showEvalModal = false;
        this.setFeedback(`Performance evaluation calibrated for ${this.targetAppraisal?.employeeName}`);
        this.loadAllAppraisals();
        this.loadMyAppraisal();
      },
      error: (err) => {
        this.errorMessage = 'Failed to submit appraisal evaluation.';
        console.error(err);
      }
    });
  }

  setFeedback(msg: string): void {
    this.successMessage = msg;
    setTimeout(() => this.successMessage = '', 4500);
  }
}
