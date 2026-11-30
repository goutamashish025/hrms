import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { HolidayService, CompanyHoliday } from '../../../core/services/holiday.service';
import { TokenStorageService } from '../../../core/services/token-storage.service';
import { ToastService } from '../../../core/services/toast.service';

@Component({
  selector: 'app-holiday-calendar',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './holiday-calendar.html',
  styleUrls: ['./holiday-calendar.scss']
})
export class HolidayCalendarComponent implements OnInit {
  private holidayService = inject(HolidayService);
  private tokenStorage = inject(TokenStorageService);
  private toastService = inject(ToastService);

  holidays: CompanyHoliday[] = [];
  filteredHolidays: CompanyHoliday[] = [];
  activeFilter: 'ALL' | 'National' | 'Public' | 'Optional' = 'ALL';

  isHrOrAdmin: boolean = false;
  loading: boolean = false;
  submitting: boolean = false;

  // Add/Edit Modal
  showModal: boolean = false;
  modalMode: 'ADD' | 'EDIT' = 'ADD';
  currentHoliday: CompanyHoliday = {
    name: '',
    holidayDate: '',
    type: 'Public',
    description: ''
  };

  ngOnInit(): void {
    const role = (this.tokenStorage.getItem('role') || '').toUpperCase();
    this.isHrOrAdmin = role === 'HR_MANAGER' || role === 'ADMIN';
    this.loadHolidays();
  }

  loadHolidays(): void {
    this.loading = true;
    this.holidayService.getHolidays().subscribe({
      next: (res) => {
        this.loading = false;
        this.holidays = res.data || res || [];
        this.applyFilter(this.activeFilter);
      },
      error: (err) => {
        this.loading = false;
        console.error('Failed to load holidays', err);
        this.toastService.error('Failed to load holidays from server', 'Network Error');
      }
    });
  }

  applyFilter(type: 'ALL' | 'National' | 'Public' | 'Optional'): void {
    this.activeFilter = type;
    if (type === 'ALL') {
      this.filteredHolidays = [...this.holidays];
    } else {
      this.filteredHolidays = this.holidays.filter(h => h.type?.toLowerCase() === type.toLowerCase());
    }
  }

  get nextUpcomingHoliday(): CompanyHoliday | null {
    const today = new Date().toISOString().substring(0, 10);
    const upcoming = this.holidays.filter(h => h.holidayDate >= today);
    return upcoming.length > 0 ? upcoming[0] : null;
  }

  getDaysUntil(dateStr: string): number {
    const today = new Date();
    today.setHours(0, 0, 0, 0);
    const target = new Date(dateStr);
    target.setHours(0, 0, 0, 0);
    const diff = target.getTime() - today.getTime();
    return Math.ceil(diff / (1000 * 60 * 60 * 24));
  }

  openAddModal(): void {
    this.modalMode = 'ADD';
    this.currentHoliday = {
      name: '',
      holidayDate: new Date().toISOString().substring(0, 10),
      type: 'Public',
      description: ''
    };
    this.showModal = true;
  }

  openEditModal(holiday: CompanyHoliday): void {
    this.modalMode = 'EDIT';
    this.currentHoliday = { ...holiday };
    this.showModal = true;
  }

  closeModal(): void {
    this.showModal = false;
  }

  saveHoliday(): void {
    if (!this.currentHoliday.name || !this.currentHoliday.holidayDate) {
      this.toastService.warning('Please enter both holiday name and date', 'Missing Fields');
      return;
    }

    this.submitting = true;
    if (this.modalMode === 'ADD') {
      this.holidayService.addHoliday(this.currentHoliday).subscribe({
        next: () => {
          this.submitting = false;
          this.closeModal();
          this.toastService.success(`Holiday "${this.currentHoliday.name}" created successfully!`, 'Holiday Added');
          this.loadHolidays();
        },
        error: (err) => {
          this.submitting = false;
          this.toastService.error(err?.error?.message || 'Failed to add holiday', 'Save Error');
        }
      });
    } else {
      if (!this.currentHoliday.id) return;
      this.holidayService.updateHoliday(this.currentHoliday.id, this.currentHoliday).subscribe({
        next: () => {
          this.submitting = false;
          this.closeModal();
          this.toastService.success(`Holiday "${this.currentHoliday.name}" updated successfully!`, 'Holiday Updated');
          this.loadHolidays();
        },
        error: (err) => {
          this.submitting = false;
          this.toastService.error(err?.error?.message || 'Failed to update holiday', 'Update Error');
        }
      });
    }
  }

  deleteHoliday(holiday: CompanyHoliday): void {
    if (!holiday.id) return;
    if (confirm(`Are you sure you want to remove "${holiday.name}" from company holidays?`)) {
      this.holidayService.deleteHoliday(holiday.id).subscribe({
        next: () => {
          this.toastService.success(`Holiday "${holiday.name}" removed from calendar.`, 'Holiday Deleted');
          this.loadHolidays();
        },
        error: (err) => {
          this.toastService.error(err?.error?.message || 'Failed to delete holiday', 'Delete Error');
        }
      });
    }
  }

  getTypeBadge(type: string): string {
    const t = (type || '').toLowerCase();
    if (t.includes('national')) return 'bg-danger';
    if (t.includes('public')) return 'bg-primary';
    if (t.includes('optional')) return 'bg-warning text-dark';
    return 'bg-secondary';
  }
}
