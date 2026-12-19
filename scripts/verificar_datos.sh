#!/usr/bin/env bash
# Verifica los datos versionados: (1) huellas SHA-256, (2) el mapa de Moving AI y (3) que el importador
# reproduce exactamente data/movingai/modulos48/ a partir del mapa original. Código de salida 0 si todo coincide.
# Uso: bash scripts/verificar_datos.sh
set -euo pipefail
cd "$(dirname "$0")/.."

echo "== 1) Huellas SHA-256 de data/"
sha256sum -c data/SHA256SUMS.txt

echo "== 2) Cabecera del mapa"
head -4 data/movingai/16room_000.map | tr -d '\r' | paste -sd' ' | grep -q '^type octile height 512 width 512 map$' && echo "16room_000.map: type octile, 512x512, OK"

echo "== 3) El importador reproduce modulos48/"
mkdir -p out
javac --release 17 -encoding UTF-8 -d out $(find src -name '*.java' | sort)
tmp="$(mktemp -d)"
java -cp out workspace.MovingAi data/movingai/16room_000.map "$tmp" 48 >/dev/null
diff -r "$tmp" data/movingai/modulos48 && echo "modulos48/ coincide con la salida del importador"
rm -rf "$tmp"
echo "OK: datos verificados"
