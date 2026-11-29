# Prueba del camino básico

## 1. `PrestamoService.registrarPrestamo(estudianteId, libroId)` (RN-03)

### Nodos

| Nodo | Sentencia |
|---|---|
| 1 | Buscar libro · **P1** ¿libro == null? |
| 2 | Lanzar 404 "No existe el libro" |
| 3 | **P2** ¿ejemplares ≤ 0? |
| 4 | Lanzar 409 "sin ejemplares disponibles" |
| 5 | Buscar estudiante · **P3** ¿estudiante == null? |
| 6 | Lanzar 404 "No existe el estudiante" |
| 7 | **P4** ¿estudiante no ACTIVO? |
| 8 | Lanzar 409 "no está ACTIVO" |
| 9 | Contar préstamos activos · **P5** ¿activos ≥ 3? |
| 10 | Lanzar 409 "ya tiene 3 préstamos activos" |
| 11 | Bajar un ejemplar, guardar libro y préstamo ACTIVO |
| F | Fin |

### Grafo de flujo

```mermaid
flowchart TD
    N1((1)) -->|sí| N2((2))
    N1 -->|no| N3((3))
    N3 -->|sí| N4((4))
    N3 -->|no| N5((5))
    N5 -->|sí| N6((6))
    N5 -->|no| N7((7))
    N7 -->|sí| N8((8))
    N7 -->|no| N9((9))
    N9 -->|sí| N10((10))
    N9 -->|no| N11((11))
    N2 --> F((F))
    N4 --> F
    N6 --> F
    N8 --> F
    N10 --> F
    N11 --> F
```

### Complejidad ciclomática

* Nodos predicado: P1…P5 → **V(G) = P + 1 = 5 + 1 = 6**
* Aristas − nodos + 2 = 16 − 12 + 2 = **6**
* Regiones del grafo = **6**

### Caminos independientes y casos de prueba

| Camino | Recorrido | Datos | Resultado esperado | Prueba |
|---|---|---|---|---|
| C1 | 1-2-F | libro inexistente | 404 | `camino1LibroNoExiste` |
| C2 | 1-3-4-F | libro con 0 ejemplares | 409 | `camino2SinEjemplares` |
| C3 | 1-3-5-6-F | estudiante inexistente | 404 | `camino3EstudianteNoExiste` |
| C4 | 1-3-5-7-8-F | estudiante SUSPENDIDO | 409 | `camino4EstudianteNoActivo` |
| C5 | 1-3-5-7-9-10-F | estudiante con 3 préstamos activos | 409, el stock no cambia | `camino5LimiteDePrestamos` |
| C6 | 1-3-5-7-9-11-F | todo válido (2 activos) | préstamo ACTIVO, ejemplares 2 → 1 | `camino6PrestamoRegistrado` |

Clase: `backend/src/test/java/upeu/bibliotech_v2/unitarias/CaminoBasicoRegistrarPrestamoTest.java`

## 2. `PrestamoService.devolverLibro(prestamoId)` (RN-04)

| Nodo | Sentencia |
|---|---|
| 1 | Buscar préstamo · **P1** ¿préstamo == null? |
| 2 | Lanzar 404 "No existe el préstamo" |
| 3 | **P2** ¿préstamo no ACTIVO? |
| 4 | Lanzar 409 "ya fue devuelto" |
| 5 | Subir un ejemplar, guardar libro, préstamo → DEVUELTO |
| F | Fin |

```mermaid
flowchart TD
    N1((1)) -->|sí| N2((2))
    N1 -->|no| N3((3))
    N3 -->|sí| N4((4))
    N3 -->|no| N5((5))
    N2 --> F((F))
    N4 --> F
    N5 --> F
```

**V(G) = 2 + 1 = 3** (aristas 7 − nodos 6 + 2 = 3).

| Camino | Recorrido | Datos | Resultado esperado | Prueba |
|---|---|---|---|---|
| C1 | 1-2-F | préstamo inexistente | 404 | `camino1PrestamoNoExiste` |
| C2 | 1-3-4-F | préstamo DEVUELTO | 409, el stock no cambia | `camino2YaDevuelto` |
| C3 | 1-3-5-F | préstamo ACTIVO | DEVUELTO, ejemplares 0 → 1 (DISPONIBLE) | `camino3DevolucionCorrecta` |

Clase: `backend/src/test/java/upeu/bibliotech_v2/unitarias/CaminoBasicoDevolverLibroTest.java`
