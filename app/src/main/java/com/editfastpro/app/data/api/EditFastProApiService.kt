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
 * واجهة الـ API الموحدة بين تطبيق Android والسيرفر.
 * عند جاهزية السيرفر الحقيقي، نفّذ هذه الواجهة في [RemoteEditFastProApiService]
 * واستبدل النسخة الوهمية في [AppContainer].
 */
interface EditFastProApiService {

    /** POST /projects/upload (multipart/form-data) */
    suspend fun uploadVideo(
        localUri: String,
        title: String,
        aspectRatio: String
    ): Result<ProjectDto>

    /** GET /projects?limit=&offset= */
    suspend fun getProjects(
        limit: Int = 20,
        offset: Int = 0
    ): Result<ProjectsListResponse>

    /** POST /projects/{project_id}/captions/generate */
    suspend fun generateArabicCaptions(
        projectId: String,
        request: GenerateCaptionsRequest
    ): Result<GenerateCaptionsResponse>

    /** PUT /projects/{project_id}/captions */
    suspend fun saveCaptions(
        projectId: String,
        request: SaveCaptionsRequest
    ): Result<SaveCaptionsResponse>

    /** GET /motion/templates?category= */
    suspend fun getMotionTemplates(
        category: String = "all"
    ): Result<MotionTemplatesResponse>

    /** PUT /projects/{project_id}/timeline */
    suspend fun saveTimeline(
        projectId: String,
        request: SaveTimelineRequest
    ): Result<SaveTimelineResponse>

    /** POST /projects/{project_id}/export */
    suspend fun startExport(
        projectId: String,
        request: ExportRequest
    ): Result<ExportJobResponse>

    /** GET /exports/{job_id} */
    suspend fun getExportStatus(
        jobId: String
    ): Result<ExportJobResponse>
}
