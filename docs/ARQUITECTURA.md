# Arquitectura y mapa del código

Este documento dice **qué hace cada archivo, de qué depende**. Se amplía con cada commit.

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
