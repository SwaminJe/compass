import { Component, OnInit, signal } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { Header } from '../../components/header/header';
import { FlowchartGraph, NodeSelection } from '../../components/flowchart-graph/flowchart-graph';
import { EntityCard } from '../../components/entity-card/entity-card';
import { EntityList } from '../../components/entity-list/entity-list';
import { ReviewModal } from '../../components/review-modal/review-modal';

type ViewState = 'graph' | 'list';

@Component({
  selector: 'app-home',
  imports: [Header, FlowchartGraph, EntityCard, EntityList, ReviewModal],
  templateUrl: './home.html',
  styleUrl: './home.css',
})
export class Home implements OnInit {
  searchQueryText = signal('');
  graphCenter = signal<NodeSelection | null>(null);
  selectedEntity = signal<NodeSelection | null>(null);
  reviewTarget = signal<NodeSelection | null>(null);
  viewMode = signal<ViewState>('list');

  constructor(private route: ActivatedRoute) {}

  ngOnInit(): void {
    const q = this.route.snapshot.queryParamMap.get('q');
    if (q) {
      this.searchQueryText.set(q);
      this.viewMode.set('list');
    }
  }

  onSearchTextChange(text: string): void {
    this.searchQueryText.set(text);
  }

  onNodeSelected(selection: NodeSelection): void {
    this.selectedEntity.set(selection);
  }

  onListCardSelected(selection: NodeSelection): void {
    this.viewMode.set('graph');
    this.selectedEntity.set(null);
    this.graphCenter.set(selection);
    this.selectedEntity.set(selection);
  }

  goBackToList(): void {
    this.viewMode.set('list');
    this.selectedEntity.set(null);
  }

  closeEntityCard(): void {
    this.selectedEntity.set(null);
  }

  openReviewModal(selection: NodeSelection): void {
    this.reviewTarget.set(selection);
  }

  closeReviewModal(): void {
    this.reviewTarget.set(null);
  }
}
