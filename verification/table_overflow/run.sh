#!/usr/bin/env bash
# Approval acknowledges actual owner consent for this specific delivery scope.
if [ "${PAT_TEST_APPROVED:-}" != 1 ]; then
  echo 'Actual Pat approval for this delivery scope is required; no tests run.' >&2
  exit 2
fi
set -euo pipefail
cd "$(dirname "$0")/../.."
out=verification/build/table-overflow
mkdir -p "$out"
javac --release 11 -encoding UTF-8 -d "$out" verification/stubs/android/graphics/drawable/GradientDrawable.java apps/MarkdownDesk/src/com/example/markdowndesk/{UiTheme,ReaderTypography,MarkdownRenderer}.java apps/MarkdownDesk/src/com/example/markdowndesk/workspace/WorkspaceDeepLinks.java verification/table_overflow/EmitTableFixture.java
java -cp "$out" com.example.markdowndesk.EmitTableFixture "$out/tables.html"
"${NODE:-node}" verification/table_overflow/check.cjs "$out/tables.html"
