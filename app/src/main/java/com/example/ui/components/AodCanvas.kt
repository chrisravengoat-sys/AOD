package com.example.ui.components

import androidx.compose.animation.core.animateIntOffsetAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.data.BatteryTelemetry
import com.example.model.AodConfig
import com.example.model.ClockPlacement
import com.example.model.LayerOrder
import com.example.model.PlacementAnchor
import com.example.ui.theme.StudioMonoFont
import kotlinx.coroutines.delay
import kotlin.math.roundToInt
import kotlin.random.Random

@Composable
fun AodCanvas(
    config: AodConfig,
    telemetry: BatteryTelemetry,
    isLiveAodScreen: Boolean,
    dimFactor: Float = 1f,
    remainingSeconds: Int? = null,
    modifier: Modifier = Modifier
) {
    val bgColor = if (config.layout.pureBlackNoBg) Color.Black else Color(config.layout.customBgColor)

    // Burn-in pixel shift state
    var burnInShiftPx by remember { mutableStateOf(IntOffset.Zero) }
    val density = LocalDensity.current
    LaunchedEffect(
        config.layout.burnInShiftEnabled,
        config.layout.burnInShiftIntervalSec,
        config.layout.burnInShiftDistanceDp
    ) {
        if (!config.layout.burnInShiftEnabled) {
            burnInShiftPx = IntOffset.Zero
            return@LaunchedEffect
        }
        val maxPx = with(density) { config.layout.burnInShiftDistanceDp.dp.roundToPx() }.coerceAtLeast(1)
        val rng = Random(77)
        while (true) {
            delay(config.layout.burnInShiftIntervalSec.coerceAtLeast(10) * 1000L)
            burnInShiftPx = IntOffset(
                rng.nextInt(-maxPx, maxPx + 1),
                rng.nextInt(-maxPx, maxPx + 1)
            )
        }
    }
    val animatedBurnIn by animateIntOffsetAsState(
        targetValue = burnInShiftPx,
        animationSpec = tween(1200),
        label = "burn_in"
    )

    // Active session timer
    var sessionSec by remember { mutableLongStateOf(0L) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            sessionSec++
        }
    }

    val isLowBatteryPaused = telemetry.levelPercent <= config.behavior.minBatteryThreshold

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(bgColor)
            .alpha(dimFactor.coerceIn(0f, 1f))
    ) {
        val canvasW = constraints.maxWidth.toFloat()
        val canvasH = constraints.maxHeight.toFloat()

        // Background pattern & starfield
        BackgroundPatternOverlay(pattern = config.layout.bgOverlayPattern)
        StarfieldOverlay(extras = config.extras)

        // Entire burn-in shifted workspace
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(config.layout.edgePaddingDp.dp)
                .offset { animatedBurnIn }
        ) {
            // Media Block with placement & anchor
            val mediaAlignment = anchorToAlignment(config.layout.anchor)
            val mediaOffsetX = (config.layout.offsetXPercent * canvasW * 0.45f).roundToInt()
            val mediaOffsetY = (config.layout.offsetYPercent * canvasH * 0.45f).roundToInt()

            val clockInStack = config.clock.placement == ClockPlacement.ABOVE_MEDIA ||
                config.clock.placement == ClockPlacement.BELOW_MEDIA ||
                config.clock.placement == ClockPlacement.OVERLAY_TOP ||
                config.clock.placement == ClockPlacement.OVERLAY_CENTER ||
                config.clock.placement == ClockPlacement.OVERLAY_BOTTOM

            val mediaZ = 1f
            val clockZ = if (config.clock.layerOrder == LayerOrder.FRONT) 3f else 0.5f
            val batteryZ = if (config.battery.layerOrder == LayerOrder.FRONT) 4f else 0.4f

            // Media & attached stack
            Box(
                modifier = Modifier
                    .align(mediaAlignment)
                    .offset { IntOffset(mediaOffsetX, mediaOffsetY) }
                    .zIndex(mediaZ),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy((10f * config.extras.elementSpacingMultiplier).dp)
                ) {
                    if (config.clock.placement == ClockPlacement.ABOVE_MEDIA) {
                        AodClockWidget(
                            config = config.clock,
                            modifier = Modifier.offset {
                                IntOffset(
                                    (config.clock.offsetXPercent * canvasW * 0.35f).roundToInt(),
                                    (config.clock.offsetYPercent * canvasH * 0.35f).roundToInt()
                                )
                            }
                        )
                        AodDividerLine(extras = config.extras)
                    }

                    Box(contentAlignment = Alignment.Center) {
                        AodMediaRenderer(
                            config = config,
                            isLowBatteryPaused = isLowBatteryPaused
                        )

                        if (config.clock.placement == ClockPlacement.OVERLAY_TOP ||
                            config.clock.placement == ClockPlacement.OVERLAY_CENTER ||
                            config.clock.placement == ClockPlacement.OVERLAY_BOTTOM
                        ) {
                            val overlayAlign = when (config.clock.placement) {
                                ClockPlacement.OVERLAY_TOP -> Alignment.TopCenter
                                ClockPlacement.OVERLAY_BOTTOM -> Alignment.BottomCenter
                                else -> Alignment.Center
                            }
                            AodClockWidget(
                                config = config.clock,
                                modifier = Modifier
                                    .align(overlayAlign)
                                    .padding(14.dp)
                                    .offset {
                                        IntOffset(
                                            (config.clock.offsetXPercent * canvasW * 0.35f).roundToInt(),
                                            (config.clock.offsetYPercent * canvasH * 0.35f).roundToInt()
                                        )
                                    }
                            )
                        }
                    }

                    if (config.clock.placement == ClockPlacement.BELOW_MEDIA) {
                        AodDividerLine(extras = config.extras)
                        AodClockWidget(
                            config = config.clock,
                            modifier = Modifier.offset {
                                IntOffset(
                                    (config.clock.offsetXPercent * canvasW * 0.35f).roundToInt(),
                                    (config.clock.offsetYPercent * canvasH * 0.35f).roundToInt()
                                )
                            }
                        )
                    }
                }
            }

            // Free-placed Clock (TOP or BOTTOM of screen)
            if (!clockInStack) {
                val clkAlign = if (config.clock.placement == ClockPlacement.TOP) Alignment.TopCenter else Alignment.BottomCenter
                Column(
                    modifier = Modifier
                        .align(clkAlign)
                        .padding(
                            top = if (config.clock.placement == ClockPlacement.TOP) 24.dp else 0.dp,
                            bottom = if (config.clock.placement == ClockPlacement.BOTTOM) 32.dp else 0.dp
                        )
                        .offset {
                            IntOffset(
                                (config.clock.offsetXPercent * canvasW * 0.4f).roundToInt(),
                                (config.clock.offsetYPercent * canvasH * 0.4f).roundToInt()
                            )
                        }
                        .zIndex(clockZ),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AodClockWidget(config = config.clock)
                    AodDividerLine(extras = config.extras)
                    AodExtrasBadgesRow(extras = config.extras, sessionElapsedSec = sessionSec)
                }
            } else {
                // Render extras badges cleanly near top/bottom if clock is attached to media
                AodExtrasBadgesRow(
                    extras = config.extras,
                    sessionElapsedSec = sessionSec,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 18.dp)
                        .zIndex(3.5f)
                )
            }

            // Battery Indicator
            val batAlign = anchorToAlignment(config.battery.anchor)
            AodBatteryWidget(
                config = config.battery,
                clockConfig = config.clock,
                telemetry = telemetry,
                modifier = Modifier
                    .align(batAlign)
                    .padding(bottom = 14.dp, top = 8.dp)
                    .offset {
                        IntOffset(
                            (config.battery.offsetXPercent * canvasW * 0.4f).roundToInt(),
                            (config.battery.offsetYPercent * canvasH * 0.4f).roundToInt()
                        )
                    }
                    .zIndex(batteryZ)
            )

            // Fingerprint Unlock Visual Prompt
            if (config.extras.showFingerprintPrompt) {
                FingerprintPromptView(
                    extras = config.extras,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .offset {
                            IntOffset(0, (config.extras.fingerprintOffsetYPercent * canvasH).roundToInt())
                        }
                        .zIndex(4.5f)
                )
            }

            // Subtle Dismiss Hint / Countdown indicator on live AOD screen
            if (isLiveAodScreen && (config.behavior.showDismissHint || remainingSeconds != null)) {
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 6.dp)
                        .zIndex(5f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val hintText = buildString {
                        if (config.behavior.showDismissHint) {
                            append(config.behavior.dismissGesture.label.uppercase())
                            append(" TO EXIT")
                        }
                        if (remainingSeconds != null) {
                            if (isNotEmpty()) append(" • ")
                            append("${remainingSeconds}S")
                        }
                    }
                    if (hintText.isNotEmpty()) {
                        Text(
                            text = hintText,
                            fontFamily = StudioMonoFont,
                            fontSize = 9.sp,
                            letterSpacing = 1.5.sp,
                            color = Color.White.copy(alpha = 0.28f)
                        )
                    }
                }
            }
        }

        // Screen-wide atmospheric effects & Edge Lighting
        AtmosphericEffectsOverlay(extras = config.extras)
        EdgeLightingOverlay(
            extras = config.extras,
            telemetry = telemetry,
            lowThreshold = config.battery.lowThreshold
        )
    }
}

private fun anchorToAlignment(anchor: PlacementAnchor): Alignment = when (anchor) {
    PlacementAnchor.TOP_LEFT -> Alignment.TopStart
    PlacementAnchor.TOP_CENTER -> Alignment.TopCenter
    PlacementAnchor.TOP_RIGHT -> Alignment.TopEnd
    PlacementAnchor.CENTER_LEFT -> Alignment.CenterStart
    PlacementAnchor.CENTER -> Alignment.Center
    PlacementAnchor.CENTER_RIGHT -> Alignment.CenterEnd
    PlacementAnchor.BOTTOM_LEFT -> Alignment.BottomStart
    PlacementAnchor.BOTTOM_CENTER -> Alignment.BottomCenter
    PlacementAnchor.BOTTOM_RIGHT -> Alignment.BottomEnd
}
