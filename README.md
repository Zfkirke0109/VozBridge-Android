# VozBridge Android

**Private, on-device Brazilian Portuguese → natural English captions for audio playing on Android.**

VozBridge is a research-stage Android application designed first for a Samsung Galaxy S23 Ultra. It captures audio that Android allows an app to capture, processes it locally, runs Meta's experimental on-device SeamlessM4T UnitY-Small-S2T model, and shows translated English captions in a floating overlay.

> **Current status: V1 research alpha (`1.0.0-alpha.1`).** The Android capture, model acquisition, local inference adapter, caption overlay, glossary, privacy controls, tests, and diagnostic logging are implemented. The Meta `.ptl` model still requires validation on a physical Galaxy S23 Ultra with the legacy PyTorch Lite runtime. Do not describe this version as production-ready until the device test gates in [`docs/DEVICE_TEST_PLAN.md`](docs/DEVICE_TEST_PLAN.md) pass.

## What Version 1 does

- Captures permitted playback audio using Android's `AudioPlaybackCapture` and `MediaProjection` APIs.
- Falls back to the phone microphone when an app blocks playback capture.
- Accepts Meta's Portuguese-capable UnitY-Small-S2T model by direct download or file import.
- Performs inference on the phone; audio is not uploaded by VozBridge.
- Displays translated English in a movable overlay or the foreground notification.
- Applies an editable glossary for names, slang, places, and preferred natural-English wording.
- Shows **signal quality**, not a fabricated model-confidence score.
- Writes technical session logs without saving audio or translated conversations.

## What Version 1 does not claim

- It cannot bypass Android or Instagram capture restrictions.
- It does not clone a friend's voice.
- It does not provide Meta/Instagram's proprietary production dubbing pipeline.
- It does not guarantee that Meta's older PyTorch Mobile export runs with every modern Android runtime.
- It is not licensed for commercial use when used with Meta's CC BY-NC 4.0 model.

## Beginner setup

1. Install [Android Studio](https://developer.android.com/studio) with Android SDK 36 and JDK 17.
2. Open this repository as a project.
3. Allow Gradle to sync. The project uses Android Gradle Plugin 9.3.0 and Gradle 9.5.0.
4. Connect a phone with USB debugging enabled, or use wireless debugging.
5. Select the `app` configuration and press **Run**.
6. In VozBridge, grant microphone, notification, and floating-overlay permissions.
7. Tap **Download research model** or import `unity_on_device_s2t.ptl` that you obtained from the official model page.
8. Choose **Translate app audio** or **Translate through microphone**.
9. For app audio, Android will display its own screen/audio-capture consent dialog every new session.

A slower, command-line setup is documented in [`docs/BUILD_AND_INSTALL.md`](docs/BUILD_AND_INSTALL.md).

## Model and license warning

The model is intentionally **not included** in this repository or APK. The app offers to acquire Meta's UnitY-Small-S2T checkpoint from the official Hugging Face repository only after the user sees a license notice. Meta lists the model as 235M parameters and 637 MB on its model card, while the current checkpoint file is about 504 MB and licenses its weights under [CC BY-NC 4.0](https://creativecommons.org/licenses/by-nc/4.0/). That generally permits attribution-based noncommercial use, not commercial distribution or monetization.

Read [`MODEL_NOTICE.md`](MODEL_NOTICE.md) before distributing a build.

## Documentation map

- [`docs/FACT_CHECK.md`](docs/FACT_CHECK.md) — verified claims, corrections, and primary sources.
- [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md) — how capture, resampling, inference, glossary, overlay, and logs connect.
- [`docs/DEVICE_TEST_PLAN.md`](docs/DEVICE_TEST_PLAN.md) — exact S23 Ultra validation gates.
- [`docs/VALIDATION_REPORT.md`](docs/VALIDATION_REPORT.md) — what was and was not proven locally.
- [`docs/PUBLISH_TO_GITHUB.md`](docs/PUBLISH_TO_GITHUB.md) — one-command repository publishing.
- [`docs/PRIVACY_AND_LIMITS.md`](docs/PRIVACY_AND_LIMITS.md) — privacy behavior and Android restrictions.
- [`docs/PROJECT_LOG.md`](docs/PROJECT_LOG.md) — decisions and implementation history.
- [`docs/GLOSSARY.md`](docs/GLOSSARY.md) — plain-English technical terms.
- [`docs/CREDITS.md`](docs/CREDITS.md) — projects and people whose work made this possible.
- [`THIRD_PARTY_NOTICES.md`](THIRD_PARTY_NOTICES.md) — dependency and model attributions.
- [`ROADMAP.md`](ROADMAP.md) — V1 completion criteria and later dubbing work.

## Architecture in one sentence

`AudioRecord → PCM normalization/downmix/resample → UnitY-Small-S2T → glossary correction → caption overlay`

## Privacy promise

VozBridge does not contain analytics, advertising SDKs, account login, cloud transcription, or transcript storage. The optional model downloader contacts Hugging Face over HTTPS. Session logs contain technical events, durations, sizes, and errors—not audio or translated text.

## Contributing

This project should remain honest about what has and has not been tested. See [`CONTRIBUTING.md`](CONTRIBUTING.md), especially the requirement to attach reproducible device evidence for claims about app compatibility or translation quality.
