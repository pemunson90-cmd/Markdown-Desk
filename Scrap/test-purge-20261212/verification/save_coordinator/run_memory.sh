#!/usr/bin/env bash
# Approval acknowledges actual owner consent for this specific delivery scope.
if [ "${PAT_TEST_APPROVED:-}" != 1 ]; then
  echo 'Actual Pat approval for this delivery scope is required; no tests run.' >&2
  exit 2
fi
# Host heap regression only: does not prescribe Android heap/latency budgets.
set -euo pipefail
cd "$(dirname "$0")/../.."
out="$PWD/verification/build/save-coordinator"
mkdir -p "$out" "$out/tmp"
javac --release 11 -sourcepath apps/MarkdownDesk/src -d "$out" apps/MarkdownDesk/src/com/example/markdowndesk/ProtectionStore.java apps/MarkdownDesk/src/com/example/markdowndesk/HistoryStorage.java apps/MarkdownDesk/src/com/example/markdowndesk/SaveCoordinator.java apps/MarkdownDesk/src/com/example/markdowndesk/EditorTools.java verification/save_coordinator/ProtectionMemoryProbe.java
java -Djava.io.tmpdir="$out/tmp" -Xmx128m -cp "$out" com.example.markdowndesk.ProtectionMemoryProbe 32
