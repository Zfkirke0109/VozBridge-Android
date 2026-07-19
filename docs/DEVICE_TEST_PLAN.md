# Galaxy S23 Ultra device-test plan

Target: Samsung Galaxy S23 Ultra, Android 16, current system and Google Play updates.

## 1. Clean build

- Clone a fresh copy.
- Build `:app:assembleDebug` with JDK 17, Gradle 9.5.0, SDK 36, and Build Tools 36.0.0.
- Record the commit SHA and APK SHA-256.

Pass: no local unpublished files are required.

## 2. Permission behavior

- Grant and deny microphone permission once each.
- Grant and deny overlay permission once each.
- Start playback capture and confirm Android presents a new consent prompt.
- Stop and restart; confirm Android requests consent again.

Pass: denial is handled without a crash or misleading success message.

## 3. Model acquisition

- Verify at least 750 MB free internal storage.
- Test direct download.
- Delete app data, then test file import.
- Record model size and locally calculated SHA-256.

Pass: temporary downloads are not treated as complete models; cancellation leaves no false-ready state.

## 4. Runtime compatibility gate

- Load the model.
- Translate a clean, consented 8–15 second Brazilian Portuguese clip with known English meaning.
- Save the technical log and manually note output outside the log.

Pass: model loads, no missing-operator exception occurs, and nonempty English text is returned.

Fail routing: if the error identifies unsupported operators or model serialization, open an ExecuTorch export issue. Do not tune capture code until a standalone model invocation works.

## 5. Microphone mode

Test:

- Quiet speech.
- Normal conversational speech.
- Fast speech.
- Music beneath speech.
- Two overlapping speakers.
- A friend's name and five glossary phrases.

Pass: the session survives ten minutes, captions continue updating, and glossary replacements apply.

## 6. Playback capture

Test a known-capturable local player first, then Instagram, YouTube, a browser, and one additional social app.

For each app record:

- App/version.
- Whether capture contained audible samples.
- Signal RMS and clipping.
- Translation output quality.
- Whether microphone fallback worked.

Pass: the UI never promises capture from an app that blocks it.

## 7. Offline privacy

- Install the model.
- Enable airplane mode.
- Translate in microphone mode.
- Inspect Android's network indicators and technical logs.

Pass: translation functions offline and no transcript/audio files are created.

## 8. Performance

Run a 20-minute session and record:

- Initial and peak process memory.
- Approximate caption latency.
- Battery change.
- Device thermal status and visible throttling.
- Dropped inference chunks.

Pass criteria for V1 are evidence-based and may be set after the first baseline; do not invent targets before measuring.
