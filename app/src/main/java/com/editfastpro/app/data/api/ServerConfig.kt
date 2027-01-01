package com.editfastpro.app.data.api

import android.content.Context
import android.content.SharedPreferences
import com.editfastpro.app.BuildConfig

data class ServerConfig(
    val baseUrl: String = BuildConfig.API_BASE_URL,
    val wsBaseUrl: String = "",
    val authToken: String = "",
    val useMockMode: Boolean = BuildConfig.USE_FAKE_API
) {
    /** Normalized HTTP base URL without trailing slash. */
    val normalizedBaseUrl: String
        get() = baseUrl.trim().trimEnd('/').ifBlank { BuildConfig.API_BASE_URL.trimEnd('/') }

    /**
     * Resolves the WebSocket URL for export job status tracking.
     * Example: https://api.editfastpro.com/v1 -> wss://api.editfastpro.com/v1/ws/exports/{jobId}
     */
    fun resolveExportWsUrl(jobId: String): String {
        val custom = wsBaseUrl.trim().trimEnd('/')
        val root = if (custom.isNotBlank()) {
            custom
        } else {
            when {
                normalizedBaseUrl.startsWith("https://") -> "wss://" + normalizedBaseUrl.removePrefix("https://")
                normalizedBaseUrl.startsWith("http://") -> "ws://" + normalizedBaseUrl.removePrefix("http://")
                else -> "wss://$normalizedBaseUrl"
            }
        }
        return "$root/ws/exports/$jobId"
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
            .putString(KEY_WS_BASE_URL, config.wsBaseUrl.trim().trimEnd('/'))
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
