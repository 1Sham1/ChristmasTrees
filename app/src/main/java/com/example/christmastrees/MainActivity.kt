package com.example.christmastrees

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.christmastrees.ui.navigation.AppNavigation
import com.example.christmastrees.ui.theme.ChristmasTreesTheme
import com.example.christmastrees.util.AudioManager
import com.example.christmastrees.util.LocalAudioManager
import com.example.christmastrees.util.ProfileManager
import com.example.christmastrees.util.SettingsManager
import com.example.christmastrees.viewmodel.MarkersViewModel

class MainActivity : ComponentActivity() {
    private val musicStartHandler = Handler(Looper.getMainLooper())
    private val musicStartRunnable = Runnable {
        val audioManager = AudioManager.get()
        val appCtx = applicationContext
        val profile = ProfileManager.getActiveProfile(appCtx)
        if (audioManager != null && SettingsManager.isMusicEnabled(appCtx, profile)) {
            audioManager.resume()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ChristmasTreesTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    ChristmasTreesApp()
                }
            }
        }
    }

    override fun onPause() {
        super.onPause()
        musicStartHandler.removeCallbacks(musicStartRunnable)
        AudioManager.get()?.pause()
    }

    override fun onResume() {
        super.onResume()
        // Задержка запуска музыки, чтобы избежать срабатывания при превью свайпа
        musicStartHandler.postDelayed(musicStartRunnable, 500)
    }

    override fun onDestroy() {
        super.onDestroy()
        musicStartHandler.removeCallbacks(musicStartRunnable)
        AudioManager.clear()
    }
}

@Composable
fun ChristmasTreesApp() {
    val context = LocalContext.current
    val appCtx = context.applicationContext
    val profileName = ProfileManager.getActiveProfile(appCtx)

    // Гарантируем инициализацию AudioManager (восстановление после пересоздания activity)
    AudioManager.init(appCtx)

    val audioManager = AudioManager.get()
    val viewModel: MarkersViewModel = viewModel(
        factory = MarkersViewModel.Factory(appCtx, profileName)
    )

    CompositionLocalProvider(
        LocalAudioManager provides audioManager,
        MarkersViewModel.LocalMarkersViewModel provides viewModel
    ) {
        AppNavigation()
    }
}
