#!/usr/bin/env bash
# Campaña de conteos deterministas (ver experiments/protocol.md). El tiempo de reloj no es métrica.
# Uso: bash benchmark.sh [--profile principal|cs166|externa|todos] [--seeds data/seeds.csv] [--output RESUMEN.csv]
#   principal: fifo vs prioridad, 3 tamaños x 3 regímenes (18 corridas).
#   cs166:     heap binario ("prioridad") vs pairing heap sobre una entrada de la campaña (2 corridas).
#   externa:   fifo vs prioridad sobre la red de 48 celdas de Moving AI (2 corridas).
# Salidas: results/<perfil>.csv (resumen), results/raw/<perfil>/... (CSV crudos del simulador),
#          results/entradas_<perfil>.sha256 (huella de las entradas) y results/entorno_<perfil>.txt (plataforma).
set -euo pipefail
cd "$(dirname "$0")"

profile=todos; seeds=data/seeds.csv; output=""
while [[ $# -gt 0 ]]; do
  case "$1" in
    --profile) profile="${2:?falta valor de --profile}"; shift 2;;
    --seeds)   seeds="${2:?falta valor de --seeds}"; shift 2;;
    --output)  output="${2:?falta valor de --output}"; shift 2;;
    *) echo "argumento desconocido: $1" >&2; exit 2;;
  esac
done
case "$profile" in principal|cs166|externa|todos) ;; *) echo "perfil desconocido: $profile" >&2; exit 2;; esac
if [[ "$profile" == "todos" && -n "$output" ]]; then echo "--output requiere un perfil concreto" >&2; exit 2; fi
[[ -f "$seeds" ]] || { echo "no existe el archivo de semillas: $seeds" >&2; exit 2; }

seed_of() {
  local s; s="$(awk -F, -v p="$1" 'NR>1 && $1==p {print $2}' "$seeds")"
  [[ -n "$s" ]] || { echo "falta la semilla del perfil $1 en $seeds" >&2; exit 2; }
  echo "$s"
}

mkdir -p out results data/gen
javac --release 17 -encoding UTF-8 -d out $(find src -name '*.java' | sort)

HEADER="perfil,regimen,modulos,senales,semilla,agenda,estado,despachadas,caducadas,cobertura_media,modulos_sin_cobertura,despachadas_urgentes,caducadas_urgentes,espera_mediana_urgente,espera_max_urgente,despachadas_ordinarias,caducadas_ordinarias,espera_mediana_ordinaria,espera_max_ordinaria,agenda_comparaciones,agenda_insertadas,agenda_extraidas,agenda_descartes_obsoletos,agenda_descartes_caducados,agenda_tam_max,bfs_trabajo,filas_rechazadas"

# run_one PERFIL REGIMEN MODULOS SENALES SEMILLA ENTRADA_DIR AGENDA  -> imprime una fila del resumen
run_one() {
  local perfil="$1" reg="$2" m="$3" n="$4" seed="$5" in="$6" ag="$7"
  local out="results/raw/$perfil/$(basename "$in")/$ag" estado=ok
  java -Dfile.encoding=UTF-8 -Xmx512m -cp out workspace.Main --input "$in" --output "$out" --agenda "$ag" >/dev/null || estado="falla_$?"
  awk -F, -v pre="$perfil,$reg,$m,$n,$seed,$ag,$estado" '
    NR>1 { v[$1]=$2 }
    END {
      split("despachadas caducadas cobertura_media modulos_sin_cobertura despachadas_urgentes caducadas_urgentes espera_mediana_urgente espera_max_urgente despachadas_ordinarias caducadas_ordinarias espera_mediana_ordinaria espera_max_ordinaria agenda_comparaciones agenda_insertadas agenda_extraidas agenda_descartes_obsoletos agenda_descartes_caducados agenda_tam_max bfs_trabajo filas_rechazadas", k, " ")
      line = pre
      for (i = 1; i <= length(k); i++) line = line "," ((k[i] in v) ? v[k[i]] : "NA")
      print line
    }' "$out/stats.csv" 2>/dev/null || echo "$perfil,$reg,$m,$n,$seed,$ag,$estado"
}

gen_input() {  # gen_input REGIMEN MODULOS SENALES SEMILLA -> imprime el directorio
  local dir="data/gen/${1}_${2}_${3}"
  java -cp out workspace.Generator "$dir" "$2" "$3" "$1" "$4"
  echo "$dir"
}

finish() {  # finish PERFIL RESUMEN DIRECTORIO_DE_ENTRADAS...
  local perfil="$1" resumen="$2"; shift 2
  : > "results/entradas_$perfil.sha256"
  for d in "$@"; do sha256sum "$d"/*.csv >> "results/entradas_$perfil.sha256"; done
  {
    echo "perfil: $perfil"
    echo "commit: $(git rev-parse HEAD 2>/dev/null || echo sin-git)"
    if git rev-parse HEAD >/dev/null 2>&1; then echo "arbol_limpio: $( [[ -z \"$(git status --porcelain)\" ]] && echo si || echo no )"; else echo "arbol_limpio: sin-git"; fi
    echo "java: $(java -version 2>&1 | head -1)"
    echo "sistema: $(uname -sm)"
    echo "jvm_opciones: -Xmx512m"
    echo "duracion_s: $SECONDS"
    echo "comando: bash benchmark.sh --profile $perfil --seeds $seeds --output $resumen"
  } > "results/entorno_$perfil.txt"
  echo "$perfil -> $resumen"
}

do_principal() {
  local seed out="${output:-results/principal.csv}"; seed="$(seed_of principal)"; SECONDS=0
  rm -rf results/raw/principal
  { echo "$HEADER"
    for cfg in "12 128" "24 512" "48 2048"; do
      set -- $cfg; local m="$1" n="$2"
      for reg in normal estructurado adversarial; do
        local dir; dir="$(gen_input "$reg" "$m" "$n" "$seed")"
        for ag in fifo prioridad; do run_one principal "$reg" "$m" "$n" "$seed" "$dir" "$ag"; done
      done
    done
  } > "$out"
  finish principal "$out" $(ls -d data/gen/*_*_* | grep -v externa | sort)
}

do_cs166() {
  local seed out="${output:-results/cs166.csv}"; seed="$(seed_of cs166)"; SECONDS=0
  rm -rf results/raw/cs166
  local dir; dir="$(gen_input adversarial 48 2048 "$seed")"      # misma entrada que la campaña principal
  { echo "$HEADER"
    for ag in prioridad pairing; do run_one cs166 adversarial 48 2048 "$seed" "$dir" "$ag"; done
  } > "$out"
  finish cs166 "$out" "$dir"
}

do_externa() {
  local seed out="${output:-results/externa.csv}"; seed="$(seed_of externa)"; SECONDS=0
  rm -rf results/raw/externa data/gen/externa
  java -cp out workspace.MovingAi data/movingai/16room_000.map data/gen/externa 48 >/dev/null
  java -cp out workspace.Generator senales data/gen/externa 48 512 adversarial "$seed"
  { echo "$HEADER"
    for ag in fifo prioridad; do run_one externa adversarial 48 512 "$seed" data/gen/externa "$ag"; done
  } > "$out"
  finish externa "$out" data/gen/externa
}

case "$profile" in
  principal) do_principal;;
  cs166) do_cs166;;
  externa) do_externa;;
  todos) do_principal; do_cs166; do_externa;;
esac
