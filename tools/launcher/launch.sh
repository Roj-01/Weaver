#!/usr/bin/env bash
# Linux and macOS twin of tools/launcher/launch.ps1: starts a Weaver client or
# dedicated server with the agent, waits for a marker line, and stops the game.
#
#   bash tools/launcher/launch.sh --side server --server-dir work/server-26.3 \
#       --mods-dir examples/proof/out/mods --wait-for "PROOF RESULT ok=true side=server"
#
# Options (defaults as in launch.ps1):
#   --side client|server     --memory 8G          --game-dir DIR   --server-dir DIR
#   --agent-jar JAR          --mods-dir DIR       --config-dir DIR --data-dir DIR
#   --log FILE               --markers FILE       --port N         --world NAME
#   --timeout SECONDS        --wait-for REGEX     --username NAME  --uuid UUID
#   --quick-play-world NAME  --quick-play-server HOST:PORT
#   --no-integrated-server   --shared-class-space --keep-running   --interactive
#   --debug [--debug-port N] [--debug-suspend]    --dry-run
#   --jvm-arg ARG (repeatable; WEAVER_JVM_ARGS adds space-separated ones too)
# Exit: 0 when the marker was seen (or no marker was asked for and the game ran), 1 otherwise.
set -u

HERE="$(cd -- "$(dirname -- "$0")" && pwd)"
ROOT="$(cd -- "$HERE/../.." && pwd)"

SIDE="client"
MEMORY="${WEAVER_MEMORY:-8G}"
GAME_DIR="${WEAVER_GAME_DIR:-}"
SERVER_DIR="${WEAVER_SERVER_DIR:-}"
AGENT_JAR=""
MODS_DIR=""
CONFIG_DIR=""
DATA_DIR=""
LOG=""
MARKERS=""
USERNAME="WeaverProof"
UUID="da816c73-37ef-3826-bda4-5ae589e5ac56"
QUICK_WORLD=""
QUICK_SERVER=""
WORLD=""
PORT=25566
TIMEOUT=90
WAIT_FOR=""
NO_INTEGRATED=0
SHARED=0
KEEP_RUNNING=0
INTERACTIVE=0
DEBUG=0
DEBUG_PORT=5005
DEBUG_SUSPEND=n
DRY_RUN=0
EXTRA_JVM=()

need() { [ $# -ge 2 ] || { echo "launch.sh: $1 needs a value" >&2; exit 2; }; }
while [ $# -gt 0 ]; do
  case "$1" in
    --side) need "$@"; SIDE="$2"; shift ;;
    --memory) need "$@"; MEMORY="$2"; shift ;;
    --game-dir) need "$@"; GAME_DIR="$2"; shift ;;
    --server-dir) need "$@"; SERVER_DIR="$2"; shift ;;
    --agent-jar) need "$@"; AGENT_JAR="$2"; shift ;;
    --mods-dir) need "$@"; MODS_DIR="$2"; shift ;;
    --config-dir) need "$@"; CONFIG_DIR="$2"; shift ;;
    --data-dir) need "$@"; DATA_DIR="$2"; shift ;;
    --log) need "$@"; LOG="$2"; shift ;;
    --markers) need "$@"; MARKERS="$2"; shift ;;
    --username) need "$@"; USERNAME="$2"; shift ;;
    --uuid) need "$@"; UUID="$2"; shift ;;
    --quick-play-world) need "$@"; QUICK_WORLD="$2"; shift ;;
    --quick-play-server) need "$@"; QUICK_SERVER="$2"; shift ;;
    --world) need "$@"; WORLD="$2"; shift ;;
    --port) need "$@"; PORT="$2"; shift ;;
    --timeout) need "$@"; TIMEOUT="$2"; shift ;;
    --wait-for) need "$@"; WAIT_FOR="$2"; shift ;;
    --no-integrated-server) NO_INTEGRATED=1 ;;
    --shared-class-space) SHARED=1 ;;
    --keep-running) KEEP_RUNNING=1 ;;
    --interactive) INTERACTIVE=1 ;;
    --debug) DEBUG=1 ;;
    --debug-port) need "$@"; DEBUG_PORT="$2"; shift ;;
    --debug-suspend) DEBUG_SUSPEND=y ;;
    --dry-run) DRY_RUN=1 ;;
    --jvm-arg) need "$@"; EXTRA_JVM+=("$2"); shift ;;
    -h|--help) sed -n '2,18p' "$0"; exit 0 ;;
    *) echo "launch.sh: unknown option: $1" >&2; exit 2 ;;
  esac
  shift
done

case "$SIDE" in client|server) ;; *) echo "launch.sh: --side must be client or server" >&2; exit 2 ;; esac
[ "${WEAVER_SHARED_CLASS_SPACE:-}" = "true" ] && SHARED=1

