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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Coffee
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BatteryTelemetry
import com.example.model.BgOverlayPattern
import com.example.model.DayProgressStyle
import com.example.model.DividerStyle
import com.example.model.EdgeLightingCondition
import com.example.model.EdgeLightingStyle
import com.example.model.ExtrasConfig
import com.example.model.FingerprintPromptStyle
import com.example.model.MemoIconType
import com.example.ui.theme.StudioMonoFont
import java.util.Calendar
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun BackgroundPatternOverlay(pattern: BgOverlayPattern, modifier: Modifier = Modifier) {
    if (pattern == BgOverlayPattern.NONE) return
    Canvas(modifier = modifier.fillMaxSize()) {
        when (pattern) {
            BgOverlayPattern.DOTS -> {
                val step = 22.dp.toPx()
                var x = step / 2f
                while (x < size.width) {
                    var y = step / 2f
                    while (y < size.height) {
                        drawCircle(Color.White.copy(alpha = 0.06f), radius = 1.dp.toPx(), center = Offset(x, y))
                        y += step
                    }
                    x += step
                }
            }
            BgOverlayPattern.SCANLINES -> {
                val step = 5.dp.toPx()
                var y = 0f
                while (y < size.height) {
                    drawLine(Color.White.copy(alpha = 0.04f), Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
                    y += step
                }
            }
            BgOverlayPattern.GRID -> {
                val step = 34.dp.toPx()
                var x = 0f
                while (x < size.width) {
                    drawLine(Color.White.copy(alpha = 0.04f), Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
                    x += step
                }
                var y = 0f
                while (y < size.height) {
                    drawLine(Color.White.copy(alpha = 0.04f), Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
                    y += step
                }
            }
            BgOverlayPattern.STARLIGHT -> {
                val rng = Random(42)
                repeat(48) {
                    val x = rng.nextFloat() * size.width
                    val y = rng.nextFloat() * size.height
                    drawCircle(Color.White.copy(alpha = 0.15f + rng.nextFloat() * 0.2f), radius = 1.2.dp.toPx(), center = Offset(x, y))
                }
            }
            BgOverlayPattern.NONE -> Unit
        }
    }
}

@Composable
fun StarfieldOverlay(extras: ExtrasConfig, modifier: Modifier = Modifier) {
    if (!extras.starfieldEnabled) return
    val stars = remember(extras.starfieldCount) {
        val rng = Random(1337)
        List(extras.starfieldCount.coerceIn(5, 80)) {
            Triple(rng.nextFloat(), rng.nextFloat(), 0.7f + rng.nextFloat() * 1.6f)
        }
    }
    val transition = rememberInfiniteTransition(label = "stars")
    val drift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween((12000f / extras.starfieldSpeed.coerceIn(0.2f, 3f)).toInt().coerceAtLeast(2000), easing = LinearEasing)
        ),
        label = "star_drift"
    )
    val starColor = Color(extras.starfieldColor)
    Canvas(modifier = modifier.fillMaxSize()) {
        stars.forEachIndexed { idx, (nx, ny, r) ->
            val y = ((ny + drift * (0.3f + (idx % 5) * 0.15f)) % 1f) * size.height
            val x = nx * size.width
            val twinkle = 0.35f + 0.65f * (0.5f + 0.5f * sin(drift * 2f * PI.toFloat() + idx))
            drawCircle(
                color = starColor.copy(alpha = twinkle * 0.75f),
                radius = r.dp.toPx(),
                center = Offset(x, y)
            )
        }
    }
}

@Composable
fun EdgeLightingOverlay(
    extras: ExtrasConfig,
    telemetry: BatteryTelemetry,
    lowThreshold: Int,
    modifier: Modifier = Modifier
) {
    if (!extras.edgeLightingEnabled) return
    val active = when (extras.edgeLightingCondition) {
        EdgeLightingCondition.ALWAYS, EdgeLightingCondition.PREVIEW_PULSE -> true
        EdgeLightingCondition.CHARGING -> telemetry.isCharging
        EdgeLightingCondition.LOW_BATTERY -> telemetry.levelPercent <= lowThreshold
    }
    if (!active) return

    val transition = rememberInfiniteTransition(label = "edge_light")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween((4200f / extras.edgeLightingSpeed.coerceIn(0.25f, 3f)).toInt().coerceAtLeast(800), easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "edge_phase"
    )

    val c1 = Color(extras.edgeLightingPrimaryColor).copy(alpha = extras.edgeLightingOpacity)
    val c2 = Color(extras.edgeLightingSecondaryColor).copy(alpha = extras.edgeLightingOpacity)

    Canvas(modifier = modifier.fillMaxSize()) {
        val stroke = extras.edgeLightingThicknessDp.dp.toPx()
        val inset = stroke / 2f + 2.dp.toPx()
        val corner = extras.edgeLightingCornerRadiusDp.dp.toPx()
        val rectSize = Size(size.width - inset * 2f, size.height - inset * 2f)

        when (extras.edgeLightingStyle) {
            EdgeLightingStyle.SOLID_FRAME -> {
                drawRoundRect(
                    brush = Brush.linearGradient(listOf(c1, c2, c1)),
                    topLeft = Offset(inset, inset),
                    size = rectSize,
                    cornerRadius = CornerRadius(corner, corner),
                    style = Stroke(stroke)
                )
            }
            EdgeLightingStyle.BREATHING -> {
                val breath = 0.25f + 0.75f * (0.5f + 0.5f * sin(phase * 2f * PI.toFloat()))
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(c1.copy(alpha = c1.alpha * breath), c2.copy(alpha = c2.alpha * breath))),
                    topLeft = Offset(inset, inset),
                    size = rectSize,
                    cornerRadius = CornerRadius(corner, corner),
                    style = Stroke(stroke)
                )
            }
            EdgeLightingStyle.COMET -> {
                rotate(degrees = phase * 360f) {
                    drawRoundRect(
                        brush = Brush.sweepGradient(
                            0.0f to Color.Transparent,
                            0.65f to Color.Transparent,
                            0.85f to c2,
                            0.96f to c1,
                            1.0f to Color.Transparent
                        ),
                        topLeft = Offset(inset, inset),
                        size = rectSize,
                        cornerRadius = CornerRadius(corner, corner),
                        style = Stroke(stroke)
                    )
                }
            }
            EdgeLightingStyle.DUAL_SPLIT -> {
                drawRoundRect(
                    brush = Brush.horizontalGradient(listOf(c1, Color.Transparent, c2)),
                    topLeft = Offset(inset, inset),
                    size = rectSize,
                    cornerRadius = CornerRadius(corner, corner),
                    style = Stroke(stroke)
                )
            }
            EdgeLightingStyle.CORNER_BRACKETS -> {
                val len = 36.dp.toPx()
                val p = inset + 4.dp.toPx()
                val corners = listOf(
                    Offset(p, p) to (1f to 1f),
                    Offset(size.width - p, p) to (-1f to 1f),
                    Offset(p, size.height - p) to (1f to -1f),
                    Offset(size.width - p, size.height - p) to (-1f to -1f)
                )
                corners.forEachIndexed { idx, (pt, dir) ->
                    val col = if (idx % 2 == 0) c1 else c2
                    drawLine(col, pt, Offset(pt.x + len * dir.first, pt.y), strokeWidth = stroke, cap = StrokeCap.Round)
                    drawLine(col, pt, Offset(pt.x, pt.y + len * dir.second), strokeWidth = stroke, cap = StrokeCap.Round)
                }
            }
            EdgeLightingStyle.HORIZON -> {
                drawLine(
                    brush = Brush.horizontalGradient(listOf(Color.Transparent, c1, Color.Transparent)),
                    start = Offset(inset, inset),
                    end = Offset(size.width - inset, inset),
                    strokeWidth = stroke * 1.4f
                )
                drawLine(
                    brush = Brush.horizontalGradient(listOf(Color.Transparent, c2, Color.Transparent)),
                    start = Offset(inset, size.height - inset),
                    end = Offset(size.width - inset, size.height - inset),
                    strokeWidth = stroke * 1.4f
                )
            }
            EdgeLightingStyle.RAINBOW_NEON -> {
                drawRoundRect(
                    brush = Brush.sweepGradient(
                        listOf(
                            Color(0xFF38BDF8),
                            Color(0xFFA78BFA),
                            Color(0xFFF472B6),
                            Color(0xFFFBBF24),
                            Color(0xFF34D399),
                            Color(0xFF38BDF8)
                        )
                    ),
                    topLeft = Offset(inset, inset),
                    size = rectSize,
                    cornerRadius = CornerRadius(corner, corner),
                    style = Stroke(stroke)
                )
            }
        }
    }
}

