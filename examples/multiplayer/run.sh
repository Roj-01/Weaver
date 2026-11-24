#!/usr/bin/env bash
# Linux and macOS twin of run.ps1, plus Weaver's mod sync.
#
# A dedicated server with weavermp and separate clients joining it over
# 127.0.0.1:
#   match        same mod: joins, registries, data maps, a capability and a channel arrive
#   extra-item   one extra item on the client: the registry check refuses the join
#   version      weavermp 1.0.1 while the server shares nothing: refused (version mismatch)
#   missing      no weavermp while the server shares nothing: refused (missing required mod)
# Then the server shares its mods and a config file (mod sync):
#   sync-decline the player declines the download: refused as before, nothing staged
#   sync-accept  the player accepts: the client downloads weavermp and the config,
#                checks their SHA-256 and asks for a restart
#   sync-restart the restarted client installs them before loading mods and joins
#   sync-upgrade a client with weavermp 1.0.1 gets 1.0.0 from the server; the old jar
#                goes to mods-disabled; after a restart it joins
#
# The client needs a display: without DISPLAY this starts Xvfb (software OpenGL
# through Mesa; SDL is told to use EGL because Xvfb offers no sRGB GLX visual).
# For the test the server runs in offline mode without a whitelist: server.properties is changed and
# restored on exit. The client's first-launch screens are marked as seen in the
# game folder's options.txt.
set -uo pipefail

ROOT_DIR="$(cd -- "$(dirname -- "$0")" && pwd)"
REPO="$(cd -- "$ROOT_DIR/../.." && pwd)"
OUT="$ROOT_DIR/out"
LOGS="$OUT/logs"
LAUNCH="$REPO/tools/launcher/launch.sh"
AGENT="$REPO/core/build/agent/weaver-agent.jar"
SERVER_DIR="${WEAVER_SERVER_DIR:-$REPO/work/server-26.3}"
GAME_DIR="${WEAVER_GAME_DIR:-$REPO/work/game-26.3}"
PORT="${WEAVER_MP_PORT:-25570}"
ATTEMPTS="${WEAVER_MP_ATTEMPTS:-2}"
CLIENT_MEMORY="${WEAVER_MP_CLIENT_MEMORY:-3G}"
SYNC_SETTINGS="$OUT/server-sync.properties"
SYNC_FOLDER="$OUT/server-sync"

[ -d "$OUT/mods-server" ] || { echo "run build.sh first" >&2; exit 1; }
rm -rf "$LOGS" "$OUT"/client-* "$OUT"/sync-* "$SYNC_FOLDER"
mkdir -p "$LOGS"

XVFB_PID=""
SERVER_PID=""
PROPS="$SERVER_DIR/server.properties"
PROPS_BACKUP="$OUT/server.properties.backup"
cleanup() {
  [ -n "$SERVER_PID" ] && kill "$SERVER_PID" 2>/dev/null
  [ -n "$XVFB_PID" ] && kill "$XVFB_PID" 2>/dev/null
  if [ -f "$PROPS_BACKUP" ]; then mv -f "$PROPS_BACKUP" "$PROPS"; fi
}
trap cleanup EXIT
trap 'exit 130' INT TERM   # runs the EXIT trap too, so server.properties is restored

if [ -z "${DISPLAY:-}" ] && [ "$(uname)" != "Darwin" ]; then
  command -v Xvfb >/dev/null || { echo "MP RESULT ok=false reason=no-display (install xvfb or set DISPLAY)"; exit 1; }
  for n in 99 98 97 96; do
    [ -e "/tmp/.X11-unix/X$n" ] && continue
    Xvfb ":$n" -screen 0 1280x720x24 +extension GLX -noreset > "$LOGS/xvfb.log" 2>&1 &
    XVFB_PID=$!
    export DISPLAY=":$n"
    break
  done
  sleep 2
  export SDL_VIDEO_FORCE_EGL=1 LIBGL_ALWAYS_SOFTWARE=1
  echo "MP DISPLAY xvfb=$DISPLAY renderer=mesa-software"
fi

if [ -f "$PROPS" ]; then
  cp "$PROPS" "$PROPS_BACKUP"
  sed -i.tmp -e 's/^online-mode=.*/online-mode=false/' -e 's/^enforce-secure-profile=.*/enforce-secure-profile=false/' \
    -e 's/^white-list=.*/white-list=false/' -e 's/^enforce-whitelist=.*/enforce-whitelist=false/' "$PROPS"
  rm -f "$PROPS.tmp"
  echo "MP SERVER offline mode, no whitelist for the test (server.properties restored on exit)"
fi

# Quick play cannot get past the first-launch screens, so skip them as a player would have.
OPTIONS="$GAME_DIR/options.txt"
touch "$OPTIONS"
for pair in onboardAccessibility:false skipMultiplayerWarning:true joinedFirstServer:true; do
  key="${pair%%:*}"
  if grep -q "^$key:" "$OPTIONS"; then
    sed -i.tmp "s/^$key:.*/$pair/" "$OPTIONS" && rm -f "$OPTIONS.tmp"
  else
    echo "$pair" >> "$OPTIONS"
  fi
