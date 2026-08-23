package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Redo
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Subtitles
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Undo
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.Vignette
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.PlayheadColor
import com.example.ui.theme.StudioAccentOrange
import com.example.ui.theme.StudioAccentYellow
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioPrimary
import com.example.ui.theme.StudioSecondary
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceHighlight
import com.example.ui.theme.StudioSurfaceVariant
import com.example.ui.theme.StudioTertiary

@Composable
fun ActionToolbar(
    selectedClipId: String?,
    canUndo: Boolean,
    canRedo: Boolean,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onSplit: () -> Unit,
    onSpeed: () -> Unit,
    onKeyframes: () -> Unit,
    onColorAdjust: () -> Unit,
    onCaptions: () -> Unit,
    onAudio: () -> Unit,
    onTransitions: () -> Unit,
    onChromaKey: () -> Unit,
    onEffects: () -> Unit,
    onStickers: () -> Unit,
    onAddOverlay: () -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(StudioSurface)
            .border(1.dp, StudioBorder)
    ) {
        // Quick Secondary Bar (Undo, Redo, Primary Cut Button)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Undo / Redo buttons
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onUndo,
                    enabled = canUndo,
                    modifier = Modifier
                        .size(32.dp)
                        .testTag("btn_undo")
                ) {
                    Icon(
                        Icons.Default.Undo,
                        contentDescription = "Undo",
                        tint = if (canUndo) Color.White else Color.White.copy(alpha = 0.3f),
                        modifier = Modifier.size(18.dp)
                    )
                }

                IconButton(
                    onClick = onRedo,
                    enabled = canRedo,
                    modifier = Modifier
                        .size(32.dp)
                        .testTag("btn_redo")
                ) {
                    Icon(
                        Icons.Default.Redo,
                        contentDescription = "Redo",
                        tint = if (canRedo) Color.White else Color.White.copy(alpha = 0.3f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Hero Quick Split Action Pill
            Surface(
                onClick = onSplit,
                shape = RoundedCornerShape(20.dp),
                color = StudioTertiary,
                modifier = Modifier.testTag("btn_quick_split")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.ContentCut,
                        contentDescription = "Split Cut",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "SPLIT / CUT",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            fontSize = 11.sp
                        )
                    )
                }
            }
        }

        // Horizontal Scrollable Creator Tools Bar (CapCut / KineMaster style)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(scrollState)
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CreatorToolItem(
                icon = Icons.Default.Speed,
                label = "Speed / Curve",
                accentColor = StudioAccentOrange,
                tag = "tool_speed",
                onClick = onSpeed
            )

            CreatorToolItem(
                icon = Icons.Default.Diamond,
                label = "Keyframes",
                accentColor = StudioAccentYellow,
                tag = "tool_keyframes",
                onClick = onKeyframes
            )

            CreatorToolItem(
                icon = Icons.Default.Subtitles,
                label = "Auto Captions",
                accentColor = StudioAccentYellow,
                tag = "tool_captions",
                onClick = onCaptions
            )

            CreatorToolItem(
                icon = Icons.Default.MusicNote,
                label = "Audio & Beats",
                accentColor = StudioSecondary,
                tag = "tool_audio",
                onClick = onAudio
            )

            CreatorToolItem(
                icon = Icons.Default.Tune,
                label = "Color Adjust",
                accentColor = StudioPrimary,
                tag = "tool_adjust",
                onClick = onColorAdjust
            )

            CreatorToolItem(
                icon = Icons.Default.FlashOn,
                label = "Transitions",
                accentColor = StudioSecondary,
                tag = "tool_transitions",
                onClick = onTransitions
            )

            CreatorToolItem(
                icon = Icons.Default.Vignette,
                label = "Chroma Key",
                accentColor = Color(0xFF10B981),
                tag = "tool_chromakey",
                onClick = onChromaKey
            )

            CreatorToolItem(
                icon = Icons.Default.AutoAwesome,
                label = "Visual FX",
                accentColor = Color(0xFFEC4899),
                tag = "tool_fx",
                onClick = onEffects
            )

            CreatorToolItem(
                icon = Icons.Default.Layers,
                label = "PIP / Overlay",
                accentColor = StudioPrimary,
                tag = "tool_pip",
                onClick = onAddOverlay
            )

            CreatorToolItem(
                icon = Icons.Default.EmojiEmotions,
                label = "Stickers",
                accentColor = StudioAccentYellow,
                tag = "tool_stickers",
                onClick = onStickers
            )

            if (selectedClipId != null) {
                CreatorToolItem(
                    icon = Icons.Default.ContentCopy,
                    label = "Duplicate",
                    accentColor = Color.White,
                    tag = "tool_duplicate",
                    onClick = onDuplicate
                )

                CreatorToolItem(
                    icon = Icons.Default.Delete,
                    label = "Delete",
                    accentColor = PlayheadColor,
                    tag = "tool_delete",
                    onClick = onDelete
                )
            }
        }
    }
}

@Composable
fun CreatorToolItem(
    icon: ImageVector,
    label: String,
    accentColor: Color,
    tag: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = StudioSurfaceVariant,
        border = androidx.compose.foundation.BorderStroke(1.dp, StudioBorder),
        modifier = Modifier
            .width(74.dp)
            .height(64.dp)
            .testTag(tag)
    ) {
        Column(
            modifier = Modifier.padding(4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    icon,
                    contentDescription = label,
                    tint = accentColor,
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White.copy(alpha = 0.9f)
                ),
                maxLines = 1
            )
        }
    }
}
