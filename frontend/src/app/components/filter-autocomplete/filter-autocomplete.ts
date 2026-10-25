import { Component, EventEmitter, Input, Output, computed, signal } from '@angular/core';

const MAX_SUGGESTIONS = 8;

interface Suggestion {
  value: string;
  before: string;
  match: string;
  after: string;
}

function normalize(text: string): string {
  return Array.from(text)
    .map((char) => char.normalize('NFD').replace(/[̀-ͯ]/g, '').charAt(0) || char)
    .join('')
    .toLowerCase();
}

@Component({
  selector: 'app-filter-autocomplete',
  imports: [],
  templateUrl: './filter-autocomplete.html',
  styleUrl: './filter-autocomplete.css',
})
export class FilterAutocomplete {
  @Input() title = '';
  @Input() placeholder = 'Rechercher…';
  @Input() set options(values: string[] | undefined) {
    this.allOptions.set(values ?? []);
  }
  @Input() set selected(values: string[] | undefined) {
    this.selectedValues.set(values ?? []);
  }
  @Output() selectionChange = new EventEmitter<string[]>();

  allOptions = signal<string[]>([]);
  selectedValues = signal<string[]>([]);
  query = signal('');
  isOpen = signal(false);
  activeIndex = signal(0);

  suggestions = computed<Suggestion[]>(() => {
    const term = normalize(this.query().trim());
    const selected = new Set(this.selectedValues());
    const result: Suggestion[] = [];
    for (const value of this.allOptions()) {
      if (selected.has(value)) {
        continue;
      }
      const index = term ? normalize(value).indexOf(term) : 0;
      if (index < 0) {
        continue;
      }
      result.push({
        value,
        before: value.slice(0, index),
        match: value.slice(index, index + term.length),
        after: value.slice(index + term.length),
      });
      if (result.length === MAX_SUGGESTIONS) {
        break;
      }
    }
    return result;
  });

  onInput(value: string): void {
    this.query.set(value);
    this.activeIndex.set(0);
    this.isOpen.set(true);
  }

  onFocus(): void {
    this.isOpen.set(true);
  }

  onBlur(): void {
    this.isOpen.set(false);
  }

  onKeydown(event: KeyboardEvent, input: HTMLInputElement): void {
    const suggestions = this.suggestions();
    switch (event.key) {
      case 'ArrowDown':
        event.preventDefault();
        this.isOpen.set(true);
        this.activeIndex.update((i) => Math.min(i + 1, suggestions.length - 1));
        break;
      case 'ArrowUp':
        event.preventDefault();
        this.activeIndex.update((i) => Math.max(i - 1, 0));
        break;
      case 'Enter':
        event.preventDefault();
        if (this.isOpen() && suggestions[this.activeIndex()]) {
          this.add(suggestions[this.activeIndex()].value, input);
        }
        break;
      case 'Escape':
        this.isOpen.set(false);
        break;
      case 'Backspace':
        if (!input.value && this.selectedValues().length) {
          this.remove(this.selectedValues()[this.selectedValues().length - 1]);
        }
        break;
    }
  }

  add(value: string, input: HTMLInputElement): void {
    const next = [...this.selectedValues(), value];
    this.selectedValues.set(next);
    this.selectionChange.emit(next);
    input.value = '';
    this.query.set('');
    this.activeIndex.set(0);
  }

  remove(value: string): void {
    const next = this.selectedValues().filter((v) => v !== value);
    this.selectedValues.set(next);
    this.selectionChange.emit(next);
  }
}
