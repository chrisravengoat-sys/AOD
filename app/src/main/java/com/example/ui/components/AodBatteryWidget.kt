package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BatteryTelemetry
import com.example.model.BatteryColorMode
import com.example.model.BatteryConfig
import com.example.model.BatteryFillStyle
import com.example.model.BatteryStylePreset
import com.example.model.ChargingAnimStyle
import com.example.model.ClockConfig
import kotlin.math.sin

@Composable
fun AodBatteryWidget(
    config: BatteryConfig,
    clockConfig: ClockConfig,
    telemetry: BatteryTelemetry,
    modifier: Modifier = Modifier
) {
    if (!config.showBattery) return
    if (config.hideWhenFull && telemetry.levelPercent >= 100) return
    if (config.showOnlyWhenCharging && !telemetry.isCharging) return

    val level = telemetry.levelPercent.coerceIn(0, 100)
    val accentColor = when (config.colorMode) {
        BatteryColorMode.SOLID -> Color(config.normalColor)
        BatteryColorMode.MATCH_CLOCK -> Color(clockConfig.secondaryColor)
        BatteryColorMode.DYNAMIC -> when {
            telemetry.isCharging -> Color(config.chargingColor)
            level <= config.lowThreshold -> Color(config.lowColor)
            level <= 50 -> Color(config.mediumColor)
            else -> Color(config.normalColor)
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "battery_anim")
    val animPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "battery_phase"
    )

    val pulseAlpha = when {
        telemetry.isCharging && config.chargingAnimStyle == ChargingAnimStyle.PULSE_GLOW ->
            0.7f + 0.3f * sin(animPhase * 2f * Math.PI.toFloat())
        !telemetry.isCharging && config.lowBatteryPulse && level <= config.lowThreshold ->
            0.45f + 0.55f * sin(animPhase * 2f * Math.PI.toFloat())
        else -> 1f
    }

    val font = if (config.matchClockFont) clockConfig.fontFamily.fontFamily else config.fontFamily.fontFamily
    val pctText = if (config.showPercentSign) "$level%" else "$level"
    val textStyle = TextStyle(
        fontFamily = font,
        fontSize = config.fontSizeSp.sp,
        fontWeight = FontWeight(config.fontWeight.weight),
        letterSpacing = config.letterSpacingSp.sp,
        color = accentColor,
        shadow = if (config.glowEnabled) {
            Shadow(
                color = Color(config.glowColor).copy(alpha = 0.7f),
                blurRadius = config.glowRadiusDp * 2f
            )
        } else null
    )

    val containerMod = modifier
        .graphicsLayer {
            scaleX = config.scale
            scaleY = config.scale
        }
        .alpha((config.opacity * pulseAlpha).coerceIn(0.05f, 1f))
        .then(
            if (config.pillEnabled && config.style != BatteryStylePreset.MINIMAL_TEXT) {
                Modifier
                    .clip(RoundedCornerShape(config.pillCornerRadiusDp.dp))
                    .background(Color(0xFF0A0F1A).copy(alpha = 0.72f))
                    .then(
                        if (config.pillBorderEnabled) {
                            Modifier.border(
                                width = 1.dp,
                                color = accentColor.copy(alpha = 0.35f),
                                shape = RoundedCornerShape(config.pillCornerRadiusDp.dp)
                            )
                        } else Modifier
                    )
                    .padding(horizontal = 14.dp, vertical = 7.dp)
            } else Modifier
        )

    Column(
        modifier = containerMod,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        when (config.style) {
            BatteryStylePreset.MINIMAL_TEXT, BatteryStylePreset.PILL_BADGE -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (config.showIcon) {
                        BatteryCellGraphic(
                            level = level,
                            isCharging = telemetry.isCharging,
                            accentColor = accentColor,
                            horizontal = config.iconHorizontal,
                            fillStyle = config.fillStyle,
                            cornerRadiusDp = config.iconCornerRadiusDp,
                            animPhase = animPhase,
                            chargingAnim = config.chargingAnimStyle
                        )
                    }
                    Text(text = pctText, style = textStyle)
                    if (telemetry.isCharging && config.showChargingBolt) {
                        Icon(
                            imageVector = Icons.Rounded.Bolt,
                            contentDescription = "Charging",
                            tint = accentColor,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            BatteryStylePreset.CLASSIC_HORIZONTAL, BatteryStylePreset.VERTICAL_ICON -> {
                val horizontal = config.style == BatteryStylePreset.CLASSIC_HORIZONTAL
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BatteryCellGraphic(
                        level = level,
                        isCharging = telemetry.isCharging,
                        accentColor = accentColor,
                        horizontal = horizontal,
                        fillStyle = config.fillStyle,
                        cornerRadiusDp = config.iconCornerRadiusDp,
                        animPhase = animPhase,
                        chargingAnim = config.chargingAnimStyle
                    )
                    Text(text = pctText, style = textStyle)
                }
            }

            BatteryStylePreset.INSIDE_ICON -> {
                Box(
                    modifier = Modifier
                        .width(56.dp)
                        .height(26.dp)
                        .clip(RoundedCornerShape(config.iconCornerRadiusDp.dp))
                        .border(1.5.dp, accentColor.copy(alpha = 0.7f), RoundedCornerShape(config.iconCornerRadiusDp.dp))
                        .background(Color.Black.copy(alpha = 0.6f)),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .width((56f * (level / 100f)).dp)
                            .height(26.dp)
                            .background(accentColor.copy(alpha = 0.35f))
                    )
                    Text(
                        text = pctText,
                        style = textStyle.copy(fontSize = (config.fontSizeSp * 0.85f).coerceAtLeast(10f).sp)
                    )
                }
            }

            BatteryStylePreset.CIRCULAR_RING -> {
                val ringSize = 58.dp
                Box(modifier = Modifier.size(ringSize), contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.size(ringSize)) {
                        val stroke = config.ringThicknessDp.dp.toPx()
                        drawArc(
                            color = accentColor.copy(alpha = config.ringTrackOpacity),
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(stroke)
                        )
                        val start = if (telemetry.isCharging && config.chargingAnimStyle == ChargingAnimStyle.ROTATING_RING) {
                            -90f + animPhase * 360f
                        } else -90f
                        drawArc(
                            color = accentColor,
                            startAngle = start,
                            sweepAngle = (level / 100f) * 360f,
                            useCenter = false,
                            style = Stroke(stroke, cap = StrokeCap.Round)
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = pctText,
                            style = textStyle.copy(fontSize = (config.fontSizeSp * 0.88f).coerceAtLeast(11f).sp)
                        )
                    }
                }
            }

            BatteryStylePreset.HALF_ARC -> {
                Box(modifier = Modifier.width(86.dp).height(48.dp), contentAlignment = Alignment.BottomCenter) {
                    Canvas(modifier = Modifier.width(86.dp).height(48.dp)) {
                        val stroke = config.ringThicknessDp.dp.toPx()
                        drawArc(
                            color = accentColor.copy(alpha = config.ringTrackOpacity),
                            startAngle = 180f,
                            sweepAngle = 180f,
                            useCenter = false,
                            size = Size(size.width, size.height * 1.85f),
                            style = Stroke(stroke, cap = StrokeCap.Round)
                        )
                        drawArc(
                            color = accentColor,
                            startAngle = 180f,
                            sweepAngle = (level / 100f) * 180f,
                            useCenter = false,
                            size = Size(size.width, size.height * 1.85f),
                            style = Stroke(stroke, cap = StrokeCap.Round)
                        )
                    }
                    Text(
                        text = pctText,
                        style = textStyle.copy(fontSize = (config.fontSizeSp * 0.9f).sp)
                    )
                }
            }

            BatteryStylePreset.SEGMENTED_BARS -> {
                val segments = if (config.fillStyle == BatteryFillStyle.SEGMENTS_4) 4 else 10
                val filledCount = ((level / 100f) * segments).toInt().coerceIn(0, segments)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        for (i in 0 until segments) {
                            Box(
                                modifier = Modifier
                                    .width(if (segments == 4) 10.dp else 5.dp)
                                    .height(14.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(if (i < filledCount) accentColor else accentColor.copy(alpha = 0.18f))
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = pctText, style = textStyle)
                }
            }

            BatteryStylePreset.LIGHTNING_BAR -> {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (config.showChargingBolt) {
                            Icon(
                                imageVector = Icons.Rounded.Bolt,
                                contentDescription = "Power",
                                tint = accentColor,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Text(text = pctText, style = textStyle)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .width(108.dp)
                            .height(5.dp)
                            .clip(RoundedCornerShape(50))
                            .background(accentColor.copy(alpha = 0.2f))
                    ) {
                        Box(
                            modifier = Modifier
                                .width((108f * (level / 100f)).dp)
                                .height(5.dp)
                                .clip(RoundedCornerShape(50))
                                .background(Brush.horizontalGradient(listOf(accentColor.copy(alpha = 0.65f), accentColor)))
                        )
                    }
                }
            }

            BatteryStylePreset.DETAILED_STATS -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BatteryCellGraphic(
                        level = level,
                        isCharging = telemetry.isCharging,
                        accentColor = accentColor,
                        horizontal = true,
                        fillStyle = config.fillStyle,
                        cornerRadiusDp = config.iconCornerRadiusDp,
                        animPhase = animPhase,
                        chargingAnim = config.chargingAnimStyle
                    )
                    Text(text = pctText, style = textStyle)
                    Text(
                        text = telemetry.chargeSourceLabel.uppercase(),
                        fontFamily = font,
                        fontSize = 10.sp,
                        color = accentColor.copy(alpha = 0.78f)
                    )
                }
            }
        }

        // Optional charging label, temperature, and voltage telemetry
        val telemetryParts = buildList {
            if (telemetry.isCharging && config.showChargingLabel && config.style != BatteryStylePreset.DETAILED_STATS) {
                add(telemetry.chargeSourceLabel)
            }
            if (config.showTemperature) {
                val tempStr = if (config.temperatureCelsius) {
                    "${"%.1f".format(telemetry.temperatureCelsius)}°C"
                } else {
                    val f = telemetry.temperatureCelsius * 9f / 5f + 32f
                    "${"%.0f".format(f)}°F"
                }
                add(tempStr)
            }
            if (config.showVoltage) {
                add("${"%.2f".format(telemetry.voltageVolts)}V")
            }
        }
        if (telemetryParts.isNotEmpty()) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = telemetryParts.joinToString(" • "),
                fontFamily = font,
                fontSize = 10.sp,
                color = accentColor.copy(alpha = 0.75f),
                letterSpacing = 0.8.sp
            )
        }
    }
}

