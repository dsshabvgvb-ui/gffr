package com.example.model

import androidx.annotation.DrawableRes
import com.example.R

enum class AspectRatioType(val label: String, val ratio: Float, val platformHint: String) {
    RATIO_9_16("9:16", 9f / 16f, "TikTok / Reels"),
    RATIO_16_9("16:9", 16f / 9f, "YouTube"),
    RATIO_1_1("1:1", 1f, "Instagram"),
    RATIO_4_5("4:5", 4f / 5f, "Feed"),
    RATIO_235_1("2.35:1", 2.35f, "Cinema")
}

enum class TransitionType(val displayName: String) {
    NONE("None"),
    DISSOLVE("Dissolve"),
    FADE_BLACK("Fade Black"),
    ZOOM_IN("Zoom In"),
    WHIP_PAN("Whip Pan"),
    GLITCH("Glitch"),
    FLASH_WHITE("Flash"),
    SLICE("Slice")
}

enum class FilterPreset(val displayName: String, val brightness: Float, val contrast: Float, val saturation: Float) {
    ORIGINAL("Original", 1f, 1f, 1f),
    CINEMA_MOODY("Cinema", 0.95f, 1.25f, 1.15f),
    CYBERPUNK("Cyberpunk", 1.1f, 1.35f, 1.4f),
    VINTAGE_VHS("Vintage 90s", 1.05f, 0.9f, 0.85f),
    GOLDEN_HOUR("Golden", 1.12f, 1.1f, 1.3f),
    NOIR_BNW("Noir B&W", 1f, 1.4f, 0f),
    VIBRANT_POP("Vibrant", 1.08f, 1.2f, 1.5f),
    FRESH_TEAL("Teal & Orange", 1.02f, 1.3f, 1.25f)
}

enum class EffectPreset(val displayName: String) {
    NONE("None"),
    GLITCH_RGB("Glitch RGB"),
    VHS_SCANLINES("VHS Retro"),
    NEON_AURA("Neon Aura"),
    OPTICAL_GLOW("Soft Glow"),
    ZOOM_PULSE("3D Pulse"),
    BEAT_SHAKE("Beat Shake"),
    FILM_GRAIN("Film Grain")
}

enum class SpeedCurvePreset(val displayName: String, val speedValues: List<Float>) {
    NORMAL("Normal 1.0x", listOf(1.0f, 1.0f, 1.0f, 1.0f)),
    MONTAGE("Montage", listOf(0.3f, 2.5f, 0.4f, 3.0f)),
    HERO("Hero Velocity", listOf(3.0f, 0.2f, 0.2f, 2.8f)),
    BULLET("Bullet Time", listOf(1.0f, 0.1f, 0.1f, 1.0f)),
    FLASH_IN("Flash In", listOf(5.0f, 1.2f, 0.5f, 1.0f)),
    JUMP_CUT("Jump Cut", listOf(0.4f, 4.0f, 0.4f, 4.0f))
}

enum class ClipAnimation(val displayName: String) {
    NONE("None"),
    FADE_IN("Fade In"),
    ZOOM_IN("Zoom In"),
    SLIDE_RIGHT("Slide Right"),
    SPIN("Spin In"),
    SHAKE("Shake"),
    WAVE("Wave")
}

data class VideoClipItem(
    val id: String,
    @DrawableRes val drawableRes: Int,
    val title: String,
    val durationMs: Long = 4000L,
    val startTrimMs: Long = 0L,
    val endTrimMs: Long = 4000L,
    val speed: Float = 1.0f,
    val speedCurve: SpeedCurvePreset = SpeedCurvePreset.NORMAL,
    val volume: Float = 1.0f,
    val filter: FilterPreset = FilterPreset.ORIGINAL,
    val effect: EffectPreset = EffectPreset.NONE,
    val transition: TransitionType = TransitionType.NONE,
    val transitionDurationMs: Long = 500L,
    val animationIn: ClipAnimation = ClipAnimation.NONE,
    val animationOut: ClipAnimation = ClipAnimation.NONE,
    val isMuted: Boolean = false,
    val isReversed: Boolean = false,
    val isBackgroundRemoved: Boolean = false,
    val rotationAngle: Float = 0f,
    val scaleFactor: Float = 1.0f,
    val brightnessAdj: Float = 0f, // -0.5 to 0.5
    val contrastAdj: Float = 0f,   // -0.5 to 0.5
    val saturationAdj: Float = 0f  // -0.5 to 0.5
) {
    val effectiveDurationMs: Long
        get() = ((endTrimMs - startTrimMs) / speed).toLong().coerceAtLeast(100L)
}

data class AudioTrackItem(
    val id: String,
    val title: String,
    val artist: String,
    val durationMs: Long,
    val startOffsetMs: Long = 0L,
    val volume: Float = 1.0f,
    val isVoiceover: Boolean = false,
    val voiceEffect: String = "Normal",
    val waveformPoints: List<Float> = listOf(0.3f, 0.7f, 0.9f, 0.4f, 0.8f, 0.6f, 0.95f, 0.5f, 0.7f, 0.85f, 0.4f, 0.9f)
)

data class TextOverlayItem(
    val id: String,
    val text: String,
    val fontStyle: String = "CapCut Bold",
    val textColorHex: String = "#FFFFFF",
    val backgroundColorHex: String? = null,
    val hasGlow: Boolean = false,
    val startMs: Long = 0L,
    val durationMs: Long = 3000L,
    val posXFraction: Float = 0.5f, // 0.0 to 1.0
    val posYFraction: Float = 0.75f,
    val scale: Float = 1.0f,
    val animation: ClipAnimation = ClipAnimation.FADE_IN,
    val isAutoCaption: Boolean = false
)

data class StickerOverlayItem(
    val id: String,
    val name: String,
    val symbolOrEmoji: String,
    val startMs: Long = 0L,
    val durationMs: Long = 3000L,
    val posXFraction: Float = 0.5f,
    val posYFraction: Float = 0.35f,
    val scale: Float = 1.0f,
    val rotation: Float = 0f
)

data class KeyframePoint(
    val timeMs: Long,
    val posX: Float = 0.5f,
    val posY: Float = 0.5f,
    val scale: Float = 1.0f,
    val rotation: Float = 0f,
    val opacity: Float = 1.0f
)

data class TemplateItem(
    val id: String,
    val title: String,
    val creator: String,
    val playsCount: String,
    val durationSec: Int,
    val category: String,
    val musicName: String,
    @DrawableRes val coverDrawableRes: Int,
    val clipsCount: Int = 3
)
