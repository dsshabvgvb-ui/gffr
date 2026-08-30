package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.*
import com.example.ui.theme.*

@Composable
fun VideoPlayerView(
    aspectRatio: AspectRatioType,
    currentClip: VideoClipItem?,
    currentPlaybackMs: Long,
    isPlaying: Boolean,
    textOverlays: List<TextOverlayItem>,
    stickerOverlays: List<StickerOverlayItem>,
    canvasBlurLevel: Int,
    modifier: Modifier = Modifier
) {
    // Pulse & Glitch animations for effects
    val infiniteTransition = rememberInfiniteTransition(label = "player_fx")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )
    val glitchOffset by infiniteTransition.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(80, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glitch"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(CapCutBackground),
        contentAlignment = Alignment.Center
    ) {
        // Blurred Background Canvas if clip doesn't fill viewport
        if (currentClip != null && canvasBlurLevel > 0) {
            val blurDp = when (canvasBlurLevel) {
                1 -> 12.dp
                2 -> 24.dp
                else -> 40.dp
            }
            Image(
                painter = painterResource(id = currentClip.drawableRes),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxSize()
                    .blur(blurDp)
                    .graphicsLayer(alpha = 0.5f),
                contentScale = ContentScale.Crop
            )
        }

        // Main Video Frame adhering to selected Aspect Ratio
        Box(
            modifier = Modifier
                .fillMaxHeight(0.95f)
                .aspectRatio(aspectRatio.ratio)
                .clip(RoundedCornerShape(8.dp))
                .background(Color.Black)
                .border(1.dp, CapCutBorder, RoundedCornerShape(8.dp))
                .testTag("video_player_canvas"),
            contentAlignment = Alignment.Center
        ) {
            if (currentClip != null) {
                // Color Matrix for Filter & Adjustment
                val colorMatrix = remember(currentClip.filter, currentClip.brightnessAdj, currentClip.contrastAdj, currentClip.saturationAdj) {
                    ColorMatrix().apply {
                        val baseSaturation = currentClip.filter.saturation * (1f + currentClip.saturationAdj)
                        setToSaturation(baseSaturation)
                    }
                }

                val effectScale = if (currentClip.effect == EffectPreset.ZOOM_PULSE && isPlaying) pulseScale else 1.0f
                val glitchX = if (currentClip.effect == EffectPreset.GLITCH_RGB && isPlaying) glitchOffset else 0f

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = currentClip.scaleFactor * effectScale
                            scaleY = currentClip.scaleFactor * effectScale
                            rotationZ = currentClip.rotationAngle
                            translationX = glitchX
                        }
                ) {
                    Image(
                        painter = painterResource(id = currentClip.drawableRes),
                        contentDescription = "Video Frame",
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                alpha = if (currentClip.isBackgroundRemoved) 0.85f else 1.0f
                            },
                        contentScale = ContentScale.Crop,
                        colorFilter = ColorFilter.colorMatrix(colorMatrix)
                    )

                    // Effect Overlay Shaders
                    when (currentClip.effect) {
                        EffectPreset.VHS_SCANLINES -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color(0x33330055))
                            )
                        }
                        EffectPreset.NEON_AURA -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .border(4.dp, CapCutCyan.copy(alpha = 0.6f))
                            )
                        }
                        EffectPreset.OPTICAL_GLOW -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(CapCutCyan.copy(alpha = 0.12f))
                            )
                        }
                        else -> {}
                    }
                }
            } else {
                Text(
                    text = "No clip at playhead",
                    color = CapCutTextSecondary,
                    fontSize = 13.sp
                )
            }

            // Text Overlays
            textOverlays.forEach { textItem ->
                val isVisible = currentPlaybackMs in textItem.startMs until (textItem.startMs + textItem.durationMs)
                if (isVisible) {
                    val parsedColor = try {
                        Color(android.graphics.Color.parseColor(textItem.textColorHex))
                    } catch (e: Exception) {
                        Color.White
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        contentAlignment = when {
                            textItem.posYFraction < 0.33f -> Alignment.TopCenter
                            textItem.posYFraction < 0.66f -> Alignment.Center
                            else -> Alignment.BottomCenter
                        }
                    ) {
                        Surface(
                            color = textItem.backgroundColorHex?.let {
                                try { Color(android.graphics.Color.parseColor(it)) } catch (e: Exception) { Color.Transparent }
                            } ?: Color.Transparent,
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = textItem.text,
                                color = parsedColor,
                                fontSize = (18 * textItem.scale).sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }

            // Sticker Overlays
            stickerOverlays.forEach { stickerItem ->
                val isVisible = currentPlaybackMs in stickerItem.startMs until (stickerItem.startMs + stickerItem.durationMs)
                if (isVisible) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = when {
                            stickerItem.posXFraction > 0.6f -> Alignment.TopEnd
                            stickerItem.posXFraction < 0.4f -> Alignment.TopStart
                            else -> Alignment.Center
                        }
                    ) {
                        Text(
                            text = stickerItem.symbolOrEmoji,
                            fontSize = (32 * stickerItem.scale).sp,
                            modifier = Modifier.rotate(stickerItem.rotation)
                        )
                    }
                }
            }

            // Watermark Badge (CapCut style)
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .background(Color(0x66000000), RoundedCornerShape(4.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "CapCut 4K",
                    color = Color.White.copy(alpha = 0.75f),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}
