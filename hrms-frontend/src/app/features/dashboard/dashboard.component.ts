import { Component, OnInit, OnDestroy, inject, PLATFORM_ID } from '@angular/core';
import { CommonModule, isPlatformBrowser } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { TokenStorageService } from '../../core/services/token-storage.service';
import { DashboardService, DashboardStats } from '../../core/services/dashboard.service';
import { CelebrationService, CelebrationItem, WishPayload } from '../../core/services/celebration.service';
import { AttendanceRegularizationService, WorkHoursSummary } from '../../core/services/attendance-regularization.service';
import { ToastService } from '../../core/services/toast.service';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.scss'
})
export class Dashboard implements OnInit, OnDestroy {
  private tokenStorage = inject(TokenStorageService);
  private dashboardService = inject(DashboardService);
  private celebrationService = inject(CelebrationService);
  private regularizationService = inject(AttendanceRegularizationService);
  private toastService = inject(ToastService);
  private platformId = inject(PLATFORM_ID);

  stats: DashboardStats | null = null;
  loading = true;

  // Live Work Hours & Attendance Regularization (Keka Style)
  workHours: WorkHoursSummary | null = null;
  showRegularizeModal = false;
  submittingRegularize = false;
  regularizeForm = {
    date: new Date().toISOString().split('T')[0],
    checkIn: '09:30',
    checkOut: '18:30',
    reason: 'Biometric device error / missed punch'
  };

  // Real-time clock and date
  currentTime = '';
  todayDay = '';
  todayMonthYear = '';
  private timerId: any = null;

  userName = 'Employee';
  role = '';

  // Celebrations & Milestones
  celebrationTab: 'BIRTHDAYS' | 'ANNIVERSARIES' = 'BIRTHDAYS';
  upcomingBirthdays: CelebrationItem[] = [];
  upcomingAnniversaries: CelebrationItem[] = [];
  loadingCelebrations = false;

  // Send Wish Modal State
  showWishModal = false;
  selectedCelebration: CelebrationItem | null = null;
  wishMessage = '';
  sendingWish = false;

  presetBirthdayWishes = [
    'Wishing you a very happy birthday filled with joy, laughter, and success! 🎂🎈✨',
    'Warmest birthday wishes! So grateful to work alongside such a fantastic teammate! 🎉🍰',
    'May this year bring you great health, happiness, and outstanding achievements! 🌟🎂',
    'Happy Birthday! Have a wonderful day of celebration and a fantastic year ahead! 🎈🎊'
  ];

  presetAnniversaryWishes = [
    'Congratulations on reaching this remarkable work milestone! Proud to have you on the team! 🚀🏆',
    'Happy Work Anniversary! Thank you for your leadership, dedication, and inspiring hard work! 🎊👏',
    'Huge congratulations on another successful year with us! Here is to many more achievements ahead! 🥂✨',
    'Happy Milestone Anniversary! Your impact and positive energy make our squad better every day! 🌟💪'
  ];

  ngOnInit(): void {
    this.role = this.tokenStorage.getItem('role') || '';
    const userRaw = this.tokenStorage.getItem('user');
    if (userRaw) {
      try {
        const u = JSON.parse(userRaw);
        this.userName = u.firstName || 'Employee';
      } catch (e) {
        // fallback
      }
    }

    this.updateClock();

    if (isPlatformBrowser(this.platformId)) {
      this.timerId = setInterval(() => {
        this.updateClock();
      }, 1000);
    }

    this.loadStats();
    this.loadCelebrations();
    this.loadWorkHours();
  }

  loadWorkHours(): void {
    this.regularizationService.getTodayWorkHours().subscribe({
      next: (res) => {
        if (res && res.data) {
          this.workHours = res.data;
        }
      },
      error: (e) => console.error('Failed to load work hours', e)
    });
  }

  openRegularizeModal(): void {
    this.regularizeForm = {
      date: new Date().toISOString().split('T')[0],
      checkIn: '09:30',
      checkOut: '18:30',
      reason: 'Biometric device error / missed punch'
    };
    this.showRegularizeModal = true;
  }

  closeRegularizeModal(): void {
    this.showRegularizeModal = false;
  }

