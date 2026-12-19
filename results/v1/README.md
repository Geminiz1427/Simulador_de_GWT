# Resultados de la versión 1 del protocolo (conservados, no se regeneran)

`principal.csv` y `cs166.csv` son los resultados del primer borrador (generado con IA) con el generador v1. Se conservan porque el
protocolo exige no ocultar mediciones. **No se pueden regenerar con este repositorio**: el generador v1 fue sustituido por la v2.

Qué mostraron (y por qué se rediseñó): en los regímenes `normal` y `adversarial` la espera mediana era 0 en las dos agendas (no había cola),
la comparación del heap binario con el pairing heap daba 128 contra 128 comparaciones y la cobertura media valía 1,0 por construcción.
Ver el historial de `experiments/protocol.md`. Columnas de la v1: `agenda,entrada,despachadas,caducadas,cobertura_media,espera_mediana_urgente,espera_mediana_ordinaria,agenda_comparaciones,agenda_insertadas`.
