#!/usr/bin/env bash
# Boot time, memory and tick time of the same 120-mod pack on vanilla (no mods),
# Weaver and NeoForge, on one dedicated server, one after another. Weaver runs twice:
# weaver-cold without its transform cache (a first start) and weaver with it (a restart).
#
#   bash examples/bench/run.sh [--runs 3] [--warmup 60] [--measure 120] [--mobs 400]
#                              [--variants "vanilla weaver-cold weaver neoforge"] [--heap 3G]
#   BENCH_JVM_ARGS adds JVM options to every server (for example a JFR recording).
#
# Every run:
#   1. starts from the same copy of one world (generated once, by vanilla, with a fixed seed),
#   2. records the wall time from process start to the server's "Done" line,
#   3. force-loads a 9x9-chunk area, builds a pen and summons --mobs cows in it,
#   4. waits --warmup seconds, then samples "/tick query" every 5 s for --measure seconds,
#   5. runs a full GC and records the used heap and the process RSS,
#   6. stops the server.
# Results go to out/results.csv and out/results.md (medians over the runs).
#
# Needs: build.sh (the pack), fetch-neoforge.sh, work/server-26.3 with your
# eula.txt. The server runs in work/server-26.3; server.properties is changed for
# the run (fixed seed, offline, no whitelist, no pausing when empty) and restored, and the NeoForge run's
# mods/ and config/ folders there are removed afterwards.
set -uo pipefail

HERE="$(cd -- "$(dirname -- "$0")" && pwd)"
REPO="$(cd -- "$HERE/../.." && pwd)"
OUT="$HERE/out"
SERVER_DIR="${WEAVER_SERVER_DIR:-$REPO/work/server-26.3}"
NF_DIR="${WEAVER_NEOFORGE_DIR:-$REPO/work/neoforge-26.3}"
AGENT="$REPO/core/build/agent/weaver-agent.jar"
RUNS=3; WARMUP=60; MEASURE=120; MOBS=400; HEAP=3G; PORT=25580
VARIANTS="vanilla weaver-cold weaver neoforge"
while [ $# -gt 0 ]; do
  case "$1" in
    --runs) RUNS="$2"; shift ;;
    --warmup) WARMUP="$2"; shift ;;
    --measure) MEASURE="$2"; shift ;;
    --mobs) MOBS="$2"; shift ;;
    --heap) HEAP="$2"; shift ;;
    --variants) VARIANTS="$2"; shift ;;
    -h|--help) sed -n '2,22p' "$0"; exit 0 ;;
    *) echo "run.sh: unknown option $1" >&2; exit 2 ;;
  esac
  shift
done

JDK="$(bash "$REPO/tools/jdk.sh" 26 | head -n 1)"
JAVA="$JDK/bin/java"
JCMD="$JDK/bin/jcmd"
grep -q '^eula=true' "$SERVER_DIR/eula.txt" 2>/dev/null || { echo "BENCH ok=false reason=no-eula ($SERVER_DIR/eula.txt)"; exit 1; }
[ -d "$OUT/pack-weaver" ] || { echo "run build.sh first" >&2; exit 1; }
mkdir -p "$OUT/logs" "$OUT/worlds"

PROPS="$SERVER_DIR/server.properties"
BACKUP="$OUT/server.properties.backup"
MADE=()
for dir in mods config defaultconfigs; do [ -e "$SERVER_DIR/$dir" ] || MADE+=("$SERVER_DIR/$dir"); done
SERVER_PID=""
cleanup() {
  [ -n "$SERVER_PID" ] && kill "$SERVER_PID" 2>/dev/null
  exec 3>&- 2>/dev/null
  [ -f "$BACKUP" ] && mv -f "$BACKUP" "$PROPS"
  for dir in "${MADE[@]}"; do rm -rf "$dir"; done
}
trap cleanup EXIT
trap 'exit 130' INT TERM   # runs the EXIT trap too, so server.properties is restored
cp "$PROPS" "$BACKUP"
set_prop() { if grep -q "^$1=" "$PROPS"; then sed -i.tmp "s|^$1=.*|$1=$2|" "$PROPS"; else echo "$1=$2" >> "$PROPS"; fi; rm -f "$PROPS.tmp"; }
set_prop level-seed weaver-bench
set_prop online-mode false
set_prop white-list false
set_prop enforce-whitelist false
set_prop max-tick-time -1
set_prop pause-when-empty-seconds 0   # 26.3 stops ticking 60 s after the last player leaves
set_prop view-distance 10
set_prop simulation-distance 10
set_prop server-port "$PORT"

