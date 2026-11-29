# Estrategia de entrega · BiblioTech en Render

## Contexto real del despliegue

| Elemento | Valor en el proyecto |
|---|---|
| Plataforma | Render, plan gratuito (`render.yaml`) |
| Servicios | `bibliotech-backend` y `bibliotech-frontend` (`runtime: image`, **1 instancia cada uno**) y la base `bibliotech-db` (PostgreSQL) |
| Artefacto | Imagen inmutable por versión: `ghcr.io/jakemateharol/bibliotech-{backend,frontend}:X.Y.Z` (más `latest` y la etiqueta git `vX.Y.Z`) |
| Disparo | `cd.yml` llama al Deploy Hook de Render con `imgURL=...:X.Y.Z` (la versión exacta) |
| Verificación | `healthCheckPath: /api/libros` en Render y prueba de humo `HTTP 200` en `$APP_URL/api/libros` al final de `cd.yml` |
| Esquema de BD | `spring.jpa.hibernate.ddl-auto=update`: Hibernate solo **agrega** tablas y columnas, nunca borra |

## Estrategia elegida: despliegue sin caída de Render (rolling con 1 instancia y health check)

En cada despliegue, Render levanta la instancia nueva con la imagen indicada y espera a que su health check (`/api/libros`) responda.
Solo entonces le pasa el tráfico y apaga la anterior. Si el health check falla, la versión anterior sigue atendiendo.
Con una sola instancia, esto equivale a un **rolling update de un paso**: el cambio de versión es instantáneo y sin cortes,
y lo gestiona la plataforma.

### Por qué esta y no las otras

| Estrategia | ¿Sirve para BiblioTech en Render gratuito? |
|---|---|
| **Rolling (elegida)** | Sí. Viene incluida en Render, no exige infraestructura extra y el health check evita publicar una versión que no arranca. Encaja con un sistema académico de bajo tráfico y una sola instancia. |
| Blue-green | Habría que duplicar los servicios (`-blue` y `-green`) y cambiar a mano la URL o el DNS. En el plan gratuito eso duplica servicios que se duermen por inactividad, y la base de datos seguiría siendo compartida, así que no aísla el esquema. Aporta poco sobre el rolling de Render. |
| Canary | Necesita repartir un porcentaje del tráfico entre dos versiones. Render no ofrece ese reparto dentro de un servicio y con una sola instancia no hay cómo enviar, por ejemplo, el 10 % a la versión nueva. |

### Reglas que hacen seguro el despliegue

1. **Nada llega a `main` sin pasar el CI**: el ruleset `Proteger main` exige PR y los checks Backend, Frontend, Seguridad y SonarCloud.
2. **Versión inmutable**: se despliega `:X.Y.Z` y no `latest`, así se sabe exactamente qué está en producción y se puede volver atrás.
3. **Health check y prueba de humo**: si `/api/libros` no responde, Render no cambia el tráfico y `cd.yml` marca el despliegue como fallido.
4. **Cambios de BD compatibles hacia atrás** (*expand/contract*): con `ddl-auto=update` solo se agregan columnas. Una columna que se va a quitar
   primero deja de usarse en una versión y se elimina en una posterior. Así la versión anterior sigue funcionando sobre el esquema nuevo.

## Rollback

| Situación | Cómo se vuelve atrás | Tiempo |
|---|---|---|
| La versión nueva no arranca | Automático: Render no la activa porque no pasa el health check, y la anterior sigue en servicio | 0 (no llega a producción) |
| La versión nueva arranca pero tiene un error funcional | **Opción A:** Render → servicio → *Deploys* → elegir el despliegue anterior → **Rollback** | Minutos |
| | **Opción B (desde GitHub):** volver a desplegar la imagen anterior con su Deploy Hook: `curl -X POST "$RENDER_DEPLOY_HOOK_BACKEND&imgURL=ghcr.io/jakemateharol/bibliotech-backend:<versión anterior>"` (y lo mismo con el frontend) | Minutos |
| Hay que corregir el código | `git revert` del merge en una rama `fix/*` → PR a `develop` → PR a `main` con `VERSION` subida en un PATCH (por ejemplo `1.0.1`). El pipeline vuelve a probar, publicar y desplegar | Lo que tarde el pipeline |

Después de un rollback no se reescribe la historia: `main` y las imágenes publicadas se conservan, y la corrección entra como una versión nueva.
