#!/usr/bin/env bash
# Launch check (2026-12-15, on Pat's yes): builds the unsigned APK, then opens
# MainActivity on the JVM with Robolectric (no device) and fails on a crash.
# Needs ANDROID_SDK_ROOT (as for build.sh), a JDK 17+ and Maven.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/../.." && pwd)"
APP="$ROOT/apps/MarkdownDesk"
bash "$ROOT/verification/compile_unsigned.sh"
CFG="$APP/build/launch-check-config/com/android/tools"
mkdir -p "$CFG"
cat > "$CFG/test_config.properties" <<PROPS
android_resource_apk=$APP/build/base.apk
android_merged_manifest=$APP/AndroidManifest.xml
android_merged_assets=$APP/assets
android_custom_package=com.example.markdowndesk
PROPS
# Robolectric's three Android library parts come as .aar files; take their classes.jar, digest-checked.
DEPS="$APP/build/launch-check-deps"
mkdir -p "$DEPS"
while read -r name path digest; do
  if [[ ! -f "$DEPS/$name.jar" ]]; then
    curl --fail --location --silent --show-error "https://dl.google.com/dl/android/maven2/$path" -o "$DEPS/$name.aar"
    echo "$digest  $DEPS/$name.aar" | sha256sum --check --status
    unzip -q -p "$DEPS/$name.aar" classes.jar > "$DEPS/$name.jar"
  fi
done <<DEPLIST
monitor androidx/test/monitor/1.8.0/monitor-1.8.0.aar 56cb7496a06d9f2dca7d3ff76c50a8a30bd18e00a24a3b267d5a31437b278e67
espresso-idling-resource androidx/test/espresso/espresso-idling-resource/3.7.0/espresso-idling-resource-3.7.0.aar 5ff62326b49c308c1d060466ae3cf4aa0e3deaf9295f077a6886048dda3e9b14
tracing androidx/tracing/tracing/1.1.0/tracing-1.1.0.aar 5b78e2c618fc10b3d14decc01df76158f15954ad746aacf0607766721da081f6
DEPLIST
cd "$ROOT/verification/launch_check"
mvn -q -B test "$@"
echo "Launch check passed: Markdown Desk opened without crashing."
