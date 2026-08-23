package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.Speed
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.SpeedCurveType
import com.example.data.model.TrackClip
import com.example.ui.theme.StudioAccentOrange
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioPrimary
import com.example.ui.theme.StudioSecondary
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceHighlight
import com.example.ui.theme.StudioSurfaceVariant

@Composable
fun SpeedCurveEditor(
    clip: TrackClip?,
    onApplySpeed: (Float, SpeedCurveType) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    var currentSpeed by remember(clip) { mutableFloatStateOf(clip?.speed ?: 1.0f) }
    var selectedCurve by remember(clip) { mutableStateOf(clip?.speedCurve ?: SpeedCurveType.LINEAR) }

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
                    Icons.Default.Speed,
                    contentDescription = null,
                    tint = StudioAccentOrange,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Velocity Speed Curves",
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

        Spacer(modifier = Modifier.height(10.dp))

        // Interactive Velocity Curve Canvas Preview
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(StudioSurfaceVariant)
                .border(1.dp, StudioBorder, RoundedCornerShape(12.dp))
                .padding(12.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // Draw Grid baseline
                drawLine(
                    color = Color.White.copy(alpha = 0.15f),
                    start = Offset(0f, h / 2f),
                    end = Offset(w, h / 2f),
                    strokeWidth = 1f
                )

                val path = Path()
                when (selectedCurve) {
                    SpeedCurveType.LINEAR -> {
                        val y = h - (currentSpeed / 4f) * h
                        path.moveTo(0f, y)
                        path.lineTo(w, y)
                    }
                    SpeedCurveType.FLASH_IN -> {
                        path.moveTo(0f, h * 0.8f)
                        path.cubicTo(w * 0.6f, h * 0.8f, w * 0.7f, h * 0.1f, w, h * 0.1f)
                    }
                    SpeedCurveType.HERO -> {
                        path.moveTo(0f, h * 0.2f)
                        path.cubicTo(w * 0.3f, h * 0.2f, w * 0.4f, h * 0.85f, w * 0.5f, h * 0.85f)
                        path.cubicTo(w * 0.6f, h * 0.85f, w * 0.7f, h * 0.2f, w, h * 0.2f)
                    }
                    SpeedCurveType.BULLET -> {
                        path.moveTo(0f, h * 0.15f)
                        path.lineTo(w * 0.25f, h * 0.15f)
                        path.lineTo(w * 0.3f, h * 0.9f)
                        path.lineTo(w * 0.7f, h * 0.9f)
                        path.lineTo(w * 0.75f, h * 0.15f)
                        path.lineTo(w, h * 0.15f)
                    }
                    SpeedCurveType.MONTAGE -> {
                        path.moveTo(0f, h * 0.7f)
                        path.cubicTo(w * 0.25f, h * 0.1f, w * 0.5f, h * 0.9f, w * 0.75f, h * 0.1f)
                        path.lineTo(w, h * 0.7f)
                    }
                    else -> {
                        path.moveTo(0f, h * 0.5f)
                        path.lineTo(w, h * 0.5f)
                    }
                }

                drawPath(
                    path = path,
                    brush = Brush.horizontalGradient(listOf(StudioAccentOrange, StudioSecondary)),
                    style = Stroke(width = 4f, cap = StrokeCap.Round)
                )
            }

            Text(
                text = "${"%.2f".format(currentSpeed)}x Speed • ${selectedCurve.label}",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = StudioAccentOrange
                ),
                modifier = Modifier.align(Alignment.TopStart)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Linear Speed Slider
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Speed Rate",
                style = MaterialTheme.typography.bodyMedium.copy(color = Color.White)
            )
            Text(
                "${"%.2f".format(currentSpeed)}x",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = StudioAccentOrange,
                    fontWeight = FontWeight.Bold
                )
            )
        }

        Slider(
            value = currentSpeed,
            onValueChange = {
                currentSpeed = it
                selectedCurve = SpeedCurveType.LINEAR
            },
            valueRange = 0.25f..4.0f,
            steps = 15,
            colors = SliderDefaults.colors(
                thumbColor = StudioAccentOrange,
                activeTrackColor = StudioAccentOrange,
                inactiveTrackColor = StudioSurfaceHighlight
            ),
            modifier = Modifier.testTag("slider_speed")
        )

        // Curve Preset Chips
        Text(
            "Velocity Curve Presets",
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.SemiBold,
                color = Color.White.copy(alpha = 0.8f)
            ),
            modifier = Modifier.padding(vertical = 4.dp)
        )

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(SpeedCurveType.values()) { curve ->
                val isSelected = selectedCurve == curve
                Surface(
                    onClick = {
                        selectedCurve = curve
                        when (curve) {
                            SpeedCurveType.SLOW_MO_025 -> currentSpeed = 0.25f
                            SpeedCurveType.FLASH_IN -> currentSpeed = 2.0f
                            SpeedCurveType.HERO -> currentSpeed = 1.5f
                            SpeedCurveType.BULLET -> currentSpeed = 0.5f
                            else -> {}
                        }
                    },
                    shape = RoundedCornerShape(10.dp),
                    color = if (isSelected) StudioAccentOrange else StudioSurfaceVariant,
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (isSelected) Color.White else StudioBorder
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = curve.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.Black else Color.White
                            )
                        )
                        Text(
                            text = curve.description,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 8.sp,
                                color = if (isSelected) Color.Black.copy(alpha = 0.8f) else Color.White.copy(alpha = 0.5f)
                            )
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Apply Button
        Button(
            onClick = {
                onApplySpeed(currentSpeed, selectedCurve)
                onClose()
            },
            colors = ButtonDefaults.buttonColors(containerColor = StudioAccentOrange),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp)
                .testTag("btn_apply_speed")
        ) {
            Icon(Icons.Default.Done, contentDescription = null, tint = Color.Black)
            Spacer(modifier = Modifier.width(6.dp))
            Text("Apply Speed Curve", style = MaterialTheme.typography.labelLarge.copy(color = Color.Black, fontWeight = FontWeight.Bold))
        }
    }
}
