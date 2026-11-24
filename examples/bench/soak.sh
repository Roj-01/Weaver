#!/usr/bin/env bash
# Long run: one server with the benchmark pack, under the same load as run.sh,
# for --hours hours (fractions allowed). Every --every seconds it records the
# ms per tick (/tick query), the used heap and the process RSS, and it saves
# the world every 10 minutes. The used heap includes garbage, so the summary
# compares its minimum per window (close to the live set): a minimum that only
# climbs is a leak.
#
#   bash examples/bench/soak.sh [--variant weaver|neoforge|vanilla] [--hours 24] [--every 60] [--mobs 400]
#
# Output: out/soak-<variant>.csv and a summary line (first hour vs last hour).
set -uo pipefail

HERE="$(cd -- "$(dirname -- "$0")" && pwd)"
REPO="$(cd -- "$HERE/../.." && pwd)"
OUT="$HERE/out"
SERVER_DIR="${WEAVER_SERVER_DIR:-$REPO/work/server-26.3}"
NF_DIR="${WEAVER_NEOFORGE_DIR:-$REPO/work/neoforge-26.3}"
AGENT="$REPO/core/build/agent/weaver-agent.jar"
VARIANT=weaver; HOURS=24; EVERY=60; MOBS=400; HEAP=3G; PORT=25581
while [ $# -gt 0 ]; do
  case "$1" in
    --variant) VARIANT="$2"; shift ;;
    --hours) HOURS="$2"; shift ;;
    --every) EVERY="$2"; shift ;;
    --mobs) MOBS="$2"; shift ;;
    --heap) HEAP="$2"; shift ;;
    -h|--help) sed -n '2,11p' "$0"; exit 0 ;;
    *) echo "soak.sh: unknown option $1" >&2; exit 2 ;;
  esac
  shift
done

JDK="$(bash "$REPO/tools/jdk.sh" 26 | head -n 1)"
JAVA="$JDK/bin/java"; JCMD="$JDK/bin/jcmd"
grep -q '^eula=true' "$SERVER_DIR/eula.txt" 2>/dev/null || { echo "SOAK ok=false reason=no-eula"; exit 1; }
[ -d "$OUT/worlds/template/bench" ] || { echo "run run.sh once first (it makes the template world)" >&2; exit 1; }
mkdir -p "$OUT/logs"

PROPS="$SERVER_DIR/server.properties"; BACKUP="$OUT/server.properties.soak-backup"
MADE=(); for dir in mods config defaultconfigs; do [ -e "$SERVER_DIR/$dir" ] || MADE+=("$SERVER_DIR/$dir"); done
SERVER_PID=""
cleanup() {
  [ -n "$SERVER_PID" ] && { printf 'stop\n' >&3; sleep 10; kill "$SERVER_PID" 2>/dev/null; }
  exec 3>&- 2>/dev/null
  [ -f "$BACKUP" ] && mv -f "$BACKUP" "$PROPS"
  for dir in "${MADE[@]}"; do rm -rf "$dir"; done
}
trap cleanup EXIT INT TERM
cp "$PROPS" "$BACKUP"
set_prop() { if grep -q "^$1=" "$PROPS"; then sed -i.tmp "s|^$1=.*|$1=$2|" "$PROPS"; else echo "$1=$2" >> "$PROPS"; fi; rm -f "$PROPS.tmp"; }
set_prop online-mode false; set_prop white-list false; set_prop max-tick-time -1; set_prop server-port "$PORT"
set_prop pause-when-empty-seconds 0   # 26.3 stops ticking 60 s after the last player leaves

VANILLA_CP="$(find "$SERVER_DIR/libraries" -name '*.jar' | sort | tr '\n' ':')$SERVER_DIR/versions/26.3/server-26.3.jar"
JVM=(-Xms"$HEAP" -Xmx"$HEAP" -XX:+UseG1GC -Dstdout.encoding=UTF-8)
UNIVERSE="$OUT/worlds/soak-$VARIANT"; rm -rf "$UNIVERSE"; mkdir -p "$UNIVERSE"; cp -r "$OUT/worlds/template/bench" "$UNIVERSE/"
rm -rf "$SERVER_DIR/mods"
case "$VARIANT" in
  vanilla) CMD=("$JAVA" "${JVM[@]}" -cp "$VANILLA_CP" net.minecraft.server.Main) ;;
  weaver) CMD=("$JAVA" "${JVM[@]}" --enable-native-access=ALL-UNNAMED -cp "$VANILLA_CP"
      "-javaagent:$AGENT=side=server;integratedServer=false;modsDir=$OUT/pack-weaver;configDir=$OUT/soak-config;dataDir=$OUT/soak-data;markersFile=$OUT/logs/soak-markers.log"
      net.minecraft.server.Main) ;;
  neoforge)
    mkdir -p "$SERVER_DIR/mods"; cp "$OUT"/pack-neoforge/*.jar "$SERVER_DIR/mods/"
    args="$(sed -e "s|libraries/|$NF_DIR/libraries/|g" -e "s|-DlibraryDirectory=[^ ]*|-DlibraryDirectory=$NF_DIR/libraries|" \
      "$NF_DIR/libraries/net/neoforged/neoforge/"*/unix_args.txt | tr '\n' ' ')"
    # shellcheck disable=SC2206
    CMD=("$JAVA" "${JVM[@]}" $args) ;;
  *) echo "soak.sh: --variant must be vanilla, weaver or neoforge" >&2; exit 2 ;;
