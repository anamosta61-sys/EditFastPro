package com.editfastpro.app.data.api

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.editfastpro.app.data.model.ApiErrorResponse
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import java.io.IOException
import java.util.concurrent.TimeUnit

/**
 * التنفيذ الفعلي لـ [EditFastProApiService] باستخدام OkHttp + Kotlinx Serialization + WebSocket.
 * يقرأ عنوان السيرفر (Base URL) والـ Token ديناميكياً من [configProvider]
 * بحيث يعمل أي تعديل في شاشة الإعدادات فوراً بدون إعادة تشغيل التطبيق.
 */
class RemoteEditFastProApiService(
    private val appContext: Context?,
    private val configProvider: () -> ServerConfig
) : EditFastProApiService {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = true
        explicitNulls = false
    }

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(120, TimeUnit.SECONDS)
        .writeTimeout(180, TimeUnit.SECONDS)
        .pingInterval(25, TimeUnit.SECONDS)
        .build()

    private fun baseUrl(): String = configProvider().normalizedBaseUrl

    private fun Request.Builder.withCommonHeaders(): Request.Builder {
        header("Accept", "application/json")
        header("Accept-Language", "ar")
        val token = configProvider().authToken.trim()
        if (token.isNotBlank()) {
            header("Authorization", "Bearer $token")
        }
        return this
    }

    private suspend fun executeRaw(request: Request): Result<String> = withContext(Dispatchers.IO) {
        try {
            client.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                if (response.isSuccessful) {
                    Result.success(body)
                } else {
                    val serverMessage = runCatching {
                        json.decodeFromString<ApiErrorResponse>(body).error.message
                    }.getOrNull()
                    val message = serverMessage?.takeIf { it.isNotBlank() }
                        ?: "خطأ من السيرفر (${response.code}): ${response.message.ifBlank { "تعذر تنفيذ الطلب" }}"
                    Result.failure(IOException(message))
                }
            }
        } catch (e: Exception) {
            Result.failure(IOException("تعذر الاتصال بالسيرفر (${baseUrl()}): ${e.localizedMessage ?: "تحقق من الإنترنت وعنوان السيرفر"}", e))
        }
    }

    private inline fun <reified T> decodeResult(rawResult: Result<String>): Result<T> =
        rawResult.mapCatching { body ->
            json.decodeFromString<T>(body)
        }

    override suspend fun checkConnection(): Result<String> {
        val healthReq = Request.Builder()
            .url("${baseUrl()}/health")
            .get()
            .withCommonHeaders()
            .build()

        val healthRes = executeRaw(healthReq)
        if (healthRes.isSuccess) {
            return Result.success("تم الاتصال بالسيرفر بنجاح (${baseUrl()})")
        }

        // Fallback check on /projects?limit=1 in case backend doesn't expose /health
        val projectsReq = Request.Builder()
            .url("${baseUrl()}/projects?limit=1&offset=0")
            .get()
            .withCommonHeaders()
            .build()
        return executeRaw(projectsReq).map {
            "تم الاتصال بالسيرفر بنجاح (${baseUrl()})"
        }
    }

    override suspend fun uploadVideo(
        localUri: String,
        title: String,
        aspectRatio: String
    ): Result<ProjectDto> = withContext(Dispatchers.IO) {
        val uri = runCatching { Uri.parse(localUri) }.getOrNull()
            ?: return@withContext Result.failure(IllegalArgumentException("رابط الفيديو غير صالح"))

        val context = appContext
            ?: return@withContext Result.failure(IllegalStateException("سياق التطبيق غير متوفر لقراءة الفيديو"))

        val bytesAndMeta = readUriBytes(context, uri)
            ?: return@withContext Result.failure(IOException("تعذر قراءة ملف الفيديو من الهاتف. تأكد من صلاحية الوصول للفيديو."))

        val (bytes, fileName, mimeType) = bytesAndMeta
        val mediaType = mimeType.toMediaType()

        val multipartBody = MultipartBody.Builder()
            .setType(MultipartBody.FORM)
            .addFormDataPart("title", title.ifBlank { "مشروع جديد" })
            .addFormDataPart("aspect_ratio", aspectRatio)
            .addFormDataPart(
                name = "file",
                filename = fileName,
                body = bytes.toRequestBody(mediaType)
            )
            .build()

        val request = Request.Builder()
            .url("${baseUrl()}/projects/upload")
            .post(multipartBody)
            .withCommonHeaders()
            .build()

        decodeResult(executeRaw(request))
    }

    private fun readUriBytes(context: Context, uri: Uri): Triple<ByteArray, String, String>? {
        return try {
            val resolver = context.contentResolver
            val mimeType = resolver.getType(uri) ?: "video/mp4"
            var fileName = "video_${System.currentTimeMillis()}.mp4"
            resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) {
                        val name = cursor.getString(idx)
                        if (!name.isNullOrBlank()) fileName = name
                    }
                }
            }
            val bytes = resolver.openInputStream(uri)?.use { it.readBytes() } ?: return null
            Triple(bytes, fileName, mimeType)
        } catch (_: Exception) {
            null
        }
    }

    override suspend fun getProjects(limit: Int, offset: Int): Result<ProjectsListResponse> {
        val request = Request.Builder()
            .url("${baseUrl()}/projects?limit=$limit&offset=$offset")
            .get()
            .withCommonHeaders()
            .build()
        return decodeResult(executeRaw(request))
    }

    override suspend fun generateArabicCaptions(
        projectId: String,
        request: GenerateCaptionsRequest
    ): Result<GenerateCaptionsResponse> {
        val payload = json.encodeToString(request)
        val httpReq = Request.Builder()
            .url("${baseUrl()}/projects/$projectId/captions/generate")
            .post(payload.toRequestBody(jsonMediaType))
            .withCommonHeaders()
            .build()
        return decodeResult(executeRaw(httpReq))
    }

    override suspend fun saveCaptions(
        projectId: String,
        request: SaveCaptionsRequest
    ): Result<SaveCaptionsResponse> {
        val payload = json.encodeToString(request)
        val httpReq = Request.Builder()
            .url("${baseUrl()}/projects/$projectId/captions")
            .put(payload.toRequestBody(jsonMediaType))
            .withCommonHeaders()
            .build()
        return decodeResult(executeRaw(httpReq))
    }

    override suspend fun getMotionTemplates(category: String): Result<MotionTemplatesResponse> {
        val request = Request.Builder()
            .url("${baseUrl()}/motion/templates?category=$category")
            .get()
            .withCommonHeaders()
            .build()
        return decodeResult(executeRaw(request))
    }

    override suspend fun saveTimeline(
        projectId: String,
        request: SaveTimelineRequest
    ): Result<SaveTimelineResponse> {
        val payload = json.encodeToString(request)
        val httpReq = Request.Builder()
            .url("${baseUrl()}/projects/$projectId/timeline")
            .put(payload.toRequestBody(jsonMediaType))
            .withCommonHeaders()
            .build()
        return decodeResult(executeRaw(httpReq))
    }

    override suspend fun startExport(
        projectId: String,
        request: ExportRequest
    ): Result<ExportJobResponse> {
        val payload = json.encodeToString(request)
        val httpReq = Request.Builder()
            .url("${baseUrl()}/projects/$projectId/export")
            .post(payload.toRequestBody(jsonMediaType))
            .withCommonHeaders()
            .build()
        return decodeResult(executeRaw(httpReq))
    }

    override suspend fun getExportStatus(jobId: String): Result<ExportJobResponse> {
        val request = Request.Builder()
            .url("${baseUrl()}/exports/$jobId")
            .get()
            .withCommonHeaders()
            .build()
        return decodeResult(executeRaw(request))
    }

    override fun observeExportStatus(jobId: String): Flow<Result<ExportJobResponse>> = callbackFlow {
        val wsUrl = configProvider().resolveExportWsUrl(jobId)
        var finished = false
        var fallbackStarted = false

        fun startHttpPollingFallback() {
            if (finished || fallbackStarted) return
            fallbackStarted = true
            launch(Dispatchers.IO) {
                while (isActive && !finished) {
                    val result = getExportStatus(jobId)
                    trySend(result)
                    val status = result.getOrNull()?.status
                    if (result.isFailure || status == "completed" || status == "failed") {
                        finished = true
                        close()
                        break
                    }
                    delay(1200L)
                }
            }
        }

        val wsRequest = runCatching {
            Request.Builder()
                .url(wsUrl)
                .withCommonHeaders()
                .build()
        }.getOrElse {
            startHttpPollingFallback()
            awaitClose { finished = true }
            return@callbackFlow
        }

        val webSocket: WebSocket = runCatching {
            client.newWebSocket(wsRequest, object : WebSocketListener() {
                override fun onMessage(webSocket: WebSocket, text: String) {
                    runCatching {
                        json.decodeFromString<ExportJobResponse>(text)
                    }.onSuccess { job ->
                        trySend(Result.success(job))
                        if (job.status == "completed" || job.status == "failed") {
                            finished = true
                            webSocket.close(1000, "done")
                            close()
                        }
                    }
                }

                override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                    // Gracefully fall back to HTTP polling if WebSocket endpoint is unavailable
                    startHttpPollingFallback()
                }

                override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
                    webSocket.close(1000, null)
                    if (!finished) {
                        startHttpPollingFallback()
                    }
                }
            })
        }.getOrElse {
            startHttpPollingFallback()
            awaitClose { finished = true }
            return@callbackFlow
        }

        awaitClose {
            finished = true
            webSocket.cancel()
        }
    }
}
