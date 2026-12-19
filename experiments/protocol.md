## Preguntas e hipótesis (del enunciado)
- Principal: ¿la agenda por prioridad baja el retraso de las señales urgentes frente a FIFO con la misma capacidad, y qué efecto tiene sobre las demás?
- Subpregunta 1: ¿cómo afectan a la cobertura los módulos aislados?
- Subpregunta 2: ¿en qué carga vence un heap enlazado (pairing) a uno binario con igual política?
- Hipótesis principal: en ráfagas mixtas, la prioridad reduce la mediana de espera urgente, pero puede aumentar la espera de las ordinarias.

## Variables y decisiones comparadas
- **Decisión 1 (principal):** agenda FIFO frente a agenda por prioridad (heap binario). Mismo simulador, mismas entradas, capacidad 1 por tick.
- **Decisión 2 (CS166):** heap binario frente a pairing heap con la misma política (prioridad, tick de llegada, id, versión) y el mismo borrado perezoso.
- **Variables independientes:** variante, tamaño (128 señales/12 módulos, 512/24, 2048/48) y régimen (`normal`, `estructurado`, `adversarial`).
- **Regímenes** (ver `src/workspace/Generator.java`): `normal`, una señal cada 2 ticks (control sin cola); `estructurado`, 8 señales en el mismo tick cada 3 ticks; `adversarial`, 16 señales en el mismo tick cada 10 ticks con repriorización y vida larga.
- **Red:** camino más un ciclo; el último doceavo de los módulos queda aislado.
- **Baseline:** FIFO para la decisión 1; heap binario para la decisión 2. Validadas con un verificador independiente (`tests/workspace/Oracle.java`, caso `E2E`).
- **Métricas:** conteos (`agenda_comparaciones`, `agenda_insertadas`, descartes), correctitud (equivalencia de salidas) y dominio (espera mediana y máxima por clase, caducadas por clase, cobertura, módulos sin cobertura). Espacio: `agenda_tam_max` (entradas retenidas, incluidas las obsoletas). **No se usa el reloj de pared.**
- **Entradas y semillas:** `data/seeds.csv`. Los conteos son deterministas, así que una corrida por variante y configuración basta (18 corridas en la principal). La aleatoriedad solo está en el generador, no en las variantes.
- **Carga externa:** red de las 48 primeras celdas transitables de `16room_000.map` y 512 señales sintéticas `adversarial` (una configuración, dos variantes).
- **Criterios de exclusión:** ninguna corrida se excluye; si `estado` no es `ok`, se reporta.

## Predicciones 
1. `normal`: FIFO y prioridad dan resultados idénticos y la agenda de prioridad no hace comparaciones útiles (control).
2. `estructurado` y `adversarial`: `espera_mediana_urgente` es menor con prioridad en los tres tamaños, y `caducadas_urgentes` con prioridad ≤ FIFO.
3. En esos regímenes `caducadas_ordinarias` con prioridad ≥ FIFO. La mediana de espera de las ordinarias, medida solo sobre las despachadas, puede incluso bajar por sesgo de supervivencia: no cuenta como evidencia a favor de las ordinarias.
4. Cobertura: `modulos_sin_cobertura` es igual a los módulos aislados (1, 2 y 4) en todas las corridas y en ambas agendas; `cobertura_media` < 1.
5. CS166: mismas despachadas, caducadas y descartes con binario y pairing; `agenda_comparaciones` del pairing menor que la del binario en la entrada `adversarial` de 2048 señales; `agenda_tam_max` igual (cuenta entradas, no nodos).
6. Carga externa: la prioridad reduce la mediana de espera urgente y la cobertura es similar.

## Comandos
```bash
bash benchmark.sh --profile principal --seeds data/seeds.csv --output results/principal.csv
bash benchmark.sh --profile cs166     --seeds data/seeds.csv --output results/cs166.csv
bash benchmark.sh --profile externa   --seeds data/seeds.csv --output results/externa.csv
bash scripts/verificar_datos.sh
```
Cada perfil escribe también `results/raw/<perfil>/...` (CSV crudos del simulador), `results/entradas_<perfil>.sha256` (huella de las entradas)
y `results/entorno_<perfil>.txt` (commit, Java, sistema y duración).

## Cambios al protocolo
Cualquier cambio posterior se añade al historial con fecha, motivo y versión.
