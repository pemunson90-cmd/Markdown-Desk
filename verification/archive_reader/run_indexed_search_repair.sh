#!/usr/bin/env bash
# Approval acknowledges actual owner consent for this specific delivery scope.
if [ "${PAT_TEST_APPROVED:-}" != 1 ]; then
  echo 'Actual Pat approval for this delivery scope is required; no tests run.' >&2
  exit 2
fi
set -euo pipefail
cd -- "$(dirname -- "$0")/../.."
archive=apps/MarkdownDesk/src/com/example/markdowndesk/workspace/archive
fixture=verification/archive_reader
tmp="$(mktemp -d)"
trap 'rm -rf -- "$tmp"' EXIT
python3 "$fixture/test_indexed_search_repair.py"
javac --release 11 -encoding UTF-8 -d "$tmp" \
  "$archive/ArchiveUnicode61Tables.java" "$archive/ArchiveUnicode61Phrase.java" \
  "$archive/ArchiveSearchOffsets.java" "$fixture/ArchiveUnicode61PhraseCheck.java"
java -cp "$tmp" ArchiveUnicode61PhraseCheck
app=apps/MarkdownDesk/src/com/example/markdowndesk
javac --release 11 -encoding UTF-8 -d "$tmp" \
  "$app/archive/ArchiveStreamParser.java" "$app/JsonUtf8Bom.java" "$app/JsonTokenReader.java" \
  "$app/JsonDocumentIndexer.java" "$app/ArchiveSourceAliases.java" "$fixture/ArchiveSourceAliasesCheck.java"
java -cp "$tmp" com.example.markdowndesk.ArchiveSourceAliasesCheck
