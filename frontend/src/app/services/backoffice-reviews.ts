import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { EMPTY, Observable, expand, map, reduce } from 'rxjs';
import { environment } from '../../environments/environment';
import { TokenService } from './token';

export type ReviewEntityType = 'school' | 'internship';

export type AiDecision = 'ok' | 'incertain' | 'rejete';

export interface ModerationStats {
  averageDecisionTimeSeconds: number;
  averageAdminDecisionTimeSeconds: number;
  aiValidatedCount: number;
  incertainValidatedCount: number;
  incertainTotalCount: number;
}

export interface PendingReview {
  id: string;
  title: string;
  content: string;
  authorName: string;
  authorId: string | null;
  authorBanned: boolean;
  reportCount: number;
  establishmentName: string | null;
  type: ReviewEntityType;
  aiReason: string | null;
  aiDecision: AiDecision | null;
  reportReasons: string[];
}

interface ModeratedReviewDto {
  id: string;
  title: string;
  content: string;
  authorName: string;
  authorId: string | null;
  authorBanned: boolean;
  reportCount: number;
  estabishementName: string | null;
  type: ReviewEntityType;
  aiReason: string | null;
  aiDecision: AiDecision | null;
  reportReasons: string[] | null;
}

interface PagedModeratedReviewDto {
  items: ModeratedReviewDto[];
  hasNext: boolean;
}

interface LoadedPage {
  index: number;
  response: PagedModeratedReviewDto;
}

const PAGE_SIZE = 500;

@Injectable({
  providedIn: 'root',
})
export class BackofficeReviewsService {
  private baseUrl = environment.api.core;

  constructor(
    private http: HttpClient,
    private tokenService: TokenService,
  ) {}

  getPending(): Observable<PendingReview[]> {
    return this.fetchAll('pending');
  }

  getRejected(): Observable<PendingReview[]> {
    return this.fetchAll('rejected');
  }

  private fetchAll(list: 'pending' | 'rejected'): Observable<PendingReview[]> {
    return this.fetchPage(list, 0).pipe(
      expand((page) => (page.response.hasNext ? this.fetchPage(list, page.index + 1) : EMPTY)),
      reduce(
        (all, page) => all.concat(page.response.items.map((dto) => this.toPendingReview(dto))),
        [] as PendingReview[],
      ),
    );
  }

  getStats(): Observable<ModerationStats> {
    return this.http.get<ModerationStats>(`${this.baseUrl}/reviews/stats`, {
      headers: this.authHeaders(),
    });
  }

  approve(id: string): Observable<void> {
    return this.http.patch<void>(
      `${this.baseUrl}/reviews/${id}`,
      { status: 'published' },
      { headers: this.authHeaders() },
    );
  }

  reject(id: string, reason: string | null): Observable<void> {
    return this.http.patch<void>(
      `${this.baseUrl}/reviews/${id}`,
      { status: 'rejected', reason },
      { headers: this.authHeaders() },
    );
  }

  private fetchPage(list: 'pending' | 'rejected', index: number): Observable<LoadedPage> {
    return this.http
      .get<PagedModeratedReviewDto>(`${this.baseUrl}/reviews/${list}`, {
        headers: this.authHeaders(),
        params: { page: `${index}`, size: `${PAGE_SIZE}` },
      })
      .pipe(map((response) => ({ index, response })));
  }

  private toPendingReview(dto: ModeratedReviewDto): PendingReview {
    return {
      id: dto.id,
      title: dto.title,
      content: dto.content,
      authorName: dto.authorName,
      authorId: dto.authorId,
      authorBanned: dto.authorBanned,
      reportCount: dto.reportCount,
      establishmentName: dto.estabishementName,
      type: dto.type,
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
