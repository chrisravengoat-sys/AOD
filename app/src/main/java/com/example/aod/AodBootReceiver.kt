package com.example.aod

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.AodPreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AodBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val cfg = AodPreferencesRepository.getInstance(context).getCurrentConfig()
                if (cfg.behavior.serviceEnabled && cfg.behavior.autoStartOnBoot) {
                    AodMonitorService.start(context)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
