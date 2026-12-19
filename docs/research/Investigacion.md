# Investigación de GWT y GNW

El espacio de trabajo global(GWT, por sus siglas en inglés), es una teoría desarrollada por Bernard Baars en su libro A Cognitive Theory Of Consciousness(1988) y ampliada en In the Theater of Consciousness (1997). 
En su obra plantea que el cerebro está lleno de módulos especializados que trabajan en paralelo y de forma inconsciente, procesos como la memoria a largo plazo o el procesamiento del lenguaje, los cuales están aislados entre si. 
Para explicar cómo colaboran, Baars explica el funcionamiento de la mente humana comparándolo con un teatro en penumbra.
En esta metáfora, los actores son procesos entrantes (sensaciones, pensamientos internos, recuerdos,etc) que compiten entre sí para "subir al escenario" y estar bajo los reflectores(la atención selectiva). La audiciencia representa a los modulos especializados incoscientes.
En esta metáfora la consciencia no es un espectador pasivo, sino un mecanismo de transmisión global (broadcasting): aquello que queda iluminado en el escenario se difunde simultáneamente a toda la audiencia, permitiendo que múltiples sistemas especializados integren y utilicen esa información.
Posteriormente, a finales de los años 90, Stanislas Dehaene, Jean-Pierre Changeux y Michel Kerszberg (y poco después Lionel Naccache) propusieron el modelo del Espacio de Trabajo Neuronal Global (GNW o GNWT).
Este enfoque neurocientífico adapta la arquitectura funcional de Baars a la biología del cerebro humano, proponiendo que el acceso consciente no reside en una única región anatómica, sino que emerge de la difusión masiva y simultánea de información a través de una red distribuida de neuronas de largo alcance, principalmente entre las cortezas prefrontal y parietal.

# Ficha de investigación : pairing heaps

## Las tres opciones del catálogo (Stanford CS166, *Suggested Project Topics*, Handout 09, primavera 2021)
| Opción | Página | Idea | Relación con el simulador |
|---|---|---|---|
| **Pairing Heaps** (elegida) | 9 | Heap enlazado auto-ajustable con alta O(1) y extracción amortizada | Sustituye la cola de la agenda de prioridad con las mismas reglas de actualización y vencimiento |
| Persistent Data Structures | 24 | Versionar estados y permitir consulta histórica | Haría falta guardar snapshots de las señales al final de cada tick; no hay consulta histórica en el contrato |
| Queaps | 10 | Cola de prioridad para secuencias offline donde se extrae un mínimo reciente | Exige conocer la secuencia de antemano y árboles 2-3-4; la agenda recibe señales en línea |

**Recomendación y motivo.** Pairing heap: la agenda solo necesita alta y extracción del mínimo (las actualizaciones se resuelven insertando una versión
nueva y descartando la vieja al extraer), que es exactamente la región donde las cotas conocidas son sólidas. Persistent exigiría una consulta que el
contrato no pide. Queaps exige una secuencia offline que la agenda no tiene.

## 2. Lectura anotada
| Afirmación | Fuente | Conjeturas o Supuestos | Qué implica para la agenda |
|---|---|---|---|
| En los pairing heap, las operaciones crear montículo y buscar mínimo se ejecutan
en O(1) de tiempo amortizado, y las demás operaciones se ejecutan en O(log n) de tiempo amortizado. 
| Fredman, Sedgewick, Sleator y Tarjan (1986) | pairing heap tiene los siguientes costos: O(1) para crear heap, buscar mínimo, insertar, fusionar y disminuir clave, y O(log
n) para eliminar mínimo y eliminar. | La agenda usa solo alta y `delete-min`: son las operaciones con cota demostrada | 

## Hipótesis y dirección esperada 
Con la misma política, el pairing heap hace **menos comparaciones por despacho** que el heap binario cuando la cola es larga y hay
repriorización, y **empata** cuando la cola es muy corta. Dirección esperada: pairing < binario en `adversarial` 48×2048; `agenda_tam_max`
igual en ambos porque cuenta entradas.

