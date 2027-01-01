package com.editfastpro.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.NetworkCheck
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import com.editfastpro.app.data.api.ServerConfig
import com.editfastpro.app.ui.components.EditFastTopBar
import com.editfastpro.app.ui.components.GradientPrimaryButton
import com.editfastpro.app.ui.components.SectionCard
import com.editfastpro.app.ui.state.EditorUiState
import com.editfastpro.app.ui.theme.BgObsidian
import com.editfastpro.app.ui.theme.BorderSubtle
import com.editfastpro.app.ui.theme.BrandCyan
import com.editfastpro.app.ui.theme.BrandPink
import com.editfastpro.app.ui.theme.BrandViolet
import com.editfastpro.app.ui.theme.StatusError
import com.editfastpro.app.ui.theme.StatusSuccess
import com.editfastpro.app.ui.theme.SurfaceCard
import com.editfastpro.app.ui.theme.TextMuted
import com.editfastpro.app.ui.theme.TextPrimary
import com.editfastpro.app.ui.theme.TextSecondary

@Composable
fun SettingsScreen(
    uiState: EditorUiState,
    onBack: () -> Unit,
    onSaveConfig: (baseUrl: String, wsBaseUrl: String, authToken: String, useMockMode: Boolean) -> Unit,
    onTestConnection: (baseUrl: String, wsBaseUrl: String, authToken: String, useMockMode: Boolean) -> Unit
) {
    val initial = uiState.serverConfig
    var baseUrl by remember(initial.baseUrl) { mutableStateOf(initial.baseUrl) }
    var wsBaseUrl by remember(initial.wsBaseUrl) { mutableStateOf(initial.wsBaseUrl) }
    var authToken by remember(initial.authToken) { mutableStateOf(initial.authToken) }
    var useMockMode by remember(initial.useMockMode) { mutableStateOf(initial.useMockMode) }

    val previewConfig = ServerConfig(
        baseUrl = baseUrl,
        wsBaseUrl = wsBaseUrl,
        authToken = authToken,
        useMockMode = useMockMode
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgObsidian)
    ) {
        EditFastTopBar(
            title = "إعدادات السيرفر والربط",
            subtitle = "تحديد عنوان Base URL وWebSocket للـ API الفعلي",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                SectionCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.CloudDone,
                            contentDescription = null,
                            tint = if (useMockMode) BrandPink else StatusSuccess,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (useMockMode) "الوضع التجريبي (Mock) مفعّل" else "الربط الفعلي بالسيرفر (Live API)",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (useMockMode) {
                            "التطبيق يعرض بيانات تجريبية محلية فقط. أوقف الوضع التجريبي للاتصال بسيرفرك الفعلي."
                        } else {
                            "جميع طلبات رفع الفيديو، الكابشن العربي، الموشن، والتصدير تُرسل مباشرةً إلى عنوان السيرفر أدناه."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }

            item {
                SectionCard {
                    Text(
                        text = "عنوان السيرفر (Base URL)",
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = baseUrl,
                        onValueChange = { baseUrl = it },
                        singleLine = true,
                        placeholder = { Text("http://10.68.240.136:3000") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BrandCyan,
                            unfocusedBorderColor = BorderSubtle,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "عنوان WebSocket (اختياري)",
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "يُشتق تلقائياً إذا تُرك فارغاً: ${previewConfig.resolveExportWsUrl("{job_id}")}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = wsBaseUrl,
                        onValueChange = { wsBaseUrl = it },
                        singleLine = true,
                        placeholder = { Text("ws://10.68.240.136:3000") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BrandViolet,
                            unfocusedBorderColor = BorderSubtle,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "رمز التوثيق Bearer Token (اختياري)",
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = authToken,
                        onValueChange = { authToken = it },
                        singleLine = true,
                        placeholder = { Text("eyJhbGciOiJIUzI1NiIs...") },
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

            item {
                SectionCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "الوضع التجريبي بدون سيرفر (Mock)",
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary
                            )
                            Text(
                                text = "يُستخدم فقط للتجربة بدون اتصال إنترنت أو قبل تشغيل السيرفر",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                        }
                        Switch(
                            checked = useMockMode,
                            onCheckedChange = { useMockMode = it },
                            colors = SwitchDefaults.colors(checkedTrackColor = BrandPink)
                        )
                    }
                }
            }

            if (uiState.connectionStatus != null) {
                item {
                    val ok = uiState.connectionSuccess == true
                    val color = if (ok) StatusSuccess else StatusError
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = color.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, color.copy(alpha = 0.55f))
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (ok) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline,
                                contentDescription = null,
                                tint = color,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = uiState.connectionStatus,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary
                            )
                        }
                    }
                }
            }

            item {
                OutlinedButton(
                    onClick = {
                        try {
                            val cleanBase = ServerConfig.sanitizeHttpUrl(baseUrl)
                            val cleanWs = ServerConfig.sanitizeWsUrl(wsBaseUrl)
                            baseUrl = cleanBase
                            wsBaseUrl = cleanWs
                            onTestConnection(cleanBase, cleanWs, authToken.trim(), useMockMode)
                        } catch (_: Exception) {
                            onTestConnection(baseUrl.trim(), wsBaseUrl.trim(), authToken.trim(), useMockMode)
                        }
                    },
                    enabled = !uiState.isCheckingConnection,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, BrandCyan)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NetworkCheck,
                        contentDescription = null,
                        tint = BrandCyan,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (uiState.isCheckingConnection) "جارٍ فحص الاتصال..." else "اختبار الاتصال بالسيرفر",
                        color = TextPrimary
                    )
                }
            }
        }

        Surface(
            color = SurfaceCard,
            border = BorderStroke(1.dp, BorderSubtle)
        ) {
            GradientPrimaryButton(
                text = "حفظ الإعدادات وتطبيقها",
                icon = Icons.Rounded.Save,
                onClick = {
                    try {
                        val cleanBase = ServerConfig.sanitizeHttpUrl(baseUrl)
                        val cleanWs = ServerConfig.sanitizeWsUrl(wsBaseUrl)
                        baseUrl = cleanBase
                        wsBaseUrl = cleanWs
                        onSaveConfig(cleanBase, cleanWs, authToken.trim(), useMockMode)
                    } catch (_: Exception) {
                        onSaveConfig(baseUrl.trim(), wsBaseUrl.trim(), authToken.trim(), useMockMode)
                    }
                },
                brush = Brush.horizontalGradient(listOf(BrandCyan, BrandViolet)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            )
        }
    }
}
