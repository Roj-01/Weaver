#!/usr/bin/env bash
# Linux and macOS twin of build.ps1: compiles the proof mod against the game,
# the agent libraries and api-game, and writes out/proof.jar and out/mods/proof.jar.
set -euo pipefail

ROOT_DIR="$(cd -- "$(dirname -- "$0")" && pwd)"
REPO="$(cd -- "$ROOT_DIR/../.." && pwd)"
OUT="$ROOT_DIR/out"
GAME_DIR="${WEAVER_GAME_DIR:-$REPO/work/game-26.3}"
AGENT_LIB="$REPO/core/build/agent/lib"

JDK="$(bash "$REPO/tools/jdk.sh" 26 | head -n 1)"
[ -n "$JDK" ] || { echo "No JDK 26 found. Set WEAVER_JDK or JAVA_HOME." >&2; exit 1; }

CP_FILE="$GAME_DIR/classpath.txt"
[ -f "$CP_FILE" ] || { echo "game classpath missing: $CP_FILE" >&2; exit 1; }
[ -d "$AGENT_LIB" ] || { echo "agent lib missing: $AGENT_LIB (run ./gradlew :core:agentJar)" >&2; exit 1; }

GAME_CP="$(tr -d '\r\n' < "$CP_FILE" | tr ';' ':')"
LIB_CP="$(find "$AGENT_LIB" -maxdepth 1 -name '*.jar' | sort | tr '\n' ':')"
API_GAME_JAR="$(ls -t "$REPO"/api-game/build/libs/api-game-*.jar 2>/dev/null | grep -v -e '-sources' -e '-javadoc' | head -n 1 || true)"
[ -n "$API_GAME_JAR" ] || API_GAME_JAR="$(ls "$AGENT_LIB"/api-game-*.jar 2>/dev/null | head -n 1 || true)"
[ -n "$API_GAME_JAR" ] || { echo "api-game jar missing: run ./gradlew :api-game:jar" >&2; exit 1; }

rm -rf "$OUT"
mkdir -p "$OUT/classes" "$OUT/mods"
find "$ROOT_DIR/src/main/java" -name '*.java' > "$OUT/sources.txt"
[ -s "$OUT/sources.txt" ] || { echo "No Java sources" >&2; exit 1; }

"$JDK/bin/javac" --release 26 -encoding UTF-8 -cp "$GAME_CP:$LIB_CP$API_GAME_JAR" -d "$OUT/classes" @"$OUT/sources.txt"
cp -r "$ROOT_DIR/src/main/resources/." "$OUT/classes/"
"$JDK/bin/jar" --create --file "$OUT/proof.jar" -C "$OUT/classes" .
cp "$OUT/proof.jar" "$OUT/mods/proof.jar"
echo "PROOF BUILD ok=true jar=$OUT/proof.jar mods=$OUT/mods"
