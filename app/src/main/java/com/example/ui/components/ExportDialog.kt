package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import com.example.ui.theme.*

@Composable
fun ExportDialog(
    isExporting: Boolean,
    exportProgress: Float,
    exportComplete: Boolean,
    exportStageText: String,
    onStartExport: (String, Int, Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedResolution by remember { mutableStateOf("1080P") }
    var selectedFps by remember { mutableStateOf(60) }
    var isSmartHdr by remember { mutableStateOf(true) }

    Surface(
        color = CapCutSurface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, CapCutBorder),
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .testTag("export_dialog")
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (!isExporting && !exportComplete) {
                // Export Settings View
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Export Settings", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = CapCutTextSecondary)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Resolution Selector
                Text("Resolution", color = CapCutTextSecondary, fontSize = 13.sp, fontWeight = FontWeight.Medium, modifier = Modifier.align(Alignment.Start))
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    listOf("720P", "1080P", "2K/4K").forEach { res ->
                        val isSelected = res == selectedResolution
                        Surface(
                            onClick = { selectedResolution = res },
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSelected) CapCutCyan else CapCutSurfaceLight,
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp)
                                .testTag("export_res_$res")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = res,
                                    color = if (isSelected) Color.Black else Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Frame Rate Selector
                Text("Frame Rate", color = CapCutTextSecondary, fontSize = 13.sp, fontWeight = FontWeight.Medium, modifier = Modifier.align(Alignment.Start))
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    listOf(24, 30, 50, 60).forEach { fps ->
                        val isSelected = fps == selectedFps
                        Surface(
                            onClick = { selectedFps = fps },
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSelected) CapCutCyan else CapCutSurfaceLight,
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp)
                                .testTag("export_fps_$fps")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "${fps}fps",
                                    color = if (isSelected) Color.Black else Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Smart HDR Toggle
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CapCutSurfaceLight, RoundedCornerShape(8.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Smart HDR Enhancement", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Text("High Dynamic Range color grading", color = CapCutTextSecondary, fontSize = 10.sp)
                    }
                    Switch(
                        checked = isSmartHdr,
                        onCheckedChange = { isSmartHdr = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = CapCutCyan, checkedTrackColor = CapCutCyan.copy(alpha = 0.5f))
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = { onStartExport(selectedResolution, selectedFps, isSmartHdr) },
                    colors = ButtonDefaults.buttonColors(containerColor = CapCutCyan, contentColor = Color.Black),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("btn_start_export")
                ) {
                    Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Export Video", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            } else if (isExporting && !exportComplete) {
                // Rendering Progress
                Spacer(modifier = Modifier.height(16.dp))
                Box(contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(
                        progress = { exportProgress },
                        modifier = Modifier.size(100.dp),
                        color = CapCutCyan,
                        strokeWidth = 6.dp,
                        trackColor = CapCutSurfaceLight
                    )
                    Text(
                        text = "${(exportProgress * 100).toInt()}%",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))
                Text("Exporting Video", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))
                Text(exportStageText, color = CapCutCyan, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(16.dp))
                Text("Please keep CapCut open during export", color = CapCutTextTertiary, fontSize = 11.sp)
            } else {
                // Export Complete View
                Spacer(modifier = Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .background(CapCutGreen.copy(alpha = 0.2f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Check, contentDescription = "Done", tint = CapCutGreen, modifier = Modifier.size(36.dp))
                }

                Spacer(modifier = Modifier.height(14.dp))
                Text("Export Ready to Share!", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text("Saved to device in Ultra 4K Quality", color = CapCutTextSecondary, fontSize = 12.sp)

                Spacer(modifier = Modifier.height(18.dp))

                // Quick Share Buttons
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    ShareTargetButton("TikTok", CapCutCyan, Modifier.weight(1f))
                    ShareTargetButton("Instagram", CapCutPink, Modifier.weight(1f))
                    ShareTargetButton("YouTube", Color(0xFFFF4444), Modifier.weight(1f))
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = CapCutSurfaceLight, contentColor = Color.White),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .testTag("btn_export_done")
                ) {
                    Text("Done")
                }
            }
        }
    }
}

@Composable
fun ShareTargetButton(label: String, tint: Color, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = CapCutSurfaceLight,
        border = BorderStroke(1.dp, CapCutBorder),
        modifier = modifier.height(42.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(label, color = tint, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
    }
}
