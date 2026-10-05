import { Component, EventEmitter, Input, Output, computed, signal } from '@angular/core';
import { FilterDropdown } from '../filter-dropdown/filter-dropdown';
import { RatingRangeSlider, RatingRange } from '../rating-range-slider/rating-range-slider';

export interface EntityFilters {
  types: string[];
  domains: string[];
  cities: string[];
  ratings: Record<string, RatingRange>;
}

@Component({
  selector: 'app-filter-drawer',
  imports: [FilterDropdown, RatingRangeSlider],
  templateUrl: './filter-drawer.html',
  styleUrl: './filter-drawer.css',
})
export class FilterDrawer {
  @Input() domainOptions: string[] = [];
  @Input() cityOptions: string[] = [];
  @Output() filtersChange = new EventEmitter<EntityFilters>();

  @Input() set value(filters: EntityFilters | undefined) {
    // Ignore echoes of our own emit and never clobber an edit still being debounced.
    if (!filters || this.debounceHandle) {
      return;
    }
    const current = { types: this.types(), domains: this.domains(), cities: this.cities(), ratings: this.ratings() };
    if (JSON.stringify(current) === JSON.stringify(filters)) {
      return;
    }
    this.types.set(filters.types);
    this.domains.set(filters.domains);
    this.cities.set(filters.cities);
    this.ratings.set(filters.ratings);
  }

  types = signal<string[]>([]);
  domains = signal<string[]>([]);
  cities = signal<string[]>([]);
  ratings = signal<Record<string, RatingRange>>({});

  private debounceHandle: ReturnType<typeof setTimeout> | null = null;

  hasActiveFilters = computed(
    () =>
      this.types().length > 0 ||
      this.domains().length > 0 ||
      this.cities().length > 0 ||
      Object.keys(this.ratings()).length > 0,
  );

  get showSchoolRatings(): boolean {
    return this.types().length === 0 || this.types().includes('School');
  }

  get showCompanyRatings(): boolean {
    return this.types().length === 0 || this.types().includes('Company');
  }

  onTypesChange(values: string[]): void {
    this.types.set(values);
    this.emitDebounced();
  }

  onDomainsChange(values: string[]): void {
    this.domains.set(values);
    this.emitDebounced();
  }

  onCitiesChange(values: string[]): void {
    this.cities.set(values);
    this.emitDebounced();
  }

  onRatingChange(field: string, range: RatingRange): void {
    this.ratings.update((current) => ({ ...current, [field]: range }));
    this.emitDebounced();
  }

  resetFilters(): void {
    if (this.debounceHandle) {
      clearTimeout(this.debounceHandle);
      this.debounceHandle = null;
    }
    this.types.set([]);
    this.domains.set([]);
    this.cities.set([]);
    this.ratings.set({});
    this.filtersChange.emit({ types: [], domains: [], cities: [], ratings: {} });
  }

  private emitDebounced(): void {
    if (this.debounceHandle) {
      clearTimeout(this.debounceHandle);
    }
    this.debounceHandle = setTimeout(() => {
      this.debounceHandle = null;
      this.filtersChange.emit({
        types: this.types(),
        domains: this.domains(),
        cities: this.cities(),
        ratings: this.ratings(),
      });
    }, 300);
  }
}
