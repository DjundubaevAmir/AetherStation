package com.bovorstudio.aetherstation

import android.app.Application
import com.bovorstudio.aetherstation.di.AppContainer

class AetherApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
