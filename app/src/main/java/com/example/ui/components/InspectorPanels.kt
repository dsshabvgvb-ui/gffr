package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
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
import com.example.model.*
import com.example.ui.theme.*

@Composable
fun FilterPickerPanel(
    selectedFilter: FilterPreset,
    onSelectFilter: (FilterPreset) -> Unit,
    onClose: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(CapCutSurface)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Video Filters", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            IconButton(onClick = onClose, modifier = Modifier.size(28.dp)) {
                Icon(Icons.Default.Close, contentDescription = "Close", tint = CapCutTextSecondary)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(FilterPreset.values()) { filter ->
                val isSelected = filter == selectedFilter
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clickable { onSelectFilter(filter) }
                        .testTag("filter_item_${filter.name}")
                ) {
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                when (filter) {
                                    FilterPreset.ORIGINAL -> Color(0xFF333333)
                                    FilterPreset.CINEMA_MOODY -> Color(0xFF1B3B48)
                                    FilterPreset.CYBERPUNK -> Color(0xFF4A154B)
                                    FilterPreset.VINTAGE_VHS -> Color(0xFF5C4033)
                                    FilterPreset.GOLDEN_HOUR -> Color(0xFF8B6508)
                                    FilterPreset.NOIR_BNW -> Color(0xFF222222)
                                    FilterPreset.VIBRANT_POP -> Color(0xFF881144)
                                    FilterPreset.FRESH_TEAL -> Color(0xFF006666)
                                }
                            )
                            .border(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) CapCutCyan else CapCutBorder,
                                shape = RoundedCornerShape(8.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSelected) {
                            Icon(Icons.Default.Check, contentDescription = null, tint = CapCutCyan)
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = filter.displayName,
                        color = if (isSelected) CapCutCyan else CapCutTextSecondary,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }
    }
}

@Composable
fun EffectPickerPanel(
    selectedEffect: EffectPreset,
    onSelectEffect: (EffectPreset) -> Unit,
    onClose: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(CapCutSurface)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Video & Body Effects", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            IconButton(onClick = onClose, modifier = Modifier.size(28.dp)) {
                Icon(Icons.Default.Close, contentDescription = "Close", tint = CapCutTextSecondary)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(EffectPreset.values()) { effect ->
                val isSelected = effect == selectedEffect
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clickable { onSelectEffect(effect) }
                        .testTag("effect_item_${effect.name}")
                ) {
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                when (effect) {
                                    EffectPreset.NONE -> Color(0xFF222222)
                                    EffectPreset.GLITCH_RGB -> Color(0xFF6B1170)
                                    EffectPreset.VHS_SCANLINES -> Color(0xFF204550)
                                    EffectPreset.NEON_AURA -> Color(0xFF005544)
                                    EffectPreset.OPTICAL_GLOW -> Color(0xFF664400)
                                    EffectPreset.ZOOM_PULSE -> Color(0xFF440044)
                                    EffectPreset.BEAT_SHAKE -> Color(0xFF660022)
                                    EffectPreset.FILM_GRAIN -> Color(0xFF333333)
                                }
                            )
                            .border(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) CapCutCyan else CapCutBorder,
                                shape = RoundedCornerShape(8.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSelected) {
                            Icon(Icons.Default.Check, contentDescription = null, tint = CapCutCyan)
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = effect.displayName,
                        color = if (isSelected) CapCutCyan else CapCutTextSecondary,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }
    }
}

@Composable
fun AdjustPanel(
    brightness: Float,
    contrast: Float,
    saturation: Float,
    onBrightnessChange: (Float) -> Unit,
    onContrastChange: (Float) -> Unit,
    onSaturationChange: (Float) -> Unit,
    onClose: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(CapCutSurface)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Color Adjustments", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            IconButton(onClick = onClose, modifier = Modifier.size(28.dp)) {
                Icon(Icons.Default.Close, contentDescription = "Close", tint = CapCutTextSecondary)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Brightness Slider
        Text("Brightness (${(brightness * 100).toInt()})", color = CapCutTextSecondary, fontSize = 12.sp)
        Slider(
            value = brightness,
            onValueChange = onBrightnessChange,
            valueRange = -0.5f..0.5f,
            colors = SliderDefaults.colors(thumbColor = CapCutCyan, activeTrackColor = CapCutCyan),
            modifier = Modifier.testTag("slider_brightness")
        )

        // Contrast Slider
        Text("Contrast (${(contrast * 100).toInt()})", color = CapCutTextSecondary, fontSize = 12.sp)
        Slider(
            value = contrast,
            onValueChange = onContrastChange,
            valueRange = -0.5f..0.5f,
            colors = SliderDefaults.colors(thumbColor = CapCutCyan, activeTrackColor = CapCutCyan),
            modifier = Modifier.testTag("slider_contrast")
        )

        // Saturation Slider
        Text("Saturation (${(saturation * 100).toInt()})", color = CapCutTextSecondary, fontSize = 12.sp)
        Slider(
            value = saturation,
            onValueChange = onSaturationChange,
            valueRange = -0.5f..0.5f,
            colors = SliderDefaults.colors(thumbColor = CapCutCyan, activeTrackColor = CapCutCyan),
            modifier = Modifier.testTag("slider_saturation")
        )
    }
}

@Composable
fun TransitionPickerPanel(
    selectedTransition: TransitionType,
    onSelectTransition: (TransitionType) -> Unit,
    onClose: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(CapCutSurface)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Clip Transitions", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            IconButton(onClick = onClose, modifier = Modifier.size(28.dp)) {
                Icon(Icons.Default.Close, contentDescription = "Close", tint = CapCutTextSecondary)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(TransitionType.values()) { transition ->
                val isSelected = transition == selectedTransition
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clickable { onSelectTransition(transition) }
                        .testTag("trans_item_${transition.name}")
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) CapCutCyan.copy(alpha = 0.25f) else CapCutSurfaceLight)
                            .border(1.dp, if (isSelected) CapCutCyan else CapCutBorder, RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = transition.displayName.take(3),
                            color = if (isSelected) CapCutCyan else Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = transition.displayName,
                        color = if (isSelected) CapCutCyan else CapCutTextSecondary,
                        fontSize = 10.sp
                    )
                }
            }
        }
    }
}

@Composable
fun AspectRatioPickerPanel(
    selectedRatio: AspectRatioType,
    onSelectRatio: (AspectRatioType) -> Unit,
    onClose: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(CapCutSurface)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Canvas Aspect Ratio", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            IconButton(onClick = onClose, modifier = Modifier.size(28.dp)) {
                Icon(Icons.Default.Close, contentDescription = "Close", tint = CapCutTextSecondary)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            horizontalArrangement = Arrangement.SpaceAround,
            modifier = Modifier.fillMaxWidth()
        ) {
            AspectRatioType.values().forEach { ratio ->
                val isSelected = ratio == selectedRatio
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clickable { onSelectRatio(ratio) }
                        .testTag("ratio_btn_${ratio.name}")
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) CapCutCyan else CapCutSurfaceLight),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = ratio.label,
                            color = if (isSelected) Color.Black else Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = ratio.platformHint,
                        color = CapCutTextSecondary,
                        fontSize = 9.sp
                    )
                }
            }
        }
    }
}
