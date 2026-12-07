import { Injectable, computed, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';

import { AuthResponse, AuthSession, CurrentUser, LoginRequest, RegisterRequest } from '../models/auth.models';

@Injectable({ providedIn: 'root' })
export class AuthService {

  private readonly http = inject(HttpClient);
  private readonly storageKey = 'courier.session';

  private readonly session = signal<AuthSession | null>(this.loadSession());

  readonly currentUser = computed<CurrentUser | null>(() => this.session()?.user ?? null);
  readonly isLoggedIn = computed(() => this.session() !== null);

  login(request: LoginRequest): Observable<AuthResponse> {
    return this.http.post<AuthResponse>('/api/auth/login', request)
      .pipe(tap(response => this.saveSession(response)));
  }

  register(request: RegisterRequest): Observable<AuthResponse> {
    return this.http.post<AuthResponse>('/api/auth/register', request)
      .pipe(tap(response => this.saveSession(response)));
  }

  logout(): void {
    localStorage.removeItem(this.storageKey);
    this.session.set(null);
  }

  getToken(): string | null {
    const session = this.session();
    if (!session) {
      return null;
    }
    if (Date.now() >= session.expiresAt) {
      this.logout();
      return null;
    }
    return session.token;
  }

  private saveSession(response: AuthResponse): void {
    const session: AuthSession = {
      token: response.accessToken,
      expiresAt: Date.now() + response.expiresIn * 1000,
      user: {
        id: response.userId,
        email: response.email,
        fullName: response.fullName,
        role: response.role
      }
    };
    localStorage.setItem(this.storageKey, JSON.stringify(session));
    this.session.set(session);
  }

  private loadSession(): AuthSession | null {
    try {
      const raw = localStorage.getItem(this.storageKey);
      if (!raw) {
        return null;
      }
      const session = JSON.parse(raw) as AuthSession;
      if (Date.now() >= session.expiresAt) {
        localStorage.removeItem(this.storageKey);
        return null;
      }
      return session;
    } catch {
      return null;
    }
  }
}