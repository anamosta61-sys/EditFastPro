package com.editfastpro.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.editfastpro.app.ui.components.EditFastTopBar
import com.editfastpro.app.ui.components.GradientPrimaryButton
import com.editfastpro.app.ui.components.SectionCard
import com.editfastpro.app.ui.components.SelectablePill
import com.editfastpro.app.ui.state.EditorUiState
import com.editfastpro.app.ui.theme.BgObsidian
import com.editfastpro.app.ui.theme.BorderSubtle
import com.editfastpro.app.ui.theme.BrandCyan
import com.editfastpro.app.ui.theme.BrandPink
import com.editfastpro.app.ui.theme.BrandViolet
import com.editfastpro.app.ui.theme.StatusSuccess
import com.editfastpro.app.ui.theme.SurfaceCard
import com.editfastpro.app.ui.theme.TextMuted
import com.editfastpro.app.ui.theme.TextPrimary
import com.editfastpro.app.ui.theme.TextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExportScreen(
    uiState: EditorUiState,
    onBack: () -> Unit,
    onResolutionChange: (String) -> Unit,
    onFpsChange: (Int) -> Unit,
    onCodecChange: (String) -> Unit,
    onAudioPresetChange: (String) -> Unit,
    onToggleBurnCaptions: () -> Unit,
    onToggleIncludeMotion: () -> Unit,
    onToggleWatermark: () -> Unit,
    onStartExport: () -> Unit,
    onResetExport: () -> Unit,
    onDownloadClicked: (String) -> Unit,
    onShareClicked: (String) -> Unit
) {
    val estimatedMb = when (uiState.exportResolution) {
        "4k" -> if (uiState.exportFps == 60) "84 MB" else "58 MB"
        "1080p" -> if (uiState.exportFps == 60) "41 MB" else "28 MB"
        else -> "14 MB"
    }

    val job = uiState.exportJob

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgObsidian)
    ) {
        EditFastTopBar(
            title = "تصدير الفيديو",
            subtitle = uiState.activeProject?.title ?: "إعدادات الرندر على السيرفر",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Active Job Progress or Completed Card
            if (job != null) {
                item {
                    SectionCard {
                        if (job.status == "completed") {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(CircleShape)
                                        .background(StatusSuccess.copy(alpha = 0.18f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = StatusSuccess,
                                        modifier = Modifier.size(38.dp)
                                    )
                                }
                                Text(
                                    text = "تم تصدير الفيديو بنجاح!",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = TextPrimary
                                )
                                val sizeMb = (job.fileSizeBytes ?: 28_450_120L) / (1024.0 * 1024.0)
                                Text(
                                    text = "الحجم النهائي: ${"%.1f".format(sizeMb)} MB • رقم العملية: ${job.jobId}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                    textAlign = TextAlign.Center
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    GradientPrimaryButton(
                                        text = "تحميل الفيديو",
                                        icon = Icons.Rounded.Download,
                                        onClick = { onDownloadClicked(job.downloadUrl ?: "") },
                                        brush = Brush.horizontalGradient(listOf(StatusSuccess, BrandCyan)),
                                        modifier = Modifier.weight(1f)
                                    )
                                    OutlinedButton(
                                        onClick = { onShareClicked(job.downloadUrl ?: "") },
                                        modifier = Modifier.height(52.dp),
                                        shape = RoundedCornerShape(16.dp),
                                        border = BorderStroke(1.dp, BorderSubtle)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Share,
                                            contentDescription = "مشاركة",
                                            tint = TextPrimary
                                        )
                                    }
                                }
                                OutlinedButton(
                                    onClick = onResetExport,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, BorderSubtle)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Refresh,
                                        contentDescription = null,
                                        tint = TextSecondary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("تصدير بإعدادات أخرى", color = TextSecondary)
                                }
                            }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = job.currentStage,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = "${job.progressPercent}%",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.ExtraBold
                                        ),
                                        color = BrandCyan
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { (job.progressPercent / 100f).coerceIn(0f, 1f) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(10.dp)
                                        .clip(RoundedCornerShape(8.dp)),
                                    color = BrandCyan,
                                    trackColor = BorderSubtle
                                )
                                Text(
                                    text = "الحالة: ${job.status} • الوقت المتبقي التقريبي: ${job.estimatedSecondsLeft} ثانية",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMuted
                                )
                            }
                        }
                    }
                }
            }

            // Quality & Resolution
            item {
                SectionCard {
                    Text(
                        text = "الدقة ومعدل الإطارات",
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("720p" to "720p HD", "1080p" to "1080p FHD", "4k" to "4K UHD").forEach { (key, label) ->
                            SelectablePill(
                                label = label,
                                selected = uiState.exportResolution == key,
                                onClick = { onResolutionChange(key) },
                                accentColor = BrandViolet
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(30, 60).forEach { fps ->
                            SelectablePill(
                                label = "$fps FPS",
                                selected = uiState.exportFps == fps,
                                onClick = { onFpsChange(fps) },
                                accentColor = BrandCyan
                            )
                        }
                        listOf("h264" to "H.264", "h265" to "H.265").forEach { (codec, label) ->
                            SelectablePill(
                                label = label,
                                selected = uiState.exportCodec == codec,
                                onClick = { onCodecChange(codec) },
                                accentColor = BrandPink
                            )
                        }
                    }
                }
            }

            // Audio Preset
            item {
                SectionCard {
                    Text(
                        text = "معالجة الصوت النهائي",
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            "original" to "أصلي",
                            "voice_boost" to "تعزيز الصوت",
                            "podcast" to "بودكاست",
                            "cinematic" to "سينمائي"
                        ).forEach { (key, label) ->
                            SelectablePill(
                                label = label,
                                selected = uiState.exportAudioPreset == key,
                                onClick = { onAudioPresetChange(key) },
                                accentColor = BrandCyan
                            )
                        }
                    }
                }
            }

            // Burn-in & Options
            item {
                SectionCard {
                    ExportSwitchRow(
                        title = "دمج الكابشن العربي في الفيديو",
                        subtitle = "حرق النص العربي مباشرة (Burn-in)",
                        checked = uiState.exportBurnCaptions,
                        onToggle = onToggleBurnCaptions
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    ExportSwitchRow(
                        title = "تضمين طبقات الموشن جرافيك",
                        subtitle = "${uiState.motionLayers.size} طبقات مضافة",
                        checked = uiState.exportIncludeMotion,
                        onToggle = onToggleIncludeMotion
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    ExportSwitchRow(
                        title = "إضافة علامة EditFastPro المائية",
                        subtitle = "اختياري للنسخة المجانية",
                        checked = uiState.exportIncludeWatermark,
                        onToggle = onToggleWatermark
                    )
                }
            }

            // Summary Estimate
            item {
                SectionCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "الحجم المتوقع للملف",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            Text(
                                text = estimatedMb,
                                style = MaterialTheme.typography.headlineSmall,
                                color = BrandCyan
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "صيغة الطلب",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            Text(
                                text = "POST /export",
                                style = MaterialTheme.typography.labelMedium,
                                color = BrandPink
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }

        Surface(
            color = SurfaceCard,
            border = BorderStroke(1.dp, BorderSubtle)
        ) {
            GradientPrimaryButton(
                text = if (uiState.isExporting) "جارٍ التصدير..." else "بدء التصدير النهائي",
                icon = Icons.Rounded.FileUpload,
                isLoading = uiState.isExporting,
                enabled = !uiState.isExporting,
                onClick = onStartExport,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            )
        }
    }
}

@Composable
private fun ExportSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onToggle: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = { onToggle() },
            colors = SwitchDefaults.colors(checkedTrackColor = BrandViolet)
        )
    }
}
