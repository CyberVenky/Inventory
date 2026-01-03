import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { BehaviorSubject, Observable } from 'rxjs';
import { tap } from 'rxjs/operators';

const API = '';

interface LoginResp {
  token: string;
  refreshToken?: string;
}

@Injectable({ providedIn: 'root' })
export class AuthService {
  private tokenKey = 'auth_token';
  private user$ = new BehaviorSubject<string | null>(null);

  constructor(private http: HttpClient) {
    const t = localStorage.getItem(this.tokenKey);
    if (t) this.user$.next(this.parseUsername(t));
  }

  login(username: string, password: string): Observable<LoginResp> {
    return this.http.post<LoginResp>(API + '/api/auth/login', { username, password }).pipe(
      tap(r => { if (r.token) { localStorage.setItem(this.tokenKey, r.token); this.user$.next(this.parseUsername(r.token)); } })
    );
  }

  logout() { localStorage.removeItem(this.tokenKey); this.user$.next(null); }

  getToken(): string | null { return localStorage.getItem(this.tokenKey); }

  isLoggedIn(): boolean { return !!this.getToken(); }

  getUser(): Observable<string | null> { return this.user$.asObservable(); }

  private parseUsername(token: string): string | null {
    try {
      const payload = JSON.parse(atob(token.split('.')[1]));
      return payload.sub || payload.username || null;
    } catch { return null; }
  }
}
