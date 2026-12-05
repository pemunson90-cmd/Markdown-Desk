#!/usr/bin/env bash
# Approval acknowledges actual owner consent for this specific delivery scope.
if [ "${PAT_TEST_APPROVED:-}" != 1 ]; then
  echo 'Actual Pat approval for this delivery scope is required; no tests run.' >&2
  exit 2
fi
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/../.." && pwd)"
OUT="$ROOT/verification/build/document-io"
mkdir -p "$OUT/classes" "$OUT/tmp"
mapfile -t STUBS < <(find "$ROOT/verification/document_io/stubs" -name '*.java' | sort)
javac --release 11 -d "$OUT/classes" "${STUBS[@]}" \
  "$ROOT/apps/MarkdownDesk/src/com/example/markdowndesk/DocumentIO.java" \
  "$ROOT/verification/document_io/DocumentIOCheck.java"
java -Djava.io.tmpdir="$OUT/tmp" -cp "$OUT/classes" com.example.markdowndesk.DocumentIOCheck "$@"
