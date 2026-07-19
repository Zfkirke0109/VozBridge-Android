#!/usr/bin/env bash
set -euo pipefail

VERSION="9.5.0"
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
TOOLS="$ROOT/.tools"
ARCHIVE="$TOOLS/gradle-$VERSION-bin.zip"
GRADLE_HOME="$TOOLS/gradle-$VERSION"

mkdir -p "$TOOLS"
if [[ ! -x "$GRADLE_HOME/bin/gradle" ]]; then
  if [[ ! -f "$ARCHIVE" ]]; then
    echo "Downloading Gradle $VERSION from the official distribution service..."
    curl -fL "https://services.gradle.org/distributions/gradle-$VERSION-bin.zip" -o "$ARCHIVE"
  fi
  unzip -q -o "$ARCHIVE" -d "$TOOLS"
fi

cd "$ROOT"
exec "$GRADLE_HOME/bin/gradle" "${@:-tasks}"
