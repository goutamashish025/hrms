import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import {
  RecruitmentService,
  JobOpeningItem,
  CandidateItem,
  CreateJobOpeningRequest,
  CreateCandidateRequest,
  UpdateCandidateStageRequest
} from '../../../core/services/recruitment.service';
import { EmployeeService } from '../../../core/services/employee.service';
import { TokenStorageService } from '../../../core/services/token-storage.service';

@Component({
  selector: 'app-recruitment-board',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './recruitment-board.html',
  styleUrls: ['./recruitment-board.scss']
})
export class RecruitmentBoardComponent implements OnInit {
  private recruitService = inject(RecruitmentService);
  private employeeService = inject(EmployeeService);
  private tokenStorage = inject(TokenStorageService);

  userRole = '';
  isHrOrAdmin = false;

  activeTab: 'pipeline' | 'jobs' = 'pipeline';

  jobs: JobOpeningItem[] = [];
  candidates: CandidateItem[] = [];
  departments: string[] = [];

  loading = false;
  successMessage = '';
  errorMessage = '';

  // Pipeline Stages
  stages = [
    { key: 'APPLIED', label: 'Applied', color: '#64748b' },
    { key: 'SCREENING', label: 'Screening', color: '#0284c7' },
    { key: 'TECH_ROUND_1', label: 'Tech Round 1', color: '#7c3aed' },
    { key: 'TECH_ROUND_2', label: 'Tech Round 2', color: '#2563eb' },
    { key: 'HR_ROUND', label: 'HR Final', color: '#d97706' },
    { key: 'OFFERED', label: 'Offered', color: '#059669' },
    { key: 'HIRED', label: 'Hired', color: '#16a34a' }
  ];

  // Modals
  showJobModal = false;
  newJob: CreateJobOpeningRequest = {
    title: '',
    department: 'Engineering',
    employmentType: 'FULL_TIME',
    experienceLevel: 'MID_SENIOR',
    openPositions: 2,
    minSalary: 85000,
    maxSalary: 120000,
    location: 'Bengaluru, Hybrid',
    description: '',
    requirements: ''
  };

  showCandidateModal = false;
  newCandidate: CreateCandidateRequest = {
    jobOpeningId: 1,
    candidateName: '',
    email: '',
    phone: '',
    currentCompany: '',
    experienceYears: 4.0,
    source: 'LINKEDIN',
    notes: ''
  };

  ngOnInit(): void {
    this.userRole = this.tokenStorage.getItem('role') || '';
    this.isHrOrAdmin = ['HR_MANAGER', 'ADMIN', 'MANAGER'].includes(this.userRole.toUpperCase());

    this.loadJobs();
    this.loadCandidates();
    this.loadDepartments();
  }

  loadJobs(): void {
    this.recruitService.getAllJobs().subscribe({
      next: (res) => {
        this.jobs = res.data || [];
        if (this.jobs.length > 0 && !this.newCandidate.jobOpeningId) {
          this.newCandidate.jobOpeningId = this.jobs[0].id;
        }
      },
      error: (err) => console.error(err)
    });
  }

  loadCandidates(): void {
    this.loading = true;
    this.recruitService.getAllCandidates().subscribe({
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

  loadDepartments(): void {
    this.employeeService.getDepartments().subscribe({
      next: (res) => { if (res.data) this.departments = res.data; },
      error: (err) => console.error(err)
    });
  }

  getCandidatesInStage(stageKey: string): CandidateItem[] {
    return this.candidates.filter(c => c.stage === stageKey);
  }

  submitNewJob(): void {
    if (!this.newJob.title.trim()) return;

    this.recruitService.createJob(this.newJob).subscribe({
      next: (res) => {
        this.showJobModal = false;
        this.setFeedback(`Job ${res.data?.jobCode} published successfully.`);
        this.loadJobs();
      },
      error: (err) => {
        this.errorMessage = 'Failed to create job opening.';
        console.error(err);
      }
    });
  }

  submitNewCandidate(): void {
    if (!this.newCandidate.candidateName.trim() || !this.newCandidate.email.trim()) return;

    this.recruitService.createCandidate(this.newCandidate).subscribe({
      next: (res) => {
        this.showCandidateModal = false;
        this.setFeedback(`Candidate ${res.data?.candidateName} added to pipeline.`);
        this.loadCandidates();
        this.newCandidate = {
          jobOpeningId: this.jobs[0]?.id || 1,
          candidateName: '', email: '', phone: '', currentCompany: '', experienceYears: 3.5, source: 'LINKEDIN', notes: ''
        };
      },
      error: (err) => {
        this.errorMessage = 'Failed to register candidate.';
        console.error(err);
      }
    });
  }

  advanceStage(candidate: CandidateItem, targetStage: string): void {
    const req: UpdateCandidateStageRequest = {
      stage: targetStage,
      rating: candidate.rating,
      notes: candidate.notes
    };

    this.recruitService.updateCandidateStage(candidate.id, req).subscribe({
      next: (res) => {
        candidate.stage = targetStage as any;
        this.setFeedback(`${candidate.candidateName} moved to ${targetStage}`);
      },
      error: (err) => console.error(err)
    });
  }

  hireAndOnboard(candidate: CandidateItem): void {
    if (!confirm(`Confirm hiring and auto-onboarding for ${candidate.candidateName}? This will generate their official Employee ID and configure their profile in the Directory.`)) return;

    this.recruitService.hireAndOnboardCandidate(candidate.id).subscribe({
      next: (res) => {
        candidate.stage = 'HIRED';
        this.setFeedback(`🎉 ${candidate.candidateName} officially hired and onboarded as Employee ${res.data?.employeeCode}!`);
      },
      error: (err) => {
        this.errorMessage = err.error?.message || 'Failed to onboard candidate.';
        console.error(err);
      }
    });
  }

  setFeedback(msg: string): void {
    this.successMessage = msg;
    setTimeout(() => this.successMessage = '', 4500);
  }
}