VANILLA_CP="$(find "$SERVER_DIR/libraries" -name '*.jar' | sort | tr '\n' ':')$SERVER_DIR/versions/26.3/server-26.3.jar"
JVM=(-Xms"$HEAP" -Xmx"$HEAP" -XX:+UseG1GC -Dstdout.encoding=UTF-8)
# shellcheck disable=SC2206
[ -n "${BENCH_JVM_ARGS:-}" ] && JVM+=(${BENCH_JVM_ARGS})   # for example a JFR recording

command_line() { # variant run -> fills CMD
  local variant="$1" universe="$2"
  case "$variant" in
    vanilla)
      CMD=("$JAVA" "${JVM[@]}" -cp "$VANILLA_CP" net.minecraft.server.Main nogui --universe "$universe" --world bench) ;;
    weaver|weaver-cold)
      local agent_arg="-javaagent:$AGENT=side=server;integratedServer=false;modsDir=$OUT/pack-weaver;configDir=$OUT/weaver-config;dataDir=$OUT/weaver-data;markersFile=$OUT/logs/weaver-markers.log"
      CMD=("$JAVA" "${JVM[@]}" --enable-native-access=ALL-UNNAMED -cp "$VANILLA_CP" "$agent_arg"
           net.minecraft.server.Main nogui --universe "$universe" --world bench) ;;
    neoforge)
      local args
      args="$(sed -e "s|libraries/|$NF_DIR/libraries/|g" -e "s|-DlibraryDirectory=[^ ]*|-DlibraryDirectory=$NF_DIR/libraries|" \
        "$NF_DIR/libraries/net/neoforged/neoforge/"*/unix_args.txt | tr '\n' ' ')"
      # shellcheck disable=SC2206
      CMD=("$JAVA" "${JVM[@]}" $args nogui --universe "$universe" --world bench) ;;
  esac
}

