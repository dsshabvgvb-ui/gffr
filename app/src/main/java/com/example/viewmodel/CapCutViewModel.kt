package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.AppDatabase
import com.example.data.ProjectEntity
import com.example.data.ProjectRepository
import com.example.data.SampleDataProvider
import com.example.model.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class EditorTab {
    MAIN,
    EDIT_CLIP,
    AUDIO,
    TEXT,
    OVERLAY,
    EFFECTS,
    FILTERS,
    ADJUST,
    RATIO,
    CANVAS,
    AUTO_CAPTIONS
}

enum class ActiveModalSheet {
    EXPORT,
    SPEED_CURVE,
    AUTO_CAPTIONS_AI,
    SMART_CUTOUT,
    VOICEOVER_RECORDER,
    MUSIC_LIBRARY,
    SOUND_EFFECTS,
    TEXT_EDITOR,
    TRANSITION_PICKER,
    CLIP_ANIMATION,
    TELEPROMPTER_AI,
    SCRIPT_TO_VIDEO
}

class CapCutViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ProjectRepository

    val projects: StateFlow<List<ProjectEntity>>

    // Current Active Project in Editor
    private val _currentProject = MutableStateFlow<ProjectEntity?>(null)
    val currentProject: StateFlow<ProjectEntity?> = _currentProject.asStateFlow()

    // Timeline state
    private val _videoClips = MutableStateFlow<List<VideoClipItem>>(emptyList())
    val videoClips: StateFlow<List<VideoClipItem>> = _videoClips.asStateFlow()

    private val _selectedClipId = MutableStateFlow<String?>(null)
    val selectedClipId: StateFlow<String?> = _selectedClipId.asStateFlow()

    private val _audioTracks = MutableStateFlow<List<AudioTrackItem>>(emptyList())
    val audioTracks: StateFlow<List<AudioTrackItem>> = _audioTracks.asStateFlow()

    private val _selectedAudioId = MutableStateFlow<String?>(null)
    val selectedAudioId: StateFlow<String?> = _selectedAudioId.asStateFlow()

    private val _textOverlays = MutableStateFlow<List<TextOverlayItem>>(emptyList())
    val textOverlays: StateFlow<List<TextOverlayItem>> = _textOverlays.asStateFlow()

    private val _selectedTextId = MutableStateFlow<String?>(null)
    val selectedTextId: StateFlow<String?> = _selectedTextId.asStateFlow()

    private val _stickerOverlays = MutableStateFlow<List<StickerOverlayItem>>(emptyList())
    val stickerOverlays: StateFlow<List<StickerOverlayItem>> = _stickerOverlays.asStateFlow()

    private val _selectedStickerId = MutableStateFlow<String?>(null)
    val selectedStickerId: StateFlow<String?> = _selectedStickerId.asStateFlow()

    private val _aspectRatio = MutableStateFlow(AspectRatioType.RATIO_9_16)
    val aspectRatio: StateFlow<AspectRatioType> = _aspectRatio.asStateFlow()

    // Playback state
    private val _currentPlaybackMs = MutableStateFlow(0L)
    val currentPlaybackMs: StateFlow<Long> = _currentPlaybackMs.asStateFlow()

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _activeTab = MutableStateFlow(EditorTab.MAIN)
    val activeTab: StateFlow<EditorTab> = _activeTab.asStateFlow()

    private val _activeModal = MutableStateFlow<ActiveModalSheet?>(null)
    val activeModal: StateFlow<ActiveModalSheet?> = _activeModal.asStateFlow()

    // Export State
    private val _isExporting = MutableStateFlow(false)
    val isExporting: StateFlow<Boolean> = _isExporting.asStateFlow()

    private val _exportProgress = MutableStateFlow(0f)
    val exportProgress: StateFlow<Float> = _exportProgress.asStateFlow()

    private val _exportComplete = MutableStateFlow(false)
    val exportComplete: StateFlow<Boolean> = _exportComplete.asStateFlow()

    private val _exportStageText = MutableStateFlow("Preparing assets...")
    val exportStageText: StateFlow<String> = _exportStageText.asStateFlow()

    // Canvas Background
    private val _canvasBackgroundBlur = MutableStateFlow(2) // 0: None, 1: Low, 2: Med, 3: High
    val canvasBackgroundBlur: StateFlow<Int> = _canvasBackgroundBlur.asStateFlow()

    // Trending Templates
    private val _trendingTemplates = MutableStateFlow(SampleDataProvider.getTrendingTemplates())
    val trendingTemplates: StateFlow<List<TemplateItem>> = _trendingTemplates.asStateFlow()

    // AI Tools State
    private val _aiGeneratedScript = MutableStateFlow("")
    val aiGeneratedScript: StateFlow<String> = _aiGeneratedScript.asStateFlow()

    private val _isGeneratingAiCaptions = MutableStateFlow(false)
    val isGeneratingAiCaptions: StateFlow<Boolean> = _isGeneratingAiCaptions.asStateFlow()

    private var playbackJob: Job? = null

    val totalDurationMs: StateFlow<Long> = _videoClips.map { clips ->
        val sum = clips.sumOf { it.effectiveDurationMs }
        if (sum > 0L) sum else 1000L
    }.stateIn(viewModelScope, SharingStarted.Eagerly, 12000L)

    val currentClip: StateFlow<VideoClipItem?> = combine(_videoClips, _selectedClipId, _currentPlaybackMs) { clips, selectedId, playhead ->
        if (selectedId != null) {
            clips.find { it.id == selectedId }
        } else {
            getClipAtTime(clips, playhead)
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    init {
        val database = AppDatabase.getDatabase(application)
        repository = ProjectRepository(database.projectDao())

        projects = repository.allProjects.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

        viewModelScope.launch {
            repository.allProjects.firstOrNull().let { list ->
                if (list.isNullOrEmpty()) {
                    repository.seedInitialProjectsIfEmpty()
                }
            }
        }

        // Load default project for instant editing capability
        loadDefaultWorkspace()
    }

    private fun loadDefaultWorkspace() {
        _videoClips.value = SampleDataProvider.getInitialClips()
        _audioTracks.value = SampleDataProvider.getInitialAudioTracks()
        _textOverlays.value = SampleDataProvider.getInitialTextOverlays()
        _stickerOverlays.value = SampleDataProvider.getInitialStickers()
        _aspectRatio.value = AspectRatioType.RATIO_9_16
        _selectedClipId.value = _videoClips.value.firstOrNull()?.id
        _currentProject.value = ProjectEntity(
            id = 1L,
            title = "Cyberpunk TikTok Edit",
            totalDurationMs = 12000L,
            resolution = "1080P",
            fps = 60,
            aspectRatioName = "RATIO_9_16",
            coverResId = R.drawable.img_project_thumb_1,
            clipsCount = 3
        )
    }

    private fun getClipAtTime(clips: List<VideoClipItem>, timeMs: Long): VideoClipItem? {
        var accumulated = 0L
        for (clip in clips) {
            val end = accumulated + clip.effectiveDurationMs
            if (timeMs in accumulated..end) {
                return clip
            }
            accumulated = end
        }
        return clips.lastOrNull()
    }

    // Playback Engine
    fun togglePlayPause() {
        if (_isPlaying.value) {
            pausePlayback()
        } else {
            startPlayback()
        }
    }

    fun startPlayback() {
        _isPlaying.value = true
        playbackJob?.cancel()
        playbackJob = viewModelScope.launch {
            val frameIntervalMs = 33L // ~30 FPS ticker
            while (isActive && _isPlaying.value) {
                delay(frameIntervalMs)
                val total = totalDurationMs.value
                val next = _currentPlaybackMs.value + frameIntervalMs
                if (next >= total) {
                    _currentPlaybackMs.value = 0L // loop
                } else {
                    _currentPlaybackMs.value = next
                }
            }
        }
    }

    fun pausePlayback() {
        _isPlaying.value = false
        playbackJob?.cancel()
    }

    fun seekTo(timeMs: Long) {
        val total = totalDurationMs.value
        _currentPlaybackMs.value = timeMs.coerceIn(0L, total)
    }

    // Tab and Navigation
    fun setActiveTab(tab: EditorTab) {
        _activeTab.value = tab
    }

    fun openModal(modal: ActiveModalSheet) {
        _activeModal.value = modal
    }

    fun closeModal() {
        _activeModal.value = null
    }

    fun setAspectRatio(ratio: AspectRatioType) {
        _aspectRatio.value = ratio
    }

    // Clip Selection & Editing
    fun selectClip(id: String?) {
        _selectedClipId.value = id
        if (id != null) {
            _activeTab.value = EditorTab.EDIT_CLIP
        } else {
            _activeTab.value = EditorTab.MAIN
        }
    }

    fun splitClipAtCurrentPlayhead() {
        val currentPlayhead = _currentPlaybackMs.value
        val clips = _videoClips.value.toMutableList()
        var accumulated = 0L
        var targetIndex = -1
        var relativeOffsetMs = 0L

        for (i in clips.indices) {
            val dur = clips[i].effectiveDurationMs
            if (currentPlayhead in accumulated until (accumulated + dur)) {
                targetIndex = i
                relativeOffsetMs = currentPlayhead - accumulated
                break
            }
            accumulated += dur
        }

        if (targetIndex != -1) {
            val clipToSplit = clips[targetIndex]
            if (relativeOffsetMs > 400L && (clipToSplit.effectiveDurationMs - relativeOffsetMs) > 400L) {
                val firstEndTrim = clipToSplit.startTrimMs + (relativeOffsetMs * clipToSplit.speed).toLong()

                val firstClip = clipToSplit.copy(
                    id = "clip_${System.currentTimeMillis()}_1",
                    endTrimMs = firstEndTrim
                )
                val secondClip = clipToSplit.copy(
                    id = "clip_${System.currentTimeMillis()}_2",
                    startTrimMs = firstEndTrim
                )

                clips.removeAt(targetIndex)
                clips.add(targetIndex, secondClip)
                clips.add(targetIndex, firstClip)

                _videoClips.value = clips
                _selectedClipId.value = secondClip.id
            }
        }
    }

    fun deleteSelectedClip() {
        val id = _selectedClipId.value ?: return
        val clips = _videoClips.value.toMutableList()
        if (clips.size > 1) {
            clips.removeAll { it.id == id }
            _videoClips.value = clips
            _selectedClipId.value = clips.firstOrNull()?.id
        }
    }

    fun duplicateSelectedClip() {
        val id = _selectedClipId.value ?: return
        val clips = _videoClips.value.toMutableList()
        val index = clips.indexOfFirst { it.id == id }
        if (index != -1) {
            val original = clips[index]
            val copy = original.copy(
                id = "clip_copy_${System.currentTimeMillis()}",
                title = "${original.title} (Copy)"
            )
            clips.add(index + 1, copy)
            _videoClips.value = clips
            _selectedClipId.value = copy.id
        }
    }

    fun updateClipSpeed(speed: Float, preset: SpeedCurvePreset = SpeedCurvePreset.NORMAL) {
        val id = _selectedClipId.value ?: return
        _videoClips.value = _videoClips.value.map {
            if (it.id == id) it.copy(speed = speed, speedCurve = preset) else it
        }
    }

    fun updateClipFilter(filter: FilterPreset) {
        val id = _selectedClipId.value ?: return
        _videoClips.value = _videoClips.value.map {
            if (it.id == id) it.copy(filter = filter) else it
        }
    }

    fun updateClipEffect(effect: EffectPreset) {
        val id = _selectedClipId.value ?: return
        _videoClips.value = _videoClips.value.map {
            if (it.id == id) it.copy(effect = effect) else it
        }
    }

    fun updateClipTransition(transition: TransitionType, durationMs: Long = 500L) {
        val id = _selectedClipId.value ?: return
        _videoClips.value = _videoClips.value.map {
            if (it.id == id) it.copy(transition = transition, transitionDurationMs = durationMs) else it
        }
    }

    fun updateClipAnimation(animIn: ClipAnimation, animOut: ClipAnimation) {
        val id = _selectedClipId.value ?: return
        _videoClips.value = _videoClips.value.map {
            if (it.id == id) it.copy(animationIn = animIn, animationOut = animOut) else it
        }
    }

    fun toggleClipBackgroundRemoval() {
        val id = _selectedClipId.value ?: return
        _videoClips.value = _videoClips.value.map {
            if (it.id == id) it.copy(isBackgroundRemoved = !it.isBackgroundRemoved) else it
        }
    }

    fun updateClipAdjustments(brightness: Float, contrast: Float, saturation: Float, rotation: Float, scale: Float) {
        val id = _selectedClipId.value ?: return
        _videoClips.value = _videoClips.value.map {
            if (it.id == id) it.copy(
                brightnessAdj = brightness,
                contrastAdj = contrast,
                saturationAdj = saturation,
                rotationAngle = rotation,
                scaleFactor = scale
            ) else it
        }
    }

    fun addClip(drawableRes: Int, title: String) {
        val newClip = VideoClipItem(
            id = "clip_${System.currentTimeMillis()}",
            drawableRes = drawableRes,
            title = title,
            durationMs = 4000L,
            startTrimMs = 0L,
            endTrimMs = 4000L
        )
        _videoClips.value = _videoClips.value + newClip
        _selectedClipId.value = newClip.id
    }

    // Audio Operations
    fun addAudioTrack(track: AudioTrackItem) {
        _audioTracks.value = _audioTracks.value + track
        _selectedAudioId.value = track.id
    }

    fun removeAudioTrack(id: String) {
        _audioTracks.value = _audioTracks.value.filter { it.id != id }
    }

    fun updateAudioVolume(id: String, volume: Float) {
        _audioTracks.value = _audioTracks.value.map {
            if (it.id == id) it.copy(volume = volume) else it
        }
    }

    fun applyVoiceEffect(id: String, effect: String) {
        _audioTracks.value = _audioTracks.value.map {
            if (it.id == id) it.copy(voiceEffect = effect) else it
        }
    }

    // Text & Auto Captions
    fun addTextOverlay(text: String, font: String = "CapCut Bold", colorHex: String = "#00E5FF", hasGlow: Boolean = true) {
        val currentPlay = _currentPlaybackMs.value
        val newText = TextOverlayItem(
            id = "text_${System.currentTimeMillis()}",
            text = text,
            fontStyle = font,
            textColorHex = colorHex,
            hasGlow = hasGlow,
            startMs = currentPlay,
            durationMs = 3000L,
            posYFraction = 0.75f
        )
        _textOverlays.value = _textOverlays.value + newText
        _selectedTextId.value = newText.id
    }

    fun removeTextOverlay(id: String) {
        _textOverlays.value = _textOverlays.value.filter { it.id != id }
    }

    fun generateAiAutoCaptions() {
        viewModelScope.launch {
            _isGeneratingAiCaptions.value = true
            delay(1500L) // AI speech processing simulation
            val total = totalDurationMs.value
            val captions = listOf(
                TextOverlayItem(
                    id = "auto_cap_1",
                    text = "🔥 Welcome to the Ultimate Edit",
                    textColorHex = "#00E5FF",
                    backgroundColorHex = "#AA000000",
                    startMs = 0L,
                    durationMs = (total * 0.35f).toLong(),
                    posYFraction = 0.82f,
                    isAutoCaption = true,
                    animation = ClipAnimation.ZOOM_IN
                ),
                TextOverlayItem(
                    id = "auto_cap_2",
                    text = "✨ Catch the beat and sync the rhythm",
                    textColorHex = "#FFD600",
                    backgroundColorHex = "#AA000000",
                    startMs = (total * 0.36f).toLong(),
                    durationMs = (total * 0.35f).toLong(),
                    posYFraction = 0.82f,
                    isAutoCaption = true,
                    animation = ClipAnimation.FADE_IN
                ),
                TextOverlayItem(
                    id = "auto_cap_3",
                    text = "🚀 4K Ultra Cinematic Finish",
                    textColorHex = "#00F5D4",
                    backgroundColorHex = "#AA000000",
                    startMs = (total * 0.72f).toLong(),
                    durationMs = (total * 0.28f).toLong(),
                    posYFraction = 0.82f,
                    isAutoCaption = true,
                    animation = ClipAnimation.WAVE
                )
            )
            _textOverlays.value = _textOverlays.value.filterNot { it.isAutoCaption } + captions
            _isGeneratingAiCaptions.value = false
            closeModal()
        }
    }

    // Stickers
    fun addSticker(emoji: String, name: String) {
        val currentPlay = _currentPlaybackMs.value
        val newSticker = StickerOverlayItem(
            id = "sticker_${System.currentTimeMillis()}",
            name = name,
            symbolOrEmoji = emoji,
            startMs = currentPlay,
            durationMs = 3000L,
            posXFraction = 0.5f,
            posYFraction = 0.4f
        )
        _stickerOverlays.value = _stickerOverlays.value + newSticker
        _selectedStickerId.value = newSticker.id
    }

    fun removeSticker(id: String) {
        _stickerOverlays.value = _stickerOverlays.value.filter { it.id != id }
    }

    // Canvas Background
    fun setCanvasBlur(blurLevel: Int) {
        _canvasBackgroundBlur.value = blurLevel
    }

    // Projects Management
    fun createNewProject(title: String = "New Project") {
        viewModelScope.launch {
            val newEntity = ProjectEntity(
                title = title,
                totalDurationMs = 12000L,
                resolution = "1080P",
                fps = 60,
                aspectRatioName = "RATIO_9_16",
                coverResId = R.drawable.img_project_thumb_1,
                clipsCount = 3
            )
            val newId = repository.saveProject(newEntity)
            _currentProject.value = newEntity.copy(id = newId)
            loadDefaultWorkspace()
        }
    }

    fun openProject(project: ProjectEntity) {
        _currentProject.value = project
        _aspectRatio.value = when (project.aspectRatioName) {
            "RATIO_16_9" -> AspectRatioType.RATIO_16_9
            "RATIO_1_1" -> AspectRatioType.RATIO_1_1
            "RATIO_4_5" -> AspectRatioType.RATIO_4_5
            "RATIO_235_1" -> AspectRatioType.RATIO_235_1
            else -> AspectRatioType.RATIO_9_16
        }
        _videoClips.value = SampleDataProvider.getInitialClips()
        _audioTracks.value = SampleDataProvider.getInitialAudioTracks()
        _textOverlays.value = SampleDataProvider.getInitialTextOverlays()
        _stickerOverlays.value = SampleDataProvider.getInitialStickers()
        _selectedClipId.value = _videoClips.value.firstOrNull()?.id
        _currentPlaybackMs.value = 0L
    }

    fun deleteProject(id: Long) {
        viewModelScope.launch {
            repository.deleteProject(id)
        }
    }

    fun useTemplate(template: TemplateItem) {
        createNewProject("Template: ${template.title}")
        _textOverlays.value = listOf(
            TextOverlayItem(
                id = "tpl_text",
                text = template.title.uppercase(),
                textColorHex = "#00E5FF",
                hasGlow = true,
                startMs = 0L,
                durationMs = 4000L,
                posYFraction = 0.75f,
                scale = 1.2f,
                animation = ClipAnimation.ZOOM_IN
            )
        )
    }

    // Export Process
    fun startExport(resolution: String = "1080P", fps: Int = 60, isHdr: Boolean = true) {
        _isExporting.value = true
        _exportProgress.value = 0f
        _exportComplete.value = false
        _exportStageText.value = "Initializing CapCut Engine ($resolution $fps FPS)..."

        viewModelScope.launch {
            val stages = listOf(
                "Analyzing timeline multi-tracks..." to 0.15f,
                "Rendering video clips & transitions..." to 0.40f,
                "Processing speed velocity curves..." to 0.60f,
                "Applying AI filters & optical effects..." to 0.80f,
                "Encoding audio tracks & captions..." to 0.95f,
                "Finalizing MP4 high-bitrate output..." to 1.0f
            )

            for ((stage, targetProgress) in stages) {
                _exportStageText.value = stage
                val start = _exportProgress.value
                val steps = 8
                val stepIncrement = (targetProgress - start) / steps
                for (s in 1..steps) {
                    delay(70L)
                    _exportProgress.value = (start + stepIncrement * s).coerceAtMost(1.0f)
                }
            }

            delay(200L)
            _exportComplete.value = true
            _exportStageText.value = "Export completed successfully!"
        }
    }

    fun dismissExport() {
        _isExporting.value = false
        _exportComplete.value = false
        _exportProgress.value = 0f
        closeModal()
    }
}
