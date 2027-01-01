package com.editfastpro.app.data.api

import com.editfastpro.app.data.model.CaptionSegmentDto
import com.editfastpro.app.data.model.ExportJobResponse
import com.editfastpro.app.data.model.ExportRequest
import com.editfastpro.app.data.model.GenerateCaptionsRequest
import com.editfastpro.app.data.model.GenerateCaptionsResponse
import com.editfastpro.app.data.model.MotionTemplateDto
import com.editfastpro.app.data.model.MotionTemplatesResponse
import com.editfastpro.app.data.model.ProjectDto
import com.editfastpro.app.data.model.ProjectsListResponse
import com.editfastpro.app.data.model.SaveCaptionsRequest
import com.editfastpro.app.data.model.SaveCaptionsResponse
import com.editfastpro.app.data.model.SaveTimelineRequest
import com.editfastpro.app.data.model.SaveTimelineResponse
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.util.UUID

/**
 * تنفيذ تجريبي (Mock / Placeholder) يعمل بدون سيرفر لتجربة جميع الشاشات والأزرار فوراً.
 * يحاكي زمن الاستجابة وحالات تقدم التصدير المطابقة لعقد API_CONTRACT.md.
 */
class FakeEditFastProApiService : EditFastProApiService {

    private val projects = mutableListOf(
        ProjectDto(
            projectId = "proj_9f2a1c",
            title = "ريلز شرح التسويق الرقمي",
            status = "ready",
            videoUrl = "https://cdn.editfastpro.com/uploads/proj_9f2a1c/source.mp4",
            durationMs = 42_500L,
            width = 1080,
            height = 1920,
            fps = 30,
            aspectRatio = "9:16",
            createdAt = "منذ ساعتين"
        ),
        ProjectDto(
            projectId = "proj_4b8d2e",
            title = "مراجعة هاتف جديد - شورتس",
            status = "ready",
            videoUrl = "https://cdn.editfastpro.com/uploads/proj_4b8d2e/source.mp4",
            durationMs = 58_000L,
            width = 1080,
            height = 1920,
            fps = 60,
            aspectRatio = "9:16",
            createdAt = "أمس"
        ),
        ProjectDto(
            projectId = "proj_7c1a5f",
            title = "برومو كورس الموشن جرافيك",
            status = "draft",
            videoUrl = "https://cdn.editfastpro.com/uploads/proj_7c1a5f/source.mp4",
            durationMs = 75_000L,
            width = 1920,
            height = 1080,
            fps = 30,
            aspectRatio = "16:9",
            createdAt = "قبل 3 أيام"
        )
    )

    private val exportPollCounters = mutableMapOf<String, Int>()

    private val templates = listOf(
        MotionTemplateDto(
            id = "mot_arabic_kinetic_1",
            name = "عنوان حركي عصري",
            category = "kinetic_text",
            durationMs = 2500L,
            isPro = false,
            defaultPrimaryHex = "#7C5CFF",
            defaultSecondaryHex = "#00E5FF"
        ),
        MotionTemplateDto(
            id = "mot_lower_third_1",
            name = "شريط اسم نيون (Lower Third)",
            category = "lower_third",
            durationMs = 4000L,
            isPro = false,
            defaultPrimaryHex = "#FF4D8D",
            defaultSecondaryHex = "#7C5CFF"
        ),
        MotionTemplateDto(
            id = "mot_callout_1",
            name = "بطاقة تنبيه + سهم متحرك",
            category = "callout",
            durationMs = 2200L,
            isPro = true,
            defaultPrimaryHex = "#00E5FF",
            defaultSecondaryHex = "#22C55E"
        ),
        MotionTemplateDto(
            id = "mot_transition_1",
            name = "انتقال وميض سريع",
            category = "transition",
            durationMs = 800L,
            isPro = false,
            defaultPrimaryHex = "#FFFFFF",
            defaultSecondaryHex = "#7C5CFF"
        ),
        MotionTemplateDto(
            id = "mot_emoji_1",
            name = "انفجار إيموجي تفاعلي",
            category = "emoji_burst",
            durationMs = 1800L,
            isPro = true,
            defaultPrimaryHex = "#F59E0B",
            defaultSecondaryHex = "#FF4D8D"
        ),
        MotionTemplateDto(
            id = "mot_kinetic_2",
            name = "كلمات متتالية جريئة",
            category = "kinetic_text",
            durationMs = 3000L,
            isPro = true,
            defaultPrimaryHex = "#FF4D8D",
            defaultSecondaryHex = "#00E5FF"
        )
    )

    override suspend fun checkConnection(): Result<String> {
        delay(250)
        return Result.success("الوضع التجريبي (Mock) يعمل محلياً")
    }

    override suspend fun uploadVideo(
        localUri: String,
        title: String,
        aspectRatio: String
    ): Result<ProjectDto> {
        delay(900)
        val projectId = "proj_${UUID.randomUUID().toString().take(6)}"
        val (w, h) = when (aspectRatio) {
            "16:9" -> 1920 to 1080
            "1:1" -> 1080 to 1080
            "4:5" -> 1080 to 1350
            else -> 1080 to 1920
        }
        val project = ProjectDto(
            projectId = projectId,
            title = title.ifBlank { "مشروع جديد" },
            status = "uploaded",
            videoUrl = localUri.ifBlank { "https://cdn.editfastpro.com/uploads/$projectId/source.mp4" },
            durationMs = 36_000L,
            width = w,
            height = h,
            fps = 30,
            aspectRatio = aspectRatio,
            createdAt = "الآن"
        )
        projects.add(0, project)
        return Result.success(project)
    }

