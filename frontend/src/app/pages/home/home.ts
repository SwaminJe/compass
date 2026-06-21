import { Component, signal } from '@angular/core';
import { Header } from '../../components/header/header';
import { SearchContainer } from '../../components/search-container/search-container';
import { FilterDrawer } from '../../components/filter-drawer/filter-drawer';
import { IconSwitchButton } from '../../components/icon-switch-button/icon-switch-button';
import { FlowchartGraph, NodeSelection } from '../../components/flowchart-graph/flowchart-graph';
import { EntityCard } from '../../components/entity-card/entity-card';
import { SearchResponse } from '../../services/search';

@Component({
  selector: 'app-home',
  imports: [Header, SearchContainer, FilterDrawer, IconSwitchButton, FlowchartGraph, EntityCard],
  templateUrl: './home.html',
  styleUrl: './home.css',
})
export class Home {
  isSearchOpen = signal(false);
  searchResults = signal<SearchResponse[]>([]);
  graphCenter = signal<NodeSelection | null>(null);
  selectedEntity = signal<NodeSelection | null>(null);

  onSearchFocused(): void {
    this.isSearchOpen.set(true);
  }

  onSearchQueryChange(results: SearchResponse[]): void {
    this.searchResults.set(results);
    this.isSearchOpen.set(true);
  }

  onEntitySelected(entity: SearchResponse): void {
    this.centerGraph(entity);
    this.closeSearchContainer();
  }

  onSearchSubmit(): void {
    const first = this.searchResults()[0];
    if (first) {
      this.centerGraph(first);
      this.closeSearchContainer();
    }
  }

  onNodeSelected(selection: NodeSelection): void {
    this.selectedEntity.set(selection);
  }

  closeEntityCard(): void {
    this.selectedEntity.set(null);
  }

  closeSearchContainer(): void {
    this.isSearchOpen.set(false);
    this.searchResults.set([]);
  }

  openSearchContainer(): void {
    this.isSearchOpen.set(true);
  }

  private centerGraph(entity: SearchResponse): void {
    const type: NodeSelection['type'] =
      entity.type.toUpperCase() === 'COMPANY' ? 'COMPANY' : 'SCHOOL';
    this.selectedEntity.set(null);
    this.graphCenter.set({ type, id: entity.id });
  }
}