@Composable
fun AtmosphericEffectsOverlay(extras: ExtrasConfig, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxSize()) {
        if (extras.vignetteEnabled && extras.vignetteStrength > 0.01f) {
            drawRect(
                brush = Brush.radialGradient(
                    0.45f to Color.Transparent,
                    1.0f to Color.Black.copy(alpha = extras.vignetteStrength.coerceIn(0f, 0.95f)),
                    center = Offset(size.width / 2f, size.height / 2f),
                    radius = size.maxDimension * 0.72f
                )
            )
        }
        if (extras.scanlinesEnabled && extras.scanlinesOpacity > 0.01f) {
            val step = 4.dp.toPx()
            var y = 0f
            while (y < size.height) {
                drawLine(
                    color = Color.Black.copy(alpha = extras.scanlinesOpacity.coerceIn(0f, 0.6f)),
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1.5f
                )
                y += step
            }
        }
        if (extras.showCornerBrackets) {
            val len = 18.dp.toPx()
            val pad = 16.dp.toPx()
            val col = Color(extras.bracketColor).copy(alpha = 0.65f)
            val sw = 1.5.dp.toPx()
            // TL
            drawLine(col, Offset(pad, pad), Offset(pad + len, pad), sw)
            drawLine(col, Offset(pad, pad), Offset(pad, pad + len), sw)
            // TR
            drawLine(col, Offset(size.width - pad, pad), Offset(size.width - pad - len, pad), sw)
            drawLine(col, Offset(size.width - pad, pad), Offset(size.width - pad, pad + len), sw)
            // BL
            drawLine(col, Offset(pad, size.height - pad), Offset(pad + len, size.height - pad), sw)
            drawLine(col, Offset(pad, size.height - pad), Offset(pad, size.height - pad - len), sw)
            // BR
            drawLine(col, Offset(size.width - pad, size.height - pad), Offset(size.width - pad - len, size.height - pad), sw)
            drawLine(col, Offset(size.width - pad, size.height - pad), Offset(size.width - pad, size.height - pad - len), sw)
        }
    }
}

