import { Component, OnInit } from '@angular/core';
import { ToastService, Toast } from './toast.service';

@Component({
  selector: 'app-toast',
  template: `
    <div class="toast-container position-fixed top-0 end-0 p-3" style="z-index: 1200">
      <div *ngFor="let t of toasts" class="toast show mb-2" role="alert" aria-live="assertive" aria-atomic="true">
        <div class="toast-header" [ngClass]="{'bg-success text-white': t.type==='success', 'bg-danger text-white': t.type==='danger', 'bg-warning text-dark': t.type==='warning'}">
          <strong class="me-auto">{{t.type | uppercase}}</strong>
          <button type="button" class="btn-close" aria-label="Close" (click)="dismiss(t.id)"></button>
        </div>
        <div class="toast-body">{{t.message}}</div>
      </div>
    </div>
  `
})
export class ToastComponent implements OnInit {
  toasts: Toast[] = [];
  constructor(private svc: ToastService) {}
  ngOnInit() { this.svc.toasts$.subscribe(t => this.toasts = t); }
  dismiss(id: number) { this.svc.dismiss(id); }
}
