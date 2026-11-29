# Pipeline CI/CD · BiblioTech

## 0. Diagrama del pipeline

```mermaid
flowchart LR
    A[Commit<br/>Git · feature/*] --> B[Pull request<br/>GitHub · autorrevisión]
    subgraph CI [ci.yml · GitHub Actions]
        C[Backend<br/>Maven · JUnit 5 · Mockito · H2 · JaCoCo ≥ 80 %]
        D[Frontend<br/>npm · ESLint · Vitest · ng build]
        E[SonarCloud<br/>quality gate]
        F[Seguridad<br/>OWASP Dependency-Check · npm audit]
    end
    B --> C & D & F
    C & D --> E
    E & F --> G[Merge en develop]
    G --> H[PR de release a main<br/>ruleset: PR + 4 checks]
    subgraph CD [cd.yml · GitHub Actions]
        I[Docker Buildx<br/>Dockerfiles multi-stage]
        J[GHCR<br/>:1.0.0 · :latest · tag v1.0.0]
        K[Render<br/>Deploy Hook imgURL · health check]
        L[Prueba de humo<br/>curl https://…/api/libros = 200]
    end
    H --> I --> J --> K --> L
```

## 1. Ramas

| Rama | Uso | Reglas |
|---|---|---|
| `main` | Producción: cada integración publica la versión y despliega | Ruleset `Proteger main`: solo por PR, los 4 checks del CI en verde, 0 aprobaciones (proyecto individual), sin force-push ni borrado |
| `develop` | Integración | Por convención (sin regla): solo por PR desde `feature/*`, con el CI en verde |
| `feature/*` | Trabajo de una funcionalidad | Commits convencionales (`feat:`, `test:`, `ci:`, `docs:`, `perf:`) |

Ramas de trabajo de este proyecto (en orden):

1. `feature/reglas-negocio`: RN-01…RN-04, endpoints, perfiles dev/prod
2. `feature/pruebas-backend`: JUnit, camino básico, Mockito, WebMvcTest, SpringBootTest, JaCoCo
3. `feature/frontend-pantallas`: `/libros` y `/prestamos` con pruebas Angular
4. `feature/e2e-postman`: Cypress y Postman/Newman
5. `feature/ci-cd`: `ci.yml`, `cd.yml`, Dockerfiles, docker-compose, Render
6. `feature/rendimiento`: plan JMeter
7. `feature/documentacion`: README y documentos
8. `feature/informes`: hallazgos, análisis de cobertura, estrategia de entrega, diagrama y ruleset

### Protección de `main` (ruleset activo)

El ruleset se llama `Proteger main` (ID `28343111`) y su configuración exacta está en [`docs/ruleset-main.json`](ruleset-main.json).
Para verlo: Settings → Rules → Rulesets.

| Regla | Valor |
|---|---|
| Pull request obligatorio | Sí, con **0 aprobaciones** (proyecto individual) y solo merge commit |
| Checks obligatorios | `Backend · mvn verify + JaCoCo`, `Frontend · lint + ng test + build`, `Seguridad · OWASP Dependency-Check`, `SonarCloud` |
| Force-push | Bloqueado (`non_fast_forward`) |
| Borrar la rama | Bloqueado (`deletion`) |

### Revisión en un proyecto individual

No hay otro integrante que apruebe, así que cada PR se **autorrevisa** con este checklist y el resultado queda como comentario en el PR:

