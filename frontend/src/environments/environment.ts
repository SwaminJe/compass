// Production / default config. API calls go through the same origin as the
// page; nginx proxies each /api/<svc> prefix to the matching backend service.
export const environment = {
  production: true,
  apiAuth: '/api/auth',
  apiGraph: '/api/graph',
  apiCore: '/api/core',
  apiMod: '/api/mod',
};
