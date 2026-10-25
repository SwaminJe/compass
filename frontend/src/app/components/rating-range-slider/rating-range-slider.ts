import {
  Component,
  ElementRef,
  EventEmitter,
  Input,
  Output,
  ViewChild,
  computed,
  signal,
} from '@angular/core';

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

  readonly rangeMin = RANGE_MIN;
  readonly rangeMax = RANGE_MAX;
  readonly ticks = [1, 2, 3, 4, 5];

  minVal = signal(RANGE_MIN);
  maxVal = signal(RANGE_MAX);
  dragging = signal<'min' | 'max' | null>(null);

  minPercent = computed(() => this.toPercent(this.minVal()));
  maxPercent = computed(() => this.toPercent(this.maxVal()));
  isActive = computed(() => this.minVal() > RANGE_MIN || this.maxVal() < RANGE_MAX);

  toPercent(value: number): number {
    return ((value - RANGE_MIN) / (RANGE_MAX - RANGE_MIN)) * 100;
  }

  format(value: number): string {
    return value.toLocaleString('fr-FR');
  }

  private snap(raw: number): number {
    const stepped = Math.round(raw / STEP) * STEP;
    return Math.min(RANGE_MAX, Math.max(RANGE_MIN, stepped));
  }

  private valueFromEvent(event: PointerEvent): number {
    const rect = this.trackRef.nativeElement.getBoundingClientRect();
    const ratio = (event.clientX - rect.left) / rect.width;
    return this.snap(RANGE_MIN + ratio * (RANGE_MAX - RANGE_MIN));
  }

  private setValue(which: 'min' | 'max', value: number): void {
    if (which === 'min') {
      this.minVal.set(Math.min(value, this.maxVal()));
    } else {
      this.maxVal.set(Math.max(value, this.minVal()));
    }
    this.rangeChange.emit({ min: this.minVal(), max: this.maxVal() });
  }

  onTrackDown(event: PointerEvent): void {
    const value = this.valueFromEvent(event);
    const which =
      Math.abs(value - this.minVal()) <= Math.abs(value - this.maxVal()) && value <= this.maxVal()
        ? 'min'
        : 'max';
    this.setValue(which, value);
    this.startDrag(which, event);
  }

  onThumbDown(which: 'min' | 'max', event: PointerEvent): void {
    event.stopPropagation();
    const overlapAtMax = this.minVal() === this.maxVal() && this.maxVal() === RANGE_MAX;
    this.startDrag(overlapAtMax ? 'min' : which, event);
  }

  private startDrag(which: 'min' | 'max', event: PointerEvent): void {
    this.trackRef.nativeElement.setPointerCapture(event.pointerId);
    this.dragging.set(which);
  }

  onPointerMove(event: PointerEvent): void {
    const which = this.dragging();
    if (!which) {
      return;
    }
    this.setValue(which, this.valueFromEvent(event));
  }

  onPointerUp(): void {
    this.dragging.set(null);
  }

  onThumbKeydown(which: 'min' | 'max', event: KeyboardEvent): void {
    const current = which === 'min' ? this.minVal() : this.maxVal();
    let next: number;
    switch (event.key) {
      case 'ArrowLeft':
      case 'ArrowDown':
        next = current - STEP;
        break;
      case 'ArrowRight':
      case 'ArrowUp':
        next = current + STEP;
        break;
      case 'Home':
        next = RANGE_MIN;
        break;
      case 'End':
        next = RANGE_MAX;
        break;
      default:
        return;
    }
    event.preventDefault();
    this.setValue(which, this.snap(next));
  }
}
