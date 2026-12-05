# Static testing inventory audit, 2026-12-04

Base source: `a573aab9e50e4505cae0ff8a06cb9f2627080728`. Static source, manifest and diff review only. No tests, builds, emulators or applications executed.

Registered runnable checks: **110 to 109**. Executable verification source files: **261 to 224**. Counting rule: Java files with a public static main entrypoint; Python unittest or subprocess/assert fixtures; JavaScript assertion/browser fixtures under verification and the application test directory. Helpers, archived files and provenance snapshots are excluded. These are source files and runner entries, not invented runtime assertion totals.

88 original files moved byte-for-byte to `Scrap/testing-20261204`. Nothing permanently deleted. The 18 owner-deferred portable families and their portable-funding extension are outside discovery; product implementations are unchanged. Three original aggregate scripts and the old selection guide are additionally retained as historical recipes.

## Retirement decisions

| Path or family | Decision and rationale |
| --- | --- |
| `verification/private_archive` | Archived dormant cross-installation capture/export/import verification. The current-phone scope explicitly defers these features; `portable_funding` consumes the same deferred capture-plan fixture. Restore only for an owner-authorized change in that product scope. |
| `verification/portable_wire_codecs` | Archived dormant cross-installation capture/export/import verification. The current-phone scope explicitly defers these features; `portable_funding` consumes the same deferred capture-plan fixture. Restore only for an owner-authorized change in that product scope. |
| `verification/portable_operation_records` | Archived dormant cross-installation capture/export/import verification. The current-phone scope explicitly defers these features; `portable_funding` consumes the same deferred capture-plan fixture. Restore only for an owner-authorized change in that product scope. |
| `verification/portable_internal_dispatch` | Archived dormant cross-installation capture/export/import verification. The current-phone scope explicitly defers these features; `portable_funding` consumes the same deferred capture-plan fixture. Restore only for an owner-authorized change in that product scope. |
| `verification/scoped_private_archive` | Archived dormant cross-installation capture/export/import verification. The current-phone scope explicitly defers these features; `portable_funding` consumes the same deferred capture-plan fixture. Restore only for an owner-authorized change in that product scope. |
| `verification/private_state` | Archived dormant cross-installation capture/export/import verification. The current-phone scope explicitly defers these features; `portable_funding` consumes the same deferred capture-plan fixture. Restore only for an owner-authorized change in that product scope. |
| `verification/history_archive_manifest` | Archived dormant cross-installation capture/export/import verification. The current-phone scope explicitly defers these features; `portable_funding` consumes the same deferred capture-plan fixture. Restore only for an owner-authorized change in that product scope. |
| `verification/capture_native_sources` | Archived dormant cross-installation capture/export/import verification. The current-phone scope explicitly defers these features; `portable_funding` consumes the same deferred capture-plan fixture. Restore only for an owner-authorized change in that product scope. |
| `verification/capture_source_ownership` | Archived dormant cross-installation capture/export/import verification. The current-phone scope explicitly defers these features; `portable_funding` consumes the same deferred capture-plan fixture. Restore only for an owner-authorized change in that product scope. |
| `verification/capture_witnesses` | Archived dormant cross-installation capture/export/import verification. The current-phone scope explicitly defers these features; `portable_funding` consumes the same deferred capture-plan fixture. Restore only for an owner-authorized change in that product scope. |
| `verification/portable_baseline` | Archived dormant cross-installation capture/export/import verification. The current-phone scope explicitly defers these features; `portable_funding` consumes the same deferred capture-plan fixture. Restore only for an owner-authorized change in that product scope. |
| `verification/private_frame_preflight` | Archived dormant cross-installation capture/export/import verification. The current-phone scope explicitly defers these features; `portable_funding` consumes the same deferred capture-plan fixture. Restore only for an owner-authorized change in that product scope. |
| `verification/private_capture_plan` | Archived dormant cross-installation capture/export/import verification. The current-phone scope explicitly defers these features; `portable_funding` consumes the same deferred capture-plan fixture. Restore only for an owner-authorized change in that product scope. |
| `verification/portable_capture_plan` | Archived dormant cross-installation capture/export/import verification. The current-phone scope explicitly defers these features; `portable_funding` consumes the same deferred capture-plan fixture. Restore only for an owner-authorized change in that product scope. |
| `verification/private_capture_writer` | Archived dormant cross-installation capture/export/import verification. The current-phone scope explicitly defers these features; `portable_funding` consumes the same deferred capture-plan fixture. Restore only for an owner-authorized change in that product scope. |
| `verification/private_capture_activation` | Archived dormant cross-installation capture/export/import verification. The current-phone scope explicitly defers these features; `portable_funding` consumes the same deferred capture-plan fixture. Restore only for an owner-authorized change in that product scope. |
| `verification/terminal_cancelled_admission` | Archived dormant cross-installation capture/export/import verification. The current-phone scope explicitly defers these features; `portable_funding` consumes the same deferred capture-plan fixture. Restore only for an owner-authorized change in that product scope. |
| `verification/cold_capture_cancel` | Archived dormant cross-installation capture/export/import verification. The current-phone scope explicitly defers these features; `portable_funding` consumes the same deferred capture-plan fixture. Restore only for an owner-authorized change in that product scope. |
| `verification/portable_funding` | Archived dormant cross-installation capture/export/import verification. The current-phone scope explicitly defers these features; `portable_funding` consumes the same deferred capture-plan fixture. Restore only for an owner-authorized change in that product scope. |
| `test_baseline_inventory.py` | Archived closed v2.2.5 import identity campaign. It reimports a historical tag into synthetic repositories, while current source/signing guards and immutable provenance stay available. |
| `test_pr37_integration.py` | Archived one-off PR37 text assertions, including fixed deferred-suite count and full-runner registrations. Current implementation intentionally supersedes those assumptions; behavioral fixture source extraction and application tests remain. |
| `test_source_only_gate.py` | Archived exact-script-string assertions tied to API37, 25 assets and specific command spelling. Actual source compilation capability and platform/source identity checks remain. |
| `test_signed_phone_gate.py` | Archived code39 first-candidate recipe assertions that mandated complete-host/stress execution. Original certificate checks remain in packaging; no security constraint was relaxed. |
| `verification/save_protection` | Archived pre-implementation ADR model and host feasibility probes. They explicitly import no production code; retained protection-store, save-coordinator, restart and recovery fixtures exercise the actual implementation. |