@Composable
private fun BatteryCellGraphic(
    level: Int,
    isCharging: Boolean,
    accentColor: Color,
    horizontal: Boolean,
    fillStyle: BatteryFillStyle,
    cornerRadiusDp: Float,
    animPhase: Float,
    chargingAnim: ChargingAnimStyle
) {
    val w = if (horizontal) 28.dp else 16.dp
    val h = if (horizontal) 14.dp else 26.dp
    val effectiveFill = if (isCharging && chargingAnim == ChargingAnimStyle.RISING_FILL) {
        ((level / 100f) * 0.6f + 0.4f * animPhase).coerceIn(0.1f, 1f)
    } else {
        (level / 100f).coerceIn(0.04f, 1f)
    }

    Canvas(modifier = Modifier.size(w, h)) {
        val r = cornerRadiusDp.dp.toPx().coerceAtMost(size.minDimension / 2f)
        if (horizontal) {
            val bodyW = size.width - 3.dp.toPx()
            drawRoundRect(
                color = accentColor.copy(alpha = 0.85f),
                topLeft = Offset.Zero,
                size = Size(bodyW, size.height),
                cornerRadius = CornerRadius(r, r),
                style = Stroke(1.5.dp.toPx())
            )
            // Positive terminal nub
            drawRoundRect(
                color = accentColor.copy(alpha = 0.7f),
                topLeft = Offset(bodyW + 1.dp.toPx(), size.height * 0.28f),
                size = Size(2.dp.toPx(), size.height * 0.44f),
                cornerRadius = CornerRadius(1.dp.toPx(), 1.dp.toPx())
            )
            val pad = 2.5.dp.toPx()
            val innerW = (bodyW - pad * 2f) * effectiveFill
            val innerH = size.height - pad * 2f
            if (fillStyle == BatteryFillStyle.SEGMENTS_4) {
                val segW = (bodyW - pad * 5f) / 4f
                val active = (effectiveFill * 4f).toInt().coerceIn(1, 4)
                for (i in 0 until active) {
                    drawRoundRect(
                        color = accentColor,
                        topLeft = Offset(pad + i * (segW + pad), pad),
                        size = Size(segW, innerH),
                        cornerRadius = CornerRadius(1.dp.toPx(), 1.dp.toPx())
                    )
                }
            } else {
                drawRoundRect(
                    color = accentColor,
                    topLeft = Offset(pad, pad),
                    size = Size(innerW.coerceAtLeast(2f), innerH),
                    cornerRadius = CornerRadius((r - 1.dp.toPx()).coerceAtLeast(1f))
                )
            }
        } else {
            val bodyH = size.height - 3.dp.toPx()
            drawRoundRect(
                color = accentColor.copy(alpha = 0.85f),
                topLeft = Offset(0f, 3.dp.toPx()),
                size = Size(size.width, bodyH),
                cornerRadius = CornerRadius(r, r),
                style = Stroke(1.5.dp.toPx())
            )
            drawRoundRect(
                color = accentColor.copy(alpha = 0.7f),
                topLeft = Offset(size.width * 0.28f, 0f),
                size = Size(size.width * 0.44f, 2.dp.toPx()),
                cornerRadius = CornerRadius(1.dp.toPx(), 1.dp.toPx())
            )
            val pad = 2.5.dp.toPx()
            val innerH = (bodyH - pad * 2f) * effectiveFill
            val innerW = size.width - pad * 2f
            drawRoundRect(
                color = accentColor,
                topLeft = Offset(pad, size.height - pad - innerH),
                size = Size(innerW, innerH.coerceAtLeast(2f)),
                cornerRadius = CornerRadius((r - 1.dp.toPx()).coerceAtLeast(1f))
            )
        }
    }
}
