#!/usr/bin/env bash
# Approval acknowledges actual owner consent for this specific delivery scope.
if [ "${PAT_TEST_APPROVED:-}" != 1 ]; then
  echo 'Actual Pat approval for this delivery scope is required; no tests run.' >&2
  exit 2
fi
set -euo pipefail
cd "$(dirname "$0")/../.."
out="$PWD/verification/build/statistics"
mkdir -p "$out/classes"
"${JAVAC:-javac}" --release 11 -d "$out/classes" \
  apps/MarkdownDesk/src/com/example/markdowndesk/EditorTools.java \
  apps/MarkdownDesk/src/com/example/markdowndesk/LatestStatistics.java \
  verification/statistics/StatisticsBehavior.java \
  verification/statistics/StatisticsDeliveryCheck.java
"${JAVA:-java}" -Xmx128m -cp "$out/classes" com.example.markdowndesk.StatisticsDeliveryCheck
"${JAVA:-java}" -cp "$out/classes" com.example.markdowndesk.StatisticsBehavior
