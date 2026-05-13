import { Component, signal } from '@angular/core';
import { Header } from '../../components/header/header';
import { SearchContainer } from "../../components/search-container/search-container";
import { FilterDrawer } from "../../components/filter-drawer/filter-drawer";

@Component({
  selector: 'app-home',
  imports: [Header, SearchContainer, FilterDrawer],
  templateUrl: './home.html',
  styleUrl: './home.css',
})
export class Home {
  searchQuery = signal('');

  onSearchQueryChange(query: string): void {
    this.searchQuery.set(query);
  }

  closeSearchContainer(): void {
    this.searchQuery.set('');
  }
}
