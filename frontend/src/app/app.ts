import { Component, Inject, OnInit, PLATFORM_ID, signal } from '@angular/core';
import { isPlatformBrowser } from '@angular/common';
import { RouterOutlet } from '@angular/router';
import { SessionService } from './services/session';
import { Auth } from './services/auth';
import { TokenService } from './services/token';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet],
  templateUrl: './app.html',
  styleUrl: './app.css',
})
export class App implements OnInit {
  protected readonly title = signal('frontend');

  constructor(
    @Inject(PLATFORM_ID) private platformId: object,
    private tokenService: TokenService,
    private session: SessionService,
    private auth: Auth,
  ) {}

  // A visitor coming back after the token expired gets a fresh one right away,
  // or is logged out if the refresh token is no longer valid.
  ngOnInit(): void {
    if (!isPlatformBrowser(this.platformId)) {
      return;
    }
    if (this.tokenService.isTokenExpiring() && this.tokenService.getRefreshToken()) {
      this.session.refresh().subscribe({ error: () => undefined });
    } else if (this.tokenService.getToken()) {
      this.auth.me().subscribe({
        next: (user) => this.tokenService.setRole(user.role),
        error: () => undefined,
      });
    }
  }
}
