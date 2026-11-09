import { Injectable, PLATFORM_ID, Inject, effect, signal } from '@angular/core';
import { environment } from '../../environments/environment';
import { isPlatformBrowser } from '@angular/common';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { catchError, forkJoin, of } from 'rxjs';
import { NodeSelection } from '../components/flowchart-graph/flowchart-graph';
import { TokenService } from './token';

const GUEST_FAVORITES_KEY = 'guestFavorites';

interface GuestFavorites {
  schools: string[];
  companies: string[];
}

interface LikeResponseDto {
  id: string;
  userId: string;
  type: 'school' | 'company';
  targetId: string;
  createdAt: string;
}

@Injectable({
  providedIn: 'root',
})
export class FavoriteService {
  private baseUrl = environment.api.core;

  private schoolIds = signal<Set<string>>(new Set());
  private companyIds = signal<Set<string>>(new Set());

  constructor(
    @Inject(PLATFORM_ID) private platformId: object,
    private http: HttpClient,
    private tokenService: TokenService,
  ) {
    effect(() => {
      if (!isPlatformBrowser(this.platformId)) {
        return;
      }
      if (this.tokenService.loggedIn()) {
        this.mergeGuestFavorites();
      } else {
        const guest = this.readGuestFavorites();
        this.schoolIds.set(new Set(guest.schools));
        this.companyIds.set(new Set(guest.companies));
      }
    });
  }

  favoriteSchoolIds() {
    return this.schoolIds();
  }

  favoriteCompanyIds() {
    return this.companyIds();
  }

  isFavorite(selection: NodeSelection): boolean {
    return selection.type === 'COMPANY'
      ? this.companyIds().has(selection.id)
      : this.schoolIds().has(selection.id);
  }

  toggleFavorite(selection: NodeSelection): void {
    const wasFavorite = this.isFavorite(selection);
    this.setLocal(selection, !wasFavorite);

    if (!this.tokenService.isLoggedIn()) {
      this.writeGuestFavorites();
      return;
    }

    const request$ = wasFavorite ? this.remove(selection) : this.add(selection);
    request$.subscribe({
      error: (err) => {
        console.error('Failed to toggle favorite', err);
        this.setLocal(selection, wasFavorite);
      },
    });
  }

  private mergeGuestFavorites(): void {
    const guest = this.readGuestFavorites();
    const requests = [
      ...guest.schools.map((id) => this.add({ type: 'SCHOOL', id })),
      ...guest.companies.map((id) => this.add({ type: 'COMPANY', id })),
    ].map((request$) => request$.pipe(catchError(() => of(null))));

    if (!requests.length) {
      this.loadFavorites();
      return;
    }
    forkJoin(requests).subscribe(() => {
      this.clearGuestFavorites();
      this.loadFavorites();
    });
  }

  private readGuestFavorites(): GuestFavorites {
    try {
      const raw = localStorage.getItem(GUEST_FAVORITES_KEY);
      const parsed = raw ? (JSON.parse(raw) as Partial<GuestFavorites>) : {};
      return {
        schools: Array.isArray(parsed.schools) ? parsed.schools : [],
        companies: Array.isArray(parsed.companies) ? parsed.companies : [],
      };
    } catch {
      return { schools: [], companies: [] };
    }
  }

  private writeGuestFavorites(): void {
    try {
      localStorage.setItem(
        GUEST_FAVORITES_KEY,
        JSON.stringify({
          schools: Array.from(this.schoolIds()),
          companies: Array.from(this.companyIds()),
        }),
      );
    } catch {
      return;
    }
  }

  private clearGuestFavorites(): void {
    try {
      localStorage.removeItem(GUEST_FAVORITES_KEY);
    } catch {
      return;
    }
  }

  private loadFavorites(): void {
    this.http
      .get<LikeResponseDto[]>(`${this.baseUrl}/likes`, { headers: this.authHeaders() })
      .subscribe({
        next: (likes) => {
          const schools = new Set<string>();
          const companies = new Set<string>();
          likes.forEach((like) => {
            if (like.type === 'school') {
              schools.add(like.targetId);
            } else if (like.type === 'company') {
              companies.add(like.targetId);
            }
          });
          this.schoolIds.set(schools);
          this.companyIds.set(companies);
        },
        error: (err) => console.error('Failed to load favorites', err),
      });
  }

  private add(selection: NodeSelection) {
    const body =
      selection.type === 'COMPANY' ? { companyId: selection.id } : { schoolId: selection.id };
    return this.http.post(`${this.baseUrl}/likes`, body, { headers: this.authHeaders() });
  }

  private remove(selection: NodeSelection) {
    const path = selection.type === 'COMPANY' ? 'company' : 'school';
    return this.http.delete(`${this.baseUrl}/likes/${path}/${selection.id}`, {
      headers: this.authHeaders(),
    });
  }

  private setLocal(selection: NodeSelection, favorite: boolean): void {
    if (selection.type === 'COMPANY') {
      this.companyIds.update((current) => this.applied(current, selection.id, favorite));
    } else {
      this.schoolIds.update((current) => this.applied(current, selection.id, favorite));
    }
  }

  private applied(current: Set<string>, id: string, favorite: boolean): Set<string> {
    if (favorite) {
      return new Set([id, ...current]);
    }
    const next = new Set(current);
    next.delete(id);
    return next;
  }

  private authHeaders(): HttpHeaders {
    const token = this.tokenService.getToken();
    return token ? new HttpHeaders({ Authorization: `Bearer ${token}` }) : new HttpHeaders();
  }
}
