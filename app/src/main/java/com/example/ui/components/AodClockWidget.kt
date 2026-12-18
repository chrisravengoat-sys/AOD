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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AnalogDialStyle
import com.example.model.AnalogHandStyle
import com.example.model.AodFontWeightOption
import com.example.model.ClockColorMode
import com.example.model.ClockConfig
import com.example.model.ClockStylePreset
import com.example.model.DatePosition
import com.example.model.SecondsStyle
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

@Composable
fun AodClockWidget(
    config: ClockConfig,
    modifier: Modifier = Modifier
) {
    if (!config.showClock) return

    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(config.showSeconds, config.analogSmoothSweep, config.style) {
        val interval = when {
            config.analogSmoothSweep && isAnalogStyle(config.style) -> 50L
            config.showSeconds || config.blinkingColon || config.style == ClockStylePreset.BINARY_DOTS -> 500L
            else -> 1000L
        }
        while (true) {
            nowMs = System.currentTimeMillis()
            delay(interval)
        }
    }

    val calendar = remember(nowMs) { Calendar.getInstance().apply { timeInMillis = nowMs } }
    val rawHour24 = calendar.get(Calendar.HOUR_OF_DAY)
    val rawHour12 = calendar.get(Calendar.HOUR).let { if (it == 0) 12 else it }
    val displayHour = if (config.use24Hour) rawHour24 else rawHour12
    val hourStr = if (config.leadingZero) displayHour.toString().padStart(2, '0') else displayHour.toString()
    val minute = calendar.get(Calendar.MINUTE)
    val minStr = minute.toString().padStart(2, '0')
    val second = calendar.get(Calendar.SECOND)
    val secStr = second.toString().padStart(2, '0')
    val millis = calendar.get(Calendar.MILLISECOND)
    val amPm = if (rawHour24 < 12) "AM" else "PM"

    val dateFormatter = remember(config.dateFormat) {
        SimpleDateFormat(config.dateFormat.pattern, Locale.getDefault())
    }
    val dateString = remember(nowMs / 60000L, config.dateFormat, config.dateUppercase) {
        val formatted = dateFormatter.format(Date(nowMs))
        if (config.dateUppercase) formatted.uppercase(Locale.getDefault()) else formatted
    }

    val colonVisible = !config.blinkingColon || (millis < 550)
    val primaryColor = Color(config.primaryColor)
    val secondaryColor = Color(config.secondaryColor)
    val glowColor = Color(config.glowColor)

    val textBrush = remember(config.colorMode, primaryColor, secondaryColor) {
        when (config.colorMode) {
            ClockColorMode.SOLID -> Brush.linearGradient(listOf(primaryColor, primaryColor))
            ClockColorMode.GRADIENT_VERTICAL -> Brush.verticalGradient(listOf(primaryColor, secondaryColor))
            ClockColorMode.GRADIENT_HORIZONTAL -> Brush.horizontalGradient(listOf(primaryColor, secondaryColor))
            ClockColorMode.DUAL_TONE -> Brush.linearGradient(listOf(primaryColor, primaryColor))
            ClockColorMode.AURORA -> Brush.horizontalGradient(
                listOf(primaryColor, secondaryColor, Color(0xFFF472B6), primaryColor)
            )
        }
    }

    val baseShadow = if (config.glowEnabled) {
        Shadow(
            color = glowColor.copy(alpha = 0.7f),
            offset = Offset.Zero,
            blurRadius = config.glowRadiusDp * 2.4f
        )
    } else null

    val fontFeature = if (config.tabularNumerals) "tnum" else null

    val containerModifier = modifier
        .graphicsLayer {
            scaleX = config.scale
            scaleY = config.scale
            rotationZ = config.rotationDegrees
        }
        .alpha(config.opacity.coerceIn(0.05f, 1f))
        .then(
            if (config.pillEnabled) {
                Modifier
                    .clip(RoundedCornerShape(config.pillCornerRadiusDp.dp))
                    .background(Color(config.pillColor).copy(alpha = config.pillOpacity))
                    .then(
                        if (config.pillBorderEnabled) {
                            Modifier.border(
                                width = 1.dp,
                                color = primaryColor.copy(alpha = 0.25f),
                                shape = RoundedCornerShape(config.pillCornerRadiusDp.dp)
                            )
                        } else Modifier
                    )
                    .padding(horizontal = 22.dp, vertical = 14.dp)
            } else Modifier
        )

    Column(
        modifier = containerModifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (config.showDate && config.datePosition == DatePosition.ABOVE) {
            DateBadge(config = config, dateString = dateString)
            Spacer(modifier = Modifier.height(6.dp))
        }

        when (config.style) {
            ClockStylePreset.MINIMAL_DIGITAL,
            ClockStylePreset.EDITORIAL_SERIF,
            ClockStylePreset.NEON_OUTLINE -> {
                DigitalClockRow(
                    config = config,
                    hourStr = hourStr,
                    minStr = minStr,
                    secStr = secStr,
                    second = second,
                    amPm = amPm,
                    colonVisible = colonVisible,
                    textBrush = textBrush,
                    primaryColor = primaryColor,
                    secondaryColor = secondaryColor,
                    shadow = baseShadow,
                    fontFeature = fontFeature,
                    forceOutline = config.style == ClockStylePreset.NEON_OUTLINE || config.outlineMode,
                    dateInline = if (config.showDate && config.datePosition == DatePosition.INLINE) dateString else null
                )
            }

            ClockStylePreset.SPLIT_WEIGHT -> {
                DigitalClockRow(
                    config = config.copy(splitHourMinuteWeight = true),
                    hourStr = hourStr,
                    minStr = minStr,
                    secStr = secStr,
                    second = second,
                    amPm = amPm,
                    colonVisible = colonVisible,
                    textBrush = textBrush,
                    primaryColor = primaryColor,
                    secondaryColor = secondaryColor,
                    shadow = baseShadow,
                    fontFeature = fontFeature,
                    forceOutline = config.outlineMode,
                    dateInline = if (config.showDate && config.datePosition == DatePosition.INLINE) dateString else null
                )
            }

            ClockStylePreset.STACKED_BOLD -> {
                StackedClockView(
                    config = config,
                    hourStr = hourStr,
                    minStr = minStr,
                    secStr = secStr,
                    amPm = amPm,
                    textBrush = textBrush,
                    primaryColor = primaryColor,
                    secondaryColor = secondaryColor,
                    shadow = baseShadow,
                    fontFeature = fontFeature
                )
            }

            ClockStylePreset.RETRO_FLIP -> {
                RetroFlipClockView(
                    config = config,
                    hourStr = hourStr,
                    minStr = minStr,
                    secStr = secStr,
                    amPm = amPm,
                    primaryColor = primaryColor,
                    secondaryColor = secondaryColor
                )
            }

            ClockStylePreset.WORD_CLOCK -> {
                WordClockView(
                    config = config,
                    hour24 = rawHour24,
                    minute = minute,
                    primaryColor = primaryColor,
                    secondaryColor = secondaryColor,
                    shadow = baseShadow
                )
            }

            ClockStylePreset.BINARY_DOTS -> {
                BinaryClockView(
                    hour24 = rawHour24,
                    minute = minute,
                    second = second,
                    showSeconds = config.showSeconds,
                    primaryColor = primaryColor,
                    secondaryColor = secondaryColor
                )
            }

            ClockStylePreset.CIRCULAR_ARC -> {
                CircularArcClockView(
                    config = config,
                    hourStr = hourStr,
                    minStr = minStr,
                    second = second,
                    millis = millis,
                    primaryColor = primaryColor,
                    secondaryColor = secondaryColor,
                    textBrush = textBrush
                )
            }

            ClockStylePreset.ANALOG_CLASSIC,
            ClockStylePreset.ANALOG_MINIMAL,
            ClockStylePreset.ANALOG_SKELETON -> {
                AnalogClockView(
                    config = config,
                    hour = rawHour12,
                    minute = minute,
                    second = second,
                    millis = millis,
                    primaryColor = primaryColor,
                    secondaryColor = secondaryColor
                )
            }
        }

        if (config.showDate && config.datePosition == DatePosition.BELOW) {
            Spacer(modifier = Modifier.height(6.dp))
            DateBadge(config = config, dateString = dateString)
        }

        if (config.showSignature && config.signatureText.isNotBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = config.signatureText,
                style = TextStyle(
                    fontFamily = config.dateFontFamily.fontFamily,
                    fontSize = config.signatureFontSizeSp.sp,
                    letterSpacing = 2.sp,
                    color = Color(config.signatureColor),
                    fontWeight = FontWeight.Medium
                ),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun DigitalClockRow(
    config: ClockConfig,
    hourStr: String,
    minStr: String,
    secStr: String,
    second: Int,
    amPm: String,
    colonVisible: Boolean,
    textBrush: Brush,
    primaryColor: Color,
    secondaryColor: Color,
    shadow: Shadow?,
    fontFeature: String?,
    forceOutline: Boolean,
    dateInline: String?
) {
    val hourWeight = if (config.splitHourMinuteWeight) FontWeight(config.hourWeight.weight) else FontWeight(config.fontWeight.weight)
    val minWeight = if (config.splitHourMinuteWeight) FontWeight(config.minuteWeight.weight) else FontWeight(config.fontWeight.weight)
    val minColor = if (config.colorMode == ClockColorMode.DUAL_TONE) secondaryColor else primaryColor

    val baseStyle = TextStyle(
        fontFamily = config.fontFamily.fontFamily,
        fontSize = config.fontSizeSp.sp,
        letterSpacing = config.letterSpacingSp.sp,
        fontFeatureSettings = fontFeature,
        shadow = shadow
    )

    val hourStyle = if (forceOutline) {
        baseStyle.copy(
            fontWeight = hourWeight,
            color = primaryColor,
            drawStyle = Stroke(width = config.outlineWidthDp * 2.2f)
        )
    } else if (config.colorMode == ClockColorMode.DUAL_TONE) {
        baseStyle.copy(fontWeight = hourWeight, color = primaryColor)
    } else {
        baseStyle.copy(fontWeight = hourWeight, brush = textBrush)
    }

    val minStyle = if (forceOutline) {
        baseStyle.copy(
            fontWeight = minWeight,
            color = minColor,
            drawStyle = Stroke(width = config.outlineWidthDp * 2.2f)
        )
    } else if (config.colorMode == ClockColorMode.DUAL_TONE) {
        baseStyle.copy(fontWeight = minWeight, color = minColor)
    } else {
        baseStyle.copy(fontWeight = minWeight, brush = textBrush)
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Text(text = hourStr, style = hourStyle)
        if (config.separatorStyle.glyph.isNotEmpty()) {
            Text(
                text = config.separatorStyle.glyph,
                style = hourStyle.copy(fontWeight = FontWeight.Light),
                modifier = Modifier
                    .padding(horizontal = 2.dp)
                    .alpha(if (colonVisible) 0.95f else 0.18f)
            )
        }
        Text(text = minStr, style = minStyle)

        if (config.showSeconds) {
            Spacer(modifier = Modifier.width(6.dp))
            when (config.secondsStyle) {
                SecondsStyle.INLINE -> Text(
                    text = secStr,
                    style = minStyle.copy(fontSize = (config.fontSizeSp * 0.55f).sp),
                    modifier = Modifier.align(Alignment.Bottom).padding(bottom = 8.dp)
                )
                SecondsStyle.SUPERSCRIPT -> Text(
                    text = secStr,
                    style = minStyle.copy(fontSize = (config.fontSizeSp * 0.36f).sp),
                    modifier = Modifier.align(Alignment.Top).padding(top = 8.dp)
                )
                SecondsStyle.SUBSCRIPT -> Text(
                    text = secStr,
                    style = minStyle.copy(fontSize = (config.fontSizeSp * 0.36f).sp),
                    modifier = Modifier.align(Alignment.Bottom).padding(bottom = 6.dp)
                )
                SecondsStyle.RING -> {
                    Box(modifier = Modifier.size(28.dp), contentAlignment = Alignment.Center) {
                        Canvas(modifier = Modifier.size(28.dp)) {
                            drawArc(
                                color = secondaryColor.copy(alpha = 0.25f),
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                style = Stroke(2.5.dp.toPx())
                            )
                            drawArc(
                                color = secondaryColor,
                                startAngle = -90f,
                                sweepAngle = (second / 60f) * 360f,
                                useCenter = false,
                                style = Stroke(2.5.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }
                        Text(
                            text = secStr,
                            fontSize = 9.sp,
                            fontFamily = config.fontFamily.fontFamily,
                            color = primaryColor
                        )
                    }
                }
                SecondsStyle.DOT -> {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(secondaryColor.copy(alpha = if (colonVisible) 1f else 0.25f))
                    )
                }
            }
        }

        if (!config.use24Hour && config.showAmPm) {
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = amPm,
                style = TextStyle(
                    fontFamily = config.fontFamily.fontFamily,
                    fontSize = (config.fontSizeSp * 0.24f).coerceAtLeast(11f).sp,
                    fontWeight = FontWeight.SemiBold,
                    color = secondaryColor.copy(alpha = 0.9f),
                    letterSpacing = 1.sp
                ),
                modifier = Modifier.align(Alignment.Bottom).padding(bottom = 8.dp)
            )
        }

        if (dateInline != null) {
            Spacer(modifier = Modifier.width(12.dp))
            DateBadge(config = config, dateString = dateInline)
        }
    }
}

@Composable
private fun StackedClockView(
    config: ClockConfig,
    hourStr: String,
    minStr: String,
    secStr: String,
    amPm: String,
    textBrush: Brush,
    primaryColor: Color,
    secondaryColor: Color,
    shadow: Shadow?,
    fontFeature: String?
) {
    val lineGap = (config.fontSizeSp * config.lineHeightMultiplier).sp
    val baseHour = TextStyle(
        fontFamily = config.fontFamily.fontFamily,
        fontSize = config.fontSizeSp.sp,
        lineHeight = lineGap,
        fontWeight = FontWeight(config.hourWeight.weight),
        letterSpacing = config.letterSpacingSp.sp,
        fontFeatureSettings = fontFeature,
        shadow = shadow,
        drawStyle = if (config.outlineMode) Stroke(width = config.outlineWidthDp * 2f) else null
    )
    val baseMin = baseHour.copy(fontWeight = FontWeight(config.minuteWeight.weight))
    val hourStyle = if (config.colorMode == ClockColorMode.DUAL_TONE) {
        baseHour.copy(color = primaryColor)
    } else {
        baseHour.copy(brush = textBrush)
    }
    val minStyle = if (config.colorMode == ClockColorMode.DUAL_TONE) {
        baseMin.copy(color = secondaryColor)
    } else {
        baseMin.copy(brush = textBrush)
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = hourStr, style = hourStyle)
        Text(text = minStr, style = minStyle)
        if (config.showSeconds || (!config.use24Hour && config.showAmPm)) {
            Text(
                text = buildString {
                    if (config.showSeconds) append(secStr)
                    if (!config.use24Hour && config.showAmPm) {
                        if (isNotEmpty()) append(" ")
                        append(amPm)
                    }
                },
                fontFamily = config.fontFamily.fontFamily,
                fontSize = 13.sp,
                color = secondaryColor,
                letterSpacing = 2.sp
            )
        }
    }
}

@Composable
private fun RetroFlipClockView(
    config: ClockConfig,
    hourStr: String,
    minStr: String,
    secStr: String,
    amPm: String,
    primaryColor: Color,
    secondaryColor: Color
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        FlipTile(text = hourStr, config = config, color = primaryColor)
        FlipTile(text = minStr, config = config, color = secondaryColor)
        if (config.showSeconds) {
            FlipTile(text = secStr, config = config, color = primaryColor.copy(alpha = 0.8f), compact = true)
        }
        if (!config.use24Hour && config.showAmPm) {
            Text(
                text = amPm,
                fontFamily = config.fontFamily.fontFamily,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = secondaryColor
            )
        }
    }
}

@Composable
private fun FlipTile(text: String, config: ClockConfig, color: Color, compact: Boolean = false) {
    val sizeSp = if (compact) (config.fontSizeSp * 0.45f) else (config.fontSizeSp * 0.72f)
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF121622))
            .border(1.dp, color.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
            .padding(horizontal = if (compact) 10.dp else 14.dp, vertical = if (compact) 8.dp else 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontFamily = config.fontFamily.fontFamily,
            fontSize = sizeSp.sp,
            fontWeight = FontWeight(config.fontWeight.weight),
            color = color
        )
    }
}

