# Changelog

## 0.1.0-research — 2026-07-19

- Created a native Android 10+ application foundation.
- Added Android playback-audio capture with MediaProjection consent.
- Added microphone fallback capture.
- Added PCM16 stereo-to-mono conversion and linear 16 kHz resampling.
- Added a legacy PyTorch Lite adapter for Meta's on-device UnitY-Small-S2T `.ptl` checkpoint.
- Added model download/import with visible noncommercial license notice.
- Added movable floating captions and notification fallback.
- Added an editable Portuguese-to-English correction glossary.
- Added signal-quality measurements without mislabeling them as model confidence.
- Added privacy-preserving technical session logs.
- Added beginner documentation, fact-check record, credits, roadmap, and device-test gates.
- Corrected an earlier project estimate: Meta publishes the S2T checkpoint as 637 MB on the model card, while the current official file is about 504 MB; both replace the earlier incorrect 481 MB quote.
