package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.CropFree
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PresetsCatalog
import com.example.data.model.AspectRatio
import com.example.data.model.Keyframe
import com.example.data.model.TrackClip
import com.example.data.model.TrackType
import com.example.data.model.TransitionType
import com.example.ui.theme.PlayheadColor
import com.example.ui.theme.StudioAccentYellow
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioPrimary
import com.example.ui.theme.StudioSecondary
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceVariant
import kotlin.math.roundToInt

@Composable
fun PreviewCanvas(
    aspectRatio: AspectRatio,
    clips: List<TrackClip>,
    playheadMs: Long,
    totalDurationMs: Long,
    isPlaying: Boolean,
    selectedClipId: String?,
    isSafeZoneVisible: Boolean,
    isFullscreen: Boolean,
    onTogglePlayPause: () -> Unit,
    onStepFrame: (Boolean) -> Unit,
    onToggleSafeZone: () -> Unit,
    onToggleFullscreen: () -> Unit,
    onOpenAspectRatio: () -> Unit,
    onTransformUpdate: (String, Float, Float, Float, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    // Active clips at the current playhead
    val activeVideoClip = clips.firstOrNull { clip ->
        clip.trackType == TrackType.VIDEO &&
                playheadMs >= clip.startTimeMs &&
                playheadMs < clip.startTimeMs + clip.durationMs
    }

    val activeOverlayClip = clips.firstOrNull { clip ->
        clip.trackType == TrackType.OVERLAY &&
                playheadMs >= clip.startTimeMs &&
                playheadMs < clip.startTimeMs + clip.durationMs
    }

    val activeTextClips = clips.filter { clip ->
        clip.trackType == TrackType.TEXT &&
                playheadMs >= clip.startTimeMs &&
                playheadMs < clip.startTimeMs + clip.durationMs
    }

    val activeStickerClips = clips.filter { clip ->
        clip.trackType == TrackType.STICKER &&
                playheadMs >= clip.startTimeMs &&
                playheadMs < clip.startTimeMs + clip.durationMs
    }

    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val bounceScale by infiniteTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bounce"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.Black),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top Canvas Controls Bar (Timecode & Quick Aspect Ratio)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Timecode Pill
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = StudioSurfaceVariant.copy(alpha = 0.85f),
                border = androidx.compose.foundation.BorderStroke(1.dp, StudioBorder)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(if (isPlaying) PlayheadColor else StudioSecondary)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${formatTimecode(playheadMs)} / ${formatTimecode(totalDurationMs)}",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                    )
                }
            }

            // Aspect Ratio & Guide Controls
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    onClick = onOpenAspectRatio,
                    shape = RoundedCornerShape(12.dp),
                    color = StudioSurfaceVariant.copy(alpha = 0.85f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, StudioBorder),
                    modifier = Modifier.testTag("btn_aspect_ratio")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.AspectRatio,
                            contentDescription = "Aspect Ratio",
                            tint = StudioSecondary,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = aspectRatio.label,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = Color.White)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(6.dp))

                IconButton(
                    onClick = onToggleSafeZone,
                    modifier = Modifier
                        .size(32.dp)
                        .testTag("btn_safe_zone")
                ) {
                    Icon(
                        Icons.Default.GridOn,
                        contentDescription = "Safe Zone Guide",
                        tint = if (isSafeZoneVisible) StudioAccentYellow else Color.White.copy(alpha = 0.6f),
                        modifier = Modifier.size(18.dp)
                    )
                }

                IconButton(
                    onClick = onToggleFullscreen,
                    modifier = Modifier
                        .size(32.dp)
                        .testTag("btn_fullscreen")
                ) {
                    Icon(
                        if (isFullscreen) Icons.Default.FullscreenExit else Icons.Default.Fullscreen,
                        contentDescription = "Fullscreen",
                        tint = Color.White.copy(alpha = 0.8f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // Viewport Stage Container
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false)
                .height(if (isFullscreen) 360.dp else 230.dp)
                .padding(horizontal = 8.dp, vertical = 2.dp),
            contentAlignment = Alignment.Center
        ) {
            // Blurred canvas background backdrop for cinematic framing
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF101116))
            )

            // The actual Aspect Ratio Framed Video Stage
            BoxWithConstraints(
                modifier = Modifier
                    .aspectRatio(aspectRatio.ratio)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.Black)
                    .border(1.dp, StudioBorder.copy(alpha = 0.5f), RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                val stageWidth = maxWidth
                val stageHeight = maxHeight

                // 1. BASE VIDEO CLIP
                if (activeVideoClip != null) {
                    val drawableId = context.resources.getIdentifier(
                        activeVideoClip.resourceName,
                        "drawable",
                        context.packageName
                    ).let { if (it == 0) com.example.R.drawable.sample_vlog_sunset else it }

                    // Apply Color Grading Matrix
                    val colorMatrix = createColorMatrix(activeVideoClip)

                    Box(modifier = Modifier.fillMaxSize()) {
                        Image(
                            painter = painterResource(id = drawableId),
                            contentDescription = "Video Frame",
                            contentScale = ContentScale.Crop,
                            colorFilter = ColorFilter.colorMatrix(colorMatrix),
                            modifier = Modifier.fillMaxSize()
                        )

                        // Filter LUT Overlay Tint
                        FilterOverlay(filterId = activeVideoClip.filterId)

                        // Transition In Effect Overlay (e.g. Flash White, Dissolve, Whip)
                        TransitionOverlay(
                            transition = activeVideoClip.transitionIn,
                            clipStartMs = activeVideoClip.startTimeMs,
                            playheadMs = playheadMs,
                            durationMs = activeVideoClip.transitionDurationMs
                        )
                    }
                } else {
                    // Empty Track State
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            Icons.Default.CropFree,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.3f),
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "No clip at playhead",
                            style = MaterialTheme.typography.bodySmall.copy(color = Color.White.copy(alpha = 0.4f))
                        )
                    }
                }

                // 2. PIP OVERLAY CLIP
                if (activeOverlayClip != null) {
                    val pipDrawable = context.resources.getIdentifier(
                        activeOverlayClip.resourceName,
                        "drawable",
                        context.packageName
                    ).let { if (it == 0) com.example.R.drawable.sample_cyber_city else it }

                    val interpolated = interpolateKeyframe(
                        keyframes = activeOverlayClip.keyframes,
                        clipStartMs = activeOverlayClip.startTimeMs,
                        playheadMs = playheadMs,
                        defaultPos = Pair(activeOverlayClip.posX, activeOverlayClip.posY),
                        defaultScale = activeOverlayClip.scale,
                        defaultRot = activeOverlayClip.rotation,
                        defaultOpacity = activeOverlayClip.opacity
                    )

                    val isSelected = selectedClipId == activeOverlayClip.id

                    Box(
                        modifier = Modifier
                            .offset { IntOffset(interpolated.posX.roundToInt(), interpolated.posY.roundToInt()) }
                            .scale(interpolated.scale)
                            .rotate(interpolated.rotation)
                            .alpha(interpolated.opacity)
                            .size(130.dp, 190.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .then(
                                if (isSelected) {
                                    Modifier.border(2.dp, StudioSecondary, RoundedCornerShape(8.dp))
                                } else Modifier
                            )
                            .pointerInput(activeOverlayClip.id) {
                                detectTransformGestures { _, pan, zoom, rotation ->
                                    val newX = activeOverlayClip.posX + pan.x
                                    val newY = activeOverlayClip.posY + pan.y
                                    val newScale = (activeOverlayClip.scale * zoom).coerceIn(0.3f, 3.0f)
                                    val newRot = activeOverlayClip.rotation + rotation
                                    onTransformUpdate(activeOverlayClip.id, newX, newY, newScale, newRot)
                                }
                            }
                    ) {
                        Image(
                            painter = painterResource(id = pipDrawable),
                            contentDescription = "PIP Layer",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        if (isSelected) {
                            // Transform Gizmo indicator
                            Box(
                                modifier = Modifier
                                    .size(14.dp)
                                    .align(Alignment.TopEnd)
                                    .background(StudioSecondary, CircleShape)
                            )
                        }
                    }
                }

                // 3. CAPTIONS & TEXT OVERLAYS
                activeTextClips.forEach { textClip ->
                    val isSelected = selectedClipId == textClip.id
                    val textScale = if (textClip.textStyle == "VIRAL_BOUNCE" && isPlaying) {
                        textClip.scale * bounceScale
                    } else textClip.scale

                    Box(
                        modifier = Modifier
                            .offset { IntOffset(textClip.posX.roundToInt(), textClip.posY.roundToInt()) }
                            .scale(textScale)
                            .rotate(textClip.rotation)
                            .padding(horizontal = 16.dp)
                            .pointerInput(textClip.id) {
                                detectTransformGestures { _, pan, zoom, rotation ->
                                    val newX = textClip.posX + pan.x
                                    val newY = textClip.posY + pan.y
                                    val newScale = (textClip.scale * zoom).coerceIn(0.5f, 2.5f)
                                    onTransformUpdate(textClip.id, newX, newY, newScale, textClip.rotation + rotation)
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        CaptionView(clip = textClip, isSelected = isSelected)
                    }
                }

                // 4. STICKERS OVERLAYS
                activeStickerClips.forEach { stickerClip ->
                    val isSelected = selectedClipId == stickerClip.id
                    Box(
                        modifier = Modifier
                            .offset { IntOffset(stickerClip.posX.roundToInt(), stickerClip.posY.roundToInt()) }
                            .scale(stickerClip.scale)
                            .rotate(stickerClip.rotation)
                            .pointerInput(stickerClip.id) {
                                detectTransformGestures { _, pan, zoom, rotation ->
                                    val newX = stickerClip.posX + pan.x
                                    val newY = stickerClip.posY + pan.y
                                    val newScale = (stickerClip.scale * zoom).coerceIn(0.5f, 3.0f)
                                    onTransformUpdate(stickerClip.id, newX, newY, newScale, stickerClip.rotation + rotation)
                                }
                            }
                    ) {
                        Text(
                            text = stickerClip.stickerEmoji,
                            fontSize = 38.sp,
                            modifier = Modifier
                                .then(
                                    if (isSelected) Modifier.border(1.dp, StudioAccentYellow, CircleShape) else Modifier
                                )
                        )
                    }
                }

                // 5. SAFE ZONE GUIDE OVERLAY (TikTok/Reels UI bounds)
                if (isSafeZoneVisible) {
                    SafeZoneOverlay()
                }
            }
        }

        // Floating Playback & Jog Controller Bar
        Row(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            // Step Back Frame (-1)
            IconButton(
                onClick = { onStepFrame(false) },
                colors = IconButtonDefaults.iconButtonColors(containerColor = StudioSurfaceVariant),
                modifier = Modifier
                    .size(36.dp)
                    .testTag("btn_step_back")
            ) {
                Icon(
                    Icons.Default.ChevronLeft,
                    contentDescription = "-1 Frame",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Main Play/Pause Button
            IconButton(
                onClick = onTogglePlayPause,
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = StudioPrimary,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .size(46.dp)
                    .shadow(8.dp, CircleShape)
                    .testTag("btn_play_pause")
            ) {
                Icon(
                    if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = if (isPlaying) "Pause" else "Play",
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Step Forward Frame (+1)
            IconButton(
                onClick = { onStepFrame(true) },
                colors = IconButtonDefaults.iconButtonColors(containerColor = StudioSurfaceVariant),
                modifier = Modifier
                    .size(36.dp)
                    .testTag("btn_step_forward")
            ) {
                Icon(
                    Icons.Default.ChevronRight,
                    contentDescription = "+1 Frame",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun FilterOverlay(filterId: String) {
    when (filterId) {
        "cyberpunk" -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color(0x338B5CF6),
                                Color(0x11000000),
                                Color(0x3306B6D4)
                            )
                        )
                    )
            )
        }
        "teal_orange" -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            listOf(
                                Color(0x280D9488),
                                Color(0x22F97316)
                            )
                        )
                    )
            )
        }
        "vintage_90s" -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x25F59E0B))
            )
        }
        "anime_glow" -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x20F472B6))
            )
        }
        "moody_film" -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x350F172A))
            )
        }
    }
}

