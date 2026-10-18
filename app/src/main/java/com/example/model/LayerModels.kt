package com.example.model

import androidx.compose.ui.graphics.Color

enum class LayerType(val label: String) {
    VIDEO("Main Video"),
    B_ROLL("Veo B-Roll"),
    TEXT("Kinetic Text"),
    AUDIO("Audio Track"),
    GRAPHIC("Sticker / Gfx"),
    ADJUSTMENT("Color LUT / VFX")
}

enum class LayerBlendMode {
    NORMAL,
    SCREEN,
    MULTIPLY,
    OVERLAY,
    ADD
}

enum class AnimatableProperty(val displayName: String, val defaultValue: Float, val min: Float, val max: Float) {
    POSITION_X("Position X", 0f, -1000f, 1000f),
    POSITION_Y("Position Y", 0f, -1000f, 1000f),
    SCALE("Scale", 1.0f, 0.1f, 5.0f),
    ROTATION("Rotation", 0f, -360f, 360f),
    OPACITY("Opacity", 1.0f, 0.0f, 1.0f),
    BLUR("Blur", 0f, 0f, 50f),
    TINT_INTENSITY("Tint", 0f, 0f, 1.0f),
    VOLUME("Audio Volume", 1.0f, 0.0f, 2.0f)
}

enum class EasingCurve(val label: String) {
    LINEAR("Linear"),
    EASE_IN("Ease In"),
    EASE_OUT("Ease Out"),
    EASE_IN_OUT("Ease In Out"),
    BOUNCE("Bounce"),
    ELASTIC("Elastic")
}

data class KeyframePoint(
    val id: String,
    val timeMs: Long,
    val property: AnimatableProperty,
    val value: Float,
    val easing: EasingCurve = EasingCurve.EASE_IN_OUT
)

data class TransformProperties(
    val posX: Float = 0f,
    val posY: Float = 0f,
    val scaleX: Float = 1.0f,
    val scaleY: Float = 1.0f,
    val rotation: Float = 0f,
    val opacity: Float = 1.0f,
    val anchorX: Float = 0.5f,
    val anchorY: Float = 0.5f
)

enum class LutPreset(val displayName: String, val primaryColor: Color) {
    NONE("Natural (Rec.709)", Color(0xFF64748B)),
    CYBERPUNK("Cyberpunk Neon", Color(0xFF00F0FF)),
    GOLDEN_HOUR("Golden Hour Glow", Color(0xFFFFB703)),
    FILM_NOIR("Film Noir Contrast", Color(0xFF94A3B8)),
    VIVID_POP("Vivid Social Pop", Color(0xFFFF2A6D)),
    TEAL_ORANGE("Hollywood Teal & Orange", Color(0xFF06B6D4))
}

data class ColorGradeSettings(
    val lut: LutPreset = LutPreset.NONE,
    val brightness: Float = 0f,    // -100..100
    val contrast: Float = 0f,      // -100..100
    val saturation: Float = 0f,    // -100..100
    val temperature: Float = 0f,   // -100..100
    val vignette: Float = 0f       // 0..100
)

data class EditorLayer(
    val id: String,
    val name: String,
    val type: LayerType,
    val startMs: Long,
    val durationMs: Long,
    val isVisible: Boolean = true,
    val isLocked: Boolean = false,
    val isMuted: Boolean = false,
    val volume: Float = 1.0f,
    val blendMode: LayerBlendMode = LayerBlendMode.NORMAL,
    val transform: TransformProperties = TransformProperties(),
    val keyframes: List<KeyframePoint> = emptyList(),
    val expression: String? = null,
    val customText: String = "",
    val colorGrade: ColorGradeSettings = ColorGradeSettings(),
    val previewTint: Color = Color.Transparent,
    val mediaUri: String? = null
)

enum class CanvasAspectRatio(val label: String, val ratio: Float, val subtitle: String) {
    NINE_SIXTEEN("9:16", 9f / 16f, "TikTok / Shorts / Reels"),
    SIXTEEN_NINE("16:9", 16f / 9f, "YouTube Landscape / Widescreen"),
    ONE_ONE("1:1", 1f, "Instagram Feed Square"),
    FOUR_FIVE("4:5", 4f / 5f, "Social Portrait Feed"),
    TWENTY_ONE_NINE("21:9", 21f / 9f, "Anamorphic Cinematic")
}

data class AuthUser(
    val uid: String,
    val displayName: String,
    val email: String,
    val photoUrl: String? = null,
    val isProSubscriber: Boolean = true,
    val cloudProjectsCount: Int = 4
)
