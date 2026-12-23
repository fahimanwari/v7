#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
ANDROID_DIR="$ROOT_DIR/android"
GRADLE_VERSION="8.9"
GRADLE_SHA256="d725d707bfabd4dfdc958c624003b3c80accc03f7037b5122c4b1d0ef15cecab"
GRADLE_CACHE_ROOT="${GRADLE_USER_HOME:-$HOME/.gradle}/fahim-bootstrap"
GRADLE_HOME="$GRADLE_CACHE_ROOT/gradle-$GRADLE_VERSION"
GRADLE_ZIP="$GRADLE_CACHE_ROOT/gradle-$GRADLE_VERSION-bin.zip"

if ! command -v java >/dev/null 2>&1; then
  echo "ERROR: Java is required. Use JDK 17." >&2
  exit 1
fi
JAVA_MAJOR="$(java -version 2>&1 | awk -F '[\".]' '/version/ {print $2; exit}')"
if [[ -z "$JAVA_MAJOR" || "$JAVA_MAJOR" -lt 17 ]]; then
  echo "ERROR: JDK 17 or newer is required; detected: ${JAVA_MAJOR:-unknown}" >&2
  exit 1
fi

SDK_PATH="${ANDROID_SDK_ROOT:-${ANDROID_HOME:-}}"
if [[ -z "$SDK_PATH" || ! -d "$SDK_PATH" ]]; then
  echo "ERROR: Android SDK not found. Set ANDROID_SDK_ROOT to the SDK directory." >&2
  exit 1
fi

mkdir -p "$GRADLE_CACHE_ROOT"
if [[ ! -x "$GRADLE_HOME/bin/gradle" ]]; then
  if [[ ! -f "$GRADLE_ZIP" ]]; then
    echo "Downloading official Gradle $GRADLE_VERSION distribution..."
    curl -fL --retry 3 "https://services.gradle.org/distributions/gradle-$GRADLE_VERSION-bin.zip" -o "$GRADLE_ZIP"
  fi
  if command -v sha256sum >/dev/null 2>&1; then
    echo "$GRADLE_SHA256  $GRADLE_ZIP" | sha256sum -c -
  else
    echo "$GRADLE_SHA256  $GRADLE_ZIP" | shasum -a 256 -c -
  fi
  unzip -q -o "$GRADLE_ZIP" -d "$GRADLE_CACHE_ROOT"
fi

if [[ ! -x "$GRADLE_HOME/bin/gradle" ]]; then
  echo "ERROR: Gradle installation failed." >&2
  exit 1
fi

# Codemagic provides ANDROID_SDK_ROOT. This file is local and intentionally git-ignored.
printf 'sdk.dir=%s\n' "$SDK_PATH" > "$ANDROID_DIR/local.properties"

echo "Using Java:"
java -version
echo "Using Gradle:"
"$GRADLE_HOME/bin/gradle" --version

"$GRADLE_HOME/bin/gradle" -p "$ANDROID_DIR" --no-daemon --stacktrace \
  :app:testDebugUnitTest \
  :app:assembleDebug

echo "APK output:"
find "$ANDROID_DIR/app/build/outputs/apk" -type f -name '*.apk' -print
