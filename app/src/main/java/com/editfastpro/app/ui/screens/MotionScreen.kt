package com.editfastpro.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.editfastpro.app.data.model.MotionTemplateDto
import com.editfastpro.app.ui.components.EditFastTopBar
import com.editfastpro.app.ui.components.GradientPrimaryButton
import com.editfastpro.app.ui.components.ProBadge
import com.editfastpro.app.ui.components.SectionCard
import com.editfastpro.app.ui.components.SelectablePill
import com.editfastpro.app.ui.components.formatTimeMs
import com.editfastpro.app.ui.components.parseHexColor
import com.editfastpro.app.ui.state.EditorUiState
import com.editfastpro.app.ui.theme.BgObsidian
import com.editfastpro.app.ui.theme.BorderSubtle
import com.editfastpro.app.ui.theme.BrandCyan
import com.editfastpro.app.ui.theme.BrandViolet
import com.editfastpro.app.ui.theme.SurfaceCard
import com.editfastpro.app.ui.theme.TextMuted
import com.editfastpro.app.ui.theme.TextPrimary
import com.editfastpro.app.ui.theme.TextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MotionScreen(
    uiState: EditorUiState,
    onBack: () -> Unit,
    onSelectCategory: (String) -> Unit,
    onAddTemplate: (MotionTemplateDto) -> Unit,
    onUpdateLayerTitle: (String, String) -> Unit,
    onRemoveLayer: (String) -> Unit,
    onSaveMotionLayers: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgObsidian)
    ) {
        EditFastTopBar(
            title = "الموشن جرافيك العربي",
            subtitle = "قوالب حركية وعناوين جاهزة للدمج على السيرفر",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Category Filters
            item {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val categories = listOf(
                        "all" to "الكل",
                        "kinetic_text" to "نصوص حركية",
                        "lower_third" to "شريط اسم",
                        "callout" to "تنبيهات",
                        "transition" to "انتقالات",
                        "emoji_burst" to "إيموجي"
                    )
                    categories.forEach { (key, label) ->
                        SelectablePill(
                            label = label,
                            selected = uiState.selectedMotionCategory == key,
                            onClick = { onSelectCategory(key) },
                            accentColor = BrandCyan
                        )
                    }
                }
            }

            // Templates Section
            item {
                Text(
                    text = "قوالب الموشن المتاحة (${uiState.motionTemplates.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
            }

            items(uiState.motionTemplates, key = { it.id }) { template ->
                MotionTemplateCard(
                    template = template,
                    onAdd = { onAddTemplate(template) }
                )
            }

            // Active Motion Layers
            item {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "الطبقات المضافة على التايم لاين (${uiState.motionLayers.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
            }

            if (uiState.motionLayers.isEmpty()) {
                item {
                    SectionCard {
                        Text(
                            text = "اختر قالباً من الأعلى لإضافته عند الوقت الحالي (${formatTimeMs(uiState.currentTimeMs)}).",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextMuted
                        )
                    }
                }
            } else {
                items(uiState.motionLayers, key = { it.id }) { layer ->
                    SectionCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = parseHexColor(layer.primaryColorHex).copy(alpha = 0.2f)
                            ) {
                                Text(
                                    text = "${formatTimeMs(layer.startMs)} - ${formatTimeMs(layer.endMs)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BrandCyan,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            IconButton(onClick = { onRemoveLayer(layer.id) }) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "حذف الطبقة",
                                    tint = TextMuted
                                )
                            }
                        }
                        OutlinedTextField(
                            value = layer.titleText,
                            onValueChange = { onUpdateLayerTitle(layer.id, it) },
                            label = { Text("النص الظاهر في الموشن") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = BrandCyan,
                                unfocusedBorderColor = BorderSubtle,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary,
                                focusedLabelColor = BrandCyan,
                                unfocusedLabelColor = TextSecondary
                            ),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(6.dp)) }
        }

        Surface(
            color = SurfaceCard,
            border = BorderStroke(1.dp, BorderSubtle)
        ) {
            GradientPrimaryButton(
                text = "حفظ طبقات الموشن على السيرفر",
                icon = Icons.Rounded.Save,
                isLoading = uiState.isSavingTimeline,
                onClick = onSaveMotionLayers,
                brush = Brush.horizontalGradient(listOf(BrandCyan, BrandViolet)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            )
        }
    }
}

@Composable
private fun MotionTemplateCard(
    template: MotionTemplateDto,
    onAdd: () -> Unit
) {
    val primary = parseHexColor(template.defaultPrimaryHex, BrandViolet)
    val secondary = parseHexColor(template.defaultSecondaryHex, BrandCyan)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = SurfaceCard,
        border = BorderStroke(1.dp, BorderSubtle)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Brush.linearGradient(listOf(primary, secondary))),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = template.name,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                    if (template.isPro) {
                        ProBadge()
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "المدة: ${template.durationMs / 1000.0} ثانية",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = BrandCyan.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, BrandCyan.copy(alpha = 0.6f)),
                modifier = Modifier.clickable(onClick = onAdd)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "إضافة",
                        tint = BrandCyan,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "إضافة",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextPrimary
                    )
                }
            }
        }
    }
}
