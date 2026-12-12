#!/usr/bin/env bash
# Approval acknowledges actual owner consent for this specific delivery scope.
if [ "${PAT_TEST_APPROVED:-}" != 1 ]; then
  echo 'Actual Pat approval for this delivery scope is required; no tests run.' >&2
  exit 2
fi
set -euo pipefail
cd "$(dirname "$0")/../.."
out="$PWD/verification/build/protection-restart"
mkdir -p "$out"
javac --release 11 -sourcepath apps/MarkdownDesk/src -d "$out" apps/MarkdownDesk/src/com/example/markdowndesk/ProtectionStore.java apps/MarkdownDesk/src/com/example/markdowndesk/HistoryStorage.java apps/MarkdownDesk/src/com/example/markdowndesk/SaveCoordinator.java apps/MarkdownDesk/src/com/example/markdowndesk/EditorTools.java verification/protection_restart/RestartProbe.java
python3 verification/protection_restart/run.py "$out" "$@"
