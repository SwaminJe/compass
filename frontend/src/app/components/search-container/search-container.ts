import { Component, Output, EventEmitter, ElementRef } from '@angular/core';

@Component({
  selector: 'app-search-container',
  imports: [],
  templateUrl: './search-container.html',
  styleUrl: './search-container.css',
})
export class SearchContainer {
  @Output() closeSearch = new EventEmitter<void>();
  selectedCategory: 'schools' | 'companies' = 'schools';

  constructor(private elementRef: ElementRef) {}

  selectCategory(category: 'schools' | 'companies') {
    this.selectedCategory = category;
  }

  onContainerClick(event: Event): void {
    event.stopPropagation();
  }

  onOutsideClick(): void {
    this.closeSearch.emit();
  }
}
