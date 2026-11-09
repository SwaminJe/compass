import { Component, EventEmitter, Input, OnInit, Output, signal } from '@angular/core';
import { NodeSelection } from '../flowchart-graph/flowchart-graph';
import { StarRatingInput } from '../star-rating-input/star-rating-input';
import { HttpErrorResponse } from '@angular/common/http';
import { CreateReviewResponse, ReviewService } from '../../services/review';
import {
  CreateInternshipReviewRequest,
  CreateSchoolReviewRequest,
  INTERNSHIP_RATING_LABELS,
  InternshipType,
  ReviewDraft,
  SALARY_RANGE_LABELS,
  SalaryRange,
  SCHOOL_RATING_LABELS,
} from '../../models/review-request.models';

type RatingField =
  | 'ratingCourses'
  | 'ratingJobMarket'
  | 'ratingTeaching'
  | 'ratingWorkload'
  | 'ratingFaculty'
  | 'ratingAtmosphere'
  | 'ratingSupervision'
  | 'ratingTasks';

interface RatingStep {
  kind: 'rating';
  field: RatingField;
  question: string;
}
interface SimpleStep {
  kind: 'info' | 'final';
}
type WizardStep = RatingStep | SimpleStep;

const SALARY_RANGE_OPTIONS: SalaryRange[] = [
  'none',
  'between_less_than_500',
  'between_500_and_800',
  'between_800_and_1200',
  'between_1200_and_1500',
  'more_than_1500',
];

@Component({
  selector: 'app-review-modal',
  imports: [StarRatingInput],
  templateUrl: './review-modal.html',
  styleUrl: './review-modal.css',
})
export class ReviewModal implements OnInit {
  @Input() selection!: NodeSelection;
  @Output() closed = new EventEmitter<void>();

  readonly salaryRangeOptions = SALARY_RANGE_OPTIONS;
  readonly salaryRangeLabels = SALARY_RANGE_LABELS;

  steps: WizardStep[] = [];
  stepIndex = signal(0);
  draft = signal<ReviewDraft>({ anonymous: false });
  submitting = signal(false);
  submitError = signal<string | null>(null);
  submitSucceeded = signal(false);
  result = signal<CreateReviewResponse | null>(null);

  constructor(private reviewService: ReviewService) {}

  get isCompany(): boolean {
    return this.selection.type === 'COMPANY';
  }

  ngOnInit(): void {
    this.steps = this.isCompany
      ? [
          { kind: 'info' },
          { kind: 'rating', field: 'ratingAtmosphere', question: INTERNSHIP_RATING_LABELS.ratingAtmosphere },
          { kind: 'rating', field: 'ratingSupervision', question: INTERNSHIP_RATING_LABELS.ratingSupervision },
          { kind: 'rating', field: 'ratingTasks', question: INTERNSHIP_RATING_LABELS.ratingTasks },
          { kind: 'final' },
        ]
      : [
          { kind: 'info' },
          { kind: 'rating', field: 'ratingCourses', question: SCHOOL_RATING_LABELS.ratingCourses },
          { kind: 'rating', field: 'ratingJobMarket', question: SCHOOL_RATING_LABELS.ratingJobMarket },
          { kind: 'rating', field: 'ratingTeaching', question: SCHOOL_RATING_LABELS.ratingTeaching },
          { kind: 'rating', field: 'ratingWorkload', question: SCHOOL_RATING_LABELS.ratingWorkload },
          { kind: 'rating', field: 'ratingFaculty', question: SCHOOL_RATING_LABELS.ratingFaculty },
          { kind: 'final' },
        ];
  }

  get currentStep(): WizardStep {
    return this.steps[this.stepIndex()];
  }

  asRating(step: WizardStep): RatingStep | null {
    return step.kind === 'rating' ? step : null;
  }

  updateDraft(patch: Partial<ReviewDraft>): void {
    this.draft.update((d) => ({ ...d, ...patch }));
  }

