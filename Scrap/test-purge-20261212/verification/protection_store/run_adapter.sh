#!/usr/bin/env bash
# Approval acknowledges actual owner consent for this specific delivery scope.
if [ "${PAT_TEST_APPROVED:-}" != 1 ]; then
  echo 'Actual Pat approval for this delivery scope is required; no tests run.' >&2
  exit 2
fi
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/../.." && pwd)"
OUT="$ROOT/verification/build/protection-store"
mkdir -p "$OUT/adapter" "$OUT/tmp"
mapfile -t STUBS < <(find "$ROOT/verification/protection_store/stubs" -name '*.java' | sort)
javac --release 11 -sourcepath "$ROOT/apps/MarkdownDesk/src" -d "$OUT/adapter" "${STUBS[@]}" \
 "$ROOT/apps/MarkdownDesk/src/com/example/markdowndesk/ProtectionStore.java" "$ROOT/apps/MarkdownDesk/src/com/example/markdowndesk/HistoryStorage.java" \
 "$ROOT/apps/MarkdownDesk/src/com/example/markdowndesk/AndroidDurability.java" \
 "$ROOT/verification/protection_store/AndroidDurabilityCheck.java"
java -Djava.io.tmpdir="$OUT/tmp" -cp "$OUT/adapter" com.example.markdowndesk.AndroidDurabilityCheck
