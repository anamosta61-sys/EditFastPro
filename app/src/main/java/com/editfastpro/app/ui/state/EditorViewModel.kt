package com.editfastpro.app.ui.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.editfastpro.app.data.api.AppContainer
import com.editfastpro.app.data.api.ServerConfig
import com.editfastpro.app.data.model.CaptionSegmentDto
import com.editfastpro.app.data.model.CaptionStyleDto
import com.editfastpro.app.data.model.ExportJobResponse
import com.editfastpro.app.data.model.ExportRequest
import com.editfastpro.app.data.model.MotionLayerDto
import com.editfastpro.app.data.model.MotionTemplateDto
import com.editfastpro.app.data.model.ProjectDto
import com.editfastpro.app.data.repository.ProjectRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.UUID

data class EditorUiState(
    val projects: List<ProjectDto> = emptyList(),
    val activeProject: ProjectDto? = null,
    val isLoadingProjects: Boolean = false,
    val isUploading: Boolean = false,

    // Timeline / Editing
    val currentTimeMs: Long = 0L,
    val trimStartMs: Long = 0L,
    val trimEndMs: Long = 42_500L,
    val playbackSpeed: Float = 1.0f,
    val aspectRatio: String = "9:16",
    val volume: Float = 1.0f,
    val bgMusicVolume: Float = 0.2f,
    val autoEnhanceAudio: Boolean = true,
    val isPlaying: Boolean = false,
    val isSavingTimeline: Boolean = false,

    // Captions
    val captions: List<CaptionSegmentDto> = emptyList(),
    val captionStyle: CaptionStyleDto = CaptionStyleDto(),
    val selectedDialect: String = "auto",
    val enableDiacritics: Boolean = false,
    val highlightKeywords: Boolean = true,
    val isGeneratingCaptions: Boolean = false,
    val isSavingCaptions: Boolean = false,

    // Motion
    val motionTemplates: List<MotionTemplateDto> = emptyList(),
    val selectedMotionCategory: String = "all",
    val motionLayers: List<MotionLayerDto> = emptyList(),

    // Preview toggles
    val showCaptionsInPreview: Boolean = true,
    val showMotionInPreview: Boolean = true,

    // Export
    val exportResolution: String = "1080p",
    val exportFps: Int = 30,
    val exportCodec: String = "h264",
    val exportBurnCaptions: Boolean = true,
    val exportIncludeMotion: Boolean = true,
    val exportIncludeWatermark: Boolean = false,
    val exportAudioPreset: String = "voice_boost",
    val exportJob: ExportJobResponse? = null,
    val isExporting: Boolean = false,

    // Server Settings
    val serverConfig: ServerConfig = AppContainer.serverConfig.value,
    val isCheckingConnection: Boolean = false,
    val connectionStatus: String? = null,
    val connectionSuccess: Boolean? = null,

    // Feedback
    val statusMessage: String? = null
)

