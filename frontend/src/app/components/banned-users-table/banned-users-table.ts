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
import { Subscription } from 'rxjs';
import { BackofficeUsersService, BannedUser } from '../../services/backoffice-users';
import { adminErrorMessage } from '../../services/backoffice-entities';

const PAGE_SIZE = 10;

@Component({
  selector: 'app-banned-users-table',
  imports: [FormsModule],
  templateUrl: './banned-users-table.html',
  styleUrls: ['../entity-admin-table/entity-admin-table.css', './banned-users-table.css'],
})
export class BannedUsersTable implements OnInit, OnDestroy {
  @Output() unbanned = new EventEmitter<string>();

  users = signal<BannedUser[]>([]);
  searchQuery = signal('');
  currentPage = signal(1);
  loading = signal(false);
  errorMessage = signal<string | null>(null);
  busyId = signal<string | null>(null);

  filtered = computed(() => {
    const query = this.searchQuery().trim().toLowerCase();
    if (!query) {
      return this.users();
    }
    return this.users().filter((user) =>
      [user.displayName, user.email, user.uid].some((value) =>
        value?.toLowerCase().includes(query),
      ),
    );
  });
  totalPages = computed(() => Math.max(1, Math.ceil(this.filtered().length / PAGE_SIZE)));
  activePage = computed(() => Math.min(this.currentPage(), this.totalPages()));
  pageItems = computed(() => {
    const start = (this.activePage() - 1) * PAGE_SIZE;
    return this.filtered().slice(start, start + PAGE_SIZE);
  });
  pageNumbers = computed(() => Array.from({ length: this.totalPages() }, (_, i) => i + 1));

  private loadSub?: Subscription;

  constructor(
    private usersService: BackofficeUsersService,
    @Inject(PLATFORM_ID) private platformId: object,
  ) {}

  ngOnInit(): void {
    if (isPlatformBrowser(this.platformId)) {
      this.load();
    }
  }

  ngOnDestroy(): void {
    this.loadSub?.unsubscribe();
  }

  reload(): void {
    this.load();
  }

  onSearchChange(value: string): void {
    this.searchQuery.set(value);
    this.currentPage.set(1);
  }

  goToPage(page: number): void {
    this.currentPage.set(Math.min(Math.max(1, page), this.totalPages()));
  }

  onUnban(user: BannedUser): void {
    this.busyId.set(user.uid);
    this.errorMessage.set(null);
    this.usersService.unban(user.uid).subscribe({
      next: () => {
        this.busyId.set(null);
        this.users.update((list) => list.filter((u) => u.uid !== user.uid));
        this.unbanned.emit(user.uid);
      },
      error: (err) => {
        this.busyId.set(null);
        this.errorMessage.set(adminErrorMessage(err, 'Le debannissement a echoue.'));
      },
    });
  }

  private load(): void {
    this.loadSub?.unsubscribe();
    this.loading.set(true);
    this.errorMessage.set(null);
    this.loadSub = this.usersService.getBanned().subscribe({
      next: (users) => {
        this.loading.set(false);
        this.users.set(users);
      },
      error: (err) => {
        this.loading.set(false);
        this.errorMessage.set(
          adminErrorMessage(err, 'Impossible de charger les utilisateurs bannis.'),
        );
      },
    });
  }
}
