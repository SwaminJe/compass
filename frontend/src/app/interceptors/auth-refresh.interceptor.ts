import { HttpErrorResponse, HttpInterceptorFn, HttpRequest } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, of, switchMap, throwError } from 'rxjs';
import { SessionService } from '../services/session';
import { TokenService } from '../services/token';

// Endpoints that issue tokens: they never carry a session worth refreshing.
const AUTH_ENDPOINTS = [
  '/users/login',
  '/users/register',
  '/users/refresh',
  '/users/anonymous',
  '/users/reset-password',
];

function isAuthEndpoint(req: HttpRequest<unknown>): boolean {
  return AUTH_ENDPOINTS.some((path) => req.url.includes(path));
}

// Keeps authenticated calls working past the one-hour Firebase token lifetime:
// refreshes the token just before it expires, and once more on a 401.
export const authRefreshInterceptor: HttpInterceptorFn = (req, next) => {
  if (!req.headers.has('Authorization') || isAuthEndpoint(req)) {
    return next(req);
  }
  const tokenService = inject(TokenService);
  const session = inject(SessionService);

  const withToken = (token: string | null) =>
    token ? req.clone({ setHeaders: { Authorization: `Bearer ${token}` } }) : req;

  const canRefresh = () => !!tokenService.getRefreshToken();

  const token$ =
    tokenService.isTokenExpiring() && canRefresh()
      ? session.refresh().pipe(catchError(() => of(tokenService.getToken())))
      : of(tokenService.getToken());

  return token$.pipe(
    switchMap((token) => next(withToken(token))),
    catchError((err: unknown) => {
      if (!(err instanceof HttpErrorResponse) || err.status !== 401 || !canRefresh()) {
        return throwError(() => err);
      }
      return session.refresh().pipe(
        catchError(() => throwError(() => err)),
        switchMap((token) => next(withToken(token))),
      );
    }),
  );
};
