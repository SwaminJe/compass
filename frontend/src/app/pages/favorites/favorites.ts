import { Component, effect, signal } from '@angular/core';
import { Location } from '@angular/common';
import { Router, RouterLink } from '@angular/router';
import { Observable } from 'rxjs';
import { Header } from '../../components/header/header';
import { EntityListCard } from '../../components/entity-list-card/entity-list-card';
import {
  EntityCardService,
  SchoolCardResponse,
  CompanyCardResponse,
} from '../../services/entity-card';
import { FavoriteService } from '../../services/favorite';
import { NodeSelection } from '../../components/flowchart-graph/flowchart-graph';
import { TokenService } from '../../services/token';

type FavoriteTab = 'SCHOOL' | 'COMPANY';

@Component({
  selector: 'app-favorites',
  imports: [Header, EntityListCard, RouterLink],
  templateUrl: './favorites.html',
  styleUrl: './favorites.css',
})
export class Favorites {
  activeTab = signal<FavoriteTab>('SCHOOL');
  cards = signal<Record<string, SchoolCardResponse | CompanyCardResponse | undefined>>({});

  constructor(
    private entityCardService: EntityCardService,
    protected favoriteService: FavoriteService,
    private tokenService: TokenService,
    private location: Location,
    private router: Router,
  ) {
    effect(() => {
      const schoolIds = Array.from(this.favoriteService.favoriteSchoolIds());
      const companyIds = Array.from(this.favoriteService.favoriteCompanyIds());
      schoolIds.forEach((id) => this.ensureCardLoaded('SCHOOL', id));
      companyIds.forEach((id) => this.ensureCardLoaded('COMPANY', id));
    });
  }

  isLoggedIn(): boolean {
    return this.tokenService.loggedIn();
  }

  goBack(): void {
    const state = this.location.getState() as { navigationId?: number } | null;
    if (state?.navigationId && state.navigationId > 1) {
      this.location.back();
    } else {
      this.router.navigate(['/search']);
    }
  }

  setTab(tab: FavoriteTab): void {
    this.activeTab.set(tab);
  }

  get schoolIds(): string[] {
    return Array.from(this.favoriteService.favoriteSchoolIds());
  }

  get companyIds(): string[] {
    return Array.from(this.favoriteService.favoriteCompanyIds());
  }

  get currentIds(): string[] {
    return this.activeTab() === 'SCHOOL' ? this.schoolIds : this.companyIds;
  }

  onToggleFavorite(selection: NodeSelection): void {
    this.favoriteService.toggleFavorite(selection);
  }

  private ensureCardLoaded(type: FavoriteTab, id: string): void {
    if (this.cards()[id]) {
      return;
    }
    this.loadCard(type, id);
  }

  private loadCard(type: FavoriteTab, id: string): void {
    const request$: Observable<SchoolCardResponse | CompanyCardResponse> =
      type === 'COMPANY'
        ? this.entityCardService.getCompanyCard(id)
        : this.entityCardService.getSchoolCard(id);
    request$.subscribe({
      next: (card) => this.cards.update((current) => ({ ...current, [id]: card })),
      error: (err) => console.error('Failed to load favorite card for', id, err),
    });
  }
}
