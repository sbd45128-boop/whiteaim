# FF Optimizer Pro (safe starter project)

This is an Android Studio / GitHub Actions starter project. It builds a debug APK and includes a root-permission check. The UI switches are profile toggles only; they do not change game files or device performance settings.

## Build an APK with GitHub
1. Create a new **public or private** repository on GitHub.
2. Extract this ZIP and upload the *contents* of the `FF-Optimizer-Pro` folder to the repository root (so `app/`, `build.gradle`, and `.github/` are at the top level).
3. Open the repository's **Actions** tab and run **Build Android APK** (or push to `main`).
4. Open the completed workflow run and download the artifact named `FF-Optimizer-Pro-debug-apk`.
5. Extract the artifact; it contains `app-debug.apk`.

## Important limitations
- This starter does not grant root automatically. The user must approve the Android root-manager prompt when checking root.
- The root check only runs `su -c id`; it makes no system changes.
- Auto headshot, automatic recoil compensation, game-memory edits, input injection, and anti-cheat bypass are not included.
- Android refresh rate and in-game FPS depend on the phone, firmware, game version, and official game settings. An app cannot force unsupported 120 FPS.
- The APK produced by this workflow is a **debug APK**, not a Play Store release build.
