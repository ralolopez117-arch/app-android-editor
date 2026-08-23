package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Subtitles
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.TrackClip
import com.example.data.model.TrackType
import com.example.data.model.TransitionType
import com.example.ui.theme.AudioTrackColor
import com.example.ui.theme.EffectTrackColor
import com.example.ui.theme.PipTrackColor
import com.example.ui.theme.PlayheadColor
import com.example.ui.theme.StudioAccentOrange
import com.example.ui.theme.StudioAccentYellow
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioPrimary
import com.example.ui.theme.StudioSecondary
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceHighlight
import com.example.ui.theme.StudioSurfaceVariant
import com.example.ui.theme.TextTrackColor
import com.example.ui.theme.VideoTrackColor

@Composable
fun MultiTrackTimeline(
    clips: List<TrackClip>,
    playheadMs: Long,
    totalDurationMs: Long,
    zoomDpPerSec: Float,
    selectedClipId: String?,
    beatMarkers: List<Long>,
    onSeek: (Long) -> Unit,
    onSelectClip: (String?) -> Unit,
    onTrimLeft: (String, Long) -> Unit,
    onTrimRight: (String, Long) -> Unit,
    onOpenAddMedia: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    val totalWidthDp = ((totalDurationMs / 1000f) * zoomDpPerSec).coerceAtLeast(300f).dp
    val playheadOffsetDp = ((playheadMs / 1000f) * zoomDpPerSec).dp

    LaunchedEffect(playheadMs) {
        val targetScrollPx = ((playheadMs / 1000f) * zoomDpPerSec * 2.5f).toInt()
        if (targetScrollPx > scrollState.value + 600 || targetScrollPx < scrollState.value - 100) {
            scrollState.animateScrollTo(targetScrollPx.coerceAtLeast(0))
        }
    }

    val videoClips = clips.filter { it.trackType == TrackType.VIDEO }
    val overlayClips = clips.filter { it.trackType == TrackType.OVERLAY }
    val textClips = clips.filter { it.trackType == TrackType.TEXT }
    val audioClips = clips.filter { it.trackType == TrackType.AUDIO }
    val effectClips = clips.filter { it.trackType == TrackType.EFFECT || it.trackType == TrackType.STICKER }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(StudioSurface)
    ) {
        // LEFT FIXED TRACK HEADER ICONS
        Column(
            modifier = Modifier
                .width(44.dp)
                .background(StudioSurfaceVariant)
                .border(1.dp, StudioBorder)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(28.dp)
                    .background(StudioSurfaceHighlight),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Add,
                    contentDescription = "Add Track",
                    tint = StudioPrimary,
                    modifier = Modifier
                        .size(18.dp)
                        .clickable { onOpenAddMedia() }
                )
            }

            TrackHeaderCell(icon = Icons.Default.Videocam, tint = VideoTrackColor, height = 54)
            TrackHeaderCell(icon = Icons.Default.Layers, tint = PipTrackColor, height = 40)
            TrackHeaderCell(icon = Icons.Default.Subtitles, tint = TextTrackColor, height = 36)
            TrackHeaderCell(icon = Icons.Default.MusicNote, tint = AudioTrackColor, height = 42)
            TrackHeaderCell(icon = Icons.Default.AutoAwesome, tint = EffectTrackColor, height = 36)
        }

        // SCROLLABLE TIMELINE TRACKS AREA
        Box(
            modifier = Modifier
                .weight(1f)
                .horizontalScroll(scrollState)
                .pointerInput(totalDurationMs, zoomDpPerSec) {
                    detectTapGestures { offset ->
                        val clickedSec = offset.x / (zoomDpPerSec * density)
                        val targetMs = (clickedSec * 1000L).toLong().coerceIn(0L, totalDurationMs)
                        onSeek(targetMs)
                    }
                }
        ) {
            Column(
                modifier = Modifier
                    .width(totalWidthDp + 240.dp)
                    .background(StudioSurface)
            ) {
                TimelineRulerBar(
                    totalDurationMs = totalDurationMs,
                    zoomDpPerSec = zoomDpPerSec,
                    beatMarkers = beatMarkers,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(28.dp)
                )

                TrackRowContainer(heightDp = 54) {
                    videoClips.forEach { clip ->
                        VideoClipBlock(
                            clip = clip,
                            zoomDpPerSec = zoomDpPerSec,
                            isSelected = selectedClipId == clip.id,
                            onSelect = { onSelectClip(clip.id) },
                            onTrimLeft = { delta -> onTrimLeft(clip.id, delta) },
                            onTrimRight = { delta -> onTrimRight(clip.id, delta) }
                        )
                    }
                }

                TrackRowContainer(heightDp = 40) {
                    overlayClips.forEach { clip ->
                        OverlayClipBlock(
                            clip = clip,
                            zoomDpPerSec = zoomDpPerSec,
                            isSelected = selectedClipId == clip.id,
                            onSelect = { onSelectClip(clip.id) }
                        )
                    }
                }

                TrackRowContainer(heightDp = 36) {
                    textClips.forEach { clip ->
                        TextClipBlock(
                            clip = clip,
                            zoomDpPerSec = zoomDpPerSec,
                            isSelected = selectedClipId == clip.id,
                            onSelect = { onSelectClip(clip.id) }
                        )
                    }
                }

                TrackRowContainer(heightDp = 42) {
                    audioClips.forEach { clip ->
                        AudioClipBlock(
                            clip = clip,
                            zoomDpPerSec = zoomDpPerSec,
                            isSelected = selectedClipId == clip.id,
                            onSelect = { onSelectClip(clip.id) }
                        )
                    }
                }

                TrackRowContainer(heightDp = 36) {
                    effectClips.forEach { clip ->
                        EffectClipBlock(
                            clip = clip,
                            zoomDpPerSec = zoomDpPerSec,
                            isSelected = selectedClipId == clip.id,
                            onSelect = { onSelectClip(clip.id) }
                        )
                    }
                }
            }

            PlayheadCursor(
                offsetDp = playheadOffsetDp,
                totalHeightDp = 236.dp,
                onDrag = { deltaX ->
                    val deltaMs = (deltaX / (zoomDpPerSec * 2.5f) * 1000L).toLong()
                    onSeek((playheadMs + deltaMs).coerceIn(0L, totalDurationMs))
                }
            )
        }
    }
}

