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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Vignette
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.TrackClip
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioSecondary
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceHighlight
import com.example.ui.theme.StudioSurfaceVariant

@Composable
fun ChromaKeyEditor(
    clip: TrackClip?,
    onApplyChromaKey: (Boolean, Long, Float) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (clip == null) {
        onClose()
        return
    }

    var enabled by remember(clip) { mutableStateOf(clip.chromaKeyEnabled) }
    var color by remember(clip) { mutableLongStateOf(clip.chromaKeyColor) }
    var intensity by remember(clip) { mutableFloatStateOf(clip.chromaKeyIntensity) }

    val keyColors = listOf(
        Pair(0xFF00FF00, "Green Screen"),
        Pair(0xFF0000FF, "Blue Screen"),
        Pair(0xFF000000, "Black Key"),
        Pair(0xFFFFFFFF, "White Key")
    )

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
                    Icons.Default.Vignette,
                    contentDescription = null,
                    tint = Color(0xFF10B981),
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Chroma Key (Green Screen)",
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

        // Enable Toggle
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Enable Chroma Key Mask", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = Color.White))
            Switch(
                checked = enabled,
                onCheckedChange = {
                    enabled = it
                    onApplyChromaKey(enabled, color, intensity)
                },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color(0xFF10B981),
                    checkedTrackColor = Color(0xFF10B981).copy(alpha = 0.4f)
                )
            )
        }

        // Key Colors
        Text("Key Color Selector", style = MaterialTheme.typography.labelSmall.copy(color = Color.White.copy(alpha = 0.7f)))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            keyColors.forEach { (cHex, name) ->
                val isSelected = color == cHex
                Surface(
                    onClick = {
                        color = cHex
                        onApplyChromaKey(enabled, color, intensity)
                    },
                    shape = RoundedCornerShape(8.dp),
                    color = StudioSurfaceVariant,
                    border = androidx.compose.foundation.BorderStroke(2.dp, if (isSelected) Color(0xFF10B981) else StudioBorder),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .background(Color(cHex), CircleShape)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(name, style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, color = Color.White), maxLines = 1)
                    }
                }
            }
        }

        // Intensity Threshold Slider
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Intensity Threshold", style = MaterialTheme.typography.bodySmall.copy(color = Color.White))
            Text("${(intensity * 100).toInt()}%", style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF10B981), fontWeight = FontWeight.Bold))
        }
        Slider(
            value = intensity,
            onValueChange = {
                intensity = it
                onApplyChromaKey(enabled, color, intensity)
            },
            valueRange = 0.1f..1.0f,
            colors = SliderDefaults.colors(
                thumbColor = Color(0xFF10B981),
                activeTrackColor = Color(0xFF10B981),
                inactiveTrackColor = StudioSurfaceHighlight
            )
        )
    }
}
