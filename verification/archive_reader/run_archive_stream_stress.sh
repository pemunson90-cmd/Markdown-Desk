#!/usr/bin/env bash
# Approval acknowledges actual owner consent for this specific delivery scope.
if [ "${PAT_TEST_APPROVED:-}" != 1 ]; then
  echo 'Actual Pat approval for this delivery scope is required; no tests run.' >&2
  exit 2
fi
# Manual pre-release host stress only: exercise the real parser without creating a 700MB archive.
set -euo pipefail
cd -- "$(dirname -- "$0")/../.."
OUT="$(mktemp -d)"
trap 'rm -rf -- "$OUT"' EXIT
"${JAVAC:-javac}" --release 11 -encoding UTF-8 -d "$OUT" \
  apps/MarkdownDesk/src/com/example/markdowndesk/archive/ArchiveStreamParser.java \
  verification/archive_reader/ArchiveStreamStressCheck.java
"${JAVA:-java}" -Xmx96m -cp "$OUT" com.example.markdowndesk.archive.ArchiveStreamStressCheck
