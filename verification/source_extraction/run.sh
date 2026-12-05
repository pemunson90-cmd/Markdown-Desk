#!/usr/bin/env bash
# Approval acknowledges actual owner consent for this specific delivery scope.
if [ "${PAT_TEST_APPROVED:-}" != 1 ]; then
  echo 'Actual Pat approval for this delivery scope is required; no tests run.' >&2
  exit 2
fi
set -euo pipefail
cd "$(dirname "$0")/../.."
out=verification/build/source-extraction
mkdir -p "$out"
"${JAVAC:-javac}" --release 11 -d "$out" verification/source_extraction/{ParsedJavaSource,ParsedJavaSourceCheck}.java
"${JAVA:-java}" -cp "$out" ParsedJavaSourceCheck "$out/Example.java"
