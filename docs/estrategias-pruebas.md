# Estrategia integral de pruebas · BiblioTech V2

## 1. Objetivo

Comprobar que las reglas RN-01 a RN-04 se cumplen en cada capa (dominio, servicio, API, interfaz)
y que el sistema completo funciona de extremo a extremo, con cobertura de código ≥ 80 %.

## 2. Pirámide de pruebas

| Nivel | Herramienta | Ubicación | Cantidad | Qué valida |
|---|---|---|---|---|
| Unitarias (AAA) | JUnit 5 | `backend/src/test/java/.../unitarias/ValidadorLibroTest`, `ValidadorEstudianteTest` | 15 | RN-01 y RN-02: campos obligatorios, valores límite de ejemplares (-1, 0) |
| Caja blanca: camino básico | JUnit 5 + Mockito | `unitarias/CaminoBasicoRegistrarPrestamoTest`, `CaminoBasicoDevolverLibroTest` | 6 + 3 | Un caso por camino independiente (V(G)=6 y V(G)=3), ver [camino-basico.md](camino-basico.md) |
| Servicio con dobles | Mockito (`@Mock`, `@InjectMocks`, `verify(save)`, `verify(never())`, `ArgumentCaptor`) | `mockito/PrestamoServiceMockitoTest`, `CatalogoServiceMockitoTest` | 7 + 7 | Que se guarde solo cuando la regla lo permite |
| Capa web | `@WebMvcTest` + MockMvc | `integracion/LibroControllerWebTest`, `PrestamoControllerWebTest` | 6 + 9 | Códigos 200, 201, 400, 404, 409 y cuerpo de error |
| Integración | `@SpringBootTest` + H2 | `integracion/PrestamoServiceIntegrationTest`, `BibliotechApiIntegrationTest` | 3 + 2 | Servicios, JPA y API reales con datos controlados (se limpian en `@BeforeEach`) |
| Frontend | Angular TestBed + HttpTestingController (Vitest) | `frontend/src/app/**/*.spec.ts` | 23 | Servicios HTTP, validaciones de formularios, mensajes de éxito y error |
| E2E | Cypress | `e2e/cypress/e2e/` | 3 flujos / 6 pruebas | Registrar libro, registrar estudiante, prestar y devolver |
| API | Postman + Newman | `postman/coleccion.json` | 20 requests / 37 aserciones | Contrato de la API y encadenamiento de datos |
| Rendimiento | JMeter | `performance/bibliotech-carga.jmx` | 2 escenarios | Tiempo de respuesta y errores bajo carga |

## 3. Técnicas de diseño de casos

* **Partición de equivalencia:** campos con valor / vacíos / nulos; estudiante ACTIVO / no ACTIVO.
* **Valores límite:** ejemplares `-1` (inválido), `0` (válido, NO_DISPONIBLE), `1` (DISPONIBLE);
  préstamos activos `2` (permite el tercero) y `3` (rechaza el cuarto).
* **Camino básico (McCabe):** grafo de flujo de `registrarPrestamo()` y `devolverLibro()`.
* **Patrón AAA** (Arrange · Act · Assert) en todas las pruebas, marcado con comentarios.

## 4. Datos de prueba

* Backend: H2 en memoria (`backend/src/test/resources/application.properties`) en modo PostgreSQL.
  Cada clase de integración borra las tablas y crea sus propios registros.
* E2E y Postman: ISBN y DNI con un sufijo basado en la hora, para poder repetir la ejecución sin conflictos.

## 5. Cobertura (JaCoCo)

`mvn verify` genera `backend/target/site/jacoco/index.html` y falla si las líneas o las ramas bajan del 80 %
(`jacoco:check` en `pom.xml`). Resultado: **94,9 % de líneas y 98,3 % de ramas**.

## 6. Criterios de salida

1. Todas las pruebas en verde en el CI (`ci.yml`).
2. Cobertura JaCoCo ≥ 80 % (líneas y ramas).
3. Quality gate de SonarCloud aprobado.
4. Sin vulnerabilidades con CVSS ≥ 7 en OWASP Dependency-Check.
5. Los 3 flujos Cypress y la colección Postman sin fallos contra el entorno levantado.

## 7. Resultados

| Suite | Resultado | Evidencia |
|---|---|---|
| `mvn verify` | 65/65 ✔ · JaCoCo 94,9 % / 98,3 % | `docs/evidencias/u1-mvn-verify.txt` · `.png` |
| `ng test` | 23/23 ✔ · líneas 97,65 % | `docs/evidencias/u1-ng-test.txt` · `.png` |
| Cypress | 6/6 ✔ | `docs/evidencias/u1-cypress.txt` · `.png` |
| Newman | 20 requests · 37/37 aserciones ✔ | `docs/evidencias/u1-newman.txt` · `.png` |
