import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from './auth.service';

@Component({
  selector: 'app-login',
  template: `
    <div class="card p-3" style="max-width:400px;margin:auto">
      <h4>Login</h4>
      <form (ngSubmit)="login()">
        <div class="mb-2">
          <input class="form-control" [(ngModel)]="username" name="username" placeholder="Username" required />
        </div>
        <div class="mb-2">
          <input type="password" class="form-control" [(ngModel)]="password" name="password" placeholder="Password" required />
        </div>
        <button class="btn btn-primary" type="submit">Login</button>
      </form>
    </div>
  `
})
export class LoginComponent {
  username = '';
  password = '';
  constructor(private auth: AuthService, private router: Router) {}
  login() {
    this.auth.login(this.username, this.password).subscribe({ next: () => this.router.navigate(['/invoices']), error: (e) => alert('Login failed') });
  }
}
