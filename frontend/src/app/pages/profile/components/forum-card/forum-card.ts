import { Component, Input, Output, EventEmitter } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MessageEntry } from '../../../../models/profile.models';

@Component({
  selector: 'app-forum-card',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './forum-card.html',
  styleUrl: './forum-card.css',
})
export class ForumCardComponent {
  @Input() message!: MessageEntry;
  @Input() isOwner = false;

  @Output() toggleAnonymous = new EventEmitter<string>();
  @Output() delete = new EventEmitter<string>();

  get statusLabel(): string {
    switch (this.message.status) {
      case 'visible':
        return 'visible';
      case 'pending':
        return 'en attente';
      case 'hidden':
        return 'masqué';
      default:
        return '';
    }
  }

  onToggleAnonymous(): void {
    this.toggleAnonymous.emit(this.message.id);
  }

  onDelete(): void {
    this.delete.emit(this.message.id);
  }
}
