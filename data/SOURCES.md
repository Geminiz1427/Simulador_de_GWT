# Procedencia de los datos

| Conjunto | Tipo | Origen | Licencia | Partición | Notas |
|---|---|---|---|---|---|
| `data/demo`, `data/demo_invalid` | Entrada de prueba | Escrita para el contrato | Parte del proyecto | Desarrollo | Correctitud, no evidencia externa |
| `data/gen/` (no versionado) | Generada | `workspace.Generator`, LCG propio con semilla en `data/seeds.csv` | Parte del proyecto | Campaña | Se regenera con `benchmark.sh`; las huellas de las entradas quedan en `results/entradas_<perfil>.sha256` |
| `data/movingai/16room_000.map` | Benchmark de terceros (real) | Nathan Sturtevant, Moving AI Lab, colección 2D Grid, mapa `16room_000` (mapa octile 512×512) | ODC Attribution 1.0, según <https://movingai.com/benchmarks/grids.html> | Carga externa | Solo aporta topología (módulos y canales). Las señales son del generador del aula |
| `data/movingai/modulos48/` | Derivado del mapa | `workspace.MovingAi` | ODC Attribution 1.0 (derivado) | Carga externa | Primeras 48 celdas transitables y canales ortogonales entre ellas |

Cita: Sturtevant, N. R. (2012). *Benchmarks for Grid-Based Pathfinding*. IEEE Transactions on Computational Intelligence and AI in Games, 4(2), 144–148. Colección: <https://movingai.com/benchmarks/grids.html>.

## Adquisición, verificación y transformación
```bash
# Fecha de descarga: 3-12-2026
curl -L -o /tmp/16room_000.map.zip https://movingai.com/benchmarks/room/16room_000.map.zip
unzip -o /tmp/16room_000.map.zip -d data/movingai/

# Para verificar huellas, cabecera del mapa y que el importador reproduce modulos48/
bash scripts/verificar_datos.sh

# Para regenerar huellas y manifiesto si cambia algún archivo de data/
bash scripts/generar_hashes.sh

# Transformación (mapa -> módulos y canales)
java -cp out workspace.MovingAi data/movingai/16room_000.map data/movingai/modulos48 48
```
El zip original contiene un único archivo, `16room_000.map` (262 693 bytes, fechado 2018-07-05 dentro del zip).

## Adaptación del mapa
BFS 4-direccional (arriba, abajo, izquierda, derecha) desde la primera celda `.` en orden fila-columna; los módulos son las primeras 48 celdas
descubiertas y los canales son las aristas ortogonales entre ellas (`MovingAi.writeGraph`). El resultado son 48 módulos y 77 canales, en una sola componente.
Contraste independiente: `bash test.sh --case EXT` compara con otro BFS (`Oracle.mapEdges`, con `java.util`).

## Campos
- `modules.csv`: `id`. `links.csv`: `a,b`. `signals.csv`: `id,tick,módulo,prioridad,vence`. `ops.csv`: `tick,id,nueva_prioridad`. Contrato completo en [`../docs/CONTRATO.md`](../docs/CONTRATO.md).
- `manifest.csv`: `ruta,conjunto,tipo,origen,incorporado,version,licencia,bytes,sha256,particion,transformacion`. «incorporado» es la fecha en que el archivo entró a este repositorio.
