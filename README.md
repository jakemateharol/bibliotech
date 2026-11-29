# BiblioTech V2

Sistema de préstamos de biblioteca: **Spring Boot 4 (Java 21) + PostgreSQL 17 + Angular 22**.
Incluye la estrategia de pruebas (Unidad 1) y el pipeline CI/CD con despliegue en contenedores (Unidad 2).

> Autor: Harol Atoccsa · Proyecto individual · Universidad Peruana Unión, E.P. Ingeniería de Sistemas · Curso: Pruebas y Despliegue del Software

## Estructura

```
backend/            Spring Boot · src/test/java/upeu/bibliotech_v2/{unitarias, mockito, integracion}
frontend/           Angular · src/app/libros (/libros) · src/app/prestamos (/prestamos)
e2e/                Cypress · cypress/e2e/01..03-*.cy.ts
postman/            coleccion.json + entorno.json (Newman)
performance/        plan JMeter (GET /api/libros, POST /api/prestamos)
database/init.sql   esquema (isbn y dni UNIQUE) y datos iniciales
docs/               estrategia de pruebas, camino básico, CI/CD y evidencias
.github/workflows/  ci.yml (integración) · cd.yml (entrega y despliegue)
```

## Reglas de negocio y API

| Regla | Endpoint | Respuestas |
|---|---|---|
| RN-01 registrar libro: ISBN obligatorio y único, título y autor obligatorios, ejemplares ≥ 0 | `GET /api/libros` · `POST /api/libros` · `GET /api/libros/{id}` | 200 · 201 · 400 · 404 · 409 |
| RN-02 registrar estudiante: DNI obligatorio y único, nombre obligatorio, estado inicial ACTIVO | `GET/POST /api/estudiantes` | 200 · 201 · 400 · 409 |
| RN-03 registrar préstamo: libro existe, ejemplares > 0, estudiante ACTIVO, máx. 3 activos; baja un ejemplar | `POST /api/prestamos` `{"estudianteId":1,"libroId":1}` | 201 · 400 · 404 · 409 |
| RN-04 devolver: préstamo existe y ACTIVO; sube un ejemplar; pasa a DEVUELTO | `PUT /api/prestamos/{id}/devolucion` | 200 · 404 · 409 |

El estado del libro se calcula: `ejemplaresDisponibles > 0` → `DISPONIBLE`, si no `NO_DISPONIBLE`.
Errores: `{"fecha": "...", "codigo": 404, "error": "No existe el préstamo 99"}`.

## Requisitos

Java 21 · Node ≥ 22.22.3 (recomendado 24) · Docker (opcional) · PostgreSQL 17 si no usas Docker.

## Ejecutar

**Con Docker** (perfil `prod`):

```bash
cp .env.example .env          # cambia DB_PASSWORD
docker compose up -d --build
```

Frontend: http://localhost:4200 · API: http://localhost:8080/api/libros

**Sin Docker** (perfil `dev`, PostgreSQL local con `database/init.sql`):

```bash
cd backend && DB_PASSWORD=<tu_clave> ./mvnw spring-boot:run
cd frontend && npm ci && npm start        # proxy /api → localhost:8080
```

## Pruebas

| Comando (carpeta) | Qué ejecuta | Resultado |
|---|---|---|
| `./mvnw test` (backend) | 65 pruebas: unitarias AAA, camino básico, Mockito, `@WebMvcTest` (incluye CORS), `@SpringBootTest` (H2, no necesita PostgreSQL) | 65 ✔ |
| `./mvnw verify` (backend) | Lo anterior + reporte y umbral JaCoCo ≥ 80 % | líneas 94,9 % · ramas 98,3 % |
| `npx ng test --watch=false --coverage` (frontend) | 23 pruebas Angular (TestBed + HttpTestingController) con cobertura | 23 ✔ · líneas 97,65 % |
| `npx cypress run` (e2e, app levantada) | 3 flujos E2E | 6 ✔ |
| `npx newman run postman/coleccion.json -e postman/entorno.json` (raíz, backend levantado) | 20 requests | 37 aserciones ✔ |
| `jmeter -n -t performance/bibliotech-carga.jmx ...` | Carga y estrés | ver `performance/README.md` |

Reportes: `backend/target/site/jacoco/index.html` y `frontend/coverage/bibliotech-v2fe/index.html`.
Salidas guardadas en `docs/evidencias/`.

> **Cobertura en Angular 22:** el builder de pruebas es `@angular/build:unit-test` (Vitest), que ya no tiene la opción de Karma
> `--code-coverage`: `ng test --watch=false --code-coverage` termina con `Error: Unknown argument: code-coverage`.
> El comando equivalente es **`ng test --watch=false --coverage`**. Además, la cobertura ya está activada por defecto en `angular.json`
> (`"coverage": true`), así que `ng test --watch=false` (o `npm test`) también genera el reporte.

## CI/CD

| Workflow | Disparador | Jobs |
|---|---|---|
| `ci.yml` | push a `main`, `develop`, `feature/**` y PR a `develop`/`main` | backend (`mvn verify` + JaCoCo) · frontend (lint, `ng test`, build) · SonarCloud (PR y main) · OWASP Dependency-Check + `npm audit` · caché de Maven y npm |
| `cd.yml` | push a `main` o etiqueta `vX.Y.Z` | imágenes `ghcr.io/<usuario>/bibliotech-{backend,frontend}:<VERSION>` (hoy 1.0.2) y `latest` · etiqueta `v<VERSION>` · despliegue en Render (HTTPS) · prueba de humo |

Ramas: `main` (producción) ← `develop` (integración) ← `feature/*`. Configuración de GitHub, SonarCloud y Render: [docs/ci-cd.md](docs/ci-cd.md).
Sin contraseñas en el repositorio: `.env` local (ignorado por git), GitHub Secrets y variables de Render.
