package com.editfastpro.app.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * جميع نماذج الطلبات والاستجابات مطابقة لعقد الـ API في API_CONTRACT.md.
 */

@Serializable
data class ApiErrorResponse(
    val error: ApiErrorBody
)

@Serializable
data class ApiErrorBody(
    val code: String,
    val message: String
)

@Serializable
data class ProjectDto(
    @SerialName("project_id") val projectId: String = "",
    val title: String = "مشروع بدون عنوان",
    val status: String = "draft",
    @SerialName("video_url") val videoUrl: String = "",
    @SerialName("thumbnail_url") val thumbnailUrl: String? = null,
    @SerialName("duration_ms") val durationMs: Long = 0L,
    val width: Int = 1080,
    val height: Int = 1920,
    val fps: Int = 30,
    @SerialName("aspect_ratio") val aspectRatio: String = "9:16",
    @SerialName("created_at") val createdAt: String = ""
)

@Serializable
data class ProjectsListResponse(
    val items: List<ProjectDto>,
    val total: Int
)

@Serializable
data class GenerateCaptionsRequest(
    val language: String = "ar",
    val dialect: String = "auto",
    @SerialName("max_words_per_line") val maxWordsPerLine: Int = 4,
    @SerialName("include_punctuation") val includePunctuation: Boolean = true,
    @SerialName("enable_diacritics") val enableDiacritics: Boolean = false,
    @SerialName("highlight_keywords") val highlightKeywords: Boolean = true
)

@Serializable
data class CaptionSegmentDto(
    val id: String,
    @SerialName("start_ms") val startMs: Long,
    @SerialName("end_ms") val endMs: Long,
    val text: String,
    @SerialName("highlighted_words") val highlightedWords: List<String> = emptyList(),
    val confidence: Float = 1.0f
)

@Serializable
data class GenerateCaptionsResponse(
    @SerialName("project_id") val projectId: String,
    val language: String = "ar",
    val segments: List<CaptionSegmentDto>
)

@Serializable
data class CaptionStyleDto(
    @SerialName("font_family") val fontFamily: String = "Cairo",
    @SerialName("font_size_sp") val fontSizeSp: Int = 28,
    @SerialName("font_weight") val fontWeight: String = "bold",
    @SerialName("text_color_hex") val textColorHex: String = "#FFFFFF",
    @SerialName("highlight_color_hex") val highlightColorHex: String = "#FF4D8D",
    @SerialName("background_color_hex") val backgroundColorHex: String = "#80000000",
    val position: String = "bottom",
    val alignment: String = "center",
    val animation: String = "word_pop",
    val rtl: Boolean = true,
    @SerialName("show_shadow") val showShadow: Boolean = true
)

@Serializable
data class SaveCaptionsRequest(
    val style: CaptionStyleDto,
    val segments: List<CaptionSegmentDto>
)

@Serializable
data class SaveCaptionsResponse(
    @SerialName("project_id") val projectId: String,
    val saved: Boolean,
    @SerialName("updated_at") val updatedAt: String
)

@Serializable
data class MotionTemplateDto(
    val id: String,
    val name: String,
    val category: String,
    @SerialName("preview_url") val previewUrl: String? = null,
    @SerialName("duration_ms") val durationMs: Long = 2500L,
    @SerialName("is_pro") val isPro: Boolean = false,
    @SerialName("default_primary_hex") val defaultPrimaryHex: String = "#7C5CFF",
    @SerialName("default_secondary_hex") val defaultSecondaryHex: String = "#00E5FF"
)

@Serializable
data class MotionTemplatesResponse(
    val templates: List<MotionTemplateDto>
)

@Serializable
data class MotionLayerDto(
    val id: String,
    @SerialName("template_id") val templateId: String,
    @SerialName("start_ms") val startMs: Long,
    @SerialName("end_ms") val endMs: Long,
    @SerialName("title_text") val titleText: String,
    @SerialName("subtitle_text") val subtitleText: String = "",
    @SerialName("primary_color_hex") val primaryColorHex: String = "#7C5CFF",
    @SerialName("secondary_color_hex") val secondaryColorHex: String = "#00E5FF",
    val intensity: Float = 0.85f,
    val position: String = "center"
)

@Serializable
data class SaveTimelineRequest(
    @SerialName("trim_start_ms") val trimStartMs: Long,
    @SerialName("trim_end_ms") val trimEndMs: Long,
    @SerialName("playback_speed") val playbackSpeed: Float = 1.0f,
    @SerialName("aspect_ratio") val aspectRatio: String = "9:16",
    val volume: Float = 1.0f,
    @SerialName("auto_enhance_audio") val autoEnhanceAudio: Boolean = true,
    @SerialName("background_music_volume") val backgroundMusicVolume: Float = 0.2f,
    @SerialName("motion_layers") val motionLayers: List<MotionLayerDto> = emptyList()
)

@Serializable
data class SaveTimelineResponse(
    @SerialName("project_id") val projectId: String,
    val saved: Boolean,
    @SerialName("preview_url") val previewUrl: String
)

@Serializable
data class ExportRequest(
    val resolution: String = "1080p",
    val fps: Int = 30,
    val codec: String = "h264",
    @SerialName("bitrate_mbps") val bitrateMbps: Int = 12,
    @SerialName("burn_captions") val burnCaptions: Boolean = true,
    @SerialName("include_motion") val includeMotion: Boolean = true,
    @SerialName("include_watermark") val includeWatermark: Boolean = false,
    @SerialName("audio_preset") val audioPreset: String = "voice_boost"
)

@Serializable
data class ExportJobResponse(
    @SerialName("job_id") val jobId: String,
    @SerialName("project_id") val projectId: String,
    val status: String,
    @SerialName("progress_percent") val progressPercent: Int,
    @SerialName("current_stage") val currentStage: String,
    @SerialName("download_url") val downloadUrl: String? = null,
    @SerialName("file_size_bytes") val fileSizeBytes: Long? = null,
    @SerialName("estimated_seconds_left") val estimatedSecondsLeft: Int = 0
)
