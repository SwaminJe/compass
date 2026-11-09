import {
  Component,
  EventEmitter,
  Input,
  OnChanges,
  Output,
  SimpleChanges,
  computed,
  signal,
} from '@angular/core';
import { RouterLink } from '@angular/router';
import { Observable, catchError, of } from 'rxjs';
import { NodeSelection } from '../flowchart-graph/flowchart-graph';
import {
  CompanyDetailResponse,
  EntityCardService,
  SchoolDetailResponse,
} from '../../services/entity-card';
import { ForumService, ForumThreadSummary } from '../../services/forum';
import { GraphEntityService, SendsInternsResponse } from '../../services/graph-entity';
import { FavoriteService } from '../../services/favorite';
import { TokenService } from '../../services/token';
import { EntityAvatar } from '../entity-avatar/entity-avatar';
import { EntityBanner } from '../entity-banner/entity-banner';
import { StarDisplay } from '../star-display/star-display';

interface SubRating {
  label: string;
  value: number;
}

interface GraphLink {
  id: string;
  name: string;
  weight: number;
}

const PREVIEW_COUNT = 3;
const LINK_COUNT = 8;

@Component({
  selector: 'app-entity-details',
  imports: [RouterLink, EntityAvatar, EntityBanner, StarDisplay],
  templateUrl: './entity-details.html',
})
export class EntityDetails implements OnChanges {
  @Input({ required: true }) selection!: NodeSelection;
  @Input() refreshKey = 0;
  @Output() addReview = new EventEmitter<void>();
  @Output() openTab = new EventEmitter<'reviews' | 'forum'>();
  @Output() entitySelected = new EventEmitter<NodeSelection>();

  entity = signal<SchoolDetailResponse | CompanyDetailResponse | null>(null);
  loading = signal(false);
  error = signal<string | null>(null);

  threads = signal<ForumThreadSummary[]>([]);
  links = signal<GraphLink[]>([]);

  latestReviews = computed(() => (this.entity()?.reviews ?? []).slice(0, PREVIEW_COUNT));
  topThreads = computed(() =>
    [...this.threads()].sort((a, b) => b.messageCount - a.messageCount).slice(0, PREVIEW_COUNT),
  );

  constructor(
    private entityCardService: EntityCardService,
    private forumService: ForumService,
    private graphService: GraphEntityService,
    private favoriteService: FavoriteService,
    private tokenService: TokenService,
  ) {}

  ngOnChanges(changes: SimpleChanges): void {
    if ((changes['selection'] || changes['refreshKey']) && this.selection) {
      this.load(!!changes['selection']);
    }
  }

  get isCompany(): boolean {
    return this.selection.type === 'COMPANY';
  }

  isLoggedIn(): boolean {
    return this.tokenService.loggedIn();
  }

  isFavorite(): boolean {
    return this.favoriteService.isFavorite(this.selection);
  }

  toggleFavorite(): void {
    this.favoriteService.toggleFavorite(this.selection);
  }

  load(reset = true): void {
    if (reset) {
      this.entity.set(null);
      this.threads.set([]);
      this.links.set([]);
    }
    this.loading.set(true);
    this.error.set(null);
    const { id } = this.selection;
    const detail$: Observable<SchoolDetailResponse | CompanyDetailResponse> = this.isCompany
      ? this.entityCardService.getCompanyDetail(id)
      : this.entityCardService.getSchoolDetail(id);
    detail$.subscribe({
      next: (entity) => {
        this.entity.set(entity);
        this.loading.set(false);
      },
      error: (err) => {
        this.loading.set(false);
        this.error.set(
          err.status === 404 ? "Cette fiche n'existe plus." : 'Impossible de charger la fiche.',
        );
      },
    });

    this.forumService
      .getThreads(this.selection.type, id)
      .pipe(catchError(() => of([])))
      .subscribe((threads) => this.threads.set(threads));

    const links$ = this.isCompany
      ? this.graphService.getCompanyLinks(id)
      : this.graphService.getSchoolLinks(id);
    links$.pipe(catchError(() => of([] as SendsInternsResponse[]))).subscribe((links) =>
      this.links.set(
        links
          .map((link) =>
            this.isCompany
              ? { id: link.schoolId, name: link.schoolName, weight: link.weight }
              : { id: link.companyId, name: link.companyName, weight: link.weight },
          )
          .sort((a, b) => b.weight - a.weight)
          .slice(0, LINK_COUNT),
      ),
    );
  }

  selectLink(link: GraphLink): void {
    this.entitySelected.emit({ type: this.isCompany ? 'SCHOOL' : 'COMPANY', id: link.id });
  }

  domains(entity: SchoolDetailResponse | CompanyDetailResponse): string[] {
    if (this.isCompany) {
      const sector = (entity as CompanyDetailResponse).sector;
      return sector ? [sector] : [];
    }
    return (entity as SchoolDetailResponse).domains ?? [];
  }

  subRatings(entity: SchoolDetailResponse | CompanyDetailResponse): SubRating[] {
    if (this.isCompany) {
      const company = entity as CompanyDetailResponse;
      return [
        { label: 'Ambiance', value: company.ratingAtmosphere },
        { label: 'Encadrement', value: company.ratingSupervision },
        { label: 'Missions', value: company.ratingTasks },
      ];
    }
    const school = entity as SchoolDetailResponse;
    return [
      { label: 'Cours', value: school.ratingCourses },
      { label: 'Insertion professionnelle', value: school.ratingJobMarket },
      { label: 'Enseignement', value: school.ratingTeaching },
      { label: 'Charge de travail', value: school.ratingWorkload },
      { label: 'Corps enseignant', value: school.ratingFaculty },
    ];
  }

  authorName(displayName: string): string {
    return !displayName || displayName === 'Anonymous' ? 'Anonyme' : displayName;
  }
}