esac
CMD+=(nogui --universe "$UNIVERSE" --world bench)

LOG="$OUT/logs/soak-$VARIANT.log"; FIFO="$OUT/logs/soak-stdin"; rm -f "$FIFO"; mkfifo "$FIFO"
( cd "$SERVER_DIR" && exec "${CMD[@]}" ) < "$FIFO" > "$LOG" 2>&1 &
SERVER_PID=$!
exec 3> "$FIFO"
send() { printf '%s\n' "$1" >&3; }
for _ in $(seq 1 1800); do grep -q 'Done (' "$LOG" 2>/dev/null && break; kill -0 "$SERVER_PID" || exit 1; sleep 0.5; done
send "forceload add -64 -64 79 79"
send "fill -8 200 -8 24 200 24 minecraft:stone"
send "fill -8 201 -8 24 203 24 minecraft:glass hollow"
send "fill -7 201 -7 23 203 23 minecraft:air"
sleep 5
for i in $(seq 1 "$MOBS"); do send "summon minecraft:cow $(( (i % 30) - 6 )) 202 $(( ((i / 30) % 30) - 6 ))"; done

CSV="$OUT/soak-$VARIANT.csv"
echo "elapsed_s,mspt_avg,mspt_p95,heap_used_mb,rss_mb" > "$CSV"
start=$(date +%s)
end=$(python3 -c "import sys; print(int($start + float('$HOURS') * 3600))")
next_save=$(( start + 600 ))
while [ "$(date +%s)" -lt "$end" ]; do
  kill -0 "$SERVER_PID" 2>/dev/null || { echo "SOAK ok=false reason=server-exited log=$LOG"; exit 1; }
  mark=$(wc -l < "$LOG")
  send "tick query"; sleep 3
  read -r avg _ p95 < <(tail -n +"$((mark + 1))" "$LOG" > "$OUT/logs/soak-sample.txt"; python3 "$HERE/ticks.py" "$OUT/logs/soak-sample.txt")
  heap_kb="$("$JCMD" "$SERVER_PID" GC.heap_info 2>/dev/null | grep -Eo 'used [0-9]+K' | head -n 1 | grep -Eo '[0-9]+')"
  rss_kb="$(grep VmRSS "/proc/$SERVER_PID/status" 2>/dev/null | grep -Eo '[0-9]+' || ps -o rss= -p "$SERVER_PID" | tr -d ' ')"
  echo "$(( $(date +%s) - start )),$avg,$p95,$(( ${heap_kb:-0} / 1024 )),$(( ${rss_kb:-0} / 1024 ))" >> "$CSV"
  if [ "$(date +%s)" -ge "$next_save" ]; then send "save-all"; next_save=$(( next_save + 600 )); fi
  sleep $(( EVERY > 3 ? EVERY - 3 : 1 ))
done
python3 - "$CSV" "$VARIANT" <<'EOF'
import csv, statistics, sys
rows = [r for r in csv.DictReader(open(sys.argv[1])) if r["mspt_avg"] != "nan"]
if not rows:
    print("SOAK ok=false reason=no-samples"); sys.exit(1)
total = int(rows[-1]["elapsed_s"])
window = min(3600, max(60, total // 4))
first = [r for r in rows if int(r["elapsed_s"]) <= window]
last = [r for r in rows if int(r["elapsed_s"]) >= total - window]
def m(rs, k): return statistics.fmean(float(r[k]) for r in rs)
print(f"SOAK ok=true variant={sys.argv[2]} hours={total / 3600:.2f} samples={len(rows)} window_s={window} "
      f"mspt first={m(first, 'mspt_avg'):.2f} last={m(last, 'mspt_avg'):.2f} "
      f"rss_mb first={m(first, 'rss_mb'):.0f} last={m(last, 'rss_mb'):.0f} max={max(int(r['rss_mb']) for r in rows)} "
      f"heap_min_mb first={min(int(r['heap_used_mb']) for r in first)} "
      f"last={min(int(r['heap_used_mb']) for r in last)}")
EOF
