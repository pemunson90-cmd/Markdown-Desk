#!/usr/bin/env bash
# Approval acknowledges actual owner consent for this specific delivery scope.
if [ "${PAT_TEST_APPROVED:-}" != 1 ]; then
  echo 'Actual Pat approval for this delivery scope is required; no tests run.' >&2
  exit 2
fi
set -euo pipefail
cd "$(dirname "$0")/../.."
out=verification/build/preview-behavior
mkdir -p "$out"
javac --release 11 -d "$out" verification/source_extraction/ParsedJavaSource.java verification/preview_behavior/ExtractPreview.java
java -cp "$out" ExtractPreview apps/MarkdownDesk/src/com/example/markdowndesk/MainActivity.java \
  verification/preview_behavior/PreviewHarness.template "$out/PreviewHarness.java"
javac --release 11 -d "$out" verification/stubs/android/graphics/drawable/GradientDrawable.java \
  apps/MarkdownDesk/src/com/example/markdowndesk/{UiTheme,ReaderTypography,MarkdownRenderer,LatestPreview}.java \
  apps/MarkdownDesk/src/com/example/markdowndesk/workspace/WorkspaceDeepLinks.java \
  "$out/PreviewHarness.java" verification/preview_behavior/PreviewBehavior.java
java -Xmx128m -cp "$out" com.example.markdowndesk.PreviewBehavior
