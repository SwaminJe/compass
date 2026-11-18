import { Component, OnInit, ViewChild, computed, signal } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { Observable, Subscription, forkJoin } from 'rxjs';
import { Header } from '../../components/header/header';
import { EntityAdminTable } from '../../components/entity-admin-table/entity-admin-table';
import {
  EntityFormModal,
  EntityFormSaveEvent,
} from '../../components/entity-form-modal/entity-form-modal';
import {
  ModerationItem,
  ReviewModerationList,
  ReviewRejectEvent,
} from '../../components/review-moderation-list/review-moderation-list';
import { ConfirmModal } from '../../components/confirm-modal/confirm-modal';
import { BannedUsersTable } from '../../components/banned-users-table/banned-users-table';
import { SegmentedSwitch, SwitchOption } from '../../components/segmented-switch/segmented-switch';
import {
  BackofficeEntitiesService,
  AdminEntityRecord,
  adminErrorMessage,
} from '../../services/backoffice-entities';
import {
  BackofficeReviewsService,
  ModerationStats,
  PendingReview,
} from '../../services/backoffice-reviews';
import { BackofficeForumService, ForumModerationMessage } from '../../services/backoffice-forum';
import { BackofficeUsersService } from '../../services/backoffice-users';
import { TokenService } from '../../services/token';

type BackofficeTab = 'ia' | 'user' | 'rejected' | 'entities';
type RejectedSource = 'ai' | 'reports' | 'admin';

function rejectedSourceOf(item: ModerationItem & { aiDecision: string | null }): RejectedSource {
  if (item.aiDecision === 'rejete') {
    return 'ai';
  }
  return item.reportCount > 0 ? 'reports' : 'admin';
}

function banErrorMessage(err: unknown): string {
  if (err instanceof HttpErrorResponse) {
    if (err.status === 400) {
      return 'Tu ne peux pas bannir ton propre compte.';
    }
    if (err.status === 409) {
      return 'Un compte admin ne peut pas etre banni.';
    }
  }
  return adminErrorMessage(err, 'Le bannissement a echoue.');
}

function formatDuration(seconds: number): string {
  if (seconds < 60) {
    return `${Math.round(seconds)}s`;
  }
  if (seconds < 3600) {
    return `${Math.round(seconds / 60)} min`;
  }
  return `${Math.round(seconds / 3600)}h`;
}

function averageTime(stats: ModerationStats[], pick: (s: ModerationStats) => number): string {
  const times = stats.map(pick).filter((t) => t > 0);
  if (times.length === 0) {
    return '-';
  }
  return formatDuration(times.reduce((sum, t) => sum + t, 0) / times.length);
}

@Component({
  selector: 'app-backoffice',
  imports: [
    Header,
    EntityAdminTable,
    EntityFormModal,
    ReviewModerationList,
    ConfirmModal,
    SegmentedSwitch,
    BannedUsersTable,
  ],
  templateUrl: './backoffice.html',
  styleUrl: './backoffice.css',
})
export class Backoffice implements OnInit {
  @ViewChild(EntityAdminTable) entityTable?: EntityAdminTable;
  @ViewChild(BannedUsersTable) bannedTable?: BannedUsersTable;

  activeTab = signal<BackofficeTab>('ia');

  modalOpen = signal(false);
  modalMode = signal<'add' | 'edit'>('add');
  editingRecord = signal<AdminEntityRecord | null>(null);
  saving = signal(false);
  saveError = signal<string | null>(null);

  pendingReviews = signal<PendingReview[]>([]);
  rejectedReviews = signal<PendingReview[]>([]);
  pendingForum = signal<ForumModerationMessage[]>([]);
  rejectedForum = signal<ForumModerationMessage[]>([]);
  reviewsLoading = signal(false);
  reviewsLoaded = signal(false);
  reviewsError = signal<string | null>(null);
  reviewBusyId = signal<string | null>(null);

  banTarget = signal<ModerationItem | null>(null);
  banBusy = signal(false);
  banError = signal<string | null>(null);
  bannedAuthorIds = signal<ReadonlySet<string>>(new Set());
  currentUserId = signal<string | null>(null);

  avgDecisionTime = signal('-');
  avgAdminDecisionTime = signal('-');

