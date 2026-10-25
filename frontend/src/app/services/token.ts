import { Injectable, PLATFORM_ID, Inject, signal } from '@angular/core';
import { isPlatformBrowser } from '@angular/common';

@Injectable({
  providedIn: 'root',
})
export class TokenService {
  private tokenState = signal<string | null>(null);
  readonly token = this.tokenState.asReadonly();

  constructor(@Inject(PLATFORM_ID) private platformId: object) {
    if (isPlatformBrowser(this.platformId)) {
      this.tokenState.set(localStorage.getItem('token'));
    }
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

  clear(): void {
    if (isPlatformBrowser(this.platformId)) {
      localStorage.removeItem('token');
      localStorage.removeItem('refreshToken');
      localStorage.removeItem('uid');
      this.tokenState.set(null);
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
}
