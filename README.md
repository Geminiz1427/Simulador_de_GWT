# G08 — Simulador simbólico de espacio de trabajo global (CC-232, 2026-2)

Proyecto final individual de CC-232 (Algoritmos y Estructuras de Datos en Java, 2026-2). El proyecto es un simulador de espacio de trabajo global(GWT, por sus siglas en inglés)
En esta simulación un conjunto de módulos simbólicos compite por un único canal de difusión: en cada tick se despacha 
como máximo una señal y se difunde por BFS a los módulos alcanzables. Se compara una agenda FIFO con una agenda por prioridad, y dos 
colas de prioridad (heap binario y pairing heap, extensión de Stanford CS166).

## Requisitos
- Bash (Linux, WSL o Git Bash) y JDK 17 o superior con `javac` en el PATH. Se compila con `--release 17`; probado con OpenJDK 21.
- `sha256sum` y `awk` (vienen con Linux, WSL y Git Bash). Sin red una vez presentes los datos.
- No se usa ninguna biblioteca externa ni colecciones de `java.util` en el núcleo (el verificador `Oracle` de las pruebas sí las usa).

## Cómo compilar y probar
```bash
bash test.sh                                           # todas las pruebas (16 casos)
bash test.sh --case S13                                # un caso: S01..S13, E2E, CS166, EXT
bash run.sh --input data/demo --output results/demo    # simulación de ejemplo (agenda por prioridad)
bash run.sh --input data/demo --output results/demo_pairing --agenda pairing   # fifo | prioridad | pairing
bash benchmark.sh --profile principal --seeds data/seeds.csv --output results/principal.csv
bash benchmark.sh --profile cs166     --seeds data/seeds.csv --output results/cs166.csv
bash benchmark.sh --profile externa   --seeds data/seeds.csv --output results/externa.csv
bash scripts/verificar_datos.sh                        # huellas SHA-256 y reproducción de la carga externa
```
Códigos de salida de `run.sh`: 0 correcto · 2 uso incorrecto o entrada inválida para la corrida · 1 fallo interno o de escritura.
La campaña completa (22 corridas) tarda unos segundos; el tiempo de reloj no es métrica (ver `experiments/protocol.md`).
`test.sh` termina con código 0 si todo pasa, 1 si algún caso falla y 2 si el caso pedido no existe.

## Estructura
| Ruta | Contenido |
|---|---|
| `src/workspace/` | Núcleo, simulador, CLI, generador y importador (clases y dependencias en `docs/ARQUITECTURA.md`) |
| `tests/workspace/`, `tests/golden/` | Pruebas, verificador independiente y salidas esperadas |
| `data/` | Entradas de ejemplo, mapa de Moving AI, semillas, procedencia, manifiesto y huellas |
| `experiments/` | Protocolo experimental (con historial de versiones) y configuración congelada |
| `scripts/` | Verificación de datos y generación de huellas |
| `results/` | Resúmenes CSV, resultados crudos por corrida, huellas de entradas, plataforma y los resultados de la versión 1 |
| `docs/` | Contrato, arquitectura, matriz de 13 semanas, ficha de investigación e informe técnico |

## Entregables
| Qué | Dónde |
|---|---|
| Informe técnico | [`docs/Informe_Tecnico.md`](docs/Informe_Tecnico.md) |
| Matriz de las 13 semanas (evidencia individual) | [`docs/evidencia/A.md`](docs/evidencia/A.md) |
| Investigación CS166 (ficha) | [`docs/research/A.md`](docs/research/A.md) |
| Contrato del simulador | [`docs/CONTRATO.md`](docs/CONTRATO.md) |
| Mapa de clases | [`docs/ARQUITECTURA.md`](docs/ARQUITECTURA.md) |
| Protocolo y configuración congelada | [`experiments/protocol.md`](experiments/protocol.md), [`experiments/configuration.json`](experiments/configuration.json) |
| Procedencia de datos | [`data/SOURCES.md`](data/SOURCES.md), [`data/manifest.csv`](data/manifest.csv), [`data/SHA256SUMS.txt`](data/SHA256SUMS.txt) |
| Resultados | [`results/`](results/) |
| Contribuciones y declaraciones | [`CONTRIBUTIONS.md`](CONTRIBUTIONS.md), [`DECLARACIONES.md`](DECLARACIONES.md) |

## Casos de prueba 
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
| `CS166` | Pairing heap | Mismo despacho que el heap binario con empates, actualizaciones y caducadas |
| `EXT` | Carga externa | Importador del mapa (2×2, muro, límite, errores) y mapa real contra un verificador independiente |

**Nota:** Las conclusiones se refieren al simulador abstracto y a las entradas descritas en el informe. 
La campaña usa una semilla por perfil y conteos deterministas; no se afirma nada sobre tiempo de reloj.