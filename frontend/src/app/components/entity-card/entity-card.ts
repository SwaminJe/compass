import {
  Component,
  Input,
  Output,
  EventEmitter,
  OnChanges,
  SimpleChanges,
  signal,
} from '@angular/core';
import { NgClass } from '@angular/common';
import {
  GraphEntityService,
  SchoolResponse,
  CompanyResponse,
} from '../../services/graph-entity';
import { NodeSelection } from '../flowchart-graph/flowchart-graph';

interface PlaceholderReview {
  author: string;
  rating: number;
  text: string;
}

@Component({
  selector: 'app-entity-card',
  imports: [NgClass],
  templateUrl: './entity-card.html',
  styleUrl: './entity-card.css',
})
export class EntityCard implements OnChanges {
  @Input() selection!: NodeSelection;
  @Output() close = new EventEmitter<void>();

  entity = signal<SchoolResponse | CompanyResponse | null>(null);
  loading = signal(false);
  readonly stars = [1, 2, 3, 4, 5];

  // --- Placeholder content (hardcoded for now, to be replaced later) ---
  tagline: string | undefined = 'Shaping the engineers of tomorrow';
  description =
    'This is a placeholder description. It will be replaced once the backend exposes a real description field for schools and companies.';
  domain = 'Computer Science & Software Engineering';
  reviews: PlaceholderReview[] = [
    {
      author: 'Camille D.',
      rating: 5,
      text: 'Great teaching staff and strong industry connections. The projects really prepared me for my internship.',
    },
    {
      author: 'Yanis B.',
      rating: 4,
      text: 'Demanding curriculum but very rewarding. Good balance between theory and practice.',
    },
    {
      author: 'Sofia L.',
      rating: 4,
      text: 'Active student life and lots of opportunities abroad. Would recommend.',
    },
  ];

  constructor(private graphService: GraphEntityService) {}

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['selection'] && this.selection) {
      this.load();
    }
  }

  get isCompany(): boolean {
    return this.selection?.type === 'COMPANY';
  }

  get badgeLetter(): string {
    return this.isCompany ? 'C' : 'S';
  }

  get domainLabel(): string {
    return this.isCompany ? 'Industry' : 'Domain';
  }

  private load(): void {
    this.loading.set(true);
    this.entity.set(null);
    const request$ = this.isCompany
      ? this.graphService.getCompany(this.selection.id)
      : this.graphService.getSchool(this.selection.id);
    request$.subscribe({
      next: (entity) => {
        this.entity.set(entity);
        this.loading.set(false);
      },
      error: (err) => {
        console.error('Failed to load entity:', err);
        this.loading.set(false);
      },
    });
  }

  isStarFilled(star: number, rating: number): boolean {
    return star <= Math.round(rating);
  }

  onClose(): void {
    this.close.emit();
  }
}
