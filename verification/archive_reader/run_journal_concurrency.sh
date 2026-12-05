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
"${JAVAC:-javac}" --release 11 -d "$OUT" \
  apps/MarkdownDesk/src/com/example/markdowndesk/archive/ArchiveJournal.java \
  apps/MarkdownDesk/src/com/example/markdowndesk/workspace/archive/ArchiveAnnotationSearch.java \
  verification/archive_reader/ArchiveJournalConcurrencyCheck.java \
  verification/archive_reader/ArchiveAnnotationSearchPagingTest.java
"${JAVA:-java}" -Xmx128m -cp "$OUT" \
  com.example.markdowndesk.archive.ArchiveJournalConcurrencyCheck
"${JAVA:-java}" -Xmx128m -cp "$OUT" \
  com.example.markdowndesk.workspace.archive.ArchiveAnnotationSearchPagingTest
