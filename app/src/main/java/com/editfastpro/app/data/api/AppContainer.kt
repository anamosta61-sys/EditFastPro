package com.editfastpro.app.data.api

import com.editfastpro.app.BuildConfig
import com.editfastpro.app.data.repository.ProjectRepository

/**
 * حاوية الاعتماديات البسيطة (Dependency Container).
 * لتبديل التطبيق من البيانات التجريبية إلى السيرفر الحقيقي:
 * غيّر BuildConfig.USE_FAKE_API إلى false في app/build.gradle.kts
 * وأكمل تنفيذ دوال RemoteEditFastProApiService.
 */
object AppContainer {
    val apiService: EditFastProApiService by lazy {
        if (BuildConfig.USE_FAKE_API) {
            FakeEditFastProApiService()
        } else {
            RemoteEditFastProApiService(
                baseUrl = BuildConfig.API_BASE_URL
            )
        }
    }

    val projectRepository: ProjectRepository by lazy {
        ProjectRepository(apiService)
    }
}
