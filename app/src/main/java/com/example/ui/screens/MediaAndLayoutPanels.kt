package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.BorderStyle
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.ColorLens
import androidx.compose.material.icons.rounded.GifBox
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.RoundedCorner
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.AspectRatioPreset
import com.example.model.BgOverlayPattern
import com.example.model.BuiltinArtwork
import com.example.model.ColorTintMode
import com.example.model.CornerBlurFalloff
import com.example.model.CornerStyle
import com.example.model.DayProgressStyle
import com.example.model.DividerStyle
import com.example.model.EdgeLightingCondition
import com.example.model.EdgeLightingStyle
import com.example.model.FingerprintPromptStyle
import com.example.model.FrameBorderStyle
import com.example.model.ImageMotionEffect
import com.example.model.LoopMode
import com.example.model.MediaConfig
import com.example.model.MediaFitMode
import com.example.model.MediaShapePreset
import com.example.model.MediaSourceType
import com.example.model.MemoIconType
import com.example.viewmodel.AodStudioUiState
import com.example.viewmodel.AodStudioViewModel

@Composable
fun MediaStudioPanel(
    state: AodStudioUiState,
    viewModel: AodStudioViewModel
) {
    val media = state.config.media

    val visualMediaPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        uri?.let { viewModel.onCustomMediaPicked(it) }
    }

    val gifDocumentPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let { viewModel.onCustomMediaPicked(it, MediaSourceType.GIF) }
    }

    val mp4DocumentPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let { viewModel.onCustomMediaPicked(it, MediaSourceType.VIDEO_MP4) }
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Source & Media Picker
        StudioSectionCard(
            title = "Media Source (Image, GIF, MP4)",
            subtitle = "Zero-permission Photo Picker & built-in OLED art",
            icon = Icons.Rounded.Image,
            badge = media.sourceType.label
        ) {
            StudioChipRow(
                label = "Active Source Type",
                items = MediaSourceType.entries,
                selected = media.sourceType,
                itemLabel = { it.label },
                onSelected = { t -> viewModel.updateMedia { it.copy(sourceType = t) } }
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        visualMediaPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
                        )
                    },
                    modifier = Modifier.weight(1f).testTag("pick_photo_video_btn")
                ) {
                    Icon(Icons.Rounded.Image, contentDescription = null)
                    Text(" Photo / Video")
                }
                OutlinedButton(
                    onClick = { gifDocumentPicker.launch(arrayOf("image/gif")) },
                    modifier = Modifier.weight(1f).testTag("pick_gif_btn")
                ) {
                    Icon(Icons.Rounded.GifBox, contentDescription = null)
                    Text(" Pick GIF")
                }
            }

            OutlinedButton(
                onClick = { mp4DocumentPicker.launch(arrayOf("video/mp4", "video/*")) },
                modifier = Modifier.fillMaxWidth().testTag("pick_mp4_btn")
            ) {
                Icon(Icons.Rounded.Movie, contentDescription = null)
                Text(" Select MP4 File")
            }

            if (media.sourceType == MediaSourceType.BUILTIN_ART || media.customUri.isNullOrBlank()) {
                StudioChipRow(
                    label = "Curated AMOLED Art & Live Shaders",
                    items = BuiltinArtwork.entries,
                    selected = media.builtinArtwork,
                    itemLabel = { it.label },
                    onSelected = { art ->
                        viewModel.updateMedia {
                            it.copy(sourceType = MediaSourceType.BUILTIN_ART, builtinArtwork = art)
                        }
                    }
                )
            }
        }

        // Playback Speed & Looping
        StudioSectionCard(
            title = "Playback Speed & Motion",
            subtitle = "MP4 video speed, GIF frame rate & image motion",
            icon = Icons.Rounded.Speed,
            badge = "${"%.2f".format(media.playbackSpeed)}x"
        ) {
            StudioSliderRow(
                label = "Playback Speed",
                value = media.playbackSpeed,
                valueRange = 0.25f..3.0f,
                valueLabel = "${"%.2f".format(media.playbackSpeed)}x",
                onValueChange = { spd -> viewModel.updateMedia { it.copy(playbackSpeed = spd) } }
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(0.25f, 0.5f, 1.0f, 1.5f, 2.0f, 3.0f).forEach { preset ->
                    FilterChip(
                        selected = kotlin.math.abs(media.playbackSpeed - preset) < 0.05f,
                        onClick = { viewModel.updateMedia { it.copy(playbackSpeed = preset) } },
                        label = { Text("${preset}x") },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            StudioChipRow(
                label = "Loop Behavior",
                items = LoopMode.entries,
                selected = media.loopMode,
                itemLabel = { it.label },
                onSelected = { lm -> viewModel.updateMedia { it.copy(loopMode = lm) } }
            )

            StudioToggleRow(
                title = "Mute Video Audio",
                subtitle = "Keep Always-On Display silent",
                checked = media.muteAudio,
                onCheckedChange = { m -> viewModel.updateMedia { it.copy(muteAudio = m) } }
            )
            if (!media.muteAudio) {
                StudioSliderRow(
                    label = "Audio Volume",
                    value = media.audioVolume,
                    valueRange = 0f..1f,
                    valueLabel = "${(media.audioVolume * 100).toInt()}%",
                    onValueChange = { v -> viewModel.updateMedia { it.copy(audioVolume = v) } }
                )
            }

            StudioChipRow(
                label = "Static Image Motion Effect",
                items = ImageMotionEffect.entries,
                selected = media.imageMotionEffect,
                itemLabel = { it.label },
                onSelected = { eff -> viewModel.updateMedia { it.copy(imageMotionEffect = eff) } }
            )
            StudioSliderRow(
                label = "Motion Speed",
                value = media.motionSpeed,
                valueRange = 0.25f..3.0f,
                valueLabel = "${"%.2f".format(media.motionSpeed)}x",
                onValueChange = { s -> viewModel.updateMedia { it.copy(motionSpeed = s) } }
            )
            StudioSliderRow(
                label = "Motion Amplitude",
                value = media.motionAmplitude,
                valueRange = 0.1f..1.5f,
                valueLabel = "${(media.motionAmplitude * 100).toInt()}%",
                onValueChange = { a -> viewModel.updateMedia { it.copy(motionAmplitude = a) } }
            )
            StudioSliderRow(
                label = "Fade-In Duration",
                value = media.fadeInMs.toFloat(),
                valueRange = 0f..2000f,
                valueLabel = "${media.fadeInMs} ms",
                onValueChange = { f -> viewModel.updateMedia { it.copy(fadeInMs = f.toInt()) } }
            )
            StudioSliderRow(
                label = "Fade-Out Duration",
                value = media.fadeOutMs.toFloat(),
                valueRange = 0f..2000f,
                valueLabel = "${media.fadeOutMs} ms",
                onValueChange = { f -> viewModel.updateMedia { it.copy(fadeOutMs = f.toInt()) } }
            )
            StudioToggleRow(
                title = "Pause Motion on Low Battery",
                checked = media.pauseMotionOnLowBattery,
                onCheckedChange = { p -> viewModel.updateMedia { it.copy(pauseMotionOnLowBattery = p) } }
            )
            StudioToggleRow(
                title = "Smooth GIF Frame Interpolation",
                checked = media.gifSmoothInterpolation,
                onCheckedChange = { g -> viewModel.updateMedia { it.copy(gifSmoothInterpolation = g) } }
            )
        }

        // Transform, Scale & Aspect
        StudioSectionCard(
            title = "Scale, Aspect & Orientation",
            icon = Icons.Rounded.Tune
        ) {
            StudioSliderRow(
                label = "Media Width Scale",
                value = media.widthScale,
                valueRange = 0.2f..1.0f,
                valueLabel = "${(media.widthScale * 100).toInt()}%",
                onValueChange = { w -> viewModel.updateMedia { it.copy(widthScale = w) } }
            )
            StudioChipRow(
                label = "Aspect Ratio",
                items = AspectRatioPreset.entries,
                selected = media.aspectPreset,
                itemLabel = { it.label },
                onSelected = { a -> viewModel.updateMedia { it.copy(aspectPreset = a) } }
            )
            if (media.aspectPreset == AspectRatioPreset.CUSTOM) {
                StudioSliderRow(
                    label = "Custom Aspect Ratio",
                    value = media.customAspectRatio,
                    valueRange = 0.4f..2.2f,
                    valueLabel = "%.2f".format(media.customAspectRatio),
                    onValueChange = { r -> viewModel.updateMedia { it.copy(customAspectRatio = r) } }
                )
            }
            StudioChipRow(
                label = "Content Fit Mode",
                items = MediaFitMode.entries,
                selected = media.fitMode,
                itemLabel = { it.label },
                onSelected = { f -> viewModel.updateMedia { it.copy(fitMode = f) } }
            )
            StudioSliderRow(
                label = "Rotation Angle",
                value = media.rotationDegrees,
                valueRange = -180f..180f,
                valueLabel = "${media.rotationDegrees.toInt()}°",
                onValueChange = { deg -> viewModel.updateMedia { it.copy(rotationDegrees = deg) } }
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(
                    onClick = { viewModel.updateMedia { it.copy(flipHorizontal = !it.flipHorizontal) } },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(if (media.flipHorizontal) "Flipped H ✓" else "Flip Horizontal")
                }
                OutlinedButton(
                    onClick = { viewModel.updateMedia { it.copy(flipVertical = !it.flipVertical) } },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(if (media.flipVertical) "Flipped V ✓" else "Flip Vertical")
                }
            }
        }

        // Color Grading & Filters
        StudioSectionCard(
            title = "Color Grading & Filters",
            icon = Icons.Rounded.ColorLens
        ) {
            StudioSliderRow(
                label = "Media Opacity",
                value = media.opacity,
                valueRange = 0.1f..1.0f,
                valueLabel = "${(media.opacity * 100).toInt()}%",
                onValueChange = { o -> viewModel.updateMedia { it.copy(opacity = o) } }
            )
            StudioSliderRow(
                label = "Brightness / Exposure",
                value = media.brightness,
                valueRange = 0.15f..1.25f,
                valueLabel = "${(media.brightness * 100).toInt()}%",
                onValueChange = { b -> viewModel.updateMedia { it.copy(brightness = b) } }
            )
            StudioSliderRow(
                label = "Contrast",
                value = media.contrast,
                valueRange = 0.5f..2.0f,
                valueLabel = "%.2fx".format(media.contrast),
                onValueChange = { c -> viewModel.updateMedia { it.copy(contrast = c) } }
            )
            StudioSliderRow(
                label = "Saturation",
                value = media.saturation,
                valueRange = 0f..2.0f,
                valueLabel = "${(media.saturation * 100).toInt()}%",
                onValueChange = { s -> viewModel.updateMedia { it.copy(saturation = s) } }
            )
            StudioChipRow(
                label = "Color Tint Preset",
                items = ColorTintMode.entries,
                selected = media.tintMode,
                itemLabel = { it.label },
                onSelected = { t -> viewModel.updateMedia { it.copy(tintMode = t) } }
            )
            if (media.tintMode != ColorTintMode.NONE) {
                if (media.tintMode == ColorTintMode.CUSTOM) {
                    StudioColorRow(
                        label = "Custom Tint Color",
                        selectedColorHex = media.customTintColor,
                        onColorSelected = { c -> viewModel.updateMedia { it.copy(customTintColor = c) } }
                    )
                }
                StudioSliderRow(
                    label = "Tint Intensity",
                    value = media.tintIntensity,
                    valueRange = 0f..1f,
                    valueLabel = "${(media.tintIntensity * 100).toInt()}%",
                    onValueChange = { ti -> viewModel.updateMedia { it.copy(tintIntensity = ti) } }
                )
            }
            StudioToggleRow(
                title = "Invert Colors (Negative)",
                checked = media.invertColors,
                onCheckedChange = { inv -> viewModel.updateMedia { it.copy(invertColors = inv) } }
            )
            TextButton(
                onClick = {
                    viewModel.updateMedia {
                        it.copy(
                            opacity = 1f,
                            brightness = 0.92f,
                            contrast = 1.05f,
                            saturation = 1f,
                            tintMode = ColorTintMode.NONE,
                            invertColors = false,
                            rotationDegrees = 0f,
                            flipHorizontal = false,
                            flipVertical = false
                        )
                    }
                }
            ) {
                Text("Reset Color & Transform Filters")
            }
        }
    }
}

@Composable
fun LayoutCornersExtrasPanel(
    state: AodStudioUiState,
    viewModel: AodStudioViewModel
) {
    val layout = state.config.layout
    val extras = state.config.extras

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Pure Black "No BG" & Backdrop
        StudioSectionCard(
            title = "Background (No BG Pure Black)",
            subtitle = "True #000000 OLED pixel-off or ambient aura",
            icon = Icons.Rounded.AutoFixHigh,
            badge = if (layout.pureBlackNoBg) "NO BG" else "TINTED"
        ) {
            StudioToggleRow(
                title = "No BG (Pure AMOLED Black #000000)",
                subtitle = "Turns off background pixels completely for zero light bleed",
                checked = layout.pureBlackNoBg,
                onCheckedChange = { pure -> viewModel.updateLayout { it.copy(pureBlackNoBg = pure) } }
            )
            if (!layout.pureBlackNoBg) {
                StudioColorRow(
                    label = "Custom Backdrop Color",
                    selectedColorHex = layout.customBgColor,
                    onColorSelected = { c -> viewModel.updateLayout { it.copy(customBgColor = c) } }
                )
            }
            StudioToggleRow(
                title = "Ambient Halo Glow Behind Media",
                checked = layout.bgAmbientGlow,
                onCheckedChange = { g -> viewModel.updateLayout { it.copy(bgAmbientGlow = g) } }
            )
            if (layout.bgAmbientGlow) {
                StudioSliderRow(
                    label = "Ambient Glow Radius",
                    value = layout.bgGlowRadiusDp,
                    valueRange = 8f..72f,
                    valueLabel = "${layout.bgGlowRadiusDp.toInt()} dp",
                    onValueChange = { r -> viewModel.updateLayout { it.copy(bgGlowRadiusDp = r) } }
                )
                StudioSliderRow(
                    label = "Ambient Glow Intensity",
                    value = layout.bgGlowIntensity,
                    valueRange = 0f..1f,
                    valueLabel = "${(layout.bgGlowIntensity * 100).toInt()}%",
                    onValueChange = { i -> viewModel.updateLayout { it.copy(bgGlowIntensity = i) } }
                )
            }
            StudioChipRow(
                label = "Background Micro Pattern",
                items = BgOverlayPattern.entries,
                selected = layout.bgOverlayPattern,
                itemLabel = { it.label },
                onSelected = { p -> viewModel.updateLayout { it.copy(bgOverlayPattern = p) } }
            )
        }

        // Placement of Image / Video
        StudioSectionCard(
            title = "Media Placement & Alignment",
            subtitle = "9-point anchor grid, fine X/Y nudge & burn-in shift",
            icon = Icons.Rounded.CenterFocusStrong
        ) {
            Placement9PointGrid(
                label = "Screen Placement Anchor",
                selected = layout.anchor,
                onSelected = { a -> viewModel.updateLayout { it.copy(anchor = a) } }
            )
            StudioSliderRow(
                label = "Horizontal Offset X",
                value = layout.offsetXPercent,
                valueRange = -1f..1f,
                valueLabel = "${(layout.offsetXPercent * 100).toInt()}%",
                onValueChange = { x -> viewModel.updateLayout { it.copy(offsetXPercent = x) } }
            )
            StudioSliderRow(
                label = "Vertical Offset Y",
                value = layout.offsetYPercent,
                valueRange = -1f..1f,
                valueLabel = "${(layout.offsetYPercent * 100).toInt()}%",
                onValueChange = { y -> viewModel.updateLayout { it.copy(offsetYPercent = y) } }
            )
            StudioSliderRow(
                label = "Safe Edge Padding",
                value = layout.edgePaddingDp,
                valueRange = 0f..48f,
                valueLabel = "${layout.edgePaddingDp.toInt()} dp",
                onValueChange = { p -> viewModel.updateLayout { it.copy(edgePaddingDp = p) } }
            )
        }

        // Shape of the Image & Corners
        StudioSectionCard(
            title = "Image Shape & Corner Geometry",
            subtitle = "12 silhouettes + independent 4-corner radii",
            icon = Icons.Rounded.RoundedCorner,
            badge = layout.shapePreset.label
        ) {
            StudioChipRow(
                label = "Shape Preset",
                items = MediaShapePreset.entries,
                selected = layout.shapePreset,
                itemLabel = { it.label },
                onSelected = { s -> viewModel.updateLayout { it.copy(shapePreset = s) } }
            )
            StudioChipRow(
                label = "Corner Cut Style",
                items = CornerStyle.entries,
                selected = layout.cornerStyle,
                itemLabel = { it.label },
                onSelected = { cs -> viewModel.updateLayout { it.copy(cornerStyle = cs) } }
            )
            StudioToggleRow(
                title = "Lock All 4 Corners Uniformly",
                checked = layout.uniformCorners,
                onCheckedChange = { u -> viewModel.updateLayout { it.copy(uniformCorners = u) } }
            )
            if (layout.uniformCorners) {
                StudioSliderRow(
                    label = "Corner Radius",
                    value = layout.topLeftCornerDp,
                    valueRange = 0f..180f,
                    valueLabel = "${layout.topLeftCornerDp.toInt()} dp",
                    onValueChange = { r ->
                        viewModel.updateLayout {
                            it.copy(
                                topLeftCornerDp = r,
                                topRightCornerDp = r,
                                bottomRightCornerDp = r,
                                bottomLeftCornerDp = r
                            )
                        }
                    }
                )
            } else {
                StudioSliderRow(
                    label = "Top-Left Corner",
                    value = layout.topLeftCornerDp,
                    valueRange = 0f..180f,
                    valueLabel = "${layout.topLeftCornerDp.toInt()} dp",
                    onValueChange = { r -> viewModel.updateLayout { it.copy(topLeftCornerDp = r) } }
                )
                StudioSliderRow(
                    label = "Top-Right Corner",
                    value = layout.topRightCornerDp,
                    valueRange = 0f..180f,
                    valueLabel = "${layout.topRightCornerDp.toInt()} dp",
                    onValueChange = { r -> viewModel.updateLayout { it.copy(topRightCornerDp = r) } }
                )
                StudioSliderRow(
                    label = "Bottom-Right Corner",
                    value = layout.bottomRightCornerDp,
                    valueRange = 0f..180f,
                    valueLabel = "${layout.bottomRightCornerDp.toInt()} dp",
                    onValueChange = { r -> viewModel.updateLayout { it.copy(bottomRightCornerDp = r) } }
                )
                StudioSliderRow(
                    label = "Bottom-Left Corner",
                    value = layout.bottomLeftCornerDp,
                    valueRange = 0f..180f,
                    valueLabel = "${layout.bottomLeftCornerDp.toInt()} dp",
                    onValueChange = { r -> viewModel.updateLayout { it.copy(bottomLeftCornerDp = r) } }
                )
            }
        }

        // Blurred Corners (Adjustable)
        StudioSectionCard(
            title = "Blurred Corners & Edge Feathering",
            subtitle = "Softly melt corners & edges into pure black",
            icon = Icons.Rounded.BlurOn,
            badge = if (layout.blurredCornersEnabled) "${(layout.cornerBlurIntensity * 100).toInt()}%" else "OFF"
        ) {
            StudioToggleRow(
                title = "Enable Blurred Corners",
                checked = layout.blurredCornersEnabled,
                onCheckedChange = { b -> viewModel.updateLayout { it.copy(blurredCornersEnabled = b) } }
            )
            if (layout.blurredCornersEnabled) {
                StudioSliderRow(
                    label = "Corner Blur Intensity",
                    value = layout.cornerBlurIntensity,
                    valueRange = 0f..1f,
                    valueLabel = "${(layout.cornerBlurIntensity * 100).toInt()}%",
                    onValueChange = { v -> viewModel.updateLayout { it.copy(cornerBlurIntensity = v) } }
                )
                StudioChipRow(
                    label = "Feather Falloff Curve",
                    items = CornerBlurFalloff.entries,
                    selected = layout.cornerBlurFalloff,
                    itemLabel = { it.label },
                    onSelected = { f -> viewModel.updateLayout { it.copy(cornerBlurFalloff = f) } }
                )
                StudioSliderRow(
                    label = "Outer Halo Rim Blur",
                    value = layout.outerHaloBlurDp,
                    valueRange = 0f..48f,
                    valueLabel = "${layout.outerHaloBlurDp.toInt()} dp",
                    onValueChange = { v -> viewModel.updateLayout { it.copy(outerHaloBlurDp = v) } }
                )
                StudioSliderRow(
                    label = "Top Edge Feather",
                    value = layout.edgeBlurTop,
                    valueRange = 0f..1f,
                    valueLabel = "${(layout.edgeBlurTop * 100).toInt()}%",
                    onValueChange = { v -> viewModel.updateLayout { it.copy(edgeBlurTop = v) } }
                )
                StudioSliderRow(
                    label = "Bottom Edge Feather",
                    value = layout.edgeBlurBottom,
                    valueRange = 0f..1f,
                    valueLabel = "${(layout.edgeBlurBottom * 100).toInt()}%",
                    onValueChange = { v -> viewModel.updateLayout { it.copy(edgeBlurBottom = v) } }
                )
                StudioSliderRow(
                    label = "Left Edge Feather",
                    value = layout.edgeBlurLeft,
                    valueRange = 0f..1f,
                    valueLabel = "${(layout.edgeBlurLeft * 100).toInt()}%",
                    onValueChange = { v -> viewModel.updateLayout { it.copy(edgeBlurLeft = v) } }
                )
                StudioSliderRow(
                    label = "Right Edge Feather",
                    value = layout.edgeBlurRight,
                    valueRange = 0f..1f,
                    valueLabel = "${(layout.edgeBlurRight * 100).toInt()}%",
                    onValueChange = { v -> viewModel.updateLayout { it.copy(edgeBlurRight = v) } }
                )
            }
        }

        // Frame Border & Burn-In Protection
        StudioSectionCard(
            title = "Frame Border & Burn-In Guard",
            icon = Icons.Rounded.BorderStyle
        ) {
            StudioToggleRow(
                title = "Show Media Frame Border",
                checked = layout.frameBorderEnabled,
                onCheckedChange = { b -> viewModel.updateLayout { it.copy(frameBorderEnabled = b) } }
            )
            if (layout.frameBorderEnabled) {
                StudioChipRow(
                    label = "Border Style",
                    items = FrameBorderStyle.entries,
                    selected = layout.frameBorderStyle,
                    itemLabel = { it.label },
                    onSelected = { s -> viewModel.updateLayout { it.copy(frameBorderStyle = s) } }
                )
                StudioSliderRow(
                    label = "Border Thickness",
                    value = layout.frameBorderWidthDp,
                    valueRange = 0.5f..12f,
                    valueLabel = "%.1f dp".format(layout.frameBorderWidthDp),
                    onValueChange = { w -> viewModel.updateLayout { it.copy(frameBorderWidthDp = w) } }
                )
                StudioSliderRow(
                    label = "Border Opacity",
                    value = layout.frameBorderOpacity,
                    valueRange = 0.1f..1f,
                    valueLabel = "${(layout.frameBorderOpacity * 100).toInt()}%",
                    onValueChange = { o -> viewModel.updateLayout { it.copy(frameBorderOpacity = o) } }
                )
                StudioColorRow(
                    label = "Border Primary Color",
                    selectedColorHex = layout.frameBorderColor,
                    onColorSelected = { c -> viewModel.updateLayout { it.copy(frameBorderColor = c) } }
                )
                StudioColorRow(
                    label = "Border Secondary Color",
                    selectedColorHex = layout.frameBorderSecondaryColor,
                    onColorSelected = { c -> viewModel.updateLayout { it.copy(frameBorderSecondaryColor = c) } }
                )
            }
            StudioToggleRow(
                title = "AMOLED Burn-In Pixel Shift",
                subtitle = "Periodically nudges layout by a few pixels",
                checked = layout.burnInShiftEnabled,
                onCheckedChange = { b -> viewModel.updateLayout { it.copy(burnInShiftEnabled = b) } }
            )
            if (layout.burnInShiftEnabled) {
                StudioSliderRow(
                    label = "Shift Interval",
                    value = layout.burnInShiftIntervalSec.toFloat(),
                    valueRange = 15f..300f,
                    valueLabel = "${layout.burnInShiftIntervalSec}s",
                    onValueChange = { s -> viewModel.updateLayout { it.copy(burnInShiftIntervalSec = s.toInt()) } }
                )
                StudioSliderRow(
                    label = "Shift Max Distance",
                    value = layout.burnInShiftDistanceDp,
                    valueRange = 2f..24f,
                    valueLabel = "${layout.burnInShiftDistanceDp.toInt()} dp",
                    onValueChange = { d -> viewModel.updateLayout { it.copy(burnInShiftDistanceDp = d) } }
                )
            }
        }

        // Edge Lighting, Widgets & Atmospheric Effects
        StudioSectionCard(
            title = "Edge Lighting & Screen Effects",
            subtitle = "Animated perimeter beams, starfield, scanlines & HUD",
            icon = Icons.Rounded.Widgets
        ) {
            StudioToggleRow(
                title = "Ambient Edge Lighting",
                checked = extras.edgeLightingEnabled,
                onCheckedChange = { e -> viewModel.updateExtras { it.copy(edgeLightingEnabled = e) } }
            )
            if (extras.edgeLightingEnabled) {
                StudioChipRow(
                    label = "Edge Lighting Style",
                    items = EdgeLightingStyle.entries,
                    selected = extras.edgeLightingStyle,
                    itemLabel = { it.label },
                    onSelected = { s -> viewModel.updateExtras { it.copy(edgeLightingStyle = s) } }
                )
                StudioChipRow(
                    label = "Active Condition",
                    items = EdgeLightingCondition.entries,
                    selected = extras.edgeLightingCondition,
                    itemLabel = { it.label },
                    onSelected = { c -> viewModel.updateExtras { it.copy(edgeLightingCondition = c) } }
                )
                StudioSliderRow(
                    label = "Edge Thickness",
                    value = extras.edgeLightingThicknessDp,
                    valueRange = 1f..16f,
                    valueLabel = "%.1f dp".format(extras.edgeLightingThicknessDp),
                    onValueChange = { t -> viewModel.updateExtras { it.copy(edgeLightingThicknessDp = t) } }
                )
                StudioSliderRow(
                    label = "Corner Curvature",
                    value = extras.edgeLightingCornerRadiusDp,
                    valueRange = 0f..64f,
                    valueLabel = "${extras.edgeLightingCornerRadiusDp.toInt()} dp",
                    onValueChange = { r -> viewModel.updateExtras { it.copy(edgeLightingCornerRadiusDp = r) } }
                )
                StudioSliderRow(
                    label = "Edge Animation Speed",
                    value = extras.edgeLightingSpeed,
                    valueRange = 0.25f..3f,
                    valueLabel = "%.2fx".format(extras.edgeLightingSpeed),
                    onValueChange = { s -> viewModel.updateExtras { it.copy(edgeLightingSpeed = s) } }
                )
                StudioSliderRow(
                    label = "Edge Opacity",
                    value = extras.edgeLightingOpacity,
                    valueRange = 0.1f..1f,
                    valueLabel = "${(extras.edgeLightingOpacity * 100).toInt()}%",
                    onValueChange = { o -> viewModel.updateExtras { it.copy(edgeLightingOpacity = o) } }
                )
                StudioColorRow(
                    label = "Edge Primary Color",
                    selectedColorHex = extras.edgeLightingPrimaryColor,
                    onColorSelected = { c -> viewModel.updateExtras { it.copy(edgeLightingPrimaryColor = c) } }
                )
                StudioColorRow(
                    label = "Edge Secondary Color",
                    selectedColorHex = extras.edgeLightingSecondaryColor,
                    onColorSelected = { c -> viewModel.updateExtras { it.copy(edgeLightingSecondaryColor = c) } }
                )
            }

            StudioToggleRow(
                title = "Fingerprint Unlock Visual Prompt",
                checked = extras.showFingerprintPrompt,
                onCheckedChange = { f -> viewModel.updateExtras { it.copy(showFingerprintPrompt = f) } }
            )
            if (extras.showFingerprintPrompt) {
                StudioChipRow(
                    label = "Fingerprint Style",
                    items = FingerprintPromptStyle.entries,
                    selected = extras.fingerprintStyle,
                    itemLabel = { it.label },
                    onSelected = { s -> viewModel.updateExtras { it.copy(fingerprintStyle = s) } }
                )
                StudioSliderRow(
                    label = "Fingerprint Size",
                    value = extras.fingerprintSizeDp,
                    valueRange = 32f..84f,
                    valueLabel = "${extras.fingerprintSizeDp.toInt()} dp",
                    onValueChange = { s -> viewModel.updateExtras { it.copy(fingerprintSizeDp = s) } }
                )
                StudioSliderRow(
                    label = "Fingerprint Vertical Position",
                    value = extras.fingerprintOffsetYPercent,
                    valueRange = -0.45f..0.45f,
                    valueLabel = "${(extras.fingerprintOffsetYPercent * 100).toInt()}%",
                    onValueChange = { y -> viewModel.updateExtras { it.copy(fingerprintOffsetYPercent = y) } }
                )
                StudioColorRow(
                    label = "Fingerprint Color",
                    selectedColorHex = extras.fingerprintColor,
                    onColorSelected = { c -> viewModel.updateExtras { it.copy(fingerprintColor = c) } }
                )
            }

            StudioToggleRow(
                title = "Day Progress Indicator",
                checked = extras.showDayProgress,
                onCheckedChange = { d -> viewModel.updateExtras { it.copy(showDayProgress = d) } }
            )
            if (extras.showDayProgress) {
                StudioChipRow(
                    label = "Day Progress Style",
                    items = DayProgressStyle.entries,
                    selected = extras.dayProgressStyle,
                    itemLabel = { it.label },
                    onSelected = { s -> viewModel.updateExtras { it.copy(dayProgressStyle = s) } }
                )
                StudioColorRow(
                    label = "Progress Color",
                    selectedColorHex = extras.dayProgressColor,
                    onColorSelected = { c -> viewModel.updateExtras { it.copy(dayProgressColor = c) } }
                )
            }
            StudioToggleRow(
                title = "Year Progress Badge",
                checked = extras.showYearProgress,
                onCheckedChange = { y -> viewModel.updateExtras { it.copy(showYearProgress = y) } }
            )
            StudioToggleRow(
                title = "AOD Session Elapsed Timer",
                checked = extras.showSessionTimer,
                onCheckedChange = { t -> viewModel.updateExtras { it.copy(showSessionTimer = t) } }
            )
            StudioToggleRow(
                title = "Custom Status Memo Chip",
                checked = extras.showMemoBadge,
                onCheckedChange = { m -> viewModel.updateExtras { it.copy(showMemoBadge = m) } }
            )
            if (extras.showMemoBadge) {
                StudioChipRow(
                    label = "Memo Icon",
                    items = MemoIconType.entries,
                    selected = extras.memoIcon,
                    itemLabel = { it.label },
                    onSelected = { ic -> viewModel.updateExtras { it.copy(memoIcon = ic) } }
                )
                OutlinedTextField(
                    value = extras.memoText,
                    onValueChange = { txt -> viewModel.updateExtras { it.copy(memoText = txt.take(28)) } },
                    label = { Text("Memo Text") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                StudioColorRow(
                    label = "Memo Chip Color",
                    selectedColorHex = extras.memoColor,
                    onColorSelected = { c -> viewModel.updateExtras { it.copy(memoColor = c) } }
                )
            }

            StudioToggleRow(
                title = "Clock–Media Divider Line",
                checked = extras.showDivider,
                onCheckedChange = { d -> viewModel.updateExtras { it.copy(showDivider = d) } }
            )
            if (extras.showDivider) {
                StudioChipRow(
                    label = "Divider Style",
                    items = DividerStyle.entries,
                    selected = extras.dividerStyle,
                    itemLabel = { it.label },
                    onSelected = { s -> viewModel.updateExtras { it.copy(dividerStyle = s) } }
                )
                StudioSliderRow(
                    label = "Divider Width",
                    value = extras.dividerWidthFraction,
                    valueRange = 0.15f..0.9f,
                    valueLabel = "${(extras.dividerWidthFraction * 100).toInt()}%",
                    onValueChange = { w -> viewModel.updateExtras { it.copy(dividerWidthFraction = w) } }
                )
                StudioColorRow(
                    label = "Divider Color",
                    selectedColorHex = extras.dividerColor,
                    onColorSelected = { c -> viewModel.updateExtras { it.copy(dividerColor = c) } }
                )
            }

            StudioToggleRow(
                title = "HUD Corner Brackets",
                checked = extras.showCornerBrackets,
                onCheckedChange = { b -> viewModel.updateExtras { it.copy(showCornerBrackets = b) } }
            )
            if (extras.showCornerBrackets) {
                StudioColorRow(
                    label = "Bracket Color",
                    selectedColorHex = extras.bracketColor,
                    onColorSelected = { c -> viewModel.updateExtras { it.copy(bracketColor = c) } }
                )
            }
            StudioToggleRow(
                title = "Full-Screen Vignette",
                checked = extras.vignetteEnabled,
                onCheckedChange = { v -> viewModel.updateExtras { it.copy(vignetteEnabled = v) } }
            )
            if (extras.vignetteEnabled) {
                StudioSliderRow(
                    label = "Vignette Strength",
                    value = extras.vignetteStrength,
                    valueRange = 0.1f..0.95f,
                    valueLabel = "${(extras.vignetteStrength * 100).toInt()}%",
                    onValueChange = { s -> viewModel.updateExtras { it.copy(vignetteStrength = s) } }
                )
            }
            StudioToggleRow(
                title = "Retro CRT Scanlines",
                checked = extras.scanlinesEnabled,
                onCheckedChange = { sc -> viewModel.updateExtras { it.copy(scanlinesEnabled = sc) } }
            )
            if (extras.scanlinesEnabled) {
                StudioSliderRow(
                    label = "Scanline Opacity",
                    value = extras.scanlinesOpacity,
                    valueRange = 0.05f..0.5f,
                    valueLabel = "${(extras.scanlinesOpacity * 100).toInt()}%",
                    onValueChange = { o -> viewModel.updateExtras { it.copy(scanlinesOpacity = o) } }
                )
            }
            StudioToggleRow(
                title = "Ambient Starfield Particles",
                checked = extras.starfieldEnabled,
                onCheckedChange = { st -> viewModel.updateExtras { it.copy(starfieldEnabled = st) } }
            )
            if (extras.starfieldEnabled) {
                StudioSliderRow(
                    label = "Star Count",
                    value = extras.starfieldCount.toFloat(),
                    valueRange = 5f..80f,
                    valueLabel = "${extras.starfieldCount}",
                    onValueChange = { c -> viewModel.updateExtras { it.copy(starfieldCount = c.toInt()) } }
                )
                StudioSliderRow(
                    label = "Star Drift Speed",
                    value = extras.starfieldSpeed,
                    valueRange = 0.2f..3f,
                    valueLabel = "%.2fx".format(extras.starfieldSpeed),
                    onValueChange = { sp -> viewModel.updateExtras { it.copy(starfieldSpeed = sp) } }
                )
                StudioColorRow(
                    label = "Star Color",
                    selectedColorHex = extras.starfieldColor,
                    onColorSelected = { c -> viewModel.updateExtras { it.copy(starfieldColor = c) } }
                )
            }
            StudioSliderRow(
                label = "Element Spacing Multiplier",
                value = extras.elementSpacingMultiplier,
                valueRange = 0.4f..2.2f,
                valueLabel = "%.2fx".format(extras.elementSpacingMultiplier),
                onValueChange = { m -> viewModel.updateExtras { it.copy(elementSpacingMultiplier = m) } }
            )
        }
    }
}
