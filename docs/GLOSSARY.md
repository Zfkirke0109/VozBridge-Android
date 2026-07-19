# Technical glossary

**APK** — The installable Android app file.

**ASR (automatic speech recognition)** — Converts spoken words into text in the same language.

**AudioPlaybackCapture** — Android's official way for one app, with permission, to capture audio another app allows to be captured.

**Backpressure** — What happens when audio arrives faster than the model can translate it. VozBridge drops old queued chunks to stay closer to live.

**Checkpoint/model weights** — The large file containing what the neural network learned.

**Chunk** — A short block of audio, currently about four seconds.

**DRM** — Technology used to restrict copying or capture of protected media.

**ExecuTorch** — PyTorch's current runtime for deploying models to phones and other edge devices.

**Foreground service** — An Android background component that must show a persistent notification while it performs ongoing work such as audio capture.

**Glossary rule** — A local correction such as `mano => dude` applied after translation.

**Inference** — Running audio through the trained model to produce a result.

**MediaProjection** — Android's consent-controlled framework for screen or playback capture.

**Mono** — One audio channel. The model input is mono even when the source is stereo.

**PCM16** — A common uncompressed audio representation using 16 bits per sample.

**PyTorch Mobile Lite** — PyTorch's older Android runtime used by Meta's published `.ptl` on-device checkpoint. It is in maintenance mode.

**Resampling** — Converting audio from one sample rate, such as 48 kHz, to another, such as 16 kHz.

**RMS dB** — A measurement of average audio level. VozBridge uses it to identify silence or overly quiet audio.

**Signal quality** — VozBridge's heuristic based on loudness and clipping. It is not the model's probability of being correct.

**S2T** — Speech-to-text translation: spoken Portuguese in, written English out.

**S2ST** — Speech-to-speech translation: spoken Portuguese in, generated English speech out.

**Tensor** — A multidimensional number array used as a model input or output.

**UnitY-Small-S2T** — Meta's smaller experimental on-device model used by the V1 research adapter.

**VAD (voice activity detection)** — A method for deciding where speech starts and stops. Planned after the initial compatibility test.
