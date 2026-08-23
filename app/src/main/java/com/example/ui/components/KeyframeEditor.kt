package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.RotateRight
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.TrackClip
import com.example.ui.theme.StudioAccentOrange
import com.example.ui.theme.StudioAccentYellow
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioPrimary
import com.example.ui.theme.StudioSecondary
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceHighlight
import com.example.ui.theme.StudioSurfaceVariant

@Composable
fun KeyframeEditor(
    clip: TrackClip?,
    playheadMs: Long,
    onAddKeyframe: (String) -> Unit,
    onUpdateTransform: (String, Float, Float, Float, Float) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (clip == null) {
        onClose()
        return
    }

    var scale by remember(clip) { mutableFloatStateOf(clip.scale) }
    var rotation by remember(clip) { mutableFloatStateOf(clip.rotation) }
    var posX by remember(clip) { mutableFloatStateOf(clip.posX) }
    var posY by remember(clip) { mutableFloatStateOf(clip.posY) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(StudioSurface)
            .border(1.dp, StudioBorder, RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
            .padding(16.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.Diamond,
                    contentDescription = null,
                    tint = StudioAccentYellow,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Keyframe Animation Studio",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                )
            }

            IconButton(onClick = onClose) {
                Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
            }
        }

        // Keyframe timeline dots
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Active Keyframes (${clip.keyframes.size})",
                style = MaterialTheme.typography.labelMedium.copy(color = Color.White.copy(alpha = 0.8f))
            )

            // Add Keyframe Button
            Button(
                onClick = { onAddKeyframe(clip.id) },
                colors = ButtonDefaults.buttonColors(containerColor = StudioAccentYellow),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.testTag("btn_add_keyframe")
            ) {
                Icon(Icons.Default.Add, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("+ KEYFRAME", style = MaterialTheme.typography.labelSmall.copy(color = Color.Black, fontWeight = FontWeight.ExtraBold))
            }
        }

        if (clip.keyframes.isNotEmpty()) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                items(clip.keyframes) { kf ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = StudioSurfaceVariant,
                        border = androidx.compose.foundation.BorderStroke(1.dp, StudioAccentYellow)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.Diamond,
                                contentDescription = null,
                                tint = StudioAccentYellow,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${kf.timeMs}ms",
                                style = MaterialTheme.typography.labelSmall.copy(color = Color.White, fontSize = 10.sp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Scale Slider
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Scale Zoom", style = MaterialTheme.typography.bodySmall.copy(color = Color.White))
            Text("${"%.2f".format(scale)}x", style = MaterialTheme.typography.bodySmall.copy(color = StudioAccentYellow, fontWeight = FontWeight.Bold))
        }
        Slider(
            value = scale,
            onValueChange = {
                scale = it
                onUpdateTransform(clip.id, posX, posY, scale, rotation)
            },
            valueRange = 0.3f..3.0f,
            colors = SliderDefaults.colors(
                thumbColor = StudioAccentYellow,
                activeTrackColor = StudioAccentYellow,
                inactiveTrackColor = StudioSurfaceHighlight
            )
        )

        // Rotation Slider
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Rotation Angle", style = MaterialTheme.typography.bodySmall.copy(color = Color.White))
            Text("${rotation.toInt()}°", style = MaterialTheme.typography.bodySmall.copy(color = StudioSecondary, fontWeight = FontWeight.Bold))
        }
        Slider(
            value = rotation,
            onValueChange = {
                rotation = it
                onUpdateTransform(clip.id, posX, posY, scale, rotation)
            },
            valueRange = -180f..180f,
            colors = SliderDefaults.colors(
                thumbColor = StudioSecondary,
                activeTrackColor = StudioSecondary,
                inactiveTrackColor = StudioSurfaceHighlight
            )
        )

        // Position X / Y Quick Nudge Buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Position Offset", style = MaterialTheme.typography.bodySmall.copy(color = Color.White))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Surface(
                    onClick = {
                        posX = 0f; posY = 0f
                        onUpdateTransform(clip.id, 0f, 0f, scale, rotation)
                    },
                    shape = RoundedCornerShape(6.dp),
                    color = StudioSurfaceVariant,
                    border = androidx.compose.foundation.BorderStroke(1.dp, StudioBorder)
                ) {
                    Text("Center", modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), style = MaterialTheme.typography.labelSmall.copy(color = Color.White))
                }
            }
        }
    }
}
