import { Component, Input, Output, EventEmitter, OnChanges, SimpleChanges, signal } from '@angular/core';
import { Observable } from 'rxjs';
import {
  EntityCardService,
  SchoolCardResponse,
  CompanyCardResponse,
} from '../../services/entity-card';
import { NodeSelection } from '../flowchart-graph/flowchart-graph';
import { EntityCardContent } from '../entity-card-content/entity-card-content';
import { EntityBanner } from '../entity-banner/entity-banner';

@Component({
  selector: 'app-entity-card',
  imports: [EntityCardContent, EntityBanner],
  templateUrl: './entity-card.html',
  styleUrl: './entity-card.css',
})
export class EntityCard implements OnChanges {
  @Input() selection!: NodeSelection;
  @Output() close = new EventEmitter<void>();
  @Output() addReview = new EventEmitter<void>();

  entity = signal<SchoolCardResponse | CompanyCardResponse | null>(null);
  loading = signal(false);

  constructor(private entityCardService: EntityCardService) {}

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['selection'] && this.selection) {
      this.load();
    }
  }

  get isCompany(): boolean {
    return this.selection?.type === 'COMPANY';
  }

  private load(): void {
    this.loading.set(true);
    this.entity.set(null);
    const request$: Observable<SchoolCardResponse | CompanyCardResponse> = this.isCompany
      ? this.entityCardService.getCompanyCard(this.selection.id)
      : this.entityCardService.getSchoolCard(this.selection.id);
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

  onClose(): void {
    this.close.emit();
  }
}
