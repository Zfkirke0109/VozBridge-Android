# Project log

## 2026-07-19 — Project definition

Zach requested an Android application that helps him feel more connected to Portuguese-speaking friends by translating speech from Instagram and other video apps into natural English.

Durable requirements recorded:

- Galaxy S23 Ultra is the first target device.
- Brazilian Portuguese → American English is the fixed first language direction.
- Privacy-first and on-device where practical.
- Floating captions are the V1 output.
- Playback capture where Android permits it, with microphone and imported-media fallbacks.
- Editable glossary for names, slang, places, and preferred wording.
- Beginner-friendly documentation, detailed technical logs, credits, licensing, and direct source links.
- Later research may add translated speech and expressive timing, but must not silently impersonate speakers.

## 2026-07-19 — Research correction

A second source pass found that earlier quoted model sizes were outdated or incorrect. Meta's current model card lists UnitY-Small at approximately 862 MB and UnitY-Small-S2T at 637 MB. A deeper file-level check found that the current S2T checkpoint itself is about 504 MB with SHA-256 `834591dbf6df69dd08f93ab303b7d506df8830552b8472818cc16c7564b2b9df`. The project records both upstream values and pins the audited file hash.

## 2026-07-19 — Runtime decision

The official model is published as a legacy PyTorch Mobile Lite `.ptl` file. PyTorch recommends ExecuTorch for new mobile deployments. V1 nevertheless contains a narrow PyTorch Lite compatibility adapter because it is the shortest path to testing Meta's own mobile export. This is a testable hypothesis, not a claim that runtime compatibility is proven.

If it fails due to missing operators or export incompatibility, the next engineering step is a reproducible ExecuTorch export and Qualcomm/XNNPACK benchmark—not disguising the failure or replacing it with a cloud service.

## 2026-07-19 — Capture decision

VozBridge follows Android's official AudioPlaybackCapture and MediaProjection path. Because source apps can prohibit capture, microphone fallback is a core feature rather than an afterthought. The project explicitly rejects bypassing DRM or application capture policy.

## 2026-07-19 — Implementation foundation

Implemented:

- Native Android project and CI workflow.
- Permission and model-control UI.
- License-gated model downloader and local file import.
- Playback and microphone `AudioRecord` capture.
- 16-bit PCM downmix/resampling.
- Bounded inference queue.
- On-device `.ptl` inference adapter.
- Movable caption overlay plus notification fallback.
- User-editable deterministic glossary.
- Transcript-free technical logging.
- Pure logic unit tests.
- Beginner documentation, fact-check record, license notice, roadmap, privacy policy, and credits.

## Known validation gap

The project was assembled in an environment without an Android SDK or physical Galaxy device. Therefore no APK or successful model inference is claimed in this log. GitHub CI and the S23 Ultra device plan are the next evidence gates.
