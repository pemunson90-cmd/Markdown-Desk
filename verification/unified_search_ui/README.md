# Unified Search applied state and paging

Run `bash verification/unified_search_ui/run.sh` with JDK17+. Actual AST-extracted Activity methods run with modeled widgets, index providers and separate worker/UI queues. Cases exercise pending versus applied query, stable folder URI identity, incrementing totals, independent source exhaustion, same-offset retry after message/note failures, incomplete-status recovery, Stop and rejection of late page publication. This is host callback behavior, not Android UI/provider acceptance.

Results retain their applied phrase while query/filter edits are pending. Pages always use the original query/filter snapshot. A full 100-row page means the total remains a lower bound until exhaustion is established. A short/empty final page clears only that source's more-results state. Failed pagination preserves rows and offers retry; Stop retains displayed rows and removes cancelled paging controls. Initial indexed/folder search ownership and result routing remain unchanged.

Integrated API37 resource/full Java/D8 source gate PASS with reader continuity on 2026-11-17. Existing state/all-roots/return source contracts: 14 checks PASS. Physical UI and provider behavior remain unverified.
