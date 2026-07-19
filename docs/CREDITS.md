# Credits and references

VozBridge exists because of open research, Android platform APIs, and open developer tooling. Inclusion here does not imply endorsement of VozBridge.

## Meta AI / Seamless Communication authors

- Project: https://github.com/facebookresearch/seamless_communication
- On-device model card: https://huggingface.co/facebook/seamless-m4t-unity-small
- S2T checkpoint: https://huggingface.co/facebook/seamless-m4t-unity-small-s2t
- Research paper: https://arxiv.org/abs/2312.05187

Credit belongs to the Seamless Communication authors listed by the upstream project and paper. Model weights remain under their upstream license.

## PyTorch and ExecuTorch contributors

- PyTorch Mobile: https://pytorch.org/mobile/home/
- ExecuTorch Android: https://docs.pytorch.org/executorch/stable/using-executorch-android.html
- Qualcomm backend: https://docs.pytorch.org/executorch/stable/backends-qualcomm.html

VozBridge's initial compatibility adapter uses the published PyTorch Android Lite artifact. Future work should migrate to an actively supported export/runtime path.

## Android Open Source Project and Android Developers

- Audio playback capture: https://developer.android.com/media/platform/av-capture
- MediaProjection: https://developer.android.com/media/grow/media-projection
- Foreground services: https://developer.android.com/develop/background-work/services/fgs
- Android build tooling: https://developer.android.com/build/releases/agp-9-3-0-release-notes

## Project direction

The product goal, privacy requirements, first-device target, glossary concept, and beginner-documentation requirement were defined collaboratively with Zach Kirke.

## License attribution

VozBridge app code is Apache-2.0. Third-party libraries and model files retain their own licenses. See [`MODEL_NOTICE.md`](../MODEL_NOTICE.md) and each dependency's upstream distribution.
