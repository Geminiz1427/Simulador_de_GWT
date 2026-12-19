# Informe técnico — G08, simulador simbólico de espacio de trabajo global

Individual (rol A). CC-232, Algoritmos y Estructuras de Datos en Java, 2026-2.

**Resumen.** Un simulador de ticks despacha como máximo una señal por tick y la difunde por BFS a los módulos alcanzables. Se compara una agenda FIFO con una
agenda por prioridad (heap binario) en tres tamaños y tres regímenes de carga, y el heap binario con un pairing heap (extensión CS166). Con cola larga, la prioridad
baja la mediana de espera urgente de 32–134 a 1–2 ticks y elimina las caducidades urgentes, a costa de más caducidades ordinarias; el pairing
hace 65.9 % menos comparaciones que el heap binario en la entrada adversarial de 2048 señales. Todo se refiere al simulador abstracto.

## 1. Problema, pregunta e hipótesis
Módulos simbólicos compiten por un único canal por tick; cada señal tiene id, prioridad (0 = más urgente; urgentes 0–2) y vencimiento. Preguntas del enunciado:
(principal) ¿la prioridad baja el retraso de las urgentes frente a FIFO y qué efecto tiene sobre las demás?; (1) ¿cómo afectan a la cobertura los módulos aislados?;
(2) ¿en qué carga vence un heap enlazado a uno binario con igual política? **Hipótesis:** en ráfagas mixtas, la prioridad reduce la mediana de espera urgente, pero puede aumentar la espera de las ordinarias.
Las predicciones numéricas se fijaron en [`experiments/protocol.md`](../experiments/protocol.md) antes de la campaña v2.

## 2. Literatura
Open Data Structures (Morin) y el repositorio del curso para las semanas 1 a 13; Fredman et al. (1986) y Pettie (2006) para el pairing heap; el catálogo de Stanford CS166
(Handout 09); Sturtevant (2012) para el mapa de Moving AI. Detalle y anotaciones en [`docs/research/A.md`](research/A.md).

## 3. Diseño y contratos
Flujo: lectura y validación de CSV → registro de señales (fuente de verdad) → agenda intercambiable → difusión por BFS → métricas. El contrato completo está en
[`CONTRATO.md`](CONTRATO.md): orden dentro del tick (llegadas, actualizaciones, expiración, un despacho), prioridad con desempate (prioridad, tick, id), una señal con tick = vencimiento
ya está caducada, un id no se reutiliza y una actualización no revive señales finalizadas, rechazo por fila con continuidad, y códigos de salida 0, 2 y 1. El mapa de clases está en [`ARQUITECTURA.md`](ARQUITECTURA.md).

## 4. Correctitud y costos
- **Invariantes** por operación en [`evidencia/A.md`](evidencia/A.md), con la prueba que los falsaría (`bash test.sh --case SNN`).
- **Oráculo independiente.** El caso `E2E` compara el simulador con una reimplementación del contrato basada en `java.util` y búsqueda lineal sobre 300 entradas aleatorias, además de las salidas doradas de `data/demo` y `data/demo_invalid`.
- **Equivalencia de agendas.** `CS166` verifica que heap binario y pairing despachan lo mismo con empates, actualizaciones y caducadas.
- **Costos.** Alta y extracción del heap binario O(log n); pairing: alta O(1), extracción O(log n) amortizado y O(n) en el peor caso de una extracción; BFS O(V+E) con lista y O(V²) con matriz; hash esperado O(1), rehash Θ(n+m).

## 5. Las 13 semanas
Matriz completa con operación, invariante, costo, prueba y traza en [`evidencia/A.md`](evidencia/A.md). Todas tienen una prueba ejecutable y falsable.

## 6. Extensión avanzada (CS166)
Pairing heap con la misma interfaz que el heap binario (`EntryQueue`); sin `decrease-key`: las actualizaciones insertan una versión nueva y las obsoletas se descartan al extraer. Ficha, referencias, contraejemplo y limitaciones en [`research/A.md`](research/A.md).

