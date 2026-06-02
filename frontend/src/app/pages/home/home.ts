import { Component, signal } from '@angular/core';
import { Header } from '../../components/header/header';
import { SearchContainer } from '../../components/search-container/search-container';
import { FilterDrawer } from '../../components/filter-drawer/filter-drawer';
import { IconSwitchButton } from '../../components/icon-switch-button/icon-switch-button';
import { FlowchartGraph } from '../../components/flowchart-graph/flowchart-graph';
import { SearchResponse } from '../../services/search';

@Component({
  selector: 'app-home',
  imports: [Header, SearchContainer, FilterDrawer, IconSwitchButton, FlowchartGraph],
  templateUrl: './home.html',
  styleUrl: './home.css',
})
export class Home {
  isSearchOpen = signal(false);
  searchResults = signal<SearchResponse[]>([]);

  onSearchFocused(): void {
    this.isSearchOpen.set(true);
  }

  onSearchQueryChange(results: SearchResponse[]): void {
    this.searchResults.set(results);
    this.isSearchOpen.set(true);
  }

  closeSearchContainer(): void {
    this.isSearchOpen.set(false);
    this.searchResults.set([]);
  }

  openSearchContainer(): void {
    this.isSearchOpen.set(true);
  }
}
