# Delivery-specific verification

Production, fixes, content, commits, merges and checkpoints require no tests. Pat must approve actual test execution and its smallest useful scope before a requested deliverable. Reuse valid evidence. A flag records consent already given; it does not grant it.

The optional planner `python3 verification/select_checks.py --base <relevant-source>` only suggests candidates. Unknown paths never trigger a full-suite fallback. Suggestions about compilation are not production obligations.

After actual approval, pass the exact approved IDs:

```bash
PAT_TEST_APPROVED=1 python3 verification/select_checks.py --run --checks 'workspace_search::run.sh'
```

The host/current-phone/safety wrappers accept the same explicit ID list. Empty lists, unknown IDs and archived checks are rejected before execution. Manual workflows pass the approved ID list as data and propagate the approval acknowledgement to selected runners. Direct shell, Python, Java and JavaScript test entrypoints also require approval. Builds, source inspection, source export, checkpointing and signing utilities remain independently available.

See [the December 4 static inventory audit](maintenance/TEST_INVENTORY_20261204.md) for retained checks, archived files, reasons and restoration boundaries. `Scrap/testing-20261204` is outside active discovery and catalog selection. Restore only a specifically relevant archived check for an approved scope, review its expectations and dependencies first, then update the catalog. Do not run archived aggregate recipes as a substitute for selecting checks.

The checks establish their named behavior only. Host fixtures cannot establish actual Fold, WebView, provider or device behavior. Stop when the approved question is resolved; no automatic broader retry or permanent regression-test mandate.
