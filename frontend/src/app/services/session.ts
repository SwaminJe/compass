import { Injectable } from '@angular/core';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Observable, catchError, finalize, map, shareReplay, tap, throwError } from 'rxjs';
import { environment } from '../../environments/environment';
import { LoginResponse } from './auth';
import { TokenService } from './token';

// Exchanges the stored refresh token for a new Firebase token. Concurrent
// callers share a single in-flight request.
@Injectable({
  providedIn: 'root',
})
export class SessionService {
  private readonly refreshUrl = `${environment.api.auth}/users/refresh`;
  private inFlight$: Observable<string> | null = null;

  constructor(
    private http: HttpClient,
    private tokenService: TokenService,
  ) {}

  refresh(): Observable<string> {
    if (this.inFlight$) {
      return this.inFlight$;
    }
    const refreshToken = this.tokenService.getRefreshToken();
    if (!refreshToken) {
      return throwError(() => new Error('No refresh token'));
    }
    this.inFlight$ = this.http.post<LoginResponse>(this.refreshUrl, { refreshToken }).pipe(
      tap((response) => this.tokenService.setSession(response)),
      map((response) => response.token),
      catchError((err: unknown) => {
        // The refresh token itself is invalid: the session is over. Network or
        // server errors keep the session so a later request can retry.
        if (err instanceof HttpErrorResponse && [400, 401, 403].includes(err.status)) {
          this.tokenService.clear();
        }
        return throwError(() => err);
      }),
      finalize(() => (this.inFlight$ = null)),
      shareReplay(1),
    );
    return this.inFlight$;
  }
}
