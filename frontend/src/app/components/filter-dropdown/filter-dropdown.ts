import { Component, Input, signal, ChangeDetectionStrategy } from '@angular/core';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-filter-dropdown',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './filter-dropdown.html',
  styleUrl: './filter-dropdown.css',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class FilterDropdown {
  @Input() title: string = 'Filter Options';
  @Input() options: string[] = ['Option 1', 'Option 2', 'Option 3'];
  
  isOpen = signal(false);
  selectedOptions = signal<Set<string>>(new Set());

  toggleOpen(): void {
    this.isOpen.update(value => !value);
  }

  toggleOption(option: string): void {
    const selected = new Set(this.selectedOptions());
    if (selected.has(option)) {
      selected.delete(option);
    } else {
      selected.add(option);
    }
    this.selectedOptions.set(selected);
  }

  isOptionSelected(option: string): boolean {
    return this.selectedOptions().has(option);
  }
}
