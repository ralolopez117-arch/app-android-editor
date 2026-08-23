package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.PresetsCatalog
import com.example.data.db.NovaCutDatabase
import com.example.data.model.AspectRatio
import com.example.data.model.AudioTrackPreset
import com.example.data.model.ColorAdjustment
import com.example.data.model.ExportFps
import com.example.data.model.ExportResolution
import com.example.data.model.Keyframe
import com.example.data.model.ProjectEntity
import com.example.data.model.SpeedCurveType
import com.example.data.model.TemplatePreset
import com.example.data.model.TrackClip
import com.example.data.model.TrackType
import com.example.data.model.TransitionType
import com.example.data.repository.ProjectRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.UUID

enum class ActiveEditorSheet {
    NONE,
    SPEED_VELOCITY,
    KEYFRAMES,
    COLOR_ADJUST,
    CAPTIONS_STUDIO,
    AUDIO_STUDIO,
    TRANSITIONS,
    EFFECTS_FILTERS,
    CHROMA_KEY,
    STICKERS,
    ASPECT_RATIO,
    ADD_CLIP,
    EXPORT
}

data class ExportState(
    val isExporting: Boolean = false,
    val progress: Float = 0f,
    val currentFrame: Int = 0,
    val totalFrames: Int = 360,
    val resolution: ExportResolution = ExportResolution.FHD_1080P,
    val fps: ExportFps = ExportFps.FPS_60,
    val bitrateMbps: Float = 24.0f,
    val isFinished: Boolean = false,
    val outputSizeBytes: Long = 0L,
    val filePath: String = ""
)

data class EditorUiState(
    val currentProject: ProjectEntity? = null,
    val clips: List<TrackClip> = emptyList(),
    val playheadMs: Long = 0L,
    val isPlaying: Boolean = false,
    val totalDurationMs: Long = 15000L,
    val selectedClipId: String? = null,
    val activeSheet: ActiveEditorSheet = ActiveEditorSheet.NONE,
    val aspectRatio: AspectRatio = AspectRatio.NINE_SIXTEEN,
    val timelineZoomDpPerSec: Float = 50f, // Zoom factor for timeline
    val isMagnetSnapEnabled: Boolean = true,
    val isSafeZoneGuideVisible: Boolean = false,
    val isFullscreenPreview: Boolean = false,
    val canUndo: Boolean = false,
    val canRedo: Boolean = false,
    val activeBeatMarkers: List<Long> = emptyList(),
    val exportState: ExportState = ExportState(),
    val toastMessage: String? = null
)

class VideoEditorViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ProjectRepository

    private val _uiState = MutableStateFlow(EditorUiState())
    val uiState: StateFlow<EditorUiState> = _uiState.asStateFlow()

    private val undoStack = mutableListOf<List<TrackClip>>()
    private val redoStack = mutableListOf<List<TrackClip>>()

    private var playbackJob: Job? = null

    init {
        val db = NovaCutDatabase.getDatabase(application)
        repository = ProjectRepository(db.projectDao())
        viewModelScope.launch {
            repository.ensureInitialData()
        }
    }

    val projects: StateFlow<List<ProjectEntity>> = repository.allProjects
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun openProject(project: ProjectEntity) {
        val deserializedClips = PresetsCatalog.deserializeClips(project.clipsJson)
        val clips = if (deserializedClips.isEmpty()) PresetsCatalog.createDefaultProjectClips() else deserializedClips
        val calculatedDuration = calculateTotalDuration(clips)
        val aspect = try {
            AspectRatio.valueOf(project.aspectRatio)
        } catch (e: Exception) {
            AspectRatio.NINE_SIXTEEN
        }

        undoStack.clear()
        redoStack.clear()

        _uiState.update {
            it.copy(
                currentProject = project,
                clips = clips,
                totalDurationMs = calculatedDuration,
                playheadMs = 0L,
                isPlaying = false,
                selectedClipId = clips.firstOrNull { c -> c.trackType == TrackType.VIDEO }?.id,
                activeSheet = ActiveEditorSheet.NONE,
                aspectRatio = aspect,
                canUndo = false,
                canRedo = false
            )
        }
        updateBeatMarkers()
    }

    fun createNewProject(
        title: String,
        aspectRatio: AspectRatio = AspectRatio.NINE_SIXTEEN,
        resolution: ExportResolution = ExportResolution.FHD_1080P,
        fps: ExportFps = ExportFps.FPS_60
    ) {
        viewModelScope.launch {
            val starterClips = PresetsCatalog.createDefaultProjectClips()
            val newProj = ProjectEntity(
                id = UUID.randomUUID().toString(),
                title = if (title.isBlank()) "Untitled Cut ${System.currentTimeMillis() % 1000}" else title,
                aspectRatio = aspectRatio.name,
                resolution = resolution.name,
                fps = fps.value,
                durationMs = calculateTotalDuration(starterClips),
                thumbnailRes = starterClips.firstOrNull()?.resourceName ?: "sample_cyber_city",
                clipsJson = PresetsCatalog.serializeClips(starterClips)
            )
            repository.saveProject(newProj)
            openProject(newProj)
        }
    }

    fun loadTemplate(template: TemplatePreset) {
        viewModelScope.launch {
            val newProj = ProjectEntity(
                id = UUID.randomUUID().toString(),
                title = "${template.title} Draft",
                aspectRatio = template.aspectRatio.name,
                resolution = ExportResolution.FHD_1080P.name,
                fps = 60,
                durationMs = template.durationMs,
                thumbnailRes = template.thumbnailRes,
                clipsJson = PresetsCatalog.serializeClips(template.initialClips)
            )
            repository.saveProject(newProj)
            openProject(newProj)
        }
    }

    fun deleteProject(id: String) {
        viewModelScope.launch {
            repository.deleteProject(id)
            if (_uiState.value.currentProject?.id == id) {
                _uiState.update { it.copy(currentProject = null) }
            }
        }
    }

    fun duplicateProject(project: ProjectEntity) {
        viewModelScope.launch {
            val dup = project.copy(
                id = UUID.randomUUID().toString(),
                title = "${project.title} (Copy)",
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )
            repository.saveProject(dup)
        }
    }

    fun closeProject() {
        pausePlayback()
        saveCurrentProjectState()
        _uiState.update { it.copy(currentProject = null) }
    }

    fun togglePlayPause() {
        if (_uiState.value.isPlaying) {
            pausePlayback()
        } else {
            startPlayback()
        }
    }

    fun startPlayback() {
        if (_uiState.value.isPlaying) return
        playbackJob?.cancel()

        // If at end, loop to beginning
        if (_uiState.value.playheadMs >= _uiState.value.totalDurationMs) {
            _uiState.update { it.copy(playheadMs = 0L) }
        }

        _uiState.update { it.copy(isPlaying = true) }

        playbackJob = viewModelScope.launch {
            val frameIntervalMs = 33L // ~30fps preview loop
            while (isActive && _uiState.value.isPlaying) {
                delay(frameIntervalMs)
                _uiState.update { state ->
                    val nextPos = state.playheadMs + frameIntervalMs
                    if (nextPos >= state.totalDurationMs) {
                        state.copy(playheadMs = 0L) // Loop playback
                    } else {
                        state.copy(playheadMs = nextPos)
                    }
                }
            }
        }
    }

    fun pausePlayback() {
        playbackJob?.cancel()
        playbackJob = null
        _uiState.update { it.copy(isPlaying = false) }
    }

    fun seekTo(positionMs: Long) {
        val clamped = positionMs.coerceIn(0L, _uiState.value.totalDurationMs)
        val finalPos = if (_uiState.value.isMagnetSnapEnabled) {
            findSnapPoint(clamped)
        } else clamped

        _uiState.update { it.copy(playheadMs = finalPos) }
    }

    fun stepFrame(forward: Boolean) {
        pausePlayback()
        val delta = if (forward) 33L else -33L
        val newPos = (_uiState.value.playheadMs + delta).coerceIn(0L, _uiState.value.totalDurationMs)
        _uiState.update { it.copy(playheadMs = newPos) }
    }

    private fun findSnapPoint(pos: Long, thresholdMs: Long = 180L): Long {
        val cutPoints = mutableListOf<Long>()
        cutPoints.add(0L)
        cutPoints.add(_uiState.value.totalDurationMs)

        _uiState.value.clips.forEach { clip ->
            cutPoints.add(clip.startTimeMs)
            cutPoints.add(clip.startTimeMs + clip.durationMs)
        }
        _uiState.value.activeBeatMarkers.forEach { beat ->
            cutPoints.add(beat)
        }

        val nearest = cutPoints.minByOrNull { kotlin.math.abs(it - pos) } ?: pos
        return if (kotlin.math.abs(nearest - pos) <= thresholdMs) nearest else pos
    }

    fun selectClip(clipId: String?) {
        _uiState.update { it.copy(selectedClipId = clipId) }
    }

    fun openSheet(sheet: ActiveEditorSheet) {
        pausePlayback()
        _uiState.update { it.copy(activeSheet = sheet) }
    }

    fun closeSheet() {
        _uiState.update { it.copy(activeSheet = ActiveEditorSheet.NONE) }
    }

    fun setTimelineZoom(scale: Float) {
        _uiState.update { it.copy(timelineZoomDpPerSec = scale.coerceIn(20f, 150f)) }
    }

    fun toggleMagnetSnap() {
        _uiState.update { it.copy(isMagnetSnapEnabled = !it.isMagnetSnapEnabled) }
    }

    fun toggleSafeZoneGuides() {
        _uiState.update { it.copy(isSafeZoneGuideVisible = !it.isSafeZoneGuideVisible) }
    }

    fun toggleFullscreenPreview() {
        _uiState.update { it.copy(isFullscreenPreview = !it.isFullscreenPreview) }
    }

    fun setAspectRatio(ratio: AspectRatio) {
        _uiState.update { it.copy(aspectRatio = ratio) }
        saveCurrentProjectState()
    }

    // --- TIMELINE CUT & CLIP OPERATIONS ---

    private fun pushHistory() {
        undoStack.add(_uiState.value.clips)
        redoStack.clear()
        if (undoStack.size > 25) undoStack.removeAt(0)
        _uiState.update { it.copy(canUndo = true, canRedo = false) }
    }

    fun undo() {
        if (undoStack.isEmpty()) return
        val current = _uiState.value.clips
        val previous = undoStack.removeAt(undoStack.lastIndex)
        redoStack.add(current)
        val calculatedDuration = calculateTotalDuration(previous)
        _uiState.update {
            it.copy(
                clips = previous,
                totalDurationMs = calculatedDuration,
                canUndo = undoStack.isNotEmpty(),
                canRedo = true
            )
        }
        saveCurrentProjectState()
    }

    fun redo() {
        if (redoStack.isEmpty()) return
        val current = _uiState.value.clips
        val next = redoStack.removeAt(redoStack.lastIndex)
        undoStack.add(current)
        val calculatedDuration = calculateTotalDuration(next)
        _uiState.update {
            it.copy(
                clips = next,
                totalDurationMs = calculatedDuration,
                canUndo = true,
                canRedo = redoStack.isNotEmpty()
            )
        }
        saveCurrentProjectState()
    }

    fun splitClipAtPlayhead() {
        val playhead = _uiState.value.playheadMs
        val selectedId = _uiState.value.selectedClipId

        // Find candidate clip to split: either selected clip or the main video clip under playhead
        val candidate = _uiState.value.clips.firstOrNull { clip ->
            (selectedId != null && clip.id == selectedId && playhead > clip.startTimeMs && playhead < clip.startTimeMs + clip.durationMs) ||
            (selectedId == null && clip.trackType == TrackType.VIDEO && playhead > clip.startTimeMs && playhead < clip.startTimeMs + clip.durationMs)
        } ?: return

        pushHistory()

        val splitOffset = playhead - candidate.startTimeMs
        val firstPart = candidate.copy(durationMs = splitOffset)
        val secondPart = candidate.copy(
            id = UUID.randomUUID().toString(),
            title = "${candidate.title} (Part 2)",
            startTimeMs = playhead,
            durationMs = candidate.durationMs - splitOffset,
            trimStartMs = candidate.trimStartMs + splitOffset
        )

        val updatedClips = _uiState.value.clips.map { clip ->
            if (clip.id == candidate.id) firstPart else clip
        }.toMutableList().apply {
            add(secondPart)
        }

        val sortedClips = updatedClips.sortedBy { it.startTimeMs }
        val newDuration = calculateTotalDuration(sortedClips)

        _uiState.update {
            it.copy(
                clips = sortedClips,
                selectedClipId = secondPart.id,
                totalDurationMs = newDuration,
                toastMessage = "Clip split at ${formatTime(playhead)}"
            )
        }
        saveCurrentProjectState()
    }

    fun trimClipLeft(clipId: String, deltaMs: Long) {
        val target = _uiState.value.clips.firstOrNull { it.id == clipId } ?: return
        if (target.durationMs - deltaMs < 400L) return

        pushHistory()
        val newClips = _uiState.value.clips.map { clip ->
            if (clip.id == clipId) {
                clip.copy(
                    startTimeMs = clip.startTimeMs + deltaMs,
                    durationMs = clip.durationMs - deltaMs,
                    trimStartMs = clip.trimStartMs + deltaMs
                )
            } else clip
        }
        _uiState.update { it.copy(clips = newClips, totalDurationMs = calculateTotalDuration(newClips)) }
        saveCurrentProjectState()
    }

    fun trimClipRight(clipId: String, deltaMs: Long) {
        val target = _uiState.value.clips.firstOrNull { it.id == clipId } ?: return
        if (target.durationMs + deltaMs < 400L) return

        pushHistory()
        val newClips = _uiState.value.clips.map { clip ->
            if (clip.id == clipId) {
                clip.copy(
                    durationMs = clip.durationMs + deltaMs,
                    trimEndMs = clip.trimEndMs + deltaMs
                )
            } else clip
        }
        _uiState.update { it.copy(clips = newClips, totalDurationMs = calculateTotalDuration(newClips)) }
        saveCurrentProjectState()
    }

    fun duplicateClip(clipId: String) {
        val target = _uiState.value.clips.firstOrNull { it.id == clipId } ?: return
        pushHistory()

        val duplicated = target.copy(
            id = UUID.randomUUID().toString(),
            title = "${target.title} (Copy)",
            startTimeMs = target.startTimeMs + target.durationMs
        )

        val updated = _uiState.value.clips.toMutableList().apply { add(duplicated) }
        _uiState.update {
            it.copy(
                clips = updated,
                selectedClipId = duplicated.id,
                totalDurationMs = calculateTotalDuration(updated),
                toastMessage = "Clip duplicated"
            )
        }
        saveCurrentProjectState()
    }

    fun deleteClip(clipId: String) {
        pushHistory()
        val updated = _uiState.value.clips.filterNot { it.id == clipId }
        _uiState.update {
            it.copy(
                clips = updated,
                selectedClipId = null,
                totalDurationMs = calculateTotalDuration(updated),
                toastMessage = "Clip removed"
            )
        }
        saveCurrentProjectState()
    }

    fun updateClipSpeed(clipId: String, speed: Float, curve: SpeedCurveType) {
        pushHistory()
        val updated = _uiState.value.clips.map { clip ->
            if (clip.id == clipId) {
                val newDuration = (clip.sourceDurationMs / speed).toLong().coerceAtLeast(300L)
                clip.copy(speed = speed, speedCurve = curve, durationMs = newDuration)
            } else clip
        }
        _uiState.update { it.copy(clips = updated, totalDurationMs = calculateTotalDuration(updated)) }
        saveCurrentProjectState()
    }

    fun updateClipVolume(clipId: String, volume: Float, fadeInMs: Long, fadeOutMs: Long) {
        val updated = _uiState.value.clips.map { clip ->
            if (clip.id == clipId) {
                clip.copy(volume = volume, fadeInMs = fadeInMs, fadeOutMs = fadeOutMs)
            } else clip
        }
        _uiState.update { it.copy(clips = updated) }
        saveCurrentProjectState()
    }

    fun updateClipFilter(clipId: String, filterId: String) {
        pushHistory()
        val updated = _uiState.value.clips.map { clip ->
            if (clip.id == clipId) clip.copy(filterId = filterId) else clip
        }
        _uiState.update { it.copy(clips = updated) }
        saveCurrentProjectState()
    }

    fun updateClipColorAdjustment(clipId: String, adjustment: ColorAdjustment) {
        val updated = _uiState.value.clips.map { clip ->
            if (clip.id == clipId) clip.copy(colorAdjustment = adjustment) else clip
        }
        _uiState.update { it.copy(clips = updated) }
    }

    fun updateClipTransition(clipId: String, transition: TransitionType, durationMs: Long = 500L) {
        pushHistory()
        val updated = _uiState.value.clips.map { clip ->
            if (clip.id == clipId) clip.copy(transitionIn = transition, transitionDurationMs = durationMs) else clip
        }
        _uiState.update { it.copy(clips = updated) }
        saveCurrentProjectState()
    }

    fun updateClipChromaKey(clipId: String, enabled: Boolean, color: Long, intensity: Float) {
        val updated = _uiState.value.clips.map { clip ->
            if (clip.id == clipId) clip.copy(chromaKeyEnabled = enabled, chromaKeyColor = color, chromaKeyIntensity = intensity) else clip
        }
        _uiState.update { it.copy(clips = updated) }
    }

    fun addOrUpdateKeyframe(clipId: String) {
        val target = _uiState.value.clips.firstOrNull { it.id == clipId } ?: return
        val playhead = _uiState.value.playheadMs
        val relativeTime = (playhead - target.startTimeMs).coerceIn(0L, target.durationMs)

        val existingKfIndex = target.keyframes.indexOfFirst { kotlin.math.abs(it.timeMs - relativeTime) < 100L }
        val newKf = Keyframe(
            timeMs = relativeTime,
            posX = target.posX,
            posY = target.posY,
            scale = target.scale,
            rotation = target.rotation,
            opacity = target.opacity
        )

        val newKeyframes = target.keyframes.toMutableList().apply {
            if (existingKfIndex >= 0) {
                set(existingKfIndex, newKf)
            } else {
                add(newKf)
                sortBy { it.timeMs }
            }
        }

        val updated = _uiState.value.clips.map { clip ->
            if (clip.id == clipId) clip.copy(keyframes = newKeyframes) else clip
        }
        _uiState.update { it.copy(clips = updated, toastMessage = "Keyframe set at ${formatTime(playhead)}") }
        saveCurrentProjectState()
    }

    fun updateTransform(clipId: String, posX: Float, posY: Float, scale: Float, rotation: Float) {
        val updated = _uiState.value.clips.map { clip ->
            if (clip.id == clipId) {
                clip.copy(posX = posX, posY = posY, scale = scale.coerceIn(0.2f, 3.5f), rotation = rotation)
            } else clip
        }
        _uiState.update { it.copy(clips = updated) }
    }

    fun addTrackClip(clip: TrackClip) {
        pushHistory()
        val updated = _uiState.value.clips.toMutableList().apply { add(clip) }
        _uiState.update {
            it.copy(
                clips = updated,
                selectedClipId = clip.id,
                totalDurationMs = calculateTotalDuration(updated),
                toastMessage = "Added ${clip.trackType.label}"
            )
        }
        saveCurrentProjectState()
    }

    fun addAudioTrack(audioPreset: AudioTrackPreset) {
        val newClip = TrackClip(
            trackType = TrackType.AUDIO,
            title = audioPreset.title,
            startTimeMs = _uiState.value.playheadMs,
            durationMs = audioPreset.durationMs.coerceAtMost(_uiState.value.totalDurationMs - _uiState.value.playheadMs).coerceAtLeast(3000L),
            volume = 0.9f,
            fadeInMs = 400L,
            fadeOutMs = 500L
        )
        addTrackClip(newClip)
        updateBeatMarkers()
    }

    fun addCaptionClip(text: String, style: String = "VIRAL_BOUNCE", color: Long = 0xFFFACC15) {
        val newClip = TrackClip(
            trackType = TrackType.TEXT,
            title = "Caption: $text",
            startTimeMs = _uiState.value.playheadMs,
            durationMs = 3000L,
            textCaption = text,
            textStyle = style,
            textColor = color,
            posY = 320f,
            scale = 1.1f
        )
        addTrackClip(newClip)
    }

    fun addStickerClip(emoji: String) {
        val newClip = TrackClip(
            trackType = TrackType.STICKER,
            title = "Sticker $emoji",
            startTimeMs = _uiState.value.playheadMs,
            durationMs = 2500L,
            stickerEmoji = emoji,
            scale = 1.3f
        )
        addTrackClip(newClip)
    }

    fun autoBeatSyncCuts() {
        val audioPreset = PresetsCatalog.audioTracks.firstOrNull() ?: return
        val beats = audioPreset.beatOffsetsMs
        if (beats.isEmpty()) return

        pushHistory()
        // Split/align main video clips to beat markers
        val videoClips = _uiState.value.clips.filter { it.trackType == TrackType.VIDEO }
        if (videoClips.isEmpty()) return

        val syncedClips = mutableListOf<TrackClip>()
        var currentStart = 0L

        beats.take(6).forEachIndexed { index, beatMs ->
            if (beatMs > currentStart + 500L) {
                val clipRes = if (index % 2 == 0) "sample_vlog_sunset" else "sample_cyber_city"
                syncedClips.add(
                    TrackClip(
                        trackType = TrackType.VIDEO,
                        title = "Beat Cut ${index + 1}",
                        startTimeMs = currentStart,
                        durationMs = beatMs - currentStart,
                        resourceName = clipRes,
                        transitionIn = TransitionType.FLASH_WHITE,
                        speedCurve = SpeedCurveType.HERO
                    )
                )
                currentStart = beatMs
            }
        }

        // Keep rest of tracks (Audio, Text, PIP)
        val nonVideo = _uiState.value.clips.filterNot { it.trackType == TrackType.VIDEO }
        val finalClips = (syncedClips + nonVideo).sortedBy { it.startTimeMs }

        _uiState.update {
            it.copy(
                clips = finalClips,
                totalDurationMs = calculateTotalDuration(finalClips),
                toastMessage = "⚡ Auto Beat-Sync Applied to ${syncedClips.size} cuts!"
            )
        }
        saveCurrentProjectState()
    }

    private fun updateBeatMarkers() {
        val audioClip = _uiState.value.clips.firstOrNull { it.trackType == TrackType.AUDIO }
        if (audioClip != null) {
            val preset = PresetsCatalog.audioTracks.firstOrNull { it.title == audioClip.title }
            _uiState.update { it.copy(activeBeatMarkers = preset?.beatOffsetsMs ?: emptyList()) }
        } else {
            _uiState.update { it.copy(activeBeatMarkers = emptyList()) }
        }
    }

    // --- EXPORT SIMULATION ENGINE ---

    fun startExport(resolution: ExportResolution, fps: ExportFps, bitrateMbps: Float) {
        val totalDuration = _uiState.value.totalDurationMs
        val totalFrames = (totalDuration / 1000f * fps.value).toInt().coerceAtLeast(30)
        val calculatedSize = (totalDuration / 1000f * bitrateMbps * 1024 * 1024 / 8).toLong()

        _uiState.update {
            it.copy(
                exportState = ExportState(
                    isExporting = true,
                    progress = 0f,
                    currentFrame = 0,
                    totalFrames = totalFrames,
                    resolution = resolution,
                    fps = fps,
                    bitrateMbps = bitrateMbps,
                    isFinished = false,
                    outputSizeBytes = calculatedSize,
                    filePath = "/storage/emulated/0/Movies/NovaCut_${System.currentTimeMillis()}.mp4"
                )
            )
        }

        viewModelScope.launch {
            val steps = 40
            for (i in 1..steps) {
                delay(75L)
                val p = i / steps.toFloat()
                val currentF = (p * totalFrames).toInt()
                _uiState.update {
                    it.copy(
                        exportState = it.exportState.copy(
                            progress = p,
                            currentFrame = currentF
                        )
                    )
                }
            }
            _uiState.update {
                it.copy(
                    exportState = it.exportState.copy(
                        progress = 1.0f,
                        currentFrame = totalFrames,
                        isFinished = true
                    )
                )
            }
        }
    }

    fun dismissExport() {
        _uiState.update { it.copy(exportState = ExportState(isExporting = false)) }
        closeSheet()
    }

    fun clearToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    private fun calculateTotalDuration(clips: List<TrackClip>): Long {
        val maxEndTime = clips.maxOfOrNull { it.startTimeMs + it.durationMs } ?: 10000L
        return maxEndTime.coerceAtLeast(4000L)
    }

    private fun saveCurrentProjectState() {
        val proj = _uiState.value.currentProject ?: return
        val currentClips = _uiState.value.clips
        val updated = proj.copy(
            aspectRatio = _uiState.value.aspectRatio.name,
            durationMs = _uiState.value.totalDurationMs,
            thumbnailRes = currentClips.firstOrNull { it.trackType == TrackType.VIDEO }?.resourceName ?: "sample_cyber_city",
            clipsJson = PresetsCatalog.serializeClips(currentClips),
            updatedAt = System.currentTimeMillis()
        )
        viewModelScope.launch {
            repository.saveProject(updated)
        }
    }

    private fun formatTime(ms: Long): String {
        val totalSeconds = ms / 1000
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        val centis = (ms % 1000) / 10
        return String.format("%02d:%02d.%02d", minutes, seconds, centis)
    }
}
