#!/usr/bin/env bash
# Approval acknowledges actual owner consent for this specific delivery scope.
if [ "${PAT_TEST_APPROVED:-}" != 1 ]; then
  echo 'Actual Pat approval for this delivery scope is required; no tests run.' >&2
  exit 2
fi
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/../.." && pwd)"
OUT="$ROOT/verification/build/save-lifecycle"
mkdir -p "$OUT/classes" "$OUT/tmp"
SRC="$ROOT/apps/MarkdownDesk/src/com/example/markdowndesk"
javac --release 11 -sourcepath "$ROOT/apps/MarkdownDesk/src" -d "$OUT/classes" "$ROOT/verification/save_lifecycle/ExtractSaveMethods.java"
java -cp "$OUT/classes" ExtractSaveMethods "$SRC/MainActivity.java" "$ROOT/verification/save_lifecycle/MainActivity.template" "$OUT/MainActivity.java"
javac --release 11 -sourcepath "$ROOT/apps/MarkdownDesk/src" -d "$OUT/classes" "$ROOT/verification/ExtractStrictEncoding.java"
java -cp "$OUT/classes" ExtractStrictEncoding "$SRC/DocumentIO.java" "$OUT/MainActivity.java"
mapfile -t UI_STUBS < <(rg --files "$ROOT/verification/workspace_ui/stubs/android/"{view,widget,graphics,text} -g "*.java")
javac --release 11 -sourcepath "$ROOT/apps/MarkdownDesk/src" -d "$OUT/classes" "${UI_STUBS[@]}" "$ROOT/verification/workspace_ui/stubs/android/R.java" "$ROOT/verification/workspace_ui/stubs/android/os/Build.java" "$SRC/UiTheme.java" "$SRC/DocumentTab.java" "$SRC/EditorTools.java" "$SRC/ProtectionStore.java" "$SRC/HistoryStorage.java" "$SRC/SaveCoordinator.java" \
    "$OUT/MainActivity.java" "$ROOT/verification/save_lifecycle/SaveLifecycleCheck.java"
java -Djava.io.tmpdir="$OUT/tmp" -cp "$OUT/classes" com.example.markdowndesk.SaveLifecycleCheck "$@"
