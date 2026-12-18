#!/usr/bin/env bash
# AnonClient Gradle bootstrap: downloads the pinned Gradle distribution on first use,
# verifies its SHA-256 checksum, then runs the build. No Gradle installation is needed.
set -euo pipefail

GRADLE_VERSION="9.2.1"
GRADLE_SHA256="72f44c9f8ebcb1af43838f45ee5c4aa9c5444898b3468ab3f4af7b6076c5bc3f"
GRADLE_USER_HOME="${GRADLE_USER_HOME:-$HOME/.gradle}"
CACHE_DIR="$GRADLE_USER_HOME/anonclient-bootstrap"
DIST_DIR="$CACHE_DIR/gradle-$GRADLE_VERSION"
ZIP_FILE="$CACHE_DIR/gradle-$GRADLE_VERSION-bin.zip"
URL="https://services.gradle.org/distributions/gradle-$GRADLE_VERSION-bin.zip"

if [[ ! -x "$DIST_DIR/bin/gradle" ]]; then
  mkdir -p "$CACHE_DIR"
  if [[ ! -f "$ZIP_FILE" ]]; then
    if command -v curl >/dev/null 2>&1; then
      curl --fail --location --retry 3 --output "$ZIP_FILE" "$URL"
    elif command -v wget >/dev/null 2>&1; then
      wget -O "$ZIP_FILE" "$URL"
    else
      echo "Error: install curl or wget to download Gradle $GRADLE_VERSION." >&2
      exit 1
    fi
  fi
  if command -v sha256sum >/dev/null 2>&1; then
    echo "$GRADLE_SHA256  $ZIP_FILE" | sha256sum --check --status || {
      rm -f "$ZIP_FILE"
      echo "Error: Gradle distribution checksum mismatch." >&2
      exit 1
    }
  elif command -v shasum >/dev/null 2>&1; then
    ACTUAL="$(shasum -a 256 "$ZIP_FILE" | awk '{print $1}')"
    [[ "$ACTUAL" == "$GRADLE_SHA256" ]] || {
      rm -f "$ZIP_FILE"
      echo "Error: Gradle distribution checksum mismatch." >&2
      exit 1
    }
  else
    echo "Error: install sha256sum or shasum to verify Gradle." >&2
    exit 1
  fi
  if ! command -v unzip >/dev/null 2>&1; then
    echo "Error: install unzip to extract Gradle." >&2
    exit 1
  fi
  unzip -q -o "$ZIP_FILE" -d "$CACHE_DIR"
fi

exec "$DIST_DIR/bin/gradle" "$@"
