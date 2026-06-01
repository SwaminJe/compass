import { Component, Input, Output, EventEmitter } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReviewEntry } from '../../../../models/profile.models';

@Component({
  selector: 'app-review-card',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './review-card.html',
  styleUrl: './review-card.css',
})
export class ReviewCardComponent {
  @Input() review!: ReviewEntry;
  @Input() isOwner = false;

  @Output() toggleAnonymous = new EventEmitter<string>();
  @Output() delete = new EventEmitter<string>();

  get stars(): ('full' | 'half' | 'empty')[] {
    return Array.from({ length: 5 }, (_, i) => {
      if (i + 1 <= this.review.ratingGlobal) return 'full';
      if (i < this.review.ratingGlobal) return 'half';
      return 'empty';
    });
  }

  get statusLabel(): string {
    switch (this.review.status) {
      case 'published':
        return 'publié';
      case 'pending':
        return 'en attente';
      case 'rejected':
        return 'rejeté';
      default:
        return '';
    }
  }

  get typeLabel(): string {
    return this.review.type === 'school' ? 'École' : 'Stage';
  }

  onToggleAnonymous(): void {
    this.toggleAnonymous.emit(this.review.id);
  }

  onDelete(): void {
    this.delete.emit(this.review.id);
  }
}
