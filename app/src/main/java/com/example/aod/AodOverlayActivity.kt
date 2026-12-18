package com.example.aod

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ActivityInfo
import android.os.Build
import android.os.Bundle
import android.view.HapticFeedbackConstants
import android.view.KeyEvent
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AodPreferencesRepository
import com.example.data.BatteryTelemetry
import com.example.data.DeviceTelemetryMonitor
import com.example.model.AodConfig
import com.example.model.BrightnessMode
import com.example.model.DismissGesture
import com.example.model.OrientationLock
import com.example.ui.components.AodCanvas
import com.example.ui.theme.EclipseAodTheme
import kotlinx.coroutines.delay
import java.util.Calendar

class AodOverlayActivity : ComponentActivity() {

    private var latestConfig: AodConfig = AodConfig()

    private val dismissReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == AodMonitorService.ACTION_DISMISS_AOD) {
                finishAndRemove()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        configureLockScreenWindow()

        ContextCompat.registerReceiver(
            this,
            dismissReceiver,
            IntentFilter(AodMonitorService.ACTION_DISMISS_AOD),
            ContextCompat.RECEIVER_NOT_EXPORTED
        )

        val repo = AodPreferencesRepository.getInstance(this)

        setContent {
            val config by repo.configFlow.collectAsStateWithLifecycle(initialValue = AodConfig())
            val battery by DeviceTelemetryMonitor.observeBattery(this)
                .collectAsStateWithLifecycle(initialValue = BatteryTelemetry())
            val isInPocket by DeviceTelemetryMonitor.observePocketProximity(this)
                .collectAsStateWithLifecycle(initialValue = false)

            latestConfig = config

            val view = LocalView.current
            var temporarilyBrightened by remember { mutableStateOf(false) }
            var timerResetToken by remember { mutableIntStateOf(0) }
            val durationSeconds = config.behavior.duration.seconds
            var remainingSec by remember(durationSeconds, timerResetToken) {
                mutableStateOf(durationSeconds)
            }
            var entered by remember { mutableStateOf(false) }

            LaunchedEffect(Unit) {
                entered = true
            }

            // Motion to reset/wake timer if enabled
            LaunchedEffect(config.behavior.motionToWake) {
                if (config.behavior.motionToWake) {
                    DeviceTelemetryMonitor.observeSignificantMotionNudge(this@AodOverlayActivity).collect {
                        timerResetToken++
                        temporarilyBrightened = true
                    }
                }
            }

            // Apply orientation & immersive bars & brightness
            LaunchedEffect(
                config.behavior.orientationLock,
                config.behavior.immersiveSticky,
                config.behavior.brightnessMode,
                config.behavior.manualBrightness,
                config.behavior.nightDimEnabled,
                temporarilyBrightened
            ) {
                requestedOrientation = when (config.behavior.orientationLock) {
                    OrientationLock.PORTRAIT -> ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                    OrientationLock.LANDSCAPE -> ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
                    OrientationLock.AUTO -> ActivityInfo.SCREEN_ORIENTATION_SENSOR
                }
                applyImmersiveMode(config.behavior.immersiveSticky)
                applyBrightness(config, temporarilyBrightened)
            }

            LaunchedEffect(temporarilyBrightened) {
                if (temporarilyBrightened) {
                    delay(3500L)
                    temporarilyBrightened = false
                }
            }

            // Duration countdown (5s, 15s, 30s, or Never)
            LaunchedEffect(durationSeconds, timerResetToken) {
                if (durationSeconds == null) {
                    remainingSec = null
                    return@LaunchedEffect
                }
                var sec = durationSeconds
                remainingSec = sec
                while (sec > 0) {
                    delay(1000L)
                    sec--
                    remainingSec = sec
                }
                finishAndRemove()
            }

            val pocketBlanked = config.behavior.pocketDetection && isInPocket
            val timeoutFade = if (
                config.behavior.fadeWarningBeforeTimeout &&
                remainingSec != null &&
                (remainingSec ?: 10) <= 2
            ) 0.25f else 1f

            val targetAlpha = when {
                !entered -> 0f
                pocketBlanked -> 0f
                else -> timeoutFade
            }
            val animatedDim by animateFloatAsState(
                targetValue = targetAlpha,
                animationSpec = tween(durationMillis = config.media.fadeInMs.coerceIn(100, 2000)),
                label = "aod_dim"
            )

            var dragSum by remember { mutableFloatStateOf(0f) }

            val dismissAction: () -> Unit = {
                if (config.behavior.hapticFeedback) {
                    view.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
                }
                finishAndRemove()
            }

            EclipseAodTheme {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black)
                        .pointerInput(config.behavior.dismissGesture, config.behavior.tapToBrighten) {
                            detectTapGestures(
                                onTap = {
                                    if (config.behavior.dismissGesture == DismissGesture.SINGLE_TAP) {
                                        dismissAction()
                                    } else if (config.behavior.tapToBrighten) {
                                        temporarilyBrightened = true
                                    }
                                },
                                onDoubleTap = {
                                    if (config.behavior.dismissGesture == DismissGesture.DOUBLE_TAP) {
                                        dismissAction()
                                    }
                                },
                                onLongPress = {
                                    if (config.behavior.dismissGesture == DismissGesture.LONG_PRESS) {
                                        dismissAction()
                                    }
                                }
                            )
                        }
                        .pointerInput(config.behavior.dismissGesture) {
                            if (config.behavior.dismissGesture == DismissGesture.SWIPE_UP) {
                                detectVerticalDragGestures(
                                    onDragStart = { dragSum = 0f },
                                    onVerticalDrag = { _, dragAmount ->
                                        dragSum += dragAmount
                                        if (dragSum < -110f) {
                                            dismissAction()
                                        }
                                    }
                                )
                            }
                        }
                ) {
                    AodCanvas(
                        config = config,
                        telemetry = battery,
                        isLiveAodScreen = true,
                        dimFactor = animatedDim,
                        remainingSeconds = remainingSec
                    )
                }
            }
        }
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (latestConfig.behavior.volumeButtonsDismiss &&
            (keyCode == KeyEvent.KEYCODE_VOLUME_UP || keyCode == KeyEvent.KEYCODE_VOLUME_DOWN)
        ) {
            finishAndRemove()
            return true
        }
        return super.onKeyDown(keyCode, event)
    }

    @Suppress("DEPRECATION")
    private fun configureLockScreenWindow() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
            )
        }
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }

    private fun applyImmersiveMode(immersive: Boolean) {
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        if (immersive) {
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            controller.hide(WindowInsetsCompat.Type.systemBars())
        } else {
            controller.show(WindowInsetsCompat.Type.systemBars())
        }
    }

    private fun applyBrightness(config: AodConfig, temporarilyBrightened: Boolean) {
        val b = config.behavior
        val lp = window.attributes
        val target = when {
            temporarilyBrightened -> 0.72f
            b.nightDimEnabled && isWithinHours(b.nightDimStartHour, b.nightDimEndHour) ->
                b.nightDimBrightness.coerceIn(0.03f, 0.6f)
            b.brightnessMode == BrightnessMode.MANUAL -> b.manualBrightness.coerceIn(0.03f, 1f)
            b.brightnessMode == BrightnessMode.ULTRA_LOW -> 0.08f
            else -> 0.30f
        }
        lp.screenBrightness = target
        window.attributes = lp
    }

    private fun isWithinHours(start: Int, end: Int): Boolean {
        val h = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return if (start <= end) h in start..end else (h >= start || h <= end)
    }

    private fun finishAndRemove() {
        window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        finish()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            overrideActivityTransition(OVERRIDE_TRANSITION_CLOSE, 0, android.R.anim.fade_out)
        } else {
            @Suppress("DEPRECATION")
            overridePendingTransition(0, android.R.anim.fade_out)
        }
    }

    override fun onDestroy() {
        runCatching { unregisterReceiver(dismissReceiver) }
        super.onDestroy()
    }
}