## 7. Datos y método
- **Generador propio** (`Generator`, LCG con semilla en `data/seeds.csv`): tamaños 128/512/2048 señales con 12/24/48 módulos; regímenes `normal` (una señal cada 2 ticks, control sin cola), `estructurado` (8 señales por ráfaga cada 3 ticks) y `adversarial` (16 señales por ráfaga cada 10 ticks, con repriorización). El último doceavo de los módulos queda aislado.
- **Carga externa:** 48 primeras celdas transitables de `16room_000.map` (Moving AI) con 512 señales sintéticas adversariales. Procedencia, licencia y huellas en [`data/SOURCES.md`](../data/SOURCES.md).
- **Protocolo:** conteos deterministas, una corrida por variante y configuración (18 + 2 + 2 corridas), sin reloj de pared. Historial v1 → v2 en [`experiments/protocol.md`](../experiments/protocol.md); la v1 mostró que dos de los tres regímenes no formaban cola y se rediseñó el generador sin cambiar hipótesis ni métricas. Resultados v1 conservados en `results/v1/`.
- **Reproducir:** `bash benchmark.sh --profile principal --seeds data/seeds.csv --output results/principal.csv` (análogo para `cs166` y `externa`); crudos en `results/raw/`.

## 8. Resultados
### 8.1 Comparación principal: FIFO frente a prioridad (`results/principal.csv`, comando de la sección 7)
| Régimen | Mód./señales | Agenda | Desp. | Cad. urg. | Cad. ord. | Esp. med. urgente | Esp. med. ordinaria | Cobertura media | Sin cobertura |
|---|---|---|---|---|---|---|---|---|---|
| normal | 12/128 | fifo | 128 | 0 | 0 | 0 | 0 | 0.8239 | 1 |
| normal | 12/128 | prioridad | 128 | 0 | 0 | 0 | 0 | 0.8239 | 1 |
| estructurado | 12/128 | fifo | 85 | 13 | 30 | 33 | 26 | 0.7807 | 1 |
| estructurado | 12/128 | prioridad | 79 | 0 | 49 | 1 | 24 | 0.8285 | 1 |
| adversarial | 12/128 | fifo | 128 | 0 | 0 | 32 | 27 | 0.8239 | 1 |
| adversarial | 12/128 | prioridad | 126 | 0 | 2 | 2 | 38 | 0.8225 | 1 |
| normal | 24/512 | fifo | 512 | 0 | 0 | 0 | 0 | 0.8114 | 2 |
| normal | 24/512 | prioridad | 512 | 0 | 0 | 0 | 0 | 0.8114 | 2 |
| estructurado | 24/512 | fifo | 231 | 89 | 192 | 40 | 39 | 0.7787 | 2 |
| estructurado | 24/512 | prioridad | 224 | 0 | 288 | 1 | 19 | 0.8030 | 2 |
| adversarial | 24/512 | fifo | 439 | 30 | 43 | 90 | 84 | 0.8070 | 2 |
| adversarial | 24/512 | prioridad | 404 | 0 | 108 | 2 | 25 | 0.8136 | 2 |
| normal | 48/2048 | fifo | 2048 | 0 | 0 | 0 | 0 | 0.8327 | 4 |
| normal | 48/2048 | prioridad | 2048 | 0 | 0 | 0 | 0 | 0.8327 | 4 |
| estructurado | 48/2048 | fifo | 810 | 354 | 884 | 41 | 41 | 0.8324 | 4 |
| estructurado | 48/2048 | prioridad | 796 | 0 | 1252 | 1 | 25 | 0.8356 | 4 |
| adversarial | 48/2048 | fifo | 1419 | 182 | 447 | 134 | 134 | 0.8259 | 4 |
| adversarial | 48/2048 | prioridad | 1360 | 0 | 688 | 2 | 8 | 0.8315 | 4 |

