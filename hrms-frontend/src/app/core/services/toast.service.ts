import { Injectable } from '@angular/core';
import { BehaviorSubject, Observable } from 'rxjs';

export interface ToastItem {
  id: string;
  type: 'success' | 'error' | 'warning' | 'info';
  title?: string;
  message: string;
  duration: number; // in ms
  createdAt: number;
}

@Injectable({
  providedIn: 'root'
})
export class ToastService {
  private toasts$ = new BehaviorSubject<ToastItem[]>([]);

  getToasts(): Observable<ToastItem[]> {
    return this.toasts$.asObservable();
  }

  show(message: string, type: 'success' | 'error' | 'warning' | 'info' = 'info', title?: string, duration: number = 4000): void {
    const id = 'toast_' + Math.random().toString(36).substring(2, 9);
    const newToast: ToastItem = {
      id,
      type,
      title: title || (type === 'success' ? 'Success' : type === 'error' ? 'Notice' : type === 'warning' ? 'Attention' : 'Info'),
      message,
      duration,
      createdAt: Date.now()
    };

    const current = this.toasts$.getValue();
    this.toasts$.next([...current, newToast]);

    if (duration > 0) {
      setTimeout(() => {
        this.dismiss(id);
      }, duration);
    }
  }

  success(message: string, title?: string): void {
    this.show(message, 'success', title || 'Success', 4000);
  }

  error(message: string, title?: string): void {
    this.show(message, 'error', title || 'Action Required', 5000);
  }

  warning(message: string, title?: string): void {
    this.show(message, 'warning', title || 'Attention', 4500);
  }

  info(message: string, title?: string): void {
    this.show(message, 'info', title || 'Information', 4000);
  }

  dismiss(id: string): void {
    const current = this.toasts$.getValue();
    this.toasts$.next(current.filter(t => t.id !== id));
  }

  clearAll(): void {
    this.toasts$.next([]);
  }
}