  readonly rejectedSourceOptions: SwitchOption<RejectedSource>[] = [
    { value: 'ai', label: "Par l'IA" },
    { value: 'reports', label: 'Apres signalement' },
    { value: 'admin', label: 'Par un admin' },
  ];
  rejectedSource = signal<RejectedSource>('ai');
  rejectedReviewsBySource = computed(() =>
    this.rejectedReviews().filter((r) => rejectedSourceOf(r) === this.rejectedSource()),
  );
  rejectedForumBySource = computed(() =>
    this.rejectedForum().filter((m) => rejectedSourceOf(m) === this.rejectedSource()),
  );
  rejectedPosts = computed(() => this.rejectedForumBySource().filter((m) => m.isFirst));
  rejectedReplies = computed(() => this.rejectedForumBySource().filter((m) => !m.isFirst));
  rejectedSourceLabel = computed(() => {
    switch (this.rejectedSource()) {
      case 'ai':
        return "par l'IA";
      case 'reports':
        return 'apres signalement';
      default:
        return 'par un admin';
    }
  });

  iaReviews = computed(() => this.pendingReviews().filter((r) => r.reportCount === 0));
  userReviews = computed(() => this.pendingReviews().filter((r) => r.reportCount > 0));
  iaForum = computed(() => this.pendingForum().filter((m) => m.reportCount === 0));
  iaForumPosts = computed(() => this.iaForum().filter((m) => m.isFirst));
  iaForumReplies = computed(() => this.iaForum().filter((m) => !m.isFirst));
  userForum = computed(() => this.pendingForum().filter((m) => m.reportCount > 0));
  userForumPosts = computed(() => this.userForum().filter((m) => m.isFirst));
  userForumReplies = computed(() => this.userForum().filter((m) => !m.isFirst));
  pendingCount = computed(() =>
    this.reviewsLoaded() ? String(this.pendingReviews().length + this.pendingForum().length) : '-',
  );

  private reviewsSub?: Subscription;

  constructor(
    private entitiesService: BackofficeEntitiesService,
    private reviewsService: BackofficeReviewsService,
    private forumService: BackofficeForumService,
    private usersService: BackofficeUsersService,
    private tokenService: TokenService,
  ) {}

  ngOnInit(): void {
    this.currentUserId.set(this.tokenService.getUid());
    this.loadReviews();
    this.loadStats();
  }

  setTab(tab: BackofficeTab): void {
    this.activeTab.set(tab);
    if (tab !== 'entities') {
      this.loadReviews();
      this.loadStats();
    }
  }

  onApproveReview(review: PendingReview): void {
    this.moderate(
      review.id,
      this.reviewsService.approve(review.id),
      "L'approbation a echoue.",
      () => this.removeReview(review.id),
    );
  }

  onRejectReview(event: ReviewRejectEvent): void {
    const { review, reason } = event;
    this.moderate(
      review.id,
      this.reviewsService.reject(review.id, reason),
      'Le rejet a echoue.',
      () => {
        this.removeReview(review.id);
        this.rejectedReviews.update((list) => [...list, { ...review, aiReason: reason }]);
      },
    );
  }

  onUnblockReview(review: PendingReview): void {
    this.moderate(review.id, this.reviewsService.approve(review.id), 'Le deblocage a echoue.', () =>
      this.rejectedReviews.update((list) => list.filter((r) => r.id !== review.id)),
    );
  }

  onConfirmRejection(event: ReviewRejectEvent): void {
    const { review } = event;
    const reason = event.reason ?? review.aiReason;
    this.moderate(
      review.id,
      this.reviewsService.reject(review.id, reason),
      'Le refus a echoue.',
      () =>
        this.rejectedReviews.update((list) =>
          list.map((r) => (r.id === review.id ? { ...r, aiReason: reason } : r)),
        ),
    );
  }

  onApproveForum(message: ForumModerationMessage): void {
    this.moderate(
      message.id,
      this.forumService.approve(message.id),
      "L'approbation a echoue.",
      () => this.removeForumMessage(message.id),
    );
  }

  onRejectForum(event: ReviewRejectEvent<ForumModerationMessage>): void {
    const { review, reason } = event;
    this.moderate(
      review.id,
      this.forumService.reject(review.id, reason),
      'Le rejet a echoue.',
      () => {
        this.removeForumMessage(review.id);
        this.rejectedForum.update((list) => [...list, { ...review, aiReason: reason }]);
      },
    );
  }

  onUnblockForum(message: ForumModerationMessage): void {
    this.moderate(message.id, this.forumService.approve(message.id), 'Le deblocage a echoue.', () =>
      this.rejectedForum.update((list) => list.filter((m) => m.id !== message.id)),
    );
  }

  onConfirmForumRejection(event: ReviewRejectEvent<ForumModerationMessage>): void {
    const { review } = event;
    const reason = event.reason ?? review.aiReason;
    this.moderate(
      review.id,
      this.forumService.reject(review.id, reason),
      'Le refus a echoue.',
      () =>
        this.rejectedForum.update((list) =>
          list.map((m) => (m.id === review.id ? { ...m, aiReason: reason } : m)),
        ),
    );
  }

