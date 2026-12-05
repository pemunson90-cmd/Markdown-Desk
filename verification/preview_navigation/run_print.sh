#!/usr/bin/env bash
# Approval acknowledges actual owner consent for this specific delivery scope.
if [ "${PAT_TEST_APPROVED:-}" != 1 ]; then
  echo 'Actual Pat approval for this delivery scope is required; no tests run.' >&2
  exit 2
fi
set -euo pipefail
cd "$(dirname "$0")/../.."
out=verification/build/preview-print
mkdir -p "$out"
javac -d "$out" verification/preview_navigation/ExtractPrint.java
java -cp "$out" ExtractPrint apps/MarkdownDesk/src/com/example/markdowndesk/MainActivity.java verification/preview_navigation/PrintActivity.template "$out/MainActivity.java" apps/MarkdownDesk/src/com/example/markdowndesk/DocumentIO.java "$out/DocumentIO.java"
mapfile -t stubs < <(find verification/preview_navigation/print_stubs -type f -name '*.java' -print)
(( ${#stubs[@]} )) || { echo 'Printing Android boundary stubs are missing' >&2; exit 1; }
javac --release 11 -d "$out" "${stubs[@]}" verification/stubs/android/graphics/drawable/GradientDrawable.java apps/MarkdownDesk/src/com/example/markdowndesk/workspace/WorkspaceDeepLinks.java apps/MarkdownDesk/src/com/example/markdowndesk/{UiTheme,ReaderTypography,MarkdownRenderer,DocumentPrintLayout,DocumentPrint}.java "$out/MainActivity.java" "$out/DocumentIO.java" verification/preview_navigation/PrintCheck.java
java -Xmx128m -cp "$out" com.example.markdowndesk.PrintCheck
# Separate JVM: exact production helper, explicitly controlled blocking/failing renderer only.
blocked="$out/blocked"
mkdir -p "$blocked"
javac --release 11 -d "$blocked" "${stubs[@]}" verification/stubs/android/graphics/drawable/GradientDrawable.java apps/MarkdownDesk/src/com/example/markdowndesk/{UiTheme,ReaderTypography,DocumentPrintLayout,DocumentPrint}.java "$out/MainActivity.java" "$out/DocumentIO.java" verification/preview_navigation/{BlockingMarkdownRenderer,PrintRenderCheck}.java
java -Xmx128m -cp "$blocked" com.example.markdowndesk.PrintRenderCheck
