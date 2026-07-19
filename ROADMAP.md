# Roadmap

## V1 acceptance gates

V1 is complete only after all of the following are demonstrated on the target Galaxy S23 Ultra:

- A debug APK builds from a clean checkout.
- The model downloads or imports and loads without missing operators.
- A known Portuguese test clip produces nonempty English text.
- Microphone mode translates speech for at least ten continuous minutes without a crash.
- Playback mode correctly translates at least one source app that permits capture.
- A blocked source app is reported honestly and the microphone fallback works.
- The overlay remains visible and movable while the source app is foregrounded.
- Airplane-mode translation works after the model is installed.
- Logs contain no audio or transcript text.
- Thermal and memory observations are recorded for a 20-minute session.

## V1.1 quality work

- Add phrase segmentation and overlap between chunks to reduce clipped words.
- Add voice-activity detection and optional denoising.
- Add imported-video translation.
- Add glossary import/export and per-friend profiles.
- Add a human-correction screen that stores corrections locally.
- Add benchmark fixtures for Brazilian Portuguese accents, slang, music, and compression artifacts.

## V2 translated speech

- Investigate the larger UnitY-Small speech-to-speech checkpoint.
- Duck original speech while preserving background music when technically and legally possible.
- Generate clearly labeled English speech without impersonating the original speaker.
- Measure latency, intelligibility, battery use, and thermal throttling.

## V3 expressive translation research

- Evaluate prosody preservation only with informed speaker consent.
- Keep identity imitation disabled by default.
- Re-review Meta model licenses before any distribution.
- Prefer an actively supported ExecuTorch export over legacy PyTorch Mobile.
