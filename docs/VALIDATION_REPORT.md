# V1 alpha validation report

Date: 2026-07-19

## Passed locally

- Repository contains all required Gradle, manifest, Kotlin, resource, test, CI, license, and documentation files.
- Pure Kotlin audio-processing and glossary sources compile with the installed Kotlin compiler.
- Kotlin source files passed a structural brace check.
- `git diff --check` reported no whitespace errors.
- The project has a local Git commit and clean working tree.
- Direct model acquisition is pinned to the SHA-256 currently published by the official file page.
- Playback and microphone modes both request `RECORD_AUDIO`; playback also requires fresh MediaProjection consent.
- Stopping while the large model loads cannot continue into a new capture session.
- Capture errors are surfaced through status, notification, and the transcript-free technical log.
- Three consecutive silent chunks produce an honest source-silent/source-blocked warning.
- The foreground notification requests private lock-screen visibility.

## Not validated in this environment

- Full Android Gradle build: this execution environment has no Android SDK and cannot download binary ZIP dependencies.
- APK installation or runtime permission flow on Samsung hardware.
- Compatibility between Meta's `.ptl` export and `pytorch_android_lite:2.1.0`.
- Portuguese translation accuracy, latency, thermals, or app-specific playback-capture behavior.

These are explicit device/CI gates, not implied successes. See `docs/DEVICE_TEST_PLAN.md`.
