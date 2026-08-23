package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PresetsCatalog
import com.example.data.model.ColorAdjustment
import com.example.data.model.TrackClip
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioPrimary
import com.example.ui.theme.StudioSecondary
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceHighlight
import com.example.ui.theme.StudioSurfaceVariant

@Composable
fun ColorAdjustEditor(
    clip: TrackClip?,
    onApplyFilter: (String) -> Unit,
    onApplyAdjustment: (ColorAdjustment) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (clip == null) {
        onClose()
        return
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedFilterId by remember(clip) { mutableStateOf(clip.filterId) }

    var brightness by remember(clip) { mutableFloatStateOf(clip.colorAdjustment.brightness) }
    var contrast by remember(clip) { mutableFloatStateOf(clip.colorAdjustment.contrast) }
    var saturation by remember(clip) { mutableFloatStateOf(clip.colorAdjustment.saturation) }
    var temperature by remember(clip) { mutableFloatStateOf(clip.colorAdjustment.temperature) }
    var vignette by remember(clip) { mutableFloatStateOf(clip.colorAdjustment.vignette) }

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
                    Icons.Default.Tune,
                    contentDescription = null,
                    tint = StudioPrimary,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Color Grading & LUT Filters",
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

        // Tabs (Filters LUTs vs Manual Pro Adjustments)
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = StudioSurfaceVariant,
            contentColor = Color.White,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                    color = StudioPrimary
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("LUT FILTERS", fontWeight = FontWeight.Bold) }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("PRO ADJUSTMENTS", fontWeight = FontWeight.Bold) }
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (selectedTab == 0) {
            // Filters Grid / List
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(PresetsCatalog.availableFilters) { filter ->
                    val isSelected = selectedFilterId == filter.id
                    Surface(
                        onClick = {
                            selectedFilterId = filter.id
                            onApplyFilter(filter.id)
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = StudioSurfaceVariant,
                        border = androidx.compose.foundation.BorderStroke(
                            2.dp,
                            if (isSelected) StudioPrimary else StudioBorder
                        ),
                        modifier = Modifier.width(90.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(60.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        Brush.linearGradient(
                                            filter.previewGradientColors.map { Color(it) }
                                        )
                                    )
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = filter.name,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) StudioPrimary else Color.White
                                ),
                                maxLines = 1
                            )
                            Text(
                                text = filter.category,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 8.sp,
                                    color = Color.White.copy(alpha = 0.5f)
                                )
                            )
                        }
                    }
                }
            }
        } else {
            // Pro Adjustments Sliders
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Brightness
                AdjustmentSlider(
                    label = "Brightness",
                    value = brightness,
                    range = -50f..50f,
                    onValueChange = {
                        brightness = it
                        onApplyAdjustment(ColorAdjustment(brightness, contrast, saturation, temperature, vignette = vignette))
                    }
                )

                // Contrast
                AdjustmentSlider(
                    label = "Contrast",
                    value = contrast,
                    range = -50f..50f,
                    onValueChange = {
                        contrast = it
                        onApplyAdjustment(ColorAdjustment(brightness, contrast, saturation, temperature, vignette = vignette))
                    }
                )

                // Saturation
                AdjustmentSlider(
                    label = "Saturation",
                    value = saturation,
                    range = -100f..100f,
                    onValueChange = {
                        saturation = it
                        onApplyAdjustment(ColorAdjustment(brightness, contrast, saturation, temperature, vignette = vignette))
                    }
                )

                // Temperature
                AdjustmentSlider(
                    label = "Warmth / Temperature",
                    value = temperature,
                    range = -50f..50f,
                    onValueChange = {
                        temperature = it
                        onApplyAdjustment(ColorAdjustment(brightness, contrast, saturation, temperature, vignette = vignette))
                    }
                )

                // Vignette
                AdjustmentSlider(
                    label = "Cinematic Vignette",
                    value = vignette,
                    range = 0f..100f,
                    onValueChange = {
                        vignette = it
                        onApplyAdjustment(ColorAdjustment(brightness, contrast, saturation, temperature, vignette = vignette))
                    }
                )
            }
        }
    }
}

@Composable
fun AdjustmentSlider(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.bodySmall.copy(color = Color.White))
            Text(
                "${value.toInt()}",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = StudioSecondary
                )
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = StudioSecondary,
                activeTrackColor = StudioSecondary,
                inactiveTrackColor = StudioSurfaceHighlight
            )
        )
    }
}
