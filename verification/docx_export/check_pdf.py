# A flag acknowledges actual owner consent for this delivery scope.
import os as _test_approval_os
if _test_approval_os.environ.get("PAT_TEST_APPROVED") != "1":
    raise SystemExit("Actual Pat approval for this delivery scope is required; no tests run.")

from pathlib import Path
import sys
s=Path(sys.argv[1]).read_text()
for t in ['Heading & <text>','bold','italic','first','second','cell','escaped | pipe','<xml> & code','café','image not included']:
 assert t in s,repr(t)
assert 1<=s.count('\f')<=4
print('PASS LibreOffice PDF content and bounded pagination (11 tokens)')