done

sync_settings() { # serve-mods serve-configs
  printf 'serve-mods=%s\nserve-configs=%s\nmax-file-mb=64\n' "$1" "$2" > "$SYNC_SETTINGS"
}
sync_settings false false
mkdir -p "$SYNC_FOLDER/config/weavermp"
printf '# shared by the server\ngreeting = "hello from the server"\n' > "$SYNC_FOLDER/config/weavermp/hello.toml"

WORLD="weaver-mp"
rm -rf "${SERVER_DIR:?}/$WORLD"
echo "MP SERVER START port=$PORT world=$WORLD"
bash "$LAUNCH" --side server --server-dir "$SERVER_DIR" --agent-jar "$AGENT" --mods-dir "$OUT/mods-server" \
  --config-dir "$OUT/server-config" --data-dir "$OUT/server-data" --log "$LOGS/server.log" \
  --markers "$LOGS/server-markers.log" --port "$PORT" --world "$WORLD" --keep-running --timeout 240 \
  --wait-for 'Done \(' --memory 3G \
  --jvm-arg "-Dweaver.sync.settings=$SYNC_SETTINGS" --jvm-arg "-Dweaver.sync.folder=$SYNC_FOLDER" \
  > "$LOGS/server-launch.txt" 2>&1
SERVER_PID="$(sed -n 's/.*LAUNCH RESULT side=server ok=true .*pid=\([0-9]*\).*/\1/p' "$LOGS/server-launch.txt" | head -n 1)"
if [ -z "$SERVER_PID" ]; then
  cat "$LOGS/server-launch.txt"
  echo "MP RESULT ok=false reason=server-did-not-start log=$LOGS/server.log"
  exit 1
fi

# client NAME MODS_DIR WAIT_FOR [ENV=VALUE...]: runs one client until WAIT_FOR shows in its log
client() {
  local name="$1" mods="$2" wait="$3"; shift 3
  local log="$LOGS/client-$name.log" attempt
  for attempt in $(seq 1 "$ATTEMPTS"); do
    env "$@" bash "$LAUNCH" --side client --game-dir "$GAME_DIR" --agent-jar "$AGENT" --mods-dir "$mods" \
      --config-dir "$OUT/client-config-$name" --data-dir "$OUT/client-data-$name" --log "$log" \
      --markers "$LOGS/client-$name-markers.log" --quick-play-server "127.0.0.1:$PORT" --memory "$CLIENT_MEMORY" \
      --timeout 240 --wait-for "$wait" > "$LOGS/client-$name-launch.txt" 2>&1
    grep -Eq -- "$wait" "$log" 2>/dev/null && return 0
    echo "MP CLIENT $name attempt=$attempt ended without '$wait'; retrying"
  done
  return 1
}
line() { grep -E -- "$2" "$1" 2>/dev/null | head -n 1 | tr -d '\r' | sed 's/^.*\[STDOUT\]: //'; }

declare -A RESULTS
ORDER=()
check() { # name ok detail
  RESULTS[$1]="$2"; ORDER+=("$1")
  echo "MP CHECK $1 ok=$2 $3"
}

# WEAVER_MP_ONLY=sync skips checks 1-4 (for working on mod sync)
ONLY="${WEAVER_MP_ONLY:-all}"
EXPECTED=8; [ "$ONLY" = sync ] && EXPECTED=4

# 1-4: the classic checks, with the server sharing nothing
if [ "$ONLY" = sync ]; then :
elif client match "$OUT/mods-client" "MP CLIENT RESULT ok="; then
  log="$LOGS/client-match.log"
  ok=false
  grep -q "MP CLIENT RESULT ok=true" "$log" && grep -q "DATA MAPS synced" "$log" \
    && grep -q "DATA REGISTRIES synced" "$log" && ok=true
  check match "$ok" "$(line "$log" "MP CLIENT RESULT ok=")"
else check match false "no result"; fi

if [ "$ONLY" = sync ]; then :
elif client extra-item "$OUT/mods-client" "REGISTRY CHECK ok=false" WEAVER_MP_EXTRA_ITEM=1; then
  reason="$(line "$LOGS/client-extra-item.log" "REGISTRY CHECK ok=false")"
  case "$reason" in *"not on the server weavermp:extra"*) ok=true ;; *) ok=false ;; esac
  check extra-item "$ok" "$reason"
else check extra-item false "no refusal"; fi

if [ "$ONLY" = sync ]; then :
elif client version "$OUT/mods-client-v101" "mod version mismatch"; then
  log="$LOGS/client-version.log"
  ok=false; grep -q "MOD SYNC cannot-help" "$log" && ok=true
  check version "$ok" "$(line "$log" "mod version mismatch") | $(line "$log" "MOD SYNC cannot-help")"
else check version false "no refusal"; fi

