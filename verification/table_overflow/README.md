# Overflow guidance verification

`bash verification/table_overflow/run.sh` compiles the real renderer and executes its emitted scripts against controlled DOM dimensions. Set `NODE` if Node is outside PATH. Cases cover fitting/wide tables, resize and font completion, accessibility removal, cue clicks preserving Read, and ordinary table-cell source navigation. This is a script contract check, not native geometry proof.

Native qualification uses the signed release in the isolated populated runner, opens synthetic Markdown through Files, and checks narrow/wide tables and horizontal swipe in Read. Record observed outcome in the live ledger/release report; do not infer it from this host test.
