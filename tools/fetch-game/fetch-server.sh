#!/usr/bin/env bash
# Linux and macOS twin of fetch-server.ps1: downloads the official 26.3 server
# bundler (checked by SHA-1 against work/game-26.3/version.json) and unpacks the
# real server jar and its libraries into work/server-26.3, without running it.
#
#   bash tools/fetch-game/fetch-server.sh [--game-dir DIR] [--server-dir DIR] [--version 26.3]
#
# Running the server needs eula.txt with eula=true in the server folder: that is
# your acceptance of the Minecraft EULA (https://aka.ms/MinecraftEULA), so this
# script does not write it for you.
set -euo pipefail

HERE="$(cd -- "$(dirname -- "$0")" && pwd)"
ROOT="$(cd -- "$HERE/../.." && pwd)"
VERSION="26.3"
GAME_DIR=""
SERVER_DIR=""
while [ $# -gt 0 ]; do
  case "$1" in
    --game-dir) GAME_DIR="$2"; shift ;;
    --server-dir) SERVER_DIR="$2"; shift ;;
    --version) VERSION="$2"; shift ;;
    -h|--help) sed -n '2,10p' "$0"; exit 0 ;;
    *) echo "fetch-server.sh: unknown option: $1" >&2; exit 2 ;;
  esac
  shift
done
[ -n "$GAME_DIR" ] || GAME_DIR="${WEAVER_GAME_DIR:-$ROOT/work/game-$VERSION}"
[ -n "$SERVER_DIR" ] || SERVER_DIR="${WEAVER_SERVER_DIR:-$ROOT/work/server-$VERSION}"

VJSON="$GAME_DIR/version.json"
[ -f "$VJSON" ] || { echo "fetch-server.sh: missing $VJSON; run fetch-game.sh first" >&2; exit 1; }
read -r URL SHA1 < <(python3 -c 'import json,sys; d=json.load(open(sys.argv[1]))["downloads"]["server"]; print(d["url"], d["sha1"])' "$VJSON")

mkdir -p "$SERVER_DIR"
TARGET="$SERVER_DIR/server.jar"
if [ ! -f "$TARGET" ] || [ "$(sha1sum "$TARGET" | cut -d' ' -f1)" != "$SHA1" ]; then
  echo "SERVER FETCH url=$URL target=$TARGET"
  curl -sS -f -L --retry 3 -o "$TARGET.part" "$URL"
  mv -f "$TARGET.part" "$TARGET"
fi
GOT="$(sha1sum "$TARGET" | cut -d' ' -f1)"
[ "$GOT" = "$SHA1" ] || { echo "fetch-server.sh: server.jar sha1 mismatch: $GOT != $SHA1" >&2; exit 1; }

TMP="$(mktemp -d)"
trap 'rm -rf "$TMP"' EXIT
unzip -q -o "$TARGET" 'META-INF/versions/*' 'META-INF/libraries/*' -d "$TMP"
mkdir -p "$SERVER_DIR/versions/$VERSION"
cp -f "$TMP/META-INF/versions/$VERSION/server-$VERSION.jar" "$SERVER_DIR/versions/$VERSION/"
rm -rf "$SERVER_DIR/libraries"
cp -r "$TMP/META-INF/libraries" "$SERVER_DIR/libraries"

JAR="$SERVER_DIR/versions/$VERSION/server-$VERSION.jar"
echo "SERVER FETCH ok=true jar=$JAR libraries=$(find "$SERVER_DIR/libraries" -name '*.jar' | wc -l | tr -d ' ')"
[ -f "$SERVER_DIR/eula.txt" ] && grep -q '^eula=true' "$SERVER_DIR/eula.txt" \
  || echo "NOTE: put eula=true in $SERVER_DIR/eula.txt to accept the Minecraft EULA before starting the server"
