import { Observable, Subscription } from 'rxjs';
import { EMPTY_FILTERS } from '../../utils/search-url';
import { Component, EventEmitter, Input, OnInit, Output, ViewChild, computed, signal } from '@angular/core';
import { GraphEntityService } from '../../services/graph-entity';
import {
  EntityCardService,
  SchoolCardResponse,
  CompanyCardResponse,
} from '../../services/entity-card';
import { EntitySearchService, SearchRequest } from '../../services/entity-search';
import { FilterDrawer, EntityFilters } from '../filter-drawer/filter-drawer';
import { NodeSelection } from '../flowchart-graph/flowchart-graph';
import { EntityListCard } from '../entity-list-card/entity-list-card';
import { FavoriteService } from '../../services/favorite';

const PAGE_SIZE = 10;

interface ListItem {
  type: NodeSelection['type'];
  id: string;
}

@Component({
  selector: 'app-entity-list',
  imports: [EntityListCard, FilterDrawer],
  templateUrl: './entity-list.html',
  styleUrl: './entity-list.css',
})
export class EntityList implements OnInit {
  @Output() cardSelected = new EventEmitter<NodeSelection>();
  @Output() addReview = new EventEmitter<NodeSelection>();
  @Output() resetSearch = new EventEmitter<void>();
  @ViewChild(FilterDrawer) private drawer?: FilterDrawer;

  private _searchQuery = '';
  @Input()
  set searchQuery(value: string) {
    this._searchQuery = value ?? '';
    this.currentPage.set(1);
    this.runSearch();
  }
  get searchQuery(): string {
    return this._searchQuery;
  }

  onResetSearch(): void {
    this.drawer?.resetFilters();
    this.resetSearch.emit();
  }

  readonly pageSize = PAGE_SIZE;
  currentPage = signal(1);
  totalCount = signal(0);
  totalPages = computed(() => Math.max(1, Math.ceil(this.totalCount() / this.pageSize)));
  pageNumbers = computed(() => Array.from({ length: this.totalPages() }, (_, i) => i + 1));

  pagedItems = signal<ListItem[]>([]);
  cards = signal<Record<string, SchoolCardResponse | CompanyCardResponse | undefined>>({});

  domainOptionsSet = signal<Set<string>>(new Set());
  cityOptionsSet = signal<Set<string>>(new Set());
  domainOptions = computed(() => Array.from(this.domainOptionsSet()).sort());
  cityOptions = computed(() => Array.from(this.cityOptionsSet()).sort());

  private _filters: EntityFilters = EMPTY_FILTERS;
  @Input()
  set filters(value: EntityFilters) {
    this._filters = value ?? EMPTY_FILTERS;
    this.currentPage.set(1);
    this.runSearch();
  }
  get filters(): EntityFilters {
    return this._filters;
  }
  @Output() filtersChange = new EventEmitter<EntityFilters>();

  private lastRequestKey: string | null = null;
  private searchSub?: Subscription;

  constructor(
    private graphEntityService: GraphEntityService,
    private entityCardService: EntityCardService,
    private entitySearchService: EntitySearchService,
    protected favoriteService: FavoriteService,
  ) {}

  ngOnInit(): void {
    this.loadFacets();
    this.runSearch();
  }

  onFiltersChange(filters: EntityFilters): void {
    this.filtersChange.emit(filters);
  }

  goToPage(page: number): void {
    const clamped = Math.min(Math.max(1, page), this.totalPages());
    if (clamped === this.currentPage()) {
      return;
    }
    this.currentPage.set(clamped);
    this.runSearch();
  }

  private runSearch(): void {
    const f = this.filters;
    const type = f.types.length === 1 ? f.types[0].toUpperCase() : undefined;
    const ratings = Object.entries(f.ratings)
      .filter(([, r]) => r.min > 1 || r.max < 5)
      .map(([field, r]) => ({ field, matchType: 'range' as const, value: r.min, max: r.max }));

    const request: SearchRequest = {
      name: this.searchQuery.trim() || undefined,
      cities: f.cities.length ? f.cities : undefined,
      tags: f.domains.length ? f.domains : undefined,
      type,
      ratings,
    };

    const key = JSON.stringify([request, this.currentPage()]);
    if (key === this.lastRequestKey) {
      return;
    }
    this.lastRequestKey = key;

    this.searchSub?.unsubscribe();
    this.searchSub = this.entitySearchService
      .search(request, this.currentPage() - 1, this.pageSize)
      .subscribe((response) => {
        this.totalCount.set(response.totalCount);
        const items: ListItem[] = response.items.map((it) => ({
          type: it.type.toUpperCase() === 'COMPANY' ? 'COMPANY' : 'SCHOOL',
          id: it.id,
        }));
        this.pagedItems.set(items);
        items.forEach((item) => this.loadCard(item));
      });
  }

  private loadCard(item: ListItem): void {
    const request$: Observable<SchoolCardResponse | CompanyCardResponse> =
      item.type === 'COMPANY'
        ? this.entityCardService.getCompanyCard(item.id)
        : this.entityCardService.getSchoolCard(item.id);
    request$.subscribe({
      next: (card) => this.cards.update((current) => ({ ...current, [item.id]: card })),
      error: (err) => console.error('Failed to load card for', item.id, err),
    });
  }

  private loadFacets(): void {
    this.graphEntityService.getAllSchools().subscribe((schools) => {
      schools.forEach((school) => {
        this.entityCardService.getSchoolCard(school.id).subscribe((card) => {
          this.domainOptionsSet.update((set) => {
            const next = new Set(set);
            card.domains.forEach((d) => next.add(d));
            return next;
          });
          this.cityOptionsSet.update((set) => new Set(set).add(card.city));
        });
      });
    });

    this.graphEntityService.getAllCompanies().subscribe((companies) => {
      companies.forEach((company) => {
        this.entityCardService.getCompanyCard(company.id).subscribe((card) => {
          this.domainOptionsSet.update((set) => new Set(set).add(card.sector));
          this.cityOptionsSet.update((set) => new Set(set).add(card.city));
        });
      });
    });
  }

  onCardSelect(selection: NodeSelection): void {
    this.cardSelected.emit(selection);
  }

  onAddReview(selection: NodeSelection): void {
    this.addReview.emit(selection);
  }

  onToggleFavorite(selection: NodeSelection): void {
    this.favoriteService.toggleFavorite(selection);
  }
}
