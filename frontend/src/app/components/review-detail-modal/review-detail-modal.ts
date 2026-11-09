import {
  Component,
  EventEmitter,
  HostListener,
  Input,
  OnChanges,
  Output,
  SimpleChanges,
  signal,
} from '@angular/core';
import { ReviewDetailResponse, ReviewService } from '../../services/review';
import { TokenService } from '../../services/token';
import { SALARY_RANGE_LABELS, SalaryRange } from '../../models/review-request.models';
import { StarDisplay } from '../star-display/star-display';
import { ReportModal } from '../report-modal/report-modal';

interface DetailRating {
  label: string;
  value: number;
}

interface DetailFact {
  label: string;
  value: string;
}

@Component({
  selector: 'app-review-detail-modal',
  imports: [StarDisplay, ReportModal],
  templateUrl: './review-detail-modal.html',
})
export class ReviewDetailModal implements OnChanges {
  @Input({ required: true }) reviewId!: string;
  @Output() closed = new EventEmitter<void>();

  review = signal<ReviewDetailResponse | null>(null);
  loading = signal(false);
  error = signal<string | null>(null);
  reportOpen = signal(false);

  constructor(
    private reviewService: ReviewService,
    private tokenService: TokenService,
  ) {}

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['reviewId'] && this.reviewId) {
      this.load();
    }
  }

  load(): void {
    this.loading.set(true);
    this.error.set(null);
    this.review.set(null);
    this.reviewService.getReviewDetail(this.reviewId).subscribe({
      next: (review) => {
        this.review.set(review);
        this.loading.set(false);
      },
      error: (err) => {
        this.loading.set(false);
        this.error.set(
          err.status === 404 ? "Cet avis n'existe plus." : "Impossible de charger l'avis.",
        );
      },
    });
  }

  @HostListener('document:keydown.escape')
  onEscape(): void {
    if (!this.reportOpen()) {
      this.closed.emit();
    }
  }

  isCompany(review: ReviewDetailResponse): boolean {
    return review.type !== 'school';
  }

  canReport(review: ReviewDetailResponse): boolean {
    if (!this.tokenService.isLoggedIn()) {
      return false;
    }
    const uid = this.tokenService.getUid();
    return !uid || review.user_id !== uid;
  }

  isMine(review: ReviewDetailResponse): boolean {
    const uid = this.tokenService.getUid();
    return !!uid && review.user_id === uid;
  }

  authorName(review: ReviewDetailResponse): string {
    return !review.displayName || review.displayName === 'Anonymous' ? 'Anonyme' : review.displayName;
  }

  initial(review: ReviewDetailResponse): string {
    return this.authorName(review).charAt(0).toUpperCase();
  }

  ratings(review: ReviewDetailResponse): DetailRating[] {
    const entries: [string, number | undefined][] = this.isCompany(review)
      ? [
          ['Ambiance', review.ratingAtmosphere],
          ['Encadrement', review.ratingSupervision],
          ['Missions', review.ratingTasks],
        ]
      : [
          ['Cours', review.ratingCourses],
          ['Insertion professionnelle', review.ratingJobMarket],
          ['Enseignement', review.ratingTeaching],
          ['Charge de travail', review.ratingWorkload],
          ['Corps enseignant', review.ratingFaculty],
        ];
    return entries
      .filter((entry): entry is [string, number] => entry[1] != null)
      .map(([label, value]) => ({ label, value }));
  }

  facts(review: ReviewDetailResponse): DetailFact[] {
    const facts: DetailFact[] = [];
    const period = this.period(review);
    if (period) {
      facts.push({ label: 'Période', value: period });
    }
    if (this.isCompany(review)) {
      if (review.position) facts.push({ label: 'Poste', value: review.position });
      if (review.internshipType) {
        facts.push({
          label: 'Contrat',
          value: review.internshipType === 'alternance' ? 'Alternance' : 'Stage',
        });
      }
      if (review.durationWeeks) {
        facts.push({ label: 'Durée', value: `${review.durationWeeks} semaines` });
      }
      if (review.searchDurationWeeks != null) {
        facts.push({
          label: 'Temps de recherche',
          value: `${review.searchDurationWeeks} semaine${review.searchDurationWeeks > 1 ? 's' : ''}`,
        });
      }
      if (review.salaryRange) {
        facts.push({
          label: 'Rémunération',
          value: SALARY_RANGE_LABELS[review.salaryRange as SalaryRange] ?? review.salaryRange,
        });
      }
    } else if (review.program) {
      facts.push({ label: 'Programme', value: review.program });
    }
    return facts;
  }

  private period(review: ReviewDetailResponse): string {
    const start = this.formatMonth(review.dateStart);
    const end = this.formatMonth(review.dateEnd);
    if (start && end) return `${start} – ${end}`;
    return start || end;
  }

  private formatMonth(value: string | null | undefined): string {
    if (!value) return '';
    const date = new Date(value);
    return Number.isNaN(date.getTime())
      ? ''
      : date.toLocaleDateString('fr-FR', { month: 'short', year: 'numeric' });
  }

  formatDate(value: string | null | undefined): string {
    if (!value) return '';
    const date = new Date(value);
    return Number.isNaN(date.getTime())
      ? ''
      : date.toLocaleDateString('fr-FR', { day: 'numeric', month: 'long', year: 'numeric' });
  }
}
