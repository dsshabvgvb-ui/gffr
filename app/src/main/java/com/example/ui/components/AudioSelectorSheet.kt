package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.SampleDataProvider
import com.example.model.AudioTrackItem
import com.example.ui.theme.*

@Composable
fun AudioSelectorSheet(
    onSelectTrack: (AudioTrackItem) -> Unit,
    onClose: () -> Unit
) {
    var selectedTab by remember { mutableStateOf(0) } // 0: Trending Music, 1: SFX, 2: Voiceover
    var isRecordingVoiceover by remember { mutableStateOf(false) }
    var recordingSeconds by remember { mutableStateOf(0) }

    LaunchedEffect(isRecordingVoiceover) {
        if (isRecordingVoiceover) {
            recordingSeconds = 0
            while (isRecordingVoiceover) {
                kotlinx.coroutines.delay(1000L)
                recordingSeconds++
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.6f)
            .background(CapCutSurface)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Add Audio & Music", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            IconButton(onClick = onClose) {
                Icon(Icons.Default.Close, contentDescription = "Close", tint = CapCutTextSecondary)
            }
        }

        // Tabs
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = CapCutSurface,
            contentColor = CapCutCyan,
            divider = { Divider(color = CapCutBorder) }
        ) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }) {
                Text("Music Beats", modifier = Modifier.padding(12.dp), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }) {
                Text("Sound FX", modifier = Modifier.padding(12.dp), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
            Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }) {
                Text("Voiceover", modifier = Modifier.padding(12.dp), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        when (selectedTab) {
            0 -> {
                // Music Tracks List
                val musicList = remember { SampleDataProvider.getStockMusicLibrary() }
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(musicList) { track ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = CapCutSurfaceLight,
                            border = BorderStroke(1.dp, CapCutBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .background(CapCutCyan.copy(alpha = 0.2f), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.MusicNote, contentDescription = null, tint = CapCutCyan, modifier = Modifier.size(18.dp))
                                    }
                                    Column {
                                        Text(track.title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                        Text("${track.artist} • ${track.durationMs / 1000}s", color = CapCutTextSecondary, fontSize = 11.sp)
                                    }
                                }

                                Button(
                                    onClick = {
                                        onSelectTrack(track)
                                        onClose()
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = CapCutCyan, contentColor = Color.Black),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.testTag("btn_use_music_${track.id}")
                                ) {
                                    Text("Use", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
            1 -> {
                // Sound Effects List
                val sfxList = remember { SampleDataProvider.getSoundEffects() }
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(sfxList) { sfx ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = CapCutSurfaceLight,
                            border = BorderStroke(1.dp, CapCutBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .background(CapCutPink.copy(alpha = 0.2f), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.GraphicEq, contentDescription = null, tint = CapCutPink, modifier = Modifier.size(18.dp))
                                    }
                                    Column {
                                        Text(sfx.title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                        Text("${sfx.durationMs}ms Transition SFX", color = CapCutTextSecondary, fontSize = 11.sp)
                                    }
                                }

                                Button(
                                    onClick = {
                                        onSelectTrack(sfx)
                                        onClose()
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = CapCutPink, contentColor = Color.White),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.testTag("btn_use_sfx_${sfx.id}")
                                ) {
                                    Text("Add", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
            2 -> {
                // Voiceover Recording Studio
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = if (isRecordingVoiceover) "Recording Voiceover: 00:${String.format("%02d", recordingSeconds)}" else "Tap microphone to record voiceover",
                        color = if (isRecordingVoiceover) CapCutRed else CapCutTextSecondary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    IconButton(
                        onClick = {
                            if (isRecordingVoiceover) {
                                isRecordingVoiceover = false
                                val newVoiceover = AudioTrackItem(
                                    id = "voice_${System.currentTimeMillis()}",
                                    title = "Voice Recording (${recordingSeconds}s)",
                                    artist = "My Voice",
                                    durationMs = (recordingSeconds.coerceAtLeast(2) * 1000).toLong(),
                                    isVoiceover = true
                                )
                                onSelectTrack(newVoiceover)
                                onClose()
                            } else {
                                isRecordingVoiceover = true
                            }
                        },
                        modifier = Modifier
                            .size(72.dp)
                            .background(if (isRecordingVoiceover) CapCutRed else CapCutCyan, CircleShape)
                            .testTag("btn_voice_record")
                    ) {
                        Icon(
                            imageVector = if (isRecordingVoiceover) Icons.Default.Stop else Icons.Default.Mic,
                            contentDescription = "Record Voiceover",
                            tint = if (isRecordingVoiceover) Color.White else Color.Black,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                }
            }
        }
    }
}
