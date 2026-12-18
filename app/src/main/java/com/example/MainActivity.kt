package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.aod.AodMonitorService
import com.example.data.AodPreferencesRepository
import com.example.ui.screens.StudioMainScreen
import com.example.ui.theme.EclipseAodTheme
import com.example.viewmodel.AodStudioViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Ensure service is running if user previously left Screen-Off AOD enabled
        CoroutineScope(Dispatchers.IO).launch {
            val cfg = AodPreferencesRepository.getInstance(this@MainActivity).getCurrentConfig()
            if (cfg.behavior.serviceEnabled) {
                AodMonitorService.start(this@MainActivity)
            }
        }

        setContent {
            EclipseAodTheme {
                val studioViewModel: AodStudioViewModel = viewModel()
                StudioMainScreen(viewModel = studioViewModel)
            }
        }
    }
}
