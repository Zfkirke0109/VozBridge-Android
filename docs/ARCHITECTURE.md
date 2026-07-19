# Architecture

## Plain-English overview

VozBridge listens only after the user presses a button and approves Android's permission dialog. It gathers a few seconds of audio, converts the sound into the format expected by the model, asks the local model for English text, applies the user's glossary, and shows the result over the source app.

## Components

### `MainActivity`

The control panel. It manages permissions, model download/import, glossary editing, and capture-mode selection.

### `TranslationCaptureService`

A foreground service keeps translation alive while Instagram or another source app is on screen. It owns the audio recorder, capture and inference threads, overlay, notification, and technical session log.

### `AudioProcessing`

Android apps commonly produce 48 kHz stereo PCM while the research model expects 16 kHz mono floating-point samples. This component:

1. Decodes little-endian PCM16.
2. Averages channels to mono.
3. Resamples to 16 kHz using linear interpolation.
4. Measures RMS loudness and clipping.
5. Produces a signal-quality score used only for troubleshooting.

### `SeamlessTorchEngine`

Loads `unity_on_device_s2t.ptl` with PyTorch Lite and invokes it with the audio tensor and target language `eng`. It attempts both one-dimensional and batched tensor shapes because exported signatures can differ. The physical-device test decides whether the exact upstream export and runtime are compatible.

### `GlossaryRules`

Parses lines such as:

```text
Zezinho => Zé
mano => dude
Lee's Summit => Lee's Summit
```

Rules are applied after translation, longest phrase first. This is deterministic correction—not model fine-tuning.

### `CaptionOverlay`

Shows a movable overlay when Android's "display over other apps" permission is enabled. Otherwise, the translated caption appears in the foreground-service notification.

### `SessionLogger`

Writes technical events such as mode, model size, chunk duration, signal level, dropped work, and error class. It intentionally does not store raw audio or translated text.

## Concurrency and backpressure

Audio capture and inference run on different threads. The inference queue is bounded to two chunks. When translation falls behind, VozBridge drops the oldest queued chunk instead of allowing memory and delay to grow without limit. This prioritizes near-live captions over translating stale speech.

## Data flow

```text
Source app audio or microphone
             |
        Android AudioRecord
             |
       4-second PCM chunk
             |
   downmix + 16 kHz resample
             |
  bounded queue (maximum two)
             |
       local model inference
             |
     user glossary correction
             |
 overlay / notification caption
```

## Security boundary

MediaProjection consent is granted by Android, not VozBridge. The app cannot silently start playback capture. A protected source app may provide silence or reject capture. Microphone fallback records the physical environment and should be used with the knowledge of everyone nearby.
