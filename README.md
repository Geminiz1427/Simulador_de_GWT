# G08 — Simulador simbólico de espacio de trabajo global (CC-232, 2026-2)

Proyecto individual. El proyecto es un simulador de espacio de trabajo global(GWT, por sus siglas en inglés)
En esta simulación módulos simbólicos compiten por un único canal de difusión por tick; la agenda decide qué señal se difunde (FIFO o prioridad) y la difusión se calcula por BFS sobre la red de módulos. Es un modelo abstracto: no se infiere nada sobre consciencia, ni la actividad neuronal.

## Requisitos
- Bash (Linux, WSL o Git Bash) y JDK 17 o superior con `javac` en el PATH. Se compila con `--release 17`; probado con OpenJDK 21.

## Cómo compilar y probar
```bash
bash test.sh                                           # ejecuta todas las pruebas
bash test.sh --case S13                                # un caso: S01..S13 o E2E
bash run.sh --input data/demo --output results/demo    # simula la entrada de ejemplo
bash run.sh --input data/demo --output results/demo_fifo --agenda fifo
```
`test.sh` termina con código 0 si todo pasa, 1 si algún caso falla y 2 si el caso pedido no existe.

## Qué contiene el repositorio ahora
| Ruta | Contenido |
|---|---|
| `docs/CONTRATO.md` | Decisiones del simulador: orden dentro de un tick, prioridad y desempate, validación, entradas y salidas |
| `docs/ARQUITECTURA.md` | Mapa de clases y de dependencias (se amplía en cada commit) |
| `docs/evidencia/A.md` | Matriz de las semanas acreditadas: operación, invariante, costo, prueba y traza |
| `src/workspace/` | `SignalLedger`, `IntList` (S01) · `SignalJournal` (S02) · `BroadcastQueue`, `IntStack` (S03) · `SignalIds` (S08, S09) ,`SignalOrder` (S04, S05) · `BalancedSignals` (S06) · `Entry`, `EntryQueue`, `BinaryHeap`, `Agenda`, `FifoAgenda`, `BroadcastAgenda` (S07). En este commit se añade: `GraphView`, `WorkspaceGraph`, `MatrixGraph` (S11, S12) · `BroadcastTotals` (S10) · `WorkspaceTick` (S13) · `InputException`, `InputData`, `Sorts`, `Simulator`, `Report`, `Main` |
| `tests/golden/` | Salidas esperadas de esas entradas (comparación exacta) |
| `tests/workspace/TestMain.java` | Un caso por semana, con una aserción falsable y el defecto que detectaría |
| `run.sh`, `test.sh` | Scripts de ejecución y prueba |
| `CONTRIBUTIONS.md` | Registro de cambios|

## Casos de prueba disponibles
| Caso | Semana | Qué comprueba |
|---|---|---|
| `S01` | Arreglo dinámico | El registro conserva origen, clave y vencimiento al cruzar la capacidad; `IntList` conserva el orden |
| `S02` | Listas enlazadas | Quitar un borrador intermedio deja el mismo orden en la lista simple y en la doble; vaciar la lista |
| `S03` | Pilas y colas | Cola circular con wrap-around y resize; pila LIFO |
| `S04` | BST: búsqueda e inserción | No se fusionan señales del mismo tick; duplicados rechazados; inorder creciente |
| `S05` | BST: eliminación | Baja de hoja, de un hijo, de dos hijos, de raíz y de clave ausente, con enlaces `parent` consistentes |
| `S06` | AVL | Cuatro ráfagas quedan con \|factor\| ≤ 1 y alturas recomputadas iguales |
| `S07` | Heap y prioridad | Empates por id, heapify = altas sucesivas, caducadas y obsoletas descartadas; FIFO ignora la prioridad |
| `S08` | Hashing | Colisiones forzadas, baja sin perder al vecino del bucket, duplicados |
| `S09` | Factor de carga | Crece solo con n+1 > m; el rehash conserva claves y buckets |
| `S10` | Map y Set | Dos caminos al mismo receptor cuentan una vez, con Set hash y con Set AVL |
| `S11` | BFS | Niveles idénticos con lista y con matriz (diamante, aislado y 300 grafos aleatorios) |
| `S12` | DFS y componentes | Triángulo, camino y aislado: tres componentes y un ciclo |
| `S13` | Integración | Actualizar, despachar, caducar y reenviar un id con revisión tras cada paso |
| `E2E` | Flujo completo | Salidas doradas, errores de entrada y 300 casos aleatorios contra el oráculo independiente |