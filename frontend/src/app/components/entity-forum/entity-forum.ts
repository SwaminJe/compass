import { Component, Input, OnChanges, SimpleChanges, computed, signal } from '@angular/core';
import { NgTemplateOutlet } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Observable } from 'rxjs';
import { NodeSelection } from '../flowchart-graph/flowchart-graph';
import { ReportModal } from '../report-modal/report-modal';
import { ConfirmModal } from '../confirm-modal/confirm-modal';
import { EntityAvatar } from '../entity-avatar/entity-avatar';
import {
  ForumMessageResponse,
  ForumService,
  ForumThreadSummary,
} from '../../services/forum';
import {
  CompanyCardResponse,
  EntityCardService,
  SchoolCardResponse,
} from '../../services/entity-card';
import { TokenService } from '../../services/token';

const TITLE_MAX_LENGTH = 150;
const CONTENT_MAX_LENGTH = 2000;

const MODERATION_NOTICE =
  'Votre publication est en cours de modération et apparaîtra une fois validée.';

function errorMessage(err: HttpErrorResponse, fallback: string): string {
  switch (err.status) {
    case 401:
      return 'Votre session a expiré, reconnectez-vous.';
    case 403:
      return "Vous n'avez pas les droits pour effectuer cette action (compte inscrit requis).";
    case 404:
      return "Ce contenu n'existe plus.";
    default:
      return fallback;
  }
}

@Component({
  selector: 'app-entity-forum',
  imports: [NgTemplateOutlet, ReportModal, ConfirmModal, EntityAvatar],
  templateUrl: './entity-forum.html',
})
export class EntityForum implements OnChanges {
  @Input({ required: true }) selection!: NodeSelection;

  readonly titleMaxLength = TITLE_MAX_LENGTH;
  readonly contentMaxLength = CONTENT_MAX_LENGTH;

  entityName = signal('');
  entityImage = signal<string | null>(null);
  notice = signal<string | null>(null);

  threads = signal<ForumThreadSummary[]>([]);
  threadsLoading = signal(false);
  threadsError = signal<string | null>(null);
  threadQuery = signal('');
  filteredThreads = computed(() => {
    const query = this.threadQuery().trim().toLowerCase();
    return query
      ? this.threads().filter((thread) => thread.title.toLowerCase().includes(query))
      : this.threads();
  });

  composerOpen = signal(false);
  newTitle = signal('');
  newContent = signal('');
  newAnonymous = signal(false);
  creating = signal(false);
  createError = signal<string | null>(null);

  activeThread = signal<ForumThreadSummary | null>(null);
  messages = signal<ForumMessageResponse[]>([]);
  messagesLoading = signal(false);
  messagesError = signal<string | null>(null);
  firstMessage = computed(() => this.messages().find((message) => message.isFirst) ?? null);
  replies = computed(() => this.messages().filter((message) => !message.isFirst));

  replyContent = signal('');
  replyAnonymous = signal(false);
  replying = signal(false);
  replyError = signal<string | null>(null);

  editingId = signal<string | null>(null);
  editingFirst = computed(() => {
    const first = this.firstMessage();
    return !!first && this.editingId() === first.id;
  });
  editTitle = signal('');
  editContent = signal('');
  saving = signal(false);
  actionError = signal<string | null>(null);

  pendingDelete = signal<ForumMessageResponse | null>(null);
  deleting = signal(false);
  deleteError = signal<string | null>(null);

  reportTargetId = signal<string | null>(null);

