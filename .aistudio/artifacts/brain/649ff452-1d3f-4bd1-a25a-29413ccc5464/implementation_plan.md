# NovaCut AI: Professional Tablet Video Studio & Motion Engine

NovaCut AI is a high-performance Android tablet video editing and motion graphics workstation built with Jetpack Compose. Tailored exclusively for tablet creators, it features a professional multi-pane studio layout: a large-format canvas monitor, a full-width multi-track timeline spanning across the wide screen, a dedicated side property & keyframe expression inspector, Google Account authentication via Jetpack Credential Manager, and an autonomous Gemini/Veo AI video agent that analyzes footage, searches live web trends, and intelligently places assets onto the timeline with exact timecode alignment.

---

## User Review & Critical Decisions

> [!IMPORTANT]
> The architectural plan has been tailored specifically for **Tablet Workstation Form Factors** (`Medium` and `Expanded` Window Size Classes, optimized for landscape tablets, foldables in unfolded mode, and Android DeX):

- **Confirmed Decision 1 (Tablet-Only Studio Workspace Architecture)**:
  - Designed exclusively for large screens (tablets 10"–14", Pixel Tablet, Galaxy Tab, and DeX desktop mode).
  - Multi-pane workstation layout:
    - **Top-Left (Monitor)**: Full-resolution Canvas Preview Monitor with transform bounding box, aspect ratio framing (`9:16`, `16:9`, `1:1`, `4:5`, `21:9`), safe area guides, and transport bar.
    - **Top-Right (Docked Inspector)**: Side-by-side Property & Keyframe Inspector, Expression Code Editor, Color Grading Wheels, and AI Director Co-Pilot drawer.
    - **Bottom Span (Master Timeline)**: Full-width horizontal multi-track timeline with collapsible track headers, keyframe diamond tracks, millisecond timecode ruler, zoom controls, and split/trim calipers.
    - **Top Studio Bar**: Project identity, resolution & FPS telemetry, Google Account profile chip, Undo/Redo, and 4K Export button.
- **Confirmed Decision 2 (Google Account Authentication)**:
  - Integration of Jetpack `CredentialManager` (`GetSignInWithGoogleOption`) paired with Firebase Auth for cloud synchronization, user presets, and Gemini Pro feature unlocking.
- **Confirmed Decision 3 (Autonomous Gemini Video Intelligence & Timeline Insertion)**:
  - Multimodal frame and scene understanding powered by `gemini-4-argon`.
  - Search-grounded contextual query engine using `gemini-3.8-flash` (with Google Search grounding).
  - Intelligent Timeline Director: Automatically analyzes user intent or video context, searches or generates matching assets (Veo B-roll, royalty-free audio, dynamic text callouts, sound effects), and automatically calculates and inserts them onto the timeline at precise timecodes (`startTimeMs`, `durationMs`).
- **Confirmed Decision 4 (After Effects-Grade Unlimited Layering & Keyframe Engine)**:
  - Unlimited hierarchical layer stack (Main Video, B-Roll Overlays, Text & Titles, Vector Shapes, Adjustment Layers, Audio Stems, and VFX Layers).
  - Multi-property keyframe animation engine for Position (X, Y), Scale (X, Y), Rotation (degrees), Opacity (0–100%), Color Tint, Blur, and Volume.
  - Precision interpolation modes: Linear, Ease In, Ease Out, and Bezier / Custom Cubic Easing curves.
  - **Procedural Expression & Coding Power**: Scripted math expressions (e.g., `wiggle(freq, amp)`, `bounce(decay)`, `sin(time * speed) * amplitude`, kinetic beat pulses) enabling parametric motion graphics directly on tablet.

---

## 1. Overview & Core Concept

### What It Does
NovaCut AI delivers a desktop-caliber editing experience directly to Android tablets:
1. **Tablet-Optimized Workstation Canvas**: Simultaneous live preview and in-depth parameter tuning without modal switching or cramped screens.
2. **Infinite Layer & Track Hierarchy**: Unlimited composited tracks with reordering, solo, mute, lock, and opacity blending.
3. **Keyframe & Expression Graph Editor**: Visual timeline diamonds for keyframes, value scrubbing, curve easing selector, and an expression input field for programmatic animation.
4. **Autonomous AI Video Agent**: Prompt the co-pilot (e.g., *"Find trending upbeat phonk and place a drop at second 4.5, and generate a 9:16 Veo neon cityscape B-roll for the middle section"*); the engine analyzes, fetches, and stamps the assets onto the timeline automatically.
5. **Color Grading & Shaders**: Film LUTs (Cyberpunk Neon, Golden Hour, Film Noir, Vivid Pop, Teal & Orange) and per-layer color correction.
6. **Authentication & Cloud Projects**: Google Sign-In with Jetpack Credential Manager for user projects, asset libraries, and Gemini quota management.

