// Production config (default for `ng build` and the Docker image).
// Relative paths: the browser calls the same domain that served the app,
// and nginx routes /api/<service>/ to each backend. Works on any domain.
export const environment = {
  production: true,
  api: {
    auth: '/api/auth',
    graph: '/api/graph',
    core: '/api/core',
    moderation: '/api/mod',
  },
};
