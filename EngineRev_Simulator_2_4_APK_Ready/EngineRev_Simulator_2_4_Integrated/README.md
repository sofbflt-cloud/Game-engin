# Engine Rev Simulator 2.4 — Repository Assets Integration

This Android/Kotlin project now connects to the user's `sofbflt-cloud/Engin` repository.

## What is integrated

### 3D
- Four GLB files are previewed through SceneView from the repository's raw GitHub URLs:
  - `engine-x-car-engine.glb`
  - `engine-x-marine-diesel-engine.glb`
  - `engine-x-turbocharger.glb`
  - `inline-six-diesel-engine.glb`
- SceneView provides a touch-orbit / pinch-zoom GLB viewer.
- `car-engine.fbx.txt` and `v8-engine.fbx.txt` were byte-checked and have the `Kaydara FBX Binary` header. They are retained as reference assets but not displayed by the GLB viewer; convert them to GLB before runtime use in this app.

### Audio
- On first launch, the app downloads `Vehicles_Machines_Free_40_v1.zip` from the repository.
- It extracts only the 40 OGG files to private app storage, plus `README_LICENSE.txt`.
- WAV alternatives are deliberately not extracted to avoid duplicating the same 40 recordings.
- `SoundPool` is used for one-shot events and ambience loops.
- Existing procedural RPM synthesis remains active; the 40-sound sampler is not 12 engines × 5 RPM layers.
- All 40 OGG sampler entries are listed in the Assets screen. Race start/win, engine start, gear shift, acceleration and tyre-brake effects are wired to available samples.
- The engine catalogue includes the V-Twin motorcycle preset.

## Build requirements
- Android Studio with AGP 8.11.1 support
- JDK 17
- Android SDK Platform 36
- Kotlin 2.2.20
- Gradle 8.13 or a compatible Android Studio Gradle configuration
- Device API 24+ with OpenGL ES 3.0 for 3D models

SceneView 4.18.0 is used because its documented compatibility line supports AGP 8, compileSdk 36, Kotlin 2.2 and JVM 17. Newer SceneView releases have higher toolchain requirements.

## Run
1. Open the project folder in Android Studio.
2. Select JDK 17 as Gradle JDK.
3. Install Android SDK Platform 36.
4. Sync Gradle.
5. Run on a device or emulator. First 3D model/audio use needs internet access.

## Asset behavior / offline
- The sampler archive is downloaded once and unpacked into the app's private files directory.
- If the download fails, procedural engine audio still works; sample previews will be unavailable until retry.
- SceneView loads the GLB URLs over HTTPS. The first model load requires internet.
- The app does not copy 13 MB of original ZIP or duplicate WAV alternatives into the APK.

## Important licensing
- `Vehicles_Machines_Free_40_v1.zip` contains AHTu20's 40-sound sampler. Its embedded README says commercial/personal use in games, videos and apps is allowed; standalone redistribution/resale is prohibited; credit is optional.
- `VehicleNoiseSynthesizer-main.zip` is MIT-licensed code, but its demo car clips are credited to “Streiter_V12” from “Street Shift Game”; no separate audio redistribution grant was verified, so those clips are not included in the app.
- Root Engine-X GLB and FBX assets have no verified asset license in `ASSET-LICENSES.md`. They can be previewed during development, but do not publish a commercial build containing them until their source permissions are confirmed.
- `glTFast` is a Unity package and is not required by this Android app. Android GLB rendering uses SceneView.
- `asset-commons-main.zip`, `free-3d-models-main.zip`, and `Unity-Vehicle-Library.zip` are not runtime Android dependencies.

## Verification limits
Static repository and archive inspection was performed. This environment did not have Android SDK / Gradle installed and could not execute a device build. The source has not been honestly certified as a successful APK build or tested on a physical phone.

## Getting the APK (added)
**Easiest — GitHub Actions:** push this folder to a GitHub repo → Actions tab → "Build APK" → download `EngineRevSimulator-APK` artifact (~5–10 min).
**Local:** install JDK 17 + Android SDK 36 + Gradle 8.13, then run `./build_apk.sh`.
For Play Store releases, replace the CI key with your own keystore (env: KEYSTORE_PATH, KEYSTORE_PASSWORD, KEY_ALIAS, KEY_PASSWORD).
