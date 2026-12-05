#!/usr/bin/env bash
# Approval acknowledges actual owner consent for this specific delivery scope.
if [ "${PAT_TEST_APPROVED:-}" != 1 ]; then
  echo 'Actual Pat approval for this delivery scope is required; no tests run.' >&2
  exit 2
fi
# Run only the check IDs approved for the intended deliverable. No default suite.
set -euo pipefail
cd "$(dirname "$0")/.."
exec python3 verification/select_checks.py --run --checks "$@"