prepare_mods() { # variant
  rm -rf "$SERVER_DIR/mods"
  if [ "$1" = neoforge ]; then mkdir -p "$SERVER_DIR/mods" && cp "$OUT"/pack-neoforge/*.jar "$SERVER_DIR/mods/"; fi
}

wait_for() { # log regex seconds
  local deadline=$(( $(date +%s) + $3 ))
  while [ "$(date +%s)" -lt "$deadline" ]; do
    grep -Eq -- "$2" "$1" 2>/dev/null && return 0
    kill -0 "$SERVER_PID" 2>/dev/null || return 1
    sleep 0.2
  done
  return 1
}

send() { printf '%s\n' "$1" >&3; }

ms_now() { date +%s%3N; }

# The template world: generated once by vanilla with the fixed seed.
TEMPLATE="$OUT/worlds/template"
if [ ! -d "$TEMPLATE/bench" ]; then
  rm -rf "$TEMPLATE"; mkdir -p "$TEMPLATE"
  prepare_mods vanilla
  command_line vanilla "$TEMPLATE"
  fifo="$OUT/logs/stdin"; rm -f "$fifo"; mkfifo "$fifo"
  ( cd "$SERVER_DIR" && exec "${CMD[@]}" ) < "$fifo" > "$OUT/logs/template.log" 2>&1 &
  SERVER_PID=$!
  exec 3> "$fifo"
  wait_for "$OUT/logs/template.log" 'Done \(' 600 || { echo "BENCH ok=false reason=template-world"; exit 1; }
  send "forceload add -80 -80 63 63"; sleep 20
  send "save-all flush"; sleep 5; send "stop"
  wait "$SERVER_PID"; SERVER_PID=""; exec 3>&-
  echo "BENCH template world ready: $TEMPLATE/bench"
fi

echo "variant,run,boot_wall_ms,boot_done_s,mspt_avg,mspt_p50,mspt_p95,heap_used_mb,rss_mb,mods,listener_calls" > "$OUT/results.csv"
for run in $(seq 1 "$RUNS"); do
  for variant in $VARIANTS; do
    universe="$OUT/worlds/$variant-$run"
    rm -rf "$universe"; mkdir -p "$universe"; cp -r "$TEMPLATE/bench" "$universe/bench"
    # weaver keeps its transform cache between runs (a server restart); weaver-cold starts without it
    find "$OUT/weaver-data" -mindepth 1 -maxdepth 1 ! -name cache -exec rm -rf {} + 2>/dev/null
    rm -rf "$OUT/weaver-config"
    [ "$variant" = weaver-cold ] && rm -rf "$OUT/weaver-data/cache"
    prepare_mods "$variant"
    command_line "$variant" "$universe"
    log="$OUT/logs/$variant-$run.log"
    fifo="$OUT/logs/stdin"; rm -f "$fifo"; mkfifo "$fifo"
    start=$(ms_now)
    ( cd "$SERVER_DIR" && exec "${CMD[@]}" ) < "$fifo" > "$log" 2>&1 &
    SERVER_PID=$!
    exec 3> "$fifo"
    if ! wait_for "$log" 'Done \(' 900; then
      echo "BENCH RUN variant=$variant run=$run ok=false reason=no-boot log=$log"; tail -n 30 "$log"
      kill "$SERVER_PID" 2>/dev/null; wait "$SERVER_PID" 2>/dev/null; SERVER_PID=""; exec 3>&-
      continue
    fi
    boot_ms=$(( $(ms_now) - start ))
    done_s="$(grep -Eo 'Done \([0-9.]+s\)' "$log" | head -n 1 | grep -Eo '[0-9.]+')"
    mods="$(ls "$OUT/pack-weaver" | wc -l)"; [ "$variant" = vanilla ] && mods=0

    send "forceload add -64 -64 79 79"
    send "fill -8 200 -8 24 200 24 minecraft:stone"
    send "fill -8 201 -8 24 203 24 minecraft:glass hollow"
    send "fill -7 201 -7 23 203 23 minecraft:air"
    sleep 5
    for i in $(seq 1 "$MOBS"); do
      send "summon minecraft:cow $(( (i % 30) - 6 )) 202 $(( ((i / 30) % 30) - 6 ))"
    done
    sleep "$WARMUP"

    samples="$OUT/logs/$variant-$run-ticks.txt"; : > "$samples"
    end=$(( $(date +%s) + MEASURE ))
    while [ "$(date +%s)" -lt "$end" ]; do
      mark=$(wc -l < "$log")
      send "tick query"; sleep 5
      tail -n +"$((mark + 1))" "$log" | grep -iE "average|percentile|P50|P95|P99" >> "$samples"
    done

    "$JCMD" "$SERVER_PID" GC.run > /dev/null 2>&1; sleep 3
    heap_kb="$("$JCMD" "$SERVER_PID" GC.heap_info 2>/dev/null | grep -Eo 'used [0-9]+K' | head -n 1 | grep -Eo '[0-9]+')"
    rss_kb="$(grep VmRSS "/proc/$SERVER_PID/status" 2>/dev/null | grep -Eo '[0-9]+' || ps -o rss= -p "$SERVER_PID" | tr -d ' ')"
    "$JCMD" "$SERVER_PID" GC.class_histogram 2>/dev/null | head -n 40 > "$OUT/logs/$variant-$run-histogram.txt"
    send "stop"
    for _ in $(seq 1 120); do kill -0 "$SERVER_PID" 2>/dev/null || break; sleep 0.5; done
    kill -9 "$SERVER_PID" 2>/dev/null; wait "$SERVER_PID" 2>/dev/null; SERVER_PID=""; exec 3>&-

    calls="$(grep -Eo 'BENCH LISTENER CALLS mod=bench_m001 calls=[0-9]+' "$log" | grep -Eo '[0-9]+$' | tail -n 1)"
    read -r avg p50 p95 < <(python3 "$HERE/ticks.py" "$samples")
    heap_mb=$(( ${heap_kb:-0} / 1024 )); rss_mb=$(( ${rss_kb:-0} / 1024 ))
    echo "$variant,$run,$boot_ms,${done_s:-},$avg,$p50,$p95,$heap_mb,$rss_mb,$mods,${calls:-}" >> "$OUT/results.csv"
    echo "BENCH RUN variant=$variant run=$run boot_wall_ms=$boot_ms done_s=$done_s mspt_avg=$avg p50=$p50 p95=$p95 heap_mb=$heap_mb rss_mb=$rss_mb listener_calls=${calls:-none}"
  done
done
prepare_mods none
python3 "$HERE/report.py" "$OUT/results.csv" "$MOBS" "$WARMUP" "$MEASURE" "$HEAP" > "$OUT/results.md"
cat "$OUT/results.md"