@Composable
fun TransitionOverlay(
    transition: TransitionType,
    clipStartMs: Long,
    playheadMs: Long,
    durationMs: Long
) {
    if (transition == TransitionType.NONE) return
    val elapsed = playheadMs - clipStartMs
    if (elapsed < 0 || elapsed > durationMs) return

    val progress = (elapsed / durationMs.toFloat()).coerceIn(0f, 1f)
    val opacity = (1f - progress).coerceIn(0f, 1f)

    when (transition) {
        TransitionType.FLASH_WHITE -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(opacity * 0.85f)
                    .background(Color.White)
            )
        }
        TransitionType.FADE_BLACK -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(opacity)
                    .background(Color.Black)
            )
        }
        TransitionType.GLITCH_DISPLACE -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(opacity * 0.7f)
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color.Cyan.copy(alpha = 0.5f), Color.Transparent, Color.Magenta.copy(alpha = 0.5f))
                        )
                    )
            )
        }
        else -> {}
    }
}

@Composable
fun CaptionView(clip: TrackClip, isSelected: Boolean) {
    val style = clip.textStyle
    val textColor = Color(clip.textColor)

    Box(
        modifier = Modifier
            .then(
                when (style) {
                    "CINEMATIC_BOX" -> Modifier
                        .background(Color(0xCC000000), RoundedCornerShape(6.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                    "GLOW_NEON" -> Modifier
                        .background(Color(0x448B5CF6), RoundedCornerShape(8.dp))
                        .border(1.dp, StudioSecondary, RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                    else -> Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                }
            )
            .then(
                if (isSelected) Modifier.border(1.5.dp, StudioAccentYellow, RoundedCornerShape(6.dp)) else Modifier
            )
    ) {
        Text(
            text = clip.textCaption,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.ExtraBold,
                color = textColor,
                fontSize = 18.sp
            )
        )
    }
}

@Composable
fun SafeZoneOverlay() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .border(1.dp, Color(0x66FFFFFF))
    ) {
        // Top Header margin
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp)
                .background(Color(0x22000000))
                .align(Alignment.TopCenter)
        ) {
            Text(
                "Safe Margin (Top)",
                style = MaterialTheme.typography.labelSmall.copy(color = Color.White.copy(alpha = 0.5f)),
                modifier = Modifier.align(Alignment.Center)
            )
        }

        // Right side buttons margin (Reels/TikTok icons)
        Box(
            modifier = Modifier
                .width(44.dp)
                .fillMaxSize()
                .background(Color(0x22000000))
                .align(Alignment.CenterEnd)
        )

        // Bottom caption area margin
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .background(Color(0x22000000))
                .align(Alignment.BottomCenter)
        ) {
            Text(
                "Creator Captions Safe Zone",
                style = MaterialTheme.typography.labelSmall.copy(color = StudioAccentYellow.copy(alpha = 0.6f)),
                modifier = Modifier.align(Alignment.Center)
            )
        }
    }
}

