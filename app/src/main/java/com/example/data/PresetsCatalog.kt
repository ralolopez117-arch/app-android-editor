package com.example.data

import com.example.data.model.AspectRatio
import com.example.data.model.AudioTrackPreset
import com.example.data.model.ColorAdjustment
import com.example.data.model.Keyframe
import com.example.data.model.SpeedCurveType
import com.example.data.model.TemplatePreset
import com.example.data.model.TrackClip
import com.example.data.model.TrackType
import com.example.data.model.TransitionType
import com.example.data.model.VideoFilter
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

object PresetsCatalog {

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val clipListType = Types.newParameterizedType(List::class.java, TrackClip::class.java)
    private val jsonAdapter = moshi.adapter<List<TrackClip>>(clipListType)

    fun serializeClips(clips: List<TrackClip>): String {
        return try {
            jsonAdapter.toJson(clips)
        } catch (e: Exception) {
            "[]"
        }
    }

    fun deserializeClips(json: String): List<TrackClip> {
        return try {
            jsonAdapter.fromJson(json) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    val availableFilters = listOf(
        VideoFilter("normal", "Original", "Basic", listOf(0xFF222222, 0xFF444444)),
        VideoFilter("cyberpunk", "Cyber Neon", "Trending", listOf(0xFF8B5CF6, 0xFF06B6D4)),
        VideoFilter("teal_orange", "Teal & Orange", "Cinematic", listOf(0xFF0D9488, 0xFFF97316)),
        VideoFilter("vintage_90s", "VHS 90s", "Retro", listOf(0xFFEC4899, 0xFFF59E0B)),
        VideoFilter("anime_glow", "Anime Glow", "Aesthetic", listOf(0xFFF472B6, 0xFFC084FC)),
        VideoFilter("moody_film", "Moody Dark", "Cinematic", listOf(0xFF1E293B, 0xFF475569)),
        VideoFilter("emerald", "Emerald Forest", "Nature", listOf(0xFF059669, 0xFF10B981)),
        VideoFilter("monochrome", "B&W High Contrast", "Classic", listOf(0xFF18181B, 0xFFE4E4E7))
    )

    val audioTracks = listOf(
        AudioTrackPreset(
            id = "audio_phonk_1",
            title = "Midnight Drift Velocity",
            artist = "NovaWave FX",
            durationMs = 25000L,
            bpm = 135,
            genre = "Phonk",
            beatOffsetsMs = listOf(500L, 1200L, 1900L, 2600L, 3300L, 4000L, 4700L, 5400L, 6100L, 6800L, 7500L, 8200L, 8900L, 9600L, 10300L)
        ),
        AudioTrackPreset(
            id = "audio_synth_1",
            title = "Neon Skyline 2026",
            artist = "CyberBeats",
            durationMs = 30000L,
            bpm = 120,
            genre = "Synthwave",
            beatOffsetsMs = listOf(1000L, 2000L, 3000L, 4000L, 5000L, 6000L, 7000L, 8000L, 9000L, 10000L, 11000L, 12000L)
        ),
        AudioTrackPreset(
            id = "audio_lofi_1",
            title = "Warm Sunset Coffee",
            artist = "ChillHop Cafe",
            durationMs = 28000L,
            bpm = 85,
            genre = "Lofi",
            beatOffsetsMs = listOf(1400L, 2800L, 4200L, 5600L, 7000L, 8400L, 9800L, 11200L)
        ),
        AudioTrackPreset(
            id = "audio_epic_1",
            title = "Titan Cinematic Riser",
            artist = "Apex Studios",
            durationMs = 20000L,
            bpm = 110,
            genre = "Cinematic",
            beatOffsetsMs = listOf(2000L, 4000L, 6000L, 7500L, 8000L, 8500L, 9000L, 10000L)
        )
    )

    val soundEffects = listOf(
        AudioTrackPreset("sfx_whoosh", "Whip Whoosh Fast", "SFX Pack", 600L, 0, "Transition", emptyList()),
        AudioTrackPreset("sfx_glitch", "Cyber Glitch Hit", "SFX Pack", 800L, 0, "Glitch", emptyList()),
        AudioTrackPreset("sfx_camera", "Pro DSLR Shutter", "SFX Pack", 450L, 0, "Foley", emptyList()),
        AudioTrackPreset("sfx_bass_drop", "Heavy 808 Sub Drop", "SFX Pack", 1500L, 0, "Impact", emptyList()),
        AudioTrackPreset("sfx_pop", "Soft Bubble Pop", "SFX Pack", 300L, 0, "UI", emptyList())
    )

    val captionPresets = listOf(
        "POV: Editing on Android 17",
        "THIS CHANGES EVERYTHING 🔥",
        "Wait for the beat drop... 🎧",
        "Pro color grade tutorial ✨",
        "CapCut & KineMaster in one app 🚀",
        "Ultra 4K 60FPS Export Ready"
    )

    val sampleStickers = listOf("🔥", "⚡", "✨", "🎬", "🚀", "👑", "💯", "🎯", "💎", "⭐", "🎵", "👀")

    fun createDefaultProjectClips(): List<TrackClip> {
        return listOf(
            // Main Video Track: Clip 1 (Sunset vlog)
            TrackClip(
                trackType = TrackType.VIDEO,
                title = "Golden Road Trip",
                startTimeMs = 0L,
                durationMs = 5000L,
                resourceName = "sample_vlog_sunset",
                filterId = "teal_orange",
                colorAdjustment = ColorAdjustment(brightness = 5f, contrast = 15f, saturation = 20f, vignette = 25f),
                transitionIn = TransitionType.FLASH_WHITE
            ),
            // Main Video Track: Clip 2 (Cyber city)
            TrackClip(
                trackType = TrackType.VIDEO,
                title = "Neon Night Ride",
                startTimeMs = 5000L,
                durationMs = 6000L,
                resourceName = "sample_cyber_city",
                filterId = "cyberpunk",
                speed = 1.25f,
                speedCurve = SpeedCurveType.HERO,
                transitionIn = TransitionType.WHIP_LEFT,
                colorAdjustment = ColorAdjustment(contrast = 25f, saturation = 35f, temperature = -10f)
            ),
            // PIP Overlay
            TrackClip(
                trackType = TrackType.OVERLAY,
                title = "B-Roll Zoom Layer",
                startTimeMs = 2500L,
                durationMs = 4000L,
                resourceName = "sample_cyber_city",
                scale = 0.45f,
                posX = 160f,
                posY = -240f,
                opacity = 0.95f,
                keyframes = listOf(
                    Keyframe(timeMs = 2500L, scale = 0.35f, rotation = -5f, opacity = 0f),
                    Keyframe(timeMs = 3000L, scale = 0.45f, rotation = 0f, opacity = 1f),
                    Keyframe(timeMs = 6500L, scale = 0.50f, rotation = 3f, opacity = 0.95f)
                )
            ),
            // Audio Track
            TrackClip(
                trackType = TrackType.AUDIO,
                title = "Midnight Drift Velocity",
                startTimeMs = 0L,
                durationMs = 11000L,
                volume = 0.85f,
                fadeInMs = 600L,
                fadeOutMs = 800L
            ),
            // Viral Captions / Text Track
            TrackClip(
                trackType = TrackType.TEXT,
                title = "Viral Hook Caption",
                startTimeMs = 800L,
                durationMs = 3500L,
                textCaption = "POV: When the edit hits DIFFERENT 🔥",
                textColor = 0xFFFACC15,
                textStyle = "VIRAL_BOUNCE",
                scale = 1.15f,
                posY = 320f
            ),
            TrackClip(
                trackType = TrackType.TEXT,
                title = "Next Scene Caption",
                startTimeMs = 5200L,
                durationMs = 4000L,
                textCaption = "Speed ramp + Neon LUT applied ⚡",
                textColor = 0xFF67E8F9,
                textStyle = "GLOW_NEON",
                scale = 1.1f,
                posY = 320f
            ),
            // GFX Sticker
            TrackClip(
                trackType = TrackType.STICKER,
                title = "Fire Reaction",
                startTimeMs = 1200L,
                durationMs = 2800L,
                stickerEmoji = "🔥",
                posX = -200f,
                posY = -340f,
                scale = 1.4f
            )
        )
    }

    val sampleTemplates = listOf(
        TemplatePreset(
            id = "template_velocity_reel",
            title = "TikTok Velocity Beat Sync",
            category = "Trending",
            aspectRatio = AspectRatio.NINE_SIXTEEN,
            durationMs = 12000L,
            description = "Auto-synced cuts with high-speed ramps and flash white transitions on every snare beat.",
            thumbnailRes = "sample_cyber_city",
            initialClips = createDefaultProjectClips()
        ),
        TemplatePreset(
            id = "template_cinematic_vlog",
            title = "Cinematic Travel Montage",
            category = "Vlog & Reels",
            aspectRatio = AspectRatio.NINE_SIXTEEN,
            durationMs = 15000L,
            description = "Warm golden hour color grade with slow motion b-roll and elegant typography.",
            thumbnailRes = "sample_vlog_sunset",
            initialClips = createDefaultProjectClips()
        ),
        TemplatePreset(
            id = "template_yt_widescreen",
            title = "YouTube 4K Intro Master",
            category = "YouTube",
            aspectRatio = AspectRatio.SIXTEEN_NINE,
            durationMs = 10000L,
            description = "Wide 16:9 format with lower thirds, smooth cross dissolves and stereo audio ducking.",
            thumbnailRes = "sample_vlog_sunset",
            initialClips = createDefaultProjectClips()
        )
    )
}
