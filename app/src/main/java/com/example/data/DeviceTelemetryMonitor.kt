package com.example.data

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.BatteryManager
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlin.math.sqrt

data class BatteryTelemetry(
    val levelPercent: Int = 85,
    val isCharging: Boolean = false,
    val chargeSourceLabel: String = "Battery",
    val temperatureCelsius: Float = 29.0f,
    val voltageVolts: Float = 4.12f,
    val healthLabel: String = "Good"
)

object DeviceTelemetryMonitor {

    fun readBatterySnapshot(context: Context): BatteryTelemetry {
        val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        return parseBatteryIntent(intent)
    }

    fun observeBattery(context: Context): Flow<BatteryTelemetry> = callbackFlow {
        val appContext = context.applicationContext
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                trySend(parseBatteryIntent(intent))
            }
        }
        val initial = appContext.registerReceiver(receiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        trySend(parseBatteryIntent(initial))
        awaitClose {
            runCatching { appContext.unregisterReceiver(receiver) }
        }
    }.distinctUntilChanged()

    private fun parseBatteryIntent(intent: Intent?): BatteryTelemetry {
        if (intent == null) return BatteryTelemetry()
        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100).coerceAtLeast(1)
        val pct = if (level >= 0) ((level * 100f) / scale).toInt().coerceIn(0, 100) else 85

        val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL

        val plugged = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0)
        val chargeSource = when {
            status == BatteryManager.BATTERY_STATUS_FULL -> "Full"
            plugged == BatteryManager.BATTERY_PLUGGED_AC -> "Fast AC"
            plugged == BatteryManager.BATTERY_PLUGGED_USB -> "USB"
            plugged == BatteryManager.BATTERY_PLUGGED_WIRELESS -> "Wireless"
            else -> "Discharging"
        }

        val tempTenths = intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 290)
        val tempC = tempTenths / 10f

        val voltageMv = intent.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 4120)
        val voltageV = voltageMv / 1000f

        val health = when (intent.getIntExtra(BatteryManager.EXTRA_HEALTH, BatteryManager.BATTERY_HEALTH_GOOD)) {
            BatteryManager.BATTERY_HEALTH_GOOD -> "Good"
            BatteryManager.BATTERY_HEALTH_OVERHEAT -> "Warm"
            BatteryManager.BATTERY_HEALTH_COLD -> "Cold"
            else -> "Nominal"
        }

        return BatteryTelemetry(
            levelPercent = pct,
            isCharging = isCharging,
            chargeSourceLabel = chargeSource,
            temperatureCelsius = tempC,
            voltageVolts = voltageV,
            healthLabel = health
        )
    }

    fun observePocketProximity(context: Context): Flow<Boolean> = callbackFlow {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val proximitySensor = sensorManager?.getDefaultSensor(Sensor.TYPE_PROXIMITY)
        if (sensorManager == null || proximitySensor == null) {
            trySend(false)
            awaitClose { }
            return@callbackFlow
        }

        val threshold = proximitySensor.maximumRange.coerceAtMost(5f)
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val distance = event.values.firstOrNull() ?: threshold
                trySend(distance < threshold)
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        sensorManager.registerListener(listener, proximitySensor, SensorManager.SENSOR_DELAY_NORMAL)
        trySend(false)
        awaitClose {
            sensorManager.unregisterListener(listener)
        }
    }.distinctUntilChanged()

    fun observeSignificantMotionNudge(context: Context): Flow<Long> = callbackFlow {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val accel = sensorManager?.getDefaultSensor(Sensor.TYPE_LINEAR_ACCELERATION)
        if (sensorManager == null || accel == null) {
            awaitClose { }
            return@callbackFlow
        }

        var lastEmit = 0L
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val x = event.values[0]
                val y = event.values[1]
                val z = event.values[2]
                val magnitude = sqrt(x * x + y * y + z * z)
                val now = System.currentTimeMillis()
                if (magnitude > 2.4f && now - lastEmit > 1500L) {
                    lastEmit = now
                    trySend(now)
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        sensorManager.registerListener(listener, accel, SensorManager.SENSOR_DELAY_UI)
        awaitClose {
            sensorManager.unregisterListener(listener)
        }
    }
}
