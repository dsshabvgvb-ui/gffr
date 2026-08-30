package com.example.ui.components

import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.*
import com.example.ui.theme.*
import java.util.Locale

@Composable
fun MultiTrackTimeline(
    videoClips: List<VideoClipItem>,
    selectedClipId: String?,
    audioTracks: List<AudioTrackItem>,
    selectedAudioId: String?,
    textOverlays: List<TextOverlayItem>,
    selectedTextId: String?,
    currentPlaybackMs: Long,
    totalDurationMs: Long,
    isPlaying: Boolean,
    onTogglePlay: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onSelectClip: (String) -> Unit,
    onSplitClip: () -> Unit,
    onDeleteClip: () -> Unit,
    onOpenTransition: (String) -> Unit,
    onAddMedia: () -> Unit,
    onAddAudio: () -> Unit,
    onAddText: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Pixels per second calculation for timeline zoom
    val pxPerSec = 70f
    val timelineWidthDp = ((totalDurationMs / 1000f) * pxPerSec).coerceAtLeast(360f).dp

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(TimelineTrackBg)
    ) {
        // Control Bar above Timeline (Timecode, Play, Split, Delete)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Formatted Timecode e.g. 00:04.12 / 00:12.00
            val currentSec = currentPlaybackMs / 1000f
            val totalSec = totalDurationMs / 1000f
            val timecodeStr = String.format(
                Locale.US,
                "%02d:%05.2f / %02d:%05.2f",
                (currentSec / 60).toInt(),
                currentSec % 60,
                (totalSec / 60).toInt(),
                totalSec % 60
            )

            Text(
                text = timecodeStr,
                color = CapCutCyan,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.testTag("timeline_timecode")
            )

            // Playback and Quick Tools Action Bar
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Split Tool Shortcut Button
                IconButton(
                    onClick = onSplitClip,
                    modifier = Modifier
                        .size(34.dp)
                        .background(CapCutSurfaceLight, CircleShape)
                        .testTag("btn_quick_split")
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCut,
                        contentDescription = "Split at playhead",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }

                // Delete Tool Shortcut Button
                IconButton(
                    onClick = onDeleteClip,
                    enabled = selectedClipId != null,
                    modifier = Modifier
                        .size(34.dp)
                        .background(
                            if (selectedClipId != null) CapCutSurfaceLight else CapCutSurface,
                            CircleShape
                        )
                        .testTag("btn_quick_delete")
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = "Delete selected clip",
                        tint = if (selectedClipId != null) CapCutRed else CapCutTextTertiary,
                        modifier = Modifier.size(16.dp)
                    )
                }

                // Play / Pause FAB
                FilledIconButton(
                    onClick = onTogglePlay,
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = CapCutCyan,
                        contentColor = Color.Black
                    ),
                    modifier = Modifier
                        .size(36.dp)
                        .testTag("btn_play_pause")
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (isPlaying) "Pause" else "Play",
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        Divider(color = CapCutBorder, thickness = 1.dp)

        // Scrollable Timeline Canvas
        val scrollState = rememberScrollState()

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            // Horizontal Scroll Area
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .horizontalScroll(scrollState)
                    .width(timelineWidthDp + 180.dp)
                    .padding(start = 16.dp, end = 80.dp)
                    .pointerInput(totalDurationMs) {
                        detectTapGestures { offset ->
                            val clickedRatio = (offset.x / (timelineWidthDp.toPx())).coerceIn(0f, 1f)
                            onSeekTo((clickedRatio * totalDurationMs).toLong())
                        }
                    }
            ) {
                // 1. Time Ruler Bar
                TimelineRuler(
                    totalDurationMs = totalDurationMs,
                    pxPerSec = pxPerSec,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(22.dp)
                )

                Spacer(modifier = Modifier.height(4.dp))

                // 2. Main Video Track
                Row(
                    modifier = Modifier
                        .height(56.dp)
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    videoClips.forEachIndexed { index, clip ->
                        val clipDurationSec = clip.effectiveDurationMs / 1000f
                        val clipWidthDp = (clipDurationSec * pxPerSec).coerceAtLeast(40f).dp
                        val isSelected = clip.id == selectedClipId

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            // Clip Card
                            Box(
                                modifier = Modifier
                                    .width(clipWidthDp)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(TimelineClipBg)
                                    .border(
                                        width = if (isSelected) 2.dp else 1.dp,
                                        color = if (isSelected) CapCutCyan else CapCutBorder,
                                        shape = RoundedCornerShape(6.dp)
                                    )
                                    .clickable { onSelectClip(clip.id) }
                                    .testTag("clip_item_${clip.id}")
                            ) {
                                Image(
                                    painter = painterResource(id = clip.drawableRes),
                                    contentDescription = clip.title,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop,
                                    alpha = 0.65f
                                )

                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(4.dp),
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = clip.title,
                                        color = Color.White,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )

                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        if (clip.speed != 1.0f) {
                                            Surface(
                                                color = CapCutPurple,
                                                shape = RoundedCornerShape(3.dp)
                                            ) {
                                                Text(
                                                    text = "${clip.speed}x",
                                                    color = Color.White,
                                                    fontSize = 8.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 3.dp)
                                                )
                                            }
                                        }
                                        if (clip.filter != FilterPreset.ORIGINAL) {
                                            Surface(
                                                color = CapCutCyan.copy(alpha = 0.8f),
                                                shape = RoundedCornerShape(3.dp)
                                            ) {
                                                Text(
                                                    text = clip.filter.displayName,
                                                    color = Color.Black,
                                                    fontSize = 8.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 3.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // Transition Button between clips
                            if (index < videoClips.size - 1) {
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .offset(x = (-2).dp)
                                        .clip(CircleShape)
                                        .background(if (clip.transition != TransitionType.NONE) CapCutCyan else CapCutSurfaceLight)
                                        .border(1.dp, CapCutBorder, CircleShape)
                                        .clickable { onOpenTransition(clip.id) }
                                        .testTag("btn_transition_${clip.id}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Transform,
                                        contentDescription = "Transition",
                                        tint = if (clip.transition != TransitionType.NONE) Color.Black else Color.White,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Add Media (+) Button at end of video track
                    Spacer(modifier = Modifier.width(6.dp))
                    IconButton(
                        onClick = onAddMedia,
                        modifier = Modifier
                            .size(36.dp)
                            .background(CapCutSurfaceLight, RoundedCornerShape(6.dp))
                            .border(1.dp, CapCutBorder, RoundedCornerShape(6.dp))
                            .testTag("btn_add_clip")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Add media",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // 3. Audio Track
                Row(
                    modifier = Modifier
                        .height(32.dp)
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (audioTracks.isNotEmpty()) {
                        audioTracks.forEach { track ->
                            val trackDurationSec = track.durationMs / 1000f
                            val trackWidthDp = (trackDurationSec * pxPerSec).coerceAtLeast(60f).dp
                            val isSelected = track.id == selectedAudioId

                            Box(
                                modifier = Modifier
                                    .width(trackWidthDp)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(TimelineAudioBg)
                                    .border(
                                        1.dp,
                                        if (isSelected) CapCutCyan else TimelineAudioWave.copy(alpha = 0.4f),
                                        RoundedCornerShape(4.dp)
                                    )
                                    .padding(horizontal = 6.dp),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.MusicNote,
                                        contentDescription = null,
                                        tint = TimelineAudioWave,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = "${track.title} - ${track.artist}",
                                        color = TimelineAudioWave,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    } else {
                        // Empty Audio Track Button
                        Surface(
                            onClick = onAddAudio,
                            shape = RoundedCornerShape(4.dp),
                            color = CapCutSurfaceLight,
                            modifier = Modifier.height(28.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, tint = CapCutCyan, modifier = Modifier.size(12.dp))
                                Text("Add Audio / Music", color = CapCutCyan, fontSize = 9.sp)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // 4. Text & Subtitles Track
                Row(
                    modifier = Modifier
                        .height(28.dp)
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (textOverlays.isNotEmpty()) {
                        textOverlays.forEach { textItem ->
                            val textDurationSec = textItem.durationMs / 1000f
                            val textWidthDp = (textDurationSec * pxPerSec).coerceAtLeast(50f).dp
                            val isSelected = textItem.id == selectedTextId

                            Box(
                                modifier = Modifier
                                    .width(textWidthDp)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(TimelineTextBg)
                                    .border(
                                        1.dp,
                                        if (isSelected) CapCutPink else CapCutPink.copy(alpha = 0.5f),
                                        RoundedCornerShape(4.dp)
                                    )
                                    .padding(horizontal = 4.dp),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.TextFields,
                                        contentDescription = null,
                                        tint = CapCutPink,
                                        modifier = Modifier.size(10.dp)
                                    )
                                    Text(
                                        text = textItem.text,
                                        color = Color.White,
                                        fontSize = 9.sp,
                                        maxLines = 1
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                        }
                    } else {
                        Surface(
                            onClick = onAddText,
                            shape = RoundedCornerShape(4.dp),
                            color = CapCutSurfaceLight,
                            modifier = Modifier.height(26.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, tint = CapCutPink, modifier = Modifier.size(12.dp))
                                Text("Add Text / Captions", color = CapCutPink, fontSize = 9.sp)
                            }
                        }
                    }
                }
            }

            // Fixed White/Red Playhead Line at Current Playback Time
            val playheadXRatio = if (totalDurationMs > 0) currentPlaybackMs.toFloat() / totalDurationMs.toFloat() else 0f
            val playheadOffsetDp = 16.dp + (timelineWidthDp * playheadXRatio) - scrollState.value.dp

            if (playheadOffsetDp >= 0.dp) {
                Box(
                    modifier = Modifier
                        .offset(x = playheadOffsetDp)
                        .fillMaxHeight()
                        .width(2.dp)
                        .background(TimelinePlayhead)
                        .pointerInput(Unit) {
                            detectDragGestures { change, dragAmount ->
                                change.consume()
                                val newOffset = currentPlaybackMs + ((dragAmount.x / pxPerSec) * 1000).toLong()
                                onSeekTo(newOffset.coerceIn(0L, totalDurationMs))
                            }
                        }
                ) {
                    // Playhead Top Pointer Diamond
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .size(10.dp)
                            .background(TimelinePlayhead, CircleShape)
                    )
                }
            }
        }
    }
}

@Composable
fun TimelineRuler(
    totalDurationMs: Long,
    pxPerSec: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val totalSec = (totalDurationMs / 1000f).toInt() + 1
        for (sec in 0..totalSec) {
            val x = sec * pxPerSec
            // Major tick mark
            drawLine(
                color = CapCutTextTertiary,
                start = Offset(x, 8f),
                end = Offset(x, size.height),
                strokeWidth = 1.5f
            )
            // Minor tick marks
            for (sub in 1..3) {
                val subX = x + (sub * (pxPerSec / 4f))
                drawLine(
                    color = CapCutTextTertiary.copy(alpha = 0.4f),
                    start = Offset(subX, size.height - 6f),
                    end = Offset(subX, size.height),
                    strokeWidth = 1f
                )
            }
        }
    }
}
