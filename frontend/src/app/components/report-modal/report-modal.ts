import { Component, EventEmitter, HostListener, Input, Output, signal } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { Observable } from 'rxjs';
import { ForumService } from '../../services/forum';
import { ReviewService } from '../../services/review';

const REPORT_REASONS = [
  'Contenu offensant ou haineux',
  'Harcèlement',
  'Spam ou publicité',
  'Fausses informations',
  'Hors sujet',
  'Autre',
];

@Component({
  selector: 'app-report-modal',
  imports: [],
  templateUrl: './report-modal.html',
})
export class ReportModal {
  @Input({ required: true }) targetId!: string;
  @Input() kind: 'message' | 'review' = 'message';
  @Output() closed = new EventEmitter<void>();

  readonly reasons = REPORT_REASONS;

  reason = signal<string | null>(null);
  details = signal('');
  submitting = signal(false);
  submitError = signal<string | null>(null);
  submitSucceeded = signal(false);

  constructor(
    private forumService: ForumService,
    private reviewService: ReviewService,
  ) {}

  get noun(): string {
    return this.kind === 'review' ? 'cet avis' : 'ce message';
  }

  @HostListener('document:keydown.escape', ['$event'])
  onEscape(event: Event): void {
    if (!this.submitting()) {
      // Parents (review details, home) listen to Escape too: close only the top layer.
      event.stopImmediatePropagation();
      this.closed.emit();
    }
  }

  get fullReason(): string {
    const reason = this.reason();
    const details = this.details().trim();
    if (!reason) {
      return '';
    }
    return details ? `${reason} : ${details}` : reason;
  }

  get canSubmit(): boolean {
    return !this.submitting() && !!this.reason() && (this.reason() !== 'Autre' || !!this.details().trim());
  }

  submit(): void {
    if (!this.canSubmit) {
      return;
    }
    this.submitting.set(true);
    this.submitError.set(null);
    const request$: Observable<void> =
      this.kind === 'review'
        ? this.reviewService.reportReview(this.targetId, this.fullReason)
        : this.forumService.reportMessage(this.targetId, this.fullReason);
    request$.subscribe({
      next: () => {
        this.submitting.set(false);
        this.submitSucceeded.set(true);
      },
      error: (err: HttpErrorResponse) => {
        this.submitting.set(false);
        this.submitError.set(
          err.status === 401 || err.status === 403
            ? `Vous devez être connecté avec un compte inscrit pour signaler ${this.noun}.`
            : 'Le signalement a échoué. Réessayez plus tard.',
        );
      },
    });
  }
}