data class InterpolatedTransform(
    val posX: Float,
    val posY: Float,
    val scale: Float,
    val rotation: Float,
    val opacity: Float
)

fun interpolateKeyframe(
    keyframes: List<Keyframe>,
    clipStartMs: Long,
    playheadMs: Long,
    defaultPos: Pair<Float, Float>,
    defaultScale: Float,
    defaultRot: Float,
    defaultOpacity: Float
): InterpolatedTransform {
    if (keyframes.isEmpty()) {
        return InterpolatedTransform(defaultPos.first, defaultPos.second, defaultScale, defaultRot, defaultOpacity)
    }

    val relativeTime = (playheadMs - clipStartMs).coerceAtLeast(0L)
    val prevKf = keyframes.filter { it.timeMs <= relativeTime }.maxByOrNull { it.timeMs }
    val nextKf = keyframes.filter { it.timeMs > relativeTime }.minByOrNull { it.timeMs }

    if (prevKf != null && nextKf != null) {
        val span = (nextKf.timeMs - prevKf.timeMs).toFloat().coerceAtLeast(1f)
        val factor = (relativeTime - prevKf.timeMs) / span

        val posX = prevKf.posX + (nextKf.posX - prevKf.posX) * factor
        val posY = prevKf.posY + (nextKf.posY - prevKf.posY) * factor
        val scale = prevKf.scale + (nextKf.scale - prevKf.scale) * factor
        val rot = prevKf.rotation + (nextKf.rotation - prevKf.rotation) * factor
        val opacity = prevKf.opacity + (nextKf.opacity - prevKf.opacity) * factor

        return InterpolatedTransform(posX, posY, scale, rot, opacity)
    }

    val kf = prevKf ?: nextKf ?: return InterpolatedTransform(defaultPos.first, defaultPos.second, defaultScale, defaultRot, defaultOpacity)
    return InterpolatedTransform(kf.posX, kf.posY, kf.scale, kf.rotation, kf.opacity)
}

fun createColorMatrix(clip: TrackClip): ColorMatrix {
    val adj = clip.colorAdjustment
    val matrix = ColorMatrix()

    // Brightness scale
    val b = 1f + (adj.brightness / 100f)
    val c = 1f + (adj.contrast / 100f)
    val s = 1f + (adj.saturation / 100f)

    matrix.setToSaturation(s)
    return matrix
}

fun formatTimecode(ms: Long): String {
    val totalSeconds = ms / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    val centis = (ms % 1000) / 10
    return String.format("%02d:%02d.%02d", minutes, seconds, centis)
}
