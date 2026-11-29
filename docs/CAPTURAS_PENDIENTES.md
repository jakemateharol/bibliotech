# Capturas pendientes para los informes U1 y U2

Basado en las secciones **6. Informe** y **7. Rúbrica** de los enunciados U1 y U2.
Guarda las capturas de U1 en `docs/evidencias/` y las de U2 en `docs/evidencias-u2/` (crea la carpeta).

Estado al 29/11/2026: release `1.0.0` en `main`, CD en verde y la app desplegada con HTTPS en Render.

**Ya generadas (29/11/2026, ejecuciones reales, insertadas en los informes):** N° 31 `u1-mvn-verify`, 32 `u1-jacoco-resumen`,
33 `u1-jacoco-model`, 34 `u1-jacoco-prestamoservice`, 36 `u1-ng-test`, 37 `u1-newman`, 38 `u1-cypress`, 39 `u1-pantalla-libros`,
40 `u1-pantalla-prestamos` (en `docs/evidencias/`, cada consola con su `.txt`) y 47-48 `u2-jmeter-nominal` / `u2-jmeter-estres`
(en `docs/evidencias-u2/`, con `.txt` y `u2-jmeter-hallazgo-dni.txt`). SonarCloud también como texto (`u2-sonarcloud.txt`).
Después se añadieron: las capturas de `docs/evidencias_bibliotech.docx` (camino básico, PR, ruleset, CI, CD, GHCR, etiqueta, HTTPS),
`u2-https-prestamos` y `u2-sonarcloud-gate` (de `docs/capturas_finales.docx`; la de SonarCloud es el PR #24) y N° 43-45
`u2-compose-up.txt`, `u2-compose-ps` y `u2-compose-app` (Docker local con las imágenes 1.0.2). Todas están insertadas en los informes.

Para insertar las demás en los informes: guárdalas con el nombre de la columna *Archivo* y pide regenerar los PDF.

**Orden:** A (navegador) → B (terminal en tu PC, sin Docker) → C (Docker) → D (JMeter) → E (cuando tengas `NVD_API_KEY`).

## URLs reales del proyecto

| Qué | URL |
|---|---|
| Repositorio | https://github.com/jakemateharol/bibliotech |
| App pública (frontend, HTTPS) | https://bibliotech-frontend-o8zi.onrender.com |
| Backend (HTTPS) | https://bibliotech-backend-jwrg.onrender.com/api/libros |
| CD en verde (5 jobs, `HTTP 200`) | https://github.com/jakemateharol/bibliotech/actions/runs/46297926377 |
| CD fallido (faltaban secretos de Render) | https://github.com/jakemateharol/bibliotech/actions/runs/46289171963 |
| CI fallido PR #5 (`npm audit`) | https://github.com/jakemateharol/bibliotech/actions/runs/46281307650 |
| CI corregido PR #5 | https://github.com/jakemateharol/bibliotech/actions/runs/46282810491 |
| CI fallido PR #7 (OWASP `NvdApiException 524`) | https://github.com/jakemateharol/bibliotech/actions/runs/46283266592 |
| CI corregido PR #7 | https://github.com/jakemateharol/bibliotech/actions/runs/46284115030 |
| CI del release a `main` (PR #24) | https://github.com/jakemateharol/bibliotech/actions/runs/46297702724 |
| GHCR backend | https://github.com/jakemateharol/bibliotech/pkgs/container/bibliotech-backend |
| GHCR frontend | https://github.com/jakemateharol/bibliotech/pkgs/container/bibliotech-frontend |
| SonarCloud (rama `main`) | https://sonarcloud.io/summary/new_code?id=harol-bibliotech_bibliotech&branch=main |
| SonarCloud (PR #24) | https://sonarcloud.io/summary/new_code?id=harol-bibliotech_bibliotech&pullRequest=24 |

## A. Ya se puede capturar desde el navegador

| N° | Informe | Sección | Qué capturar | Dónde | Archivo |
|---|---|---|---|---|---|
| 1 | U1 | Camino básico | Grafo de flujo de `registrarPrestamo()` (V(G)=6) | https://github.com/jakemateharol/bibliotech/blob/main/docs/camino-basico.md (primer diagrama) | `docs/evidencias/u1-grafo-registrar.png` |
| 2 | U1 | Camino básico | Grafo de flujo de `devolverLibro()` (V(G)=3) | Misma página, segundo diagrama | `docs/evidencias/u1-grafo-devolver.png` |
| 3 | U1 | Hallazgos | `npm audit` del PR #5: 2 vulnerabilidades altas (`@angular/router` ≤ 22.2.0 y `zod` < 4.6.6) | https://github.com/jakemateharol/bibliotech/actions/runs/46281307650/job/141403896016 (paso `npm audit`) | `docs/evidencias/u1-hallazgo.png` |
| 4 | U2 | Política de ramas | PR fusionados (#1 a #9, #23 y #24) | https://github.com/jakemateharol/bibliotech/pulls?q=is%3Apr+is%3Amerged | `docs/evidencias-u2/u2-prs-fusionados.png` |
| 5 | U2 | Política de ramas | PR con comentario de revisión y checks en verde | https://github.com/jakemateharol/bibliotech/pull/5 (pestaña Conversation) | `docs/evidencias-u2/u2-pr5-revision.png` |
| 6 | U2 | Política de ramas | Comentario de autorrevisión del PR de `feature/informes` | https://github.com/jakemateharol/bibliotech/pull/8 | `docs/evidencias-u2/u2-pr8-autorrevision.png` |
| 7 | U2 | Política de ramas | Release `develop → main` con los 4 checks obligatorios en verde | https://github.com/jakemateharol/bibliotech/pull/9 | `docs/evidencias-u2/u2-pr9-release.png` |
| 8 | U2 | Política de ramas | `main` protegida (ruleset `Proteger main`: PR obligatorio, 4 checks, sin borrado ni force-push) | https://github.com/jakemateharol/bibliotech/settings/rules/28343111 | `docs/evidencias-u2/u2-main-protegida.png` |
| 9 | U2 | Integración continua | Ejecución con los 4 jobs en verde | https://github.com/jakemateharol/bibliotech/actions/runs/46297702724 | `docs/evidencias-u2/u2-ci-exitoso.png` |
| 10 | U2 | Integración continua | Uso de caché (`Cache restored` en el paso de setup-java) | https://github.com/jakemateharol/bibliotech/actions/runs/46297702724/job/141455322902 → paso "Java 21 con caché de Maven" | `docs/evidencias-u2/u2-ci-cache.png` |
| 11 | U2 | Integración continua | Resumen de cobertura JaCoCo en *Summary* | https://github.com/jakemateharol/bibliotech/actions/runs/46297702724 → Summary | `docs/evidencias-u2/u2-ci-summary-jacoco.png` |
| 12 | U2 | CI (falla 1) | CI fallido del PR #5: job Seguridad, `npm audit` con 2 vulnerabilidades altas | https://github.com/jakemateharol/bibliotech/actions/runs/46281307650/job/141403896016 | `docs/evidencias-u2/u2-ci-fallido-pr5.png` |
| 13 | U2 | CI (corrección 1) | Commit `9e886fc` (actualiza `@angular/*` a 22.3.0 y `zod` a 4.6.7) y run en verde | https://github.com/jakemateharol/bibliotech/commit/9e886fc y https://github.com/jakemateharol/bibliotech/actions/runs/46282810491 | `docs/evidencias-u2/u2-ci-corregido-pr5.png` |
| 14 | U2 | CI (falla 2) | CI fallido del PR #7 (rama `feature/documentacion`): job Seguridad, `NvdApiException 524` | https://github.com/jakemateharol/bibliotech/actions/runs/46283266592/job/141410036313 | `docs/evidencias-u2/u2-ci-fallido-pr7.png` |
| 15 | U2 | CI (corrección 2) | Commit `7a42bda` (merge de `develop`) y run en verde | https://github.com/jakemateharol/bibliotech/commit/7a42bda y https://github.com/jakemateharol/bibliotech/actions/runs/46284115030 | `docs/evidencias-u2/u2-ci-corregido-pr7.png` |
| 16 | U2 | Análisis estático | SonarCloud: quality gate **Passed**, cobertura 94,7 %, 0 bugs, 0 vulnerabilidades, 0 code smells | https://sonarcloud.io/summary/new_code?id=harol-bibliotech_bibliotech&pullRequest=24 (o la de `branch=main`) | `docs/evidencias-u2/u2-sonarcloud-gate.png` |
| 17 | U2 | Entrega (perfiles) | `application-dev.properties` y `application-prod.properties` (con `${DB_PASSWORD}`, sin contraseñas) | https://github.com/jakemateharol/bibliotech/tree/main/backend/src/main/resources | `docs/evidencias-u2/u2-perfiles.png` |
| 18 | U2 | Entrega | CD fallido: "Desplegar en Render" sin secretos (Versión, imágenes y etiqueta en verde) | https://github.com/jakemateharol/bibliotech/actions/runs/46289171963 | `docs/evidencias-u2/u2-cd-fallido.png` |
| 19 | U2 | Entrega | CD en verde: Versión, Imagen backend, Imagen frontend, Etiqueta v1.0.0 y Desplegar en Render | https://github.com/jakemateharol/bibliotech/actions/runs/46297926377 | `docs/evidencias-u2/u2-cd-run.png` |
| 20 | U2 | Entrega | Prueba de humo `Intento 1: HTTP 200` en `/api/libros` | https://github.com/jakemateharol/bibliotech/actions/runs/46297926377/job/141456196951 → paso "Prueba de humo HTTPS" | `docs/evidencias-u2/u2-cd-deploy.png` |
| 21 | U2 | Entrega | Paquete backend en GHCR con la etiqueta `1.0.0` | https://github.com/jakemateharol/bibliotech/pkgs/container/bibliotech-backend | `docs/evidencias-u2/u2-ghcr-backend.png` |
| 22 | U2 | Entrega | Paquete frontend en GHCR con la etiqueta `1.0.0` | https://github.com/jakemateharol/bibliotech/pkgs/container/bibliotech-frontend | `docs/evidencias-u2/u2-ghcr-frontend.png` |
| 23 | U2 | Entrega | Etiqueta git `v1.0.0` creada por el pipeline | https://github.com/jakemateharol/bibliotech/tags | `docs/evidencias-u2/u2-tag-v1.0.0.png` |
| 24 | U2 | Entrega (secretos) | Secretos sin valores: `SONAR_TOKEN`, `RENDER_DEPLOY_HOOK_BACKEND`, `RENDER_DEPLOY_HOOK_FRONTEND` | https://github.com/jakemateharol/bibliotech/settings/secrets/actions | `docs/evidencias-u2/u2-secretos.png` |
| 25 | U2 | Entrega (variables) | Variable `APP_URL` = `https://bibliotech-frontend-o8zi.onrender.com` | https://github.com/jakemateharol/bibliotech/settings/variables/actions | `docs/evidencias-u2/u2-variables.png` |
| 26 | U2 | Entrega | Servicios en Render: `bibliotech-backend`, `bibliotech-frontend` y `bibliotech-db` | https://dashboard.render.com | `docs/evidencias-u2/u2-render-servicios.png` |
| 27 | U2 | Entrega (HTTPS) | URL pública con candado en `/libros`, con datos del backend | https://bibliotech-frontend-o8zi.onrender.com/libros | `docs/evidencias-u2/u2-https-libros.png` |
| 28 | U2 | Entrega (HTTPS) | Préstamo registrado desde la URL pública: el frontend consume el backend desplegado | https://bibliotech-frontend-o8zi.onrender.com/prestamos | `docs/evidencias-u2/u2-https-prestamos.png` |
| 29 | U2 | Entrega (HTTPS) | Backend respondiendo JSON por HTTPS | https://bibliotech-backend-jwrg.onrender.com/api/libros | `docs/evidencias-u2/u2-https-backend.png` |

## B. En tu PC con terminal (Java 21 y Node 24, sin Docker)

| N° | Informe | Sección | Qué capturar | Comando | Archivo |
|---|---|---|---|---|---|
| 30 | U1 | Resultados por nivel | `mvn test`: `Tests run: 65, Failures: 0` y `BUILD SUCCESS` | `cd backend` → `./mvnw test` | `docs/evidencias/u1-mvn-test.png` |
| 31 | U1 | Cobertura | `mvn verify`: `All coverage checks have been met` y `BUILD SUCCESS` | `cd backend` → `./mvnw verify` | `docs/evidencias/u1-mvn-verify.png` |
| 32 | U1 | Cobertura | Reporte JaCoCo general (líneas 94,9 %, ramas 98,3 %) | Abrir `backend/target/site/jacoco/index.html` (tras el N° 31) | `docs/evidencias/u1-jacoco-resumen.png` |
| 33 | U1 | Cobertura (clases con menor cobertura) | Paquete `model` (`Prestamo` 18/24 líneas, `Estudiante` 16/20) | `index.html` → `upeu.bibliotech_v2.model` | `docs/evidencias/u1-jacoco-model.png` |
| 34 | U1 | Cobertura | `PrestamoService` al 100 % (líneas y ramas) | `index.html` → `service` → `PrestamoService` | `docs/evidencias/u1-jacoco-prestamoservice.png` |
| 35 | U1 | Camino básico | Clases de camino básico en verde (6 + 3) | IntelliJ → clic derecho en `unitarias/CaminoBasico*Test` → Run | `docs/evidencias/u1-camino-basico-tests.png` |
| 36 | U1 | Resultados por nivel (Angular) | `ng test`: `Tests 23 passed` y resumen de cobertura | `cd frontend` → `npx -y -p node@24 npx ng test --watch=false --coverage` | `docs/evidencias/u1-ng-test.png` |
| 37 | U1 | Resultados por nivel (API) | Newman: 20 requests, 0 fallos | Con el backend en 8080, en la raíz: `npx newman run postman/coleccion.json -e postman/entorno.json` | `docs/evidencias/u1-newman.png` |
| 38 | U1 | Resultados por nivel (E2E) | `cypress run`: 3 specs en verde | Con backend (8080) y frontend (4200): `cd e2e` → `npx cypress run` | `docs/evidencias/u1-cypress.png` |
| 39 | U1 | Resultados por nivel (E2E) | `/libros` con un libro recién registrado | http://localhost:4200/libros | `docs/evidencias/u1-pantalla-libros.png` |
| 40 | U1 | Resultados por nivel (E2E) | `/prestamos` con "Quedan N ejemplares" y el botón Devolver | http://localhost:4200/prestamos | `docs/evidencias/u1-pantalla-prestamos.png` |
| 41 | U2 | Política de ramas | Historial de ramas | `git log --graph --oneline --all` | `docs/evidencias-u2/u2-git-graph.png` |
| 42 | U2 | Seguridad | `npm audit` con 0 vulnerabilidades altas | `cd frontend` → `npm audit --omit=dev --audit-level=high` | `docs/evidencias-u2/u2-npm-audit.png` |

## C. Necesita Docker Desktop arrancado

| N° | Informe | Sección | Qué capturar | Comando | Archivo |
|---|---|---|---|---|---|
| 43 | U2 | Contenedores | `docker compose up -d --build` sin errores | En la raíz: `cp .env.example .env` → `docker compose up -d --build` | `docs/evidencias-u2/u2-compose-up.png` |
| 44 | U2 | Contenedores | `docker compose ps` con `db`, `backend` y `frontend` running/healthy | `docker compose ps` | `docs/evidencias-u2/u2-compose-ps.png` |
| 45 | U2 | Contenedores | App en contenedores con los datos de `init.sql` | http://localhost:4200/libros | `docs/evidencias-u2/u2-compose-app.png` |
| 46 | U2 | Entrega | `docker pull` de la imagen publicada | `docker pull ghcr.io/jakemateharol/bibliotech-backend:1.0.0` | `docs/evidencias-u2/u2-docker-pull.png` |

## D. Necesita JMeter 5.6 (y el backend levantado)

| N° | Informe | Sección | Qué capturar | Comando | Archivo |
|---|---|---|---|---|---|
| 47 | U2 | Rendimiento | Reporte HTML, escenario nominal (muestras, media, p95, % de error, throughput) | `jmeter -n -t performance/bibliotech-carga.jmx -l performance/resultados/nominal.jtl -e -o performance/resultados/nominal` → abrir `index.html` | `docs/evidencias-u2/u2-jmeter-nominal.png` |
| 48 | U2 | Rendimiento | Reporte HTML, escenario de estrés (200 usuarios) | Igual, con `-JUSUARIOS=200 -JRAMPA=20` y carpeta `estres` | `docs/evidencias-u2/u2-jmeter-estres.png` |

## E. Cuando tengas `NVD_API_KEY`

| N° | Informe | Sección | Qué capturar | Cómo | Archivo |
|---|---|---|---|---|---|
| 49 | U2 | Seguridad | Reporte de OWASP Dependency-Check del backend | Crear el secreto `NVD_API_KEY` → re-ejecutar el CI → artefacto `owasp-dependency-check` → `dependency-check-report.html` | `docs/evidencias-u2/u2-owasp-report.png` |

## Qué necesitas instalar o arrancar

| Herramienta | Para | Estado en este equipo |
|---|---|---|
| Navegador con sesión en GitHub y Render | Grupo A | Los N° 8, 24, 25 y 26 solo los ve el dueño del repositorio o de la cuenta de Render |
| Java 21 | N° 30 a 35 | Disponible en `C:\Users\HP\.jdks\semeru-21.0.8` (pon `JAVA_HOME` ahí) |
| Node ≥ 22.22.3 | N° 36 a 40 y 42 | Tienes 22.16: actualiza Node o usa `npx -y -p node@24 ...` |
| Docker Desktop | Grupo C | Instalado (Docker 29.5.2, Compose v5.1.4), pero **no arrancado**: ábrelo antes |
| Apache JMeter 5.6 | Grupo D | **No instalado**: descarga el zip de jmeter.apache.org y usa `bin\jmeter.bat` |

## Faltantes de la rúbrica (resueltos en el PR #8, `feature/informes`)

| Unidad | Requisito del enunciado | Dónde quedó |
|---|---|---|
| U1 | Informe · **Hallazgos** (defectos o riesgos detectados y su corrección) | Informe U1, sección 8 (H1 a H4) |
| U1 | Informe · Cobertura: **clases con menor cobertura y qué se hizo** | Informe U1, sección 7: 2 pruebas nuevas; ramas de 95,7 % a 97,8 % |
| U1 | Comando de cobertura de Angular 22 | README: `ng test --watch=false --coverage` (`--code-coverage` da `Unknown argument`) |
| U2 | **Estrategia de entrega** y rollback | `docs/estrategia-entrega.md` e Informe U2, sección 7 |
| U2 | **Diagrama del pipeline** | Informe U2, sección 2 y `docs/ci-cd.md`, sección 0 |
| U2 | **`main` protegida** y criterio de revisión | Ruleset `Proteger main` (`docs/ruleset-main.json`); checklist de autorrevisión en el Informe U2, sección 3 |
