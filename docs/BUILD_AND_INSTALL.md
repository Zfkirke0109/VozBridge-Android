# Build and install for beginners

## Easiest route: Android Studio

1. Download Android Studio from https://developer.android.com/studio.
2. During setup, install Android SDK Platform 36 and Build Tools 36.0.0.
3. Open the `VozBridge-Android` folder.
4. Wait for Gradle sync to finish.
5. Connect the Galaxy S23 Ultra and accept its USB-debugging prompt.
6. Select the phone in Android Studio's device list.
7. Press the green Run button.

## Windows PowerShell route

From the repository folder:

```powershell
Set-ExecutionPolicy -Scope Process Bypass
.\scripts\gradle.ps1 :app:assembleDebug
adb install -r .\app\build\outputs\apk\debug\app-debug.apk
```

The helper downloads Gradle 9.5.0 into a local `.tools` directory. It does not install Android SDK packages; Android Studio or `sdkmanager` must provide SDK 36.

## Linux/macOS route

```bash
chmod +x scripts/gradle.sh
./scripts/gradle.sh :app:assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## Model setup

The APK does not contain the model.

- Preferred: tap **Download research model** in the app, read the license notice, and continue.
- Alternative: obtain `unity_on_device_s2t.ptl` from the official Meta model repository and tap **Import model file**.

The model is stored in the app's private `files/models` directory. Uninstalling the app deletes it.

## Common failures

### `403` or gated download

Open the official model page in a browser, complete any required access step, download the file yourself, then use **Import model file**.

### `Missing operators` or model load failure

This means the published `.ptl` checkpoint and the bundled legacy PyTorch runtime are not compatible on that build. Save the technical log. Do not repeatedly reinstall or assume the audio capture is broken. This becomes an ExecuTorch-export task.

### Playback captions stay silent

The source app may block playback capture. Try a local media player or browser test clip. If that works but Instagram does not, use microphone mode; do not attempt to bypass the source app's policy.

### Overlay does not appear

Open Android Settings → Apps → Special access → Appear on top, then allow VozBridge. Captions still appear in the notification when the overlay is unavailable.
