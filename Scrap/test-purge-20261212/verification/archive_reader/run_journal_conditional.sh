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
javac --release 11 -d "$OUT" \
  apps/MarkdownDesk/src/com/example/markdowndesk/archive/ArchiveJournal.java \
  verification/archive_reader/ArchiveJournalConditionalCheck.java
java -Xmx128m -cp "$OUT" com.example.markdowndesk.archive.ArchiveJournalConditionalCheck
