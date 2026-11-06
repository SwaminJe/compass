import { Component, EventEmitter, HostListener, Input, Output } from '@angular/core';

@Component({
  selector: 'app-confirm-modal',
  imports: [],
  templateUrl: './confirm-modal.html',
})
export class ConfirmModal {
  @Input({ required: true }) title!: string;
  @Input() message = '';
  @Input() confirmLabel = 'Confirmer';
  @Input() danger = false;
  @Input() busy = false;
  @Input() error: string | null = null;
  @Output() confirmed = new EventEmitter<void>();
  @Output() cancelled = new EventEmitter<void>();

  @HostListener('document:keydown.escape')
  onEscape(): void {
    if (!this.busy) {
      this.cancelled.emit();
    }
  }
}
