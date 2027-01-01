package com.editfastpro.app.data.api

import android.content.Context
import android.content.SharedPreferences
import com.editfastpro.app.BuildConfig
import java.net.URI

data class ServerConfig(
    val baseUrl: String = BuildConfig.API_BASE_URL,
    val wsBaseUrl: String = "",
    val authToken: String = "",
    val useMockMode: Boolean = BuildConfig.USE_FAKE_API
) {
    /** Normalized HTTP base URL without whitespace, invisible chars, or trailing slash. */
    val normalizedBaseUrl: String
        get() = sanitizeHttpUrl(baseUrl).ifBlank { sanitizeHttpUrl(BuildConfig.API_BASE_URL) }

    /**
     * Resolves a video/media URL coming from the server.
     * Supports full http/https/content/file URLs as well as relative paths like `/uploads/video.mp4`.
     */
    fun resolveMediaUrl(rawUrl: String?): String {
        val cleaned = rawUrl.orEmpty().trim()
        if (cleaned.isBlank()) return ""
        return when {
            cleaned.startsWith("http://", ignoreCase = true) ||
                cleaned.startsWith("https://", ignoreCase = true) ||
                cleaned.startsWith("content://", ignoreCase = true) ||
                cleaned.startsWith("file://", ignoreCase = true) -> cleaned
            cleaned.startsWith("/") -> "$normalizedBaseUrl$cleaned"
            else -> "$normalizedBaseUrl/$cleaned"
        }
    }

    /**
     * Resolves the WebSocket URL for export job status tracking safely with try/catch.
     * Example: http://10.68.240.136:3000 -> ws://10.68.240.136:3000/ws/exports/{jobId}
     */
    fun resolveExportWsUrl(jobId: String): String {
        return try {
            val custom = sanitizeWsUrl(wsBaseUrl)
            val root = if (custom.isNotBlank()) {
                custom
            } else {
                val base = normalizedBaseUrl
                when {
                    base.startsWith("https://", ignoreCase = true) ->
                        "wss://" + base.substringAfter("://")
                    base.startsWith("http://", ignoreCase = true) ->
                        "ws://" + base.substringAfter("://")
                    else -> "ws://$base"
                }
            }
            val full = "$root/ws/exports/$jobId"
            URI(full)
            full
        } catch (_: Exception) {
            "ws://10.68.240.136:3000/ws/exports/$jobId"
        }
    }

    companion object {
        fun stripInvalidChars(raw: String): String =
            raw.replace(Regex("[\\s\\u200B-\\u200F\\uFEFF]+"), "").trim()

        fun sanitizeHttpUrl(raw: String): String {
            val cleaned = stripInvalidChars(raw).trimEnd('/')
            if (cleaned.isBlank()) return ""
            return if (cleaned.startsWith("http://", ignoreCase = true) ||
                cleaned.startsWith("https://", ignoreCase = true)
            ) {
                cleaned
            } else {
                "http://$cleaned"
            }
        }

        fun sanitizeWsUrl(raw: String): String {
            val cleaned = stripInvalidChars(raw).trimEnd('/')
            if (cleaned.isBlank()) return ""
            return if (cleaned.startsWith("ws://", ignoreCase = true) ||
                cleaned.startsWith("wss://", ignoreCase = true)
            ) {
                cleaned
            } else if (cleaned.startsWith("http://", ignoreCase = true)) {
                "ws://" + cleaned.substringAfter("://")
            } else if (cleaned.startsWith("https://", ignoreCase = true)) {
                "wss://" + cleaned.substringAfter("://")
            } else {
                "ws://$cleaned"
            }
        }

        /**
         * Validates and sanitizes user-entered URLs without throwing.
         * Returns a Result containing the cleaned ServerConfig or a readable Arabic error message.
         */
        fun validateAndBuild(
            rawBaseUrl: String,
            rawWsBaseUrl: String,
            rawAuthToken: String,
            useMockMode: Boolean
        ): Result<ServerConfig> {
            return try {
                val cleanBase = sanitizeHttpUrl(rawBaseUrl)
                if (cleanBase.isBlank()) {
                    return Result.failure(IllegalArgumentException("يرجى إدخال عنوان السيرفر (Base URL)"))
                }
                val parsedBase = URI(cleanBase)
                if (parsedBase.host.isNullOrBlank()) {
                    return Result.failure(IllegalArgumentException("عنوان السيرفر غير صالح، مثال: http://10.68.240.136:3000"))
                }

                val cleanWs = sanitizeWsUrl(rawWsBaseUrl)
                if (cleanWs.isNotBlank()) {
                    val parsedWs = URI(cleanWs)
                    if (parsedWs.host.isNullOrBlank()) {
                        return Result.failure(IllegalArgumentException("عنوان WebSocket غير صالح، مثال: ws://10.68.240.136:3000"))
                    }
                }

                Result.success(
                    ServerConfig(
                        baseUrl = cleanBase,
                        wsBaseUrl = cleanWs,
                        authToken = rawAuthToken.trim(),
                        useMockMode = useMockMode
                    )
                )
            } catch (e: Exception) {
                Result.failure(
                    IllegalArgumentException(
                        "صيغة الرابط غير صحيحة. تأكد من عدم وجود مسافات أو رموز زائدة (${e.localizedMessage ?: "خطأ غير معروف"})"
                    )
                )
            }
        }
    }
}

class ServerConfigStore(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(): ServerConfig = ServerConfig(
        baseUrl = prefs.getString(KEY_BASE_URL, BuildConfig.API_BASE_URL) ?: BuildConfig.API_BASE_URL,
        wsBaseUrl = prefs.getString(KEY_WS_BASE_URL, "") ?: "",
        authToken = prefs.getString(KEY_AUTH_TOKEN, "") ?: "",
        useMockMode = prefs.getBoolean(KEY_USE_MOCK, BuildConfig.USE_FAKE_API)
    )

    fun save(config: ServerConfig) {
        prefs.edit()
            .putString(KEY_BASE_URL, config.normalizedBaseUrl)
            .putString(KEY_WS_BASE_URL, ServerConfig.sanitizeWsUrl(config.wsBaseUrl))
            .putString(KEY_AUTH_TOKEN, config.authToken.trim())
            .putBoolean(KEY_USE_MOCK, config.useMockMode)
            .apply()
    }

    private companion object {
        const val PREFS_NAME = "editfastpro_server_config"
        const val KEY_BASE_URL = "base_url"
        const val KEY_WS_BASE_URL = "ws_base_url"
        const val KEY_AUTH_TOKEN = "auth_token"
        const val KEY_USE_MOCK = "use_mock_mode"
    }
}