## Retained registered checks

| Check | Reason retained |
| --- | --- |
| `test_current_source_guard.py` | Does the source guard distinguish the current candidate from accepted installed provenance and reject invalid ancestry/identity? Run only when this specific boundary matters to an approved deliverable. |
| `test_android_platform_contract.py` | Does android platform contract retain its declared source-level integration contract? (Static evidence only.) Run only when this specific boundary matters to an approved deliverable. |
| `source_extraction::run.sh` | Do host fixtures execute the intended slices of production source? Run only when this specific boundary matters to an approved deliverable. |
| `navigation_choices::run.sh` | Does navigation choices preserve its production behavior under the existing fixtures? Run only when this specific boundary matters to an approved deliverable. |
| `navigation_ui::run.sh` | Does navigation ui preserve its production behavior under the existing fixtures? Run only when this specific boundary matters to an approved deliverable. |
| `downloads_browser::run.sh` | Does downloads browser preserve its production behavior under the existing fixtures? Run only when this specific boundary matters to an approved deliverable. |
| `document_io::run.sh` | Can document I/O failures be recovered without losing content? Run only when this specific boundary matters to an approved deliverable. |
| `session_recovery::run.sh` | Does session recovery preserve its production behavior under the existing fixtures? Run only when this specific boundary matters to an approved deliverable. |
| `renderer_golden::run.sh` | Does renderer golden preserve its production behavior under the existing fixtures? Run only when this specific boundary matters to an approved deliverable. |
| `footnotes::run.sh` | Does footnotes preserve its production behavior under the existing fixtures? Run only when this specific boundary matters to an approved deliverable. |
| `autolinks::run.sh` | Does autolinks preserve its production behavior under the existing fixtures? Run only when this specific boundary matters to an approved deliverable. |
| `reader_typography::run.sh` | Does reader typography preserve its production behavior under the existing fixtures? Run only when this specific boundary matters to an approved deliverable. |
| `reader_positions::run.sh` | Does reader positions preserve its production behavior under the existing fixtures? Run only when this specific boundary matters to an approved deliverable. |
| `reader_typography_ui::run.sh` | Does reader typography ui preserve its production behavior under the existing fixtures? Run only when this specific boundary matters to an approved deliverable. |
| `mode_behavior::run.sh` | Does mode behavior preserve its production behavior under the existing fixtures? Run only when this specific boundary matters to an approved deliverable. |
| `editor_undo::run.sh` | Does editing preserve undo and redo behavior? Run only when this specific boundary matters to an approved deliverable. |
| `workspace_tree_reader::run.sh` | Does workspace tree reader preserve its production behavior under the existing fixtures? Run only when this specific boundary matters to an approved deliverable. |
| `workspace_roots::run.sh` | Does workspace roots preserve its production behavior under the existing fixtures? Run only when this specific boundary matters to an approved deliverable. |
| `workspace_favorites::run.sh` | Does workspace favorites preserve its production behavior under the existing fixtures? Run only when this specific boundary matters to an approved deliverable. |
| `recents_integrity::run.sh` | Does recents integrity preserve its production behavior under the existing fixtures? Run only when this specific boundary matters to an approved deliverable. |
| `archive_reader::run_journal_concurrency.sh` | Do archive imports, journal edits, source identity and transcript output preserve their tested data and navigation contracts? Run only when this specific boundary matters to an approved deliverable. |
| `archive_reader::run_journal_conditional.sh` | Do archive imports, journal edits, source identity and transcript output preserve their tested data and navigation contracts? Run only when this specific boundary matters to an approved deliverable. |
| `archive_reader::run_journal_history.sh` | Do archive imports, journal edits, source identity and transcript output preserve their tested data and navigation contracts? Run only when this specific boundary matters to an approved deliverable. |
| `archive_reader::run_transcript_integrity.sh` | Do archive imports, journal edits, source identity and transcript output preserve their tested data and navigation contracts? Run only when this specific boundary matters to an approved deliverable. |
| `archive_reader::run_document_links.sh` | Do archive imports, journal edits, source identity and transcript output preserve their tested data and navigation contracts? Run only when this specific boundary matters to an approved deliverable. |
| `archive_reader::run_annotation_dom.sh` | Do archive imports, journal edits, source identity and transcript output preserve their tested data and navigation contracts? Run only when this specific boundary matters to an approved deliverable. |
| `archive_reader::run_source_encoding.sh` | Do archive imports, journal edits, source identity and transcript output preserve their tested data and navigation contracts? Run only when this specific boundary matters to an approved deliverable. |
| `archive_reader::run_core.sh` | Do archive imports, journal edits, source identity and transcript output preserve their tested data and navigation contracts? Run only when this specific boundary matters to an approved deliverable. |
| `archive_reader::run_indexed_search_repair.sh` | Do old and new indexes keep their stored text and identities while source-spanning Unicode61 phrases, native offsets, and document aliases resolve? Run only when this specific boundary matters to an approved deliverable. |
| `archive_navigation::run.sh` | Does archive navigation retain the correct source and target? Run only when this specific boundary matters to an approved deliverable. |
| `json_explorer::run_bom.sh` | Does JSON reading preserve values, source identity, selection and search anchors? Run only when this specific boundary matters to an approved deliverable. |
| `json_explorer::run_streaming_engine.sh` | Does JSON reading preserve values, source identity, selection and search anchors? Run only when this specific boundary matters to an approved deliverable. |
| `json_explorer::run_selection.sh` | Does JSON reading preserve values, source identity, selection and search anchors? Run only when this specific boundary matters to an approved deliverable. |
| `json_explorer::run_document_index.sh` | Does JSON reading preserve values, source identity, selection and search anchors? Run only when this specific boundary matters to an approved deliverable. |
| `json_explorer::run_raw_hit.sh` | Does JSON reading preserve values, source identity, selection and search anchors? Run only when this specific boundary matters to an approved deliverable. |
| `json_explorer::run_json_note_identity.sh` | Does JSON reading preserve values, source identity, selection and search anchors? Run only when this specific boundary matters to an approved deliverable. |
| `archive_reader::run_sidecar_identity.sh` | Do archive imports, journal edits, source identity and transcript output preserve their tested data and navigation contracts? Run only when this specific boundary matters to an approved deliverable. |
| `markdown_notes::run_identity.sh` | Do Markdown annotations retain verified source anchors? Run only when this specific boundary matters to an approved deliverable. |
| `markdown_notes::run_script.sh` | Do Markdown annotations retain verified source anchors? Run only when this specific boundary matters to an approved deliverable. |
| `test_markdown_notes_integration.py` | Does markdown notes integration retain its declared source-level integration contract? (Static evidence only.) Run only when this specific boundary matters to an approved deliverable. |
| `test_annotation_integrity.py` | Does annotation integrity retain its declared source-level integration contract? (Static evidence only.) Run only when this specific boundary matters to an approved deliverable. |
| `test_archive_output_integration.py` | Does archive output integration retain its declared source-level integration contract? (Static evidence only.) Run only when this specific boundary matters to an approved deliverable. |
| `test_sidecar_publication.py` | Does sidecar publication retain its declared source-level integration contract? (Static evidence only.) Run only when this specific boundary matters to an approved deliverable. |
| `test_document_link_routing.py` | Does document link routing retain its declared source-level integration contract? (Static evidence only.) Run only when this specific boundary matters to an approved deliverable. |
| `test_inspector_session_routing.py` | Does inspector session routing retain its declared source-level integration contract? (Static evidence only.) Run only when this specific boundary matters to an approved deliverable. |
| `test_json_note_integration.py` | Does json note integration retain its declared source-level integration contract? (Static evidence only.) Run only when this specific boundary matters to an approved deliverable. |
| `test_json_current_search.py` | Does json current search retain its declared source-level integration contract? (Static evidence only.) Run only when this specific boundary matters to an approved deliverable. |
| `test_unified_all_roots_search.py` | Does unified all roots search retain its declared source-level integration contract? (Static evidence only.) Run only when this specific boundary matters to an approved deliverable. |
| `test_search_result_return.py` | Does search result return retain its declared source-level integration contract? (Static evidence only.) Run only when this specific boundary matters to an approved deliverable. |
| `test_json_structured_search.py` | Does json structured search retain its declared source-level integration contract? (Static evidence only.) Run only when this specific boundary matters to an approved deliverable. |
| `test_unified_search_state.py` | Does unified search state retain its declared source-level integration contract? (Static evidence only.) Run only when this specific boundary matters to an approved deliverable. |
| `test_json_reading_parity.py` | Does json reading parity retain its declared source-level integration contract? (Static evidence only.) Run only when this specific boundary matters to an approved deliverable. |
| `test_accessibility_contract.py` | Does accessibility contract retain its declared source-level integration contract? (Static evidence only.) Run only when this specific boundary matters to an approved deliverable. |
| `test_export_generation_snapshot.py` | Does export generation snapshot retain its declared source-level integration contract? (Static evidence only.) Run only when this specific boundary matters to an approved deliverable. |
| `workspace_directory_loader::run.sh` | Does workspace directory loader preserve its production behavior under the existing fixtures? Run only when this specific boundary matters to an approved deliverable. |
| `workspace_search::run.sh` | Does authorized document search return correct matches? Run only when this specific boundary matters to an approved deliverable. |
| `workspace_search_loader::run.sh` | Does workspace search loader preserve its production behavior under the existing fixtures? Run only when this specific boundary matters to an approved deliverable. |
| `workspace_search_ui::run.sh` | Does workspace search ui preserve its production behavior under the existing fixtures? Run only when this specific boundary matters to an approved deliverable. |
| `search_hit_verifier::run.sh` | Does search hit verifier preserve its production behavior under the existing fixtures? Run only when this specific boundary matters to an approved deliverable. |
| `workspace_ui::run.sh` | Does workspace ui preserve its production behavior under the existing fixtures? Run only when this specific boundary matters to an approved deliverable. |
| `contrast::run.sh` | Does contrast preserve its production behavior under the existing fixtures? Run only when this specific boundary matters to an approved deliverable. |
| `recovery_loader::run.sh` | Does recovery loader preserve its production behavior under the existing fixtures? Run only when this specific boundary matters to an approved deliverable. |
| `status_behavior::run.sh` | Does status behavior preserve its production behavior under the existing fixtures? Run only when this specific boundary matters to an approved deliverable. |
| `statistics::run.sh` | Does statistics preserve its production behavior under the existing fixtures? Run only when this specific boundary matters to an approved deliverable. |
| `preview_behavior::run.sh` | Does preview behavior preserve its production behavior under the existing fixtures? Run only when this specific boundary matters to an approved deliverable. |
| `preview_navigation::run.sh` | Does preview navigation preserve its production behavior under the existing fixtures? Run only when this specific boundary matters to an approved deliverable. |
| `outline_navigation::run.sh` | Does outline navigation preserve its production behavior under the existing fixtures? Run only when this specific boundary matters to an approved deliverable. |
| `preview_navigation::run_print.sh` | Does preview navigation preserve its production behavior under the existing fixtures? Run only when this specific boundary matters to an approved deliverable. |
| `print_layout::run.sh` | Does print layout preserve its production behavior under the existing fixtures? Run only when this specific boundary matters to an approved deliverable. |
| `docx_export::run.sh` | Does docx export preserve its production behavior under the existing fixtures? Run only when this specific boundary matters to an approved deliverable. |
| `docx_publication::run.sh` | Does docx publication preserve its production behavior under the existing fixtures? Run only when this specific boundary matters to an approved deliverable. |
| `docx_ui::run.sh` | Does docx ui preserve its production behavior under the existing fixtures? Run only when this specific boundary matters to an approved deliverable. |
| `line_index::run.sh` | Does line index preserve its production behavior under the existing fixtures? Run only when this specific boundary matters to an approved deliverable. |
| `syntax::run.sh` | Does syntax preserve its production behavior under the existing fixtures? Run only when this specific boundary matters to an approved deliverable. |
| `save_lifecycle::run.sh` | Does save lifecycle preserve its production behavior under the existing fixtures? Run only when this specific boundary matters to an approved deliverable. |
| `protection_store::run.sh` | Do protected saves preserve recoverable content under failure? Run only when this specific boundary matters to an approved deliverable. |
| `protection_store::run_adapter.sh` | Do protected saves preserve recoverable content under failure? Run only when this specific boundary matters to an approved deliverable. |
| `save_coordinator::run.sh` | Does save coordinator preserve its production behavior under the existing fixtures? Run only when this specific boundary matters to an approved deliverable. |
| `save_coordinator::run_memory.sh` | Does save coordinator preserve its production behavior under the existing fixtures? Run only when this specific boundary matters to an approved deliverable. |
| `protection_restart::run.sh` | Does protection restart preserve its production behavior under the existing fixtures? Run only when this specific boundary matters to an approved deliverable. |
| `split_resize::run.sh` | Does split resize preserve its production behavior under the existing fixtures? Run only when this specific boundary matters to an approved deliverable. |
| `history_catalog::run.sh` | Does history catalog preserve its production behavior under the existing fixtures? Run only when this specific boundary matters to an approved deliverable. |
| `history_index::run.sh` | Does history index preserve its production behavior under the existing fixtures? Run only when this specific boundary matters to an approved deliverable. |
| `history_diff::run.sh` | Does history diff preserve its production behavior under the existing fixtures? Run only when this specific boundary matters to an approved deliverable. |
| `history_ui::run.sh` | Does history ui preserve its production behavior under the existing fixtures? Run only when this specific boundary matters to an approved deliverable. |
| `local_protection_status::run.sh` | Does local protection status preserve its production behavior under the existing fixtures? Run only when this specific boundary matters to an approved deliverable. |
| `local_protection_policy::run.sh` | Does local protection policy preserve its production behavior under the existing fixtures? Run only when this specific boundary matters to an approved deliverable. |
| `history_ui_integration::run.sh` | Does history ui integration preserve its production behavior under the existing fixtures? Run only when this specific boundary matters to an approved deliverable. |
| `protected_saves_ui::run.sh` | Does protected saves ui preserve its production behavior under the existing fixtures? Run only when this specific boundary matters to an approved deliverable. |
| `history_retention::run.sh` | Does history retention preserve its production behavior under the existing fixtures? Run only when this specific boundary matters to an approved deliverable. |
| `history_planner::run.sh` | Does history planner preserve its production behavior under the existing fixtures? Run only when this specific boundary matters to an approved deliverable. |
| `history_capacity::run.sh` | Does history capacity preserve its production behavior under the existing fixtures? Run only when this specific boundary matters to an approved deliverable. |
| `automatic_retention_policy::run.sh` | Does automatic retention policy preserve its production behavior under the existing fixtures? Run only when this specific boundary matters to an approved deliverable. |
| `control_inspection_bounds::run.sh` | Does control inspection bounds preserve its production behavior under the existing fixtures? Run only when this specific boundary matters to an approved deliverable. |
| `history_pins::run.sh` | Does history pins preserve its production behavior under the existing fixtures? Run only when this specific boundary matters to an approved deliverable. |
| `native_terminal_validation::run.sh` | Does native terminal validation preserve its production behavior under the existing fixtures? Run only when this specific boundary matters to an approved deliverable. |
| `native_terminal_workspace::run.sh` | Does native terminal workspace preserve its production behavior under the existing fixtures? Run only when this specific boundary matters to an approved deliverable. |
| `history_operations::run.sh` | Does history operations preserve its production behavior under the existing fixtures? Run only when this specific boundary matters to an approved deliverable. |
| `history_operation_data::run.sh` | Does history operation data preserve its production behavior under the existing fixtures? Run only when this specific boundary matters to an approved deliverable. |
| `history_maintenance::run.sh` | Does history maintenance preserve its production behavior under the existing fixtures? Run only when this specific boundary matters to an approved deliverable. |
| `history_executor::run.sh` | Do interrupted history operations reopen safely? Run only when this specific boundary matters to an approved deliverable. |
| `automatic_retention::run.sh` | Does interrupted automatic retention preserve protected history? Run only when this specific boundary matters to an approved deliverable. |
| `test_check_selection.py` | Does change selection avoid silent skips, detect stale ownership and avoid app tests for documentation? Run only when this specific boundary matters to an approved deliverable. |
| `editor_search::run.sh` | Do editor search, full-context replacements, bounded paging and stale-result guards preserve document and selection semantics? Run only when this specific boundary matters to an approved deliverable. |
| `unified_search_ui::run.sh` | Do applied query identity, page counts, retries and cancellation retain correct Unified Search results? Run only when this specific boundary matters to an approved deliverable. |
| `table_overflow::run.sh` | Do the actual renderer scripts show guidance only for overflowing tables and preserve Read mode on cue clicks? Run only when this specific boundary matters to an approved deliverable. |

