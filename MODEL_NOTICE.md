# Model notice

VozBridge source code is licensed under Apache-2.0. The machine-learning model is a separate work with a separate license.

## Default research model

- Name: Meta SeamlessM4T UnitY-Small-S2T
- Official model page: https://huggingface.co/facebook/seamless-m4t-unity-small-s2t
- Upstream project: https://github.com/facebookresearch/seamless_communication
- Intended VozBridge direction: Portuguese speech → English text
- Model-card size: 637 MB; current official checkpoint file: about 504 MB
- Published parameter count: 235M
- Model license: CC BY-NC 4.0
- License text: https://creativecommons.org/licenses/by-nc/4.0/legalcode

## Consequences

1. The model is not bundled in this repository or release APK.
2. A user must review and accept the model notice before the in-app downloader starts.
3. Builds using this model should be treated as noncommercial research builds unless the distributor has separate permission.
4. The app must preserve attribution to Meta and the Seamless Communication authors.
5. The model page and license remain the source of truth if this document becomes outdated.

## No voice cloning

VozBridge V1 translates speech to text. It does not imitate or clone a speaker's identity. Any later speaker-preserving or synthetic-voice feature must require explicit consent, clear labeling, and a fresh legal/licensing review.
