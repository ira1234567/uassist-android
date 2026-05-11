package com.example.uassist

import android.content.pm.ActivityInfo
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.example.uassist.ui.screens.routes.NavApp
import com.example.uassist.ui.theme.UAssistTheme
import com.example.uassist.ui.views.MainViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val mainViewModel: MainViewModel by viewModels()
    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        splashScreen.setKeepOnScreenCondition { mainViewModel.isLoading.value }
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        enableEdgeToEdge()
        setContent {
            UAssistTheme {
                val dest by mainViewModel.startDestination.collectAsState()
                val userName by mainViewModel.currentUserName.collectAsState()
                val hasNotifications by mainViewModel.hasNewNotifications.collectAsState()

                if (dest != null) {
                    NavApp(startDestination = dest!!, name = userName, hasNotification = hasNotifications)
                }
            }
        }
    }
}
