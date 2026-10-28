# Production image for the Angular SSR frontend.
# Stage 1 builds the app; stage 2 runs only the compiled output
# (the server bundle has no runtime npm dependencies).

FROM node:24-alpine AS build
WORKDIR /app
COPY package.json package-lock.json ./
RUN npm ci
COPY . .
RUN npm run build -- --configuration production

FROM node:24-alpine
WORKDIR /app
ENV NODE_ENV=production \
    PORT=4000 \
    NG_ALLOWED_HOSTS=compass.lucasbonnet.fr
COPY --from=build --chown=node:node /app/dist/frontend ./dist/frontend
USER node
EXPOSE 4000
CMD ["node", "dist/frontend/server/server.mjs"]
