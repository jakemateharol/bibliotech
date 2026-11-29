# syntax=docker/dockerfile:1
# ---------- Etapa 1: build de Angular ----------
FROM node:24-alpine AS build
WORKDIR /app
COPY package*.json ./
RUN npm ci --no-audit --no-fund
COPY . .
RUN npx ng build --configuration production

# ---------- Etapa 2: nginx sirve la SPA y reenvía /api al backend ----------
FROM nginx:1.29-alpine
# La imagen oficial procesa /etc/nginx/templates/*.template con envsubst al arrancar.
COPY nginx.conf.template /etc/nginx/templates/default.conf.template
COPY --from=build /app/dist/bibliotech-v2fe/browser/ /usr/share/nginx/html/
ENV BACKEND_URL=http://backend:8080 \
    PORT=80
EXPOSE 80
