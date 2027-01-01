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
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.editfastpro.app.data.model.CaptionStyleDto
import com.editfastpro.app.ui.components.EditFastTopBar
import com.editfastpro.app.ui.components.GradientPrimaryButton
import com.editfastpro.app.ui.components.SectionCard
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
import com.editfastpro.app.ui.theme.TextMuted
import com.editfastpro.app.ui.theme.TextPrimary
import com.editfastpro.app.ui.theme.TextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CaptionsScreen(
    uiState: EditorUiState,
    onBack: () -> Unit,
    onDialectChange: (String) -> Unit,
    onToggleDiacritics: () -> Unit,
    onToggleHighlightKeywords: () -> Unit,
    onGenerateCaptions: () -> Unit,
    onUpdateStyle: ((CaptionStyleDto) -> CaptionStyleDto) -> Unit,
    onUpdateSegmentText: (String, String) -> Unit,
    onRemoveSegment: (String) -> Unit,
    onAddManualSegment: () -> Unit,
    onSaveCaptions: () -> Unit
) {
    val style = uiState.captionStyle
    val highlightColor = parseHexColor(style.highlightColorHex, BrandPink)
    val textColor = parseHexColor(style.textColorHex, Color.White)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgObsidian)
    ) {
        EditFastTopBar(
            title = "الكابشن العربي",
            subtitle = "توليد تلقائي وتخصيص كامل للخط والحركة",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Live Caption Preview Box
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF1A1633), Color(0xFF0E2030))
                            )
                        )
                        .padding(16.dp),
                    contentAlignment = when (style.position) {
                        "top" -> Alignment.TopCenter
                        "center" -> Alignment.Center
                        else -> Alignment.BottomCenter
                    }
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color.Black.copy(alpha = 0.65f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "اصنع فيديوهات ",
                                fontSize = (style.fontSizeSp * 0.68f).sp,
                                fontWeight = FontWeight.Bold,
                                color = textColor,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "احترافية",
                                fontSize = (style.fontSizeSp * 0.68f).sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = highlightColor
                            )
                        }
                    }
                }
            }

            // AI Auto-Caption Generator Card
            item {
                SectionCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = BrandPink,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "توليد الكابشن التلقائي (API)",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "اللهجة العربية",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val dialects = listOf(
                            "auto" to "تلقائي",
                            "egyptian" to "مصري",
                            "gulf" to "خليجي",
                            "levantine" to "شامي",
                            "msa" to "فصحى"
                        )
                        dialects.forEach { (code, label) ->
                            SelectablePill(
                                label = label,
                                selected = uiState.selectedDialect == code,
                                onClick = { onDialectChange(code) },
                                accentColor = BrandPink
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "تمييز الكلمات المفتاحية بلون مختلف",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary
                        )
                        Switch(
                            checked = uiState.highlightKeywords,
                            onCheckedChange = { onToggleHighlightKeywords() },
                            colors = SwitchDefaults.colors(checkedTrackColor = BrandPink)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "إضافة التشكيل التلقائي",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary
                        )
                        Switch(
                            checked = uiState.enableDiacritics,
                            onCheckedChange = { onToggleDiacritics() },
                            colors = SwitchDefaults.colors(checkedTrackColor = BrandViolet)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    GradientPrimaryButton(
                        text = "توليد الكابشن العربي الآن",
                        icon = Icons.Rounded.AutoAwesome,
                        isLoading = uiState.isGeneratingCaptions,
                        onClick = onGenerateCaptions,
                        brush = Brush.horizontalGradient(listOf(BrandPink, BrandViolet)),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Style Customization Card
            item {
                SectionCard {
                    Text(
                        text = "تنسيق وحركة الكابشن",
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Text("الخط العربي", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Cairo", "Tajawal", "Alexandria", "IBM Plex Sans Arabic").forEach { font ->
                            SelectablePill(
                                label = font,
                                selected = style.fontFamily == font,
                                onClick = { onUpdateStyle { it.copy(fontFamily = font) } },
                                accentColor = BrandViolet
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "حجم الخط: ${style.fontSizeSp} sp",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Slider(
                        value = style.fontSizeSp.toFloat(),
                        onValueChange = { value ->
                            onUpdateStyle { it.copy(fontSizeSp = value.toInt()) }
                        },
                        valueRange = 18f..42f,
                        colors = SliderDefaults.colors(
                            thumbColor = BrandCyan,
                            activeTrackColor = BrandViolet
                        )
                    )

                    Text("الموضع", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("top" to "أعلى", "center" to "منتصف", "bottom" to "أسفل").forEach { (key, label) ->
                            SelectablePill(
                                label = label,
                                selected = style.position == key,
                                onClick = { onUpdateStyle { it.copy(position = key) } },
                                accentColor = BrandCyan
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text("حركة الظهور", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            "word_pop" to "قفزة الكلمات",
                            "karaoke_glow" to "توهج كاريوكي",
                            "typewriter" to "آلة كاتبة",
                            "slide_up" to "انزلاق للأعلى",
                            "fade" to "تلاشي"
                        ).forEach { (key, label) ->
                            SelectablePill(
                                label = label,
                                selected = style.animation == key,
                                onClick = { onUpdateStyle { it.copy(animation = key) } },
                                accentColor = BrandPink
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text("لون تمييز الكلمات", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        listOf("#FF4D8D", "#00E5FF", "#F59E0B", "#22C55E", "#7C5CFF").forEach { hex ->
                            val c = parseHexColor(hex)
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(c)
                                    .clickable {
                                        onUpdateStyle { it.copy(highlightColorHex = hex) }
                                    }
                                    .padding(2.dp)
                            )
                        }
                    }
                }
            }

            // Segments Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "مقاطع الكابشن (${uiState.captions.size})",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = SurfaceCard,
                        border = BorderStroke(1.dp, BorderSubtle),
                        modifier = Modifier.clickable(onClick = onAddManualSegment)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "إضافة مقطع",
                                tint = BrandCyan,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "إضافة نص",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextPrimary
                            )
                        }
                    }
                }
            }

            if (uiState.captions.isEmpty()) {
                item {
                    SectionCard {
                        Text(
                            text = "لا توجد مقاطع كابشن بعد. اضغط «توليد الكابشن العربي الآن» لاستدعاء API التفريغ التلقائي أو أضف نصاً يدوياً.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextMuted,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp)
                        )
                    }
                }
            } else {
                items(uiState.captions, key = { it.id }) { segment ->
                    SectionCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = BrandPink.copy(alpha = 0.16f)
                            ) {
                                Text(
                                    text = "${formatTimeMs(segment.startMs)} - ${formatTimeMs(segment.endMs)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BrandPink,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            IconButton(onClick = { onRemoveSegment(segment.id) }) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "حذف",
                                    tint = TextMuted
                                )
                            }
                        }
                        OutlinedTextField(
                            value = segment.text,
                            onValueChange = { onUpdateSegmentText(segment.id, it) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = BrandPink,
                                unfocusedBorderColor = BorderSubtle,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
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
                text = "حفظ الكابشن على السيرفر",
                icon = Icons.Rounded.Save,
                isLoading = uiState.isSavingCaptions,
                onClick = onSaveCaptions,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            )
        }
    }
}
