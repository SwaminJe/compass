// Local dev config (`ng serve`): call each backend directly on its port.
export const environment = {
  production: false,
  api: {
    auth: 'http://localhost:8080',
    graph: 'http://localhost:8081',
    core: 'http://localhost:8082',
    moderation: 'http://localhost:8083',
  },
};
