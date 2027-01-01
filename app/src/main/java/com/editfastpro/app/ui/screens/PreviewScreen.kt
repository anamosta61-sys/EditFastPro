package com.editfastpro.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ClosedCaption
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.editfastpro.app.ui.components.EditFastTopBar
import com.editfastpro.app.ui.components.EditFastVideoPlayer
import com.editfastpro.app.ui.components.GradientPrimaryButton
import com.editfastpro.app.ui.components.SelectablePill
import com.editfastpro.app.ui.components.formatTimeMs
import com.editfastpro.app.ui.components.parseHexColor
import com.editfastpro.app.ui.state.EditorUiState
import com.editfastpro.app.ui.theme.BgObsidian
import com.editfastpro.app.ui.theme.BorderSubtle
import com.editfastpro.app.ui.theme.BrandCyan
import com.editfastpro.app.ui.theme.BrandPink
import com.editfastpro.app.ui.theme.BrandViolet
import com.editfastpro.app.ui.theme.SurfaceCard
import com.editfastpro.app.ui.theme.TextPrimary
import com.editfastpro.app.ui.theme.TextSecondary

@Composable
fun PreviewScreen(
    uiState: EditorUiState,
    onBack: () -> Unit,
    onTogglePlay: () -> Unit,
    onSeek: (Long) -> Unit,
    onToggleCaptions: () -> Unit,
    onToggleMotion: () -> Unit,
    onProceedExport: () -> Unit,
    onPlayerPositionChanged: (Long) -> Unit,
    onPlayerDurationReady: (Long) -> Unit,
    onPlayerPlayingChanged: (Boolean) -> Unit
) {
    val durationMs = uiState.activeProject?.durationMs ?: 42_500L
    val activeCaption = uiState.captions.firstOrNull {
        uiState.currentTimeMs in it.startMs..it.endMs
    }
    val activeMotion = uiState.motionLayers.firstOrNull {
        uiState.currentTimeMs in it.startMs..it.endMs
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgObsidian)
    ) {
        EditFastTopBar(
            title = "معاينة الفيديو",
            subtitle = "معاينة الكابشن والموشن قبل التصدير النهائي",
            onBack = onBack
        )

        // Centered Video Player Canvas
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            val aspect = when (uiState.aspectRatio) {
                "16:9" -> 16f / 9f
                "1:1" -> 1f
                "4:5" -> 4f / 5f
                else -> 9f / 14f
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(aspect)
                    .clip(RoundedCornerShape(26.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFF211A4A), Color(0xFF0B1C2E), Color(0xFF0A0B10))
                        )
                    )
            ) {
                val resolvedVideoUrl = uiState.serverConfig.resolveMediaUrl(uiState.activeProject?.videoUrl)
                EditFastVideoPlayer(
                    videoUrl = resolvedVideoUrl,
                    isPlaying = uiState.isPlaying,
                    currentTimeMs = uiState.currentTimeMs,
                    playbackSpeed = uiState.playbackSpeed,
                    volume = uiState.volume,
                    onPositionChanged = onPlayerPositionChanged,
                    onDurationReady = onPlayerDurationReady,
                    onIsPlayingChanged = onPlayerPlayingChanged,
                    modifier = Modifier.fillMaxSize()
                )

                // Top Info
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color.Black.copy(alpha = 0.55f)
                    ) {
                        Text(
                            text = "${uiState.aspectRatio} • ${uiState.playbackSpeed}x",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = BrandCyan.copy(alpha = 0.2f),
                        border = BorderStroke(1.dp, BrandCyan.copy(alpha = 0.5f))
                    ) {
                        Text(
                            text = if (uiState.isPlaying) "جارٍ العرض" else "متوقف",
                            style = MaterialTheme.typography.labelSmall,
                            color = BrandCyan,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }

                // Live Motion Overlay
                androidx.compose.animation.AnimatedVisibility(
                    visible = uiState.showMotionInPreview && activeMotion != null,
                    enter = fadeIn() + scaleIn(),
                    exit = fadeOut(),
                    modifier = Modifier.align(Alignment.Center)
                ) {
                    activeMotion?.let { layer ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = parseHexColor(layer.primaryColorHex).copy(alpha = 0.9f),
                            shadowElevation = 12.dp
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = layer.titleText,
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontWeight = FontWeight.ExtraBold
                                    ),
                                    color = Color.White,
                                    textAlign = TextAlign.Center
                                )
                                if (layer.subtitleText.isNotBlank()) {
                                    Text(
                                        text = layer.subtitleText,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.9f)
                                    )
                                }
                            }
                        }
                    }
                }

                // Live Arabic Caption Overlay
                androidx.compose.animation.AnimatedVisibility(
                    visible = uiState.showCaptionsInPreview && activeCaption != null,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier
                        .align(
                            when (uiState.captionStyle.position) {
                                "top" -> Alignment.TopCenter
                                "center" -> Alignment.Center
                                else -> Alignment.BottomCenter
                            }
                        )
                        .padding(
                            top = if (uiState.captionStyle.position == "top") 42.dp else 0.dp,
                            bottom = if (uiState.captionStyle.position == "bottom") 16.dp else 0.dp
                        )
                ) {
                    activeCaption?.let { seg ->
                        val highlightColor = parseHexColor(uiState.captionStyle.highlightColorHex, BrandPink)
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color.Black.copy(alpha = 0.72f),
                            border = BorderStroke(1.dp, highlightColor.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = seg.text,
                                fontSize = (uiState.captionStyle.fontSizeSp * 0.65f).sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
            }
        }

        // Bottom Controls Sheet
        Surface(
            color = SurfaceCard,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            border = BorderStroke(1.dp, BorderSubtle)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = formatTimeMs(uiState.currentTimeMs),
                        style = MaterialTheme.typography.labelMedium,
                        color = BrandCyan
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SelectablePill(
                            label = "كابشن",
                            selected = uiState.showCaptionsInPreview,
                            onClick = onToggleCaptions,
                            accentColor = BrandPink
                        )
                        SelectablePill(
                            label = "موشن",
                            selected = uiState.showMotionInPreview,
                            onClick = onToggleMotion,
                            accentColor = BrandCyan
                        )
                    }
                    Text(
                        text = formatTimeMs(durationMs),
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary
                    )
                }

                Slider(
                    value = uiState.currentTimeMs.toFloat(),
                    onValueChange = { onSeek(it.toLong()) },
                    valueRange = 0f..durationMs.coerceAtLeast(1000L).toFloat(),
                    colors = SliderDefaults.colors(
                        thumbColor = BrandCyan,
                        activeTrackColor = BrandViolet,
                        inactiveTrackColor = BorderSubtle
                    )
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { onSeek(uiState.trimStartMs) },
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(BgObsidian)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Replay,
                            contentDescription = "إعادة",
                            tint = TextPrimary
                        )
                    }
                    Spacer(modifier = Modifier.width(18.dp))
                    IconButton(
                        onClick = onTogglePlay,
                        modifier = Modifier
                            .size(58.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(BrandViolet, BrandCyan)))
                    ) {
                        Icon(
                            imageVector = if (uiState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = if (uiState.isPlaying) "إيقاف" else "تشغيل",
                            tint = Color.White,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(18.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.ClosedCaption,
                            contentDescription = null,
                            tint = if (uiState.captions.isNotEmpty()) BrandPink else TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = if (uiState.motionLayers.isNotEmpty()) BrandCyan else TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))
                GradientPrimaryButton(
                    text = "المتابعة إلى التصدير النهائي",
                    icon = Icons.Rounded.FileUpload,
                    onClick = onProceedExport,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