    override suspend fun getProjects(limit: Int, offset: Int): Result<ProjectsListResponse> {
        delay(300)
        val slice = projects.drop(offset).take(limit)
        return Result.success(ProjectsListResponse(items = slice, total = projects.size))
    }

    override suspend fun generateArabicCaptions(
        projectId: String,
        request: GenerateCaptionsRequest
    ): Result<GenerateCaptionsResponse> {
        delay(1200)
        val segments = listOf(
            CaptionSegmentDto(
                id = "cap_1",
                startMs = 0L,
                endMs = 2600L,
                text = "أهلاً بكم في EditFastPro",
                highlightedWords = listOf("EditFastPro"),
                confidence = 0.98f
            ),
            CaptionSegmentDto(
                id = "cap_2",
                startMs = 2600L,
                endMs = 6400L,
                text = "اصنع فيديوهات احترافية بكابشن عربي في ثوانٍ",
                highlightedWords = listOf("احترافية", "ثوانٍ"),
                confidence = 0.95f
            ),
            CaptionSegmentDto(
                id = "cap_3",
                startMs = 6400L,
                endMs = 10500L,
                text = "أضف موشن جرافيك وانتقالات سريعة بلمسة واحدة",
                highlightedWords = listOf("موشن", "جرافيك"),
                confidence = 0.93f
            ),
            CaptionSegmentDto(
                id = "cap_4",
                startMs = 10500L,
                endMs = 15200L,
                text = "وصدّر الفيديو بجودة 4K جاهز للنشر فوراً",
                highlightedWords = listOf("4K", "فوراً"),
                confidence = 0.97f
            )
        )
        return Result.success(
            GenerateCaptionsResponse(
                projectId = projectId,
                language = request.language,
                segments = segments
            )
        )
    }

    override suspend fun saveCaptions(
        projectId: String,
        request: SaveCaptionsRequest
    ): Result<SaveCaptionsResponse> {
        delay(500)
        return Result.success(
            SaveCaptionsResponse(
                projectId = projectId,
                saved = true,
                updatedAt = "الآن"
            )
        )
    }

    override suspend fun getMotionTemplates(category: String): Result<MotionTemplatesResponse> {
        delay(250)
        val filtered = if (category == "all") templates else templates.filter { it.category == category }
        return Result.success(MotionTemplatesResponse(templates = filtered))
    }

    override suspend fun saveTimeline(
        projectId: String,
        request: SaveTimelineRequest
    ): Result<SaveTimelineResponse> {
        delay(600)
        return Result.success(
            SaveTimelineResponse(
                projectId = projectId,
                saved = true,
                previewUrl = "https://cdn.editfastpro.com/previews/$projectId/draft.mp4"
            )
        )
    }

    override suspend fun startExport(
        projectId: String,
        request: ExportRequest
    ): Result<ExportJobResponse> {
        delay(500)
        val jobId = "job_${UUID.randomUUID().toString().take(6)}"
        exportPollCounters[jobId] = 0
        return Result.success(
            ExportJobResponse(
                jobId = jobId,
                projectId = projectId,
                status = "queued",
                progressPercent = 5,
                currentStage = "جارٍ تجهيز الملف والرفع للسيرفر...",
                estimatedSecondsLeft = 18
            )
        )
    }

    override suspend fun getExportStatus(jobId: String): Result<ExportJobResponse> {
        delay(650)
        val step = (exportPollCounters[jobId] ?: 0) + 1
        exportPollCounters[jobId] = step

        return Result.success(
            when (step) {
                1 -> ExportJobResponse(
                    jobId = jobId,
                    projectId = "proj_active",
                    status = "rendering_captions",
                    progressPercent = 28,
                    currentStage = "جارٍ دمج الكابشن العربي...",
                    estimatedSecondsLeft = 12
                )
                2 -> ExportJobResponse(
                    jobId = jobId,
                    projectId = "proj_active",
                    status = "rendering_motion",
                    progressPercent = 62,
                    currentStage = "جارٍ معالجة طبقات الموشن جرافيك...",
                    estimatedSecondsLeft = 7
                )
                3 -> ExportJobResponse(
                    jobId = jobId,
                    projectId = "proj_active",
                    status = "encoding",
                    progressPercent = 88,
                    currentStage = "جارٍ ترميز الفيديو النهائي (H.264)...",
                    estimatedSecondsLeft = 3
                )
                else -> ExportJobResponse(
                    jobId = jobId,
                    projectId = "proj_active",
                    status = "completed",
                    progressPercent = 100,
                    currentStage = "اكتمل التصدير بنجاح",
                    downloadUrl = "https://cdn.editfastpro.com/exports/$jobId/final.mp4",
                    fileSizeBytes = 28_450_120L,
                    estimatedSecondsLeft = 0
                )
            }
        )
    }

    override fun observeExportStatus(jobId: String): Flow<Result<ExportJobResponse>> = flow {
        while (true) {
            val res = getExportStatus(jobId)
            emit(res)
            val status = res.getOrNull()?.status
            if (status == "completed" || status == "failed" || res.isFailure) break
            delay(650L)
        }
    }
}
