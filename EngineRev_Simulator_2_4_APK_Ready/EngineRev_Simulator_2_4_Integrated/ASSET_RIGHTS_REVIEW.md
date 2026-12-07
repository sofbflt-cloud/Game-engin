# Repository asset and rights review

Source inspected: https://github.com/sofbflt-cloud/Engin (main branch).

## Included in the Android integration
- `Vehicles_Machines_Free_40_v1.zip`: only the 40 OGG alternatives are extracted at first run. The archive README states personal and commercial game/video/app use is allowed, credit is not required, and standalone resale/redistribution is prohibited. The license note is saved into the app-private extracted folder.
- Four root GLBs are used by the SceneView remote preview: car engine, marine diesel engine, turbocharger, inline-six diesel engine. The app loads them directly from raw GitHub URLs.

## Kept out of runtime playback
- `VehicleNoiseSynthesizer-main.zip`: source code has MIT license. Its sample car audio credits “Streiter_V12” from “Street Shift Game”; the repository's own license file does not establish a separate permission for those sound recordings, so they are not used.
- `com.unity.cloud.gltfast-main.zip`: Unity package, not required by the Android app. Android rendering uses SceneView.
- `asset-commons-main.zip`: developer tooling rather than game assets.
- `Unity-Vehicle-Library.zip` and `free-3d-models-main.zip`: predominantly catalog/readme/category documentation in the archived copies inspected, not a set of ready-to-bundle local game meshes.

## Model license warning
`ASSET-LICENSES.md` in the repository states that the individual licenses for root Engine-X GLB/FBX files and several archives still need checking. The GLB previews are wired for the developer's project, but a commercial release should not ship these model files until their author/source terms are confirmed.

## Format findings
- The free sampler metadata lists 44,100 Hz, stereo, and the audio pack README describes its WAV alternatives as 16-bit. It is not the separately described 48 kHz / 24-bit 162-loop pack.
- `car-engine.fbx.txt` and `v8-engine.fbx.txt` begin with the `Kaydara FBX Binary` header. The `.txt` suffix is misleading; SceneView's Android GLB path does not display FBX directly, so convert these to GLB for the app viewer.
- The inspected free sampler contains 40 distinct sound selections with OGG and WAV as alternative formats (80 files total), not 162 distinct RPM loops.
