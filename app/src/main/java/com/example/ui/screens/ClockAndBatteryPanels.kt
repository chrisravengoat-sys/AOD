package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.ColorLens
import androidx.compose.material.icons.rounded.FontDownload
import androidx.compose.material.icons.rounded.Watch
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.model.AnalogDialStyle
import com.example.model.AnalogHandStyle
import com.example.model.AodFontWeightOption
import com.example.model.BatteryColorMode
import com.example.model.BatteryFillStyle
import com.example.model.BatteryStylePreset
import com.example.model.ChargingAnimStyle
import com.example.model.ClockColorMode
import com.example.model.ClockPlacement
import com.example.model.ClockStylePreset
import com.example.model.DateFormatStyle
import com.example.model.DatePosition
import com.example.model.LayerOrder
import com.example.model.SecondsStyle
import com.example.model.SeparatorStyle
import com.example.viewmodel.AodStudioUiState
import com.example.viewmodel.AodStudioViewModel

@Composable
fun ClockAndBatteryPanel(
    state: AodStudioUiState,
    viewModel: AodStudioViewModel
) {
    val clock = state.config.clock
    val battery = state.config.battery

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Clock Face & Placement
        StudioSectionCard(
            title = "Clock Widget Studio",
            subtitle = "12 clock styles, placement, scale & layering",
            icon = Icons.Rounded.AccessTime,
            badge = clock.style.label
        ) {
            StudioToggleRow(
                title = "Show Clock Widget",
                checked = clock.showClock,
                onCheckedChange = { s -> viewModel.updateClock { it.copy(showClock = s) } }
            )
            if (clock.showClock) {
                StudioChipRow(
                    label = "Clock Face Style",
                    items = ClockStylePreset.entries,
                    selected = clock.style,
                    itemLabel = { it.label },
                    onSelected = { st -> viewModel.updateClock { it.copy(style = st) } }
                )
                StudioChipRow(
                    label = "Clock Placement",
                    items = ClockPlacement.entries,
                    selected = clock.placement,
                    itemLabel = { it.label },
                    onSelected = { p -> viewModel.updateClock { it.copy(placement = p) } }
                )
                StudioChipRow(
                    label = "Layer Depth",
                    items = LayerOrder.entries,
                    selected = clock.layerOrder,
                    itemLabel = { it.label },
                    onSelected = { l -> viewModel.updateClock { it.copy(layerOrder = l) } }
                )
                StudioSliderRow(
                    label = "Clock Fine X Offset",
                    value = clock.offsetXPercent,
                    valueRange = -1f..1f,
                    valueLabel = "${(clock.offsetXPercent * 100).toInt()}%",
                    onValueChange = { x -> viewModel.updateClock { it.copy(offsetXPercent = x) } }
                )
                StudioSliderRow(
                    label = "Clock Fine Y Offset",
                    value = clock.offsetYPercent,
                    valueRange = -1f..1f,
                    valueLabel = "${(clock.offsetYPercent * 100).toInt()}%",
                    onValueChange = { y -> viewModel.updateClock { it.copy(offsetYPercent = y) } }
                )
                StudioSliderRow(
                    label = "Clock Scale",
                    value = clock.scale,
                    valueRange = 0.5f..2.0f,
                    valueLabel = "%.2fx".format(clock.scale),
                    onValueChange = { sc -> viewModel.updateClock { it.copy(scale = sc) } }
                )
                StudioSliderRow(
                    label = "Clock Opacity",
                    value = clock.opacity,
                    valueRange = 0.1f..1.0f,
                    valueLabel = "${(clock.opacity * 100).toInt()}%",
                    onValueChange = { o -> viewModel.updateClock { it.copy(opacity = o) } }
                )
                StudioSliderRow(
                    label = "Clock Tilt Rotation",
                    value = clock.rotationDegrees,
                    valueRange = -45f..45f,
                    valueLabel = "${clock.rotationDegrees.toInt()}°",
                    onValueChange = { r -> viewModel.updateClock { it.copy(rotationDegrees = r) } }
                )
            }
        }

        // Custom Fonts & Typography
        if (clock.showClock) {
            StudioSectionCard(
                title = "Custom Fonts & Typography",
                subtitle = "17 bundled fonts, split hour/minute weights & formatting",
                icon = Icons.Rounded.FontDownload,
                badge = clock.fontFamily.displayName
            ) {
                FontFamilyPickerRow(
                    label = "Clock Font Family",
                    selected = clock.fontFamily,
                    onSelected = { f -> viewModel.updateClock { it.copy(fontFamily = f) } }
                )
                StudioChipRow(
                    label = "Global Font Weight",
                    items = AodFontWeightOption.entries,
                    selected = clock.fontWeight,
                    itemLabel = { it.label },
                    onSelected = { w -> viewModel.updateClock { it.copy(fontWeight = w) } }
                )
                StudioToggleRow(
                    title = "Split Hour / Minute Font Weights",
                    subtitle = "Pair bold hours with ultra-light minutes",
                    checked = clock.splitHourMinuteWeight,
                    onCheckedChange = { sp -> viewModel.updateClock { it.copy(splitHourMinuteWeight = sp) } }
                )
                if (clock.splitHourMinuteWeight) {
                    StudioChipRow(
                        label = "Hour Weight",
                        items = AodFontWeightOption.entries,
                        selected = clock.hourWeight,
                        itemLabel = { it.label },
                        onSelected = { hw -> viewModel.updateClock { it.copy(hourWeight = hw) } }
                    )
                    StudioChipRow(
                        label = "Minute Weight",
                        items = AodFontWeightOption.entries,
                        selected = clock.minuteWeight,
                        itemLabel = { it.label },
                        onSelected = { mw -> viewModel.updateClock { it.copy(minuteWeight = mw) } }
                    )
                }
                StudioSliderRow(
                    label = "Clock Font Size",
                    value = clock.fontSizeSp,
                    valueRange = 20f..116f,
                    valueLabel = "${clock.fontSizeSp.toInt()} sp",
                    onValueChange = { sz -> viewModel.updateClock { it.copy(fontSizeSp = sz) } }
                )
                StudioSliderRow(
                    label = "Letter Spacing",
                    value = clock.letterSpacingSp,
                    valueRange = -4f..16f,
                    valueLabel = "%.1f sp".format(clock.letterSpacingSp),
                    onValueChange = { ls -> viewModel.updateClock { it.copy(letterSpacingSp = ls) } }
                )
                StudioSliderRow(
                    label = "Stacked Line Height",
                    value = clock.lineHeightMultiplier,
                    valueRange = 0.72f..1.4f,
                    valueLabel = "%.2fx".format(clock.lineHeightMultiplier),
                    onValueChange = { lh -> viewModel.updateClock { it.copy(lineHeightMultiplier = lh) } }
                )
                StudioToggleRow(
                    title = "24-Hour Time Format",
                    checked = clock.use24Hour,
                    onCheckedChange = { u24 -> viewModel.updateClock { it.copy(use24Hour = u24) } }
                )
                StudioToggleRow(
                    title = "Leading Zero on Hours (09 vs 9)",
                    checked = clock.leadingZero,
                    onCheckedChange = { lz -> viewModel.updateClock { it.copy(leadingZero = lz) } }
                )
                if (!clock.use24Hour) {
                    StudioToggleRow(
                        title = "Show AM / PM Indicator",
                        checked = clock.showAmPm,
                        onCheckedChange = { ap -> viewModel.updateClock { it.copy(showAmPm = ap) } }
                    )
                }
                StudioToggleRow(
                    title = "Show Live Seconds",
                    checked = clock.showSeconds,
                    onCheckedChange = { sec -> viewModel.updateClock { it.copy(showSeconds = sec) } }
                )
                if (clock.showSeconds) {
                    StudioChipRow(
                        label = "Seconds Style",
                        items = SecondsStyle.entries,
                        selected = clock.secondsStyle,
                        itemLabel = { it.label },
                        onSelected = { ss -> viewModel.updateClock { it.copy(secondsStyle = ss) } }
                    )
                }
                StudioToggleRow(
                    title = "Blinking Time Separator",
                    checked = clock.blinkingColon,
                    onCheckedChange = { bl -> viewModel.updateClock { it.copy(blinkingColon = bl) } }
                )
                StudioChipRow(
                    label = "Separator Glyph",
                    items = SeparatorStyle.entries,
                    selected = clock.separatorStyle,
                    itemLabel = { it.label },
                    onSelected = { sep -> viewModel.updateClock { it.copy(separatorStyle = sep) } }
                )
                StudioToggleRow(
                    title = "Tabular Monospace Numerals",
                    checked = clock.tabularNumerals,
                    onCheckedChange = { tab -> viewModel.updateClock { it.copy(tabularNumerals = tab) } }
                )
            }

            // Clock Color, Glow, Outline & Pill
            StudioSectionCard(
                title = "Clock Colors, Glow & Pill Backdrop",
                icon = Icons.Rounded.ColorLens
            ) {
                StudioChipRow(
                    label = "Clock Color Mode",
                    items = ClockColorMode.entries,
                    selected = clock.colorMode,
                    itemLabel = { it.label },
                    onSelected = { cm -> viewModel.updateClock { it.copy(colorMode = cm) } }
                )
                StudioColorRow(
                    label = "Primary / Hour Color",
                    selectedColorHex = clock.primaryColor,
                    onColorSelected = { c -> viewModel.updateClock { it.copy(primaryColor = c) } }
                )
                StudioColorRow(
                    label = "Secondary / Minute Color",
                    selectedColorHex = clock.secondaryColor,
                    onColorSelected = { c -> viewModel.updateClock { it.copy(secondaryColor = c) } }
                )
                StudioToggleRow(
                    title = "Phosphor Text Glow",
                    checked = clock.glowEnabled,
                    onCheckedChange = { g -> viewModel.updateClock { it.copy(glowEnabled = g) } }
                )
                if (clock.glowEnabled) {
                    StudioSliderRow(
                        label = "Glow Radius",
                        value = clock.glowRadiusDp,
                        valueRange = 2f..32f,
                        valueLabel = "${clock.glowRadiusDp.toInt()} dp",
                        onValueChange = { r -> viewModel.updateClock { it.copy(glowRadiusDp = r) } }
                    )
                    StudioColorRow(
                        label = "Glow Color",
                        selectedColorHex = clock.glowColor,
                        onColorSelected = { c -> viewModel.updateClock { it.copy(glowColor = c) } }
                    )
                }
                StudioToggleRow(
                    title = "Hollow Outline Stroke Numerals",
                    checked = clock.outlineMode,
                    onCheckedChange = { o -> viewModel.updateClock { it.copy(outlineMode = o) } }
                )
                if (clock.outlineMode) {
                    StudioSliderRow(
                        label = "Outline Stroke Width",
                        value = clock.outlineWidthDp,
                        valueRange = 0.5f..5f,
                        valueLabel = "%.1f dp".format(clock.outlineWidthDp),
                        onValueChange = { w -> viewModel.updateClock { it.copy(outlineWidthDp = w) } }
                    )
                }
                StudioToggleRow(
                    title = "Translucent Clock Pill Card",
                    checked = clock.pillEnabled,
                    onCheckedChange = { p -> viewModel.updateClock { it.copy(pillEnabled = p) } }
                )
                if (clock.pillEnabled) {
                    StudioColorRow(
                        label = "Pill Card Color",
                        selectedColorHex = clock.pillColor,
                        onColorSelected = { c -> viewModel.updateClock { it.copy(pillColor = c) } }
                    )
                    StudioSliderRow(
                        label = "Pill Opacity",
                        value = clock.pillOpacity,
                        valueRange = 0.1f..1f,
                        valueLabel = "${(clock.pillOpacity * 100).toInt()}%",
                        onValueChange = { op -> viewModel.updateClock { it.copy(pillOpacity = op) } }
                    )
                    StudioSliderRow(
                        label = "Pill Corner Radius",
                        value = clock.pillCornerRadiusDp,
                        valueRange = 4f..48f,
                        valueLabel = "${clock.pillCornerRadiusDp.toInt()} dp",
                        onValueChange = { r -> viewModel.updateClock { it.copy(pillCornerRadiusDp = r) } }
                    )
                    StudioToggleRow(
                        title = "Pill Hairline Border",
                        checked = clock.pillBorderEnabled,
                        onCheckedChange = { pb -> viewModel.updateClock { it.copy(pillBorderEnabled = pb) } }
                    )
                }
            }

            // Analog Watch Dial Controls
            if (clock.style == ClockStylePreset.ANALOG_CLASSIC ||
                clock.style == ClockStylePreset.ANALOG_MINIMAL ||
                clock.style == ClockStylePreset.ANALOG_SKELETON
            ) {
                StudioSectionCard(
                    title = "Analog Dial & Hands",
                    icon = Icons.Rounded.Watch
                ) {
                    StudioChipRow(
                        label = "Dial Markings",
                        items = AnalogDialStyle.entries,
                        selected = clock.analogDialStyle,
                        itemLabel = { it.label },
                        onSelected = { d -> viewModel.updateClock { it.copy(analogDialStyle = d) } }
                    )
                    StudioChipRow(
                        label = "Hour Hand Shape",
                        items = AnalogHandStyle.entries,
                        selected = clock.analogHourHandStyle,
                        itemLabel = { it.label },
                        onSelected = { h -> viewModel.updateClock { it.copy(analogHourHandStyle = h) } }
                    )
                    StudioChipRow(
                        label = "Minute Hand Shape",
                        items = AnalogHandStyle.entries,
                        selected = clock.analogMinuteHandStyle,
                        itemLabel = { it.label },
                        onSelected = { m -> viewModel.updateClock { it.copy(analogMinuteHandStyle = m) } }
                    )
                    StudioSliderRow(
                        label = "Bezel Ring Thickness",
                        value = clock.analogRingThicknessDp,
                        valueRange = 0.5f..8f,
                        valueLabel = "%.1f dp".format(clock.analogRingThicknessDp),
                        onValueChange = { t -> viewModel.updateClock { it.copy(analogRingThicknessDp = t) } }
                    )
                    StudioToggleRow(
                        title = "Show Second Hand",
                        checked = clock.analogShowSecondHand,
                        onCheckedChange = { s -> viewModel.updateClock { it.copy(analogShowSecondHand = s) } }
                    )
                    StudioToggleRow(
                        title = "Smooth Mechanical Sweep",
                        checked = clock.analogSmoothSweep,
                        onCheckedChange = { sw -> viewModel.updateClock { it.copy(analogSmoothSweep = sw) } }
                    )
                    StudioToggleRow(
                        title = "Center Pivot Cap",
                        checked = clock.analogCenterCapDot,
                        onCheckedChange = { c -> viewModel.updateClock { it.copy(analogCenterCapDot = c) } }
                    )
                }
            }

            // Date & Custom Signature
            StudioSectionCard(
                title = "Date & Personal Signature",
                icon = Icons.Rounded.CalendarToday
            ) {
                StudioToggleRow(
                    title = "Show Date",
                    checked = clock.showDate,
                    onCheckedChange = { d -> viewModel.updateClock { it.copy(showDate = d) } }
                )
                if (clock.showDate) {
                    StudioChipRow(
                        label = "Date Format",
                        items = DateFormatStyle.entries,
                        selected = clock.dateFormat,
                        itemLabel = { it.label },
                        onSelected = { df -> viewModel.updateClock { it.copy(dateFormat = df) } }
                    )
                    StudioChipRow(
                        label = "Date Position",
                        items = DatePosition.entries,
                        selected = clock.datePosition,
                        itemLabel = { it.label },
                        onSelected = { dp -> viewModel.updateClock { it.copy(datePosition = dp) } }
                    )
                    StudioToggleRow(
                        title = "Match Clock Font",
                        checked = clock.dateMatchClockFont,
                        onCheckedChange = { m -> viewModel.updateClock { it.copy(dateMatchClockFont = m) } }
                    )
                    if (!clock.dateMatchClockFont) {
                        FontFamilyPickerRow(
                            label = "Date Font Family",
                            selected = clock.dateFontFamily,
                            onSelected = { f -> viewModel.updateClock { it.copy(dateFontFamily = f) } }
                        )
                    }
                    StudioSliderRow(
                        label = "Date Font Size",
                        value = clock.dateFontSizeSp,
                        valueRange = 10f..28f,
                        valueLabel = "${clock.dateFontSizeSp.toInt()} sp",
                        onValueChange = { sz -> viewModel.updateClock { it.copy(dateFontSizeSp = sz) } }
                    )
                    StudioSliderRow(
                        label = "Date Letter Spacing",
                        value = clock.dateLetterSpacingSp,
                        valueRange = 0f..8f,
                        valueLabel = "%.1f sp".format(clock.dateLetterSpacingSp),
                        onValueChange = { ls -> viewModel.updateClock { it.copy(dateLetterSpacingSp = ls) } }
                    )
                    StudioToggleRow(
                        title = "Uppercase Date",
                        checked = clock.dateUppercase,
                        onCheckedChange = { uc -> viewModel.updateClock { it.copy(dateUppercase = uc) } }
                    )
                    StudioColorRow(
                        label = "Date Color",
                        selectedColorHex = clock.dateColor,
                        onColorSelected = { c -> viewModel.updateClock { it.copy(dateColor = c) } }
                    )
                }

                StudioToggleRow(
                    title = "Show Personal Signature / Quote",
                    checked = clock.showSignature,
                    onCheckedChange = { sig -> viewModel.updateClock { it.copy(showSignature = sig) } }
                )
                if (clock.showSignature) {
                    OutlinedTextField(
                        value = clock.signatureText,
                        onValueChange = { txt -> viewModel.updateClock { it.copy(signatureText = txt.take(36)) } },
                        label = { Text("Signature Text") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    StudioSliderRow(
                        label = "Signature Size",
                        value = clock.signatureFontSizeSp,
                        valueRange = 9f..22f,
                        valueLabel = "${clock.signatureFontSizeSp.toInt()} sp",
                        onValueChange = { sz -> viewModel.updateClock { it.copy(signatureFontSizeSp = sz) } }
                    )
                    StudioColorRow(
                        label = "Signature Color",
                        selectedColorHex = clock.signatureColor,
                        onColorSelected = { c -> viewModel.updateClock { it.copy(signatureColor = c) } }
                    )
                }
            }
        }

        // Battery Percentage Indicators
        StudioSectionCard(
            title = "Battery Percentage Indicators",
            subtitle = "10 live gauge styles, charging anims, temp & voltage",
            icon = Icons.Rounded.BatteryChargingFull,
            badge = "${state.telemetry.levelPercent}%"
        ) {
            StudioToggleRow(
                title = "Show Battery Percentage Indicator",
                checked = battery.showBattery,
                onCheckedChange = { b -> viewModel.updateBattery { it.copy(showBattery = b) } }
            )
            if (battery.showBattery) {
                StudioChipRow(
                    label = "Indicator Style",
                    items = BatteryStylePreset.entries,
                    selected = battery.style,
                    itemLabel = { it.label },
                    onSelected = { st -> viewModel.updateBattery { it.copy(style = st) } }
                )
                Placement9PointGrid(
                    label = "Battery Indicator Placement",
                    selected = battery.anchor,
                    onSelected = { a -> viewModel.updateBattery { it.copy(anchor = a) } }
                )
                StudioSliderRow(
                    label = "Battery Horizontal Offset",
                    value = battery.offsetXPercent,
                    valueRange = -1f..1f,
                    valueLabel = "${(battery.offsetXPercent * 100).toInt()}%",
                    onValueChange = { x -> viewModel.updateBattery { it.copy(offsetXPercent = x) } }
                )
                StudioSliderRow(
                    label = "Battery Vertical Offset",
                    value = battery.offsetYPercent,
                    valueRange = -1f..1f,
                    valueLabel = "${(battery.offsetYPercent * 100).toInt()}%",
                    onValueChange = { y -> viewModel.updateBattery { it.copy(offsetYPercent = y) } }
                )
                StudioSliderRow(
                    label = "Battery Scale",
                    value = battery.scale,
                    valueRange = 0.5f..2.0f,
                    valueLabel = "%.2fx".format(battery.scale),
                    onValueChange = { sc -> viewModel.updateBattery { it.copy(scale = sc) } }
                )
                StudioSliderRow(
                    label = "Battery Opacity",
                    value = battery.opacity,
                    valueRange = 0.1f..1.0f,
                    valueLabel = "${(battery.opacity * 100).toInt()}%",
                    onValueChange = { o -> viewModel.updateBattery { it.copy(opacity = o) } }
                )
                StudioToggleRow(
                    title = "Match Clock Font",
                    checked = battery.matchClockFont,
                    onCheckedChange = { m -> viewModel.updateBattery { it.copy(matchClockFont = m) } }
                )
                if (!battery.matchClockFont) {
                    FontFamilyPickerRow(
                        label = "Battery Font Family",
                        selected = battery.fontFamily,
                        onSelected = { f -> viewModel.updateBattery { it.copy(fontFamily = f) } }
                    )
                }
                StudioSliderRow(
                    label = "Battery Font Size",
                    value = battery.fontSizeSp,
                    valueRange = 10f..34f,
                    valueLabel = "${battery.fontSizeSp.toInt()} sp",
                    onValueChange = { sz -> viewModel.updateBattery { it.copy(fontSizeSp = sz) } }
                )
                StudioChipRow(
                    label = "Battery Font Weight",
                    items = AodFontWeightOption.entries,
                    selected = battery.fontWeight,
                    itemLabel = { it.label },
                    onSelected = { w -> viewModel.updateBattery { it.copy(fontWeight = w) } }
                )
                StudioToggleRow(
                    title = "Show % Symbol",
                    checked = battery.showPercentSign,
                    onCheckedChange = { p -> viewModel.updateBattery { it.copy(showPercentSign = p) } }
                )
                StudioToggleRow(
                    title = "Show Battery Cell Icon",
                    checked = battery.showIcon,
                    onCheckedChange = { ic -> viewModel.updateBattery { it.copy(showIcon = ic) } }
                )
                StudioToggleRow(
                    title = "Horizontal Icon Orientation",
                    checked = battery.iconHorizontal,
                    onCheckedChange = { h -> viewModel.updateBattery { it.copy(iconHorizontal = h) } }
                )
                StudioChipRow(
                    label = "Battery Fill Style",
                    items = BatteryFillStyle.entries,
                    selected = battery.fillStyle,
                    itemLabel = { it.label },
                    onSelected = { fs -> viewModel.updateBattery { it.copy(fillStyle = fs) } }
                )
                StudioChipRow(
                    label = "Color Mode",
                    items = BatteryColorMode.entries,
                    selected = battery.colorMode,
                    itemLabel = { it.label },
                    onSelected = { cm -> viewModel.updateBattery { it.copy(colorMode = cm) } }
                )
                StudioColorRow(
                    label = "Normal / Solid Color (>50%)",
                    selectedColorHex = battery.normalColor,
                    onColorSelected = { c -> viewModel.updateBattery { it.copy(normalColor = c) } }
                )
                StudioColorRow(
                    label = "Medium Level Color (21–50%)",
                    selectedColorHex = battery.mediumColor,
                    onColorSelected = { c -> viewModel.updateBattery { it.copy(mediumColor = c) } }
                )
                StudioColorRow(
                    label = "Low Battery Color",
                    selectedColorHex = battery.lowColor,
                    onColorSelected = { c -> viewModel.updateBattery { it.copy(lowColor = c) } }
                )
                StudioColorRow(
                    label = "Charging Color",
                    selectedColorHex = battery.chargingColor,
                    onColorSelected = { c -> viewModel.updateBattery { it.copy(chargingColor = c) } }
                )
                StudioSliderRow(
                    label = "Low Battery Threshold",
                    value = battery.lowThreshold.toFloat(),
                    valueRange = 10f..35f,
                    valueLabel = "${battery.lowThreshold}%",
                    onValueChange = { th -> viewModel.updateBattery { it.copy(lowThreshold = th.toInt()) } }
                )
                StudioChipRow(
                    label = "Charging Animation",
                    items = ChargingAnimStyle.entries,
                    selected = battery.chargingAnimStyle,
                    itemLabel = { it.label },
                    onSelected = { ca -> viewModel.updateBattery { it.copy(chargingAnimStyle = ca) } }
                )
                StudioToggleRow(
                    title = "Show Charging Bolt & Label",
                    checked = battery.showChargingBolt,
                    onCheckedChange = { b -> viewModel.updateBattery { it.copy(showChargingBolt = b, showChargingLabel = b) } }
                )
                StudioToggleRow(
                    title = "Live Sensor Temperature (°C / °F)",
                    checked = battery.showTemperature,
                    onCheckedChange = { t -> viewModel.updateBattery { it.copy(showTemperature = t) } }
                )
                if (battery.showTemperature) {
                    StudioToggleRow(
                        title = "Use Celsius (°C)",
                        checked = battery.temperatureCelsius,
                        onCheckedChange = { c -> viewModel.updateBattery { it.copy(temperatureCelsius = c) } }
                    )
                }
                StudioToggleRow(
                    title = "Live Cell Voltage (V)",
                    checked = battery.showVoltage,
                    onCheckedChange = { v -> viewModel.updateBattery { it.copy(showVoltage = v) } }
                )
                StudioToggleRow(
                    title = "Pill Badge Container",
                    checked = battery.pillEnabled,
                    onCheckedChange = { p -> viewModel.updateBattery { it.copy(pillEnabled = p) } }
                )
                if (battery.pillEnabled) {
                    StudioToggleRow(
                        title = "Pill Border",
                        checked = battery.pillBorderEnabled,
                        onCheckedChange = { pb -> viewModel.updateBattery { it.copy(pillBorderEnabled = pb) } }
                    )
                    StudioSliderRow(
                        label = "Pill Corner Radius",
                        value = battery.pillCornerRadiusDp,
                        valueRange = 2f..32f,
                        valueLabel = "${battery.pillCornerRadiusDp.toInt()} dp",
                        onValueChange = { r -> viewModel.updateBattery { it.copy(pillCornerRadiusDp = r) } }
                    )
                }
                StudioSliderRow(
                    label = "Ring / Arc Stroke Thickness",
                    value = battery.ringThicknessDp,
                    valueRange = 1.5f..10f,
                    valueLabel = "%.1f dp".format(battery.ringThicknessDp),
                    onValueChange = { rt -> viewModel.updateBattery { it.copy(ringThicknessDp = rt) } }
                )
                StudioToggleRow(
                    title = "Battery Phosphor Glow",
                    checked = battery.glowEnabled,
                    onCheckedChange = { g -> viewModel.updateBattery { it.copy(glowEnabled = g) } }
                )
                StudioToggleRow(
                    title = "Low Battery Pulse Warning",
                    checked = battery.lowBatteryPulse,
                    onCheckedChange = { lp -> viewModel.updateBattery { it.copy(lowBatteryPulse = lp) } }
                )
                StudioToggleRow(
                    title = "Hide When 100% Full",
                    checked = battery.hideWhenFull,
                    onCheckedChange = { hf -> viewModel.updateBattery { it.copy(hideWhenFull = hf) } }
                )
                StudioToggleRow(
                    title = "Show Only While Charging",
                    checked = battery.showOnlyWhenCharging,
                    onCheckedChange = { oc -> viewModel.updateBattery { it.copy(showOnlyWhenCharging = oc) } }
                )
            }
        }
    }
}
