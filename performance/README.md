# Pruebas de rendimiento · JMeter

Plan: `bibliotech-carga.jmx` (JMeter 5.6).

| Grupo | Qué hace | Aserciones |
|---|---|---|
| setUp | `POST /api/libros` con 100 000 ejemplares (para no agotar el stock) | 201 |
| GET /api/libros | Consulta del catálogo | 200 y tiempo ≤ `SLA_MS` |
| POST /api/prestamos | Cada usuario crea un estudiante y registra un préstamo | 201 y tiempo ≤ `SLA_MS` |

## Ejecutar (modo no gráfico)

Con el backend levantado (`docker compose up -d` o `mvn spring-boot:run`):

```bash
# Carga nominal: 50 usuarios, rampa de 10 s, 20 iteraciones
jmeter -n -t performance/bibliotech-carga.jmx -l performance/resultados/nominal.jtl \
       -e -o performance/resultados/nominal

# Estrés: 200 usuarios
jmeter -n -t performance/bibliotech-carga.jmx -JUSUARIOS=200 -JRAMPA=20 \
       -l performance/resultados/estres.jtl -e -o performance/resultados/estres

# Contra el despliegue HTTPS
jmeter -n -t performance/bibliotech-carga.jmx -JPROTOCOL=https -JHOST=bibliotech-frontend-o8zi.onrender.com -JPORT=443 \
       -JUSUARIOS=10 -l performance/resultados/nube.jtl
```

El reporte HTML queda en `performance/resultados/<escenario>/index.html`.

Nota: cada usuario del grupo POST registra un préstamo por iteración con un estudiante nuevo,
así no choca con el límite de 3 préstamos activos (RN-03).

## Parámetros

| Propiedad | Por defecto |
|---|---|
| `HOST` / `PORT` / `PROTOCOL` | `localhost` / `8080` / `http` |
| `USUARIOS` | 50 |
| `RAMPA` (s) | 10 |
| `ITERACIONES` | 20 |
| `SLA_MS` | 1000 |
