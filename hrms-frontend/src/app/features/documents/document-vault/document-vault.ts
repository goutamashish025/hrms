import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { DocumentService, DocumentItem, VerifyDocumentRequest } from '../../../core/services/document.service';
import { TokenStorageService } from '../../../core/services/token-storage.service';

@Component({
  selector: 'app-document-vault',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './document-vault.html',
  styleUrls: ['./document-vault.scss']
})
export class DocumentVaultComponent implements OnInit {
  private docService = inject(DocumentService);
  private tokenStorage = inject(TokenStorageService);

  userRole = '';
  isHrOrAdmin = false;

  activeTab: 'my' | 'admin' = 'my';

  myDocuments: DocumentItem[] = [];
  adminDocuments: DocumentItem[] = [];
  loading = false;
  successMessage = '';
  errorMessage = '';

  // Filter
  statusFilter = 'ALL';
  searchTerm = '';

  // Upload Modal
  showUploadModal = false;
  selectedDocType = 'AADHAAR_CARD';
  selectedFile: File | null = null;
  uploading = false;

  // Verification Modal (HR)
  showVerifyModal = false;
  targetDoc: DocumentItem | null = null;
  verifyStatus: 'VERIFIED' | 'REJECTED' = 'VERIFIED';
  verifyNotes = '';

  docTypes = [
    { value: 'AADHAAR_CARD', label: 'Aadhaar Card' },
    { value: 'PAN_CARD', label: 'PAN Card' },
    { value: 'DEGREE_CERTIFICATE', label: 'Educational Degree / Diploma' },
    { value: 'OFFER_LETTER', label: 'Signed Offer / Appointment Letter' },
    { value: 'EXPERIENCE_LETTER', label: 'Previous Experience Letter' },
    { value: 'PAYSLIP_PREVIOUS', label: 'Previous Organization Payslip' },
    { value: 'PASSPORT', label: 'Passport / Travel ID' },
    { value: 'OTHER', label: 'Other Official Document' }
  ];

  ngOnInit(): void {
    this.userRole = this.tokenStorage.getItem('role') || '';
    this.isHrOrAdmin = ['HR_MANAGER', 'ADMIN'].includes(this.userRole.toUpperCase());

    if (this.isHrOrAdmin) {
      this.activeTab = 'admin';
      this.loadAdminDocuments();
    } else {
      this.activeTab = 'my';
    }
    this.loadMyDocuments();
  }

  loadMyDocuments(): void {
    this.loading = true;
    this.docService.getMyDocuments().subscribe({
      next: (res) => {
        this.loading = false;
        this.myDocuments = res.data || [];
      },
      error: (err) => {
        this.loading = false;
        console.error(err);
      }
    });
  }

  loadAdminDocuments(): void {
    this.loading = true;
    this.docService.getAllDocuments(this.statusFilter).subscribe({
      next: (res) => {
        this.loading = false;
        this.adminDocuments = res.data || [];
      },
      error: (err) => {
        this.loading = false;
        console.error(err);
      }
    });
  }

  get filteredAdminDocs(): DocumentItem[] {
    let list = this.adminDocuments;
    if (this.statusFilter && this.statusFilter !== 'ALL') {
      list = list.filter(d => d.status === this.statusFilter);
    }
    if (this.searchTerm.trim()) {
      const q = this.searchTerm.toLowerCase();
      list = list.filter(d =>
        d.employeeName.toLowerCase().includes(q) ||
        d.employeeCode.toLowerCase().includes(q) ||
        d.docType.toLowerCase().includes(q)
      );
    }
    return list;
  }

  onFileSelected(event: any): void {
    const file = event.target.files[0];
    if (file) {
      this.selectedFile = file;
    }
  }

  submitUpload(): void {
    if (!this.selectedDocType) return;

    this.uploading = true;
    const formData = new FormData();
    if (this.selectedFile) {
      formData.append('file', this.selectedFile);
    }
    formData.append('docType', this.selectedDocType);

    this.docService.uploadDocument(formData).subscribe({
      next: (res) => {
        this.uploading = false;
        this.showUploadModal = false;
        this.selectedFile = null;
        this.setFeedback('Document uploaded successfully. Awaiting HR verification.');
        this.loadMyDocuments();
        if (this.isHrOrAdmin) this.loadAdminDocuments();
      },
      error: (err) => {
        this.uploading = false;
        this.errorMessage = 'Failed to upload document.';
        console.error(err);
      }
    });
  }

  openVerifyModal(doc: DocumentItem): void {
    this.targetDoc = doc;
    this.verifyStatus = 'VERIFIED';
    this.verifyNotes = 'Verified against records';
    this.showVerifyModal = true;
  }

  submitVerification(): void {
    if (!this.targetDoc) return;

    const req: VerifyDocumentRequest = {
      status: this.verifyStatus,
      notes: this.verifyNotes
    };

    this.docService.verifyDocument(this.targetDoc.id, req).subscribe({
      next: (res) => {
        this.showVerifyModal = false;
        this.setFeedback(`Document marked as ${this.verifyStatus}`);
        this.loadAdminDocuments();
        this.loadMyDocuments();
      },
      error: (err) => {
        this.errorMessage = 'Failed to update verification status.';
        console.error(err);
      }
    });
  }

  formatDocType(type: string): string {
    return type.replace(/_/g, ' ');
  }

  setFeedback(msg: string): void {
    this.successMessage = msg;
    setTimeout(() => this.successMessage = '', 4500);
  }
}
