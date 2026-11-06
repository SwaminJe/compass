import { environment } from '../../environments/environment';
import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';
import { TokenService } from './token';

export type ForumEntityType = 'SCHOOL' | 'COMPANY';

// Anonymous threads and messages come back with userId "anonymous".
export interface ForumThreadSummary {
  id: string;
  userId: string;
  displayName: string;
  title: string;
  messageCount: number;
  anonymous: boolean;
}

export interface ForumThreadResponse {
  id: string;
  userId: string;
  displayName: string;
  schoolId: string | null;
  companyId: string | null;
  title: string;
  content: string;
  createdAt: string;
  updatedAt: string;
}

export interface ForumMessageResponse {
  id: string;
  userId: string;
  displayName: string;
  content: string;
  createdAt: string;
  isFirst: boolean;
  anonymous: boolean;
}

export interface CreateThreadRequest {
  title: string;
  content: string;
  anonymous: boolean;
}

export interface UpdateThreadRequest {
  title?: string;
  content?: string;
  anonymous?: boolean;
}

export interface MessageRequest {
  content?: string;
  anonymous?: boolean;
}

@Injectable({
  providedIn: 'root',
})
export class ForumService {
  private baseUrl = `${environment.api.core}/forum`;

  constructor(
    private http: HttpClient,
    private tokenService: TokenService,
  ) {}

  private authHeaders(): HttpHeaders {
    const token = this.tokenService.getToken();
    return token ? new HttpHeaders({ Authorization: `Bearer ${token}` }) : new HttpHeaders();
  }

  getThreads(type: ForumEntityType, entityId: string): Observable<ForumThreadSummary[]> {
    const segment = type === 'COMPANY' ? 'company' : 'school';
    return this.http.get<ForumThreadSummary[]>(`${this.baseUrl}/${segment}/${entityId}/threads`);
  }

  createThread(
    type: ForumEntityType,
    entityId: string,
    body: CreateThreadRequest,
  ): Observable<ForumThreadResponse> {
    const target = type === 'COMPANY' ? { companyId: entityId } : { schoolId: entityId };
    return this.http.post<ForumThreadResponse>(
      `${this.baseUrl}/threads`,
      { ...body, ...target },
      { headers: this.authHeaders() },
    );
  }

  updateThread(id: string, body: UpdateThreadRequest): Observable<ForumThreadResponse> {
    return this.http.patch<ForumThreadResponse>(`${this.baseUrl}/threads/${id}`, body, {
      headers: this.authHeaders(),
    });
  }

  deleteThread(id: string): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/threads/${id}`, {
      headers: this.authHeaders(),
    });
  }

  getMessages(threadId: string): Observable<ForumMessageResponse[]> {
    return this.http.get<ForumMessageResponse[]>(`${this.baseUrl}/threads/${threadId}/messages`);
  }

  createMessage(threadId: string, body: MessageRequest): Observable<ForumMessageResponse> {
    return this.http.post<ForumMessageResponse>(
      `${this.baseUrl}/threads/${threadId}/messages`,
      body,
      { headers: this.authHeaders() },
    );
  }

  updateMessage(id: string, body: MessageRequest): Observable<ForumMessageResponse> {
    return this.http.patch<ForumMessageResponse>(`${this.baseUrl}/messages/${id}`, body, {
      headers: this.authHeaders(),
    });
  }

  deleteMessage(id: string): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/messages/${id}`, {
      headers: this.authHeaders(),
    });
  }

  reportMessage(id: string, reason: string): Observable<void> {
    return this.http.post<void>(
      `${this.baseUrl}/messages/${id}/report`,
      { reason },
      { headers: this.authHeaders() },
    );
  }
}
