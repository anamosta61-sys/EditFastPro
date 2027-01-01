package com.editfastpro.app.data.api

import com.editfastpro.app.data.model.ExportJobResponse
import com.editfastpro.app.data.model.ExportRequest
import com.editfastpro.app.data.model.GenerateCaptionsRequest
import com.editfastpro.app.data.model.GenerateCaptionsResponse
import com.editfastpro.app.data.model.MotionTemplatesResponse
import com.editfastpro.app.data.model.ProjectDto
import com.editfastpro.app.data.model.ProjectsListResponse
import com.editfastpro.app.data.model.SaveCaptionsRequest
import com.editfastpro.app.data.model.SaveCaptionsResponse
import com.editfastpro.app.data.model.SaveTimelineRequest
import com.editfastpro.app.data.model.SaveTimelineResponse

/**
 * قالب جاهز لربط الـ Backend الحقيقي (Retrofit / OkHttp / Ktor).
 * راجع ملف API_CONTRACT.md لمطابقة المسارات وحقول JSON.
 *
 * مثال الربط باستخدام Retrofit:
 * 1) أضف dependencies الخاصة بـ Retrofit و OkHttp في app/build.gradle.kts
 * 2) استبدل كل دالة TODO أدناه بالاستدعاء الفعلي للـ endpoint
 * 3) غيّر USE_FAKE_API إلى false في app/build.gradle.kts أو داخل AppContainer.kt
 */
class RemoteEditFastProApiService(
    private val baseUrl: String,
    private val authTokenProvider: () -> String? = { null }
) : EditFastProApiService {

    override suspend fun uploadVideo(
        localUri: String,
        title: String,
        aspectRatio: String
    ): Result<ProjectDto> = notImplemented("POST $baseUrl/projects/upload")

    override suspend fun getProjects(
        limit: Int,
        offset: Int
    ): Result<ProjectsListResponse> = notImplemented("GET $baseUrl/projects?limit=$limit&offset=$offset")

    override suspend fun generateArabicCaptions(
        projectId: String,
        request: GenerateCaptionsRequest
    ): Result<GenerateCaptionsResponse> = notImplemented("POST $baseUrl/projects/$projectId/captions/generate")

    override suspend fun saveCaptions(
        projectId: String,
        request: SaveCaptionsRequest
    ): Result<SaveCaptionsResponse> = notImplemented("PUT $baseUrl/projects/$projectId/captions")

    override suspend fun getMotionTemplates(
        category: String
    ): Result<MotionTemplatesResponse> = notImplemented("GET $baseUrl/motion/templates?category=$category")

    override suspend fun saveTimeline(
        projectId: String,
        request: SaveTimelineRequest
    ): Result<SaveTimelineResponse> = notImplemented("PUT $baseUrl/projects/$projectId/timeline")

    override suspend fun startExport(
        projectId: String,
        request: ExportRequest
    ): Result<ExportJobResponse> = notImplemented("POST $baseUrl/projects/$projectId/export")

    override suspend fun getExportStatus(
        jobId: String
    ): Result<ExportJobResponse> = notImplemented("GET $baseUrl/exports/$jobId")

    private fun <T> notImplemented(endpoint: String): Result<T> = Result.failure(
        NotImplementedError(
            "Placeholder API not connected yet: $endpoint (token=${authTokenProvider() != null})"
        )
    )
}
