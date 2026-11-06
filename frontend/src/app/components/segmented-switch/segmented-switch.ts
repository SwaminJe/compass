import {
  Component,
  DestroyRef,
  ElementRef,
  EventEmitter,
  Input,
  Output,
  QueryList,
  ViewChildren,
  afterNextRender,
  inject,
  signal,
} from '@angular/core';

export interface SwitchOption<T extends string> {
  value: T;
  label: string;
}

// Pill-shaped radio group with a sliding highlight under the active option.
@Component({
  selector: 'app-segmented-switch',
  imports: [],
  templateUrl: './segmented-switch.html',
  styleUrl: './segmented-switch.css',
})
export class SegmentedSwitch<T extends string> {
  @Input({ required: true }) options: SwitchOption<T>[] = [];
  @Input() ariaLabel = '';
  @Input() set value(value: T) {
    this.current.set(value);
    this.updateSlider();
  }
  @Output() valueChange = new EventEmitter<T>();

  @ViewChildren('optionButton') private buttons?: QueryList<ElementRef<HTMLButtonElement>>;

  current = signal<T | null>(null);
  sliderLeft = signal(0);
  sliderWidth = signal(0);

  constructor() {
    const host = inject(ElementRef<HTMLElement>);
    const destroyRef = inject(DestroyRef);
    afterNextRender(() => {
      this.updateSlider();
      const observer = new ResizeObserver(() => this.updateSlider());
      observer.observe(host.nativeElement);
      destroyRef.onDestroy(() => observer.disconnect());
    });
  }

  select(value: T): void {
    if (value === this.current()) {
      return;
    }
    this.current.set(value);
    this.updateSlider();
    this.valueChange.emit(value);
  }

  private updateSlider(): void {
    const index = this.options.findIndex((option) => option.value === this.current());
    const button = this.buttons?.get(Math.max(0, index))?.nativeElement;
    if (!button) {
      return;
    }
    this.sliderLeft.set(button.offsetLeft);
    this.sliderWidth.set(button.offsetWidth);
  }
}
