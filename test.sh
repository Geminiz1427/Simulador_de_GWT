#!/usr/bin/env bash
# Uso: bash test.sh [--case NOMBRE]   (NOMBRE: un caso de TestMain; ver la lista de casos en el README)
set -euo pipefail
cd "$(dirname "$0")"
mkdir -p out
javac --release 17 -encoding UTF-8 -d out $(find src tests -name '*.java' | sort)
exec java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -cp out workspace.TestMain "$@"
