import {
  Component,
  DestroyRef,
  HostListener,
  OnInit,
  ViewChild,
  inject,
  signal,
} from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { ActivatedRoute, Params, Router } from '@angular/router';
import { EntityFilters } from '../../components/filter-drawer/filter-drawer';
import { EMPTY_FILTERS, parseFilters, serializeFilters } from '../../utils/search-url';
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
  private destroyRef = inject(DestroyRef);
  searchQueryText = signal('');
  filters = signal<EntityFilters>(EMPTY_FILTERS);
  graphCenter = signal<NodeSelection | null>(null);
  selectedEntity = signal<NodeSelection | null>(null);
  reviewTarget = signal<NodeSelection | null>(null);
  viewMode = signal<ViewState>('list');

  @ViewChild(FlowchartGraph) private graph?: FlowchartGraph;

  constructor(
    private route: ActivatedRoute,
    private router: Router,
  ) {}

  ngOnInit(): void {
    this.route.queryParamMap.pipe(takeUntilDestroyed(this.destroyRef)).subscribe((params) => {
      const query = params.get('query') ?? '';
      const rawFilters = params.get('filters');
      this.searchQueryText.set(query);
      this.filters.set(parseFilters(rawFilters));
      if (query || rawFilters) {
        this.viewMode.set('list');
      }
    });
  }

  onSearchTextChange(text: string): void {
    this.searchQueryText.set(text);
    this.updateUrl({ query: text.trim() ? text : null });
  }

  onFiltersChange(filters: EntityFilters): void {
    this.filters.set(filters);
    this.updateUrl({ filters: serializeFilters(filters) });
  }

  private updateUrl(queryParams: Params): void {
    this.router.navigate([], {
      relativeTo: this.route,
      queryParams,
      queryParamsHandling: 'merge',
      replaceUrl: true,
    });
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

  // Escape closes the review modal first; otherwise it closes the details
  // panel and recenters the graph.
  @HostListener('document:keydown.escape')
  onEscape(): void {
    if (this.reviewTarget()) {
      this.closeReviewModal();
      return;
    }
    this.closeEntityCard();
    this.graph?.resetView();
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