class EditorViewModel(
    private val repository: ProjectRepository = AppContainer.projectRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(EditorUiState())
    val uiState: StateFlow<EditorUiState> = _uiState.asStateFlow()

    private var playbackJob: Job? = null
    private var exportPollingJob: Job? = null

    init {
        loadInitialData()
    }

    private fun loadInitialData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingProjects = true) }
            repository.loadProjects().onSuccess { list ->
                val first = list.firstOrNull()
                _uiState.update {
                    it.copy(
                        projects = list,
                        activeProject = first,
                        trimEndMs = first?.durationMs ?: 42_500L,
                        aspectRatio = first?.aspectRatio ?: "9:16",
                        isLoadingProjects = false
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isLoadingProjects = false,
                        statusMessage = err.message ?: "تعذر تحميل المشاريع"
                    )
                }
            }

            repository.loadMotionTemplates("all").onSuccess { templates ->
                _uiState.update { it.copy(motionTemplates = templates) }
            }
        }
    }

    fun clearMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }

    fun showMessage(msg: String) {
        _uiState.update { it.copy(statusMessage = msg) }
    }

    fun saveServerConfig(
        baseUrl: String,
        wsBaseUrl: String,
        authToken: String,
        useMockMode: Boolean
    ) {
        val validated = ServerConfig.validateAndBuild(
            rawBaseUrl = baseUrl,
            rawWsBaseUrl = wsBaseUrl,
            rawAuthToken = authToken,
            useMockMode = useMockMode
        )
        validated.onSuccess { updated ->
            AppContainer.updateServerConfig(updated)
            _uiState.update {
                it.copy(
                    serverConfig = AppContainer.serverConfig.value,
                    connectionStatus = null,
                    connectionSuccess = null,
                    statusMessage = if (useMockMode) {
                        "تم التبديل إلى الوضع التجريبي (Mock)"
                    } else {
                        "تم حفظ عنوان السيرفر: ${AppContainer.serverConfig.value.normalizedBaseUrl}"
                    }
                )
            }
            loadInitialData()
        }.onFailure { err ->
            _uiState.update {
                it.copy(
                    connectionStatus = err.message ?: "صيغة الرابط غير صحيحة",
                    connectionSuccess = false,
                    statusMessage = err.message ?: "صيغة الرابط غير صحيحة"
                )
            }
        }
    }

    fun testServerConnection(
        baseUrl: String,
        wsBaseUrl: String,
        authToken: String,
        useMockMode: Boolean
    ) {
        val validated = ServerConfig.validateAndBuild(
            rawBaseUrl = baseUrl,
            rawWsBaseUrl = wsBaseUrl,
            rawAuthToken = authToken,
            useMockMode = useMockMode
        )
        val updated = validated.getOrElse { err ->
            _uiState.update {
                it.copy(
                    isCheckingConnection = false,
                    connectionStatus = err.message ?: "صيغة الرابط غير صحيحة",
                    connectionSuccess = false
                )
            }
            return
        }
        AppContainer.updateServerConfig(updated)
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    serverConfig = AppContainer.serverConfig.value,
                    isCheckingConnection = true,
                    connectionStatus = null,
                    connectionSuccess = null
                )
            }
            repository.checkConnection()
                .onSuccess { msg ->
                    _uiState.update {
                        it.copy(
                            isCheckingConnection = false,
                            connectionStatus = msg,
                            connectionSuccess = true
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isCheckingConnection = false,
                            connectionStatus = err.message ?: "فشل الاتصال بالسيرفر",
                            connectionSuccess = false
                        )
                    }
                }
        }
    }

    fun selectProject(project: ProjectDto) {
        stopPlayback()
        _uiState.update {
            it.copy(
                activeProject = project,
                currentTimeMs = 0L,
                trimStartMs = 0L,
                trimEndMs = project.durationMs,
                aspectRatio = project.aspectRatio,
                exportJob = null,
                isExporting = false
            )
        }
    }

    fun createAndUploadProject(
        localUri: String,
        title: String,
        aspectRatio: String,
        onReady: () -> Unit
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isUploading = true) }
            repository.uploadVideo(localUri, title, aspectRatio)
                .onSuccess { created ->
                    _uiState.update { state ->
                        state.copy(
                            isUploading = false,
                            projects = listOf(created) + state.projects,
                            activeProject = created,
                            currentTimeMs = 0L,
                            trimStartMs = 0L,
                            trimEndMs = created.durationMs,
                            aspectRatio = created.aspectRatio,
                            captions = emptyList(),
                            motionLayers = emptyList(),
                            exportJob = null,
                            statusMessage = "تم رفع الفيديو وإنشاء المشروع بنجاح"
                        )
                    }
                    onReady()
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isUploading = false,
                            statusMessage = err.message ?: "فشل رفع الفيديو"
                        )
                    }
                }
        }
    }

    // ---- Timeline Controls ----

    fun seekTo(timeMs: Long) {
        val max = (_uiState.value.activeProject?.durationMs ?: 42_500L).coerceAtLeast(1000L)
        _uiState.update { it.copy(currentTimeMs = timeMs.coerceIn(0L, max)) }
    }

    fun onPlayerPositionChanged(positionMs: Long) {
        _uiState.update { state ->
            val max = state.activeProject?.durationMs?.takeIf { it > 0L } ?: positionMs.coerceAtLeast(1000L)
            state.copy(currentTimeMs = positionMs.coerceIn(0L, max))
        }
    }

    fun onPlayerDurationReady(durationMs: Long) {
        if (durationMs <= 0L) return
        _uiState.update { state ->
            val proj = state.activeProject
            val updatedProj = proj?.copy(durationMs = durationMs)
            val newTrimEnd = if (state.trimEndMs <= 0L || state.trimEndMs > durationMs || state.trimEndMs == (proj?.durationMs ?: 0L)) {
                durationMs
            } else {
                state.trimEndMs
            }
            state.copy(
                activeProject = updatedProj,
                trimEndMs = newTrimEnd
            )
        }
    }

    fun onPlayerPlayingChanged(playing: Boolean) {
        if (_uiState.value.isPlaying != playing) {
            _uiState.update { it.copy(isPlaying = playing) }
        }
    }

    fun updateTrimRange(startMs: Long, endMs: Long) {
        val duration = (_uiState.value.activeProject?.durationMs ?: 42_500L).coerceAtLeast(1000L)
        val safeStart = startMs.coerceIn(0L, (duration - 1000L).coerceAtLeast(0L))
        val safeEnd = endMs.coerceIn((safeStart + 1000L).coerceAtMost(duration), duration)
        _uiState.update { it.copy(trimStartMs = safeStart, trimEndMs = safeEnd) }
    }

    fun setPlaybackSpeed(speed: Float) {
        _uiState.update { it.copy(playbackSpeed = speed) }
    }

    fun setAspectRatio(ratio: String) {
        _uiState.update { it.copy(aspectRatio = ratio) }
    }

    fun setVolume(volume: Float) {
        _uiState.update { it.copy(volume = volume.coerceIn(0f, 1.5f)) }
    }

    fun setBgMusicVolume(volume: Float) {
        _uiState.update { it.copy(bgMusicVolume = volume.coerceIn(0f, 1f)) }
    }

    fun toggleAutoEnhanceAudio() {
        _uiState.update { it.copy(autoEnhanceAudio = !it.autoEnhanceAudio) }
    }

    fun togglePlayback() {
        val hasRealVideo = !_uiState.value.activeProject?.videoUrl.isNullOrBlank()
        if (hasRealVideo) {
            playbackJob?.cancel()
            playbackJob = null
            _uiState.update { it.copy(isPlaying = !it.isPlaying) }
        } else {
            if (_uiState.value.isPlaying) {
                stopPlayback()
            } else {
                startPlayback()
            }
        }
    }

    private fun startPlayback() {
        playbackJob?.cancel()
        _uiState.update { it.copy(isPlaying = true) }
        playbackJob = viewModelScope.launch {
            while (isActive) {
                delay(100L)
                _uiState.update { state ->
                    val end = state.trimEndMs.coerceAtLeast(1000L)
                    val step = (100L * state.playbackSpeed).toLong().coerceAtLeast(50L)
                    val next = state.currentTimeMs + step
                    if (next >= end) {
                        state.copy(currentTimeMs = state.trimStartMs)
                    } else {
                        state.copy(currentTimeMs = next)
                    }
                }
            }
        }
    }

    fun stopPlayback() {
        playbackJob?.cancel()
        playbackJob = null
        _uiState.update { it.copy(isPlaying = false) }
    }

    fun saveTimelineToServer() {
        val state = _uiState.value
        val projectId = state.activeProject?.projectId ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isSavingTimeline = true) }
            repository.saveTimeline(
                projectId = projectId,
                trimStartMs = state.trimStartMs,
                trimEndMs = state.trimEndMs,
                playbackSpeed = state.playbackSpeed,
                aspectRatio = state.aspectRatio,
                volume = state.volume,
                autoEnhanceAudio = state.autoEnhanceAudio,
                bgMusicVolume = state.bgMusicVolume,
                motionLayers = state.motionLayers
            ).onSuccess {
                _uiState.update {
                    it.copy(
                        isSavingTimeline = false,
                        statusMessage = "تم حفظ إعدادات المونتاج والموشن على السيرفر"
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isSavingTimeline = false,
                        statusMessage = err.message ?: "تعذر حفظ المونتاج"
                    )
                }
            }
        }
    }

    // ---- Arabic Captions Controls ----

    fun setDialect(dialect: String) {
        _uiState.update { it.copy(selectedDialect = dialect) }
    }

    fun toggleDiacritics() {
        _uiState.update { it.copy(enableDiacritics = !it.enableDiacritics) }
    }

    fun toggleHighlightKeywords() {
        _uiState.update { it.copy(highlightKeywords = !it.highlightKeywords) }
    }

    fun updateCaptionStyle(transform: (CaptionStyleDto) -> CaptionStyleDto) {
        _uiState.update { it.copy(captionStyle = transform(it.captionStyle)) }
    }

    fun generateArabicCaptions() {
        val state = _uiState.value
        val projectId = state.activeProject?.projectId ?: "proj_demo"
        viewModelScope.launch {
            _uiState.update { it.copy(isGeneratingCaptions = true) }
            repository.generateCaptions(
                projectId = projectId,
                dialect = state.selectedDialect,
                maxWordsPerLine = 4,
                enableDiacritics = state.enableDiacritics,
                highlightKeywords = state.highlightKeywords
            ).onSuccess { segments ->
                _uiState.update {
                    it.copy(
                        captions = segments,
                        isGeneratingCaptions = false,
                        statusMessage = "تم توليد ${segments.size} مقاطع كابشن عربي"
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isGeneratingCaptions = false,
                        statusMessage = err.message ?: "فشل توليد الكابشن"
                    )
                }
            }
        }
    }

    fun updateCaptionText(segmentId: String, newText: String) {
        _uiState.update { state ->
            state.copy(
                captions = state.captions.map { seg ->
                    if (seg.id == segmentId) seg.copy(text = newText) else seg
                }
            )
        }
    }

    fun removeCaption(segmentId: String) {
        _uiState.update { state ->
            state.copy(captions = state.captions.filterNot { it.id == segmentId })
        }
    }

    fun addManualCaption() {
        val state = _uiState.value
        val start = state.currentTimeMs
        val max = state.activeProject?.durationMs ?: 42_500L
        val end = (start + 3000L).coerceAtMost(max)
        val newSeg = CaptionSegmentDto(
            id = "cap_${UUID.randomUUID().toString().take(5)}",
            startMs = start,
            endMs = end,
            text = "نص عربي جديد",
            highlightedWords = listOf("جديد"),
            confidence = 1.0f
        )
        _uiState.update { it.copy(captions = (it.captions + newSeg).sortedBy { s -> s.startMs }) }
    }

    fun saveCaptionsToServer() {
        val state = _uiState.value
        val projectId = state.activeProject?.projectId ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isSavingCaptions = true) }
            repository.saveCaptions(projectId, state.captionStyle, state.captions)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isSavingCaptions = false,
                            statusMessage = "تم حفظ الكابشن العربي وإعدادات الخط"
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isSavingCaptions = false,
                            statusMessage = err.message ?: "فشل حفظ الكابشن"
                        )
                    }
                }
        }
    }

    // ---- Arabic Motion Controls ----

    fun selectMotionCategory(category: String) {
        _uiState.update { it.copy(selectedMotionCategory = category) }
        viewModelScope.launch {
            repository.loadMotionTemplates(category).onSuccess { templates ->
                _uiState.update { it.copy(motionTemplates = templates) }
            }
        }
    }

    fun addMotionLayer(template: MotionTemplateDto) {
        val state = _uiState.value
        val start = state.currentTimeMs
        val max = state.activeProject?.durationMs ?: 42_500L
        val end = (start + template.durationMs).coerceAtMost(max)
        val layer = MotionLayerDto(
            id = "layer_${UUID.randomUUID().toString().take(5)}",
            templateId = template.id,
            startMs = start,
            endMs = end,
            titleText = template.name,
            subtitleText = "تأثير عربي جاهز",
            primaryColorHex = template.defaultPrimaryHex,
            secondaryColorHex = template.defaultSecondaryHex,
            intensity = 0.85f,
            position = if (template.category == "lower_third") "bottom" else "center"
        )
        _uiState.update {
            it.copy(
                motionLayers = it.motionLayers + layer,
                statusMessage = "تمت إضافة «${template.name}» إلى التايم لاين"
            )
        }
    }

    fun updateMotionLayerTitle(layerId: String, title: String) {
        _uiState.update { state ->
            state.copy(
                motionLayers = state.motionLayers.map {
                    if (it.id == layerId) it.copy(titleText = title) else it
                }
            )
        }
    }

    fun removeMotionLayer(layerId: String) {
        _uiState.update { state ->
            state.copy(motionLayers = state.motionLayers.filterNot { it.id == layerId })
        }
    }

    // ---- Preview toggles ----

    fun togglePreviewCaptions() {
        _uiState.update { it.copy(showCaptionsInPreview = !it.showCaptionsInPreview) }
    }

    fun togglePreviewMotion() {
        _uiState.update { it.copy(showMotionInPreview = !it.showMotionInPreview) }
    }

    // ---- Export Controls ----

    fun setExportResolution(res: String) {
        _uiState.update { it.copy(exportResolution = res) }
    }

    fun setExportFps(fps: Int) {
        _uiState.update { it.copy(exportFps = fps) }
    }

    fun setExportCodec(codec: String) {
        _uiState.update { it.copy(exportCodec = codec) }
    }

    fun setExportAudioPreset(preset: String) {
        _uiState.update { it.copy(exportAudioPreset = preset) }
    }

    fun toggleExportBurnCaptions() {
        _uiState.update { it.copy(exportBurnCaptions = !it.exportBurnCaptions) }
    }

    fun toggleExportIncludeMotion() {
        _uiState.update { it.copy(exportIncludeMotion = !it.exportIncludeMotion) }
    }

    fun toggleExportWatermark() {
        _uiState.update { it.copy(exportIncludeWatermark = !it.exportIncludeWatermark) }
    }

    fun startExportJob() {
        val state = _uiState.value
        val projectId = state.activeProject?.projectId ?: "proj_demo"
        exportPollingJob?.cancel()

        viewModelScope.launch {
            _uiState.update { it.copy(isExporting = true, exportJob = null) }
            val bitrate = when (state.exportResolution) {
                "4k" -> 28
                "1080p" -> 12
                else -> 6
            }
            val request = ExportRequest(
                resolution = state.exportResolution,
                fps = state.exportFps,
                codec = state.exportCodec,
                bitrateMbps = bitrate,
                burnCaptions = state.exportBurnCaptions,
                includeMotion = state.exportIncludeMotion,
                includeWatermark = state.exportIncludeWatermark,
                audioPreset = state.exportAudioPreset
            )

            repository.startExport(projectId, request)
                .onSuccess { initialJob ->
                    _uiState.update { it.copy(exportJob = initialJob) }
                    pollExportLoop(initialJob.jobId)
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isExporting = false,
                            statusMessage = err.message ?: "تعذر بدء التصدير"
                        )
                    }
                }
        }
    }

    private fun pollExportLoop(jobId: String) {
        exportPollingJob = viewModelScope.launch {
            repository.observeExportStatus(jobId).collect { result ->
                result.onSuccess { job ->
                    _uiState.update {
                        it.copy(
                            exportJob = job,
                            isExporting = job.status != "completed" && job.status != "failed"
                        )
                    }
                    if (job.status == "completed" || job.status == "failed") {
                        _uiState.update {
                            it.copy(
                                statusMessage = if (job.status == "completed") {
                                    "اكتمل تصدير الفيديو وهو جاهز للتحميل"
                                } else {
                                    "فشل التصدير، حاول مجدداً"
                                }
                            )
                        }
                    }
                }.onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isExporting = false,
                            statusMessage = err.message ?: "انقطع الاتصال أثناء متابعة التصدير"
                        )
                    }
                }
            }
        }
    }

    fun resetExport() {
        exportPollingJob?.cancel()
        _uiState.update { it.copy(exportJob = null, isExporting = false) }
    }

    override fun onCleared() {
        super.onCleared()
        stopPlayback()
        exportPollingJob?.cancel()
    }
}
