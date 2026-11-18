import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { EMPTY, Observable, expand, map, reduce } from 'rxjs';
import { environment } from '../../environments/environment';
import { TokenService } from './token';
import { AiDecision, ModerationStats } from './backoffice-reviews';

export interface ForumModerationMessage {
  id: string;
  title: string;
  content: string;
  authorName: string;
  authorId: string | null;
  authorBanned: boolean;
  reportCount: number;
  establishmentName: string | null;
  isFirst: boolean;
  aiReason: string | null;
  aiDecision: AiDecision | null;
  reportReasons: string[];
}

interface ModeratedForumMessageDto {
  id: string;
  content: string;
  authorName: string;
  authorId: string | null;
  authorBanned: boolean;
  reportCount: number;
  establishmentName: string | null;
  threadTitle: string;
  isFirst: boolean;
  aiReason: string | null;
  aiDecision: AiDecision | null;
  reportReasons: string[] | null;
}

interface PagedModeratedForumMessageDto {
  items: ModeratedForumMessageDto[];
  hasNext: boolean;
}

interface LoadedPage {
  index: number;
  response: PagedModeratedForumMessageDto;
}

// toutes les pages sont chargees : a revoir si le back ajoute un total et un filtre signale / non signale
const PAGE_SIZE = 500;

@Injectable({
  providedIn: 'root',
})
export class BackofficeForumService {
  private baseUrl = environment.api.core;

  constructor(
    private http: HttpClient,
    private tokenService: TokenService,
  ) {}

  getPending(): Observable<ForumModerationMessage[]> {
    return this.fetchAll('pending');
  }

  getRejected(): Observable<ForumModerationMessage[]> {
    return this.fetchAll('rejected');
  }

  private fetchAll(list: 'pending' | 'rejected'): Observable<ForumModerationMessage[]> {
    return this.fetchPage(list, 0).pipe(
      expand((page) => (page.response.hasNext ? this.fetchPage(list, page.index + 1) : EMPTY)),
      reduce(
        (all, page) => all.concat(page.response.items.map((dto) => this.toMessage(dto))),
        [] as ForumModerationMessage[],
      ),
    );
  }

  getStats(): Observable<ModerationStats> {
    return this.http.get<ModerationStats>(`${this.baseUrl}/forum/messages/stats`, {
      headers: this.authHeaders(),
    });
  }

  approve(id: string): Observable<void> {
    return this.http.patch<void>(
      `${this.baseUrl}/forum/messages/${id}/status`,
      { status: 'visible' },
      { headers: this.authHeaders() },
    );
  }

  reject(id: string, reason: string | null): Observable<void> {
    return this.http.patch<void>(
      `${this.baseUrl}/forum/messages/${id}/status`,
      { status: 'rejected', reason },
      { headers: this.authHeaders() },
    );
  }

  private fetchPage(list: 'pending' | 'rejected', index: number): Observable<LoadedPage> {
    return this.http
      .get<PagedModeratedForumMessageDto>(`${this.baseUrl}/forum/messages/${list}`, {
        headers: this.authHeaders(),
        params: { page: `${index}`, size: `${PAGE_SIZE}` },
      })
      .pipe(map((response) => ({ index, response })));
  }

  private toMessage(dto: ModeratedForumMessageDto): ForumModerationMessage {
    return {
      id: dto.id,
      title: dto.threadTitle,
      content: dto.content,
      authorName: dto.authorName,
      authorId: dto.authorId,
      authorBanned: dto.authorBanned,
      reportCount: dto.reportCount,
      establishmentName: dto.establishmentName,
      isFirst: dto.isFirst,
      aiReason: dto.aiReason,
      aiDecision: dto.aiDecision,
      reportReasons: dto.reportReasons ?? [],
    };
  }

  private authHeaders(): HttpHeaders {
    const token = this.tokenService.getToken();
    return token ? new HttpHeaders({ Authorization: `Bearer ${token}` }) : new HttpHeaders();
  }
}
