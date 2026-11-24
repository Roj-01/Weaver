#!/usr/bin/env bash
# Downloads the NeoForge server installer the benchmark compares against, checks
# it against the SHA-1 NeoForge publishes next to it, and installs the server
# (libraries and launch arguments only) into work/neoforge-<version>. It does not
# start the server and does not accept the Minecraft EULA.
#
#   bash examples/bench/fetch-neoforge.sh [--version 26.3.0.113] [--dir DIR]
set -euo pipefail

HERE="$(cd -- "$(dirname -- "$0")" && pwd)"
REPO="$(cd -- "$HERE/../.." && pwd)"
VERSION="26.3.0.113"
DIR=""
while [ $# -gt 0 ]; do
  case "$1" in
    --version) VERSION="$2"; shift ;;
    --dir) DIR="$2"; shift ;;
    -h|--help) sed -n '2,8p' "$0"; exit 0 ;;
    *) echo "fetch-neoforge.sh: unknown option $1" >&2; exit 2 ;;
  esac
  shift
done
MC="${VERSION%.*}"; MC="${MC%.*}"
[ -n "$DIR" ] || DIR="$REPO/work/neoforge-$MC"
BASE="https://maven.neoforged.net/releases/net/neoforged/neoforge/$VERSION"
JAR="neoforge-$VERSION-installer.jar"
DOWNLOAD="$(mktemp -d)"
trap 'rm -rf "$DOWNLOAD"' EXIT

curl -fsSL -o "$DOWNLOAD/$JAR" "$BASE/$JAR"
expected="$(curl -fsSL "$BASE/$JAR.sha1" | tr -d ' \r\n')"
actual="$(sha1sum "$DOWNLOAD/$JAR" 2>/dev/null | cut -d' ' -f1 || shasum -a 1 "$DOWNLOAD/$JAR" | cut -d' ' -f1)"
[ "$expected" = "$actual" ] || { echo "NEOFORGE FETCH ok=false reason=sha1 expected=$expected actual=$actual" >&2; exit 1; }

JDK="$(bash "$REPO/tools/jdk.sh" 26 | head -n 1)"
mkdir -p "$DIR"
( cd "$DOWNLOAD" && "$JDK/bin/java" -jar "$JAR" --install-server "$DIR" > "$DOWNLOAD/install.log" 2>&1 ) \
  || { tail -n 20 "$DOWNLOAD/install.log"; echo "NEOFORGE FETCH ok=false reason=installer"; exit 1; }
echo "NEOFORGE FETCH ok=true version=$VERSION sha1=$actual dir=$DIR"
