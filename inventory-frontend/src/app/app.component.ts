import { Component } from '@angular/core';
import { AuthService } from './auth/auth.service';
import { Router } from '@angular/router';

@Component({
  selector: 'app-root',
  template: `
    <nav class="navbar navbar-expand navbar-light bg-light">
      <div class="container">
        <a class="navbar-brand" routerLink="/">Inventory</a>
        <div class="collapse navbar-collapse">
          <ul class="navbar-nav me-auto">
            <li class="nav-item"><a class="nav-link" routerLink="/invoices">Invoices</a></li>
            <li class="nav-item"><a class="nav-link" routerLink="/products">Products</a></li>
            <li class="nav-item"><a class="nav-link" routerLink="/products/import">Import Products</a></li>
            <li class="nav-item"><a class="nav-link" routerLink="/inventory">Inventory</a></li>
          </ul>
          <ul class="navbar-nav ms-auto">
            <li class="nav-item" *ngIf="!(user | async)"><a class="nav-link" routerLink="/login">Login</a></li>
            <li class="nav-item" *ngIf="user | async as u"><span class="navbar-text me-2">{{u}}</span><a class="nav-link" (click)="logout()">Logout</a></li>
          </ul>
        </div>
      </div>
    </nav>
    <app-toast></app-toast>
    <app-loading></app-loading>
    <div class="container py-4">
      <router-outlet></router-outlet>
    </div>
  `
})
export class AppComponent {
  user = this.auth.getUser();
  constructor(private auth: AuthService, private router: Router) {}
  logout() { this.auth.logout(); this.router.navigate(['/login']); }
}
