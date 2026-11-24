#!/usr/bin/env bash
# Prints the JDK home directories that can build and run Weaver, best first.
# Linux and macOS twin of tools/jdk.ps1.
#
#   JDK="$(bash tools/jdk.sh | head -n 1)"
#
# Order: WEAVER_JDK, JAVA_HOME, then JDKs in the usual places (Gradle's
# auto-provisioned ~/.gradle/jdks, IntelliJ's ~/.jdks, /usr/lib/jvm,
# /Library/Java/JavaVirtualMachines). Only directories with bin/javac whose
# `release` file reports the required major version are printed.
set -u

MAJOR="${1:-26}"

major_of() {
  local release="$1/release"
  [ -f "$release" ] || return 1
  sed -n 's/^JAVA_VERSION="\{0,1\}\([0-9][0-9]*\).*/\1/p' "$release" | head -n 1
}

candidates=()
[ -n "${WEAVER_JDK:-}" ] && candidates+=("$WEAVER_JDK")
[ -n "${JAVA_HOME:-}" ] && candidates+=("$JAVA_HOME")
for dir in "$HOME/.gradle/jdks" "$HOME/.jdks" /usr/lib/jvm /Library/Java/JavaVirtualMachines; do
  [ -d "$dir" ] || continue
  for jdk in "$dir"/*; do
    [ -d "$jdk" ] || continue
    candidates+=("$jdk")
    [ -d "$jdk/Contents/Home" ] && candidates+=("$jdk/Contents/Home")
  done
done

seen=""
for jdk in "${candidates[@]}"; do
  [ -x "$jdk/bin/javac" ] || continue
  case ":$seen:" in *":$jdk:"*) continue ;; esac
  seen="$seen:$jdk"
  [ "$(major_of "$jdk")" = "$MAJOR" ] && printf '%s\n' "$jdk"
done
exit 0
