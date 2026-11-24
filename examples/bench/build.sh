#!/usr/bin/env bash
# Generates and compiles the benchmark pack: COUNT (default 120) mods for Weaver
# and the same COUNT for NeoForge (gen-pack.py), one jar per mod in
# out/pack-weaver and out/pack-neoforge.
set -euo pipefail

HERE="$(cd -- "$(dirname -- "$0")" && pwd)"
REPO="$(cd -- "$HERE/../.." && pwd)"
OUT="$HERE/out"
COUNT="${1:-${WEAVER_BENCH_MODS:-120}}"
GAME_DIR="${WEAVER_GAME_DIR:-$REPO/work/game-26.3}"
NF_DIR="${WEAVER_NEOFORGE_DIR:-$REPO/work/neoforge-26.3}"
AGENT_LIB="$REPO/core/build/agent/lib"
JDK="$(bash "$REPO/tools/jdk.sh" 26 | head -n 1)"

[ -f "$GAME_DIR/classpath.txt" ] || { echo "game missing: run tools/fetch-game/fetch-game.sh" >&2; exit 1; }
[ -d "$NF_DIR/libraries" ] || { echo "NeoForge missing: run examples/bench/fetch-neoforge.sh" >&2; exit 1; }

rm -rf "$OUT/src" "$OUT/classes-weaver" "$OUT/classes-neoforge" "$OUT/pack-weaver" "$OUT/pack-neoforge"
mkdir -p "$OUT/classes-weaver" "$OUT/classes-neoforge" "$OUT/pack-weaver" "$OUT/pack-neoforge"
python3 "$HERE/gen-pack.py" "$OUT/src" "$COUNT"

GAME_CP="$(tr -d '\r\n' < "$GAME_DIR/classpath.txt" | tr ';' ':')"
LIB_CP="$(find "$AGENT_LIB" -maxdepth 1 -name '*.jar' | sort | tr '\n' ':')"
API_GAME_JAR="$(ls -t "$REPO"/api-game/build/libs/api-game-*.jar | grep -v -e '-sources' -e '-javadoc' | head -n 1)"
find "$OUT/src/weaver" -name '*.java' > "$OUT/weaver-sources.txt"
"$JDK/bin/javac" --release 26 -encoding UTF-8 -nowarn -cp "$GAME_CP:$LIB_CP$API_GAME_JAR" \
  -d "$OUT/classes-weaver" @"$OUT/weaver-sources.txt"

NF_CP="$(find "$NF_DIR/libraries" -name '*.jar' | sort | tr '\n' ':')"
find "$OUT/src/neoforge" -name '*.java' > "$OUT/neoforge-sources.txt"
"$JDK/bin/javac" --release 26 -encoding UTF-8 -nowarn -proc:none -cp "$NF_CP" \
  -d "$OUT/classes-neoforge" @"$OUT/neoforge-sources.txt"

for dir in "$OUT"/src/weaver/m*; do
  name="$(basename "$dir")"
  stage="$OUT/stage/$name-weaver"
  rm -rf "$stage"; mkdir -p "$stage/bench"
  cp -r "$OUT/classes-weaver/bench/$name" "$stage/bench/"
  cp -r "$dir/res/." "$stage/"
  "$JDK/bin/jar" --create --file "$OUT/pack-weaver/bench-$name.jar" -C "$stage" .
  stage="$OUT/stage/$name-neoforge"
  rm -rf "$stage"; mkdir -p "$stage/bench"
  cp -r "$OUT/classes-neoforge/bench/$name" "$stage/bench/"
  cp -r "$OUT/src/neoforge/$name/res/." "$stage/"
  "$JDK/bin/jar" --create --file "$OUT/pack-neoforge/bench-$name.jar" -C "$stage" .
done
rm -rf "$OUT/stage"
echo "BENCH BUILD ok=true mods=$COUNT weaver=$(ls "$OUT/pack-weaver" | wc -l) neoforge=$(ls "$OUT/pack-neoforge" | wc -l)"
