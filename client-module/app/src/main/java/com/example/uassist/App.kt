package com.example.uassist

import android.app.Application
import android.content.Context
import dagger.hilt.android.HiltAndroidApp
import org.osmdroid.config.Configuration


@HiltAndroidApp
class App : Application() {
    override fun onCreate() {
        super.onCreate()
        Configuration.getInstance().load(
            this,
            getSharedPreferences("osm_prefs", Context.MODE_PRIVATE)
        )
        Configuration.getInstance().userAgentValue = packageName
    }
}