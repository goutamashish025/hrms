import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { LifecycleService, EmployeeExitItem, ResignationRequest, ClearanceUpdateRequest, RelievingLetter } from '../../../core/services/lifecycle.service';
import { TokenStorageService } from '../../../core/services/token-storage.service';

@Component({
  selector: 'app-exit-management',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './exit-management.html',
  styleUrls: ['./exit-management.scss']
})
export class ExitManagementComponent implements OnInit {
  private lifecycleService = inject(LifecycleService);
  private tokenStorage = inject(TokenStorageService);

  userRole = '';
  isHrOrAdmin = false;

  activeTab: 'queue' | 'my' = 'my';

  myExit: EmployeeExitItem | null = null;
  allExits: EmployeeExitItem[] = [];

  loading = false;
  successMessage = '';
  errorMessage = '';

  // Filters
  statusFilter = 'ALL';
  searchTerm = '';

  // Resignation Form (Self-Service)
  resignationForm: ResignationRequest = {
    noticePeriodDays: 30,
    proposedLastWorkingDay: '',
    reason: 'Better Career Opportunity',
    feedback: ''
  };

  // Clearance Modal (HR/Manager)
  showClearanceModal = false;
  selectedExit: EmployeeExitItem | null = null;
  clearanceType: 'MANAGER' | 'IT' | 'FINANCE' | 'HR' = 'MANAGER';
  isClearedCheck = false;
  clearanceNotes = '';
  fnfAmount = 0;

  // Relieving Letter Modal
  showLetterModal = false;
  relievingLetter: RelievingLetter | null = null;

  reasonsList = [
    'Better Career Opportunity & Growth',
    'Higher Studies / Academic Pursuit',
    'Relocation / Family Relocation',
    'Health / Personal Reasons',
    'Career Break / Sabbatical',
    'Entrepreneurial Venture'
  ];

  ngOnInit(): void {
    this.userRole = this.tokenStorage.getItem('role') || '';
    this.isHrOrAdmin = ['HR_MANAGER', 'ADMIN', 'MANAGER'].includes(this.userRole.toUpperCase());

    // Calculate default proposed LWD (30 days from today)
    const d = new Date();
    d.setDate(d.getDate() + 30);
    this.resignationForm.proposedLastWorkingDay = d.toISOString().substring(0, 10);

    if (this.isHrOrAdmin) {
      this.activeTab = 'queue';
      this.loadAllExits();
    } else {
      this.activeTab = 'my';
    }
    this.loadMyExit();
  }

  loadMyExit(): void {
    this.lifecycleService.getMyExit().subscribe({
      next: (res) => {
        this.myExit = res.data;
      },
      error: (err) => console.error(err)
    });
  }

  loadAllExits(): void {
    this.loading = true;
    this.lifecycleService.getAllExits(this.statusFilter).subscribe({
      next: (res) => {
        this.loading = false;
        this.allExits = res.data || [];
      },
      error: (err) => {
        this.loading = false;
        console.error(err);
      }
    });
  }

  get filteredExits(): EmployeeExitItem[] {
    let list = this.allExits;
    if (this.searchTerm.trim()) {
      const q = this.searchTerm.toLowerCase();
      list = list.filter(e =>
        e.employeeName.toLowerCase().includes(q) ||
        e.employeeCode.toLowerCase().includes(q) ||
        e.department.toLowerCase().includes(q) ||
        e.reason.toLowerCase().includes(q)
      );
    }
    return list;
  }

  submitResignation(): void {
    if (!this.resignationForm.reason) return;

    this.loading = true;
    this.lifecycleService.submitResignation(this.resignationForm).subscribe({
      next: (res) => {
        this.loading = false;
        this.myExit = res.data;
        this.setFeedback('Resignation submitted successfully. Awaiting Manager and HR review.');
        if (this.isHrOrAdmin) this.loadAllExits();
      },
      error: (err) => {
        this.loading = false;
        this.errorMessage = err.error?.message || 'Failed to submit resignation.';
        console.error(err);
      }
    });
  }

