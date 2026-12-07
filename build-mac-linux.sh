#!/usr/bin/env bash
set -e
cd "$(dirname "$0")"

echo "Building MotionKit Connect (Android APK)..."

# Locate Android SDK if not already set
if [ -z "$ANDROID_HOME" ] && [ -z "$ANDROID_SDK_ROOT" ]; then
  for d in "$HOME/Library/Android/sdk" "$HOME/Android/Sdk" "$HOME/android-tools"; do
    if [ -d "$d" ]; then export ANDROID_HOME="$d"; break; fi
  done
fi
if [ -n "$ANDROID_HOME" ]; then
  echo "Using Android SDK: $ANDROID_HOME"
  echo "sdk.dir=$ANDROID_HOME" > local.properties
fi

chmod +x ./gradlew
./gradlew assembleRelease --no-daemon

OUT="app/build/outputs/apk/release"
if [ -f "$OUT/app-release.apk" ]; then
  cp -f "$OUT/app-release.apk" "MotionKit-Connect.apk"
  echo "APK ready: $(pwd)/MotionKit-Connect.apk"
else
  echo "APK folder: $(pwd)/$OUT"
fi
