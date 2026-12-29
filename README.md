# Model Studio — 3D Model Viewer Assignment

A single-Activity Kotlin + Jetpack Compose application built for the Infusory Future Tech Labs Android Developer Screening Task.
It loads and displays up to five 3D GLB models on screen simultaneously, where each model sits in an independent container that can be moved, resized, interacted with, and labeled.

---

## Technical Stack & Requirements

- **Language:** Kotlin
- **UI Toolkit:** Jetpack Compose (Material 3)
- **3D Engine / Library:** SceneView 4.83.0 (Google Filament engine underneath)
- **Minimum SDK:** 24 (Android 7.0)
- **Build System:** Gradle 9.4.1 (Android Gradle Plugin 9.2.1)

---

## Features Implemented

### 1. Single Activity Canvas (`MainActivity.kt`)
- The entire app runs inside `MainActivity` with zero Fragments or secondary screens.
- All floating model containers sit on a single Compose canvas (`ModelStudioScreen`).

### 2. Multi-Model Support & Loading
- Bundled `.glb` models located in `app/src/main/assets/models/`.
- "Add Model" bottom sheet allows opening up to 5 models simultaneously onto the workspace.
- Tapping a window brings it to the top of the z-order stack (`onFocus`).

### 3. Dual Gesture Modes (Strictly Isolated — Never Mixed)
Each window features three always-visible top bar action buttons (Interaction Toggle, Label Toggle, Close):

- **Normal Mode (Layout):**
  - **1-Finger Drag:** Moves the model container across the screen.
  - **2-Finger Pinch:** Resizes the model container (3D content scales automatically).
  - *Camera controls disabled* (`cameraManipulator = null`) so 3D model rotation/zoom never mixes with container movement.
- **Interaction Mode:**
  - **1-Finger Drag:** Rotates (orbits) the 3D model in place.
  - **2-Finger Pinch:** Zooms the 3D model in and out.
  - *Container movement disabled* so the container stays locked on screen.

### 4. World-Space Part Labels
- **GLB JSON Chunk Parser (`GlbLabelParser.kt`):** Parses the initial JSON header of GLB v2 files to extract `nodes[].extras.prop` label text, node names, and local translations.
- **3D World Position Resolution:** Matches GLB node entities in Filament's `ModelNode` tree and resolves parent transform hierarchies to calculate exact 3D world coordinates.
- **Real-Time Camera Projection:** Projects 3D world points through `cameraNode.worldToScreenPoint(...)` on every rendered frame (`onFrame`).
- **Visual Connectors & Badges:** Draws dashed connector lines on a 2D Compose `Canvas` from the 3D part anchor point to styled 2D text label badges.

---

## Performance Optimizations

1. **Hoisted Shared Filament Engine & Loader:**
   - A single process-wide Filament `Engine` and `ModelLoader` are created at `ModelStudioScreen` level and shared across all 5 model windows.
   - Eliminates duplicate OpenGL contexts and reduces GPU VRAM consumption significantly.

2. **Immediate GPU Resource Deallocation on Close:**
   - Closing a model window removes it from composition and triggers `rememberModelInstance` cleanup, calling `modelLoader.destroyModel(instance.model)` to immediately free GPU textures and vertex buffers.

3. **On-Demand Frame Rate Policy:**
   - Utilizes `FrameRatePolicy.OnDemand()` in SceneView to park the render loop when models are static, preventing battery drain and CPU overheating on low-end devices.

4. **Viewport-Bound Clamping:**
   - Floating windows are clamped to screen dimensions to prevent models from disappearing off-screen.

---

## 3D Library Choice & Rationale

**Chosen Library:** SceneView 4.83.0 (backed by Google Filament).
- **Why Filament/SceneView:** Google Filament is a lightweight, physically-based rendering (PBR) engine designed specifically for mobile platforms. It offers exceptional rendering quality with minimal overhead on lower-end mobile GPUs compared to heavier game engines like Unity.

---

## Build & Run Instructions

1. Open the project folder in Android Studio.
2. Allow Gradle sync to complete.
3. Build & assemble debug or release APKs:
   - Debug: `gradle :app:assembleDebug` (APK: `app/build/outputs/apk/debug/app-debug.apk`)
   - Release: `gradle :app:assembleRelease`

---

## Test Matrix & Devices Tested

- **Baseline Testing Device:** Android API 24+ baseline / Low-RAM 2-3 GB target emulator.
- **Modern Device:** Android API 35 modern hardware.
- **Scenarios Validated:**
  - 5 models loaded concurrently maintaining smooth >=30 FPS.
  - Gesture isolation in Normal vs Interaction mode.
  - Real-time label projection during 3D camera rotation and zoom.
  - Repeated opening and closing of models to verify memory stability.
