# Publish this local V1 to GitHub

The ChatGPT GitHub connection used to create this package can write to existing repositories but does not expose GitHub's create-repository operation. No unrelated repository was modified.

## One-command GitHub CLI route

Open PowerShell in the extracted project directory and run:

```powershell
gh auth status
gh repo create Zfkirke0109/VozBridge-Android --public --source . --remote origin --push
```

This creates the repository, adds `origin`, and pushes the existing `main` history. If GitHub reports that the name exists, use that existing empty repository instead:

```powershell
git remote add origin https://github.com/Zfkirke0109/VozBridge-Android.git
git push -u origin main
```

## Recommended repository description

> Privacy-first Android research app for on-device Brazilian Portuguese to natural English captions using permitted playback capture or microphone fallback.

## Recommended topics

`android`, `kotlin`, `speech-translation`, `portuguese`, `seamlessm4t`, `accessibility`, `on-device-ai`, `privacy`

## First GitHub tasks

1. Let Android CI build the clean checkout.
2. Download the `vozbridge-debug` workflow artifact.
3. Install it on the Galaxy S23 Ultra.
4. Follow `docs/DEVICE_TEST_PLAN.md`.
5. Open one issue for each failed gate, attaching only redacted technical logs.
