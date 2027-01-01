package com.editfastpro.app.ui.navigation

import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Environment
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.editfastpro.app.ui.screens.CaptionsScreen
import com.editfastpro.app.ui.screens.EditorScreen
import com.editfastpro.app.ui.screens.ExportScreen
import com.editfastpro.app.ui.screens.HomeScreen
import com.editfastpro.app.ui.screens.MotionScreen
import com.editfastpro.app.ui.screens.PreviewScreen
import com.editfastpro.app.ui.screens.SettingsScreen
import com.editfastpro.app.ui.state.EditorViewModel
import com.editfastpro.app.ui.theme.BgObsidian

object Routes {
    const val HOME = "home"
    const val EDITOR = "editor"
    const val CAPTIONS = "captions"
    const val MOTION = "motion"
    const val PREVIEW = "preview"
    const val EXPORT = "export"
    const val SETTINGS = "settings"
}

@Composable
fun EditFastNavGraph(
    viewModel: EditorViewModel = viewModel()
) {
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(uiState.statusMessage) {
        val message = uiState.statusMessage
        if (!message.isNullOrBlank()) {
            snackbarHostState.showSnackbar(message)
            viewModel.clearMessage()
        }
    }

    Scaffold(
        containerColor = BgObsidian,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            NavHost(
                navController = navController,
                startDestination = Routes.HOME
            ) {
                composable(Routes.HOME) {
                    HomeScreen(
                        uiState = uiState,
                        onUploadVideo = { uri, title, ratio ->
                            viewModel.createAndUploadProject(uri, title, ratio) {
                                navController.navigate(Routes.EDITOR)
                            }
                        },
                        onOpenProject = { project ->
                            viewModel.selectProject(project)
                            navController.navigate(Routes.EDITOR)
                        },
                        onQuickNavigateCaptions = { navController.navigate(Routes.CAPTIONS) },
                        onQuickNavigateMotion = { navController.navigate(Routes.MOTION) },
                        onQuickNavigateExport = { navController.navigate(Routes.EXPORT) },
                        onOpenSettings = { navController.navigate(Routes.SETTINGS) }
                    )
                }

                composable(Routes.SETTINGS) {
                    SettingsScreen(
                        uiState = uiState,
                        onBack = { navController.popBackStack() },
                        onSaveConfig = { baseUrl, wsBaseUrl, authToken, useMock ->
                            viewModel.saveServerConfig(baseUrl, wsBaseUrl, authToken, useMock)
                        },
                        onTestConnection = { baseUrl, wsBaseUrl, authToken, useMock ->
                            viewModel.testServerConnection(baseUrl, wsBaseUrl, authToken, useMock)
                        }
                    )
                }

                composable(Routes.EDITOR) {
                    EditorScreen(
                        uiState = uiState,
                        onBack = {
                            viewModel.stopPlayback()
                            navController.popBackStack()
                        },
                        onTogglePlay = viewModel::togglePlayback,
                        onSeek = viewModel::seekTo,
                        onTrimChange = viewModel::updateTrimRange,
                        onSpeedChange = viewModel::setPlaybackSpeed,
                        onAspectRatioChange = viewModel::setAspectRatio,
                        onVolumeChange = viewModel::setVolume,
                        onBgMusicVolumeChange = viewModel::setBgMusicVolume,
                        onToggleAutoEnhance = viewModel::toggleAutoEnhanceAudio,
                        onSaveTimeline = viewModel::saveTimelineToServer,
                        onOpenCaptions = { navController.navigate(Routes.CAPTIONS) },
                        onOpenMotion = { navController.navigate(Routes.MOTION) },
                        onOpenPreview = { navController.navigate(Routes.PREVIEW) },
                        onOpenExport = { navController.navigate(Routes.EXPORT) },
                        onPlayerPositionChanged = viewModel::onPlayerPositionChanged,
                        onPlayerDurationReady = viewModel::onPlayerDurationReady,
                        onPlayerPlayingChanged = viewModel::onPlayerPlayingChanged
                    )
                }

                composable(Routes.CAPTIONS) {
                    CaptionsScreen(
                        uiState = uiState,
                        onBack = { navController.popBackStack() },
                        onDialectChange = viewModel::setDialect,
                        onToggleDiacritics = viewModel::toggleDiacritics,
                        onToggleHighlightKeywords = viewModel::toggleHighlightKeywords,
                        onGenerateCaptions = viewModel::generateArabicCaptions,
                        onUpdateStyle = viewModel::updateCaptionStyle,
                        onUpdateSegmentText = viewModel::updateCaptionText,
                        onRemoveSegment = viewModel::removeCaption,
                        onAddManualSegment = viewModel::addManualCaption,
                        onSaveCaptions = viewModel::saveCaptionsToServer
                    )
                }

                composable(Routes.MOTION) {
                    MotionScreen(
                        uiState = uiState,
                        onBack = { navController.popBackStack() },
                        onSelectCategory = viewModel::selectMotionCategory,
                        onAddTemplate = viewModel::addMotionLayer,
                        onUpdateLayerTitle = viewModel::updateMotionLayerTitle,
                        onRemoveLayer = viewModel::removeMotionLayer,
                        onSaveMotionLayers = viewModel::saveTimelineToServer
                    )
                }

                composable(Routes.PREVIEW) {
                    PreviewScreen(
                        uiState = uiState,
                        onBack = { navController.popBackStack() },
                        onTogglePlay = viewModel::togglePlayback,
                        onSeek = viewModel::seekTo,
                        onToggleCaptions = viewModel::togglePreviewCaptions,
                        onToggleMotion = viewModel::togglePreviewMotion,
                        onProceedExport = {
                            viewModel.stopPlayback()
                            navController.navigate(Routes.EXPORT)
                        },
                        onPlayerPositionChanged = viewModel::onPlayerPositionChanged,
                        onPlayerDurationReady = viewModel::onPlayerDurationReady,
                        onPlayerPlayingChanged = viewModel::onPlayerPlayingChanged
                    )
                }

                composable(Routes.EXPORT) {
                    ExportScreen(
                        uiState = uiState,
                        onBack = { navController.popBackStack() },
                        onResolutionChange = viewModel::setExportResolution,
                        onFpsChange = viewModel::setExportFps,
                        onCodecChange = viewModel::setExportCodec,
                        onAudioPresetChange = viewModel::setExportAudioPreset,
                        onToggleBurnCaptions = viewModel::toggleExportBurnCaptions,
                        onToggleIncludeMotion = viewModel::toggleExportIncludeMotion,
                        onToggleWatermark = viewModel::toggleExportWatermark,
                        onStartExport = viewModel::startExportJob,
                        onResetExport = viewModel::resetExport,
                        onDownloadClicked = { url ->
                            if (url.isNotBlank()) {
                                val enqueued = runCatching {
                                    val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
                                    val fileName = "EditFastPro_${System.currentTimeMillis()}.mp4"
                                    val request = DownloadManager.Request(Uri.parse(url))
                                        .setTitle(fileName)
                                        .setDescription("تحميل الفيديو من EditFastPro")
                                        .setNotificationVisibility(
                                            DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED
                                        )
                                        .setDestinationInExternalPublicDir(
                                            Environment.DIRECTORY_DOWNLOADS,
                                            fileName
                                        )
                                    val token = uiState.serverConfig.authToken.trim()
                                    if (token.isNotBlank()) {
                                        request.addRequestHeader("Authorization", "Bearer $token")
                                    }
                                    dm.enqueue(request)
                                }.isSuccess

                                if (enqueued) {
                                    viewModel.showMessage("بدأ تحميل الفيديو إلى مجلد التنزيلات (Downloads)")
                                } else {
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                    }.onFailure {
                                        viewModel.showMessage("تعذر فتح رابط التحميل: $url")
                                    }
                                }
                            } else {
                                viewModel.showMessage("لا يوجد رابط تحميل متاح من السيرفر بعد")
                            }
                        },
                        onShareClicked = { url ->
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, "فيديو EditFastPro جاهز: $url")
                            }
                            runCatching {
                                context.startActivity(Intent.createChooser(shareIntent, "مشاركة الفيديو"))
                            }
                        }
                    )
                }
            }
        }
    }
}