  openClearanceModal(exit: EmployeeExitItem, dept: 'MANAGER' | 'IT' | 'FINANCE' | 'HR'): void {
    this.selectedExit = exit;
    this.clearanceType = dept;

    switch (dept) {
      case 'MANAGER':
        this.isClearedCheck = exit.managerClearance;
        this.clearanceNotes = exit.managerClearanceNotes || 'Knowledge transfer approved';
        break;
      case 'IT':
        this.isClearedCheck = exit.itClearance;
        this.clearanceNotes = exit.itClearanceNotes || 'Hardware inventory verified';
        break;
      case 'FINANCE':
        this.isClearedCheck = exit.financeClearance;
        this.clearanceNotes = exit.financeClearanceNotes || 'Full & Final calculated';
        this.fnfAmount = exit.finalSettlementAmount || 75000;
        break;
      case 'HR':
        this.isClearedCheck = exit.hrClearance;
        this.clearanceNotes = exit.hrClearanceNotes || 'Exit interview completed';
        break;
    }
    this.showClearanceModal = true;
  }

  submitClearance(): void {
    if (!this.selectedExit) return;

    const req: ClearanceUpdateRequest = {
      departmentType: this.clearanceType,
      cleared: this.isClearedCheck,
      notes: this.clearanceNotes,
      finalSettlementAmount: this.clearanceType === 'FINANCE' ? this.fnfAmount : undefined
    };

    this.lifecycleService.updateClearance(this.selectedExit.id, req).subscribe({
      next: (res) => {
        this.showClearanceModal = false;
        this.setFeedback(`Clearance updated for ${this.clearanceType}`);
        this.loadAllExits();
        this.loadMyExit();
      },
      error: (err) => {
        this.errorMessage = 'Failed to update clearance.';
        console.error(err);
      }
    });
  }

  finalizeRelief(exit: EmployeeExitItem): void {
    if (!confirm(`Confirm official relief for ${exit.employeeName} (${exit.employeeCode})? This will deactivate employee portal access and issue relieving certificates.`)) return;

    this.lifecycleService.finalizeRelief(exit.id).subscribe({
      next: (res) => {
        this.setFeedback(`Employee ${exit.employeeName} has been officially relieved.`);
        this.loadAllExits();
        this.loadMyExit();
      },
      error: (err) => {
        this.errorMessage = 'Failed to finalize relief.';
        console.error(err);
      }
    });
  }

  viewRelievingLetter(exitId: number): void {
    this.lifecycleService.getRelievingLetter(exitId).subscribe({
      next: (res) => {
        this.relievingLetter = res.data;
        this.showLetterModal = true;
      },
      error: (err) => {
        this.errorMessage = 'Failed to generate relieving letter.';
        console.error(err);
      }
    });
  }

  printRelievingLetter(): void {
    const printContent = document.getElementById('printableLetterContent');
    if (!printContent) return;

    const win = window.open('', '_blank', 'width=850,height=1000');
    if (!win) return;

    win.document.write(`
      <!DOCTYPE html>
      <html>
        <head>
          <title>Relieving & Experience Certificate</title>
          <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css">
          <style>
            body { font-family: 'Georgia', serif; padding: 40px; color: #1e293b; }
            .letter-card { border: 2px solid #334155; padding: 40px; border-radius: 8px; }
            .company-header { border-bottom: 2px solid #0f172a; padding-bottom: 20px; margin-bottom: 30px; }
            .seal-badge { border: 2px dashed #0284c7; color: #0284c7; padding: 10px 20px; font-weight: bold; border-radius: 6px; display: inline-block; }
          </style>
        </head>
        <body onload="window.print(); window.close();">
          ${printContent.innerHTML}
        </body>
      </html>
    `);
    win.document.close();
  }

  setFeedback(msg: string): void {
    this.successMessage = msg;
    setTimeout(() => this.successMessage = '', 4500);
  }
}
