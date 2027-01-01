package com.editfastpro.app

import android.app.Application
import com.editfastpro.app.data.api.AppContainer

class EditFastProApp : Application() {
    override fun onCreate() {
        super.onCreate()
        AppContainer.init(this)
    }
}
