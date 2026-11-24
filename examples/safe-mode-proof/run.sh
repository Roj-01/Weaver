#!/usr/bin/env bash
# Safe mode, end to end, on a real dedicated server (work/server-26.3, your eula.txt):
#   1. crashtest breaks the start: the log names it (CRASH SUSPECT mod=crashtest) and the server stops;
#   2. the next start leaves it out (SAFE MODE skipped mod=crashtest) and the server comes up;
#   3. with -Dweaver.safeMode=off the mod is loaded again and the start breaks again.
set -uo pipefail
ROOT_DIR="$(cd -- "$(dirname -- "$0")" && pwd)"
REPO="$(cd -- "$ROOT_DIR/../.." && pwd)"
OUT="$ROOT_DIR/out"
SERVER_DIR="${WEAVER_SERVER_DIR:-$REPO/work/server-26.3}"
[ -f "$OUT/mods/crashtest.jar" ] || { echo "run build.sh first" >&2; exit 1; }
rm -rf "$OUT/data" "$OUT/config" "$OUT/logs"; mkdir -p "$OUT/logs"

boot() { # name wait-for [jvm-arg]
  local name="$1" wait="$2"; shift 2
  WEAVER_CRASHTEST=1 bash "$REPO/tools/launcher/launch.sh" --side server --server-dir "$SERVER_DIR" \
    --mods-dir "$OUT/mods" --config-dir "$OUT/config" --data-dir "$OUT/data" --log "$OUT/logs/$name.log" \
    --markers "$OUT/logs/$name-markers.log" --port 25592 --world safe-mode-proof --timeout 180 --memory 2G \
    --wait-for "$wait" "$@" > "$OUT/logs/$name-launch.txt" 2>&1
  grep -Eq -- "$wait" "$OUT/logs/$name.log"
}
ok=true
if boot crash "CRASH SUSPECT mod=crashtest"; then
  echo "SAFE MODE CHECK crash ok=true $(grep -o 'CRASH SUSPECT mod=crashtest[^[]*' "$OUT/logs/crash.log" | head -n 1 | cut -c1-160)"
else echo "SAFE MODE CHECK crash ok=false"; ok=false; fi
if boot skipped 'Done \(' && grep -q "SAFE MODE skipped mod=crashtest" "$OUT/logs/skipped.log"; then
  echo "SAFE MODE CHECK skipped ok=true $(grep -o 'SAFE MODE skipped mod=crashtest jar=[^ ]*' "$OUT/logs/skipped.log" | head -n 1)"
else echo "SAFE MODE CHECK skipped ok=false"; ok=false; fi
if boot off "crashtest broke the start on purpose" --jvm-arg -Dweaver.safeMode=off; then
  echo "SAFE MODE CHECK off ok=true (the mod loads and breaks the start again)"
else echo "SAFE MODE CHECK off ok=false"; ok=false; fi
rm -rf "${SERVER_DIR:?}/safe-mode-proof"
echo "SAFE MODE RESULT ok=$ok logs=$OUT/logs"
[ "$ok" = true ]
