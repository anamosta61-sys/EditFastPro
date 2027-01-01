package com.editfastpro.app.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ClosedCaption
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.VideoCall
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.editfastpro.app.data.model.ProjectDto
import com.editfastpro.app.ui.components.GradientPrimaryButton
import com.editfastpro.app.ui.components.SelectablePill
import com.editfastpro.app.ui.components.formatTimeMs
import com.editfastpro.app.ui.state.EditorUiState
import com.editfastpro.app.ui.theme.BgObsidian
import com.editfastpro.app.ui.theme.BorderSubtle
import com.editfastpro.app.ui.theme.BrandCyan
import com.editfastpro.app.ui.theme.BrandPink
import com.editfastpro.app.ui.theme.BrandViolet
import com.editfastpro.app.ui.theme.StatusSuccess
import com.editfastpro.app.ui.theme.StatusWarning
import com.editfastpro.app.ui.theme.SurfaceCard
import com.editfastpro.app.ui.theme.TextMuted
import com.editfastpro.app.ui.theme.TextPrimary
import com.editfastpro.app.ui.theme.TextSecondary

@Composable
fun HomeScreen(
    uiState: EditorUiState,
    onUploadVideo: (localUri: String, title: String, aspectRatio: String) -> Unit,
    onOpenProject: (ProjectDto) -> Unit,
    onQuickNavigateCaptions: () -> Unit,
    onQuickNavigateMotion: () -> Unit,
    onQuickNavigateExport: () -> Unit,
    onOpenSettings: () -> Unit
) {
    var selectedRatio by remember { mutableStateOf("9:16") }

    val videoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            onUploadVideo(uri.toString(), "فيديو مستورد جديد", selectedRatio)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(BgObsidian),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Brand Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    Brush.linearGradient(listOf(BrandViolet, BrandCyan))
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "EditFastPro",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontWeight = FontWeight.ExtraBold
                            ),
                            color = TextPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "مونتاج سريع • كابشن وموشن عربي بالذكاء الاصطناعي",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }

                val isMock = uiState.serverConfig.useMockMode
                val badgeColor = if (isMock) StatusWarning else StatusSuccess
                val badgeLabel = if (isMock) "Mock" else "سيرفر مباشر"
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = badgeColor.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.55f)),
                    modifier = Modifier.clickable(onClick = onOpenSettings)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = badgeLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = badgeColor
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = "إعدادات السيرفر",
                            tint = badgeColor,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        // Hero Create Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF281F5E), Color(0xFF13263E))
                        )
                    )
                    .padding(20.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "ابدأ مشروع فيديو جديد",
                        style = MaterialTheme.typography.displaySmall,
                        color = Color.White
                    )
                    Text(
                        text = "اختر أبعاد الفيديو ثم استورد من الهاتف لرفع المشروع وتجهيزه للمونتاج والكابشن العربي.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFD5DCF0)
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("9:16", "16:9", "1:1", "4:5").forEach { ratio ->
                            SelectablePill(
                                label = ratio,
                                selected = selectedRatio == ratio,
                                onClick = { selectedRatio = ratio },
                                accentColor = BrandCyan
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        GradientPrimaryButton(
                            text = "استيراد فيديو",
                            icon = Icons.Rounded.VideoCall,
                            isLoading = uiState.isUploading,
                            onClick = { videoPickerLauncher.launch("video/*") },
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color.White.copy(alpha = 0.08f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
                            modifier = Modifier
                                .height(52.dp)
                                .clickable(enabled = !uiState.isUploading) {
                                    onUploadVideo(
                                        "content://demo/sample_reel.mp4",
                                        "تجربة سريعة - ريلز",
                                        selectedRatio
                                    )
                                }
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "تجريبي",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }

        // Quick Tools Row
        item {
            Text(
                text = "أدوات سريعة",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickToolCard(
                    title = "كابشن عربي",
                    subtitle = "توليد تلقائي",
                    icon = Icons.Rounded.ClosedCaption,
                    accent = BrandPink,
                    modifier = Modifier.weight(1f),
                    onClick = onQuickNavigateCaptions
                )
                QuickToolCard(
                    title = "موشن جرافيك",
                    subtitle = "قوالب جاهزة",
                    icon = Icons.Rounded.AutoAwesome,
                    accent = BrandCyan,
                    modifier = Modifier.weight(1f),
                    onClick = onQuickNavigateMotion
                )
                QuickToolCard(
                    title = "التصدير",
                    subtitle = "حتى 4K",
                    icon = Icons.Rounded.FileUpload,
                    accent = BrandViolet,
                    modifier = Modifier.weight(1f),
                    onClick = onQuickNavigateExport
                )
            }
        }

        // Recent Projects Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "مشاريعك الأخيرة",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Text(
                    text = "${uiState.projects.size} مشاريع",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
            }
        }

        if (uiState.isLoadingProjects) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = BrandViolet)
                }
            }
        } else {
            items(uiState.projects, key = { it.projectId }) { project ->
                ProjectListCard(
                    project = project,
                    isActive = uiState.activeProject?.projectId == project.projectId,
                    onClick = { onOpenProject(project) }
                )
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun QuickToolCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = SurfaceCard,
        border = BorderStroke(1.dp, BorderSubtle)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accent,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = TextPrimary
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
            }
        }
    }
}

@Composable
private fun ProjectListCard(
    project: ProjectDto,
    isActive: Boolean,
    onClick: () -> Unit
) {
    val statusColor = when (project.status) {
        "ready", "uploaded" -> StatusSuccess
        else -> StatusWarning
    }
    val statusLabel = when (project.status) {
        "ready" -> "جاهز"
        "uploaded" -> "مرفوع"
        else -> "مسودة"
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = SurfaceCard,
        border = BorderStroke(
            width = if (isActive) 1.5.dp else 1.dp,
            color = if (isActive) BrandViolet else BorderSubtle
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(62.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF231D47), Color(0xFF162C3B))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Movie,
                    contentDescription = null,
                    tint = BrandCyan,
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = project.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${project.aspectRatio} • ${formatTimeMs(project.durationMs)} • ${project.fps} FPS",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                if (project.createdAt.isNotBlank()) {
                    Text(
                        text = project.createdAt,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                }
            }

            Surface(
                shape = CircleShape,
                color = statusColor.copy(alpha = 0.16f)
            ) {
                Text(
                    text = statusLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = statusColor,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }
    }
}
