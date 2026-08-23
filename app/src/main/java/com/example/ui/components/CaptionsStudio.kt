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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Subtitles
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PresetsCatalog
import com.example.ui.theme.StudioAccentYellow
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioPrimary
import com.example.ui.theme.StudioSecondary
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceVariant

@Composable
fun CaptionsStudio(
    onAddCaption: (String, String, Long) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    var customText by remember { mutableStateOf("") }
    var selectedStyle by remember { mutableStateOf("VIRAL_BOUNCE") }
    var selectedColor by remember { mutableStateOf(0xFFFACC15) }

    val styles = listOf(
        Pair("VIRAL_BOUNCE", "TikTok Bounce (Yellow Highlight)"),
        Pair("GLOW_NEON", "Cyber Neon Glow"),
        Pair("CINEMATIC_BOX", "Cinematic Subtitle Box"),
        Pair("RETRO_STROKE", "Retro Pop Stroke")
    )

    val colors = listOf(
        Pair(0xFFFACC15, "Viral Gold"),
        Pair(0xFF67E8F9, "Cyan Glow"),
        Pair(0xFFF43F5E, "Hot Red"),
        Pair(0xFFFFFFFF, "Clean White"),
        Pair(0xFFA78BFA, "Neon Purple")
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
                    Icons.Default.Subtitles,
                    contentDescription = null,
                    tint = StudioAccentYellow,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "AI Auto-Captions Studio",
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

        // Auto-Generate AI Captions Quick Bar
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = StudioPrimary.copy(alpha = 0.15f),
            border = androidx.compose.foundation.BorderStroke(1.dp, StudioPrimary.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = StudioPrimary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            "Smart Subtitles Engine",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = Color.White)
                        )
                    }
                    Text(
                        "Generate viral speech subtitles with animated kinetic styling",
                        style = MaterialTheme.typography.labelSmall.copy(color = Color.White.copy(alpha = 0.6f), fontSize = 10.sp)
                    )
                }

                Button(
                    onClick = {
                        val sample = PresetsCatalog.captionPresets.random()
                        onAddCaption(sample, selectedStyle, selectedColor)
                        onClose()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StudioPrimary),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.testTag("btn_auto_captions")
                ) {
                    Text("Auto Sub", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = Color.White))
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Custom Text Input
        OutlinedTextField(
            value = customText,
            onValueChange = { customText = it },
            placeholder = { Text("Write custom subtitle text...", color = Color.White.copy(alpha = 0.4f)) },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("input_custom_caption"),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = StudioAccentYellow,
                unfocusedBorderColor = StudioBorder,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            ),
            shape = RoundedCornerShape(10.dp)
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Style Selector
        Text(
            "Viral Typography Styles",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold, color = Color.White.copy(alpha = 0.8f))
        )

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp)
        ) {
            items(styles) { (key, label) ->
                val isSelected = selectedStyle == key
                Surface(
                    onClick = { selectedStyle = key },
                    shape = RoundedCornerShape(8.dp),
                    color = if (isSelected) StudioAccentYellow else StudioSurfaceVariant,
                    border = androidx.compose.foundation.BorderStroke(1.dp, if (isSelected) Color.White else StudioBorder)
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color.Black else Color.White
                        ),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }

        // Color chips
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
        ) {
            items(colors) { (hex, name) ->
                val isSelected = selectedColor == hex
                Surface(
                    onClick = { selectedColor = hex },
                    shape = RoundedCornerShape(8.dp),
                    color = StudioSurfaceVariant,
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, if (isSelected) Color.White else Color.Transparent)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .background(Color(hex), RoundedCornerShape(3.dp))
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(name, style = MaterialTheme.typography.labelSmall.copy(color = Color.White, fontSize = 10.sp))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Add Button
        Button(
            onClick = {
                val textToAdd = customText.ifBlank { PresetsCatalog.captionPresets.first() }
                onAddCaption(textToAdd, selectedStyle, selectedColor)
                onClose()
            },
            colors = ButtonDefaults.buttonColors(containerColor = StudioAccentYellow),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp)
                .testTag("btn_insert_caption")
        ) {
            Text("Insert Animated Subtitle", style = MaterialTheme.typography.labelLarge.copy(color = Color.Black, fontWeight = FontWeight.Bold))
        }
    }
}
