import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';
import { TokenService } from '../services/token';

export function isAccountBannedError(err: unknown): boolean {
  return (
    err instanceof HttpErrorResponse && err.status === 403 && err.error?.code === 'ACCOUNT_BANNED'
  );
}

export const accountBannedInterceptor: HttpInterceptorFn = (req, next) => {
  const tokenService = inject(TokenService);
  const router = inject(Router);

  return next(req).pipe(
    catchError((err: unknown) => {
      if (isAccountBannedError(err)) {
        tokenService.clear();
        router.navigate(['/auth'], { queryParams: { banned: '1' } });
      }
      return throwError(() => err);
    }),
  );
};
