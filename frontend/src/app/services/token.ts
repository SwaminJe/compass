import { Injectable, PLATFORM_ID, Inject } from '@angular/core';
import { isPlatformBrowser } from '@angular/common';

@Injectable({
  providedIn: 'root',
})
export class TokenService {
  constructor(@Inject(PLATFORM_ID) private platformId: object) {}

  setToken(token: string): void {
    if (isPlatformBrowser(this.platformId)) {
      localStorage.setItem('token', token);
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
