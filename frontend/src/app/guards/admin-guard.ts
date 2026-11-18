import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { catchError, map, of } from 'rxjs';
import { Auth } from '../services/auth';
import { TokenService } from '../services/token';
import { isAccountBannedError } from '../interceptors/account-banned.interceptor';

export const adminGuard: CanActivateFn = () => {
  const tokenService = inject(TokenService);
  const router = inject(Router);
  const auth = inject(Auth);
  const home = router.createUrlTree(['/']);

  if (!tokenService.isAdmin()) {
    return home;
  }
  return auth.me().pipe(
    map((user) => {
      tokenService.setRole(user.role);
      return user.role === 'admin' ? true : home;
    }),
    catchError((err: unknown) =>
      of(
        isAccountBannedError(err)
          ? router.createUrlTree(['/auth'], { queryParams: { banned: '1' } })
          : home,
      ),
    ),
  );
};
