import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import {
  KudosService,
  KudoFeedItem,
  RewardItem,
  LeaderboardUser,
  KudosWalletSummary,
  SendKudosRequest
} from '../../../core/services/kudos.service';
import { EmployeeService, EmployeeItem } from '../../../core/services/employee.service';
import { TokenStorageService } from '../../../core/services/token-storage.service';

@Component({
  selector: 'app-kudos-rewards',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './kudos-rewards.html',
  styleUrls: ['./kudos-rewards.scss']
})
export class KudosRewardsComponent implements OnInit {
  private kudosService = inject(KudosService);
  private employeeService = inject(EmployeeService);
  private tokenStorage = inject(TokenStorageService);

  activeTab: 'feed' | 'store' | 'leaderboard' = 'feed';

  feed: KudoFeedItem[] = [];
  rewards: RewardItem[] = [];
  leaderboard: LeaderboardUser[] = [];
  wallet: KudosWalletSummary | null = null;
  employees: EmployeeItem[] = [];

  loading = false;
  submitting = false;
  redeeming = false;
  successMessage = '';
  errorMessage = '';
  redeemedVoucherInfo: { itemName: string; voucherCode: string } | null = null;
  copiedVoucher = false;

  quickTemplates = [
    'Huge shoutout for staying late and unblocking our production deployment!',
    'Incredible problem-solving on the client escalation today. You made it look effortless!',
    'Thank you for being such an awesome mentor and guiding me through the codebase!',
    'Phenomenal presentation during our sprint review. The team loved the clarity!'
  ];

  // Send Kudos modal form
  showSendModal = false;
  sendForm: SendKudosRequest = {
    receiverId: 0,
    badge: 'TEAM_PLAYER',
    message: '',
    points: 50
  };

  badgeOptions = [
    { id: 'TEAM_PLAYER', label: 'Team Player', icon: 'fas fa-users', desc: 'Outstanding collaboration & team support' },
    { id: 'INNOVATION_HERO', label: 'Innovation Hero', icon: 'fas fa-rocket', desc: 'Creative breakthrough & fresh solutions' },
    { id: 'PROBLEM_SOLVER', label: 'Problem Solver', icon: 'fas fa-lightbulb', desc: 'Resolved critical blocker or complex issue' },
    { id: 'ROCKSTAR', label: 'Rockstar', icon: 'fas fa-star', desc: 'Went above and beyond expectations' },
    { id: 'CUSTOMER_CHAMPION', label: 'Customer Champion', icon: 'fas fa-heart', desc: 'Exceptional client or stakeholder delight' },
    { id: 'MENTOR_OF_THE_MONTH', label: 'Mentor & Guide', icon: 'fas fa-graduation-cap', desc: 'Empowering teammates with knowledge' }
  ];

  ngOnInit(): void {
    this.loadAll();
  }

  loadAll(): void {
    this.loading = true;
    this.loadWallet();
    this.loadFeed();
    this.loadRewards();
    this.loadLeaderboard();
    this.loadEmployees();
  }

  loadWallet(): void {
    this.kudosService.getWallet().subscribe({
      next: (res) => {
        if (res && res.data) {
          this.wallet = res.data;
        }
      },
      error: () => {}
    });
  }

  loadFeed(): void {
    this.kudosService.getFeed().subscribe({
      next: (res) => {
        this.loading = false;
        this.feed = res.data || [];
      },
      error: (err) => {
        this.loading = false;
        console.error(err);
      }
    });
  }

  loadRewards(): void {
    this.kudosService.getRewards().subscribe({
      next: (res) => {
        this.rewards = res.data || [];
      },
      error: () => {}
    });
  }

  loadLeaderboard(): void {
    this.kudosService.getLeaderboard().subscribe({
      next: (res) => {
        this.leaderboard = res.data || [];
      },
      error: () => {}
    });
  }

