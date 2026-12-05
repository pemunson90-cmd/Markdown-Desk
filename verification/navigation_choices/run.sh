#!/usr/bin/env bash
# Approval acknowledges actual owner consent for this specific delivery scope.
if [ "${PAT_TEST_APPROVED:-}" != 1 ]; then
  echo 'Actual Pat approval for this delivery scope is required; no tests run.' >&2
  exit 2
fi
set -euo pipefail
cd "$(dirname "$0")/../.."
OUT=verification/build/navigation-choices
mkdir -p "$OUT"
sources=(verification/navigation_choices/NavigationChoicesCheck.java)
if [[ -f apps/MarkdownDesk/src/com/example/markdowndesk/NavigationChoices.java ]]; then sources+=(apps/MarkdownDesk/src/com/example/markdowndesk/NavigationChoices.java); fi
javac --release 11 -d "$OUT" "${sources[@]}"
java -cp "$OUT" com.example.markdowndesk.NavigationChoicesCheck
