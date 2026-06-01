import { Component, Input } from '@angular/core';
import { CommonModule } from '@angular/common';
import { SchoolEntry, CompanyEntry } from '../../../../models/profile.models';

@Component({
  selector: 'app-profile-header',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './profile-header.html',
  styleUrl: './profile-header.css',
})
export class ProfileHeaderComponent {
  @Input() displayName = '';
  @Input() schools: SchoolEntry[] = [];
  @Input() companies: CompanyEntry[] = [];

  get initials(): string {
    return this.displayName
      .split(' ')
      .map((word) => word[0])
      .join('')
      .toUpperCase()
      .slice(0, 2);
  }

  get currentSchool(): SchoolEntry | null {
    return this.schools[0] ?? null;
  }

  get currentCompany(): CompanyEntry | null {
    return this.companies[0] ?? null;
  }
}
