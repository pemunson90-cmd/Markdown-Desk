# Verification, current state (2026-12-12)

Pat's Dec 9 2026 rule: the literal bare minimum of testing. Duplicate, redundant and prove-a-point tests are archived. The only check wanted is the one right before a deliverable that confirms the app builds and launches without crashing. No save tests unless Pat asks. No GitHub Actions unless Pat asks. No new tests unless Pat asks.

## Kept

One launch check, added 2026-12-15 on Pat's yes: `bash verification/launch_check/run.sh` (with `ANDROID_SDK_ROOT` set as for `build.sh`, plus JDK 17+ and Maven). It builds the unsigned APK, then opens MainActivity on the JVM with Robolectric (no device) and fails if the app crashes before its first screen. It needs no signing key and runs nothing on GitHub. The old install-and-launch smoke inside the test-only workflow `rescue-native-smoke.yml` stays archived.

Build, packaging and signing are not tests and stay in place: `apps/MarkdownDesk/build.sh`, `verification/compile_unsigned.sh`, `verification/setup_host_deps.sh`, `verification/first_signed_phone_candidate.sh` and `verification/device_context.py`.

## Archived

Every former test, fixture, runner, selector, catalog and test-only workflow is in `Scrap/test-purge-20261212/`, at its original relative path. See [WHY.md](../Scrap/test-purge-20261212/WHY.md) for one line per file. The earlier Dec 4 archive is `Scrap/testing-20261204/`. Restore a file only when Pat asks for that test, by moving it back to its original path.
