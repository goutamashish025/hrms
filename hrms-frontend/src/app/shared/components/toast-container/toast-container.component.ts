import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ToastService, ToastItem } from '../../../core/services/toast.service';
import { Observable } from 'rxjs';

@Component({
  selector: 'app-toast-container',
  standalone: true,
  imports: [CommonModule],
  template: `
    <div class="toast-portal-container" *ngIf="(toasts$ | async) as toasts">
      <div
        *ngFor="let toast of toasts; trackBy: trackById"
        class="custom-toast-pill d-flex align-items-start gap-3 shadow-lg"
        [ngClass]="'toast-' + toast.type"
      >
        <div class="toast-icon-wrap flex-shrink-0">
          <i *ngIf="toast.type === 'success'" class="fas fa-check-circle"></i>
          <i *ngIf="toast.type === 'error'" class="fas fa-circle-exclamation"></i>
          <i *ngIf="toast.type === 'warning'" class="fas fa-triangle-exclamation"></i>
          <i *ngIf="toast.type === 'info'" class="fas fa-circle-info"></i>
        </div>

        <div class="toast-content flex-grow-1">
          <div class="toast-header-row d-flex justify-content-between align-items-center">
            <h6 class="toast-title mb-0">{{ toast.title }}</h6>
            <button type="button" class="btn-close-toast" (click)="dismiss(toast.id)">
              <i class="fas fa-times"></i>
            </button>
          </div>
          <p class="toast-message mb-0">{{ toast.message }}</p>
        </div>

        <div class="toast-progress-bar" [style.animationDuration.ms]="toast.duration"></div>
      </div>
    </div>
  `,
  styles: [`
    .toast-portal-container {
      position: fixed;
      top: 24px;
      right: 24px;
      z-index: 1099;
      display: flex;
      flex-direction: column;
      gap: 12px;
      max-width: 420px;
      width: calc(100vw - 48px);
      pointer-events: none;
    }

    .custom-toast-pill {
      pointer-events: auto;
      position: relative;
      background: rgba(15, 23, 42, 0.95);
      backdrop-filter: blur(12px);
      -webkit-backdrop-filter: blur(12px);
      border-radius: 12px;
      padding: 14px 16px;
      color: #ffffff;
      border: 1px solid rgba(255, 255, 255, 0.1);
      box-shadow: 0 20px 25px -5px rgba(0, 0, 0, 0.3), 0 8px 10px -6px rgba(0, 0, 0, 0.2);
      animation: slideInRight 0.3s cubic-bezier(0.16, 1, 0.3, 1) forwards;
      overflow: hidden;
    }

    @keyframes slideInRight {
      from {
        opacity: 0;
        transform: translateX(60px) scale(0.95);
      }
      to {
        opacity: 1;
        transform: translateX(0) scale(1);
      }
    }

    .toast-icon-wrap {
      font-size: 20px;
      margin-top: 1px;
    }

    .toast-title {
      font-size: 13.5px;
      font-weight: 700;
      letter-spacing: 0.2px;
    }

    .toast-message {
      font-size: 12.5px;
      color: #cbd5e1;
      margin-top: 3px;
      line-height: 1.45;
    }

    .btn-close-toast {
      background: transparent;
      border: none;
      color: #94a3b8;
      font-size: 12px;
      cursor: pointer;
      padding: 0 4px;
      line-height: 1;
      transition: color 0.15s ease;

      &:hover {
        color: #ffffff;
      }
    }

    /* Type Specific Themes */
    .toast-success {
      border-left: 4px solid #10b981;
      .toast-icon-wrap { color: #34d399; }
      .toast-title { color: #6ee7b7; }
      .toast-progress-bar { background: #10b981; }
    }

    .toast-error {
      border-left: 4px solid #ef4444;
      .toast-icon-wrap { color: #f87171; }
      .toast-title { color: #fca5a5; }
      .toast-progress-bar { background: #ef4444; }
    }

    .toast-warning {
      border-left: 4px solid #f59e0b;
      .toast-icon-wrap { color: #fbbf24; }
      .toast-title { color: #fde68a; }
      .toast-progress-bar { background: #f59e0b; }
    }

    .toast-info {
      border-left: 4px solid #3b82f6;
      .toast-icon-wrap { color: #60a5fa; }
      .toast-title { color: #93c5fd; }
      .toast-progress-bar { background: #3b82f6; }
    }

    .toast-progress-bar {
      position: absolute;
      bottom: 0;
      left: 0;
      height: 3px;
      width: 100%;
      opacity: 0.85;
      animation: toastProgress linear forwards;
    }

    @keyframes toastProgress {
      from { width: 100%; }
      to { width: 0%; }
    }
  `]
})
export class ToastContainerComponent {
  private toastService = inject(ToastService);
  toasts$: Observable<ToastItem[]> = this.toastService.getToasts();

  trackById(index: number, item: ToastItem): string {
    return item.id;
  }

  dismiss(id: string): void {
    this.toastService.dismiss(id);
  }
}
