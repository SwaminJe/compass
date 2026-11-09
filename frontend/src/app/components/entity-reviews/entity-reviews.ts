import {
  Component,
  EventEmitter,
  Input,
  OnChanges,
  Output,
  SimpleChanges,
  computed,
  signal,
} from '@angular/core';
import { RouterLink } from '@angular/router';
import { Observable } from 'rxjs';
import { NodeSelection } from '../flowchart-graph/flowchart-graph';
import {
  CompanyDetailResponse,
  EntityCardService,
  EntityReviewSummary,
  SchoolDetailResponse,
} from '../../services/entity-card';
import { ReviewCardResponse, ReviewService } from '../../services/review';
import { TokenService } from '../../services/token';
import { EntityAvatar } from '../entity-avatar/entity-avatar';
import { StarDisplay } from '../star-display/star-display';
import { ReviewDetailModal } from '../review-detail-modal/review-detail-modal';

type SortMode = 'recent' | 'best' | 'worst';

const PAGE_SIZE = 10;

// Star row a rating belongs to: 4 to 4.9 is the 4-star row, 5 the 5-star row.
function starBucket(rating: number): number {
  return Math.min(5, Math.max(1, Math.floor(rating)));
}

@Component({
  selector: 'app-entity-reviews',
  imports: [RouterLink, EntityAvatar, StarDisplay, ReviewDetailModal],
  templateUrl: './entity-reviews.html',
})
export class EntityReviews implements OnChanges {
  @Input({ required: true }) selection!: NodeSelection;
  // Bumped by the parent after a review is posted, to reload the list.
  @Input() refreshKey = 0;
  @Output() addReview = new EventEmitter<void>();

  readonly sortOptions: { value: SortMode; label: string }[] = [
    { value: 'recent', label: 'Plus récents' },
    { value: 'best', label: 'Mieux notés' },
    { value: 'worst', label: 'Moins bien notés' },
  ];

  entity = signal<SchoolDetailResponse | CompanyDetailResponse | null>(null);
  entityError = signal(false);

  reviews = signal<ReviewCardResponse[]>([]);
  hasNext = signal(false);
  page = signal(0);
  loading = signal(false);
  error = signal<string | null>(null);

  sort = signal<SortMode>('recent');
  starFilter = signal<number | null>(null);
  openReviewId = signal<string | null>(null);

  // Content previews come from the entity detail, which lists every published review.
  private summaries = computed(() => {
    const map = new Map<string, EntityReviewSummary>();
    this.entity()?.reviews.forEach((review) => map.set(review.id, review));
    return map;
  });

  distribution = computed(() => {
    const counts = [0, 0, 0, 0, 0];
    const reviews = this.entity()?.reviews ?? [];
    reviews.forEach((review) => {
      counts[starBucket(review.ratingGlobal) - 1]++;
    });
    const total = reviews.length || 1;
    return [5, 4, 3, 2, 1].map((star) => ({
      star,
      count: counts[star - 1],
      percent: (counts[star - 1] / total) * 100,
    }));
  });

  visibleReviews = computed(() => {
    const filter = this.starFilter();
    const list = filter
      ? this.reviews().filter((review) => starBucket(review.ratingGlobal) === filter)
      : [...this.reviews()];
    switch (this.sort()) {
      case 'best':
        return list.sort((a, b) => b.ratingGlobal - a.ratingGlobal);
      case 'worst':
        return list.sort((a, b) => a.ratingGlobal - b.ratingGlobal);
      default:
        return list;
    }
  });

  constructor(
    private entityCardService: EntityCardService,
    private reviewService: ReviewService,
    private tokenService: TokenService,
  ) {}

  ngOnChanges(changes: SimpleChanges): void {
    if ((changes['selection'] || changes['refreshKey']) && this.selection) {
      if (changes['selection']) {
        this.entity.set(null);
        this.starFilter.set(null);
        this.sort.set('recent');
        this.openReviewId.set(null);
      }
      this.loadEntity();
      this.loadPage(0);
    }
  }

  get isCompany(): boolean {
    return this.selection.type === 'COMPANY';
  }

  isLoggedIn(): boolean {
    return this.tokenService.loggedIn();
  }

  private loadEntity(): void {
    this.entityError.set(false);
    const request$: Observable<SchoolDetailResponse | CompanyDetailResponse> = this.isCompany
      ? this.entityCardService.getCompanyDetail(this.selection.id)
      : this.entityCardService.getSchoolDetail(this.selection.id);
    request$.subscribe({
      next: (entity) => this.entity.set(entity),
      error: (err) => {
        console.error('Failed to load entity detail:', err);
        this.entityError.set(true);
      },
    });
  }

  loadPage(page: number): void {
    this.loading.set(true);
    this.error.set(null);
    const request$ = this.isCompany
      ? this.reviewService.getCompanyReviews(this.selection.id, page, PAGE_SIZE)
      : this.reviewService.getSchoolReviews(this.selection.id, page, PAGE_SIZE);
    request$.subscribe({
      next: (response) => {
        this.reviews.update((current) =>
          page === 0 ? response.items : [...current, ...response.items],
        );
        this.hasNext.set(response.hasNext);
        this.page.set(page);
        this.loading.set(false);
      },
      error: () => {
        this.loading.set(false);
        this.error.set('Impossible de charger les avis.');
      },
    });
  }

  loadMore(): void {
    this.loadPage(this.page() + 1);
  }

  toggleStarFilter(star: number): void {
    this.starFilter.update((current) => (current === star ? null : star));
  }

  summary(id: string): EntityReviewSummary | undefined {
    return this.summaries().get(id);
  }

  subtitle(id: string): string {
    const summary = this.summary(id);
    if (!summary) return '';
    if (this.isCompany) {
      const contract = summary.type === 'alternance' ? 'Alternance' : summary.type ? 'Stage' : '';
      return [summary.position, contract].filter(Boolean).join(' · ');
    }
    return summary.program ?? '';
  }

  authorName(displayName: string): string {
    if (!displayName || displayName === 'Anonymous') {
      return 'Anonyme';
    }
    const parts = displayName.trim().split(/\s+/);
    return parts.length === 1
      ? parts[0]
      : `${parts[0]} ${parts[parts.length - 1].charAt(0).toUpperCase()}.`;
  }

  isAnonymous(displayName: string): boolean {
    return !displayName || displayName === 'Anonymous';
  }
}
