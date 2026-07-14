import { Component, Input, Output, EventEmitter, computed, signal } from '@angular/core';

@Component({
  selector: 'app-star-rating-input',
  imports: [],
  templateUrl: './star-rating-input.html',
  styleUrl: './star-rating-input.css',
})
export class StarRatingInput {
  @Input() set value(v: number | undefined) {
    this.selected.set(v ?? 0);
  }
  @Input() disabled = false;
  @Output() valueChange = new EventEmitter<number>();

  readonly starIndices = [1, 2, 3, 4, 5];
  selected = signal(0);
  hoverValue = signal<number | null>(null);
  displayValue = computed(() => this.hoverValue() ?? this.selected());

  fillPercent(star: number): number {
    return Math.max(0, Math.min(1, this.displayValue() - (star - 1))) * 100;
  }

  private starValueFromEvent(event: MouseEvent, star: number): number {
    const rect = (event.currentTarget as HTMLElement).getBoundingClientRect();
    const x = event.clientX - rect.left;
    const value = x < rect.width / 2 ? star - 0.5 : star;
    return Math.max(1, value);
  }

  onPointerMove(event: MouseEvent, star: number): void {
    if (!this.disabled) {
      this.hoverValue.set(this.starValueFromEvent(event, star));
    }
  }

  onPointerLeave(): void {
    this.hoverValue.set(null);
  }

  onPointerClick(event: MouseEvent, star: number): void {
    if (this.disabled) {
      return;
    }
    const v = this.starValueFromEvent(event, star);
    this.selected.set(v);
    this.valueChange.emit(v);
  }
}
