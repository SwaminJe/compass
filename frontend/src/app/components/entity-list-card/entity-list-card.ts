import { Component, Input, Output, EventEmitter } from '@angular/core';
import {
  SchoolCardResponse,
  CompanyCardResponse,
  entityImageUrl,
} from '../../services/entity-card';
import { NodeSelection } from '../flowchart-graph/flowchart-graph';
import { TokenService } from '../../services/token';

interface SubRating {
  label: string;
  value: number;
}

@Component({
  selector: 'app-entity-list-card',
  imports: [],
  templateUrl: './entity-list-card.html',
  styleUrl: './entity-list-card.css',
})
export class EntityListCard {
  @Input() type!: NodeSelection['type'];
  @Input() id!: string;
  @Input() name!: string;
  @Input() card: SchoolCardResponse | CompanyCardResponse | null = null;
  @Input() loading = false;
  @Input() isFavorite = false;
  @Output() select = new EventEmitter<NodeSelection>();
  @Output() addReview = new EventEmitter<NodeSelection>();
  @Output() toggleFavorite = new EventEmitter<NodeSelection>();

  onToggleFavorite(event: Event): void {
    event.stopPropagation();
    this.toggleFavorite.emit({ type: this.type, id: this.id });
  }
  readonly stars = [1, 2, 3, 4, 5];

  constructor(private tokenService: TokenService) {}

  isLoggedIn(): boolean {
    return this.tokenService.isLoggedIn();
  }

  get isCompany(): boolean {
    return this.type === 'COMPANY';
  }

  get imageUrl(): string | null {
    return entityImageUrl(this.card?.image);
  }

  get domainValue(): string {
    if (!this.card) {
      return '';
    }
    return this.isCompany
      ? (this.card as CompanyCardResponse).sector
      : (this.card as SchoolCardResponse).domains.join(', ');
  }

  get subRatings(): SubRating[] {
    if (!this.card) {
      return [];
    }
    if (this.isCompany) {
      const card = this.card as CompanyCardResponse;
      return [
        { label: 'Ambiance', value: card.ratingAtmosphere },
        { label: 'Encadrement', value: card.ratingSupervision },
        { label: 'Missions', value: card.ratingTasks },
      ];
    }
    const card = this.card as SchoolCardResponse;
    return [
      { label: 'Cours', value: card.ratingCourses },
      { label: 'Insertion professionnelle', value: card.ratingJobMarket },
      { label: 'Enseignement', value: card.ratingTeaching },
      { label: 'Charge de travail', value: card.ratingWorkload },
      { label: 'Corps enseignant', value: card.ratingFaculty },
    ];
  }

  isStarFilled(star: number, rating: number): boolean {
    return star <= Math.round(rating);
  }

  onClick(): void {
    this.select.emit({ type: this.type, id: this.id });
  }
}
