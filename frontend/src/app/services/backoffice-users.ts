import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable, map } from 'rxjs';
import { environment } from '../../environments/environment';
import { TokenService } from './token';

export interface BannedUser {
  uid: string;
  email: string | null;
  displayName: string | null;
}

@Injectable({
  providedIn: 'root',
})
export class BackofficeUsersService {
  private baseUrl = `${environment.api.auth}/users`;

  constructor(
    private http: HttpClient,
    private tokenService: TokenService,
  ) {}

  ban(uid: string): Observable<void> {
    return this.http
      .patch(`${this.baseUrl}/${encodeURIComponent(uid)}/ban`, null, {
        headers: this.authHeaders(),
      })
      .pipe(map(() => undefined));
  }

  getBanned(): Observable<BannedUser[]> {
    return this.http.get<BannedUser[]>(`${this.baseUrl}/banned`, { headers: this.authHeaders() });
  }

  unban(uid: string): Observable<void> {
    return this.http
      .patch(`${this.baseUrl}/${encodeURIComponent(uid)}/unban`, null, {
        headers: this.authHeaders(),
      })
      .pipe(map(() => undefined));
  }

  private authHeaders(): HttpHeaders {
    const token = this.tokenService.getToken();
    return token ? new HttpHeaders({ Authorization: `Bearer ${token}` }) : new HttpHeaders();
  }
}
