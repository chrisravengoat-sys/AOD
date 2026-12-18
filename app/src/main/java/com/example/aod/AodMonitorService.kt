package com.example.aod

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.AodPreferencesRepository
import com.example.data.AodServiceStateBus
import com.example.data.DeviceTelemetryMonitor
import com.example.model.ActivationMode
import com.example.model.AodConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.util.Calendar

class AodMonitorService : Service() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private lateinit var repository: AodPreferencesRepository
    @Volatile
    private var latestConfig: AodConfig = AodConfig()

    private val screenReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            when (intent.action) {
                Intent.ACTION_SCREEN_OFF -> handleScreenOff()
                Intent.ACTION_USER_PRESENT -> {
                    cancelFullScreenTriggerNotification()
                    sendBroadcast(Intent(ACTION_DISMISS_AOD).setPackage(packageName))
                }
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        repository = AodPreferencesRepository.getInstance(this)
        createNotificationChannels()

        scope.launch {
            repository.configFlow.collectLatest { config ->
                latestConfig = config
            }
        }

        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_USER_PRESENT)
        }
        ContextCompat.registerReceiver(
            this,
            screenReceiver,
            filter,
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
        AodServiceStateBus.setRunning(true)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP_SERVICE) {
            stopSelf()
            return START_NOT_STICKY
        }

        val notification = buildNotification()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
        AodServiceStateBus.setRunning(true)
        return START_STICKY
    }

    private fun handleScreenOff() {
        val cfg = latestConfig
        if (!cfg.behavior.serviceEnabled) return

        val battery = DeviceTelemetryMonitor.readBatterySnapshot(this)
        if (battery.levelPercent < cfg.behavior.minBatteryThreshold) return

        val allowed = when (cfg.behavior.activationMode) {
            ActivationMode.ALWAYS_ON_SCREEN_OFF -> true
            ActivationMode.ONLY_CHARGING -> battery.isCharging
            ActivationMode.ABOVE_BATTERY -> battery.levelPercent >= cfg.behavior.minBatteryThreshold
            ActivationMode.SCHEDULED -> isWithinHourWindow(
                cfg.behavior.scheduleStartHour,
                cfg.behavior.scheduleEndHour
            )
        }
        if (!allowed) return

        AodServiceStateBus.markTriggered()
        val overlayIntent = Intent(this, AodOverlayActivity::class.java).apply {
            addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP or
                    Intent.FLAG_ACTIVITY_NO_ANIMATION
            )
        }

        // Launch directly when permitted, and also fire full-screen lockscreen intent for Android 10+ BAL compliance
        runCatching { startActivity(overlayIntent) }

        val fullScreenPendingIntent = PendingIntent.getActivity(
            this,
            10,
            overlayIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val triggerNotification = NotificationCompat.Builder(this, TRIGGER_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(getString(R.string.app_name))
            .setContentText("Always-On Display active")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setAutoCancel(true)
            .setSilent(true)
            .setFullScreenIntent(fullScreenPendingIntent, true)
            .build()

        val nm = getSystemService(NotificationManager::class.java)
        nm?.notify(TRIGGER_NOTIFICATION_ID, triggerNotification)
    }

    private fun cancelFullScreenTriggerNotification() {
        val nm = getSystemService(NotificationManager::class.java)
        nm?.cancel(TRIGGER_NOTIFICATION_ID)
    }

    private fun isWithinHourWindow(startHour: Int, endHour: Int): Boolean {
        val currentHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return if (startHour <= endHour) {
            currentHour in startHour..endHour
        } else {
            currentHour >= startHour || currentHour <= endHour
        }
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(NotificationManager::class.java) ?: return
            val serviceChannel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.aod_service_channel_name),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = getString(R.string.aod_service_channel_desc)
                setShowBadge(false)
            }
            nm.createNotificationChannel(serviceChannel)

            val triggerChannel = NotificationChannel(
                TRIGGER_CHANNEL_ID,
                "Always-On Display Lockscreen Trigger",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Displays the Always-On Display when the screen turns off"
                setSound(null, null)
                enableVibration(false)
                setShowBadge(false)
            }
            nm.createNotificationChannel(triggerChannel)
        }
    }

    private fun buildNotification(): Notification {
        val openStudioIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val previewIntent = PendingIntent.getActivity(
            this,
            1,
            Intent(this, AodOverlayActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val stopIntent = PendingIntent.getService(
            this,
            2,
            Intent(this, AodMonitorService::class.java).setAction(ACTION_STOP_SERVICE),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(getString(R.string.aod_notification_title))
            .setContentText(getString(R.string.aod_notification_text))
            .setContentIntent(openStudioIntent)
            .setOngoing(true)
            .setSilent(latestConfig.behavior.silentNotification)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .addAction(0, "Launch AOD", previewIntent)
            .addAction(0, "Pause", stopIntent)
            .build()
    }

    override fun onDestroy() {
        cancelFullScreenTriggerNotification()
        runCatching { unregisterReceiver(screenReceiver) }
        AodServiceStateBus.setRunning(false)
        scope.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        private const val CHANNEL_ID = "eclipse_aod_monitor_channel"
        private const val TRIGGER_CHANNEL_ID = "eclipse_aod_trigger_channel"
        private const val NOTIFICATION_ID = 10042
        private const val TRIGGER_NOTIFICATION_ID = 10043
        const val ACTION_STOP_SERVICE = "com.example.aod.STOP_SERVICE"
        const val ACTION_DISMISS_AOD = "com.example.aod.DISMISS_AOD"

        fun start(context: Context) {
            val intent = Intent(context, AodMonitorService::class.java)
            ContextCompat.startForegroundService(context, intent)
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, AodMonitorService::class.java))
        }
    }
}
