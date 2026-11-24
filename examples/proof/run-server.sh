#!/usr/bin/env bash
# Linux and macOS twin of run-server.ps1: the dedicated-server proof.
# Needs build.sh first, and work/server-26.3 from tools/fetch-game/fetch-server.sh.
set -uo pipefail

ROOT_DIR="$(cd -- "$(dirname -- "$0")" && pwd)"
REPO="$(cd -- "$ROOT_DIR/../.." && pwd)"
OUT="$ROOT_DIR/out"
LOGS="$OUT/logs"
SERVER_DIR="${WEAVER_SERVER_DIR:-$REPO/work/server-26.3}"
PORT="${WEAVER_SERVER_PORT:-25566}"
LOG="$LOGS/server.log"
MARKERS="$LOGS/server-markers.log"

[ -f "$OUT/proof.jar" ] || { echo "run build.sh first" >&2; exit 1; }
mkdir -p "$LOGS"

# The data registry check reads the proof data pack through the server data pack load.
LEVEL="world"
if [ -f "$SERVER_DIR/server.properties" ]; then
  name="$(sed -n 's/^level-name=\(.*\)$/\1/p' "$SERVER_DIR/server.properties" | head -n 1 | tr -d '\r')"
  [ -n "$name" ] && LEVEL="$name"
fi
DATAPACKS="$SERVER_DIR/$LEVEL/datapacks"
mkdir -p "$DATAPACKS"
rm -rf "$DATAPACKS/weaverproof_data"
cp -r "$ROOT_DIR/datapack/weaverproof_data" "$DATAPACKS/weaverproof_data"

echo "SERVER START dir=$SERVER_DIR port=$PORT log=$LOG"
if ! bash "$REPO/tools/launcher/launch.sh" --side server --server-dir "$SERVER_DIR" \
    --agent-jar "$REPO/core/build/agent/weaver-agent.jar" --mods-dir "$OUT/mods" \
    --config-dir "$OUT/server-config" --data-dir "$OUT/server-data" \
    --log "$LOG" --markers "$MARKERS" --port "$PORT" --timeout "${WEAVER_PROOF_TIMEOUT:-180}" \
    --wait-for "PROOF RESULT ok=true side=server"; then
  echo "SERVER RESULT ok=false log=$LOG"
  exit 1
fi
echo "SERVER RESULT ok=true log=$LOG"
grep -E "PROOF (PHASE|CONTENT|CHECK|RESULT|MIXIN)" "$LOG" | grep -vE "CHECK ok=true" || true
grep -E "PROOF RESULT|GAME EVENTS PROOF RESULT|GAME HOOK SUMMARY|MIXIN" "$LOG" | tail -n 20
grep -q "GAME EVENTS PROOF RESULT ok=true" "$LOG" || { echo "SERVER RESULT game-events=missing-or-failed"; exit 1; }
