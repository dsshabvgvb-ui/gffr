package com.example.data

import com.example.R
import com.example.model.*

object SampleDataProvider {

    fun getInitialClips(): List<VideoClipItem> {
        return listOf(
            VideoClipItem(
                id = "clip_1",
                drawableRes = R.drawable.img_project_thumb_1,
                title = "Cyberpunk Night Drive",
                durationMs = 4000L,
                startTrimMs = 0L,
                endTrimMs = 4000L,
                speed = 1.0f,
                filter = FilterPreset.CYBERPUNK,
                effect = EffectPreset.NONE,
                transition = TransitionType.DISSOLVE,
                transitionDurationMs = 600L
            ),
            VideoClipItem(
                id = "clip_2",
                drawableRes = R.drawable.img_project_thumb_2,
                title = "Tropical Sunset Aerial",
                durationMs = 4500L,
                startTrimMs = 0L,
                endTrimMs = 4500L,
                speed = 1.0f,
                filter = FilterPreset.GOLDEN_HOUR,
                effect = EffectPreset.OPTICAL_GLOW,
                transition = TransitionType.ZOOM_IN,
                transitionDurationMs = 500L
            ),
            VideoClipItem(
                id = "clip_3",
                drawableRes = R.drawable.img_project_thumb_3,
                title = "Urban Street Dance",
                durationMs = 3500L,
                startTrimMs = 0L,
                endTrimMs = 3500L,
                speed = 1.0f,
                speedCurve = SpeedCurvePreset.HERO,
                filter = FilterPreset.VIBRANT_POP,
                effect = EffectPreset.GLITCH_RGB,
                transition = TransitionType.NONE
            )
        )
    }

    fun getInitialAudioTracks(): List<AudioTrackItem> {
        return listOf(
            AudioTrackItem(
                id = "audio_1",
                title = "Neon Drift (VIP Remix)",
                artist = "CapCut Trending Beat",
                durationMs = 12000L,
                startOffsetMs = 0L,
                volume = 0.9f,
                waveformPoints = listOf(
                    0.2f, 0.4f, 0.7f, 0.9f, 0.6f, 0.85f, 0.3f, 0.75f, 1.0f, 0.8f, 0.6f, 0.9f,
                    0.4f, 0.7f, 0.95f, 0.8f, 0.5f, 0.9f, 0.3f, 0.6f, 0.8f, 1.0f, 0.7f, 0.4f
                )
            )
        )
    }

    fun getInitialTextOverlays(): List<TextOverlayItem> {
        return listOf(
            TextOverlayItem(
                id = "text_1",
                text = "NEON VIBES ⚡",
                fontStyle = "CapCut Bold",
                textColorHex = "#00E5FF",
                hasGlow = true,
                startMs = 500L,
                durationMs = 3000L,
                posYFraction = 0.78f,
                scale = 1.15f,
                animation = ClipAnimation.ZOOM_IN,
                isAutoCaption = false
            ),
            TextOverlayItem(
                id = "text_2",
                text = "[Auto-Caption] Golden Hour Aerial View",
                fontStyle = "Subtitles Clean",
                textColorHex = "#FFFFFF",
                backgroundColorHex = "#99000000",
                startMs = 4200L,
                durationMs = 3800L,
                posYFraction = 0.82f,
                scale = 0.95f,
                animation = ClipAnimation.FADE_IN,
                isAutoCaption = true
            )
        )
    }

    fun getInitialStickers(): List<StickerOverlayItem> {
        return listOf(
            StickerOverlayItem(
                id = "sticker_1",
                name = "Fire",
                symbolOrEmoji = "🔥",
                startMs = 1000L,
                durationMs = 2500L,
                posXFraction = 0.8f,
                posYFraction = 0.22f,
                scale = 1.2f
            ),
            StickerOverlayItem(
                id = "sticker_2",
                name = "Sparkles",
                symbolOrEmoji = "✨",
                startMs = 4500L,
                durationMs = 3000L,
                posXFraction = 0.2f,
                posYFraction = 0.25f,
                scale = 1.0f
            )
        )
    }

