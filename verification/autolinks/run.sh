#!/usr/bin/env bash
# Approval acknowledges actual owner consent for this specific delivery scope.
if [ "${PAT_TEST_APPROVED:-}" != 1 ]; then
  echo 'Actual Pat approval for this delivery scope is required; no tests run.' >&2
  exit 2
fi
# Operator-owned Reading-mode autolink acceptance (written before implementation).
set -euo pipefail
cd "$(dirname "$0")/../.."
out=verification/build/autolinks
mkdir -p "$out"
javac --release 11 -d "$out" \
  verification/stubs/android/graphics/drawable/GradientDrawable.java \
  apps/MarkdownDesk/src/com/example/markdowndesk/UiTheme.java \
  apps/MarkdownDesk/src/com/example/markdowndesk/ReaderTypography.java \
  apps/MarkdownDesk/src/com/example/markdowndesk/workspace/WorkspaceDeepLinks.java apps/MarkdownDesk/src/com/example/markdowndesk/MarkdownRenderer.java \
  verification/autolinks/AutolinkGolden.java
java -cp "$out" com.example.markdowndesk.AutolinkGolden "$@"
