import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import {
  AnalyticsService,
  ExecutiveDashboard,
  StatutoryReport,
  AnnouncementItem,
  CreateAnnouncementRequest
} from '../../../core/services/analytics.service';
import { TokenStorageService } from '../../../core/services/token-storage.service';

@Component({
  selector: 'app-executive-analytics',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './executive-analytics.html',
  styleUrls: ['./executive-analytics.scss']
})
export class ExecutiveAnalyticsComponent implements OnInit {
  private analyticsService = inject(AnalyticsService);
  private tokenStorage = inject(TokenStorageService);

  userRole = '';
  isHrOrAdmin = false;

  activeTab: 'executive' | 'compliance' | 'announcements' = 'executive';

  // Period Selector for Compliance
  selectedMonth = 11;
  selectedYear = 2026;
  months = [
    { value: 1, label: 'January' },
    { value: 2, label: 'February' },
    { value: 3, label: 'March' },
    { value: 4, label: 'April' },
    { value: 5, label: 'May' },
    { value: 6, label: 'June' },
    { value: 7, label: 'July' },
    { value: 8, label: 'August' },
    { value: 9, label: 'September' },
    { value: 10, label: 'October' },
    { value: 11, label: 'November' },
    { value: 12, label: 'December' }
  ];
  years = [2024, 2025, 2026, 2027];

  // Data states
  executiveData: ExecutiveDashboard | null = null;
  statutoryData: StatutoryReport | null = null;
  announcements: AnnouncementItem[] = [];

  loadingExecutive = false;
  loadingCompliance = false;
  loadingAnnouncements = false;

  feedbackMessage = '';
  errorMessage = '';

  // New Announcement Modal
  showAnnouncementModal = false;
  submittingAnnouncement = false;
  newAnnouncement: CreateAnnouncementRequest = {
    title: '',
    content: '',
    category: 'POLICY_UPDATE',
    priority: 'NORMAL',
    targetDepartment: 'ALL',
    pinned: false
  };

  ngOnInit(): void {
    this.userRole = this.tokenStorage.getItem('role') || '';
    this.isHrOrAdmin = this.userRole === 'HR_MANAGER' || this.userRole === 'ADMIN';

    const now = new Date();
    this.selectedMonth = now.getMonth() + 1;
    this.selectedYear = now.getFullYear();

    this.loadExecutiveDashboard();
    this.loadAnnouncements();
    if (this.isHrOrAdmin) {
      this.loadStatutoryCompliance();
    }
  }

  setTab(tab: 'executive' | 'compliance' | 'announcements'): void {
    this.activeTab = tab;
    this.feedbackMessage = '';
    this.errorMessage = '';
    if (tab === 'compliance' && !this.statutoryData) {
      this.loadStatutoryCompliance();
    }
  }

  loadExecutiveDashboard(): void {
    this.loadingExecutive = true;
    this.analyticsService.getExecutiveDashboard().subscribe({
      next: (res) => {
        this.loadingExecutive = false;
        if (res && res.data) {
          this.executiveData = res.data;
        }
      },
      error: (err) => {
        this.loadingExecutive = false;
        console.error('Failed to load executive analytics:', err);
      }
    });
  }

  loadStatutoryCompliance(): void {
    this.loadingCompliance = true;
    this.analyticsService.getStatutoryCompliance(this.selectedMonth, this.selectedYear).subscribe({
      next: (res) => {
        this.loadingCompliance = false;
        if (res && res.data) {
          this.statutoryData = res.data;
        }
      },
      error: (err) => {
        this.loadingCompliance = false;
        console.error('Failed to load statutory compliance:', err);
      }
    });
  }

  loadAnnouncements(): void {
    this.loadingAnnouncements = true;
    this.analyticsService.getAllAnnouncements().subscribe({
      next: (res) => {
        this.loadingAnnouncements = false;
        if (res && res.data) {
          this.announcements = res.data;
        }
      },
      error: (err) => {
        this.loadingAnnouncements = false;
        console.error('Failed to load announcements:', err);
      }
    });
  }

  exportStatutoryCsv(): void {
    const url = this.analyticsService.exportComplianceCsvUrl(this.selectedMonth, this.selectedYear);
    window.open(url, '_blank');
  }

  openAnnouncementModal(): void {
    this.newAnnouncement = {
      title: '',
      content: '',
      category: 'POLICY_UPDATE',
      priority: 'NORMAL',
      targetDepartment: 'ALL',
      pinned: false
    };
    this.showAnnouncementModal = true;
  }

  closeAnnouncementModal(): void {
    this.showAnnouncementModal = false;
  }

  submitAnnouncement(): void {
    if (!this.newAnnouncement.title || !this.newAnnouncement.content) {
      this.errorMessage = 'Please provide both title and content for the announcement.';
      return;
    }

    this.submittingAnnouncement = true;
    this.analyticsService.createAnnouncement(this.newAnnouncement).subscribe({
      next: (res) => {
        this.submittingAnnouncement = false;
        this.feedbackMessage = 'Announcement broadcasted successfully!';
        this.closeAnnouncementModal();
        this.loadAnnouncements();
      },
      error: (err) => {
        this.submittingAnnouncement = false;
        this.errorMessage = err?.error?.message || 'Failed to post announcement.';
      }
    });
  }

  deleteAnnouncement(id: number): void {
    if (!confirm('Are you sure you want to remove this announcement?')) return;

    this.analyticsService.deleteAnnouncement(id).subscribe({
      next: () => {
        this.feedbackMessage = 'Announcement removed.';
        this.loadAnnouncements();
      },
      error: (err) => {
        this.errorMessage = 'Failed to delete announcement.';
      }
    });
  }

  getCategoryBadgeClass(category: string): string {
    switch (category) {
      case 'POLICY_UPDATE': return 'bg-primary text-white';
      case 'URGENT_NOTICE': return 'bg-danger text-white';
      case 'CELEBRATION': return 'bg-success text-white';
      default: return 'bg-secondary text-white';
    }
  }

  getPriorityBadgeClass(priority: string): string {
    switch (priority) {
      case 'CRITICAL': return 'bg-danger';
      case 'HIGH': return 'bg-warning text-dark';
      default: return 'bg-info text-white';
    }
  }
}