abs() { case "$1" in /*) printf '%s' "$1" ;; *) printf '%s/%s' "$PWD" "$1" ;; esac; }

[ -n "$AGENT_JAR" ] || AGENT_JAR="$ROOT/core/build/agent/weaver-agent.jar"
[ -n "$MODS_DIR" ] || MODS_DIR="$ROOT/mods"
[ -n "$CONFIG_DIR" ] || CONFIG_DIR="$ROOT/run/config"
[ -n "$DATA_DIR" ] || DATA_DIR="$ROOT/run/data"
[ -n "$LOG" ] || LOG="$ROOT/run/logs/$SIDE.log"
[ -n "$MARKERS" ] || MARKERS="$ROOT/run/logs/$SIDE-markers.log"
AGENT_JAR="$(abs "$AGENT_JAR")"; MODS_DIR="$(abs "$MODS_DIR")"; CONFIG_DIR="$(abs "$CONFIG_DIR")"
DATA_DIR="$(abs "$DATA_DIR")"; LOG="$(abs "$LOG")"; MARKERS="$(abs "$MARKERS")"

JDK="$(bash "$ROOT/tools/jdk.sh" 26 | head -n 1)"
[ -n "$JDK" ] || { echo "launch.sh: no JDK 26 found; set WEAVER_JDK or JAVA_HOME (./gradlew provisions one in ~/.gradle/jdks)" >&2; exit 1; }
JAVA="$JDK/bin/java"

[ -f "$AGENT_JAR" ] || { echo "launch.sh: agent jar missing: $AGENT_JAR (run ./gradlew :core:agentJar)" >&2; exit 1; }
mkdir -p "$(dirname "$LOG")" "$CONFIG_DIR" "$DATA_DIR"
rm -f "$LOG" "$LOG.err" "$MARKERS"
CRASH_FILE="$(dirname "$LOG")/hs_err_pid%p.log"

INTEGRATED=false
[ "$SIDE" = client ] && [ "$NO_INTEGRATED" = 0 ] && INTEGRATED=true
AGENT_ARG="-javaagent:$AGENT_JAR=side=$SIDE;integratedServer=$INTEGRATED;modsDir=$MODS_DIR;configDir=$CONFIG_DIR;dataDir=$DATA_DIR;markersFile=$MARKERS"

JVM=(-Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 "-Xmx$MEMORY" "-XX:ErrorFile=$CRASH_FILE" --enable-native-access=ALL-UNNAMED)
# shellcheck disable=SC2206
[ -n "${WEAVER_JVM_ARGS:-}" ] && JVM+=(${WEAVER_JVM_ARGS})
[ "${#EXTRA_JVM[@]}" -gt 0 ] && JVM+=("${EXTRA_JVM[@]}")
[ "$DEBUG" = 1 ] && JVM+=("-agentlib:jdwp=transport=dt_socket,server=y,suspend=$DEBUG_SUSPEND,address=*:$DEBUG_PORT")

if [ "$SIDE" = client ]; then
  [ -n "$GAME_DIR" ] || { echo "launch.sh: --game-dir is required for the client" >&2; exit 2; }
  GAME_DIR="$(abs "$GAME_DIR")"
  CP_FILE="$GAME_DIR/classpath.txt"
  [ -f "$CP_FILE" ] || { echo "launch.sh: missing game classpath: $CP_FILE" >&2; exit 1; }
  # classpath.txt holds absolute ';'-separated paths; rebase stale entries onto GAME_DIR.
  CP=""
  missing=0
  IFS=';' read -r -a entries <<< "$(tr -d '\r\n' < "$CP_FILE")"
  for entry in "${entries[@]}"; do
    [ -n "$entry" ] || continue
    entry="${entry//\\//}"
    if [ ! -f "$entry" ]; then
      case "$entry" in
        */libraries/*) candidate="$GAME_DIR/libraries/${entry##*/libraries/}" ;;
        */client.jar) candidate="$GAME_DIR/client.jar" ;;
        *) candidate="" ;;
      esac
      if [ -n "$candidate" ] && [ -f "$candidate" ]; then entry="$candidate"; else missing=$((missing + 1)); fi
    fi
    CP="${CP:+$CP:}$entry"
  done
  [ "$missing" -gt 0 ] && echo "WARNING: $missing game classpath entries are missing; rerun tools/fetch-game/fetch-game.sh" >&2
  NATIVES="$GAME_DIR/natives"
  JVM+=(-XX:StackShadowPages=32 "-Djava.library.path=$NATIVES/java" "-Djna.tmpdir=$NATIVES/jna"
        "-Dorg.lwjgl.system.SharedLibraryExtractPath=$NATIVES/lwjgl" "-Dio.netty.native.workdir=$NATIVES/netty"
        --add-exports java.base/jdk.internal.misc=ALL-UNNAMED)
  GAME=(--username "$USERNAME" --version 26.3 --gameDir "$GAME_DIR" --assetsDir "$GAME_DIR/assets"
        --assetIndex 34 --uuid "$UUID" --accessToken weaver-offline-0 --xuid 0 --versionType release)
  [ -n "$QUICK_WORLD" ] && GAME+=(--quickPlaySingleplayer "$QUICK_WORLD")
  [ -n "$QUICK_SERVER" ] && GAME+=(--quickPlayMultiplayer "$QUICK_SERVER")
  MAIN=net.minecraft.client.main.Main
  WORKDIR="$GAME_DIR"
