#!/usr/bin/env bash
# Builds the crashtest mod: a mixin that throws at the start of Bootstrap.bootStrap when
# WEAVER_CRASHTEST=1, so run.sh can check that safe mode names it and leaves it out.
set -euo pipefail
ROOT_DIR="$(cd -- "$(dirname -- "$0")" && pwd)"
REPO="$(cd -- "$ROOT_DIR/../.." && pwd)"
OUT="$ROOT_DIR/out"
GAME_DIR="${WEAVER_GAME_DIR:-$REPO/work/game-26.3}"
AGENT_LIB="$REPO/core/build/agent/lib"
JDK="$(bash "$REPO/tools/jdk.sh" 26 | head -n 1)"
GAME_CP="$(tr -d '\r\n' < "$GAME_DIR/classpath.txt" | tr ';' ':')"
LIB_CP="$(find "$AGENT_LIB" -maxdepth 1 -name '*.jar' | sort | tr '\n' ':')"
rm -rf "$OUT"; mkdir -p "$OUT/classes" "$OUT/mods"
find "$ROOT_DIR/src/main/java" -name '*.java' > "$OUT/sources.txt"
"$JDK/bin/javac" --release 26 -encoding UTF-8 -proc:none -cp "$GAME_CP:$LIB_CP" -d "$OUT/classes" @"$OUT/sources.txt"
cp -r "$ROOT_DIR/src/main/resources/." "$OUT/classes/"
"$JDK/bin/jar" --create --file "$OUT/mods/crashtest.jar" -C "$OUT/classes" .
echo "SAFE MODE BUILD ok=true jar=$OUT/mods/crashtest.jar"