## 4. Contrato, invariante y terminación
- **Contrato de `extractMin`.** Precondición: ninguna (si está vacío devuelve `null`). Postcondición: devuelve el mínimo según `Entry.lessThan`, `size()` baja en 1 y las entradas restantes forman el mismo multiconjunto sin el mínimo.
- **Invariante.** Cada nodo es menor o igual que todos sus hijos según el comparador total; los hijos de un nodo forman una lista enlazada por `next` y `prev`.
- **Terminación de `pair`.** La primera pasada avanza dos nodos por iteración sobre una lista finita; la segunda desapila un ganador por iteración. Ambas terminan.
- **Costos.** Alta O(1) estructural (una comparación). Extracción O(log n) amortizado; **una sola** extracción puede costar O(n).
- **Memoria.** El heap binario guarda una referencia por entrada en un arreglo; el pairing guarda un nodo con cuatro referencias (entrada, hijo, siguiente y anterior). Con JVM de 64 bits y punteros comprimidos se estima del orden de ocho veces más por entrada (estimación analítica, no medida). `agenda_tam_max` mide entradas retenidas, no bytes.

## Traza y contraejemplo
Cuatro señales del mismo tick con prioridades 3, 6, 2 y 5 (ids 10 a 13). Salen en el orden `12 10 13 11` con ambos heaps (`bash test.sh --case CS166`).

**Contraejemplo a «el pairing siempre es más barato».** Con 1000 altas crecientes, la raíz queda con 999 hijos y la **primera** extracción cuesta 998 comparaciones frente a 18 en el heap binario. En el total de las 1000 extracciones, el pairing sigue ganando (4261 frente a 15 965 comparaciones) porque esa extracción deja el árbol reorganizado: es el efecto de la amortización. Con 5 elementos crecientes ambos hacen 4 comparaciones de alta y 3 de extracción: sin diferencia. Se reproduce con `bash test.sh --case CS166` (aserciones con esos números exactos).

## Resultado (`bash benchmark.sh --profile cs166`, ver `results/cs166.csv`)
Entrada `adversarial`, 48 módulos, 2048 señales, semilla 1.

| Agenda | Despachadas | Caducadas | Comparaciones | Entradas retenidas (máx.) |
|---|---|---|---|---|
| Heap binario | 1360 | 688 | 55 574 | 1081 |
| Pairing heap | 1360 | 688 | 18 953 | 1081 |

El pairing hace 65.9 % menos comparaciones, con los mismos despachos, caducidades y descartes. Es una configuración
y un régimen: no se extrapola a otras cargas.

## Limitaciones
- Las comparaciones no son tiempo de reloj: el pairing asigna un objeto por alta y su costo de memoria es mayor (ver sección 4).
- Una sola entrada determinista; no hay intervalos de confianza ni otras semillas.
- Sin `decrease-key`: el resultado no dice nada sobre esa operación.

## Código, pruebas y referencias
- Código: `src/workspace/PairingHeap.java` y `Main` (`--agenda pairing`). Prueba: `bash test.sh --case CS166`. SHA: el final se registra en Moodle.
- Fredman, M. L., Sedgewick, R., Sleator, D. D. y Tarjan, R. E. (1986). *The Pairing Heap: A New Form of Self-Adjusting Heap*. <https://www.cs.cmu.edu/~sleator/papers/Pairing-Heaps.htm>
- Pettie, S. (2006). *Towards a Final Analysis of Pairing Heaps*. <https://drops.dagstuhl.de/entities/document/10.4230/DagSemProc.06091.5>
- Stanford CS166 (2021). *Suggested Project Topics*, Handout 09. <https://web.stanford.edu/class/archive/cs/cs166/cs166.1216/handouts/090%20Suggested%20Project%20Topics.pdf>
