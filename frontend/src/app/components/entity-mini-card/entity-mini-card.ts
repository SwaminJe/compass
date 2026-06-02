import { Component, Input } from '@angular/core';
import { SearchResponse } from '../../services/search';

@Component({
  selector: 'app-entity-mini-card',
  imports: [],
  templateUrl: './entity-mini-card.html',
  styleUrl: './entity-mini-card.css',
})
export class EntityMiniCard {
  @Input() entity!: SearchResponse;
}
