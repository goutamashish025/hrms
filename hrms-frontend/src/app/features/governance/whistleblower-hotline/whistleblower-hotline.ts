import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import {
  WhistleblowerService,
  FileReportRequest,
  ReportPublicStatus,
  ConfidentialReportItem,
  UpdateInvestigationRequest
} from '../../../core/services/whistleblower.service';
import { TokenStorageService } from '../../../core/services/token-storage.service';

@Component({
  selector: 'app-whistleblower-hotline',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './whistleblower-hotline.html',
  styleUrls: ['./whistleblower-hotline.scss']
})
export class WhistleblowerHotlineComponent implements OnInit {
  private wbService = inject(WhistleblowerService);
  private tokenStorage = inject(TokenStorageService);

  activeTab: 'file' | 'track' | 'chamber' = 'file';

  userRole = '';
  isHrOrAdmin = false;

  // File Report form
  fileForm: FileReportRequest = {
    category: 'POSH_HARASSMENT',
    incidentDate: new Date().toISOString().split('T')[0],
    description: '',
    priority: 'HIGH'
  };

  // Case Token Tracking
  trackTokenInput = '';
  trackedCase: ReportPublicStatus | null = null;
  trackLoading = false;
  trackError = '';

  // Success dialog after filing
  generatedToken: string | null = null;
  copiedToken = false;

  // Confidential Chamber (HR / Admin)
  confidentialReports: ConfidentialReportItem[] = [];
  chamberLoading = false;
  selectedCaseForEdit: ConfidentialReportItem | null = null;
  showInvestigationModal = false;
  investigationForm: UpdateInvestigationRequest = {
    status: 'UNDER_INVESTIGATION',
    notes: '',
    resolutionSummary: ''
  };

  submitting = false;
  successMessage = '';
  errorMessage = '';

  ngOnInit(): void {
    this.userRole = this.tokenStorage.getItem('role') || '';
    this.isHrOrAdmin = ['HR_MANAGER', 'ADMIN'].includes(this.userRole.toUpperCase());

    if (this.isHrOrAdmin) {
      this.loadConfidentialReports();
    }
  }

  submitReport(): void {
    if (!this.fileForm.description || this.fileForm.description.trim().length < 15) {
      this.errorMessage = 'Please provide a detailed description (at least 15 characters)';
      return;
    }

    this.submitting = true;
    this.errorMessage = '';
    this.copiedToken = false;
    this.wbService.fileReport(this.fileForm).subscribe({
      next: (res) => {
        this.submitting = false;
        this.generatedToken = res.data?.caseToken || null;
        this.fileForm.description = '';
        if (this.isHrOrAdmin) {
          this.loadConfidentialReports();
        }
      },
      error: (err) => {
        this.submitting = false;
        this.errorMessage = err.error?.message || 'Failed to file report. Please try again.';
      }
    });
  }

  copyToken(token: string): void {
    if (navigator.clipboard) {
      navigator.clipboard.writeText(token).then(() => {
        this.copiedToken = true;
        setTimeout(() => this.copiedToken = false, 3000);
      });
    }
  }

  trackCase(): void {
    if (!this.trackTokenInput || this.trackTokenInput.trim().length < 5) {
      this.trackError = 'Please enter a valid Case Token (e.g. WB-XXXX-2026)';
      return;
    }

    this.trackLoading = true;
    this.trackError = '';
    this.trackedCase = null;

    this.wbService.trackReport(this.trackTokenInput.trim().toUpperCase()).subscribe({
      next: (res) => {
        this.trackLoading = false;
        this.trackedCase = res.data;
      },
      error: (err) => {
        this.trackLoading = false;
        this.trackError = err.error?.message || 'Case token not found. Please verify the code.';
      }
    });
  }

  loadConfidentialReports(): void {
    this.chamberLoading = true;
    this.wbService.getConfidentialReports().subscribe({
      next: (res) => {
        this.chamberLoading = false;
        this.confidentialReports = res.data || [];
      },
      error: () => {
        this.chamberLoading = false;
      }
    });
  }

  openInvestigationModal(report: ConfidentialReportItem): void {
    this.selectedCaseForEdit = report;
    this.investigationForm = {
      status: (report.investigationStatus as any) || 'UNDER_INVESTIGATION',
      notes: report.investigationNotes || '',
      resolutionSummary: report.resolutionSummary || ''
    };
    this.showInvestigationModal = true;
  }

  closeInvestigationModal(): void {
    this.showInvestigationModal = false;
    this.selectedCaseForEdit = null;
  }

  saveInvestigation(): void {
    if (!this.selectedCaseForEdit) return;

    this.submitting = true;
    this.wbService.updateInvestigation(this.selectedCaseForEdit.id, this.investigationForm).subscribe({
      next: () => {
        this.submitting = false;
        this.showInvestigationModal = false;
        this.successMessage = `Investigation docket updated for ${this.selectedCaseForEdit?.caseToken}`;
        this.loadConfidentialReports();
        setTimeout(() => this.successMessage = '', 5000);
      },
      error: (err) => {
        this.submitting = false;
        this.errorMessage = err.error?.message || 'Failed to update investigation';
      }
    });
  }

  getStatusBadge(status: string): string {
    switch (status) {
      case 'PENDING_TRIAGE': return 'bg-secondary text-white';
      case 'UNDER_INVESTIGATION': return 'bg-primary text-white';
      case 'EVIDENCE_COLLECTING': return 'bg-warning text-dark';
      case 'RESOLVED': return 'bg-success text-white';
      case 'DISMISSED': return 'bg-dark text-white';
      default: return 'bg-light text-dark';
    }
  }

  getPriorityBadge(priority: string): string {
    switch (priority) {
      case 'URGENT': return 'bg-danger text-white';
      case 'HIGH': return 'bg-danger bg-opacity-75 text-white';
      case 'MEDIUM': return 'bg-warning text-dark';
      default: return 'bg-info text-white';
    }
  }
}
