import { HttpInterceptorFn } from '@angular/common/http';
import { inject, PLATFORM_ID } from '@angular/core';
import { isPlatformServer } from '@angular/common';

/**
 * During SSR the HttpClient runs in Node, where a relative URL like `/api/auth`
 * has no origin to resolve against and the request fails. On the server we
 * prefix such requests with an absolute base (SSR_API_BASE env var, e.g. the
 * public https origin). In the browser relative URLs resolve against the page
 * origin, so this interceptor is a no-op there.
 */
export const apiBaseInterceptor: HttpInterceptorFn = (req, next) => {
  const platformId = inject(PLATFORM_ID);
  if (isPlatformServer(platformId) && req.url.startsWith('/api')) {
    const base =
      (globalThis as { process?: { env?: Record<string, string | undefined> } }).process?.env?.[
        'SSR_API_BASE'
      ] ?? 'http://localhost';
    return next(req.clone({ url: `${base}${req.url}` }));
  }
  return next(req);
};
