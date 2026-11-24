#!/usr/bin/env bash
# Linux and macOS twin of build.ps1: builds weavermp for the server and the
# matching client, the mod at version 1.0.1, an empty mods folder, and the
# client-only weavermp_consent mod that answers the mod sync screen in run.sh.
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
COMPILE_CP="$GAME_CP:$LIB_CP$API_GAME_JAR"

rm -rf "$OUT"
mkdir -p "$OUT/classes" "$OUT/consent-classes"
find "$ROOT_DIR/src/main/java" -name '*.java' > "$OUT/sources.txt"
"$JDK/bin/javac" --release 26 -encoding UTF-8 -cp "$COMPILE_CP" -d "$OUT/classes" @"$OUT/sources.txt"
cp -r "$ROOT_DIR/src/main/resources/." "$OUT/classes/"
"$JDK/bin/jar" --create --file "$OUT/weavermp.jar" -C "$OUT/classes" .

find "$ROOT_DIR/consent/src/main/java" -name '*.java' > "$OUT/consent-sources.txt"
"$JDK/bin/javac" --release 26 -encoding UTF-8 -cp "$COMPILE_CP" -d "$OUT/consent-classes" @"$OUT/consent-sources.txt"
cp -r "$ROOT_DIR/consent/src/main/resources/." "$OUT/consent-classes/"
"$JDK/bin/jar" --create --file "$OUT/weavermp-consent.jar" -C "$OUT/consent-classes" .

mkdir -p "$OUT/mods-server" "$OUT/mods-client" "$OUT/mods-client-v101" "$OUT/mods-none"
cp "$OUT/weavermp.jar" "$OUT/mods-server/weavermp.jar"
cp "$OUT/weavermp.jar" "$OUT/mods-client/weavermp.jar"

cp -r "$OUT/classes" "$OUT/classes-v101"
sed -i.bak 's/"version": "1.0.0"/"version": "1.0.1"/' "$OUT/classes-v101/weaver.mod.json"
rm -f "$OUT/classes-v101/weaver.mod.json.bak"
"$JDK/bin/jar" --create --file "$OUT/mods-client-v101/weavermp.jar" -C "$OUT/classes-v101" .
echo "MP BUILD ok=true out=$OUT"
