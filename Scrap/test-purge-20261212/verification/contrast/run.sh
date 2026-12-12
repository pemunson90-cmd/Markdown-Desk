#!/usr/bin/env bash
# Approval acknowledges actual owner consent for this specific delivery scope.
if [ "${PAT_TEST_APPROVED:-}" != 1 ]; then
  echo 'Actual Pat approval for this delivery scope is required; no tests run.' >&2
  exit 2
fi
set -euo pipefail
cd "$(dirname "$0")/../.."
OUT=verification/build/contrast
mkdir -p "$OUT"
javac --release 11 -d "$OUT" verification/stubs/android/graphics/drawable/GradientDrawable.java apps/MarkdownDesk/src/com/example/markdowndesk/UiTheme.java verification/contrast/PaletteContrastAudit.java verification/contrast/ReadableForegroundCheck.java verification/contrast/SplashHintContrastCheck.java
java -cp "$OUT" com.example.markdowndesk.ReadableForegroundCheck
java -cp "$OUT" com.example.markdowndesk.SplashHintContrastCheck
java -cp "$OUT" com.example.markdowndesk.PaletteContrastAudit "$@"
bash verification/contrast/run_style.sh