    fun getTrendingTemplates(): List<TemplateItem> {
        return listOf(
            TemplateItem(
                id = "tpl_1",
                title = "Velocity Beat Sync 2026",
                creator = "AlexVFX",
                playsCount = "12.4M",
                durationSec = 14,
                category = "Velocity",
                musicName = "Phonk Drift - Kordhell",
                coverDrawableRes = R.drawable.img_template_cover,
                clipsCount = 4
            ),
            TemplateItem(
                id = "tpl_2",
                title = "Cinematic 4K Travel Reel",
                creator = "LunaVisuals",
                playsCount = "8.9M",
                durationSec = 18,
                category = "Cinematic",
                musicName = "Golden Horizons - Chillwave",
                coverDrawableRes = R.drawable.img_project_thumb_2,
                clipsCount = 5
            ),
            TemplateItem(
                id = "tpl_3",
                title = "Cyber Glitch Aesthetic",
                creator = "NeonCreator",
                playsCount = "6.1M",
                durationSec = 10,
                category = "Glitch",
                musicName = "Synthwave 84 - RetroBeat",
                coverDrawableRes = R.drawable.img_project_thumb_1,
                clipsCount = 3
            ),
            TemplateItem(
                id = "tpl_4",
                title = "Urban Rhythm Dance Drop",
                creator = "DanceMovesPro",
                playsCount = "15.2M",
                durationSec = 12,
                category = "Beat Sync",
                musicName = "Bass Drop Heavy - DJ Remix",
                coverDrawableRes = R.drawable.img_project_thumb_3,
                clipsCount = 6
            )
        )
    }

    fun getStockMusicLibrary(): List<AudioTrackItem> {
        return listOf(
            AudioTrackItem(
                id = "music_1",
                title = "Midnight Drive (Phonk Beat)",
                artist = "Tokyo Nights",
                durationMs = 15000L,
                volume = 1.0f
            ),
            AudioTrackItem(
                id = "music_2",
                title = "Tropical Sunset Chillwave",
                artist = "Summer Breeze",
                durationMs = 20000L,
                volume = 0.9f
            ),
            AudioTrackItem(
                id = "music_3",
                title = "Cyberpunk Pulse 140BPM",
                artist = "Glitch Lab",
                durationMs = 14000L,
                volume = 1.0f
            ),
            AudioTrackItem(
                id = "music_4",
                title = "Aesthetic Lofi HipHop",
                artist = "Coffee Beats",
                durationMs = 22000L,
                volume = 0.85f
            ),
            AudioTrackItem(
                id = "music_5",
                title = "Hyper Velocity Bass Drop",
                artist = "Trap Master",
                durationMs = 12000L,
                volume = 1.0f
            )
        )
    }

    fun getSoundEffects(): List<AudioTrackItem> {
        return listOf(
            AudioTrackItem(id = "sfx_1", title = "Fast Whoosh Transition", artist = "SFX Pro", durationMs = 800L, isVoiceover = false),
            AudioTrackItem(id = "sfx_2", title = "Glitch Electric Zap", artist = "SFX Pro", durationMs = 1200L, isVoiceover = false),
            AudioTrackItem(id = "sfx_3", title = "Cinematic Bass Boom", artist = "SFX Pro", durationMs = 2000L, isVoiceover = false),
            AudioTrackItem(id = "sfx_4", title = "Camera Shutter Click", artist = "SFX Pro", durationMs = 500L, isVoiceover = false),
            AudioTrackItem(id = "sfx_5", title = "Retro Bell Ding", artist = "SFX Pro", durationMs = 900L, isVoiceover = false)
        )
    }

    fun getStockMediaLibrary(): List<Pair<String, Int>> {
        return listOf(
            "Cyberpunk Night City" to R.drawable.img_project_thumb_1,
            "Tropical Ocean Beach" to R.drawable.img_project_thumb_2,
            "Urban Street Dance" to R.drawable.img_project_thumb_3,
            "Aesthetic Neon Portrait" to R.drawable.img_template_cover
        )
    }
}
