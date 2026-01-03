import { Injectable } from '@angular/core';
import { BehaviorSubject } from 'rxjs';

export interface Toast {
  id: number;
  type: 'success' | 'info' | 'warning' | 'danger';
  message: string;
}

@Injectable({ providedIn: 'root' })
export class ToastService {
  private toasts: Toast[] = [];
  private subject = new BehaviorSubject<Toast[]>(this.toasts);
  public toasts$ = this.subject.asObservable();
  private idSeq = 1;

  show(message: string, type: Toast['type'] = 'info', timeout = 5000) {
    const t: Toast = { id: this.idSeq++, type, message };
    this.toasts.unshift(t);
    this.subject.next(this.toasts);
    if (timeout > 0) setTimeout(() => this.dismiss(t.id), timeout);
  }

  dismiss(id: number) {
    this.toasts = this.toasts.filter(t => t.id !== id);
    this.subject.next(this.toasts);
  }
}