@Composable
fun TrackHeaderCell(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    height: Int
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(height.dp)
            .border(0.5.dp, StudioBorder),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = tint.copy(alpha = 0.85f),
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
fun TrackRowContainer(
    heightDp: Int,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(heightDp.dp)
            .border(0.5.dp, StudioBorder.copy(alpha = 0.4f))
            .background(Color(0xFF13141A)),
        contentAlignment = Alignment.CenterStart
    ) {
        content()
    }
}

@Composable
fun TimelineRulerBar(
    totalDurationMs: Long,
    zoomDpPerSec: Float,
    beatMarkers: List<Long>,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(StudioSurfaceHighlight)
            .border(0.5.dp, StudioBorder)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val totalSeconds = (totalDurationMs / 1000).toInt() + 4
            val pxPerSec = zoomDpPerSec * density

            for (sec in 0..totalSeconds) {
                val x = sec * pxPerSec
                drawLine(
                    color = Color.White.copy(alpha = 0.6f),
                    start = Offset(x, size.height - 12f),
                    end = Offset(x, size.height),
                    strokeWidth = 2f
                )

                val halfX = x + (pxPerSec / 2f)
                drawLine(
                    color = Color.White.copy(alpha = 0.25f),
                    start = Offset(halfX, size.height - 6f),
                    end = Offset(halfX, size.height),
                    strokeWidth = 1f
                )
            }

            beatMarkers.forEach { beatMs ->
                val beatX = (beatMs / 1000f) * pxPerSec
                drawCircle(
                    color = StudioSecondary,
                    radius = 4f,
                    center = Offset(beatX, size.height / 2f)
                )
            }
        }

        val totalSecs = (totalDurationMs / 1000).toInt() + 2
        for (sec in 0..totalSecs step 2) {
            val offsetDp = (sec * zoomDpPerSec).dp
            Text(
                text = "${sec}s",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 9.sp,
                    color = Color.White.copy(alpha = 0.6f),
                    fontWeight = FontWeight.Medium
                ),
                modifier = Modifier
                    .offset(x = offsetDp + 4.dp, y = 2.dp)
            )
        }
    }
}

