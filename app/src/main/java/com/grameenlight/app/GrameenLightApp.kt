package com.grameenlight.app

import android.app.Application
import android.content.Context
import dagger.hilt.android.HiltAndroidApp
import com.google.firebase.database.FirebaseDatabase
import org.osmdroid.config.Configuration

@HiltAndroidApp
class GrameenLightApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // Initialize osmdroid configuration globally
        Configuration.getInstance().userAgentValue = "GrameenLight/1.0 (Android)"
        Configuration.getInstance().load(this, getSharedPreferences("osmdroid", Context.MODE_PRIVATE))
        
        // Increase tile thread priority for better loading
        Configuration.getInstance().setTileDownloadThreads(4)
        Configuration.getInstance().setTileFileSystemCacheMaxBytes(100L * 1024 * 1024) // 100MB cache
        
        // Enable Firebase persistence for offline/emulator support
        try {
            FirebaseDatabase.getInstance().setPersistenceEnabled(true)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
