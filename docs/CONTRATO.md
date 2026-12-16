# Contrato del simulador 

Este documento recoge las decisiones de diseño que fijan el comportamiento del simulador: orden dentro de un tick, prioridad y
desempate, identidad, validación, entradas y salidas. Cualquier cambio posterior se registrará.

## Modelo
- **Módulos** conectados por **canales simétricos** (grafo no dirigido simple). Una **señal** tiene id, tick de llegada, módulo de origen, prioridad y tick de vencimiento.
- Un **tick** es un paso discreto del reloj simulado. Por tick se despacha **como máximo una** señal (capacidad 1).
- La señal despachada se **difunde** a todos los módulos alcanzables desde su origen. Receptores = alcanzables **sin contar el origen**.
- El modelo es abstracto: no hace afirmaciones sobre consciencia, cognición clínica ni actividad neuronal.

## Prioridad, desempate y clases
- Prioridad entera **0..9**; **menor = más urgente**. Clase **urgente** = 0..2; **ordinaria** = 3..9 (según la prioridad vigente al despachar o caducar).
- Orden total de la agenda por prioridad: **(prioridad, tick de llegada, id)**; entre versiones de la misma señal gana la más nueva.
- FIFO: orden de llegada (empates del mismo tick: orden del archivo). La prioridad no altera su orden.

## Orden dentro de un tick
1. Llegadas  2. Actualizaciones  3. Expiración  4. Despacho y difusión.
- Una señal con **tick == vence ya está caducada** en la fase 3 de ese tick (si seguía pendiente).
- Una actualización en el mismo tick del vencimiento aún se aplica (fase 2 ocurre antes), pero la señal caduca después.
- Cada id se despacha como máximo una vez. Una actualización **no revive** .
- Actualizar a la misma prioridad vigente no cambia nada.
- Agendas de prioridad: la actualización inserta una entrada con **versión nueva**; las entradas viejas, de señales despachadas o caducadas se **descartan al extraer** (borrado perezoso). Todas las colas de prioridad de la agenda aplican esta misma secuencia.


## Identidad y política de continuidad
- **Identidad de una señal = su `id`** (entero). Un id no se reutiliza: reenviar un id ya aceptado (aunque la primera ya se haya despachado o caducado) se rechaza como `duplicado`.