@Composable
private fun WordClockView(
    config: ClockConfig,
    hour24: Int,
    minute: Int,
    primaryColor: Color,
    secondaryColor: Color,
    shadow: Shadow?
) {
    val hourWords = listOf(
        "TWELVE", "ONE", "TWO", "THREE", "FOUR", "FIVE", "SIX",
        "SEVEN", "EIGHT", "NINE", "TEN", "ELEVEN"
    )
    val nextHour = (hour24 + 1) % 12
    val currHour = hour24 % 12
    val (topLine, accentLine) = when {
        minute == 0 -> "IT IS" to "${hourWords[currHour]} O'CLOCK"
        minute == 15 -> "QUARTER PAST" to hourWords[currHour]
        minute == 30 -> "HALF PAST" to hourWords[currHour]
        minute == 45 -> "QUARTER TO" to hourWords[nextHour]
        minute < 30 -> "$minute PAST" to hourWords[currHour]
        else -> "${60 - minute} TO" to hourWords[nextHour]
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = topLine,
            style = TextStyle(
                fontFamily = config.fontFamily.fontFamily,
                fontSize = (config.fontSizeSp * 0.34f).coerceAtLeast(14f).sp,
                fontWeight = FontWeight.Light,
                color = secondaryColor,
                letterSpacing = 3.sp,
                shadow = shadow
            )
        )
        Text(
            text = accentLine,
            style = TextStyle(
                fontFamily = config.fontFamily.fontFamily,
                fontSize = (config.fontSizeSp * 0.62f).coerceAtLeast(24f).sp,
                fontWeight = FontWeight(config.fontWeight.weight),
                color = primaryColor,
                letterSpacing = 2.sp,
                shadow = shadow
            ),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun BinaryClockView(
    hour24: Int,
    minute: Int,
    second: Int,
    showSeconds: Boolean,
    primaryColor: Color,
    secondaryColor: Color
) {
    val columns = buildList {
        add(hour24 / 10 to 2)
        add(hour24 % 10 to 4)
        add(minute / 10 to 3)
        add(minute % 10 to 4)
        if (showSeconds) {
            add(second / 10 to 3)
            add(second % 10 to 4)
        }
    }
    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        columns.forEachIndexed { idx, (digit, bits) ->
            val dotColor = if (idx < 2) primaryColor else secondaryColor
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                for (bit in (bits - 1) downTo 0) {
                    val active = ((digit shr bit) and 1) == 1
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(if (active) dotColor else dotColor.copy(alpha = 0.14f))
                    )
                }
            }
        }
    }
}