  loadEmployees(): void {
    this.employeeService.getDirectory({ page: 0, size: 100, active: true }).subscribe({
      next: (res) => {
        if (res && res.data && res.data.content) {
          this.employees = res.data.content;
          if (this.employees.length > 0 && !this.sendForm.receiverId) {
            this.sendForm.receiverId = this.employees[0].id;
          }
        }
      },
      error: () => {}
    });
  }

  likeKudo(item: KudoFeedItem): void {
    this.kudosService.likeKudo(item.id).subscribe({
      next: (res) => {
        if (res && res.data) {
          item.likesCount = res.data.likesCount;
        } else {
          item.likesCount++;
        }
      },
      error: (err) => {
        console.error(err);
      }
    });
  }

  openSendModal(): void {
    this.successMessage = '';
    this.errorMessage = '';
    this.showSendModal = true;
  }

  closeSendModal(): void {
    this.showSendModal = false;
  }

  submitSendKudos(): void {
    if (!this.sendForm.receiverId) {
      this.errorMessage = 'Please select a team member to recognize';
      return;
    }
    if (!this.sendForm.message || this.sendForm.message.trim().length < 5) {
      this.errorMessage = 'Please write a thoughtful recognition note (at least 5 characters)';
      return;
    }

    this.submitting = true;
    this.errorMessage = '';
    this.kudosService.sendKudos(this.sendForm).subscribe({
      next: (res) => {
        this.submitting = false;
        this.showSendModal = false;
        this.successMessage = '🎉 Kudos published to the company wall successfully!';
        this.sendForm.message = '';
        this.loadFeed();
        this.loadWallet();
        this.loadLeaderboard();
        setTimeout(() => this.successMessage = '', 6000);
      },
      error: (err) => {
        this.submitting = false;
        this.errorMessage = err.error?.message || 'Failed to send kudos. Please try again.';
      }
    });
  }

  redeemReward(item: RewardItem): void {
    if (!this.wallet || this.wallet.balancePoints < item.costPoints) {
      this.errorMessage = `Insufficient coin balance! You need ${item.costPoints} pts, but have ${this.wallet?.balancePoints || 0} pts.`;
      setTimeout(() => this.errorMessage = '', 5000);
      return;
    }

    if (item.stockQuantity <= 0) {
      this.errorMessage = 'This item is currently out of stock!';
      setTimeout(() => this.errorMessage = '', 5000);
      return;
    }

    this.redeeming = true;
    this.errorMessage = '';
    this.kudosService.redeemItem(item.id).subscribe({
      next: (res) => {
        this.redeeming = false;
        const redemption = res.data;
        this.redeemedVoucherInfo = {
          itemName: redemption.rewardName || item.name,
          voucherCode: redemption.voucherCode
        };
        this.loadWallet();
        this.loadRewards();
      },
      error: (err) => {
        this.redeeming = false;
        this.errorMessage = err.error?.message || 'Failed to redeem reward.';
      }
    });
  }

  closeVoucherModal(): void {
    this.redeemedVoucherInfo = null;
    this.copiedVoucher = false;
  }

  copyVoucherCode(code: string): void {
    if (navigator.clipboard) {
      navigator.clipboard.writeText(code).then(() => {
        this.copiedVoucher = true;
        setTimeout(() => this.copiedVoucher = false, 3000);
      });
    }
  }

  selectTemplate(msg: string): void {
    this.sendForm.message = msg;
  }

  getBadgeIcon(badge: string): string {
    switch (badge) {
      case 'INNOVATION_HERO': return 'fas fa-rocket text-primary';
      case 'PROBLEM_SOLVER': return 'fas fa-lightbulb text-warning';
      case 'ROCKSTAR': return 'fas fa-star text-warning';
      case 'CUSTOMER_CHAMPION': return 'fas fa-heart text-danger';
      case 'MENTOR_OF_THE_MONTH': return 'fas fa-graduation-cap text-info';
      default: return 'fas fa-users text-success';
    }
  }

  getBadgeDisplay(badge: string): string {
    return (badge || '').replace(/_/g, ' ');
  }
}
