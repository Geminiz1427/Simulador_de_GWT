#!/usr/bin/env bash
# Regenera data/SHA256SUMS.txt y data/manifest.csv a partir de los archivos versionados de data/.
# Uso: bash scripts/generar_hashes.sh
set -euo pipefail
cd "$(dirname "$0")/.."

# Archivos de datos versionados (no se incluyen los propios SHA256SUMS/manifest/SOURCES ni data/gen/, que se regenera).
files=$(find data -type f ! -path 'data/gen/*' ! -name SHA256SUMS.txt ! -name manifest.csv ! -name SOURCES.md | LC_ALL=C sort)

: > data/SHA256SUMS.txt
for f in $files; do sha256sum "$f" >> data/SHA256SUMS.txt; done

echo "ruta,conjunto,tipo,origen,incorporado,version,licencia,bytes,sha256,particion,transformacion" > data/manifest.csv
for f in $files; do
  bytes=$(wc -c < "$f" | tr -d ' ')
  sha=$(sha256sum "$f" | cut -d' ' -f1)
  case "$f" in
    data/demo/*|data/demo_invalid/*)
      meta="demo,entrada de prueba,escrito para el contrato G08,2026-12-14,v1,parte del proyecto,desarrollo,ninguna" ;;
    data/movingai/16room_000.map)
      meta="movingai,benchmark de terceros,https://movingai.com/benchmarks/room/16room_000.map.zip (Nathan Sturtevant; Moving AI),2026-12-14,archivo del zip fechado 2018-07-05,ODC Attribution 1.0,carga externa,ninguna (original sin modificar)" ;;
    data/movingai/modulos48/*)
      meta="movingai,derivado del mapa,workspace.MovingAi (primeras 48 celdas transitables por BFS 4-direccional),2026-12-14,v1,ODC Attribution 1.0 (derivado),carga externa,MovingAi.writeGraph 48 módulos" ;;
    data/seeds.csv)
      meta="semillas,configuración,escrito para el protocolo v2,2026-12-14,v2,parte del proyecto,campaña,ninguna" ;;
    *)
      meta="otros,sin clasificar,,2026-12-14,,,," ;;
  esac
  IFS=, read -r conjunto tipo origen incorporado version licencia particion transf <<< "$meta"
  echo "$f,$conjunto,$tipo,$origen,$incorporado,$version,$licencia,$bytes,$sha,$particion,$transf" >> data/manifest.csv
done
echo "OK: $(wc -l < data/SHA256SUMS.txt) archivos -> data/SHA256SUMS.txt y data/manifest.csv"
