package com.editfastpro.app.data.repository

import com.editfastpro.app.data.api.EditFastProApiService
import com.editfastpro.app.data.model.CaptionSegmentDto
import com.editfastpro.app.data.model.CaptionStyleDto
import com.editfastpro.app.data.model.ExportJobResponse
import com.editfastpro.app.data.model.ExportRequest
import com.editfastpro.app.data.model.GenerateCaptionsRequest
import com.editfastpro.app.data.model.MotionLayerDto
import com.editfastpro.app.data.model.MotionTemplateDto
import com.editfastpro.app.data.model.ProjectDto
import com.editfastpro.app.data.model.SaveCaptionsRequest
import com.editfastpro.app.data.model.SaveTimelineRequest
import kotlinx.coroutines.flow.Flow

class ProjectRepository(
    private val apiProvider: () -> EditFastProApiService
) {
    private val api: EditFastProApiService
        get() = apiProvider()

    suspend fun checkConnection(): Result<String> =
        api.checkConnection()

    suspend fun loadProjects(): Result<List<ProjectDto>> =
        api.getProjects().map { it.items }

    suspend fun uploadVideo(
        localUri: String,
        title: String,
        aspectRatio: String
    ): Result<ProjectDto> = api.uploadVideo(localUri, title, aspectRatio)

    suspend fun generateCaptions(
        projectId: String,
        dialect: String,
        maxWordsPerLine: Int,
        enableDiacritics: Boolean,
        highlightKeywords: Boolean
    ): Result<List<CaptionSegmentDto>> = api.generateArabicCaptions(
        projectId = projectId,
        request = GenerateCaptionsRequest(
            language = "ar",
            dialect = dialect,
            maxWordsPerLine = maxWordsPerLine,
            enableDiacritics = enableDiacritics,
            highlightKeywords = highlightKeywords
        )
    ).map { it.segments }

    suspend fun saveCaptions(
        projectId: String,
        style: CaptionStyleDto,
        segments: List<CaptionSegmentDto>
    ): Result<Boolean> = api.saveCaptions(
        projectId = projectId,
        request = SaveCaptionsRequest(style = style, segments = segments)
    ).map { it.saved }

    suspend fun loadMotionTemplates(category: String = "all"): Result<List<MotionTemplateDto>> =
        api.getMotionTemplates(category).map { it.templates }

    suspend fun saveTimeline(
        projectId: String,
        trimStartMs: Long,
        trimEndMs: Long,
        playbackSpeed: Float,
        aspectRatio: String,
        volume: Float,
        autoEnhanceAudio: Boolean,
        bgMusicVolume: Float,
        motionLayers: List<MotionLayerDto>
    ): Result<String> = api.saveTimeline(
        projectId = projectId,
        request = SaveTimelineRequest(
            trimStartMs = trimStartMs,
            trimEndMs = trimEndMs,
            playbackSpeed = playbackSpeed,
            aspectRatio = aspectRatio,
            volume = volume,
            autoEnhanceAudio = autoEnhanceAudio,
            backgroundMusicVolume = bgMusicVolume,
            motionLayers = motionLayers
        )
    ).map { it.previewUrl }

    suspend fun startExport(
        projectId: String,
        request: ExportRequest
    ): Result<ExportJobResponse> = api.startExport(projectId, request)

    suspend fun pollExportStatus(jobId: String): Result<ExportJobResponse> =
        api.getExportStatus(jobId)

    fun observeExportStatus(jobId: String): Flow<Result<ExportJobResponse>> =
        api.observeExportStatus(jobId)
}
