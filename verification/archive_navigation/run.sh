#!/usr/bin/env bash
# Approval acknowledges actual owner consent for this specific delivery scope.
if [ "${PAT_TEST_APPROVED:-}" != 1 ]; then
  echo 'Actual Pat approval for this delivery scope is required; no tests run.' >&2
  exit 2
fi
set -euo pipefail
cd "$(dirname "$0")/../.."
OUT="$(mktemp -d)"
trap 'rm -rf -- "$OUT"' EXIT
javac --release 11 -d "$OUT" verification/source_extraction/ParsedJavaSource.java verification/archive_navigation/ExtractNavigation.java
java -cp "$OUT" ExtractNavigation apps/MarkdownDesk/src/com/example/markdowndesk/ArchiveWorkspaceActivity.java verification/archive_navigation/NavigationHarness.java.template "$OUT/NavigationHarness.java"
javac --release 11 -d "$OUT" "$OUT/NavigationHarness.java" apps/MarkdownDesk/src/com/example/markdowndesk/workspace/WorkspaceDeepLinks.java \
    apps/MarkdownDesk/src/com/example/markdowndesk/workspace/archive/ArchiveSearchPassage.java
java -cp "$OUT" NavigationHarness
