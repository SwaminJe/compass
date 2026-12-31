# Compass — Frontend

Angular 20 application: standalone components, signals, zoneless change detection, Tailwind CSS 4 and D3. The user interface is in French.

← [Back to the project README](../README.md)

---

## Pages

| Route | Page | Content |
|---|---|---|
| `/` | Landing | Search bar and a demo graph |
| `/search` | Home | List and graph views, filters, entity details, reviews, forum |
| `/auth` | Auth | Login and sign-up |
| `/forgot` | Forgot password | Password reset request |
| `/profile/:uid` | Profile | Profile details, reviews and forum messages |
| `/favorites` | Favorites | Liked schools and companies |
| `/backoffice` | Back office | Administrators only (`adminGuard`) |

`/home` redirects to `/`.

---

## Structure

```
src/app/
├── components/     reusable UI (graph, cards, filters, modals, back-office tables)
├── pages/          one folder per route
├── services/       HTTP clients, session and token handling
├── interceptors/   token refresh, banned accounts
├── guards/         admin route guard
├── models/         shared types
└── utils/          search filters in the URL
```

- **Graph:** `components/flowchart-graph` renders the school ↔ company graph with a D3 force simulation and supports keyboard navigation.
- **Session:** tokens are kept in `localStorage`. `authRefreshInterceptor` renews the token shortly before it expires, and once more after a 401.
- **Rendering:** the app is served by Angular's Node server (`src/server.ts`), and every route is rendered in the browser (`RenderMode.Client`).

---

## Run

Requires Node.js 24 and the backend services (see the [backend README](../backend/README.md)).

```bash
npm ci
npm start          # http://localhost:4200
```

| Script | Effect |
|---|---|
| `npm start` | Development server with reload |
| `npm run build` | Production build into `dist/frontend/` |
| `npm run watch` | Development build, rebuilt on change |
| `npm test` | Karma and Jasmine tests |
| `npm run serve:ssr:frontend` | Serves the production build with Node (port 4000) |

The specs currently fail with `NG0908: In this configuration Angular requires Zone.js`: they are not yet adapted to zoneless mode.

---

## API URLs

| File | Used by | URLs |
|---|---|---|
| `src/environments/environment.development.ts` | `npm start` | Each service on its port (`localhost:8080` to `8083`) |
| `src/environments/environment.ts` | Production build | Relative paths `/api/auth`, `/api/graph`, `/api/core`, `/api/mod`, routed by nginx |

---

## Docker

[`Dockerfile`](Dockerfile) builds the app and runs the Node server on port 4000. The server rejects unknown host names: `NG_ALLOWED_HOSTS` is set to `compass.lucasbonnet.fr` and must be overridden to use another domain. See [Option B](../README.md#option-b-full-stack-in-docker).
