package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.SpeedCurvePreset
import com.example.ui.theme.*

@Composable
fun SpeedCurveSheet(
    currentPreset: SpeedCurvePreset,
    currentSpeed: Float,
    onSelectPreset: (SpeedCurvePreset) -> Unit,
    onCustomSpeedChange: (Float) -> Unit,
    onClose: () -> Unit
) {
    Surface(
        color = CapCutSurface,
        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Speed & Velocity Curves", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                IconButton(onClick = onClose, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = CapCutTextSecondary)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Speed Slider (Normal 0.1x to 10.0x)
            Text("Normal Speed: ${String.format("%.1f", currentSpeed)}x", color = CapCutTextSecondary, fontSize = 12.sp)
            Slider(
                value = currentSpeed,
                onValueChange = onCustomSpeedChange,
                valueRange = 0.2f..5.0f,
                colors = SliderDefaults.colors(thumbColor = CapCutCyan, activeTrackColor = CapCutCyan),
                modifier = Modifier.testTag("slider_speed")
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Curve Presets
            Text("Curve Presets (Optical Flow Smooth)", color = CapCutCyan, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(SpeedCurvePreset.values()) { preset ->
                    val isSelected = preset == currentPreset
                    Surface(
                        onClick = { onSelectPreset(preset) },
                        shape = RoundedCornerShape(8.dp),
                        color = if (isSelected) CapCutPurple else CapCutSurfaceLight,
                        border = BorderStroke(1.dp, if (isSelected) CapCutPurple else CapCutBorder),
                        modifier = Modifier.testTag("preset_speed_${preset.name}")
                    ) {
                        Text(
                            text = preset.displayName,
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TeleprompterDialog(
    onClose: () -> Unit
) {
    var scriptText by remember {
        mutableStateOf(
            "Hello everyone! In today's video we will explore how to shoot and edit viral reels using CapCut with speed curves, beat sync, and auto-captions..."
        )
    }
    var scrollSpeed by remember { mutableStateOf(1.0f) }

    Surface(
        color = CapCutSurface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, CapCutBorder),
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .testTag("teleprompter_dialog")
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("AI Teleprompter", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                IconButton(onClick = onClose) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = CapCutTextSecondary)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text("Read smoothly while recording video directly into CapCut", color = CapCutTextSecondary, fontSize = 12.sp)

            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = scriptText,
                onValueChange = { scriptText = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CapCutCyan,
                    unfocusedBorderColor = CapCutBorder,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                )
            )

            Spacer(modifier = Modifier.height(12.dp))
            Text("Scroll Speed: ${String.format("%.1f", scrollSpeed)}x", color = CapCutTextSecondary, fontSize = 11.sp)
            Slider(
                value = scrollSpeed,
                onValueChange = { scrollSpeed = it },
                valueRange = 0.5f..3.0f,
                colors = SliderDefaults.colors(thumbColor = CapCutCyan, activeTrackColor = CapCutCyan)
            )

            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onClose,
                colors = ButtonDefaults.buttonColors(containerColor = CapCutCyan, contentColor = Color.Black),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Start Recording with Teleprompter", fontWeight = FontWeight.Bold)
            }
        }
    }
}