@Composable
fun AodDividerLine(extras: ExtrasConfig, modifier: Modifier = Modifier) {
    if (!extras.showDivider) return
    val color = Color(extras.dividerColor).copy(alpha = 0.7f)
    Canvas(
        modifier = modifier
            .fillMaxWidth(extras.dividerWidthFraction.coerceIn(0.15f, 0.9f))
            .height(12.dp)
    ) {
        val y = size.height / 2f
        val sw = extras.dividerThicknessDp.dp.toPx()
        when (extras.dividerStyle) {
            DividerStyle.SOLID -> drawLine(color, Offset(0f, y), Offset(size.width, y), sw)
            DividerStyle.GRADIENT_FADE -> drawLine(
                brush = Brush.horizontalGradient(listOf(Color.Transparent, color, Color.Transparent)),
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = sw
            )
            DividerStyle.DOTTED -> drawLine(
                color = color,
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = sw,
                cap = StrokeCap.Round,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(3f, 12f))
            )
            DividerStyle.DIAMOND -> {
                drawLine(
                    brush = Brush.horizontalGradient(listOf(Color.Transparent, color, Color.Transparent)),
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = sw
                )
                drawCircle(color, radius = 3.5.dp.toPx(), center = Offset(size.width / 2f, y))
            }
        }
    }
}

