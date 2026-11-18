import { Injectable, PLATFORM_ID, Inject, computed, signal } from '@angular/core';
import { isPlatformBrowser } from '@angular/common';

export interface SessionTokens {
  token: string;
  refreshToken: string;
  uid: string;
  role: string;
}

@Injectable({
  providedIn: 'root',
})
export class TokenService {
  private tokenState = signal<string | null>(null);
  readonly token = this.tokenState.asReadonly();
  // Stays equal across token refreshes, so effects only rerun on login / logout.
  readonly loggedIn = computed(() => !!this.tokenState());
  private roleState = signal<string | null>(null);
  readonly admin = computed(() => this.roleState() === 'admin');

  constructor(@Inject(PLATFORM_ID) private platformId: object) {
    if (isPlatformBrowser(this.platformId)) {
      this.tokenState.set(localStorage.getItem('token'));
      this.roleState.set(localStorage.getItem('role'));
    }
  }

  setSession(session: SessionTokens): void {
    this.setToken(session.token);
    this.setRefreshToken(session.refreshToken);
    this.setUid(session.uid);
    this.setRole(session.role);
  }

  setToken(token: string): void {
    if (isPlatformBrowser(this.platformId)) {
      localStorage.setItem('token', token);
      this.tokenState.set(token);
    }
  }

  getToken(): string | null {
    if (isPlatformBrowser(this.platformId)) {
      return localStorage.getItem('token');
    }
    return null;
  }

  setRefreshToken(token: string): void {
    if (isPlatformBrowser(this.platformId)) {
      localStorage.setItem('refreshToken', token);
    }
  }

  getRefreshToken(): string | null {
    if (isPlatformBrowser(this.platformId)) {
      return localStorage.getItem('refreshToken');
    }
    return null;
  }

  // True when the stored token expires within `marginSeconds` (Firebase tokens
  // last one hour). A token that cannot be decoded counts as expiring.
  isTokenExpiring(marginSeconds = 60): boolean {
    const token = this.getToken();
    if (!token) {
      return false;
    }
    const exp = this.readExpiry(token);
    return exp === null || exp * 1000 - Date.now() < marginSeconds * 1000;
  }

  private readExpiry(token: string): number | null {
    try {
      const payload = token.split('.')[1];
      const json = atob(payload.replace(/-/g, '+').replace(/_/g, '/'));
      const exp = JSON.parse(json).exp;
      return typeof exp === 'number' ? exp : null;
    } catch {
      return null;
    }
  }

  clear(): void {
    if (isPlatformBrowser(this.platformId)) {
      localStorage.removeItem('token');
      localStorage.removeItem('refreshToken');
      localStorage.removeItem('uid');
      localStorage.removeItem('role');
      this.tokenState.set(null);
      this.roleState.set(null);
    }
  }

  isLoggedIn(): boolean {
    return !!this.getToken();
  }

  setUid(uid: string): void {
    if (isPlatformBrowser(this.platformId)) {
      localStorage.setItem('uid', uid);
    }
  }

  getUid(): string | null {
    if (isPlatformBrowser(this.platformId)) {
      return localStorage.getItem('uid');
    }
    return null;
  }

  setRole(role: string): void {
    if (isPlatformBrowser(this.platformId)) {
      localStorage.setItem('role', role);
      this.roleState.set(role);
    }
  }

  getRole(): string | null {
    if (isPlatformBrowser(this.platformId)) {
      return localStorage.getItem('role');
    }
    return null;
  }

  isAdmin(): boolean {
    return this.admin();
  }
}
