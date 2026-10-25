import { Component, EventEmitter, Input, Output, computed, signal } from '@angular/core';
import { FilterAutocomplete } from '../filter-autocomplete/filter-autocomplete';
import { RatingRangeSlider, RatingRange } from '../rating-range-slider/rating-range-slider';
import { EntityTypeFilter, TypeSwitch } from '../type-switch/type-switch';

interface RatingField {
  field: string;
  label: string;
}

const SCHOOL_RATING_FIELDS: RatingField[] = [
  { field: 'ratingCoursesAvg', label: 'Cours' },
  { field: 'ratingJobMarketAvg', label: 'Insertion professionnelle' },
  { field: 'ratingTeachingAvg', label: 'Enseignement' },
  { field: 'ratingWorkloadAvg', label: 'Charge de travail' },
  { field: 'ratingFacultyAvg', label: 'Corps enseignant' },
];

const COMPANY_RATING_FIELDS: RatingField[] = [
  { field: 'ratingAtmosphereAvg', label: 'Ambiance' },
  { field: 'ratingSupervisionAvg', label: 'Encadrement' },
  { field: 'ratingTasksAvg', label: 'Missions' },
];

export interface EntityFilters {
  types: string[];
  domains: string[];
  cities: string[];
  ratings: Record<string, RatingRange>;
}

@Component({
  selector: 'app-filter-drawer',
  imports: [TypeSwitch, FilterAutocomplete, RatingRangeSlider],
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
    const current = {
      types: this.types(),
      domains: this.domains(),
      cities: this.cities(),
      ratings: this.ratings(),
    };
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

  readonly schoolRatingFields = SCHOOL_RATING_FIELDS;
  readonly companyRatingFields = COMPANY_RATING_FIELDS;

  private debounceHandle: ReturnType<typeof setTimeout> | null = null;

  hasActiveFilters = computed(
    () =>
      this.types().length > 0 ||
      this.domains().length > 0 ||
      this.cities().length > 0 ||
      Object.keys(this.ratings()).length > 0,
  );

  typeValue = computed<EntityTypeFilter>(() => {
    const types = this.types();
    return types.length === 1 && (types[0] === 'School' || types[0] === 'Company')
      ? types[0]
      : 'ALL';
  });

  get showSchoolRatings(): boolean {
    return this.types().length === 0 || this.types().includes('School');
  }

  get showCompanyRatings(): boolean {
    return this.types().length === 0 || this.types().includes('Company');
  }

  onTypeChange(value: EntityTypeFilter): void {
    this.types.set(value === 'ALL' ? [] : [value]);
    const hiddenFields = (
      value === 'School' ? COMPANY_RATING_FIELDS : value === 'Company' ? SCHOOL_RATING_FIELDS : []
    ).map((r) => r.field);
    this.ratings.update((current) =>
      Object.fromEntries(
        Object.entries(current).filter(([field]) => !hiddenFields.includes(field)),
      ),
    );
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
