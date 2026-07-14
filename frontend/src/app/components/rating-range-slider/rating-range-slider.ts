import { Component, ElementRef, EventEmitter, Input, Output, ViewChild, computed, signal } from '@angular/core';

export interface RatingRange {
  min: number;
  max: number;
}

const RANGE_MIN = 1;
const RANGE_MAX = 5;
const STEP = 0.5;

@Component({
  selector: 'app-rating-range-slider',
  imports: [],
  templateUrl: './rating-range-slider.html',
  styleUrl: './rating-range-slider.css',
})
export class RatingRangeSlider {
  @Input() label = '';
  @Input() set range(v: RatingRange | undefined) {
    this.minVal.set(v?.min ?? RANGE_MIN);
    this.maxVal.set(v?.max ?? RANGE_MAX);
  }
  @Output() rangeChange = new EventEmitter<RatingRange>();

  @ViewChild('track', { static: true }) trackRef!: ElementRef<HTMLDivElement>;

  minVal = signal(RANGE_MIN);
  maxVal = signal(RANGE_MAX);
  dragging = signal<'min' | 'max' | null>(null);

  minPercent = computed(() => ((this.minVal() - RANGE_MIN) / (RANGE_MAX - RANGE_MIN)) * 100);
  maxPercent = computed(() => ((this.maxVal() - RANGE_MIN) / (RANGE_MAX - RANGE_MIN)) * 100);

  private snap(raw: number): number {
    const stepped = Math.round(raw / STEP) * STEP;
    return Math.min(RANGE_MAX, Math.max(RANGE_MIN, stepped));
  }

  private valueFromEvent(event: PointerEvent): number {
    const rect = this.trackRef.nativeElement.getBoundingClientRect();
    const ratio = (event.clientX - rect.left) / rect.width;
    return this.snap(RANGE_MIN + ratio * (RANGE_MAX - RANGE_MIN));
  }

  onThumbDown(which: 'min' | 'max', event: PointerEvent): void {
    (event.target as HTMLElement).setPointerCapture(event.pointerId);
    this.dragging.set(which);
  }

  onThumbMove(event: PointerEvent): void {
    const which = this.dragging();
    if (!which) {
      return;
    }
    const value = this.valueFromEvent(event);
    if (which === 'min') {
      this.minVal.set(Math.min(value, this.maxVal()));
    } else {
      this.maxVal.set(Math.max(value, this.minVal()));
    }
    this.rangeChange.emit({ min: this.minVal(), max: this.maxVal() });
  }

  onThumbUp(): void {
    this.dragging.set(null);
  }
}