  constructor(
    private forumService: ForumService,
    private entityCardService: EntityCardService,
    private tokenService: TokenService,
  ) {}

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['selection'] && this.selection) {
      this.reset();
      this.loadEntityName();
      this.loadThreads();
    }
  }

  get isCompany(): boolean {
    return this.selection.type === 'COMPANY';
  }

  isLoggedIn(): boolean {
    return this.tokenService.isLoggedIn();
  }

  // Anonymous posts come back with userId "anonymous", so their author
  // cannot be recognised here: they are managed from the profile page.
  isMine(userId: string): boolean {
    const uid = this.tokenService.getUid();
    return !!uid && userId === uid;
  }

  formatDate(value: string): string {
    const date = new Date(value);
    if (Number.isNaN(date.getTime())) {
      return '';
    }
    return date.toLocaleDateString('fr-FR', {
      day: 'numeric',
      month: 'short',
      year: 'numeric',
      hour: '2-digit',
      minute: '2-digit',
    });
  }

  initial(name: string): string {
    return (name || '?').trim().charAt(0).toUpperCase();
  }

  // --- Threads ---------------------------------------------------------------

  private reset(): void {
    this.notice.set(null);
    this.threads.set([]);
    this.threadQuery.set('');
    this.closeComposer();
    this.closeThread();
  }

  private loadEntityName(): void {
    this.entityName.set('');
    this.entityImage.set(null);
    const request$: Observable<SchoolCardResponse | CompanyCardResponse> = this.isCompany
      ? this.entityCardService.getCompanyCard(this.selection.id)
      : this.entityCardService.getSchoolCard(this.selection.id);
    request$.subscribe({
      next: (entity) => {
        this.entityName.set(entity.name);
        this.entityImage.set(entity.image);
      },
      error: (err) => console.error('Failed to load entity:', err),
    });
  }

  loadThreads(): void {
    this.threadsLoading.set(true);
    this.threadsError.set(null);
    this.forumService.getThreads(this.selection.type, this.selection.id).subscribe({
      next: (threads) => {
        this.threads.set(threads);
        this.threadsLoading.set(false);
      },
      error: (err: HttpErrorResponse) => {
        this.threadsError.set(errorMessage(err, 'Impossible de charger le forum.'));
        this.threadsLoading.set(false);
      },
    });
  }

  openComposer(): void {
    this.notice.set(null);
    this.composerOpen.set(true);
  }

  closeComposer(): void {
    this.composerOpen.set(false);
    this.newTitle.set('');
    this.newContent.set('');
    this.newAnonymous.set(false);
    this.createError.set(null);
  }

  get canCreate(): boolean {
    return !this.creating() && !!this.newTitle().trim() && !!this.newContent().trim();
  }

  createThread(): void {
    if (!this.canCreate) {
      return;
    }
    this.creating.set(true);
    this.createError.set(null);
    this.forumService
      .createThread(this.selection.type, this.selection.id, {
        title: this.newTitle().trim(),
        content: this.newContent().trim(),
        anonymous: this.newAnonymous(),
      })
      .subscribe({
        next: (thread) => {
          this.creating.set(false);
          this.closeComposer();
          this.refreshThreadsAfterCreate(thread.id);
        },
        error: (err: HttpErrorResponse) => {
          this.creating.set(false);
          this.createError.set(errorMessage(err, 'La création de la discussion a échoué.'));
        },
      });
  }

  // A new thread only shows up once moderation marks it visible, so open it
  // when it is listed and tell the user it is pending otherwise.
  private refreshThreadsAfterCreate(threadId: string): void {
    this.forumService.getThreads(this.selection.type, this.selection.id).subscribe({
      next: (threads) => {
        this.threads.set(threads);
        const created = threads.find((thread) => thread.id === threadId);
        if (created) {
          this.openThread(created);
        } else {
          this.notice.set(MODERATION_NOTICE);
        }
      },
      error: () => this.loadThreads(),
    });
  }

  openThread(thread: ForumThreadSummary): void {
    this.activeThread.set(thread);
    this.messages.set([]);
    this.replyContent.set('');
    this.replyAnonymous.set(false);
    this.replyError.set(null);
    this.actionError.set(null);
    this.cancelEdit();
    this.loadMessages();
  }

  closeThread(): void {
    this.activeThread.set(null);
    this.messages.set([]);
    this.messagesError.set(null);
    this.cancelEdit();
  }

  backToThreads(): void {
    this.closeThread();
    this.loadThreads();
  }

  // --- Messages --------------------------------------------------------------

  private loadMessages(onLoaded?: (messages: ForumMessageResponse[]) => void): void {
    const thread = this.activeThread();
    if (!thread) {
      return;
    }
    this.messagesLoading.set(true);
    this.messagesError.set(null);
    this.forumService.getMessages(thread.id).subscribe({
      next: (messages) => {
        this.messages.set(messages);
        this.messagesLoading.set(false);
        onLoaded?.(messages);
      },
      error: (err: HttpErrorResponse) => {
        this.messagesError.set(errorMessage(err, 'Impossible de charger les messages.'));
        this.messagesLoading.set(false);
      },
    });
  }

  get canReply(): boolean {
    return !this.replying() && !!this.replyContent().trim();
  }

  sendReply(): void {
    const thread = this.activeThread();
    if (!thread || !this.canReply) {
      return;
    }
    this.replying.set(true);
    this.replyError.set(null);
    this.notice.set(null);
    this.forumService
      .createMessage(thread.id, {
        content: this.replyContent().trim(),
        anonymous: this.replyAnonymous(),
      })
      .subscribe({
        next: (message) => {
          this.replying.set(false);
          this.replyContent.set('');
          this.replyAnonymous.set(false);
          this.loadMessages((messages) => {
            if (!messages.some((m) => m.id === message.id)) {
              this.notice.set(MODERATION_NOTICE);
            }
          });
        },
        error: (err: HttpErrorResponse) => {
          this.replying.set(false);
          this.replyError.set(errorMessage(err, "L'envoi du message a échoué."));
        },
      });
  }

  startEdit(message: ForumMessageResponse): void {
    this.actionError.set(null);
    this.editingId.set(message.id);
    this.editContent.set(message.content);
    this.editTitle.set(message.isFirst ? (this.activeThread()?.title ?? '') : '');
  }

  cancelEdit(): void {
    this.editingId.set(null);
    this.editTitle.set('');
    this.editContent.set('');
    this.saving.set(false);
  }

  saveEdit(message: ForumMessageResponse): void {
    const thread = this.activeThread();
    const content = this.editContent().trim();
    const title = this.editTitle().trim();
    if (!thread || !content || (message.isFirst && !title)) {
      return;
    }
    this.saving.set(true);
    this.actionError.set(null);
    // The opening message is edited through its thread so the title can change too.
    const request$: Observable<unknown> = message.isFirst
      ? this.forumService.updateThread(thread.id, { title, content })
      : this.forumService.updateMessage(message.id, { content });
    request$.subscribe({
      next: () => {
        if (message.isFirst) {
          this.activeThread.set({ ...thread, title });
        }
        this.cancelEdit();
        this.loadMessages();
      },
      error: (err: HttpErrorResponse) => {
        this.saving.set(false);
        this.actionError.set(errorMessage(err, 'La modification a échoué.'));
      },
    });
  }

  // Deleting the opening message deletes the whole thread: the backend refuses
  // to delete it on its own.
  askDelete(message: ForumMessageResponse): void {
    this.deleteError.set(null);
    this.pendingDelete.set(message);
  }

  cancelDelete(): void {
    this.pendingDelete.set(null);
    this.deleteError.set(null);
  }

  confirmDelete(): void {
    const message = this.pendingDelete();
    const thread = this.activeThread();
    if (!message || !thread) {
      return;
    }
    this.deleting.set(true);
    this.deleteError.set(null);
    const request$ = message.isFirst
      ? this.forumService.deleteThread(thread.id)
      : this.forumService.deleteMessage(message.id);
    request$.subscribe({
      next: () => {
        this.deleting.set(false);
        this.pendingDelete.set(null);
        if (message.isFirst) {
          this.backToThreads();
        } else {
          this.loadMessages();
        }
      },
      error: (err: HttpErrorResponse) => {
        this.deleting.set(false);
        this.deleteError.set(errorMessage(err, 'La suppression a échoué.'));
      },
    });
  }

  openReport(message: ForumMessageResponse): void {
    this.reportTargetId.set(message.id);
  }

  closeReport(): void {
    this.reportTargetId.set(null);
  }
}