@Composable
fun VideoClipBlock(
    clip: TrackClip,
    zoomDpPerSec: Float,
    isSelected: Boolean,
    onSelect: () -> Unit,
    onTrimLeft: (Long) -> Unit,
    onTrimRight: (Long) -> Unit
) {
    val context = LocalContext.current
    val startDp = ((clip.startTimeMs / 1000f) * zoomDpPerSec).dp
    val widthDp = ((clip.durationMs / 1000f) * zoomDpPerSec).coerceAtLeast(36f).dp

    val drawableId = context.resources.getIdentifier(
        clip.resourceName,
        "drawable",
        context.packageName
    ).let { if (it == 0) com.example.R.drawable.sample_vlog_sunset else it }

    Box(
        modifier = Modifier
            .offset(x = startDp)
            .width(widthDp)
            .fillMaxHeight()
            .padding(vertical = 3.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(Color(0xFF1E293B))
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = if (isSelected) Color.White else VideoTrackColor.copy(alpha = 0.7f),
                shape = RoundedCornerShape(6.dp)
            )
            .clickable { onSelect() }
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Image(
                painter = painterResource(id = drawableId),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .width(44.dp)
                    .fillMaxHeight()
                    .alpha(0.65f)
            )
            if (widthDp > 80.dp) {
                Image(
                    painter = painterResource(id = drawableId),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .width(44.dp)
                        .fillMaxHeight()
                        .alpha(0.65f)
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = clip.title,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    fontSize = 10.sp
                )
            )

            if (clip.speed != 1.0f) {
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = StudioAccentOrange,
                    modifier = Modifier.padding(start = 2.dp)
                ) {
                    Text(
                        text = "${clip.speed}x",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        ),
                        modifier = Modifier.padding(horizontal = 3.dp, vertical = 1.dp)
                    )
                }
            }
        }

        if (clip.transitionIn != TransitionType.NONE) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .size(16.dp)
                    .background(StudioSecondary, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.FlashOn,
                    contentDescription = "Transition",
                    tint = Color.Black,
                    modifier = Modifier.size(10.dp)
                )
            }
        }

        if (isSelected) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .width(10.dp)
                    .fillMaxHeight()
                    .background(Color.White)
            )
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .width(10.dp)
                    .fillMaxHeight()
                    .background(Color.White)
            )
        }
    }
}

@Composable
fun OverlayClipBlock(
    clip: TrackClip,
    zoomDpPerSec: Float,
    isSelected: Boolean,
    onSelect: () -> Unit
) {
    val startDp = ((clip.startTimeMs / 1000f) * zoomDpPerSec).dp
    val widthDp = ((clip.durationMs / 1000f) * zoomDpPerSec).coerceAtLeast(30f).dp

    Box(
        modifier = Modifier
            .offset(x = startDp)
            .width(widthDp)
            .fillMaxHeight()
            .padding(vertical = 3.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(PipTrackColor.copy(alpha = 0.35f))
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = if (isSelected) Color.White else PipTrackColor,
                shape = RoundedCornerShape(6.dp)
            )
            .clickable { onSelect() }
            .padding(horizontal = 6.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "PIP: ${clip.title}",
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                    fontSize = 9.sp
                )
            )
            if (clip.keyframes.isNotEmpty()) {
                Icon(
                    Icons.Default.Diamond,
                    contentDescription = "Keyframes",
                    tint = StudioAccentOrange,
                    modifier = Modifier.size(12.dp)
                )
            }
        }
    }
}