else
  [ -n "$SERVER_DIR" ] || { echo "launch.sh: --server-dir is required for the server" >&2; exit 2; }
  SERVER_DIR="$(abs "$SERVER_DIR")"
  SERVER_JAR="$SERVER_DIR/versions/26.3/server-26.3.jar"
  [ -f "$SERVER_JAR" ] || { echo "launch.sh: missing real server jar: $SERVER_JAR (run tools/fetch-game/fetch-server.sh)" >&2; exit 1; }
  CP="$(find "$SERVER_DIR/libraries" -name '*.jar' | sort | tr '\n' ':')$SERVER_JAR"
  GAME=(nogui --port "$PORT")
  [ -n "$WORLD" ] && GAME+=(--world "$WORLD")
  MAIN=net.minecraft.server.Main
  WORKDIR="$SERVER_DIR"
fi

if [ "$SHARED" = 1 ]; then
  SHARED_CP="$(dirname "$LOG")/shared-classpath.txt"
  printf '%s' "$CP" > "$SHARED_CP"
  echo "WARNING: shared class space is opt-in and experimental; it requires the net.weaver.core.SharedMain bootstrap."
  ARGS=("${JVM[@]}" -Dweaver.classspace.shared=true "-Dweaver.shared.main=$MAIN"
        "-Dweaver.shared.classpathFile=$SHARED_CP" -cp "$AGENT_JAR" "$AGENT_ARG" net.weaver.core.SharedMain "${GAME[@]}")
else
  ARGS=("${JVM[@]}" -cp "$CP" "$AGENT_ARG" "$MAIN" "${GAME[@]}")
fi

echo "LAUNCH side=$SIDE shared=$([ "$SHARED" = 1 ] && echo true || echo false) workdir=$WORKDIR log=$LOG"
[ "$DEBUG" = 1 ] && echo "LAUNCH DEBUG side=$SIDE port=$DEBUG_PORT suspend=$DEBUG_SUSPEND"
if [ "$DRY_RUN" = 1 ]; then
  echo "DRY RUN $JAVA ${ARGS[*]}"
  exit 0
fi
if [ "$INTERACTIVE" = 1 ]; then
  cd "$WORKDIR" && exec "$JAVA" "${ARGS[@]}"
fi

( cd "$WORKDIR" && exec "$JAVA" "${ARGS[@]}" ) > "$LOG" 2> "$LOG.err" < /dev/null &
PID=$!

marker=0
if [ -n "$WAIT_FOR" ]; then
  deadline=$(( $(date +%s) + TIMEOUT ))
  while [ "$(date +%s)" -lt "$deadline" ]; do
    if [ -f "$LOG" ] && grep -Eq -- "$WAIT_FOR" "$LOG"; then marker=1; break; fi
    kill -0 "$PID" 2>/dev/null || break
    sleep 0.5
  done
else
  sleep 1
fi

if [ "$KEEP_RUNNING" = 1 ]; then
  if ! kill -0 "$PID" 2>/dev/null; then
    echo "LAUNCH RESULT side=$SIDE ok=false exited=true log=$LOG"
    tail -n 80 "$LOG"; tail -n 40 "$LOG.err"
    exit 1
  fi
  if [ -z "$WAIT_FOR" ] || [ "$marker" = 1 ]; then
    echo "LAUNCH RESULT side=$SIDE ok=true marker=$([ "$marker" = 1 ] && echo true || echo false) pid=$PID log=$LOG"
    exit 0
  fi
  echo "LAUNCH RESULT side=$SIDE ok=false marker=false pid=$PID log=$LOG"
  exit 1
fi

if kill -0 "$PID" 2>/dev/null; then
  kill "$PID" 2>/dev/null
  for _ in 1 2 3 4 5 6 7 8 9 10; do kill -0 "$PID" 2>/dev/null || break; sleep 0.5; done
  kill -9 "$PID" 2>/dev/null
fi
wait "$PID" 2>/dev/null
code=$?

if [ "$marker" = 1 ]; then
  echo "LAUNCH RESULT side=$SIDE ok=true marker=true log=$LOG"
  exit 0
fi
echo "LAUNCH EXIT side=$SIDE code=$code"
for crash in "$(dirname "$LOG")"/hs_err_pid*.log; do [ -f "$crash" ] && echo "LAUNCH CRASH REPORT $crash"; done
echo "LAUNCH RESULT side=$SIDE ok=false marker=false log=$LOG"
[ -f "$LOG" ] && tail -n 80 "$LOG"
[ -f "$LOG.err" ] && tail -n 40 "$LOG.err"
exit 1