if [ "$ONLY" = sync ]; then :
elif client missing "$OUT/mods-none" "missing required mod"; then
  log="$LOGS/client-missing.log"
  ok=false; grep -q "MOD SYNC cannot-help" "$log" && ok=true
  check missing "$ok" "$(line "$log" "missing required mod")"
else check missing false "no refusal"; fi

# 5-8: the server shares its mods and its config
sync_settings true true

mkdir -p "$OUT/sync-decline/mods" && cp "$OUT/weavermp-consent.jar" "$OUT/sync-decline/mods/"
if client sync-decline "$OUT/sync-decline/mods" "missing required mod" WEAVER_MP_SYNC_ANSWER=decline; then
  log="$LOGS/client-sync-decline.log"
  ok=false
  grep -q "MP SYNC SCREEN shown" "$log" && grep -q "MOD SYNC declined" "$log" \
    && [ ! -e "$OUT/client-data-sync-decline/sync/pending/plan.txt" ] && ok=true
  check sync-decline "$ok" "$(line "$log" "MP SYNC SCREEN shown")"
else check sync-decline false "no refusal"; fi

mkdir -p "$OUT/sync-new/mods" && cp "$OUT/weavermp-consent.jar" "$OUT/sync-new/mods/"
if client sync-accept "$OUT/sync-new/mods" "MOD SYNC downloaded" WEAVER_MP_SYNC_ANSWER=accept; then
  log="$LOGS/client-sync-accept.log"
  plan="$OUT/client-data-sync-accept/sync/pending/plan.txt"
  ok=false
  grep -q "MP SYNC ANSWER accept" "$log" && [ -f "$plan" ] && grep -q "^mod .* weavermp.jar$" "$plan" \
    && grep -q "^config .* weavermp/hello.toml$" "$plan" && ok=true
  check sync-accept "$ok" "$(line "$log" "MOD SYNC downloaded")"
else check sync-accept false "no download"; fi

# the restart uses the same folders: rename them to the accept run's
mv "$OUT/client-data-sync-accept" "$OUT/client-data-sync-restart" 2>/dev/null
mv "$OUT/client-config-sync-accept" "$OUT/client-config-sync-restart" 2>/dev/null
if client sync-restart "$OUT/sync-new/mods" "MP CLIENT RESULT ok="; then
  log="$LOGS/client-sync-restart.log"
  ok=false
  grep -q "MOD SYNC APPLIED .*mods=1 configs=1" "$log" && grep -q "MP CLIENT RESULT ok=true" "$log" \
    && cmp -s "$OUT/sync-new/mods/weavermp.jar" "$OUT/mods-server/weavermp.jar" \
    && cmp -s "$OUT/client-config-sync-restart/weavermp/hello.toml" "$SYNC_FOLDER/config/weavermp/hello.toml" \
    && ok=true
  check sync-restart "$ok" "$(line "$log" "MOD SYNC APPLIED") | $(line "$log" "MP CLIENT RESULT ok=")"
else check sync-restart false "no join"; fi

mkdir -p "$OUT/sync-old/mods" && cp "$OUT/weavermp-consent.jar" "$OUT/sync-old/mods/"
cp "$OUT/mods-client-v101/weavermp.jar" "$OUT/sync-old/mods/weavermp.jar"
ok=false
if client sync-upgrade "$OUT/sync-old/mods" "MOD SYNC downloaded" WEAVER_MP_SYNC_ANSWER=accept; then
  plan="$OUT/client-data-sync-upgrade/sync/pending/plan.txt"
  if grep -q "^disable .* weavermp.jar$" "$plan" 2>/dev/null; then
    mv "$OUT/client-data-sync-upgrade" "$OUT/client-data-sync-upgraded"
    mv "$OUT/client-config-sync-upgrade" "$OUT/client-config-sync-upgraded"
    if client sync-upgraded "$OUT/sync-old/mods" "MP CLIENT RESULT ok="; then
      log="$LOGS/client-sync-upgraded.log"
      grep -q "MOD SYNC APPLIED .*disabled=1" "$log" && grep -q "MP CLIENT RESULT ok=true" "$log" \
        && cmp -s "$OUT/sync-old/mods/weavermp.jar" "$OUT/mods-server/weavermp.jar" \
        && cmp -s "$OUT/sync-old/mods-disabled/weavermp.jar" "$OUT/mods-client-v101/weavermp.jar" && ok=true
    fi
  fi
fi
check sync-upgrade "$ok" "$(line "$LOGS/client-sync-upgraded.log" "MOD SYNC APPLIED")"

all=true
summary=""
for name in "${ORDER[@]}"; do
  summary="$summary $name=${RESULTS[$name]}"
  [ "${RESULTS[$name]}" = true ] || all=false
done
[ "${#ORDER[@]}" -eq "$EXPECTED" ] || all=false
echo "MP SERVER sync lines: $(grep -c "MOD SYNC offer" "$LOGS/server.log") offers"
echo "MP RESULT ok=$all$summary logs=$LOGS"
[ "$all" = true ]
