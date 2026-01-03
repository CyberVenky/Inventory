import { Component, OnInit } from '@angular/core';
import { LoadingService } from './loading.service';

@Component({
  selector: 'app-loading',
  template: `
    <div *ngIf="loading" class="position-fixed top-0 start-0 w-100 h-100 d-flex align-items-center justify-content-center" style="z-index: 1100; background: rgba(255,255,255,0.6)">
      <div class="spinner-border text-primary" role="status"><span class="visually-hidden">Loading...</span></div>
    </div>
  `
})
export class LoadingComponent implements OnInit {
  loading = false;
  constructor(private svc: LoadingService) {}
  ngOnInit(): void { this.svc.isLoading$.subscribe(v => this.loading = v); }
}
