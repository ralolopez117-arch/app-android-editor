package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

enum class AspectRatio(val label: String, val ratio: Float, val platformHint: String) {
    NINE_SIXTEEN("9:16", 9f / 16f, "TikTok • Reels • Shorts"),
    SIXTEEN_NINE("16:9", 16f / 9f, "YouTube • Widescreen"),
    ONE_ONE("1:1", 1f, "Instagram Feed"),
    FOUR_FIVE("4:5", 4f / 5f, "Portrait Feed"),
    TWENTYONE_NINE("21:9", 21f / 9f, "Cinematic Anamorphic")
}

enum class ExportResolution(val label: String, val width: Int, val height: Int, val badge: String) {
    HD_720P("720p HD", 1280, 720, "Fast"),
    FHD_1080P("1080p FHD", 1920, 1080, "Recommended"),
    QHD_2K("2K QHD", 2560, 1440, "Pro"),
    UHD_4K("4K Ultra HD", 3840, 2160, "Ultra HQ")
}

enum class ExportFps(val label: String, val value: Int) {
    FPS_24("24 fps (Cinematic)", 24),
    FPS_30("30 fps (Standard)", 30),
    FPS_60("60 fps (Smooth)", 60)
}

enum class TrackType(val label: String, val iconName: String) {
    VIDEO("Main Track", "videocam"),
    OVERLAY("PIP / Layer", "layers"),
    AUDIO("Audio / Music", "music_note"),
    TEXT("Captions & Text", "title"),
    EFFECT("Visual FX", "auto_awesome"),
    STICKER("Sticker / GFX", "emoji_emotions")
}

enum class TransitionType(val label: String, val description: String) {
    NONE("None", "Direct cut"),
    FLASH_WHITE("Flash White", "High-energy flash"),
    FADE_BLACK("Fade Black", "Smooth cinematic fade"),
    ZOOM_IN("Zoom In", "Dynamic push into scene"),
    ZOOM_OUT("Zoom Out", "Smooth pull back"),
    WHIP_LEFT("Whip Left", "Fast action blur transition"),
    WHIP_RIGHT("Whip Right", "Fast pan transition"),
    GLITCH_DISPLACE("Glitch RGB", "Cyber digital glitch"),
    DISSOLVE("Cross Dissolve", "Classic soft blend"),
    CUBE_3D("3D Spin", "Modern 3D space rotation")
}

enum class SpeedCurveType(val label: String, val description: String) {
    LINEAR("Standard", "Constant speed"),
    FLASH_IN("Flash-In", "Slow -> Super fast snap"),
    HERO("Hero Ramp", "Fast -> Epic slow motion -> Fast"),
    BULLET("Bullet Time", "Instant extreme slow motion"),
    MONTAGE("Montage Wave", "Pulsing rhythm curve"),
    SLOW_MO_025("Super Slow (0.25x)", "Smooth slow motion"),
    CUSTOM("Custom Curve", "Hand-tuned bezier nodes")
}

data class Keyframe(
    val id: String = UUID.randomUUID().toString(),
    val timeMs: Long,
    val posX: Float = 0f,
    val posY: Float = 0f,
    val scale: Float = 1f,
    val rotation: Float = 0f,
    val opacity: Float = 1f
)

data class ColorAdjustment(
    val brightness: Float = 0f,   // -100 to 100
    val contrast: Float = 0f,     // -100 to 100
    val saturation: Float = 0f,   // -100 to 100
    val temperature: Float = 0f,  // -100 to 100
    val tint: Float = 0f,         // -100 to 100
    val vignette: Float = 0f,     // 0 to 100
    val sharpness: Float = 0f     // 0 to 100
)

data class VideoFilter(
    val id: String,
    val name: String,
    val category: String,
    val previewGradientColors: List<Long>
)

data class AudioTrackPreset(
    val id: String,
    val title: String,
    val artist: String,
    val durationMs: Long,
    val bpm: Int,
    val genre: String,
    val beatOffsetsMs: List<Long>
)

data class TemplatePreset(
    val id: String,
    val title: String,
    val category: String,
    val aspectRatio: AspectRatio,
    val durationMs: Long,
    val description: String,
    val thumbnailRes: String,
    val initialClips: List<TrackClip>
)

data class TrackClip(
    val id: String = UUID.randomUUID().toString(),
    val trackType: TrackType,
    val title: String,
    val startTimeMs: Long,
    val durationMs: Long,
    val sourceDurationMs: Long = durationMs,
    val trimStartMs: Long = 0L,
    val trimEndMs: Long = 0L,
    val speed: Float = 1.0f,
    val speedCurve: SpeedCurveType = SpeedCurveType.LINEAR,
    val volume: Float = 1.0f,
    val fadeInMs: Long = 0L,
    val fadeOutMs: Long = 0L,
    val filterId: String = "normal",
    val chromaKeyEnabled: Boolean = false,
    val chromaKeyColor: Long = 0xFF00FF00,
    val chromaKeyIntensity: Float = 0.5f,
    val keyframes: List<Keyframe> = emptyList(),
    val colorAdjustment: ColorAdjustment = ColorAdjustment(),
    val textCaption: String = "",
    val textColor: Long = 0xFFFFFFFF,
    val textBgColor: Long = 0x00000000,
    val textStyle: String = "VIRAL_BOUNCE",
    val stickerEmoji: String = "",
    val transitionIn: TransitionType = TransitionType.NONE,
    val transitionDurationMs: Long = 500L,
    val resourceName: String = "sample_vlog_sunset",
    val posX: Float = 0f,
    val posY: Float = 0f,
    val scale: Float = 1.0f,
    val rotation: Float = 0f,
    val opacity: Float = 1.0f
)

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val title: String,
    val aspectRatio: String = AspectRatio.NINE_SIXTEEN.name,
    val resolution: String = ExportResolution.FHD_1080P.name,
    val fps: Int = 30,
    val durationMs: Long = 15000L,
    val thumbnailRes: String = "sample_vlog_sunset",
    val clipsJson: String,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
