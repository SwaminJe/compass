import { Component, Input, OnChanges, SimpleChanges, signal } from '@angular/core';
import { ReviewService, ReviewCardResponse, ReviewDetailResponse } from '../../services/review';
import { NodeSelection } from '../flowchart-graph/flowchart-graph';

type StarState = 'full' | 'half' | 'empty';

@Component({
  selector: 'app-entity-review-list',
  imports: [],
  templateUrl: './entity-review-list.html',
  styleUrl: './entity-review-list.css',
})
export class EntityReviewList implements OnChanges {
  @Input() entityType!: NodeSelection['type'];
  @Input() entityId!: string;

  private readonly pageSize = 10;

  reviews = signal<ReviewCardResponse[]>([]);
  hasNext = signal(false);
  loading = signal(false);
  page = signal(0);

  expandedId = signal<string | null>(null);
  details = signal<Record<string, ReviewDetailResponse | undefined>>({});
  detailLoading = signal<Record<string, boolean>>({});

  constructor(private reviewService: ReviewService) {}

  ngOnChanges(changes: SimpleChanges): void {
    if ((changes['entityId'] || changes['entityType']) && this.entityId) {
      this.reviews.set([]);
      this.expandedId.set(null);
      this.details.set({});
      this.loadPage(0);
    }
  }

  private loadPage(page: number): void {
    this.loading.set(true);
    const request$ =
      this.entityType === 'COMPANY'
        ? this.reviewService.getCompanyReviews(this.entityId, page, this.pageSize)
        : this.reviewService.getSchoolReviews(this.entityId, page, this.pageSize);
    request$.subscribe({
      next: (response) => {
        this.reviews.update((current) => (page === 0 ? response.items : [...current, ...response.items]));
        this.hasNext.set(response.hasNext);
        this.page.set(page);
        this.loading.set(false);
      },
      error: (err) => {
        console.error('Failed to load reviews:', err);
        this.loading.set(false);
      },
    });
  }

  loadMore(): void {
    this.loadPage(this.page() + 1);
  }

  toggle(review: ReviewCardResponse): void {
    if (this.expandedId() === review.id) {
      this.expandedId.set(null);
      return;
    }
    this.expandedId.set(review.id);
    if (!this.details()[review.id] && !this.detailLoading()[review.id]) {
      this.detailLoading.update((m) => ({ ...m, [review.id]: true }));
      this.reviewService.getReviewDetail(review.id).subscribe({
        next: (detail) => {
          this.details.update((m) => ({ ...m, [review.id]: detail }));
          this.detailLoading.update((m) => ({ ...m, [review.id]: false }));
        },
        error: (err) => {
          console.error('Failed to load review detail:', err);
          this.detailLoading.update((m) => ({ ...m, [review.id]: false }));
        },
      });
    }
  }

  isOpen(id: string): boolean {
    return this.expandedId() === id;
  }

  shortName(displayName: string): string {
    if (!displayName || displayName === 'Anonymous') {
      return 'anonyme';
    }
    const parts = displayName.trim().split(/\s+/);
    if (parts.length === 1) {
      return parts[0];
    }
    const first = parts[0];
    const lastInitial = parts[parts.length - 1].charAt(0).toUpperCase();
    return `${first} ${lastInitial}.`;
  }

  starsFor(rating: number): StarState[] {
    return Array.from({ length: 5 }, (_, i) => {
      if (i + 1 <= rating) return 'full';
      if (i < rating) return 'half';
      return 'empty';
    });
  }

  typeLabel(detail: ReviewDetailResponse): string {
    return detail.type === 'school' ? 'École' : 'Stage';
  }
}
