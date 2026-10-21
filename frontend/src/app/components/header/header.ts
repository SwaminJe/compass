import {
  Component,
  signal,
  OnInit,
  OnDestroy,
  PLATFORM_ID,
  Inject,
  Input,
  Output,
  EventEmitter,
} from '@angular/core';
import { Router, NavigationEnd } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { isPlatformBrowser } from '@angular/common';
import { Subscription } from 'rxjs';
import { TokenService } from '../../services/token';

@Component({
  selector: 'app-header',
  standalone: true,
  imports: [FormsModule],
  templateUrl: './header.html',
  styleUrl: './header.css',
})
export class Header implements OnInit, OnDestroy {
  @Input() showSearch = false;
  @Output() searchTextChange = new EventEmitter<string>();
  @Input() set query(value: string | null | undefined) {
    this.searchQuery = value ?? '';
  }
  searchQuery = '';
  isLoggedIn = signal(false);
  isOnAuthPage = signal(false);
  private routerSub!: Subscription;

  constructor(
    private tokenService: TokenService,
    private router: Router,
    @Inject(PLATFORM_ID) private platformId: object,
  ) {}

  ngOnInit(): void {
    if (isPlatformBrowser(this.platformId)) {
      this.isLoggedIn.set(this.tokenService.isLoggedIn());
    }

    this.isOnAuthPage.set(this.router.url.startsWith('/auth'));

    this.routerSub = this.router.events.subscribe((event) => {
      if (event instanceof NavigationEnd) {
        this.isOnAuthPage.set(event.urlAfterRedirects.startsWith('/auth'));
        this.isLoggedIn.set(this.tokenService.isLoggedIn());
      }
    });
  }

  ngOnDestroy(): void {
    this.routerSub?.unsubscribe();
  }

  onLogout(): void {
    this.tokenService.clear();
    this.isLoggedIn.set(false);
    this.router.navigate(['/auth']);
  }

  onSignup(): void {
    this.router.navigate(['/auth'], { queryParams: { tab: 'signup' } });
  }

  onLogin(): void {
    this.router.navigate(['/auth']);
  }

  onHome(): void {
    this.router.navigate(['/']);
  }

  onFavorites(): void {
    this.router.navigate(['/favorites']);
  }

  onProfile(): void {
    const uid = this.tokenService.getUid();
    if (uid) {
      this.router.navigate(['/profile', uid]);
    }
  }

  onSearchQueryChange(): void {
    this.searchTextChange.emit(this.searchQuery);
  }
}
