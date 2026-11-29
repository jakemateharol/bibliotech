# Capturas pendientes para los informes U1 y U2

Basado en las secciones **6. Informe** y **7. Rúbrica** de los enunciados U1 y U2.
Guarda las capturas de U1 en `docs/evidencias/` y las de U2 en `docs/evidencias-u2/` (crea la carpeta).

**Cuándo:** **Ahora** = se puede hacer ya · **Release** = después del PR `develop → main` · **Render** = después de configurar Render y volver a correr `cd.yml`.

## Unidad 1

| N° | Informe | Sección | Qué capturar | Dónde (URL o comando) | Archivo | Cuándo |
|---|---|---|---|---|---|---|
| 1 | U1 | Resultados por nivel | `mvn test` en verde: `Tests run: 58, Failures: 0` y `BUILD SUCCESS` | `cd backend` → `./mvnw test` | `docs/evidencias/u1-mvn-test.png` | Ahora |
| 2 | U1 | Resultados por nivel · Cobertura | `mvn verify` con `All coverage checks have been met` y `BUILD SUCCESS` | `cd backend` → `./mvnw verify` | `docs/evidencias/u1-mvn-verify.png` | Ahora |
| 3 | U1 | Cobertura | Reporte JaCoCo general (≥ 80 %: líneas 94,7 %, ramas 97,8 %) | Abrir `backend/target/site/jacoco/index.html` (tras el N° 2) | `docs/evidencias/u1-jacoco-resumen.png` | Ahora |
| 4 | U1 | Cobertura (clases con menor cobertura) | JaCoCo por paquete y clase: `model` (Libro, Prestamo, Estudiante) es lo menos cubierto | `index.html` → paquete `upeu.bibliotech_v2.model` | `docs/evidencias/u1-jacoco-model.png` | Ahora |
| 5 | U1 | Cobertura | JaCoCo de `PrestamoService` al 100 % (líneas y ramas, código en verde) | `index.html` → `service` → `PrestamoService` → `registrarPrestamo` | `docs/evidencias/u1-jacoco-prestamoservice.png` | Ahora |
| 6 | U1 | Resultados por nivel (Angular) | `ng test` en verde: `Tests 23 passed` y el resumen de cobertura | `cd frontend` → `npx ng test --watch=false` (Node ≥ 22.22.3) | `docs/evidencias/u1-ng-test.png` | Ahora |
| 7 | U1 | Resultados por nivel (E2E) | `cypress run`: 3 specs, 6 pruebas pasando | Con backend (8080) y frontend (4200) levantados: `cd e2e` → `npx cypress run` | `docs/evidencias/u1-cypress.png` | Ahora |
| 8 | U1 | Resultados por nivel (E2E) | Pantalla `/libros` con un libro recién registrado (flujo 1) | Navegador `http://localhost:4200/libros` | `docs/evidencias/u1-pantalla-libros.png` | Ahora |
| 9 | U1 | Resultados por nivel (E2E) | Pantalla `/prestamos` con el mensaje "Quedan N ejemplares" y el botón Devolver (flujos 2 y 3) | Navegador `http://localhost:4200/prestamos` | `docs/evidencias/u1-pantalla-prestamos.png` | Ahora |
| 10 | U1 | Resultados por nivel (API) | Newman: 20 requests, 37 aserciones, 0 fallos | Con backend levantado, en la raíz: `npx newman run postman/coleccion.json -e postman/entorno.json` | `docs/evidencias/u1-newman.png` | Ahora |
| 11 | U1 | Camino básico | Grafo de flujo de `registrarPrestamo()` (V(G)=6) | Ver `docs/camino-basico.md` en GitHub (diagrama Mermaid): `https://github.com/jakemateharol/bibliotech/blob/develop/docs/camino-basico.md` | `docs/evidencias/u1-grafo-registrar.png` | Ahora |
| 12 | U1 | Camino básico | Grafo de flujo de `devolverLibro()` (V(G)=3) | Misma página, segundo diagrama | `docs/evidencias/u1-grafo-devolver.png` | Ahora |
| 13 | U1 | Camino básico | Ejecución de las clases de camino básico (6 + 3 en verde) | IntelliJ → clic derecho en `unitarias/CaminoBasico*Test` → Run | `docs/evidencias/u1-camino-basico-tests.png` | Ahora |
| 14 | U1 | Hallazgos | Un defecto o riesgo detectado por las pruebas y su corrección (por ejemplo, las vulnerabilidades de `npm audit` del PR #5, o una prueba que falló antes de corregir el código) | Ver N° 21 | `docs/evidencias/u1-hallazgo.png` | Ahora |

## Unidad 2

| N° | Informe | Sección | Qué capturar | Dónde (URL o comando) | Archivo | Cuándo |
|---|---|---|---|---|---|---|
| 15 | U2 | Política de ramas | Historial de ramas | `git log --graph --oneline --all` (en `bibliotech-mio`) | `docs/evidencias-u2/u2-git-graph.png` | Ahora |
| 16 | U2 | Política de ramas | Lista de PR fusionados (#1 a #7) | `https://github.com/jakemateharol/bibliotech/pulls?q=is%3Apr+is%3Amerged` | `docs/evidencias-u2/u2-prs-fusionados.png` | Ahora |
| 17 | U2 | Política de ramas | PR con comentario de revisión y checks en verde | `https://github.com/jakemateharol/bibliotech/pull/5` (pestaña Conversation) | `docs/evidencias-u2/u2-pr5-revision.png` | Ahora |
| 18 | U2 | Política de ramas | `main` protegida (regla de protección de rama) | `https://github.com/jakemateharol/bibliotech/settings/rules/28343111` | `docs/evidencias-u2/u2-main-protegida.png` | Ahora (ruleset `Proteger main` ya creado: Settings → Rules → Rulesets) |
| 19 | U2 | Integración continua | Ejecución exitosa con los 4 jobs en verde | `https://github.com/jakemateharol/bibliotech/actions/runs/46284115030` | `docs/evidencias-u2/u2-ci-exitoso.png` | Ahora |
| 20 | U2 | Integración continua | Uso de caché (`Cache restored` en "Java 21 con caché de Maven" o "Node 24 con caché de npm") | Mismo run → job Backend → paso de setup-java desplegado | `docs/evidencias-u2/u2-ci-cache.png` | Ahora |
| 21 | U2 | Integración continua (falla 1) | CI fallido del PR #5: `npm audit` con 2 vulnerabilidades altas | `https://github.com/jakemateharol/bibliotech/actions/runs/46281307650` → job Seguridad | `docs/evidencias-u2/u2-ci-fallido-pr5.png` | Ahora |
| 22 | U2 | Integración continua (corrección 1) | Commit `9e886fc` (actualización de `@angular/*` y `zod`) y el run en verde | `https://github.com/jakemateharol/bibliotech/commit/9e886fc` y `https://github.com/jakemateharol/bibliotech/actions/runs/46282810491` | `docs/evidencias-u2/u2-ci-corregido-pr5.png` | Ahora |
| 23 | U2 | Integración continua (falla 2) | CI fallido del PR #7: OWASP `NvdApiException 524` | `https://github.com/jakemateharol/bibliotech/actions/runs/46283266592` → job Seguridad | `docs/evidencias-u2/u2-ci-fallido-pr7.png` | Ahora |
| 24 | U2 | Integración continua (corrección 2) | Commit `7a42bda` (merge de develop) y el run en verde | `https://github.com/jakemateharol/bibliotech/actions/runs/46284115030` | `docs/evidencias-u2/u2-ci-corregido-pr7.png` | Ahora |
| 25 | U2 | Integración continua | Resumen de cobertura JaCoCo que el CI escribe en *Summary* | Run del N° 19 → pestaña Summary | `docs/evidencias-u2/u2-ci-summary-jacoco.png` | Ahora |
| 26 | U2 | Análisis estático | SonarCloud con quality gate **Passed** (cobertura, bugs, code smells) | `https://sonarcloud.io/project/overview?id=harol-bibliotech_bibliotech` (o la pestaña Pull Requests) | `docs/evidencias-u2/u2-sonarcloud-gate.png` | Ahora (mejor tras el release, para analizar `main`) |
| 27 | U2 | Contenedores | `docker compose up -d --build` terminado sin errores | En la raíz: `cp .env.example .env`, luego `docker compose up -d --build` | `docs/evidencias-u2/u2-compose-up.png` | Ahora (requiere Docker Desktop arrancado) |
| 28 | U2 | Contenedores | `docker compose ps` con `db`, `backend` y `frontend` en estado running/healthy | `docker compose ps` | `docs/evidencias-u2/u2-compose-ps.png` | Ahora (requiere Docker) |
| 29 | U2 | Contenedores | App en contenedores: `http://localhost:4200/libros` mostrando los datos de `init.sql` | Navegador | `docs/evidencias-u2/u2-compose-app.png` | Ahora (requiere Docker) |
| 30 | U2 | Entrega | Run de `cd.yml` (Versión, Imagen backend, Imagen frontend, Etiqueta en verde) | `https://github.com/jakemateharol/bibliotech/actions/workflows/cd.yml` | `docs/evidencias-u2/u2-cd-run.png` | Release |
| 31 | U2 | Entrega | Paquetes en GHCR con la etiqueta `1.0.0` | `https://github.com/jakemateharol?tab=packages` → `bibliotech-backend` y `bibliotech-frontend` | `docs/evidencias-u2/u2-ghcr-1.0.0.png` | Release |
| 32 | U2 | Entrega | `docker pull` de la imagen publicada | `docker pull ghcr.io/jakemateharol/bibliotech-backend:1.0.0` | `docs/evidencias-u2/u2-docker-pull.png` | Release (requiere Docker) |
| 33 | U2 | Entrega | Etiqueta git `v1.0.0` creada por el pipeline | `https://github.com/jakemateharol/bibliotech/tags` | `docs/evidencias-u2/u2-tag-v1.0.0.png` | Release |
| 34 | U2 | Entrega (secretos) | Lista de secretos sin valores: `SONAR_TOKEN`, `RENDER_DEPLOY_HOOK_BACKEND`, `RENDER_DEPLOY_HOOK_FRONTEND` (y `NVD_API_KEY` si la tienes) | `https://github.com/jakemateharol/bibliotech/settings/secrets/actions` | `docs/evidencias-u2/u2-secretos.png` | Render |
| 35 | U2 | Entrega (perfiles) | `application-dev.properties` y `application-prod.properties` (con `${DB_PASSWORD}`, sin contraseñas) | IntelliJ o GitHub: `backend/src/main/resources/` | `docs/evidencias-u2/u2-perfiles.png` | Ahora |
| 36 | U2 | Entrega | Job "Desplegar en Render (HTTPS)" en verde con la prueba de humo `HTTP 200` | Run de `cd.yml` tras configurar Render → pestaña Summary | `docs/evidencias-u2/u2-cd-deploy.png` | Render |
| 37 | U2 | Entrega (HTTPS) | URL pública con candado, en `/libros`, mostrando datos del backend | `https://bibliotech-frontend-o8zi.onrender.com/libros` | `docs/evidencias-u2/u2-https-libros.png` | Render |
| 38 | U2 | Entrega (HTTPS) | Préstamo registrado desde la URL pública (el frontend consume el backend desplegado) | `https://bibliotech-frontend-o8zi.onrender.com/prestamos` | `docs/evidencias-u2/u2-https-prestamos.png` | Render |
| 39 | U2 | Entrega | Servicios activos en Render (backend, frontend y base de datos) | `https://dashboard.render.com` | `docs/evidencias-u2/u2-render-servicios.png` | Render |
| 40 | U2 | Rendimiento | Reporte HTML de JMeter, escenario nominal (Statistics: muestras, media, p95, % de error, throughput) | `jmeter -n -t performance/bibliotech-carga.jmx -l performance/resultados/nominal.jtl -e -o performance/resultados/nominal` → abrir `index.html` | `docs/evidencias-u2/u2-jmeter-nominal.png` | Ahora (requiere JMeter y backend levantado) |
| 41 | U2 | Rendimiento | Reporte HTML de JMeter, escenario de estrés (200 usuarios) | Igual, con `-JUSUARIOS=200 -JRAMPA=20` y carpeta `estres` | `docs/evidencias-u2/u2-jmeter-estres.png` | Ahora (requiere JMeter) |
| 42 | U2 | Seguridad | `npm audit` con 0 vulnerabilidades tras la corrección | `cd frontend` → `npm audit --omit=dev` | `docs/evidencias-u2/u2-npm-audit.png` | Ahora |
| 43 | U2 | Seguridad | Reporte de OWASP Dependency-Check del backend (tabla de hallazgos) | Crear el secreto `NVD_API_KEY` → re-ejecutar CI → artefacto `owasp-dependency-check` → `dependency-check-report.html` | `docs/evidencias-u2/u2-owasp-report.png` | Cuando tengas `NVD_API_KEY` |

## Qué necesitas instalar o arrancar

| Herramienta | Para | Estado en este equipo |
|---|---|---|
| Docker Desktop | N° 27, 28, 29 y 32 | Instalado (Docker 29.5.2, Compose v5.1.4), pero **no arrancado**: ábrelo antes |
| Apache JMeter 5.6 | N° 40 y 41 | **No instalado**: descarga el zip de jmeter.apache.org y usa `bin\jmeter.bat` (funciona con el Java 20 que tienes) |
| Node ≥ 22.22.3 | N° 6, 7 y 10 | Tienes 22.16: actualiza Node o usa `npx -p node@24 ...` |
| Java 21 | N° 1, 2 y 13 | Disponible en `C:\Users\HP\.jdks\semeru-21.0.8` (pon `JAVA_HOME` ahí) |

## Faltantes de la rúbrica (resueltos en el PR `feature/informes`)

| Unidad | Requisito del enunciado | Dónde quedó |
|---|---|---|
| U1 | Informe · **Hallazgos** (defectos o riesgos detectados y su corrección) | Informe U1, sección 8 (H1 a H4) |
| U1 | Informe · Cobertura: **clases con menor cobertura y qué se hizo** | Informe U1, sección 7: 2 pruebas nuevas; ramas de 95,7 % a 97,8 % |
| U1 | Comando de cobertura de Angular 22 | README: `ng test --watch=false --coverage` (`--code-coverage` da `Unknown argument`) |
| U2 | **Estrategia de entrega** y rollback | `docs/estrategia-entrega.md` e Informe U2, sección 7 |
| U2 | **Diagrama del pipeline** | Informe U2, sección 2 y `docs/ci-cd.md`, sección 0 |
| U2 | **`main` protegida** y criterio de revisión | Ruleset `Proteger main` (`docs/ruleset-main.json`); checklist de autorrevisión en el Informe U2, sección 3 |

Añade también la captura **N° 44**: comentario de autorrevisión del PR de `feature/informes`
(`https://github.com/jakemateharol/bibliotech/pull/8`) → `docs/evidencias-u2/u2-pr8-autorrevision.png` · Ahora.
