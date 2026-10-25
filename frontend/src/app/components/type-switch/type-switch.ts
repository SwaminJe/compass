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

export type EntityTypeFilter = 'ALL' | 'School' | 'Company';

interface TypeOption {
  value: EntityTypeFilter;
  label: string;
}

@Component({
  selector: 'app-type-switch',
  imports: [],
  templateUrl: './type-switch.html',
  styleUrl: './type-switch.css',
})
export class TypeSwitch {
  @Input() set value(value: EntityTypeFilter) {
    this.current.set(value);
    this.updateSlider();
  }
  @Output() valueChange = new EventEmitter<EntityTypeFilter>();

  @ViewChildren('optionButton') private buttons?: QueryList<ElementRef<HTMLButtonElement>>;

  readonly options: TypeOption[] = [
    { value: 'ALL', label: 'Tout' },
    { value: 'School', label: 'Écoles' },
    { value: 'Company', label: 'Entreprises' },
  ];

  current = signal<EntityTypeFilter>('ALL');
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

  select(value: EntityTypeFilter): void {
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
