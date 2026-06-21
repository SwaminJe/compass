import {
  Component,
  signal,
  OnInit,
  OnDestroy,
  PLATFORM_ID,
  Inject,
  Output,
  EventEmitter,
} from '@angular/core';
import { Router, NavigationEnd } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { isPlatformBrowser } from '@angular/common';
import { Subscription } from 'rxjs';
import { TokenService } from '../../services/token';
import { SearchService, SearchType, SearchResponse } from '../../services/search';

@Component({
  selector: 'app-header',
  standalone: true,
  imports: [FormsModule],
  templateUrl: './header.html',
  styleUrl: './header.css',
})
export class Header implements OnInit, OnDestroy {
  @Output() searchQueryChange = new EventEmitter<SearchResponse[]>();
  @Output() searchFocused = new EventEmitter<void>();
  @Output() searchSubmit = new EventEmitter<void>();
  searchQuery = '';
  isLoggedIn = signal(false);
  isOnAuthPage = signal(false);
  private routerSub!: Subscription;

  constructor(
    private tokenService: TokenService,
    private router: Router,
    private searchService: SearchService,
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

  clearSearch(): void {
    this.searchQuery = '';
  }

  ngOnDestroy(): void {
    this.routerSub?.unsubscribe();
  }

  onLogout(): void {
    this.tokenService.clear();
    this.isLoggedIn.set(false);
    this.router.navigate(['/auth']);
  }

  onLogin(): void {
    this.router.navigate(['/auth']);
  }

  onHome(): void {
    this.router.navigate(['/']);
  }

  onProfile(): void {
    const uid = this.tokenService.getUid();
    if (uid) {
      this.router.navigate(['/profile', uid]);
    }
  }

  onSearchInputFocus(): void {
    this.searchFocused.emit();
  }

  onSearchSubmit(): void {
    this.searchSubmit.emit();
  }

  onSearchQueryChange(): void {
    if (this.searchQuery.trim()) {
      this.searchService.search(this.searchQuery, SearchType.ALL).subscribe({
        next: (results) => {
          console.log('Search results:', results);
          this.searchQueryChange.emit(results);
        },
        error: (error) => {
          console.error('Search error:', error);
          this.searchQueryChange.emit([]);
        },
      });
    } else {
      this.searchQueryChange.emit([]);
    }
  }
}