- **Control.** En `normal` no hay cola: FIFO y prioridad dan resultados idénticos en los tres tamaños.
- **Espera urgente.** En `estructurado` y `adversarial` la mediana de espera urgente pasa de 32–134 ticks (FIFO) a 1–2 (prioridad), y las caducidades urgentes pasan de 668 a 0 sumando los seis casos.
- **Señales ordinarias.** Sus caducidades suben de 1596 a 2387 sumando los seis casos, y suben en los seis. La mediana de espera de las ordinarias **despachadas** baja en 5 de 6 casos (26–134 a 8–38): es en buena parte sesgo de supervivencia (las ordinarias que habrían esperado más caducan y no entran en la mediana). Solo sube en `adversarial` con 12 módulos (27 → 38 ticks; FIFO caducó 0 señales), donde casi no hay caducidades y por tanto casi no hay sesgo: ahí se ve el aumento de la espera ordinaria que anticipa la hipótesis.
- **Cobertura (subpregunta 1).** Los módulos sin cobertura coinciden con los aislados (12 mód.: 1, 24 mód.: 2, 48 mód.: 4) en todas las corridas; la cobertura media está entre 0.78 y 0.84, por debajo de 1 por esos módulos, y las dos agendas difieren como máximo en 0.05 porque despachan señales de distintos orígenes.

### 8.2 CS166: heap binario frente a pairing (`results/cs166.csv`)
| Agenda | Despachadas | Caducadas | Comparaciones | Entradas retenidas (máx.) |
|---|---|---|---|---|
| Heap binario | 1360 | 688 | 55 574 | 1081 |
| Pairing heap | 1360 | 688 | 18 953 | 1081 |

Las salidas y los descartes coinciden; el pairing hace 65.9 % menos comparaciones en esta entrada (subpregunta 2: gana con cola larga y repriorización; con colas de uno o dos elementos empatan).

### 8.3 Carga externa (`results/externa.csv`)
| Agenda | Despachadas | Cad. urg. | Cad. ord. | Esp. med. urgente | Esp. med. ordinaria | Cobertura media |
|---|---|---|---|---|---|---|
| FIFO | 440 | 24 | 48 | 85 | 83 | 1.0000 |
| Prioridad | 405 | 0 | 107 | 2 | 18 | 1.0000 |

Sobre la red de 48 celdas (sin módulos aislados, cobertura 1,0) se repite el patrón: la prioridad baja la espera urgente y elimina las caducidades urgentes, con más caducidades ordinarias.

## 9. Interpretación
La hipótesis principal **se sostiene en los regímenes con cola** (`estructurado`, `adversarial`, carga externa) y no aplica a `normal`, que actúa de control. La parte «puede aumentar la espera de las ordinarias» se observa con claridad en las caducidades (suben en los seis casos con cola) y en la mediana de espera solo donde casi no hay caducidades (ver 8.1).
Para la subpregunta 2, el pairing heap vence al heap binario en comparaciones cuando la cola es larga; el tamaño de la ventaja se midió en una sola configuración.

## 10. Limitaciones
- Una semilla por perfil y conteos deterministas: no hay medida de variabilidad ni tiempo de reloj; las comparaciones no son tiempo (el pairing asigna un objeto por alta).
- Los regímenes son sintéticos y el adversarial se diseñó para estresar la cola; no representan una carga real. La carga externa solo aporta topología.
- La espera mediana de ordinarias sufre sesgo de supervivencia; las caducidades son la medida fiable de su costo.
- La cobertura modela alcance entre módulos, no consciencia ni actividad neuronal.
- El protocolo se corrigió una vez tras ver resultados; el motivo y la exploración previa están documentados y las predicciones de CS166 no son ciegas.
- Contraste de CS166 y contraejemplo de peor caso: [`research/A.md`](research/A.md).

