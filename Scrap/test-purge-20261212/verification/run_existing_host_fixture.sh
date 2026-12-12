#!/usr/bin/env bash
# Existing host fixtures, extracted from the retired aggregate. No new tests.
set -euo pipefail
if [ "${PAT_TEST_APPROVED:-}" != 1 ]; then
  echo 'Actual Pat approval for this delivery scope is required; no tests run.' >&2
  exit 2
fi
cd "$(dirname "$0")/.."
fixture="${1:-}"
case "$fixture" in renderer|behavior|splash) ;; *) echo 'Choose renderer, behavior or splash from the approved scope.' >&2; exit 2 ;; esac
OUT="$PWD/verification/build/selected-inline/$fixture"
mkdir -p "$OUT/tmp"
case "$fixture" in
  renderer)
    javac --release 11 -d "$OUT" verification/stubs/android/graphics/drawable/GradientDrawable.java apps/MarkdownDesk/src/com/example/markdowndesk/UiTheme.java apps/MarkdownDesk/src/com/example/markdowndesk/ReaderTypography.java apps/MarkdownDesk/src/com/example/markdowndesk/workspace/WorkspaceDeepLinks.java apps/MarkdownDesk/src/com/example/markdowndesk/MarkdownRenderer.java verification/RendererCheck.java
    java -cp "$OUT" com.example.markdowndesk.RendererCheck "$OUT/rendered"
    ;;
  behavior)
    javac --release 11 -d "$OUT" apps/MarkdownDesk/src/com/example/markdowndesk/SearchEngine.java apps/MarkdownDesk/src/com/example/markdowndesk/EditorTools.java apps/MarkdownDesk/src/com/example/markdowndesk/AtomicCommit.java verification/BaselineBehaviorCheck.java
    java -Djava.io.tmpdir="$OUT/tmp" -cp "$OUT" com.example.markdowndesk.BaselineBehaviorCheck
    ;;
  splash)
    JSON_JAR="$PWD/verification/build/deps/android-json-0.0.20131108.vaadin1.jar"
    test -f "$JSON_JAR" || { echo 'Prepare the pinned host JSON dependency before this approved fixture.' >&2; exit 1; }
    echo "dfb7bae2f404cfe0b72b4d23944698cb716b7665171812a0a4d0f5926c0fac79  $JSON_JAR" | sha256sum --check --status
    mapfile -t STUBS < <(find apps/MarkdownDesk/test/stub -name '*.java' | sort)
    javac --release 11 -cp "$JSON_JAR" -d "$OUT" "${STUBS[@]}" apps/MarkdownDesk/src/com/example/markdowndesk/SplashStore.java apps/MarkdownDesk/test/SplashStoreTest.java
    java -Djava.io.tmpdir="$OUT/tmp" -cp "$OUT:$JSON_JAR" SplashStoreTest
    ;;
esac
