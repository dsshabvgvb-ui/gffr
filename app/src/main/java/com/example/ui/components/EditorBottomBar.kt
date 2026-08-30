package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.*
import com.example.ui.theme.*
import com.example.viewmodel.EditorTab

@Composable
fun EditorBottomBar(
    activeTab: EditorTab,
    selectedClipId: String?,
    onSelectTab: (EditorTab) -> Unit,
    onDeselectClip: () -> Unit,
    onSplitClip: () -> Unit,
    onOpenSpeed: () -> Unit,
    onOpenAnimation: () -> Unit,
    onToggleCutout: () -> Unit,
    onOpenVolume: () -> Unit,
    onOpenFilters: () -> Unit,
    onOpenAdjust: () -> Unit,
    onRotateClip: () -> Unit,
    onReverseClip: () -> Unit,
    onDuplicateClip: () -> Unit,
    onDeleteClip: () -> Unit,
    onOpenAudio: () -> Unit,
    onOpenText: () -> Unit,
    onOpenOverlay: () -> Unit,
    onOpenEffects: () -> Unit,
    onOpenRatio: () -> Unit,
    onOpenCanvas: () -> Unit,
    onOpenAutoCaptions: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = CapCutSurface,
        border = BorderStroke(1.dp, CapCutBorder),
        modifier = modifier.fillMaxWidth()
    ) {
        if (selectedClipId != null) {
            // Clip Specific Sub-Toolbar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Deselect / Back button
                IconButton(
                    onClick = onDeselectClip,
                    modifier = Modifier
                        .size(42.dp)
                        .background(CapCutSurfaceLight, CircleShape)
                        .testTag("btn_clip_back")
                ) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                }

                ToolItemButton(
                    icon = Icons.Default.ContentCut,
                    label = "Split",
                    tag = "tool_split",
                    onClick = onSplitClip
                )

                ToolItemButton(
                    icon = Icons.Default.Speed,
                    label = "Speed",
                    tag = "tool_speed",
                    onClick = onOpenSpeed
                )

                ToolItemButton(
                    icon = Icons.Default.AutoAwesomeMotion,
                    label = "Animation",
                    tag = "tool_animation",
                    onClick = onOpenAnimation
                )

                ToolItemButton(
                    icon = Icons.Default.PersonRemove,
                    label = "Cutout AI",
                    tag = "tool_cutout",
                    onClick = onToggleCutout
                )

                ToolItemButton(
                    icon = Icons.Default.VolumeUp,
                    label = "Volume",
                    tag = "tool_volume",
                    onClick = onOpenVolume
                )

                ToolItemButton(
                    icon = Icons.Default.Palette,
                    label = "Filters",
                    tag = "tool_filters",
                    onClick = onOpenFilters
                )

                ToolItemButton(
                    icon = Icons.Default.Tune,
                    label = "Adjust",
                    tag = "tool_adjust",
                    onClick = onOpenAdjust
                )

                ToolItemButton(
                    icon = Icons.Default.RotateRight,
                    label = "Rotate",
                    tag = "tool_rotate",
                    onClick = onRotateClip
                )

                ToolItemButton(
                    icon = Icons.Default.SwapHoriz,
                    label = "Reverse",
                    tag = "tool_reverse",
                    onClick = onReverseClip
                )

                ToolItemButton(
                    icon = Icons.Default.ContentCopy,
                    label = "Duplicate",
                    tag = "tool_duplicate",
                    onClick = onDuplicateClip
                )

                ToolItemButton(
                    icon = Icons.Default.DeleteOutline,
                    label = "Delete",
                    tag = "tool_delete",
                    tint = CapCutRed,
                    onClick = onDeleteClip
                )
            }
        } else {
            // Global Main Toolbar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ToolItemButton(
                    icon = Icons.Default.ContentCut,
                    label = "Edit",
                    tag = "main_tool_edit",
                    onClick = { onSelectTab(EditorTab.EDIT_CLIP) }
                )

                ToolItemButton(
                    icon = Icons.Default.MusicNote,
                    label = "Audio",
                    tag = "main_tool_audio",
                    onClick = onOpenAudio
                )

                ToolItemButton(
                    icon = Icons.Default.TextFields,
                    label = "Text",
                    tag = "main_tool_text",
                    onClick = onOpenText
                )

                ToolItemButton(
                    icon = Icons.Default.Subtitles,
                    label = "Auto Captions",
                    tag = "main_tool_captions",
                    highlight = true,
                    onClick = onOpenAutoCaptions
                )

                ToolItemButton(
                    icon = Icons.Default.Layers,
                    label = "Overlay",
                    tag = "main_tool_overlay",
                    onClick = onOpenOverlay
                )

                ToolItemButton(
                    icon = Icons.Default.AutoAwesome,
                    label = "Effects",
                    tag = "main_tool_effects",
                    onClick = onOpenEffects
                )

                ToolItemButton(
                    icon = Icons.Default.Palette,
                    label = "Filters",
                    tag = "main_tool_filters",
                    onClick = onOpenFilters
                )

                ToolItemButton(
                    icon = Icons.Default.Tune,
                    label = "Adjust",
                    tag = "main_tool_adjust",
                    onClick = onOpenAdjust
                )

                ToolItemButton(
                    icon = Icons.Default.AspectRatio,
                    label = "Ratio",
                    tag = "main_tool_ratio",
                    onClick = onOpenRatio
                )

                ToolItemButton(
                    icon = Icons.Default.Wallpaper,
                    label = "Canvas",
                    tag = "main_tool_canvas",
                    onClick = onOpenCanvas
                )
            }
        }
    }
}

@Composable
fun ToolItemButton(
    icon: ImageVector,
    label: String,
    tag: String,
    tint: Color = Color.White,
    highlight: Boolean = false,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(62.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp)
            .testTag(tag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .background(
                    if (highlight) CapCutCyan.copy(alpha = 0.2f) else CapCutSurfaceLight,
                    CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (highlight) CapCutCyan else tint,
                modifier = Modifier.size(18.dp)
            )
        }

        Spacer(modifier = Modifier.height(3.dp))

        Text(
            text = label,
            color = if (highlight) CapCutCyan else CapCutTextSecondary,
            fontSize = 10.sp,
            fontWeight = if (highlight) FontWeight.Bold else FontWeight.Normal,
            maxLines = 1
        )
    }
}
