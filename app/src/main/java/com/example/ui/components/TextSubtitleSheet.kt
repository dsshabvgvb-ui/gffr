package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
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
import com.example.ui.theme.*

@Composable
fun TextSubtitleSheet(
    onAddText: (String, String, String, Boolean) -> Unit,
    onGenerateAiCaptions: () -> Unit,
    onClose: () -> Unit
) {
    var inputText by remember { mutableStateOf("") }
    var selectedColor by remember { mutableStateOf("#00E5FF") }
    var selectedFont by remember { mutableStateOf("CapCut Bold") }
    var hasGlow by remember { mutableStateOf(true) }

    val colorPresets = listOf("#FFFFFF", "#00E5FF", "#FFD600", "#FF2E93", "#00F5D4", "#FF5252", "#7C4DFF")
    val fontPresets = listOf("CapCut Bold", "Neon Glow", "Subtitles Clean", "Cinematic Serif", "Graffiti Pop", "Cyber Sans")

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
            Text("Add Text & Subtitles", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            IconButton(onClick = onClose) {
                Icon(Icons.Default.Close, contentDescription = "Close", tint = CapCutTextSecondary)
            }
        }

        // Quick AI Captions Button Banner
        Surface(
            onClick = onGenerateAiCaptions,
            shape = RoundedCornerShape(10.dp),
            color = CapCutSurfaceLight,
            border = BorderStroke(1.dp, CapCutCyan.copy(alpha = 0.6f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
                .testTag("banner_ai_auto_captions")
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(CapCutCyan, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color.Black)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("Auto Captions (AI Powered)", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text("Automatically transcribe speech into synced lyric subtitles", color = CapCutTextSecondary, fontSize = 11.sp)
                }
                Text("Generate", color = CapCutCyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Text Input Field
        OutlinedTextField(
            value = inputText,
            onValueChange = { inputText = it },
            placeholder = { Text("Enter your text / subtitle...", color = CapCutTextTertiary) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = CapCutCyan,
                unfocusedBorderColor = CapCutBorder,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            ),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("input_custom_text")
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Color Picker
        Text("Text Color", color = CapCutTextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            colorPresets.forEach { hex ->
                val isSelected = hex == selectedColor
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(
                            try { Color(android.graphics.Color.parseColor(hex)) } catch (e: Exception) { Color.White }
                        )
                        .border(if (isSelected) 3.dp else 1.dp, if (isSelected) Color.White else CapCutBorder, CircleShape)
                        .clickable { selectedColor = hex }
                        .testTag("color_item_$hex")
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Font Styles
        Text("Font Style", color = CapCutTextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        Spacer(modifier = Modifier.height(6.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(fontPresets) { font ->
                val isSelected = font == selectedFont
                Surface(
                    onClick = { selectedFont = font },
                    shape = RoundedCornerShape(6.dp),
                    color = if (isSelected) CapCutCyan else CapCutSurfaceLight,
                    border = BorderStroke(1.dp, if (isSelected) CapCutCyan else CapCutBorder)
                ) {
                    Text(
                        text = font,
                        color = if (isSelected) Color.Black else Color.White,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                if (inputText.isNotBlank()) {
                    onAddText(inputText, selectedFont, selectedColor, hasGlow)
                    onClose()
                }
            },
            enabled = inputText.isNotBlank(),
            colors = ButtonDefaults.buttonColors(containerColor = CapCutCyan, contentColor = Color.Black),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .testTag("btn_confirm_add_text")
        ) {
            Text("Add to Timeline", fontWeight = FontWeight.Bold)
        }
    }
}