## Source audit and execution controls

- Reviewed workflow event blocks, job conditions/dependencies, original dispatch inputs, action pinning and local call sites. Verification jobs are manual-only. Approval acknowledgement reaches guarded children only after the approved job condition. Hosted shell receives selected IDs as data, avoiding expression-to-shell interpolation.
- Removed the hidden full-suite step from source/bootstrap export. Recovery retains its branch/source-hash restrictions independently of test consent. Signing and build input export remain available.
- The optional selector requires explicit approved IDs for execution. There is no change-based or empty-list fallback to a full suite. All retained test runners keep their failure exits.
- Checked all archive moves by SHA-256 equality, inspected paths referenced by surviving scripts and the catalog, and preserved application runtime sources. No runtime pass is claimed.
- Historical branches remain untouched. Current review, maintenance and downloads branches receive only these policy/verification changes; product history is not merged to main.

## Direct runner guard coverage

{"java": 186, "javascript": 8, "python": 42, "shell": 101}

## Preserved former inline fixtures

The retired aggregate also contained three useful fixtures that the original catalog never exposed independently. `run_existing_host_fixture.sh` now selects exactly one existing renderer, baseline behavior or splash fixture. Their assertions are preserved, with no new test cases. Catalog IDs `existing_host::renderer`, `existing_host::behavior` and `existing_host::splash` keep them available without invoking the full host suite. This adds three runner entries while retiring four stale entries; the 37 archived executable source files remain outside active discovery.
