# Fact-check record

Checked on **2026-07-19**. Primary sources should be rechecked before a public release.

## Corrected model sizes

An earlier planning message quoted 747 MB for UnitY-Small and 481 MB for UnitY-Small-S2T. Meta's current official model card instead lists:

- UnitY-Small: 281M parameters, approximately **862 MB**.
- UnitY-Small-S2T: 235M parameters, approximately **637 MB**.

Source: https://huggingface.co/facebook/seamless-m4t-unity-small

VozBridge V1 uses the smaller S2T checkpoint. The current official file page reports about 504 MB and SHA-256 `834591dbf6df69dd08f93ab303b7d506df8830552b8472818cc16c7564b2b9df`, even though the model card still says 637 MB. The app records this discrepancy instead of choosing one number silently.

## Language and task support

Meta's on-device model card lists English, French, Hindi, Portuguese, and Spanish. UnitY-Small-S2T supports speech-to-text translation and automatic speech recognition; it does not generate translated speech.

Sources:

- https://huggingface.co/facebook/seamless-m4t-unity-small
- https://huggingface.co/facebook/seamless-m4t-unity-small-s2t
- https://huggingface.co/facebook/seamless-m4t-unity-small-s2t/blob/main/unity_on_device_s2t.ptl

## License

The model card identifies the model license as CC BY-NC 4.0. Meta's Seamless Communication repository separately states that repository code and non-generative components are MIT while SeamlessM4T and SeamlessStreaming model weights are CC BY-NC 4.0. Expressive/combined Seamless models use a separate noncommercial research license.

Sources:

- https://github.com/facebookresearch/seamless_communication
- https://github.com/facebookresearch/seamless_communication/blob/main/LICENSE
- https://creativecommons.org/licenses/by-nc/4.0/

## Android playback capture

Android's AudioPlaybackCapture API was introduced in Android 10. Capture requires:

- `RECORD_AUDIO` permission.
- User consent through MediaProjection.
- The capturing and source apps to be in the same user profile.
- The source audio usage and source-app policy to allow capture.

A source app can prevent capture. VozBridge does not and should not bypass that decision.

Source: https://developer.android.com/media/platform/av-capture

## Runtime status

Meta's on-device example is a PyTorch Mobile Lite `.ptl` export. PyTorch Mobile is now in maintenance mode and PyTorch recommends ExecuTorch for new edge deployments. The V1 adapter uses the legacy Lite runtime only to establish whether Meta's published mobile export can work on the target phone. A successful build does not prove all model operators are available; physical-device inference is a required gate.

Sources:

- https://pytorch.org/mobile/home/
- https://docs.pytorch.org/executorch/stable/using-executorch-android.html
- https://docs.pytorch.org/executorch/stable/backends-qualcomm.html

## Qualcomm acceleration

ExecuTorch has a Qualcomm backend capable of delegating supported graphs to Qualcomm hardware. That does **not** mean an older `.ptl` file can simply be opened by ExecuTorch. The model must be exported and partitioned for the current runtime, then validated on-device.

Source: https://docs.pytorch.org/executorch/stable/backends-qualcomm.html

## Android build versions

At creation time, Android Gradle Plugin 9.3.0 lists Gradle 9.5.0, JDK 17, SDK Build Tools 36.0.0, and support through API 37. The app deliberately targets API 36 to match the initial Android 16 device goal.

Sources:

- https://developer.android.com/build/releases/agp-9-3-0-release-notes
- https://developer.android.com/build/migrate-to-built-in-kotlin
