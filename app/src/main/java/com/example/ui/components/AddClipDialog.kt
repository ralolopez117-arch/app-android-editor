package com.example.ui.components

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.TrackClip
import com.example.data.model.TrackType
import com.example.ui.theme.PipTrackColor
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioPrimary
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceVariant
import com.example.ui.theme.VideoTrackColor

@Composable
fun AddClipDialog(
    playheadMs: Long,
    onAddClip: (TrackClip) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    val mediaItems = listOf(
        Pair("sample_vlog_sunset", "Golden Sunset Travel Vlog (4K)"),
        Pair("sample_cyber_city", "Cyberpunk Neon Night Drive"),
        Pair("sample_vlog_sunset", "Cinematic B-Roll Road Clip")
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
                    Icons.Default.Add,
                    contentDescription = null,
                    tint = StudioPrimary,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Add Media to Project",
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

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(mediaItems.size) { idx ->
                val (res, title) = mediaItems[idx]
                val drawableId = context.resources.getIdentifier(
                    res,
                    "drawable",
                    context.packageName
                ).let { if (it == 0) com.example.R.drawable.sample_vlog_sunset else it }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = StudioSurfaceVariant,
                    border = androidx.compose.foundation.BorderStroke(1.dp, StudioBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Image(
                                painter = painterResource(id = drawableId),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(RoundedCornerShape(8.dp))
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(title, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = Color.White))
                                Text("6.0s • 4K UHD Ultra", style = MaterialTheme.typography.labelSmall.copy(color = Color.White.copy(alpha = 0.5f)))
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            // Add to Main Video Track
                            Button(
                                onClick = {
                                    val clip = TrackClip(
                                        trackType = TrackType.VIDEO,
                                        title = title,
                                        startTimeMs = playheadMs,
                                        durationMs = 5000L,
                                        resourceName = res
                                    )
                                    onAddClip(clip)
                                    onClose()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = VideoTrackColor),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.testTag("btn_add_main_$idx")
                            ) {
                                Text("MAIN", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = Color.White))
                            }

                            // Add as PIP Overlay
                            Button(
                                onClick = {
                                    val clip = TrackClip(
                                        trackType = TrackType.OVERLAY,
                                        title = "PIP: $title",
                                        startTimeMs = playheadMs,
                                        durationMs = 4000L,
                                        resourceName = res,
                                        scale = 0.45f,
                                        posX = 140f,
                                        posY = -160f
                                    )
                                    onAddClip(clip)
                                    onClose()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = PipTrackColor),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.testTag("btn_add_pip_$idx")
                            ) {
                                Text("PIP", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = Color.White))
                            }
                        }
                    }
                }
            }
        }
    }
}
