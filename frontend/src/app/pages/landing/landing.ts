import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-landing',
  standalone: true,
  imports: [FormsModule],
  templateUrl: './landing.html',
  styleUrl: './landing.css',
})
export class Landing {
  searchText = '';
  readonly examples = ['Epita', 'Capgemini', 'Airbus', 'Mines'];

  constructor(private router: Router) {}

  onLogin(): void {
    this.router.navigate(['/auth']);
  }

  onSearch(): void {
    const query = this.searchText.trim();
    this.router.navigate(['/'], { queryParams: query ? { query } : {} });
  }

  useExample(example: string): void {
    this.searchText = example;
    this.onSearch();
  }
}
