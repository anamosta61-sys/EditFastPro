package com.editfastpro.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ClosedCaption
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.editfastpro.app.ui.components.EditFastTopBar
import com.editfastpro.app.ui.components.EditFastVideoPlayer
import com.editfastpro.app.ui.components.GradientPrimaryButton
import com.editfastpro.app.ui.components.SectionCard
import com.editfastpro.app.ui.components.SelectablePill
import com.editfastpro.app.ui.components.VideoTimeline
import com.editfastpro.app.ui.components.formatTimeMs
import com.editfastpro.app.ui.components.parseHexColor
import com.editfastpro.app.ui.state.EditorUiState
import com.editfastpro.app.ui.theme.BgObsidian
import com.editfastpro.app.ui.theme.BorderSubtle
import com.editfastpro.app.ui.theme.BrandCyan
import com.editfastpro.app.ui.theme.BrandPink
import com.editfastpro.app.ui.theme.BrandViolet
import com.editfastpro.app.ui.theme.SurfaceCard
import com.editfastpro.app.ui.theme.TextMuted
import com.editfastpro.app.ui.theme.TextPrimary
import com.editfastpro.app.ui.theme.TextSecondary

@Composable
fun EditorScreen(
    uiState: EditorUiState,
    onBack: () -> Unit,
    onTogglePlay: () -> Unit,
    onSeek: (Long) -> Unit,
    onTrimChange: (Long, Long) -> Unit,
    onSpeedChange: (Float) -> Unit,
    onAspectRatioChange: (String) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onBgMusicVolumeChange: (Float) -> Unit,
    onToggleAutoEnhance: () -> Unit,
    onSaveTimeline: () -> Unit,
    onOpenCaptions: () -> Unit,
    onOpenMotion: () -> Unit,
    onOpenPreview: () -> Unit,
    onOpenExport: () -> Unit,
    onPlayerPositionChanged: (Long) -> Unit,
    onPlayerDurationReady: (Long) -> Unit,
    onPlayerPlayingChanged: (Boolean) -> Unit
) {
    val project = uiState.activeProject
    val durationMs = project?.durationMs ?: 42_500L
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
            title = project?.title ?: "محرر الفيديو",
            subtitle = "أبعاد ${uiState.aspectRatio} • سرعة ${uiState.playbackSpeed}x",
            onBack = onBack,
            trailing = {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = BrandViolet.copy(alpha = 0.2f),
                    border = BorderStroke(1.dp, BrandViolet),
                    modifier = Modifier.clickable(onClick = onOpenExport)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FileUpload,
                            contentDescription = "تصدير",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "تصدير",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White
                        )
                    }
                }
            }
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Video Canvas Preview
            item {
                val ratioFloat = when (uiState.aspectRatio) {
                    "16:9" -> 16f / 9f
                    "1:1" -> 1.1f
                    "4:5" -> 4f / 4.2f
                    else -> 9f / 11f
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(ratioFloat)
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color(0xFF1A1538), Color(0xFF0C1726), Color(0xFF0E0F19))
                            )
                        )
                ) {
                    val resolvedVideoUrl = uiState.serverConfig.resolveMediaUrl(project?.videoUrl)
                    EditFastVideoPlayer(
                        videoUrl = resolvedVideoUrl,
                        isPlaying = uiState.isPlaying,
                        currentTimeMs = uiState.currentTimeMs,
                        playbackSpeed = uiState.playbackSpeed,
                        volume = uiState.volume,
                        onPositionChanged = onPlayerPositionChanged,
                        onDurationReady = onPlayerDurationReady,
                        onIsPlayingChanged = onPlayerPlayingChanged,
                        modifier = Modifier
                            .fillMaxSize()
                            .clickable(onClick = onTogglePlay)
                    )

                    // Top indicators
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.TopCenter)
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color.Black.copy(alpha = 0.55f)
                        ) {
                            Text(
                                text = uiState.aspectRatio,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        IconButton(
                            onClick = onOpenPreview,
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.55f))
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Fullscreen,
                                contentDescription = "معاينة كاملة",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    // Active Motion overlay badge
                    if (activeMotion != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = parseHexColor(activeMotion.primaryColorHex).copy(alpha = 0.85f),
                            modifier = Modifier.align(Alignment.Center)
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = activeMotion.titleText,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.ExtraBold
                                    ),
                                    color = Color.White
                                )
                                if (activeMotion.subtitleText.isNotBlank()) {
                                    Text(
                                        text = activeMotion.subtitleText,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.9f)
                                    )
                                }
                            }
                        }
                    } else if (!uiState.isPlaying) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = "تشغيل",
                            tint = Color.White.copy(alpha = 0.9f),
                            modifier = Modifier
                                .align(Alignment.Center)
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(BrandViolet.copy(alpha = 0.55f))
                                .clickable(onClick = onTogglePlay)
                                .padding(10.dp)
                        )
                    }

                    // Active Arabic Caption preview
                    if (activeCaption != null) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color.Black.copy(alpha = 0.65f),
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 14.dp, start = 12.dp, end = 12.dp)
                        ) {
                            Text(
                                text = activeCaption.text,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = Color.White,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            // Playback Action Bar
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onTogglePlay,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(BrandViolet)
                        ) {
                            Icon(
                                imageVector = if (uiState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (uiState.isPlaying) "إيقاف" else "تشغيل",
                                tint = Color.White
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "${formatTimeMs(uiState.currentTimeMs)} / ${formatTimeMs(durationMs)}",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SelectablePill(
                            label = "معاينة",
                            selected = false,
                            onClick = onOpenPreview,
                            accentColor = BrandCyan
                        )
                    }
                }
            }

            // Interactive Timeline
            item {
                VideoTimeline(
                    durationMs = durationMs,
                    currentTimeMs = uiState.currentTimeMs,
                    trimStartMs = uiState.trimStartMs,
                    trimEndMs = uiState.trimEndMs,
                    captions = uiState.captions,
                    motionLayers = uiState.motionLayers,
                    onSeek = onSeek
                )
            }

            // Trim & Ratio Controls
            item {
                SectionCard {
                    Text(
                        text = "القص وأبعاد الفيديو",
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "نطاق القص: ${formatTimeMs(uiState.trimStartMs)} إلى ${formatTimeMs(uiState.trimEndMs)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    RangeSlider(
                        value = uiState.trimStartMs.toFloat()..uiState.trimEndMs.toFloat(),
                        onValueChange = { range ->
                            onTrimChange(range.start.toLong(), range.endInclusive.toLong())
                        },
                        valueRange = 0f..durationMs.coerceAtLeast(1000L).toFloat(),
                        colors = SliderDefaults.colors(
                            thumbColor = BrandCyan,
                            activeTrackColor = BrandViolet,
                            inactiveTrackColor = BorderSubtle
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("9:16", "16:9", "1:1", "4:5").forEach { ratio ->
                            SelectablePill(
                                label = ratio,
                                selected = uiState.aspectRatio == ratio,
                                onClick = { onAspectRatioChange(ratio) },
                                accentColor = BrandViolet
                            )
                        }
                    }
                }
            }

            // Speed Controls
            item {
                SectionCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Speed,
                            contentDescription = null,
                            tint = BrandCyan,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "سرعة التشغيل",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(0.5f, 1.0f, 1.25f, 1.5f, 2.0f).forEach { speed ->
                            SelectablePill(
                                label = "${speed}x",
                                selected = uiState.playbackSpeed == speed,
                                onClick = { onSpeedChange(speed) },
                                accentColor = BrandCyan
                            )
                        }
                    }
                }
            }

            // Audio Controls
            item {
                SectionCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.VolumeUp,
                            contentDescription = null,
                            tint = BrandPink,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "الصوت والموسيقى الخلفية",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "مستوى صوت الفيديو: ${(uiState.volume * 100).toInt()}%",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Slider(
                        value = uiState.volume,
                        onValueChange = onVolumeChange,
                        valueRange = 0f..1.5f,
                        colors = SliderDefaults.colors(
                            thumbColor = BrandPink,
                            activeTrackColor = BrandPink
                        )
                    )
                    Text(
                        text = "مستوى الموسيقى الخلفية: ${(uiState.bgMusicVolume * 100).toInt()}%",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Slider(
                        value = uiState.bgMusicVolume,
                        onValueChange = onBgMusicVolumeChange,
                        valueRange = 0f..1f,
                        colors = SliderDefaults.colors(
                            thumbColor = BrandCyan,
                            activeTrackColor = BrandCyan
                        )
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "تحسين الصوت وتقليل الضوضاء",
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary
                            )
                            Text(
                                text = "يتم تطبيقه أثناء المعالجة على السيرفر",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                        }
                        Switch(
                            checked = uiState.autoEnhanceAudio,
                            onCheckedChange = { onToggleAutoEnhance() },
                            colors = SwitchDefaults.colors(checkedTrackColor = BrandViolet)
                        )
                    }
                }
            }

            // Save to Server CTA
            item {
                GradientPrimaryButton(
                    text = "حفظ إعدادات المونتاج على السيرفر",
                    icon = Icons.Rounded.Save,
                    isLoading = uiState.isSavingTimeline,
                    onClick = onSaveTimeline,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }

        // Bottom Editor Tool Tabs
        Surface(
            color = SurfaceCard,
            border = BorderStroke(1.dp, BorderSubtle)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                EditorToolTab(
                    label = "كابشن عربي",
                    icon = Icons.Rounded.ClosedCaption,
                    accent = BrandPink,
                    onClick = onOpenCaptions
                )
                EditorToolTab(
                    label = "موشن عربي",
                    icon = Icons.Rounded.AutoAwesome,
                    accent = BrandCyan,
                    onClick = onOpenMotion
                )
                EditorToolTab(
                    label = "معاينة",
                    icon = Icons.Rounded.Fullscreen,
                    accent = BrandViolet,
                    onClick = onOpenPreview
                )
                EditorToolTab(
                    label = "تصدير",
                    icon = Icons.Rounded.FileUpload,
                    accent = Color(0xFF22C55E),
                    onClick = onOpenExport
                )
            }
        }
    }
}

@Composable
private fun EditorToolTab(
    label: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = accent,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextPrimary
        )
    }
}
