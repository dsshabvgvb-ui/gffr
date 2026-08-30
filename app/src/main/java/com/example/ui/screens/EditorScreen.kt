package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.ActiveModalSheet
import com.example.viewmodel.CapCutViewModel
import com.example.viewmodel.EditorTab

@Composable
fun EditorScreen(
    viewModel: CapCutViewModel,
    onBackToHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val currentProject by viewModel.currentProject.collectAsStateWithLifecycle()
    val videoClips by viewModel.videoClips.collectAsStateWithLifecycle()
    val selectedClipId by viewModel.selectedClipId.collectAsStateWithLifecycle()
    val currentClip by viewModel.currentClip.collectAsStateWithLifecycle()
    val audioTracks by viewModel.audioTracks.collectAsStateWithLifecycle()
    val selectedAudioId by viewModel.selectedAudioId.collectAsStateWithLifecycle()
    val textOverlays by viewModel.textOverlays.collectAsStateWithLifecycle()
    val selectedTextId by viewModel.selectedTextId.collectAsStateWithLifecycle()
    val stickerOverlays by viewModel.stickerOverlays.collectAsStateWithLifecycle()
    val aspectRatio by viewModel.aspectRatio.collectAsStateWithLifecycle()
    val currentPlaybackMs by viewModel.currentPlaybackMs.collectAsStateWithLifecycle()
    val totalDurationMs by viewModel.totalDurationMs.collectAsStateWithLifecycle()
    val isPlaying by viewModel.isPlaying.collectAsStateWithLifecycle()
    val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()
    val activeModal by viewModel.activeModal.collectAsStateWithLifecycle()
    val canvasBlur by viewModel.canvasBackgroundBlur.collectAsStateWithLifecycle()
    val isExporting by viewModel.isExporting.collectAsStateWithLifecycle()
    val exportProgress by viewModel.exportProgress.collectAsStateWithLifecycle()
    val exportComplete by viewModel.exportComplete.collectAsStateWithLifecycle()
    val exportStageText by viewModel.exportStageText.collectAsStateWithLifecycle()

    var showMediaPicker by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(CapCutBackground)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // 1. Top Editor Navigation Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Back Button (Auto-save draft)
                IconButton(
                    onClick = onBackToHome,
                    modifier = Modifier.testTag("btn_editor_back")
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Close & Save Draft", tint = Color.White)
                }

                // Project Title / Aspect Ratio
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        onClick = { viewModel.openModal(ActiveModalSheet.EXPORT) },
                        shape = RoundedCornerShape(12.dp),
                        color = CapCutSurfaceLight,
                        border = BorderStroke(1.dp, CapCutBorder)
                    ) {
                        Text(
                            text = "1080P 60",
                            color = CapCutCyan,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }

                    Surface(
                        onClick = { viewModel.setActiveTab(EditorTab.RATIO) },
                        shape = RoundedCornerShape(12.dp),
                        color = CapCutSurfaceLight,
                        border = BorderStroke(1.dp, CapCutBorder)
                    ) {
                        Text(
                            text = aspectRatio.label,
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                // Export Button
                Button(
                    onClick = { viewModel.openModal(ActiveModalSheet.EXPORT) },
                    colors = ButtonDefaults.buttonColors(containerColor = CapCutCyan, contentColor = Color.Black),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.testTag("btn_export_top")
                ) {
                    Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Export", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }

            // 2. Video Player Viewport (Main stage)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                VideoPlayerView(
                    aspectRatio = aspectRatio,
                    currentClip = currentClip,
                    currentPlaybackMs = currentPlaybackMs,
                    isPlaying = isPlaying,
                    textOverlays = textOverlays,
                    stickerOverlays = stickerOverlays,
                    canvasBlurLevel = canvasBlur
                )
            }

            // 3. Multi-Track Timeline (Middle section)
            MultiTrackTimeline(
                videoClips = videoClips,
                selectedClipId = selectedClipId,
                audioTracks = audioTracks,
                selectedAudioId = selectedAudioId,
                textOverlays = textOverlays,
                selectedTextId = selectedTextId,
                currentPlaybackMs = currentPlaybackMs,
                totalDurationMs = totalDurationMs,
                isPlaying = isPlaying,
                onTogglePlay = { viewModel.togglePlayPause() },
                onSeekTo = { viewModel.seekTo(it) },
                onSelectClip = { viewModel.selectClip(it) },
                onSplitClip = { viewModel.splitClipAtCurrentPlayhead() },
                onDeleteClip = { viewModel.deleteSelectedClip() },
                onOpenTransition = { viewModel.openModal(ActiveModalSheet.TRANSITION_PICKER) },
                onAddMedia = { showMediaPicker = true },
                onAddAudio = { viewModel.openModal(ActiveModalSheet.MUSIC_LIBRARY) },
                onAddText = { viewModel.openModal(ActiveModalSheet.TEXT_EDITOR) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
            )

            // 4. Bottom Contextual Inspector Panel or Main Bar
            when (activeTab) {
                EditorTab.FILTERS -> {
                    FilterPickerPanel(
                        selectedFilter = currentClip?.filter ?: FilterPreset.ORIGINAL,
                        onSelectFilter = { viewModel.updateClipFilter(it) },
                        onClose = { viewModel.setActiveTab(if (selectedClipId != null) EditorTab.EDIT_CLIP else EditorTab.MAIN) }
                    )
                }
                EditorTab.EFFECTS -> {
                    EffectPickerPanel(
                        selectedEffect = currentClip?.effect ?: EffectPreset.NONE,
                        onSelectEffect = { viewModel.updateClipEffect(it) },
                        onClose = { viewModel.setActiveTab(EditorTab.MAIN) }
                    )
                }
                EditorTab.ADJUST -> {
                    AdjustPanel(
                        brightness = currentClip?.brightnessAdj ?: 0f,
                        contrast = currentClip?.contrastAdj ?: 0f,
                        saturation = currentClip?.saturationAdj ?: 0f,
                        onBrightnessChange = { b ->
                            viewModel.updateClipAdjustments(b, currentClip?.contrastAdj ?: 0f, currentClip?.saturationAdj ?: 0f, currentClip?.rotationAngle ?: 0f, currentClip?.scaleFactor ?: 1f)
                        },
                        onContrastChange = { c ->
                            viewModel.updateClipAdjustments(currentClip?.brightnessAdj ?: 0f, c, currentClip?.saturationAdj ?: 0f, currentClip?.rotationAngle ?: 0f, currentClip?.scaleFactor ?: 1f)
                        },
                        onSaturationChange = { s ->
                            viewModel.updateClipAdjustments(currentClip?.brightnessAdj ?: 0f, currentClip?.contrastAdj ?: 0f, s, currentClip?.rotationAngle ?: 0f, currentClip?.scaleFactor ?: 1f)
                        },
                        onClose = { viewModel.setActiveTab(if (selectedClipId != null) EditorTab.EDIT_CLIP else EditorTab.MAIN) }
                    )
                }
                EditorTab.RATIO -> {
                    AspectRatioPickerPanel(
                        selectedRatio = aspectRatio,
                        onSelectRatio = { viewModel.setAspectRatio(it) },
                        onClose = { viewModel.setActiveTab(EditorTab.MAIN) }
                    )
                }
                else -> {
                    EditorBottomBar(
                        activeTab = activeTab,
                        selectedClipId = selectedClipId,
                        onSelectTab = { viewModel.setActiveTab(it) },
                        onDeselectClip = { viewModel.selectClip(null) },
                        onSplitClip = { viewModel.splitClipAtCurrentPlayhead() },
                        onOpenSpeed = { viewModel.openModal(ActiveModalSheet.SPEED_CURVE) },
                        onOpenAnimation = { viewModel.openModal(ActiveModalSheet.CLIP_ANIMATION) },
                        onToggleCutout = { viewModel.toggleClipBackgroundRemoval() },
                        onOpenVolume = { /* volume handled */ },
                        onOpenFilters = { viewModel.setActiveTab(EditorTab.FILTERS) },
                        onOpenAdjust = { viewModel.setActiveTab(EditorTab.ADJUST) },
                        onRotateClip = {
                            val currAngle = currentClip?.rotationAngle ?: 0f
                            viewModel.updateClipAdjustments(currentClip?.brightnessAdj ?: 0f, currentClip?.contrastAdj ?: 0f, currentClip?.saturationAdj ?: 0f, (currAngle + 90f) % 360f, currentClip?.scaleFactor ?: 1f)
                        },
                        onReverseClip = { /* Reverse */ },
                        onDuplicateClip = { viewModel.duplicateSelectedClip() },
                        onDeleteClip = { viewModel.deleteSelectedClip() },
                        onOpenAudio = { viewModel.openModal(ActiveModalSheet.MUSIC_LIBRARY) },
                        onOpenText = { viewModel.openModal(ActiveModalSheet.TEXT_EDITOR) },
                        onOpenOverlay = { showMediaPicker = true },
                        onOpenEffects = { viewModel.setActiveTab(EditorTab.EFFECTS) },
                        onOpenRatio = { viewModel.setActiveTab(EditorTab.RATIO) },
                        onOpenCanvas = { viewModel.setCanvasBlur((canvasBlur + 1) % 4) },
                        onOpenAutoCaptions = { viewModel.openModal(ActiveModalSheet.AUTO_CAPTIONS_AI) }
                    )
                }
            }
        }

        // Modals and Dialog Overlays
        when (activeModal) {
            ActiveModalSheet.EXPORT -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.7f)),
                    contentAlignment = Alignment.Center
                ) {
                    ExportDialog(
                        isExporting = isExporting,
                        exportProgress = exportProgress,
                        exportComplete = exportComplete,
                        exportStageText = exportStageText,
                        onStartExport = { res, fps, hdr -> viewModel.startExport(res, fps, hdr) },
                        onDismiss = { viewModel.dismissExport() }
                    )
                }
            }
            ActiveModalSheet.SPEED_CURVE -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.6f)),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    SpeedCurveSheet(
                        currentPreset = currentClip?.speedCurve ?: SpeedCurvePreset.NORMAL,
                        currentSpeed = currentClip?.speed ?: 1.0f,
                        onSelectPreset = { preset ->
                            viewModel.updateClipSpeed(preset.speedValues.average().toFloat(), preset)
                        },
                        onCustomSpeedChange = { speed ->
                            viewModel.updateClipSpeed(speed, SpeedCurvePreset.NORMAL)
                        },
                        onClose = { viewModel.closeModal() }
                    )
                }
            }
            ActiveModalSheet.MUSIC_LIBRARY, ActiveModalSheet.SOUND_EFFECTS -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.6f)),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    AudioSelectorSheet(
                        onSelectTrack = { viewModel.addAudioTrack(it) },
                        onClose = { viewModel.closeModal() }
                    )
                }
            }
            ActiveModalSheet.TEXT_EDITOR, ActiveModalSheet.AUTO_CAPTIONS_AI -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.6f)),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    TextSubtitleSheet(
                        onAddText = { text, font, color, glow ->
                            viewModel.addTextOverlay(text, font, color, glow)
                        },
                        onGenerateAiCaptions = { viewModel.generateAiAutoCaptions() },
                        onClose = { viewModel.closeModal() }
                    )
                }
            }
            ActiveModalSheet.TRANSITION_PICKER -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.6f)),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    TransitionPickerPanel(
                        selectedTransition = currentClip?.transition ?: TransitionType.NONE,
                        onSelectTransition = {
                            viewModel.updateClipTransition(it)
                            viewModel.closeModal()
                        },
                        onClose = { viewModel.closeModal() }
                    )
                }
            }
            ActiveModalSheet.TELEPROMPTER_AI -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.7f)),
                    contentAlignment = Alignment.Center
                ) {
                    TeleprompterDialog(onClose = { viewModel.closeModal() })
                }
            }
            else -> {}
        }

        // Media Picker Dialog for adding new clips / PIP overlays
        if (showMediaPicker) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.7f)),
                contentAlignment = Alignment.BottomCenter
            ) {
                Surface(
                    color = CapCutSurface,
                    shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Select Video Clip", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            IconButton(onClick = { showMediaPicker = false }) {
                                Icon(Icons.Default.Close, contentDescription = "Close", tint = CapCutTextSecondary)
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        val stockMedia = remember { com.example.data.SampleDataProvider.getStockMediaLibrary() }
                        stockMedia.forEach { (title, resId) ->
                            Surface(
                                onClick = {
                                    viewModel.addClip(resId, title)
                                    showMediaPicker = false
                                },
                                shape = RoundedCornerShape(8.dp),
                                color = CapCutSurfaceLight,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(Icons.Default.VideoLibrary, contentDescription = null, tint = CapCutCyan)
                                    Text(title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
