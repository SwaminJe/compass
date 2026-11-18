import { Component, EventEmitter, Input, Output, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { PendingReview, ReviewEntityType } from '../../services/backoffice-reviews';

export interface ModerationItem {
  id: string;
  title: string;
  content: string;
  authorName: string;
  authorId?: string | null;
  authorBanned?: boolean;
  reportCount: number;
  establishmentName: string | null;
  type?: ReviewEntityType;
  aiReason: string | null;
  reportReasons: string[];
}

export interface ReviewRejectEvent<T extends ModerationItem = PendingReview> {
  review: T;
  reason: string | null;
}

const PAGE_SIZE = 10;
const PREVIEW_LENGTH = 200;

@Component({
  selector: 'app-review-moderation-list',
  imports: [FormsModule],
  templateUrl: './review-moderation-list.html',
  styleUrl: './review-moderation-list.css',
})
export class ReviewModerationList<T extends ModerationItem> {
  @Input() heading = '';
  @Input() titlePrefix = '';
  @Input() reviews: T[] = [];
  @Input() showReportCount = false;
  @Input() showAiReason = false;
  @Input() reasonLabel = 'Motif IA';
  @Input() mode: 'moderate' | 'unblock' = 'moderate';
  @Input() busyId: string | null = null;
  @Input() emptyMessage = 'Aucun avis.';
  @Input() canBan = false;
  @Input() bannedAuthorIds: ReadonlySet<string> = new Set();
  @Input() currentUserId: string | null = null;
  @Output() approve = new EventEmitter<T>();
  @Output() reject = new EventEmitter<ReviewRejectEvent<T>>();
  @Output() unblock = new EventEmitter<T>();
  @Output() ban = new EventEmitter<T>();

  currentPage = signal(1);
  expandedId = signal<string | null>(null);
  rejectingId = signal<string | null>(null);
  reasonText = signal('');

  get totalPages(): number {
    return Math.max(1, Math.ceil(this.reviews.length / PAGE_SIZE));
  }

  get activePage(): number {
    return Math.min(this.currentPage(), this.totalPages);
  }

  get pageItems(): T[] {
    const start = (this.activePage - 1) * PAGE_SIZE;
    return this.reviews.slice(start, start + PAGE_SIZE);
  }

  get pageNumbers(): number[] {
    return Array.from({ length: this.totalPages }, (_, i) => i + 1);
  }

  goToPage(page: number): void {
    this.currentPage.set(Math.min(Math.max(1, page), this.totalPages));
  }

  isLong(review: ModerationItem): boolean {
    return review.content.length > PREVIEW_LENGTH;
  }

  toggleExpanded(id: string): void {
    this.expandedId.set(this.expandedId() === id ? null : id);
  }

  typeLabel(review: ModerationItem): string | null {
    if (!review.type) {
      return null;
    }
    return review.type === 'internship' ? 'Entreprise' : 'Ecole';
  }

  reasonsLabel(review: ModerationItem): string {
    const unique = Array.from(new Set(review.reportReasons.map((r) => r.trim()).filter((r) => r)));
    return unique.join(', ');
  }

  get reasonPlaceholder(): string {
    return this.mode === 'unblock'
      ? "Motif du refus (visible par l'auteur)"
      : "Motif du rejet (visible par l'auteur)";
  }

  reportLabel(count: number): string {
    return count > 1 ? `${count} signalements` : `${count} signalement`;
  }

  onApprove(review: T): void {
    this.approve.emit(review);
  }

  onUnblock(review: T): void {
    this.unblock.emit(review);
  }

  isBanned(review: ModerationItem): boolean {
    return (
      !!review.authorBanned || (!!review.authorId && this.bannedAuthorIds.has(review.authorId))
    );
  }

  banDisabledReason(review: ModerationItem): string | null {
    if (!review.authorId) {
      return 'Auteur inconnu';
    }
    if (review.authorId === this.currentUserId) {
      return 'Votre compte';
    }
    return null;
  }

  onBan(review: T): void {
    this.ban.emit(review);
  }

  startReject(review: T): void {
    this.rejectingId.set(review.id);
    this.reasonText.set('');
  }

  cancelReject(): void {
    this.rejectingId.set(null);
  }

  confirmReject(review: T): void {
    const reason = this.reasonText().trim();
    this.reject.emit({ review, reason: reason || null });
  }
}