1. CI en verde en todos los jobs. Si falla, no se fusiona: se corrige con un commit nuevo y se enlaza el run fallido (PR #5 y #7).
2. El número de pruebas del log coincide con el esperado (por ejemplo, `Tests run: 56, Failures: 0, Errors: 0` en el PR #2).
3. El contenido del PR corresponde a su rama.
4. Sin secretos (`git grep` de password, secret, token y claves) y `.env` sin versionar.
5. Sin vulnerabilidades altas sin tratar (job Seguridad).
6. Riesgos y pendientes anotados en el comentario (por ejemplo, el de concurrencia de RN-03 en el PR #1).
7. Fusión con merge commit (`gh pr merge --merge`).

## 2. Pasos para publicarlo en GitHub

```bash
# 1. Crea el repositorio vacío en GitHub (sin README) y conéctalo
git remote add origin https://github.com/<tu-usuario>/bibliotech.git
git push -u origin main develop
git push origin feature/reglas-negocio feature/pruebas-backend feature/frontend-pantallas \
                feature/e2e-postman feature/ci-cd feature/rendimiento feature/documentacion
```

2. Abre los PR **en orden** hacia `develop` (cada rama parte de la anterior) y fusiona cada uno con el CI en verde:
   `feature/reglas-negocio → develop`, luego `feature/pruebas-backend → develop`, y así hasta `feature/documentacion`.
3. PR de release `develop → main`. Al fusionarlo, `cd.yml` publica las imágenes `1.0.0`, crea la etiqueta `v1.0.0` y despliega.
4. `main` ya está protegida con el ruleset `Proteger main` (ver la sección 1).

## 3. Secretos y variables (Settings → Secrets and variables → Actions)

| Nombre | Tipo | Para qué | Dónde se obtiene |
|---|---|---|---|
| `SONAR_TOKEN` | Secret | Análisis SonarCloud | sonarcloud.io → My Account → Security |
| `NVD_API_KEY` | Secret | OWASP Dependency-Check (opcional: sin ella el paso se omite con aviso y el CI no falla) | nvd.nist.gov/developers/request-an-api-key (gratis) |
| `RENDER_DEPLOY_HOOK_BACKEND` | Secret | Desplegar backend | Render → servicio backend → Settings → Deploy Hook |
| `RENDER_DEPLOY_HOOK_FRONTEND` | Secret | Desplegar frontend | Render → servicio frontend → Settings → Deploy Hook |
| `APP_URL` | Variable | Prueba de humo HTTPS | URL del frontend: `https://bibliotech-frontend-o8zi.onrender.com` |

`GITHUB_TOKEN` lo crea GitHub automáticamente para publicar en GHCR.

## 4. SonarCloud

| Dato | Valor |
|---|---|
| Organización | `harol-bibliotech` |
| Project key | `harol-bibliotech_bibliotech` |
| Configuración | `sonar-project.properties` (`ci.yml` solo añade `sonar.qualitygate.wait=true`) |
| Cuándo corre | En cada PR y en `main` (el plan gratuito no analiza ramas sueltas) |

1. sonarcloud.io → organización `harol-bibliotech` → *Analyze new project* → elige el repositorio.
2. Desactiva *Automatic Analysis* (el análisis lo hace el CI).
3. Crea el token y guárdalo como `SONAR_TOKEN`.

## 5. Despliegue con HTTPS (Render)

1. Tras el primer `cd.yml` en `main`, en GitHub → Packages marca `bibliotech-backend` y `bibliotech-frontend` como **públicos**.
2. Render → New → Blueprint → elige el repositorio (`render.yaml`): crea PostgreSQL, backend y frontend.
3. Copia la URL HTTPS del backend en la variable `BACKEND_URL` del frontend (Render) y la del frontend en `APP_URL` (GitHub).
4. Copia los Deploy Hooks a los secretos `RENDER_DEPLOY_HOOK_*`.
5. Desde entonces, cada merge en `main` despliega la versión exacta (`imgURL=...:1.0.0`) y comprueba `https://<app>/api/libros`.

Variables de entorno del backend en Render (además de las `DB_*` que genera la base):

| Variable | Valor | Por qué |
|---|---|---|
| `SPRING_PROFILES_ACTIVE` | `prod` | Perfil sin valores por defecto |
| `CORS_ALLOWED_ORIGINS` | `https://bibliotech-frontend-o8zi.onrender.com` | Orígenes permitidos por CORS (separados por coma). Sin ella el perfil `prod` no arranca; con un valor incorrecto el navegador recibe `403 Invalid CORS request` en los POST. En dev el valor por defecto es `http://localhost:4200`. |

URLs reales asignadas por Render:

| Servicio | URL HTTPS |
|---|---|
| Frontend (`APP_URL`) | https://bibliotech-frontend-o8zi.onrender.com |
| Backend (`BACKEND_URL` del frontend) | https://bibliotech-backend-jwrg.onrender.com |

El frontend reenvía `/api` al backend: `GET https://bibliotech-frontend-o8zi.onrender.com/api/libros` devuelve los mismos datos que `GET https://bibliotech-backend-jwrg.onrender.com/api/libros`.

## 6. Contenedores

* `backend/Dockerfile`: multi-stage (JDK 21 → JRE 21), usuario sin privilegios, perfil `prod`.
* `frontend/Dockerfile`: multi-stage (Node 24 → nginx); `nginx.conf.template` reenvía `/api` a `BACKEND_URL`.
* `docker-compose.yml`: `db` (postgres:17 + `init.sql`), `backend`, `frontend`, con variables de `.env`.
* `docker-compose.release.yml`: lo mismo con las imágenes publicadas en GHCR.

## 7. Seguridad

* Sin contraseñas en el repositorio: `.env` en `.gitignore`, `application-prod.properties` sin valores por defecto.
* Perfiles Spring: `dev` (local) y `prod` (contenedores y nube).
* OWASP Dependency-Check en cada push si existe `NVD_API_KEY` (falla con CVSS ≥ 7) + `npm audit --omit=dev --audit-level=high` + Dependabot semanal.
* Hallazgo real del CI (PR #5, run https://github.com/jakemateharol/bibliotech/actions/runs/46281307650): `npm audit` detectó
  `@angular/router` ≤ 22.2.0 (GHSA-62vg-58rm-qff7, GHSA-57xq-rjx2-v5xh) y `zod` < 4.6.6 (GHSA-mrhx-c7xc-m3w5), ambos de severidad alta.
  Se corrigió actualizando `@angular/*` a 22.3.0 y `zod` a 4.6.7 (commit `9e886fc`) y el CI volvió a verde.