  onRatingChange(step: RatingStep, value: number): void {
    this.updateDraft({ [step.field]: value } as Partial<ReviewDraft>);
  }

  contentLength(): number {
    return this.draft().content?.length ?? 0;
  }

  private isInfoValid(): boolean {
    const d = this.draft();
    if (!d.dateStart || !d.dateEnd || d.dateStart > d.dateEnd) {
      return false;
    }
    if (this.isCompany) {
      return !!d.position && !!d.type && !!d.durationWeeks && d.durationWeeks > 0;
    }
    return true;
  }

  private isFinalValid(): boolean {
    const d = this.draft();
    const title = d.title?.trim() ?? '';
    const content = d.content?.trim() ?? '';
    return title.length > 0 && title.length <= 255 && content.length >= 10 && content.length <= 2000;
  }

  canProceed(): boolean {
    const step = this.currentStep;
    if (step.kind === 'info') {
      return this.isInfoValid();
    }
    if (step.kind === 'rating') {
      return this.draft()[step.field] != null;
    }
    return this.isFinalValid();
  }

  next(): void {
    if (!this.canProceed()) {
      return;
    }
    if (this.stepIndex() === this.steps.length - 1) {
      this.submit();
      return;
    }
    this.stepIndex.update((i) => i + 1);
  }

  back(): void {
    this.stepIndex.update((i) => Math.max(0, i - 1));
  }

  onBackdropClick(): void {
    this.closed.emit();
  }

  private buildSchoolRequest(): CreateSchoolReviewRequest {
    const d = this.draft();
    return {
      schoolId: this.selection.id,
      dateStart: d.dateStart!,
      dateEnd: d.dateEnd!,
      title: d.title!.trim(),
      content: d.content!.trim(),
      ratingCourses: d.ratingCourses!,
      ratingJobMarket: d.ratingJobMarket,
      ratingTeaching: d.ratingTeaching,
      ratingWorkload: d.ratingWorkload,
      ratingFaculty: d.ratingFaculty,
      program: d.program,
      anonymous: d.anonymous,
    };
  }

  private buildInternshipRequest(): CreateInternshipReviewRequest {
    const d = this.draft();
    return {
      companyId: this.selection.id,
      dateStart: d.dateStart!,
      dateEnd: d.dateEnd!,
      title: d.title!.trim(),
      content: d.content!.trim(),
      position: d.position!,
      type: d.type as InternshipType,
      durationWeeks: d.durationWeeks!,
      searchDurationWeeks: d.searchDurationWeeks,
      ratingAtmosphere: d.ratingAtmosphere!,
      ratingSupervision: d.ratingSupervision,
      ratingTasks: d.ratingTasks,
      salaryRange: d.salaryRange,
      anonymous: d.anonymous,
    };
  }

  submit(): void {
    this.submitting.set(true);
    this.submitError.set(null);
    const request$ = this.isCompany
      ? this.reviewService.createInternshipReview(this.buildInternshipRequest())
      : this.reviewService.createSchoolReview(this.buildSchoolRequest());
    request$.subscribe({
      next: (result) => {
        this.submitting.set(false);
        this.result.set(result);
        this.submitSucceeded.set(true);
      },
      error: (err: HttpErrorResponse) => {
        this.submitting.set(false);
        this.submitError.set(this.errorMessage(err));
        console.error('Failed to submit review:', err);
      },
    });
  }

  private errorMessage(err: HttpErrorResponse): string {
    switch (err.status) {
      case 400:
        return 'Certaines informations sont invalides. Vérifie le formulaire.';
      case 401:
        return 'Ta session a expiré, reconnecte-toi.';
      case 403:
        return 'Tu dois avoir un compte inscrit pour publier un avis.';
      case 404:
        return this.isCompany ? "Cette entreprise n'existe plus." : "Cette école n'existe plus.";
      default:
        return 'Une erreur est survenue. Réessaie plus tard.';
    }
  }
}