@Composable
private fun CircularArcClockView(
    config: ClockConfig,
    hourStr: String,
    minStr: String,
    second: Int,
    millis: Int,
    primaryColor: Color,
    secondaryColor: Color,
    textBrush: Brush
) {
    val secFrac = (second + millis / 1000f) / 60f
    Box(modifier = Modifier.size(156.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(156.dp)) {
            val stroke = 4.dp.toPx()
            drawArc(
                color = primaryColor.copy(alpha = 0.15f),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(stroke)
            )
            drawArc(
                brush = Brush.sweepGradient(listOf(primaryColor, secondaryColor, primaryColor)),
                startAngle = -90f,
                sweepAngle = secFrac * 360f,
                useCenter = false,
                style = Stroke(stroke, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$hourStr${config.separatorStyle.glyph}$minStr",
                style = TextStyle(
                    fontFamily = config.fontFamily.fontFamily,
                    fontSize = (config.fontSizeSp * 0.54f).coerceIn(22f, 44f).sp,
                    fontWeight = FontWeight(config.fontWeight.weight),
                    brush = textBrush
                )
            )
            if (config.showSeconds) {
                Text(
                    text = second.toString().padStart(2, '0'),
                    fontFamily = config.fontFamily.fontFamily,
                    fontSize = 12.sp,
                    color = secondaryColor
                )
            }
        }
    }
}

@Composable
private fun AnalogClockView(
    config: ClockConfig,
    hour: Int,
    minute: Int,
    second: Int,
    millis: Int,
    primaryColor: Color,
    secondaryColor: Color
) {
    val isSkeleton = config.style == ClockStylePreset.ANALOG_SKELETON
    val isMinimal = config.style == ClockStylePreset.ANALOG_MINIMAL

    val secVal = if (config.analogSmoothSweep) second + millis / 1000f else second.toFloat()
    val minVal = minute + secVal / 60f
    val hourVal = (hour % 12) + minVal / 60f

    val secDeg = secVal * 6f
    val minDeg = minVal * 6f
    val hourDeg = hourVal * 30f

    Canvas(modifier = Modifier.size(164.dp)) {
        val radius = min(size.width, size.height) / 2f
        val center = Offset(size.width / 2f, size.height / 2f)

        // Outer ring
        drawCircle(
            color = primaryColor.copy(alpha = if (isSkeleton) 0.55f else 0.85f),
            radius = radius - 4.dp.toPx(),
            center = center,
            style = Stroke(width = config.analogRingThicknessDp.dp.toPx())
        )

        if (isSkeleton) {
            drawCircle(
                color = secondaryColor.copy(alpha = 0.25f),
                radius = radius * 0.56f,
                center = center,
                style = Stroke(width = 1.dp.toPx())
            )
        }

        // Dial markers
        val tickCount = when (config.analogDialStyle) {
            AnalogDialStyle.NONE -> 0
            AnalogDialStyle.FULL_TICKS -> 60
            else -> 12
        }
        for (i in 0 until tickCount) {
            val isMajor = tickCount == 12 || i % 5 == 0
            val a = Math.toRadians((i * (360.0 / tickCount)) - 90.0)
            val outerR = radius - 10.dp.toPx()
            val innerR = outerR - (if (isMajor) 10.dp.toPx() else 5.dp.toPx())
            if (config.analogDialStyle == AnalogDialStyle.DOTS) {
                val p = Offset(
                    center.x + cos(a).toFloat() * (radius - 14.dp.toPx()),
                    center.y + sin(a).toFloat() * (radius - 14.dp.toPx())
                )
                drawCircle(
                    color = if (isMajor) primaryColor else primaryColor.copy(alpha = 0.4f),
                    radius = if (isMajor) 2.5.dp.toPx() else 1.5.dp.toPx(),
                    center = p
                )
            } else {
                val p1 = Offset(center.x + cos(a).toFloat() * innerR, center.y + sin(a).toFloat() * innerR)
                val p2 = Offset(center.x + cos(a).toFloat() * outerR, center.y + sin(a).toFloat() * outerR)
                drawLine(
                    color = if (isMajor) primaryColor else primaryColor.copy(alpha = 0.45f),
                    start = p1,
                    end = p2,
                    strokeWidth = if (isMajor) 2.dp.toPx() else 1.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }

        // Hour hand
        rotate(degrees = hourDeg, pivot = center) {
            drawHand(
                style = config.analogHourHandStyle,
                center = center,
                length = radius * 0.50f,
                width = if (isMinimal) 3.dp.toPx() else 5.dp.toPx(),
                color = primaryColor
            )
        }

        // Minute hand
        rotate(degrees = minDeg, pivot = center) {
            drawHand(
                style = config.analogMinuteHandStyle,
                center = center,
                length = radius * 0.74f,
                width = if (isMinimal) 2.dp.toPx() else 3.5.dp.toPx(),
                color = primaryColor.copy(alpha = 0.92f)
            )
        }

        // Second hand
        if (config.analogShowSecondHand) {
            rotate(degrees = secDeg, pivot = center) {
                drawLine(
                    color = secondaryColor,
                    start = Offset(center.x, center.y + radius * 0.16f),
                    end = Offset(center.x, center.y - radius * 0.82f),
                    strokeWidth = 1.5.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }

        if (config.analogCenterCapDot) {
            drawCircle(color = secondaryColor, radius = 4.5.dp.toPx(), center = center)
            drawCircle(color = Color.Black, radius = 1.8.dp.toPx(), center = center)
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawHand(
    style: AnalogHandStyle,
    center: Offset,
    length: Float,
    width: Float,
    color: Color
) {
    when (style) {
        AnalogHandStyle.LINE, AnalogHandStyle.PILL -> {
            drawLine(
                color = color,
                start = center,
                end = Offset(center.x, center.y - length),
                strokeWidth = width,
                cap = StrokeCap.Round
            )
        }
        AnalogHandStyle.TAPERED, AnalogHandStyle.SWORD -> {
            val path = Path().apply {
                moveTo(center.x - width * 0.75f, center.y)
                lineTo(center.x, center.y - length)
                lineTo(center.x + width * 0.75f, center.y)
                close()
            }
            drawPath(path, color = color)
        }
        AnalogHandStyle.HOLLOW -> {
            val path = Path().apply {
                moveTo(center.x - width * 0.8f, center.y - 6.dp.toPx())
                lineTo(center.x, center.y - length)
                lineTo(center.x + width * 0.8f, center.y - 6.dp.toPx())
                close()
            }
            drawPath(path, color = color, style = Stroke(width = 1.5.dp.toPx()))
        }
    }
}

@Composable
private fun DateBadge(config: ClockConfig, dateString: String) {
    val font = if (config.dateMatchClockFont) config.fontFamily.fontFamily else config.dateFontFamily.fontFamily
    Text(
        text = dateString,
        style = TextStyle(
            fontFamily = font,
            fontSize = config.dateFontSizeSp.sp,
            letterSpacing = config.dateLetterSpacingSp.sp,
            color = Color(config.dateColor),
            fontWeight = FontWeight.Medium
        ),
        textAlign = TextAlign.Center
    )
}

private fun isAnalogStyle(style: ClockStylePreset): Boolean =
    style == ClockStylePreset.ANALOG_CLASSIC ||
        style == ClockStylePreset.ANALOG_MINIMAL ||
        style == ClockStylePreset.ANALOG_SKELETON ||
        style == ClockStylePreset.CIRCULAR_ARC