### Target Audience & Persona
Professional content creators, video editors, and motion designers using Android tablets for on-the-go high-precision editing.

---

## 2. User Experience & Visual Design

### Tablet Multi-Pane Studio Layout
```
┌────────────────────────────────────────────────────────────────────────────────────────────────────────┐
│ [NovaCut AI Studio]  Project: "Cyberpunk_Reel_01"   [4K 60FPS]   [Undo] [Redo]   [Google Account 👤] [Export]│
├───────────────────────────────────────────────────────────┬────────────────────────────────────────────┤
│                                                           │              INSPECTOR DOCK                │
│                 CANVAS PREVIEW MONITOR                    │  ┌──────────────────────────────────────┐  │
│                                                           │  │ [Layers] [Transform] [Keys] [AI Co]  │  │
│              ┌─────────────────────────────┐              │  ├──────────────────────────────────────┤  │
│              │                             │              │  │ Position X: 1920.0  Y: 1080.0        │  │
│              │    [Real-Time Rendering]    │              │  │ Scale: 100%   Rotation: 0.0°         │  │
│              │      Multi-Aspect Frame     │              │  │ Opacity: 100% (Ease-In-Out)          │  │
│              │   (9:16 / 16:9 / 1:1 / 4:5) │              │  ├──────────────────────────────────────┤  │
│              │                             │              │  │ Expression: wiggle(4, 25)            │  │
│              └─────────────────────────────┘              │  │ [Run Formula] [Presets ▼]            │  │
│                                                           │  ├──────────────────────────────────────┤  │
│   [⏮] [⏪] [ ▶ Play ] [⏩] [⏭]   [Split] [Add Key] 00:04.12│  │ AI Director: "Insert Veo B-Roll"     │  │
├───────────────────────────────────────────────────────────┴────────────────────────────────────────────┤
│                                    FULL-WIDTH TIMELINE DECK                                            │
│ [Zoom -/+] 00:00.00        00:02.00        00:04.00        00:06.00        00:08.00        00:10.00   │
│ ┌───────────────┬────────────────────────────────────────────────────────────────────────────────────┐ │
│ │ [V1] Main Vid │ [ Clip 1: A-Roll Intro ]                [ Clip 2: Interview Close ]                │ │
│ │ [V2] AI B-Roll│                    [ Veo: Neon City ◇------◇ ]                                     │ │
│ │ [T1] Text/Gfx │      [ "NovaCut AI" Text ◇------◇ (wiggle) ]                                       │ │
│ │ [A1] Music    │ [ Royalty-Free Cyber Phonk Waveform ============================================= ] │ │
│ │ [A2] SFX/Whoos│            [ Swoosh SFX ]               [ Glitch Hit ]                             │ │
│ └───────────────┴────────────────────────────────────────────────────────────────────────────────────┘ │
└────────────────────────────────────────────────────────────────────────────────────────────────────────┘
```

### Visual Identity & Theme Tokens
- **Background**: Deep Obsidian `#0B0E14` & Studio Surface `#131822`
- **Primary Accent**: Electric Neon Cyan `#00F0FF`
- **Motion / Keyframe Accent**: Hyper Violet `#8A2BE2` & Neon Amber `#FFB703` (keyframe diamonds)
- **Playback / Live Action**: Hyper Lime `#39FF14`
- **Typography**: Clean monospace timecode (`00:04:12.30`) paired with high-contrast Material 3 typography.

---

## 3. Key Product Decisions & Trade-Offs

- **Dedicated Landscape Tablet Architecture**:
  - *Chosen*: Fixed multi-pane workstation layout utilizing full tablet screen width and height (`BoxWithConstraints` / Row-Column layout optimized for tablets).
  - *Why*: Eliminates cramped scrolling and enables true desktop-style workflows where timeline, preview monitor, and inspector are all accessible simultaneously.
- **Hardware-Accelerated Pure Compose Rendering**:
  - *Chosen*: Custom Compose rendering loop calculating layer transformations, keyframe interpolations, and procedural expressions in pure Kotlin coroutines and math vectors.
  - *Why*: Provides fluid 60fps interactive scrubbing, zero compilation failures, infinite layers, and complete programmatic control over every pixel and transform matrix.
- **Jetpack Credential Manager for Google Sign-In**:
  - *Chosen*: Standard Android Credential Manager (`GetSignInWithGoogleOption`) with Firebase Auth credential linking.
  - *Why*: Modern Android standard with one-tap Google account selection and zero deprecated GoogleSignInClient APIs.
