#!/usr/bin/env bash
# Approval acknowledges actual owner consent for this specific delivery scope.
if [ "${PAT_TEST_APPROVED:-}" != 1 ]; then
  echo 'Actual Pat approval for this delivery scope is required; no tests run.' >&2
  exit 2
fi
set -euo pipefail
cd "$(dirname "$0")/../.."
out=verification/build/unified-search-ui
mkdir -p "$out"
javac --release 11 -d "$out" verification/source_extraction/ParsedJavaSource.java verification/unified_search_ui/ExtractUnifiedSearch.java
java -cp "$out" ExtractUnifiedSearch apps/MarkdownDesk/src/com/example/markdowndesk/UnifiedSearchActivity.java verification/unified_search_ui/UnifiedSearchActivity.template "$out/UnifiedSearchActivity.java"
javac --release 11 -encoding UTF-8 -d "$out" "$out/UnifiedSearchActivity.java"
java -cp "$out" com.example.markdowndesk.UnifiedSearchActivity
