import { Component, Output, EventEmitter, ElementRef, Input } from '@angular/core';
import { EntityMiniCard } from '../entity-mini-card/entity-mini-card';
import { SearchResponse } from '../../services/search';

@Component({
  selector: 'app-search-container',
  imports: [EntityMiniCard],
  templateUrl: './search-container.html',
  styleUrl: './search-container.css',
})
export class SearchContainer {
  @Output() closeSearch = new EventEmitter<void>();
  @Output() entitySelected = new EventEmitter<SearchResponse>();
  @Input() searchResults: SearchResponse[] = [];
  selectedCategory: 'schools' | 'companies' = 'schools';

  constructor(private elementRef: ElementRef) {}

  selectCategory(category: 'schools' | 'companies') {
    this.selectedCategory = category;
  }

  getFilteredResults(): SearchResponse[] {
    const categoryType = this.selectedCategory === 'schools' ? 'SCHOOL' : 'COMPANY';
    return this.searchResults.filter((result) => result.type.toUpperCase() === categoryType);
  }

  onContainerClick(event: Event): void {
    event.stopPropagation();
  }

  onOutsideClick(): void {
    this.closeSearch.emit();
  }
}
