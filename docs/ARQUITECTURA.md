# Arquitectura y mapa del código

Este documento dice **qué hace cada archivo, de qué depende**. Se amplía con cada commit.

## Flujo de datos

```text
modules.csv, links.csv, signals.csv, ops.csv
        │  InputData: valida cada fila (rechaza y anota, no deja índices inconsistentes)
        ▼
   Simulator ── por cada tick: 1) llegadas  2) actualizaciones  3) expiración  4) un despacho + difusión
        │                         │                                              │
        │                SignalLedger (fuente de verdad)  ◀── Agenda (FIFO | prioridad)    GraphView.reach (BFS)
        ▼
   Report ── broadcasts.csv, expired.csv, stats.csv, rejected.csv
```

Regla de diseño: el **registro (`SignalLedger`)** es la única fuente de verdad del estado de cada señal. La agenda, los
receptores y las métricas son vistas derivadas: si una operación es inválida, el registro no cambia y por tanto las vistas tampoco.

## Registro y estructuras lineales o hash (semanas 1, 2, 3, 8 y 9)

Se leen en cualquier orden. Orden sugerido: `SignalLedger` → `IntList` → `BroadcastQueue` → `IntStack` → `SignalJournal` → `SignalIds`.

| Archivo | Semana | Responsabilidad | Usa |
|---|---|---|---|
| `SignalLedger` | S01 | Fuente de verdad: id, llegada, módulo, prioridad, vencimiento, estado y versión de cada señal, más el registro de sucesos del tick | — |
| `IntList` | S01 | Lista dinámica de enteros con inserción y baja por posición | — |
| `BroadcastQueue` | S03 | Cola FIFO circular de enteros (wrap-around y resize) | — |
| `IntStack` | S03 | Pila LIFO de enteros | — |
| `SignalJournal` | S02 | Diario de borradores en una lista simple (`SLList`) y una doble con centinela (`DLList`) | — |
| `SignalIds` | S08, S09 | Tabla hash con encadenamiento, clave `int` → valor `int`, con rehash al duplicar | — |
## Orden y agendas (semanas 4, 5, 6 y 7)

Orden sugerido: `SignalOrder` → `BalancedSignals` → `Entry` y `EntryQueue` → `BinaryHeap` → `Agenda` → `FifoAgenda` → `BroadcastAgenda`.

| Archivo | Semana | Responsabilidad | Usa |
|---|---|---|---|
| `SignalOrder` | S04, S05 | BST por (tick, id): búsqueda, alta, inorder y baja de 0, 1 o 2 hijos | `IntList` |
| `BalancedSignals` | S06 | AVL de ids con rotaciones LL, RR, LR y RL | — |
| `Entry` | S07 | Entrada de la agenda: señal, versión, prioridad, tick e id, con comparador total | — |
| `EntryQueue` | S07 | Interfaz de la cola de prioridad (la implementa el heap binario) | `Entry` |
| `BinaryHeap` | S07 | Min-heap binario sobre arreglo: `insert`, `extractMin`, `heapify`, `isHeap` | `Entry`, `EntryQueue` |
| `Agenda` | S07 | Interfaz común de las agendas de despacho | `SignalLedger` |
| `FifoAgenda` | S03, S07 | Agenda por orden de llegada; la prioridad no la altera | `Agenda`, `BroadcastQueue`, `SignalLedger` |
| `BroadcastAgenda` | S07 | Agenda por prioridad con borrado perezoso de entradas obsoletas y caducadas | `Agenda`, `EntryQueue`, `Entry`, `SignalLedger` |

## Red, estado, simulador y línea de comandos (semanas 10 a 13)

Orden sugerido: `GraphView` → `WorkspaceGraph` → `MatrixGraph` → `BroadcastTotals` → `WorkspaceTick` → `InputException` → `InputData` → `Sorts` → `Simulator` → `Report` → `Main`.

| Archivo | Semana | Responsabilidad | Usa |
|---|---|---|---|
| `GraphView` | S11 | Interfaz de la red (grafo no dirigido simple) con `reach` (BFS) y trabajo acumulado | — |
| `WorkspaceGraph` | S11, S12 | Listas de adyacencia ordenadas, BFS que marca al encolar, componentes y ciclos con DFS (`scanPartitions`) | `GraphView`, `IntList` |
| `MatrixGraph` | S11 | Misma interfaz con matriz de adyacencia; mismo orden de vecinos | `GraphView` |
| `BroadcastTotals` | S10 | Map de frecuencia por módulo y dos Sets de receptores únicos (hash y AVL) | `SignalIds`, `BalancedSignals` |
| `WorkspaceTick` | S13 | Un tick como composición: llegada, actualización, expiración y despacho sobre el registro | `SignalLedger`, `Agenda`, `BroadcastTotals`, `SignalIds` |
| `InputException` | — | Entrada ilegible o inválida para toda la corrida (el CLI sale con código 2) | — |
| `InputData` | — | Lee y valida los cuatro CSV; rechaza por fila y continúa | `GraphView`, `WorkspaceGraph`, `MatrixGraph`, `SignalIds`, `IntList`, `InputException` |
| `Sorts` | — | Ordenamiento por mezcla estable propio | — |
| `Simulator` | S13 | Bucle de ticks con el orden del contrato; difunde con BFS | `InputData`, `Agenda`, `GraphView`, `SignalLedger`, `SignalIds`, `Sorts`, `IntList` |
| `Report` | — | Escribe `broadcasts.csv`, `expired.csv`, `stats.csv` y `rejected.csv` | `Simulator`, `InputData`, `Agenda`, `Sorts`, `IntList` |
| `Main` | — | CLI: `--input`, `--output`, `--agenda fifo|prioridad` | `InputData`, `Simulator`, `Report`, agendas |

## Extensión CS166, generador, carga externa y campaña (semana 13 y extensión)

Orden sugerido: `PairingHeap` → `Generator` → `MovingAi` → `benchmark.sh` → `scripts/`.

| Archivo | Semana | Responsabilidad | Usa |
|---|---|---|---|
| `PairingHeap` | CS166 | Heap enlazado con la misma interfaz que el heap binario: alta O(1), extracción con emparejamiento en dos pasadas | `Entry`, `EntryQueue` |
| `Main` (modificado) | — | Añade `--agenda pairing`, que usa `BroadcastAgenda` con `PairingHeap` | `PairingHeap` |
| `Generator` | — | Genera redes y señales de los tres regímenes con un LCG propio y semilla | — |
| `MovingAi` | — | Importa las primeras 48 celdas transitables del mapa 16room_000 como módulos y canales | `WorkspaceGraph` |
| `benchmark.sh` | — | Campaña: perfiles `principal`, `cs166` y `externa`; escribe resúmenes, crudos, huellas y plataforma | `Generator`, `MovingAi`, `Main` |
| `scripts/generar_hashes.sh`, `scripts/verificar_datos.sh` | — | Huellas SHA-256 y reproducción de la carga externa | `MovingAi` |
Los experimentos solo cambian la agenda (`--agenda`): el simulador, el contrato y las entradas son los mismos para las dos variantes.

Pruebas: `tests/workspace/Oracle.java` reimplementa el contrato con `java.util` y búsqueda lineal, sin compartir código con `src/`,
y `tests/golden/` guarda las salidas esperadas de `data/demo` y `data/demo_invalid`.