package com.grameenlight.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.lifecycleScope
import com.grameenlight.app.data.remote.DemoDataSeeder
import com.grameenlight.app.navigation.NavGraph
import com.grameenlight.app.ui.theme.GrameenLightTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var demoDataSeeder: DemoDataSeeder

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Seed demo data for Firebase usage and UI demo
        lifecycleScope.launch {
            demoDataSeeder.seedDemoComplaints()
        }

        setContent {
            GrameenLightTheme(darkTheme = false) {
                NavGraph()
            }
        }
    }
}
