import {
  Component,
  EventEmitter,
  Inject,
  OnDestroy,
  OnInit,
  Output,
  PLATFORM_ID,
  computed,
  signal,
} from '@angular/core';
import { isPlatformBrowser } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Subject, Subscription, debounceTime, distinctUntilChanged } from 'rxjs';
import {
  BackofficeEntitiesService,
  AdminEntityRecord,
  adminErrorMessage,
} from '../../services/backoffice-entities';

const PAGE_SIZE = 10;

@Component({
  selector: 'app-entity-admin-table',
  imports: [FormsModule],
  templateUrl: './entity-admin-table.html',
  styleUrl: './entity-admin-table.css',
})
export class EntityAdminTable implements OnInit, OnDestroy {
  @Output() addRequested = new EventEmitter<void>();
  @Output() editRequested = new EventEmitter<AdminEntityRecord>();

  searchQuery = signal('');
  currentPage = signal(1);
  readonly pageSize = PAGE_SIZE;

  results = signal<AdminEntityRecord[]>([]);
  totalCount = signal(0);
  loading = signal(false);
  errorMessage = signal<string | null>(null);
  busyId = signal<string | null>(null);

  totalPages = computed(() => Math.max(1, Math.ceil(this.totalCount() / this.pageSize)));
  pageNumbers = computed(() => Array.from({ length: this.totalPages() }, (_, i) => i + 1));

  private search$ = new Subject<string>();
  private searchSub?: Subscription;
  private loadSub?: Subscription;

  constructor(
    protected entitiesService: BackofficeEntitiesService,
    @Inject(PLATFORM_ID) private platformId: object,
  ) {}

  ngOnInit(): void {
    if (!isPlatformBrowser(this.platformId)) {
      return;
    }
    this.searchSub = this.search$.pipe(debounceTime(300), distinctUntilChanged()).subscribe(() => {
      this.currentPage.set(1);
      this.load();
    });
    this.load();
  }

  ngOnDestroy(): void {
    this.searchSub?.unsubscribe();
    this.loadSub?.unsubscribe();
  }

  reload(): void {
    this.load();
  }

  onSearchChange(value: string): void {
    this.searchQuery.set(value);
    this.search$.next(value.trim());
  }

  goToPage(page: number): void {
    const clamped = Math.min(Math.max(1, page), this.totalPages());
    if (clamped === this.currentPage()) {
      return;
    }
    this.currentPage.set(clamped);
    this.load();
  }

  onAdd(): void {
    this.addRequested.emit();
  }

  onEdit(record: AdminEntityRecord): void {
    this.editRequested.emit(record);
  }

  onDelete(record: AdminEntityRecord): void {
    const confirmed = confirm(
      `Supprimer ${record.name} ? Tous ses avis seront aussi supprimes. Cette action est definitive.`,
    );
    if (!confirmed) {
      return;
    }
    this.busyId.set(record.id);
    this.errorMessage.set(null);
    this.entitiesService.remove(record).subscribe({
      next: () => {
        this.busyId.set(null);
        this.load();
      },
      error: (err) => {
        this.busyId.set(null);
        this.errorMessage.set(adminErrorMessage(err, 'La suppression a echoue.'));
      },
    });
  }

  typeLabel(record: AdminEntityRecord): string {
    return record.type === 'COMPANY' ? 'Entreprise' : 'Ecole';
  }

  private load(): void {
    this.loadSub?.unsubscribe();
    this.loading.set(true);
    this.errorMessage.set(null);

    this.loadSub = this.entitiesService
      .list(this.searchQuery(), this.currentPage() - 1, this.pageSize)
      .subscribe({
        next: (page) => {
          this.loading.set(false);
          this.totalCount.set(page.totalCount);
          if (page.items.length === 0 && this.currentPage() > 1) {
            this.currentPage.set(this.totalPages());
            this.load();
            return;
          }
          this.results.set(page.items);
        },
        error: (err) => {
          this.loading.set(false);
          this.results.set([]);
          this.errorMessage.set(
            adminErrorMessage(err, 'Impossible de charger les ecoles et entreprises.'),
          );
        },
      });
  }
}