@Composable
fun AodExtrasBadgesRow(
    extras: ExtrasConfig,
    sessionElapsedSec: Long,
    modifier: Modifier = Modifier
) {
    val hasAny = extras.showDayProgress || extras.showYearProgress || extras.showMemoBadge || extras.showSessionTimer
    if (!hasAny) return

    val cal = Calendar.getInstance()
    val dayProgress = ((cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)) / 1440f).coerceIn(0f, 1f)
    val yearProgress = (cal.get(Calendar.DAY_OF_YEAR) / 365f).coerceIn(0f, 1f)

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (extras.showMemoBadge && extras.memoText.isNotBlank()) {
            val icon = when (extras.memoIcon) {
                MemoIconType.SPARKLES -> Icons.Rounded.AutoAwesome
                MemoIconType.MOON -> Icons.Rounded.DarkMode
                MemoIconType.BOLT -> Icons.Rounded.Bolt
                MemoIconType.STAR -> Icons.Rounded.Star
                MemoIconType.HEART -> Icons.Rounded.Favorite
                MemoIconType.MUSIC -> Icons.Rounded.MusicNote
                MemoIconType.SHIELD -> Icons.Rounded.Shield
                MemoIconType.COFFEE -> Icons.Rounded.Coffee
                MemoIconType.FLAME -> Icons.Rounded.LocalFireDepartment
            }
            val c = Color(extras.memoColor)
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(c.copy(alpha = 0.14f))
                    .border(1.dp, c.copy(alpha = 0.35f), RoundedCornerShape(50))
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(icon, contentDescription = null, tint = c, modifier = Modifier.size(12.dp))
                Text(extras.memoText, color = c, fontSize = 11.sp, fontWeight = FontWeight.Medium)
            }
        }

        if (extras.showDayProgress) {
            val c = Color(extras.dayProgressColor)
            val pct = (dayProgress * 100).toInt()
            when (extras.dayProgressStyle) {
                DayProgressStyle.THIN_LINE, DayProgressStyle.PILL_BAR -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(54.dp)
                                .height(if (extras.dayProgressStyle == DayProgressStyle.PILL_BAR) 6.dp else 2.dp)
                                .clip(RoundedCornerShape(50))
                                .background(c.copy(alpha = 0.2f))
                        ) {
                            Box(
                                modifier = Modifier
                                    .width((54f * dayProgress).dp)
                                    .height(if (extras.dayProgressStyle == DayProgressStyle.PILL_BAR) 6.dp else 2.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(c)
                            )
                        }
                        Text("DAY $pct%", color = c.copy(alpha = 0.85f), fontFamily = StudioMonoFont, fontSize = 10.sp)
                    }
                }
                DayProgressStyle.MINI_ARC -> {
                    Text("DAY $pct%", color = c, fontFamily = StudioMonoFont, fontSize = 10.sp)
                }
            }
        }

        if (extras.showYearProgress) {
            val pct = (yearProgress * 100).toInt()
            Text(
                text = "YR $pct%",
                color = Color(extras.dayProgressColor).copy(alpha = 0.8f),
                fontFamily = StudioMonoFont,
                fontSize = 10.sp
            )
        }

        if (extras.showSessionTimer) {
            val mins = sessionElapsedSec / 60
            val secs = sessionElapsedSec % 60
            Text(
                text = "AOD %02d:%02d".format(mins, secs),
                color = Color(0xFF94A3B8),
                fontFamily = StudioMonoFont,
                fontSize = 10.sp
            )
        }
    }
}

@Composable
fun FingerprintPromptView(extras: ExtrasConfig, modifier: Modifier = Modifier) {
    if (!extras.showFingerprintPrompt) return
    val color = Color(extras.fingerprintColor)
    val sz = extras.fingerprintSizeDp.dp
    val pulseTransition = rememberInfiniteTransition(label = "fp")
    val pulse by pulseTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500),
            repeatMode = RepeatMode.Reverse
        ),
        label = "fp_alpha"
    )

    Box(
        modifier = modifier.size(sz).alpha(pulse),
        contentAlignment = Alignment.Center
    ) {
        when (extras.fingerprintStyle) {
            FingerprintPromptStyle.CLASSIC -> {
                Icon(
                    imageVector = Icons.Rounded.Fingerprint,
                    contentDescription = "Unlock target",
                    tint = color,
                    modifier = Modifier.size(sz * 0.78f)
                )
            }
            FingerprintPromptStyle.CONCENTRIC -> {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(color.copy(alpha = 0.25f), radius = size.minDimension / 2f, style = Stroke(1.5.dp.toPx()))
                    drawCircle(color.copy(alpha = 0.55f), radius = size.minDimension * 0.34f, style = Stroke(1.5.dp.toPx()))
                }
                Icon(
                    imageVector = Icons.Rounded.Fingerprint,
                    contentDescription = "Unlock target",
                    tint = color,
                    modifier = Modifier.size(sz * 0.52f)
                )
            }
            FingerprintPromptStyle.RING -> {
                Box(
                    modifier = Modifier
                        .size(sz * 0.8f)
                        .clip(CircleShape)
                        .border(2.dp, color, CircleShape)
                )
            }
            FingerprintPromptStyle.LOCK -> {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = "Locked",
                    tint = color,
                    modifier = Modifier.size(sz * 0.58f)
                )
            }
        }
    }
}
