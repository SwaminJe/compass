import { Component, EventEmitter, Input, Output } from '@angular/core';
import { SchoolCardResponse, CompanyCardResponse, entityImageUrl } from '../../services/entity-card';
import { TokenService } from '../../services/token';
import { EntityReviewList } from '../entity-review-list/entity-review-list';

interface SubRating {
  label: string;
  value: number;
}

@Component({
  selector: 'app-entity-card-content',
  imports: [EntityReviewList],
  templateUrl: './entity-card-content.html',
  styleUrl: './entity-card-content.css',
})
export class EntityCardContent {
  @Input() entity!: SchoolCardResponse | CompanyCardResponse;
  @Input() isCompany = false;
  @Output() addReview = new EventEmitter<void>();

  readonly stars = [1, 2, 3, 4, 5];

  constructor(private tokenService: TokenService) {}

  isLoggedIn(): boolean {
    return this.tokenService.isLoggedIn();
  }

  get badgeLetter(): string {
    return this.isCompany ? 'C' : 'S';
  }

  get imageUrl(): string | null {
    return entityImageUrl(this.entity.image);
  }

  get domainLabel(): string {
    return this.isCompany ? 'Secteur' : 'Domaine';
  }

  get domainValue(): string {
    return this.isCompany
      ? (this.entity as CompanyCardResponse).sector
      : (this.entity as SchoolCardResponse).domains.join(', ');
  }

  get subRatings(): SubRating[] {
    if (this.isCompany) {
      const entity = this.entity as CompanyCardResponse;
      return [
        { label: 'Ambiance', value: entity.ratingAtmosphere },
        { label: 'Encadrement', value: entity.ratingSupervision },
        { label: 'Missions', value: entity.ratingTasks },
      ];
    }
    const entity = this.entity as SchoolCardResponse;
    return [
      { label: 'Cours', value: entity.ratingCourses },
      { label: 'Insertion professionnelle', value: entity.ratingJobMarket },
      { label: 'Enseignement', value: entity.ratingTeaching },
      { label: 'Charge de travail', value: entity.ratingWorkload },
      { label: 'Corps enseignant', value: entity.ratingFaculty },
    ];
  }

  isStarFilled(star: number, rating: number): boolean {
    return star <= Math.round(rating);
  }
}
