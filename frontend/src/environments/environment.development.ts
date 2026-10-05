// Local dev config. Talks directly to each backend service on localhost, so
// `ng serve` keeps working without nginx in front.
export const environment = {
  production: false,
  apiAuth: 'http://localhost:8080',
  apiGraph: 'http://localhost:8081',
  apiCore: 'http://localhost:8082',
  apiMod: 'http://localhost:8083',
};
