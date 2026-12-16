# G08 — Simulador simbólico de espacio de trabajo global (CC-232, 2026-2)

Proyecto individual. El proyecto es un simulador de espacio de trabajo global(GWT, por sus siglas en inglés)
En esta simulación módulos simbólicos compiten por un único canal de difusión por tick; la agenda decide qué señal se difunde (FIFO o prioridad) y la difusión se calcula por BFS sobre la red de módulos. Es un modelo abstracto: no se infiere nada sobre consciencia, ni la actividad neuronal.

## Requisitos
- Bash (Linux, WSL o Git Bash) y JDK 17 o superior con `javac` en el PATH. Se compila con `--release 17`; probado con OpenJDK 21.

## Cómo compilar y probar
```bash
bash test.sh                 # compila src/ y tests/ y ejecuta todos los casos
bash test.sh --case S01      # un solo caso
```
`test.sh` termina con código 0 si todo pasa, 1 si algún caso falla y 2 si el caso pedido no existe.

## Qué contiene este commit
| Ruta | Contenido |
|---|---|
| `docs/CONTRATO.md` | Decisiones del simulador: orden dentro de un tick, prioridad y desempate, validación, entradas y salidas |
| `docs/ARQUITECTURA.md` | Mapa de clases y de dependencias (se amplía en cada commit) |
| `docs/evidencia/A.md` | Matriz de las semanas acreditadas: operación, invariante, costo, prueba y traza |
| `src/workspace/` | `SignalLedger`, `IntList` (S01) · `SignalJournal` (S02) · `BroadcastQueue`, `IntStack` (S03) · `SignalIds` (S08, S09) |
| `tests/workspace/TestMain.java` | Un caso por semana, con una aserción falsable y el defecto que detectaría |
| `CONTRIBUTIONS.md` | Registro de cambios|

## Casos de prueba disponibles
| Caso | Semana | Qué comprueba |
|---|---|---|
| `S01` | Arreglo dinámico | El registro conserva origen, clave y vencimiento al cruzar la capacidad; `IntList` conserva el orden |
| `S02` | Listas enlazadas | Quitar un borrador intermedio deja el mismo orden en la lista simple y en la doble; vaciar la lista |
| `S03` | Pilas y colas | Cola circular con wrap-around y resize; pila LIFO |
| `S08` | Hashing | Colisiones forzadas, baja sin perder al vecino del bucket, duplicados |
| `S09` | Factor de carga | Crece solo con n+1 > m; el rehash conserva claves y buckets |