  submitRegularize(): void {
    if (!this.regularizeForm.date || !this.regularizeForm.checkIn || !this.regularizeForm.checkOut) {
      this.toastService.warning('Please provide date, check-in, and check-out times', 'Fields Required');
      return;
    }

    this.submittingRegularize = true;
    this.regularizationService.applyRegularization(this.regularizeForm).subscribe({
      next: (res) => {
        this.submittingRegularize = false;
        this.showRegularizeModal = false;
        this.toastService.success('Attendance regularization request submitted for manager approval!', 'Submitted');
        this.loadWorkHours();
      },
      error: (err) => {
        this.submittingRegularize = false;
        console.error('Failed to submit regularization', err);
        this.toastService.error(err?.error?.message || 'Failed to submit regularization request', 'Error');
      }
    });
  }

  ngOnDestroy(): void {
    if (this.timerId) {
      clearInterval(this.timerId);
    }
  }

  updateClock(): void {
    const now = new Date();
    this.currentTime = now.toLocaleTimeString('en-US', {
      hour: '2-digit',
      minute: '2-digit',
      second: '2-digit',
      hour12: true
    });

    this.todayDay = now.getDate().toString().padStart(2, '0');
    this.todayMonthYear = now.toLocaleDateString('en-US', {
      month: 'short',
      year: 'numeric'
    });
  }

  loadStats(): void {
    this.loading = true;
    this.dashboardService.getStats().subscribe({
      next: (res) => {
        if (res && res.data) {
          this.stats = res.data;
          if (res.data.welcomeName) {
            this.userName = res.data.welcomeName;
          }
        }
        this.loading = false;
      },
      error: (err) => {
        console.error('Failed to load dashboard stats', err);
        this.loading = false;
      }
    });
  }

  loadCelebrations(): void {
    this.loadingCelebrations = true;
    this.celebrationService.getUpcomingCelebrations().subscribe({
      next: (res) => {
        this.loadingCelebrations = false;
        if (res && res.data) {
          this.upcomingBirthdays = res.data.birthdays || [];
          this.upcomingAnniversaries = res.data.anniversaries || [];
        }
      },
      error: (err) => {
        this.loadingCelebrations = false;
        console.error('Failed to load upcoming celebrations', err);
      }
    });
  }

  setCelebrationTab(tab: 'BIRTHDAYS' | 'ANNIVERSARIES'): void {
    this.celebrationTab = tab;
  }

  openWishModal(item: CelebrationItem): void {
    const isToday = item.daysUntil == 0 || item.isToday || (item.dateDisplay && item.dateDisplay.includes('Today'));
    if (!isToday) {
      this.toastService.info(`Wishes can be sent on ${item.employeeName}'s celebration day (${item.dateDisplay})!`, 'Upcoming Celebration');
      return;
    }
    this.selectedCelebration = item;
    const isBday = item.celebrationType === 'BIRTHDAY';
    this.wishMessage = isBday
      ? `Happy Birthday ${item.employeeName}! Wishing you a wonderful year ahead filled with happiness and success! 🎂🎉`
      : `Happy Work Anniversary ${item.employeeName}! Thank you for your leadership and contributions! 🚀🎊`;
    this.showWishModal = true;
  }

  selectPreset(preset: string): void {
    this.wishMessage = preset;
  }

  closeWishModal(): void {
    this.showWishModal = false;
    this.selectedCelebration = null;
    this.wishMessage = '';
  }

  sendWish(): void {
    if (!this.selectedCelebration) return;
    if (!this.wishMessage || this.wishMessage.trim().length < 3) {
      this.toastService.warning('Please enter a warm celebratory message', 'Greeting Required');
      return;
    }

    this.sendingWish = true;
    const payload: WishPayload = {
      targetUserId: this.selectedCelebration.employeeId,
      wishType: this.selectedCelebration.celebrationType,
      message: this.wishMessage.trim()
    };

    this.celebrationService.sendWish(payload).subscribe({
      next: (res) => {
        this.sendingWish = false;
        const recipient = this.selectedCelebration?.employeeName || 'your colleague';
        const isBday = this.selectedCelebration?.celebrationType === 'BIRTHDAY';
        this.closeWishModal();

        this.toastService.success(
          isBday
            ? `Birthday greetings delivered to ${recipient}! 🎂🎉`
            : `Work anniversary congratulations delivered to ${recipient}! 🎊🚀`,
          'Celebration Sent'
        );
      },
      error: (err) => {
        this.sendingWish = false;
        this.toastService.error(err?.error?.message || 'Failed to send celebration wish', 'Delivery Error');
      }
    });
  }
}
