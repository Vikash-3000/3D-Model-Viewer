# 📦 Model Studio — Multi-Model 3D Workspace for Android

[![Kotlin](https://img.shields.io/badge/Language-Kotlin-blue.svg)](https://kotlinlang.org/)
[![UI Toolkit](https://img.shields.io/badge/UI-Jetpack%20Compose%20(Material%203)-brightgreen.svg)](https://developer.android.com/jetpack/compose)
[![3D Engine](https://img.shields.io/badge/3D%20Engine-SceneView%20%2F%20Google%20Filament-orange.svg)](https://github.com/SceneView/sceneview-android)
[![Min SDK](https://img.shields.io/badge/Min%20SDK-24%20(Android%207.0)-blue.svg)](https://developer.android.com/about/versions/nougat)

A single-Activity Android application built for the **Infusory Future Tech Labs** technical screening task. It loads and renders up to **5 GLB 3D models** simultaneously on screen, where each model sits inside an independent, floating window container that can be moved, resized, interacted with, and labeled.

---

## 📸 Overview & Features

### 1. 🖼️ Single-Activity Canvas (`MainActivity.kt`)
- Built entirely within one `ComponentActivity` using Jetpack Compose and Material 3.
- No Fragments or secondary activities; everything operates on a unified canvas workspace.

### 2. 🧊 Multi-Model Support (Up to 5 Models Concurrently)
- Bundles `.glb` 3D assets in `app/src/main/assets/models/`.
- Features an **"Add Model"** bottom sheet picker that tracks active models (e.g., `3/5 Models`).
- Tapping any window automatically brings it to the top of the z-stack (`onFocus`).

### 3. 🎯 Strict Mode Isolation (Two Modes Never Mix)
Each floating model window has three always-visible action buttons (Interaction Toggle, Label Toggle, Close):

| Feature / Mode | 🛠️ LAYOUT Mode (Default) | 🕹️ 3D INTERACT Mode |
| :--- | :--- | :--- |
| **1-Finger Drag** | Moves window container across the screen smoothly | Orbits / rotates the 3D model |
| **2-Finger Pinch** | Resizes window container (3D viewport scales) | Zooms 3D content in and out |
| **Container Motion** | Enabled (GPU-accelerated offset positioning) | Locked (Container stays fixed) |
| **3D Camera** | Disabled (`cameraManipulator = null`) | Active (`rememberCameraManipulator()`) |

### 4. 🏷️ Real-Time World-Space Labels
- **GLB JSON Chunk Parser (`GlbLabelParser.kt`):** Extracts node `name`, `extras.prop` text, and local translations from GLB v2 headers.
- **3D Hierarchy Resolution:** Resolves node entities in Filament's `ModelNode` tree and parent matrix transforms to obtain exact 3D world coordinates.
- **Per-Frame Projection:** Projects 3D world points through `cameraNode.worldToScreenPoint(...)` on every presented frame (`onFrame`), keeping labels glued to parts during rotation/zoom.
- **Visual Connectors:** Renders dashed 2D lines on a Compose `Canvas` connecting 3D part anchors to styled text label badges.

---

## ⚡ Performance Optimizations for Low-End Devices

Performance is the most critical requirement. The following engineering choices ensure smooth execution (target **>=30 FPS** on 2–3 GB RAM devices):

1. **Shared Process-Wide Filament Engine:**
   - A single `Engine` and `ModelLoader` instance are hoisted at the root `ModelStudioScreen` level and shared across all 5 model windows.
   - Prevents allocation of multiple OpenGL contexts, saving massive amounts of RAM and GPU VRAM.
2. **GPU Layer Offset Positioning:**
   - Window movement uses `Modifier.offset { IntOffset(x.roundToInt(), y.roundToInt()) }`, updating RenderNode matrices directly without triggering Compose layout re-measurement or native surface swapchain rebuilds.
3. **On-Demand Frame Rate Policy:**
   - Leverages `FrameRatePolicy.OnDemand()` in SceneView to park rendering loops when models are static, keeping CPU/GPU temperature low and preserving battery life.
4. **Immediate VRAM Cleanup on Close:**
   - Closing a window disposes its composition and calls `modelLoader.destroyModel(instance.model)` to instantly release GPU textures and vertex buffers.
5. **Viewport Clamping:**
   - Windows are clamped within screen bounds so containers cannot be lost off-screen.

---

## 🛠️ 3D Library Choice & Rationale

- **Chosen Library:** `io.github.sceneview:sceneview:4.83.0` (backed by **Google Filament**).
- **Rationale:** Google Filament is a lightweight, physically-based rendering (PBR) engine designed specifically for mobile devices. It delivers high rendering fidelity with minimal memory overhead compared to game engines like Unity, making it ideal for rendering multiple models concurrently on low-end Android hardware.

---

## 🏗️ Project Structure
