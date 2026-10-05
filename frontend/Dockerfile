# syntax=docker/dockerfile:1

# --- Build stage -----------------------------------------------------------
FROM node:22-alpine AS build
WORKDIR /app

# Install deps from the lockfile first for better layer caching.
COPY package.json package-lock.json ./
RUN npm ci

# Build the SSR app (defaults to the production configuration).
COPY . .
RUN npm run build

# --- Runtime stage ---------------------------------------------------------
FROM node:22-alpine AS runtime
WORKDIR /app
ENV NODE_ENV=production
ENV PORT=4000

# The Angular application builder emits a self-contained SSR bundle under
# dist/frontend/{browser,server}; server.mjs serves both.
COPY --from=build /app/dist/frontend ./dist/frontend

EXPOSE 4000
CMD ["node", "dist/frontend/server/server.mjs"]
