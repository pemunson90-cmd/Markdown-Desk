#!/usr/bin/env bash
# Approval acknowledges actual owner consent for this specific delivery scope.
if [ "${PAT_TEST_APPROVED:-}" != 1 ]; then
  echo 'Actual Pat approval for this delivery scope is required; no tests run.' >&2
  exit 2
fi
set -euo pipefail
cd "$(dirname "$0")/../.."
out=verification/build/editor-search
mkdir -p "$out"
javac --release 11 -d "$out" verification/source_extraction/ParsedJavaSource.java verification/editor_search/ExtractEditorSearch.java
java -cp "$out" ExtractEditorSearch apps/MarkdownDesk/src/com/example/markdowndesk/MainActivity.java verification/editor_search/MainActivity.template "$out/MainActivity.java"
javac --release 11 -d "$out" apps/MarkdownDesk/src/com/example/markdowndesk/{SearchEngine,EditorSearch}.java "$out/MainActivity.java" verification/editor_search/EditorSearchCheck.java
java -Xmx96m -cp "$out" com.example.markdowndesk.EditorSearchCheck
java -Xmx96m -cp "$out" com.example.markdowndesk.MainActivity
