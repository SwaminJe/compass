import { Injectable, PLATFORM_ID, Inject, signal } from '@angular/core';
import { isPlatformBrowser } from '@angular/common';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { NodeSelection } from '../components/flowchart-graph/flowchart-graph';
import { TokenService } from './token';
import { environment } from '../../environments/environment';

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
  private baseUrl = environment.apiCore;

  private schoolIds = signal<Set<string>>(new Set());
  private companyIds = signal<Set<string>>(new Set());

  constructor(
    @Inject(PLATFORM_ID) private platformId: object,
    private http: HttpClient,
    private tokenService: TokenService,
  ) {
    if (isPlatformBrowser(this.platformId) && this.tokenService.getToken()) {
      this.loadFavorites();
    }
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

    const request$ = wasFavorite ? this.remove(selection) : this.add(selection);
    request$.subscribe({
      error: (err) => {
        console.error('Failed to toggle favorite', err);
        this.setLocal(selection, wasFavorite);
      },
    });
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