  onUnbanned(uid: string): void {
    this.bannedAuthorIds.update((ids) => {
      const next = new Set(ids);
      next.delete(uid);
      return next;
    });
  }

  onBanRequested(item: ModerationItem): void {
    this.banError.set(null);
    this.banTarget.set(item);
  }

  onBanCancelled(): void {
    if (this.banBusy()) {
      return;
    }
    this.banTarget.set(null);
  }

  onBanConfirmed(): void {
    const authorId = this.banTarget()?.authorId;
    if (!authorId) {
      return;
    }
    this.banBusy.set(true);
    this.banError.set(null);
    this.usersService.ban(authorId).subscribe({
      next: () => {
        this.banBusy.set(false);
        this.bannedAuthorIds.update((ids) => new Set(ids).add(authorId));
        this.banTarget.set(null);
        this.bannedTable?.reload();
      },
      error: (err) => {
        this.banBusy.set(false);
        this.banError.set(banErrorMessage(err));
      },
    });
  }

  banMessage(item: ModerationItem): string {
    return `${item.authorName} ne pourra plus utiliser son compte et sera prevenu par e-mail.`;
  }

  onAddRequested(): void {
    this.modalMode.set('add');
    this.editingRecord.set(null);
    this.saveError.set(null);
    this.modalOpen.set(true);
  }

  onEditRequested(record: AdminEntityRecord): void {
    this.modalMode.set('edit');
    this.editingRecord.set(record);
    this.saveError.set(null);
    this.modalOpen.set(true);
  }

  onModalClose(): void {
    if (this.saving()) {
      return;
    }
    this.modalOpen.set(false);
  }

  onModalSave(event: EntityFormSaveEvent): void {
    const request$ =
      event.mode === 'add'
        ? this.entitiesService.add(event.record)
        : event.id
          ? this.entitiesService.update(event.id, event.record)
          : null;
    if (!request$) {
      return;
    }

    this.saving.set(true);
    this.saveError.set(null);
    request$.subscribe({
      next: () => {
        this.saving.set(false);
        this.modalOpen.set(false);
        this.entityTable?.reload();
      },
      error: (err) => {
        this.saving.set(false);
        this.saveError.set(adminErrorMessage(err, "L'enregistrement a echoue."));
      },
    });
  }

  private moderate(
    id: string,
    request$: Observable<void>,
    failureMessage: string,
    onSuccess: () => void,
  ): void {
    this.reviewBusyId.set(id);
    this.reviewsError.set(null);
    request$.subscribe({
      next: () => {
        this.reviewBusyId.set(null);
        onSuccess();
        this.loadStats();
      },
      error: (err) => {
        this.reviewBusyId.set(null);
        this.reviewsError.set(adminErrorMessage(err, failureMessage));
      },
    });
  }

  private loadReviews(): void {
    this.reviewsSub?.unsubscribe();
    this.reviewsLoading.set(true);
    this.reviewsError.set(null);
    this.reviewsSub = forkJoin({
      pending: this.reviewsService.getPending(),
      rejected: this.reviewsService.getRejected(),
      forum: this.forumService.getPending(),
      rejectedForum: this.forumService.getRejected(),
    }).subscribe({
      next: ({ pending, rejected, forum, rejectedForum }) => {
        this.pendingReviews.set(pending);
        this.rejectedReviews.set(rejected);
        this.pendingForum.set(forum);
        this.rejectedForum.set(rejectedForum);
        this.reviewsLoaded.set(true);
        this.reviewsLoading.set(false);
      },
      error: (err) => {
        this.reviewsLoading.set(false);
        this.reviewsError.set(adminErrorMessage(err, 'Impossible de charger les avis.'));
      },
    });
  }

  private loadStats(): void {
    forkJoin([this.reviewsService.getStats(), this.forumService.getStats()]).subscribe({
      next: (stats) => {
        this.avgDecisionTime.set(averageTime(stats, (s) => s.averageDecisionTimeSeconds));
        this.avgAdminDecisionTime.set(averageTime(stats, (s) => s.averageAdminDecisionTimeSeconds));
      },
      error: () => {
        this.avgDecisionTime.set('-');
        this.avgAdminDecisionTime.set('-');
      },
    });
  }

  private removeReview(id: string): void {
    this.pendingReviews.update((list) => list.filter((r) => r.id !== id));
  }

  private removeForumMessage(id: string): void {
    this.pendingForum.update((list) => list.filter((m) => m.id !== id));
  }
}
