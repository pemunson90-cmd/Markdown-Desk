#!/usr/bin/env bash
# Approval acknowledges actual owner consent for this specific delivery scope.
if [ "${PAT_TEST_APPROVED:-}" != 1 ]; then
  echo 'Actual Pat approval for this delivery scope is required; no tests run.' >&2
  exit 2
fi
set -euo pipefail
ROOT=$(cd "$(dirname "$0")/../.." && pwd)
python3 - "$ROOT" <<'PY'
import pathlib, subprocess, sys, tempfile
root=pathlib.Path(sys.argv[1])
with tempfile.TemporaryDirectory() as output:
    subprocess.run(['javac','--release','11','-sourcepath',str(root/'apps/MarkdownDesk/src'),'-d',output,str(root/'verification/local_protection_status/LocalProtectionStatusCheck.java'),str(root/'verification/local_protection_policy/LocalProtectionPolicyCheck.java')],check=True)
    subprocess.run(['java','-Xmx128m','-cp',output,'com.example.markdowndesk.LocalProtectionPolicyCheck'],check=True)
PY
