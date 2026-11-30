import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { AnalyticsService, AnnouncementItem, CreateAnnouncementRequest } from '../../../core/services/analytics.service';
import { CelebrationService, CelebrationItem, WishPayload } from '../../../core/services/celebration.service';
import { KudosService, KudoFeedItem } from '../../../core/services/kudos.service';
import { ToastService } from '../../../core/services/toast.service';
import { TokenStorageService } from '../../../core/services/token-storage.service';

@Component({
  selector: 'app-company-wall',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './company-wall.html',
  styleUrls: ['./company-wall.scss']
})
export class CompanyWallComponent implements OnInit {
  private analyticsService = inject(AnalyticsService);
  private celebrationService = inject(CelebrationService);
  private kudosService = inject(KudosService);
  private toast = inject(ToastService);
  private tokenStorage = inject(TokenStorageService);

  loading = true;
  filter: 'ALL' | 'ANNOUNCEMENTS' | 'CELEBRATIONS' | 'KUDOS' = 'ALL';

  announcements: AnnouncementItem[] = [];
  todayCelebrations: CelebrationItem[] = [];
  kudosFeed: KudoFeedItem[] = [];

  canPublish = false;
  publishModal = false;
  newPost: CreateAnnouncementRequest = {
    title: '',
    content: '',
    category: 'GENERAL',
    priority: 'NORMAL',
    targetDepartment: 'ALL',
    pinned: false
  };

  // Wishing modal state
  selectedCelebration: CelebrationItem | null = null;
  wishModal = false;
  wishMessage = '';
  sendingWish = false;

  ngOnInit(): void {
    const role = this.tokenStorage.getUserRole();
    this.canPublish = role === 'ADMIN' || role === 'HR_MANAGER';
    this.loadWallData();
  }

  loadWallData(): void {
    this.loading = true;

    // 1. Announcements
    this.analyticsService.getAllAnnouncements().subscribe({
      next: (res) => {
        if (res && res.data) {
          this.announcements = res.data;
        }
      },
      error: (e) => console.error('Failed to load announcements', e)
    });

    // 2. Celebrations
    this.celebrationService.getUpcomingCelebrations().subscribe({
      next: (res) => {
        if (res && res.data) {
          const bdays: CelebrationItem[] = res.data.birthdays || [];
          const annivs: CelebrationItem[] = res.data.anniversaries || [];
          // Filter to today or upcoming 3 days
          this.todayCelebrations = [...bdays, ...annivs].filter(
            c => c.daysUntil == 0 || c.isToday || (c.dateDisplay && c.dateDisplay.includes('Today')) || c.daysUntil <= 3
          );
        }
      },
      error: (e) => console.error('Failed to load celebrations', e)
    });

    // 3. Kudos Feed
    this.kudosService.getFeed().subscribe({
      next: (res) => {
        this.loading = false;
        if (res && res.data) {
          this.kudosFeed = res.data;
        }
      },
      error: (e) => {
        this.loading = false;
        console.error('Failed to load kudos feed', e);
      }
    });
  }

  openPublishModal(): void {
    this.newPost = {
      title: '',
      content: '',
      category: 'GENERAL',
      priority: 'NORMAL',
      targetDepartment: 'ALL',
      pinned: false
    };
    this.publishModal = true;
  }

  closePublishModal(): void {
    this.publishModal = false;
  }

  publishPost(): void {
    if (!this.newPost.title || !this.newPost.content) {
      this.toast.warning('Please provide both a title and broadcast content', 'Fields Required');
      return;
    }

    this.analyticsService.createAnnouncement(this.newPost).subscribe({
      next: (res) => {
        this.publishModal = false;
        this.toast.success('Announcement broadcast published to company wall!', 'Published');
        this.loadWallData();
      },
      error: (err) => {
        console.error('Failed to publish', err);
        this.toast.error('Failed to publish announcement', 'Publish Error');
      }
    });
  }

  likeKudo(item: KudoFeedItem): void {
    this.kudosService.likeKudo(item.id).subscribe({
      next: () => {
        item.likesCount = (item.likesCount || 0) + 1;
        this.toast.success(`Applauded ${item.receiverName}'s recognition!`, '👏 Applauded');
      },
      error: (err) => console.error('Failed to like kudo', err)
    });
  }

  openWish(item: CelebrationItem): void {
    const isToday = item.daysUntil == 0 || item.isToday || (item.dateDisplay && item.dateDisplay.includes('Today'));
    if (!isToday) {
      this.toast.info(`Celebration is on ${item.dateDisplay}. You can wish on that day!`, 'Upcoming');
      return;
    }
    this.selectedCelebration = item;
    this.wishMessage = item.celebrationType === 'BIRTHDAY'
      ? `Happy Birthday ${item.employeeName}! Wishing you a wonderful year ahead filled with joy and success! 🎂🎉`
      : `Congratulations on your work anniversary ${item.employeeName}! Proud to work alongside you! 🚀🎊`;
    this.wishModal = true;
  }

  closeWish(): void {
    this.wishModal = false;
    this.selectedCelebration = null;
  }

  sendWish(): void {
    if (!this.selectedCelebration || !this.wishMessage) return;
    this.sendingWish = true;
    const payload: WishPayload = {
      targetUserId: this.selectedCelebration.employeeId,
      wishType: this.selectedCelebration.celebrationType,
      message: this.wishMessage
    };

    this.celebrationService.sendWish(payload).subscribe({
      next: () => {
        this.sendingWish = false;
        this.wishModal = false;
        this.toast.success(`Your celebratory wishes have been sent to ${this.selectedCelebration?.employeeName}! 🎊`, 'Wishes Sent!');
        this.selectedCelebration = null;
      },
      error: (err) => {
        this.sendingWish = false;
        this.toast.error('Could not send wishes. Please try again.', 'Error');
      }
    });
  }
}
