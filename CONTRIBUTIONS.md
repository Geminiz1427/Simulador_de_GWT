# Contribuciones

Proyecto individual (rol A). Este archivo registra qué contiene cada commit.
Este proyecto es realizado unicamente por mi persona, por lo que todos los añadidos
se atribuyen a mi persona.

## Commits
| N.º | Título | Contenido | Verificación | SHA |
|---|---|---|---|---|
| 1 | Contrato y estructuras base | `docs/CONTRATO.md`; S01 `SignalLedger`, `IntList`; S02 `SignalJournal`; S03 `BroadcastQueue`, `IntStack`; S08/S09 `SignalIds` | `bash test.sh` (5 casos: S01, S02, S03, S08, S09) | 9de757c|
| 2 | Árboles, heap y agendas | S04/S05 `SignalOrder`; S06 `BalancedSignals`; S07 `Entry`, `EntryQueue`, `BinaryHeap`, `Agenda`, `FifoAgenda`, `BroadcastAgenda` | `bash test.sh` (9 casos: S01 a S09) | 5d6eb6a |
| 3 | Red, tick integrado y línea de comandos | S10 `BroadcastTotals`; S11/S12 `GraphView`, `WorkspaceGraph`, `MatrixGraph`; S13 `WorkspaceTick`; `InputData`, `Simulator`, `Report`, `Main`; `run.sh`; `data/demo*`; `tests/golden`; `Oracle` | `bash test.sh` (14 casos: S01 a S13 y E2E  ) | se colocará en el siguiente commit|
| 4 | Extensión CS166, datos externos, campaña y documentación final | `PairingHeap`; `Generator`; `MovingAi`; `benchmark.sh`; `scripts/`; datos con procedencia y huellas; protocolo v2; resultados; informe; ficha CS166; declaraciones | `bash test.sh` (16 casos) y `bash benchmark.sh --profile ...` | se colocará en el siguiente commit |

Estos commits hacen referencia a commits que hacen contribuciones notables al repositorio.

**Nota**: E2E son las siglas de end-to-end(de punta a punta). No es una semana: es un caso de prueba que ejecuta el programa completo, desde leer los CSV de entrada hasta escribir los CSV de salida, en lugar de probar una estructura aislada. Es el caso de prueba tests/workspace/TestMain.java.

## Uso de IA y atribución
Este repositorio fue desarrollado con ayuda de herramientas de IA, revisando, corregiendo y filtrando lo entregado por la IA. La declaración completa está en [`DECLARACIONES.md`](DECLARACIONES.md).
## Fuentes del curso
Las estructuras de las semanas 1 a 13 parten de las plantillas e invariantes del repositorio `kapumota/CC-232-Java` (basadas en
Open Data Structures, de Pat Morin). El origen y los cambios de cada semana están en `docs/evidencia/A.md`.
