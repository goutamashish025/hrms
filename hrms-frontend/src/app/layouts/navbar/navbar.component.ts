import { Component, EventEmitter, OnInit, Output, inject } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { CommonModule } from '@angular/common';
import { AuthService } from '../../core/services/auth';
import { TokenStorageService } from '../../core/services/token-storage.service';
import { NotificationService, NotificationItem } from '../../core/services/notification.service';

@Component({
  selector: 'app-navbar',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './navbar.component.html',
  styleUrls: ['./navbar.component.scss']
})
export class NavbarComponent implements OnInit {
  @Output() toggle = new EventEmitter<void>();

  private authService = inject(AuthService);
  private router = inject(Router);
  private tokenStorage = inject(TokenStorageService);
  private notificationService = inject(NotificationService);

  fullName = 'User';
  role = '';
  employeeCode = '';
  email = '';
  initials = 'U';

  // Notifications
  unreadCount = 0;
  notifications: NotificationItem[] = [];
  showNotificationDrawer = false;
  loadingNotifications = false;

  ngOnInit(): void {
    this.role = this.tokenStorage.getItem('role') || '';
    const rawUser = this.tokenStorage.getItem('user');
    if (rawUser) {
      try {
        const u = JSON.parse(rawUser);
        const first = u.firstName || '';
        const last = u.lastName || '';
        this.fullName = (first + ' ' + last).trim() || 'User';
        this.employeeCode = u.employee_code || '';
        this.email = u.email || '';
        this.role = u.role || this.role;

        const fChar = first ? first[0] : '';
        const lChar = last ? last[0] : '';
        this.initials = (fChar + lChar).toUpperCase() || 'U';
      } catch (e) {
        // fallback
      }
    }

    this.loadUnreadCount();
  }

  loadUnreadCount(): void {
    this.notificationService.getUnreadCount().subscribe({
      next: (res) => {
        if (res && res.data) {
          this.unreadCount = res.data.unreadCount || 0;
        }
      },
      error: () => {}
    });
  }

  toggleNotifications(): void {
    this.showNotificationDrawer = !this.showNotificationDrawer;
    if (this.showNotificationDrawer) {
      this.loadNotifications();
    }
  }

  loadNotifications(): void {
    this.loadingNotifications = true;
    this.notificationService.getMyNotifications().subscribe({
      next: (res) => {
        this.loadingNotifications = false;
        this.notifications = res.data || [];
        this.unreadCount = this.notifications.filter(n => !n.read).length;
      },
      error: () => {
        this.loadingNotifications = false;
      }
    });
  }

  markAsRead(item: NotificationItem): void {
    if (!item.read) {
      item.read = true;
      this.unreadCount = Math.max(0, this.unreadCount - 1);
      this.notificationService.markAsRead(item.id).subscribe();
    }
    if (item.linkUrl) {
      this.showNotificationDrawer = false;
      this.router.navigateByUrl(item.linkUrl);
    }
  }

  markAllAsRead(): void {
    this.notifications.forEach(n => n.read = true);
    this.unreadCount = 0;
    this.notificationService.markAllAsRead().subscribe();
  }

  getTypeIcon(type: string): string {
    switch (type) {
      case 'EXPENSE': return 'fas fa-receipt text-warning';
      case 'LMS': return 'fas fa-graduation-cap text-primary';
      case 'LEAVE': return 'fas fa-calendar-check text-success';
      case 'TICKET': return 'fas fa-headset text-info';
      case 'PAYROLL': return 'fas fa-wallet text-success';
      case 'ANNOUNCEMENT': return 'fas fa-bullhorn text-danger';
      default: return 'fas fa-bell text-secondary';
    }
  }

  logout() {
    const maybeObs: any = this.authService.logout();
    if (maybeObs && typeof maybeObs.subscribe === 'function') {
      maybeObs.subscribe({
        next: () => this.clearSession(),
        error: () => this.clearSession()
      });
      return;
    }
    this.clearSession();
  }

  private clearSession() {
    this.tokenStorage.clear();
    this.router.navigate(['/login']);
  }
}
