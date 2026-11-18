import { environment } from '../../environments/environment';
import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';
import { AccountResponse, ProfileUpdate, UserProfile } from '../models/profile.models';
import { TokenService } from './token';

@Injectable({
  providedIn: 'root',
})
export class ProfileService {
  private baseUrl = environment.api.core;
  private authUrl = environment.api.auth;

  constructor(
    private http: HttpClient,
    private tokenService: TokenService,
  ) {}

  private authHeaders(): HttpHeaders {
    const token = this.tokenService.getToken();
    return token ? new HttpHeaders({ Authorization: `Bearer ${token}` }) : new HttpHeaders();
  }

  getProfile(uid: string): Observable<UserProfile> {
    return this.http.get<UserProfile>(`${this.baseUrl}/profile/${uid}`, {
      headers: this.authHeaders(),
    });
  }

  /** Updates the logged-in user's own profile (Authentication service). */
  updateMyProfile(update: ProfileUpdate): Observable<AccountResponse> {
    return this.http.put<AccountResponse>(`${this.authUrl}/users/me`, update, {
      headers: this.authHeaders(),
    });
  }

  toggleReviewAnonymous(uid: string, reviewId: string): Observable<void> {
    return this.http.patch<void>(
      `${this.baseUrl}/profile/${uid}/reviews/${reviewId}`,
      {},
      { headers: this.authHeaders() },
    );
  }

  deleteReview(uid: string, reviewId: string): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/profile/${uid}/reviews/${reviewId}`, {
      headers: this.authHeaders(),
    });
  }

  toggleMessageAnonymous(uid: string, messageId: string): Observable<void> {
    return this.http.patch<void>(
      `${this.baseUrl}/profile/${uid}/messages/${messageId}`,
      {},
      { headers: this.authHeaders() },
    );
  }

  deleteMessage(uid: string, messageId: string): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/profile/${uid}/messages/${messageId}`, {
      headers: this.authHeaders(),
    });
  }
}
