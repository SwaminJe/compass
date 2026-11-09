import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { Header } from '../../components/header/header';

@Component({
  selector: 'app-landing',
  standalone: true,
  imports: [FormsModule, Header],
  templateUrl: './landing.html',
  styleUrl: './landing.css',
})
export class Landing {
  searchText = '';
  readonly examples = ['Epita', 'Capgemini', 'Airbus', 'Mines'];

  constructor(private router: Router) {}

  onSearch(): void {
    const query = this.searchText.trim();
    this.router.navigate(['/search'], { queryParams: query ? { query } : {} });
  }

  useExample(example: string): void {
    this.searchText = example;
    this.onSearch();
  }
}
