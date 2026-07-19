# Privacy and limitations

## Local by default

After the model is installed, translation runs locally. VozBridge has no account system, advertising SDK, analytics SDK, or cloud transcription endpoint.

The only built-in network operation is the optional HTTPS model download from the official Hugging Face repository.

## What is stored

- Model file in private app storage.
- User glossary in private preferences.
- Technical logs in private app storage.

## What is not stored

- Raw audio.
- Video frames.
- Captions or full transcripts in app-managed files. During a live session, the latest caption can appear in the private foreground notification and floating overlay so the feature is usable.
- Contacts, messages, browsing history, or social-media credentials.

The foreground notification is marked private for lock-screen redaction, but Android and device-owner policies ultimately control notification presentation.

## Playback-capture restrictions

Android lets a source app opt out of capture. Protected or DRM-controlled media can also be unavailable. VozBridge reports the failure and offers microphone mode. It does not use root, Shizuku, accessibility abuse, injection, or DRM circumvention to defeat these controls.

## Microphone fallback

Microphone mode can hear people and sounds around the phone, not only the video. Use it where recording is lawful and everyone who may be recorded has appropriate notice or consent.

## Translation mistakes

Machine translation can misunderstand names, slang, overlapping speakers, music, quiet speech, regional accents, jokes, or context. Captions should help understanding, not serve as a legal, medical, financial, or emergency interpretation service.

## Speaker identity

V1 produces text only. It does not clone or impersonate the original speaker. Future speech output must remain visibly labeled as synthetic translation.