- **Dual-Engine Gemini Architecture**:
  - *Chosen*: Direct REST integration for `veo-3.1-fast-generate-preview`, `gemini-3-pro-image-preview`, `gemini-4-argon` (high thinking), and `gemini-3.8-flash` (search grounding) backed by `BuildConfig.GEMINI_API_KEY`.
  - *Why*: Allows calling cutting-edge models with exact parameters (aspect ratios, 1K/2K/4K image sizes, high thinking configs, and search tools) without waiting for SDK wrappers.

---

## 4. Technical Architecture & Data Strategy

### System Component Architecture

```
┌────────────────────────────────────────────────────────────────────────┐
│                TabletMainActivity & Edge-to-Edge Safe Drawing          │
└───────────────────────────────────┬────────────────────────────────────┘
                                    │
┌───────────────────────────────────▼────────────────────────────────────┐
│                             Auth Gate                                  │
│         (Jetpack CredentialManager + Google Sign-In Screen)            │
└───────────────────────────────────┬────────────────────────────────────┘
                                    │
┌───────────────────────────────────▼────────────────────────────────────┐
│                      TabletVideoEditorViewModel                        │
│  - TimelineState: PlayheadMs, DurationMs, IsPlaying, ZoomLevel         │
│  - LayerStackState: List<EditorLayer> (Infinite layers, ordering)      │
│  - KeyframeEngine: Interpolate(property, timeMs), Evaluate(expression) │
│  - AIDirectorState: Autonomous requests, search results, Veo jobs     │
└───────┬───────────────────────────┬────────────────────────────┬───────┘
        │                           │                            │
┌───────▼──────────────┐   ┌────────▼──────────────┐   ┌─────────▼───────┐
│     Canvas Stage     │   │     Inspector Dock    │   │  Wide Master    │
│ - Multi-Aspect Frame │   │ - Layer Stack Manager │   │  Timeline Deck  │
│ - Layer Transform Box│   │ - Keyframe / Curves   │   │ - Infinite stack│
│ - Real-time Shaders  │   │ - Expression Console  │   │ - Diamond marks │
│ - Motion playback    │   │ - AI Director Panel   │   │ - Scrub caliper │
│                      │   │ - Color LUT Wheel     │   │ - Split / Trim  │
└──────────────────────┘   └───────────────────────┘   └─────────────────┘
                                    │
┌───────────────────────────────────▼────────────────────────────────────┐
│                    Gemini & Veo AI Repository                          │
│  - Veo 3 Video Generator (veo-3.1-fast-generate-preview)               │
│  - Search-Grounded Trends (gemini-3.8-flash + googleSearch)           │
│  - High-Thinking Script & Storyboard (gemini-4-argon, thinking=high)   │
│  - Multimodal Video & Frame Analysis (gemini-4-argon)                  │
│  - Thumbnail / Cover Art Generator (gemini-3-pro-image-preview, 4K)    │
│  - Low-Latency Captions & Hooks (gemini-3.1-flash-lite)                │
└────────────────────────────────────────────────────────────────────────┘
```

### Layer & Keyframe Data Models

```kotlin
// Represents an infinite-stack layer in the project
data class EditorLayer(
    val id: String,
    val name: String,
    val type: LayerType, // VIDEO, B_ROLL, TEXT, AUDIO, GRAPHIC, ADJUSTMENT
    val startMs: Long,
    val durationMs: Long,
    val isVisible: Boolean = true,
    val isLocked: Boolean = false,
    val opacity: Float = 1.0f,
    val blendMode: LayerBlendMode = LayerBlendMode.NORMAL,
    val transform: TransformProperties = TransformProperties(),
    val keyframes: List<KeyframePoint> = emptyList(),
    val expression: String? = null // e.g. "wiggle(4, 15)" or "sin(time * 3) * 20"
)

// Individual keyframe point
data class KeyframePoint(
    val id: String,
    val timeMs: Long,
    val property: AnimatableProperty, // POSITION_X, POSITION_Y, SCALE, ROTATION, OPACITY, BLUR
    val value: Float,
    val easing: EasingCurve = EasingCurve.EASE_IN_OUT // LINEAR, EASE_IN, EASE_OUT, EASE_IN_OUT, BEZIER
)

// Autonomous AI Action executed on the timeline
data class AITimelineAction(
    val actionType: AIActionType, // INSERT_BROLL, INSERT_MUSIC, ADD_CAPTIONS, APPLY_GRADE
    val targetTimeMs: Long,
    val durationMs: Long,
    val assetQueryOrPrompt: String,
    val generatedAssetUrl: String? = null,
    val description: String
)
```
