package com.editfastpro.app.data.api

import android.content.Context
import com.editfastpro.app.data.repository.ProjectRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * حاوية الاعتماديات وتبديل السيرفر ديناميكياً.
 * الوضع الافتراضي هو السيرفر الفعلي (Live API) باستخدام [RemoteEditFastProApiService].
 */
object AppContainer {
    private var appContext: Context? = null
    private var configStore: ServerConfigStore? = null

    private val _serverConfig = MutableStateFlow(ServerConfig())
    val serverConfig: StateFlow<ServerConfig> = _serverConfig.asStateFlow()

    private val fakeApiService: EditFastProApiService by lazy {
        FakeEditFastProApiService()
    }

    private val remoteApiService: EditFastProApiService by lazy {
        RemoteEditFastProApiService(
            appContext = appContext,
            configProvider = { _serverConfig.value }
        )
    }

    fun init(context: Context) {
        if (appContext == null) {
            appContext = context.applicationContext
            configStore = ServerConfigStore(context.applicationContext)
            _serverConfig.value = configStore!!.load()
        }
    }

    fun updateServerConfig(newConfig: ServerConfig) {
        val cleaned = newConfig.copy(
            baseUrl = newConfig.normalizedBaseUrl,
            wsBaseUrl = newConfig.wsBaseUrl.trim().trimEnd('/'),
            authToken = newConfig.authToken.trim()
        )
        _serverConfig.value = cleaned
        configStore?.save(cleaned)
    }

    fun currentApiService(): EditFastProApiService =
        if (_serverConfig.value.useMockMode) fakeApiService else remoteApiService

    val projectRepository: ProjectRepository by lazy {
        ProjectRepository { currentApiService() }
    }
}