@Composable
fun TextClipBlock(
    clip: TrackClip,
    zoomDpPerSec: Float,
    isSelected: Boolean,
    onSelect: () -> Unit
) {
    val startDp = ((clip.startTimeMs / 1000f) * zoomDpPerSec).dp
    val widthDp = ((clip.durationMs / 1000f) * zoomDpPerSec).coerceAtLeast(30f).dp

    Box(
        modifier = Modifier
            .offset(x = startDp)
            .width(widthDp)
            .fillMaxHeight()
            .padding(vertical = 3.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(TextTrackColor.copy(alpha = 0.3f))
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = if (isSelected) Color.White else TextTrackColor,
                shape = RoundedCornerShape(6.dp)
            )
            .clickable { onSelect() }
            .padding(horizontal = 6.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Text(
            text = "📝 ${clip.textCaption.ifEmpty { clip.title }}",
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.SemiBold,
                color = StudioAccentYellow,
                fontSize = 9.sp
            )
        )
    }
}

@Composable
fun AudioClipBlock(
    clip: TrackClip,
    zoomDpPerSec: Float,
    isSelected: Boolean,
    onSelect: () -> Unit
) {
    val startDp = ((clip.startTimeMs / 1000f) * zoomDpPerSec).dp
    val widthDp = ((clip.durationMs / 1000f) * zoomDpPerSec).coerceAtLeast(30f).dp

    Box(
        modifier = Modifier
            .offset(x = startDp)
            .width(widthDp)
            .fillMaxHeight()
            .padding(vertical = 3.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(AudioTrackColor.copy(alpha = 0.25f))
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = if (isSelected) Color.White else AudioTrackColor,
                shape = RoundedCornerShape(6.dp)
            )
            .clickable { onSelect() }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val barCount = (size.width / 4f).toInt()
            val barWidth = 2f
            for (i in 0 until barCount) {
                val waveHeight = (kotlin.math.sin(i * 0.4) * 0.4 + 0.5) * size.height * 0.7f
                val startY = (size.height - waveHeight.toFloat()) / 2f
                drawRect(
                    color = AudioTrackColor.copy(alpha = 0.8f),
                    topLeft = Offset(i * 4f, startY),
                    size = androidx.compose.ui.geometry.Size(barWidth, waveHeight.toFloat())
                )
            }
        }

        Text(
            text = "🎵 ${clip.title}",
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                color = Color.White,
                fontSize = 9.sp
            ),
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

@Composable
fun EffectClipBlock(
    clip: TrackClip,
    zoomDpPerSec: Float,
    isSelected: Boolean,
    onSelect: () -> Unit
) {
    val startDp = ((clip.startTimeMs / 1000f) * zoomDpPerSec).dp
    val widthDp = ((clip.durationMs / 1000f) * zoomDpPerSec).coerceAtLeast(30f).dp

    Box(
        modifier = Modifier
            .offset(x = startDp)
            .width(widthDp)
            .fillMaxHeight()
            .padding(vertical = 3.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(EffectTrackColor.copy(alpha = 0.3f))
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = if (isSelected) Color.White else EffectTrackColor,
                shape = RoundedCornerShape(6.dp)
            )
            .clickable { onSelect() }
            .padding(horizontal = 6.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Text(
            text = if (clip.stickerEmoji.isNotEmpty()) "✨ ${clip.stickerEmoji}" else "FX: ${clip.title}",
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.SemiBold,
                color = Color.White,
                fontSize = 9.sp
            )
        )
    }
}

@Composable
fun PlayheadCursor(
    offsetDp: androidx.compose.ui.unit.Dp,
    totalHeightDp: androidx.compose.ui.unit.Dp,
    onDrag: (Float) -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .offset(x = offsetDp - 9.dp)
            .width(18.dp)
            .height(totalHeightDp)
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    onDrag(dragAmount.x)
                }
            }
    ) {
        Box(
            modifier = Modifier
                .size(16.dp)
                .shadow(6.dp, CircleShape)
                .background(PlayheadColor, CircleShape)
                .border(2.dp, Color.White, CircleShape)
        )
        Box(
            modifier = Modifier
                .width(2.dp)
                .weight(1f)
                .background(
                    Brush.verticalGradient(
                        listOf(PlayheadColor, PlayheadColor.copy(alpha = 0.85f))
                    )
                )
        )
    }
}
