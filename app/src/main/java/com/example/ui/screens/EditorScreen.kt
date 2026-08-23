package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.TrackType
import com.example.ui.components.ActionToolbar
import com.example.ui.components.AddClipDialog
import com.example.ui.components.AspectRatioPicker
import com.example.ui.components.AudioStudio
import com.example.ui.components.CaptionsStudio
import com.example.ui.components.ChromaKeyEditor
import com.example.ui.components.ColorAdjustEditor
import com.example.ui.components.ExportDialog
import com.example.ui.components.KeyframeEditor
import com.example.ui.components.MultiTrackTimeline
import com.example.ui.components.PreviewCanvas
import com.example.ui.components.SpeedCurveEditor
import com.example.ui.components.StickersAndFxPicker
import com.example.ui.components.TransitionsPicker
import com.example.ui.theme.StudioBackground
import com.example.ui.theme.StudioPrimary
import com.example.ui.theme.StudioSecondary
import com.example.ui.theme.StudioSurface
import com.example.viewmodel.ActiveEditorSheet
import com.example.viewmodel.VideoEditorViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorScreen(
    viewModel: VideoEditorViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    var isSafeZoneVisible by remember { mutableStateOf(false) }
    var isFullscreen by remember { mutableStateOf(false) }

    val selectedClip = uiState.clips.firstOrNull { it.id == uiState.selectedClipId }
    val activeAudioClip = uiState.clips.firstOrNull { it.trackType == TrackType.AUDIO }
    val projectName = uiState.currentProject?.title ?: "NovaCut Project"

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(StudioBackground),
        containerColor = StudioBackground,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = projectName,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${uiState.aspectRatio.name.replace("_", ":")} • ${uiState.clips.size} clips • Auto-Saved",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = StudioSecondary,
                                fontSize = 10.sp
                            )
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.testTag("btn_back")
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to Projects",
                            tint = Color.White
                        )
                    }
                },
                actions = {
                    Button(
                        onClick = { viewModel.openSheet(ActiveEditorSheet.EXPORT) },
                        colors = ButtonDefaults.buttonColors(containerColor = StudioPrimary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .testTag("btn_top_export")
                    ) {
                        Icon(
                            Icons.Default.FileDownload,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            "EXPORT",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = StudioSurface,
                    titleContentColor = Color.White
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(StudioBackground)
        ) {
            // 1. PREVIEW CANVAS
            PreviewCanvas(
                aspectRatio = uiState.aspectRatio,
                clips = uiState.clips,
                playheadMs = uiState.playheadMs,
                totalDurationMs = uiState.totalDurationMs,
                isPlaying = uiState.isPlaying,
                selectedClipId = uiState.selectedClipId,
                isSafeZoneVisible = isSafeZoneVisible,
                isFullscreen = isFullscreen,
                onTogglePlayPause = { viewModel.togglePlayPause() },
                onStepFrame = { forward -> viewModel.stepFrame(forward) },
                onToggleSafeZone = { isSafeZoneVisible = !isSafeZoneVisible },
                onToggleFullscreen = { isFullscreen = !isFullscreen },
                onOpenAspectRatio = { viewModel.openSheet(ActiveEditorSheet.ASPECT_RATIO) },
                onTransformUpdate = { clipId, x, y, scale, rot ->
                    viewModel.updateTransform(clipId, x, y, scale, rot)
                },
                modifier = Modifier.weight(if (isFullscreen) 1.8f else 1.0f)
            )

            // 2. MULTI-TRACK TIMELINE
            MultiTrackTimeline(
                clips = uiState.clips,
                playheadMs = uiState.playheadMs,
                totalDurationMs = uiState.totalDurationMs,
                zoomDpPerSec = uiState.timelineZoomDpPerSec,
                selectedClipId = uiState.selectedClipId,
                beatMarkers = uiState.activeBeatMarkers,
                onSeek = { ms -> viewModel.seekTo(ms) },
                onSelectClip = { id -> viewModel.selectClip(id) },
                onTrimLeft = { clipId, delta -> viewModel.trimClipLeft(clipId, delta) },
                onTrimRight = { clipId, delta -> viewModel.trimClipRight(clipId, delta) },
                onOpenAddMedia = { viewModel.openSheet(ActiveEditorSheet.ADD_CLIP) },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1.0f)
            )

            // 3. ACTION TOOLBAR
            ActionToolbar(
                selectedClipId = uiState.selectedClipId,
                canUndo = uiState.canUndo,
                canRedo = uiState.canRedo,
                onUndo = { viewModel.undo() },
                onRedo = { viewModel.redo() },
                onSplit = { viewModel.splitClipAtPlayhead() },
                onSpeed = { viewModel.openSheet(ActiveEditorSheet.SPEED_VELOCITY) },
                onKeyframes = { viewModel.openSheet(ActiveEditorSheet.KEYFRAMES) },
                onColorAdjust = { viewModel.openSheet(ActiveEditorSheet.COLOR_ADJUST) },
                onCaptions = { viewModel.openSheet(ActiveEditorSheet.CAPTIONS_STUDIO) },
                onAudio = { viewModel.openSheet(ActiveEditorSheet.AUDIO_STUDIO) },
                onTransitions = { viewModel.openSheet(ActiveEditorSheet.TRANSITIONS) },
                onChromaKey = { viewModel.openSheet(ActiveEditorSheet.CHROMA_KEY) },
                onEffects = { viewModel.openSheet(ActiveEditorSheet.EFFECTS_FILTERS) },
                onStickers = { viewModel.openSheet(ActiveEditorSheet.STICKERS) },
                onAddOverlay = { viewModel.openSheet(ActiveEditorSheet.ADD_CLIP) },
                onDuplicate = {
                    uiState.selectedClipId?.let { viewModel.duplicateClip(it) }
                },
                onDelete = {
                    uiState.selectedClipId?.let { viewModel.deleteClip(it) }
                },
                modifier = Modifier.fillMaxWidth()
            )
        }

        // TOOL BOTTOM SHEETS & MODALS
        when (uiState.activeSheet) {
            ActiveEditorSheet.SPEED_VELOCITY -> {
                ModalBottomSheet(
                    onDismissRequest = { viewModel.closeSheet() },
                    containerColor = StudioSurface
                ) {
                    SpeedCurveEditor(
                        clip = selectedClip,
                        onApplySpeed = { speed, curve ->
                            selectedClip?.let {
                                viewModel.updateClipSpeed(it.id, speed, curve)
                            }
                        },
                        onClose = { viewModel.closeSheet() }
                    )
                }
            }
            ActiveEditorSheet.KEYFRAMES -> {
                ModalBottomSheet(
                    onDismissRequest = { viewModel.closeSheet() },
                    containerColor = StudioSurface
                ) {
                    KeyframeEditor(
                        clip = selectedClip,
                        playheadMs = uiState.playheadMs,
                        onAddKeyframe = { clipId ->
                            viewModel.addOrUpdateKeyframe(clipId)
                        },
                        onUpdateTransform = { clipId, x, y, scale, rot ->
                            viewModel.updateTransform(clipId, x, y, scale, rot)
                        },
                        onClose = { viewModel.closeSheet() }
                    )
                }
            }
            ActiveEditorSheet.COLOR_ADJUST, ActiveEditorSheet.EFFECTS_FILTERS -> {
                ModalBottomSheet(
                    onDismissRequest = { viewModel.closeSheet() },
                    containerColor = StudioSurface
                ) {
                    ColorAdjustEditor(
                        clip = selectedClip,
                        onApplyFilter = { filterId ->
                            selectedClip?.let {
                                viewModel.updateClipFilter(it.id, filterId)
                            }
                        },
                        onApplyAdjustment = { adj ->
                            selectedClip?.let {
                                viewModel.updateClipColorAdjustment(it.id, adj)
                            }
                        },
                        onClose = { viewModel.closeSheet() }
                    )
                }
            }
            ActiveEditorSheet.CAPTIONS_STUDIO -> {
                ModalBottomSheet(
                    onDismissRequest = { viewModel.closeSheet() },
                    containerColor = StudioSurface
                ) {
                    CaptionsStudio(
                        onAddCaption = { text, style, color ->
                            viewModel.addCaptionClip(text, style, color)
                        },
                        onClose = { viewModel.closeSheet() }
                    )
                }
            }
            ActiveEditorSheet.AUDIO_STUDIO -> {
                ModalBottomSheet(
                    onDismissRequest = { viewModel.closeSheet() },
                    containerColor = StudioSurface
                ) {
                    AudioStudio(
                        activeAudioClip = activeAudioClip,
                        onAddAudio = { trackPreset ->
                            viewModel.addAudioTrack(trackPreset)
                        },
                        onUpdateVolume = { vol, _, _ ->
                            activeAudioClip?.let {
                                viewModel.updateClipVolume(it.id, vol, 400L, 500L)
                            }
                        },
                        onAutoBeatSync = {
                            viewModel.autoBeatSyncCuts()
                        },
                        onClose = { viewModel.closeSheet() }
                    )
                }
            }
            ActiveEditorSheet.TRANSITIONS -> {
                ModalBottomSheet(
                    onDismissRequest = { viewModel.closeSheet() },
                    containerColor = StudioSurface
                ) {
                    TransitionsPicker(
                        clip = selectedClip,
                        onApplyTransition = { trans, dur ->
                            selectedClip?.let {
                                viewModel.updateClipTransition(it.id, trans, dur)
                            }
                        },
                        onClose = { viewModel.closeSheet() }
                    )
                }
            }
            ActiveEditorSheet.CHROMA_KEY -> {
                ModalBottomSheet(
                    onDismissRequest = { viewModel.closeSheet() },
                    containerColor = StudioSurface
                ) {
                    ChromaKeyEditor(
                        clip = selectedClip,
                        onApplyChromaKey = { enabled, color, intensity ->
                            selectedClip?.let {
                                viewModel.updateClipChromaKey(it.id, enabled, color, intensity)
                            }
                        },
                        onClose = { viewModel.closeSheet() }
                    )
                }
            }
            ActiveEditorSheet.STICKERS -> {
                ModalBottomSheet(
                    onDismissRequest = { viewModel.closeSheet() },
                    containerColor = StudioSurface
                ) {
                    StickersAndFxPicker(
                        onAddSticker = { emoji ->
                            viewModel.addStickerClip(emoji)
                        },
                        onClose = { viewModel.closeSheet() }
                    )
                }
            }
            ActiveEditorSheet.ASPECT_RATIO -> {
                ModalBottomSheet(
                    onDismissRequest = { viewModel.closeSheet() },
                    containerColor = StudioSurface
                ) {
                    AspectRatioPicker(
                        currentRatio = uiState.aspectRatio,
                        onSelectRatio = { ratio ->
                            viewModel.setAspectRatio(ratio)
                        },
                        onClose = { viewModel.closeSheet() }
                    )
                }
            }
            ActiveEditorSheet.ADD_CLIP -> {
                ModalBottomSheet(
                    onDismissRequest = { viewModel.closeSheet() },
                    containerColor = StudioSurface
                ) {
                    AddClipDialog(
                        playheadMs = uiState.playheadMs,
                        onAddClip = { clip ->
                            viewModel.addTrackClip(clip)
                        },
                        onClose = { viewModel.closeSheet() }
                    )
                }
            }
            ActiveEditorSheet.EXPORT -> {
                ModalBottomSheet(
                    onDismissRequest = {
                        if (!uiState.exportState.isExporting || uiState.exportState.isFinished) {
                            viewModel.dismissExport()
                        }
                    },
                    containerColor = StudioSurface
                ) {
                    ExportDialog(
                        exportState = uiState.exportState,
                        totalDurationMs = uiState.totalDurationMs,
                        onStartExport = { res, fps, bitrate ->
                            viewModel.startExport(res, fps, bitrate)
                        },
                        onClose = { viewModel.dismissExport() }
                    )
                }
            }
            ActiveEditorSheet.NONE -> {}
        }
    }
}
