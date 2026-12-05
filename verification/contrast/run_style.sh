#!/usr/bin/env bash
# Approval acknowledges actual owner consent for this specific delivery scope.
if [ "${PAT_TEST_APPROVED:-}" != 1 ]; then
  echo 'Actual Pat approval for this delivery scope is required; no tests run.' >&2
  exit 2
fi
set -euo pipefail
cd "$(dirname "$0")/../.."
OUT=verification/build/style-contrast
mkdir -p "$OUT"
javac --release 11 -d "$OUT" verification/contrast/ExtractStyle.java
java -cp "$OUT" ExtractStyle apps/MarkdownDesk/src/com/example/markdowndesk/MainActivity.java "$OUT/StyleHarness.java"
javac --release 11 -d "$OUT" verification/contrast/stubs/android/graphics/drawable/GradientDrawable.java apps/MarkdownDesk/src/com/example/markdowndesk/UiTheme.java verification/contrast/PaletteContrastAudit.java "$OUT/StyleHarness.java" verification/contrast/StyleContrastCheck.java
java -cp "$OUT" com.example.markdowndesk.StyleContrastCheck
