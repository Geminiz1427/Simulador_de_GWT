#!/usr/bin/env bash
# Uso: bash run.sh --input data/demo --output results/demo [--agenda fifo|prioridad|pairing]
set -euo pipefail
cd "$(dirname "$0")"
mkdir -p out
javac --release 17 -encoding UTF-8 -d out $(find src -name '*.java' | sort)
exec java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -cp out workspace.Main "$@"
