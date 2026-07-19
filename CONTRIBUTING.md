# Contributing

Thank you for helping make cross-language friendships easier.

## Rules

1. Never claim a source app works unless a reproducible device test proves it.
2. Never add code intended to bypass protected audio, DRM, Android capture policy, or another app's opt-out.
3. Do not upload private conversations, voices, or names in bug reports without permission.
4. Translation-quality changes need before/after test examples with consented or public-domain audio.
5. Keep analytics and advertising SDKs out of the default app.
6. State the license of every model, dataset, library, or copied code sample.
7. Do not call signal quality or a heuristic a model-confidence score.

## Suggested pull-request evidence

- Phone model, Android version, app version, and source app version.
- Exact reproduction steps.
- A redacted session log from `Android/data/.../files/logs` or the app's internal diagnostic export when implemented.
- Expected and actual behavior.
- Memory, latency, and temperature observations for performance changes.

## Code style

- Kotlin, descriptive names, and small focused classes.
- Comments explain *why*, not obvious syntax.
- User-facing errors must suggest a safe next step.
- New pure logic should include a unit test.
