package com.example.model

import com.example.ui.theme.AodFontFamily

object AodPresets {

    val builtInPresets: List<AodPreset> = listOf(
        AodPreset(
            id = "nebula_eclipse",
            name = "Nebula Eclipse",
            category = "Cosmic",
            description = "Pure black void, soft blurred squircle nebula, split Outfit clock & glowing battery pill",
            config = AodConfig(activePresetId = "nebula_eclipse")
        ),
        AodPreset(
            id = "cyber_torus",
            name = "Cyber Torus",
            category = "Sci-Fi",
            description = "Orbitron digital clock, hexagonal blurred portal, neon corner lights & power telemetry",
            config = AodConfig(
                activePresetId = "cyber_torus",
                media = MediaConfig(
                    sourceType = MediaSourceType.BUILTIN_ART,
                    builtinArtwork = BuiltinArtwork.CYBER_RING,
                    imageMotionEffect = ImageMotionEffect.ORBIT,
                    motionSpeed = 1.25f,
                    widthScale = 0.78f
                ),
                layout = LayoutShapeConfig(
                    pureBlackNoBg = true,
                    shapePreset = MediaShapePreset.HEXAGON,
                    blurredCornersEnabled = true,
                    cornerBlurIntensity = 0.72f,
                    frameBorderEnabled = true,
                    frameBorderStyle = FrameBorderStyle.NEON_GLOW,
                    frameBorderColor = 0xFF2DD4BF,
                    frameBorderSecondaryColor = 0xFFFBBF24
                ),
                clock = ClockConfig(
                    style = ClockStylePreset.MINIMAL_DIGITAL,
                    fontFamily = AodFontFamily.ORBITRON,
                    fontSizeSp = 54f,
                    showSeconds = true,
                    secondsStyle = SecondsStyle.RING,
                    use24Hour = true,
                    primaryColor = 0xFF2DD4BF,
                    secondaryColor = 0xFFFBBF24,
                    colorMode = ClockColorMode.GRADIENT_HORIZONTAL,
                    glowColor = 0xFF2DD4BF
                ),
                battery = BatteryConfig(
                    style = BatteryStylePreset.CIRCULAR_RING,
                    fontFamily = AodFontFamily.CHAKRA_PETCH,
                    chargingColor = 0xFF2DD4BF,
                    showVoltage = true
                ),
                extras = ExtrasConfig(
                    edgeLightingEnabled = true,
                    edgeLightingStyle = EdgeLightingStyle.CORNER_BRACKETS,
                    edgeLightingPrimaryColor = 0xFF2DD4BF,
                    edgeLightingSecondaryColor = 0xFFFBBF24,
                    showCornerBrackets = true,
                    bracketColor = 0xFF2DD4BF
                )
            )
        ),
        AodPreset(
            id = "zen_moon",
            name = "Zen Moonlight",
            category = "Luxury",
            description = "Editorial serif typography, arch-framed moonlight with deep blurred edges",
            config = AodConfig(
                activePresetId = "zen_moon",
                media = MediaConfig(
                    sourceType = MediaSourceType.BUILTIN_ART,
                    builtinArtwork = BuiltinArtwork.ZEN_MOON,
                    imageMotionEffect = ImageMotionEffect.KEN_BURNS,
                    motionSpeed = 0.6f,
                    aspectPreset = AspectRatioPreset.PORTRAIT_3_4,
                    widthScale = 0.72f
                ),
                layout = LayoutShapeConfig(
                    pureBlackNoBg = true,
                    shapePreset = MediaShapePreset.ARCH,
                    blurredCornersEnabled = true,
                    cornerBlurIntensity = 0.85f,
                    cornerBlurFalloff = CornerBlurFalloff.ULTRA_SOFT,
                    edgeBlurTop = 0.7f,
                    edgeBlurBottom = 0.8f,
                    edgeBlurLeft = 0.7f,
                    edgeBlurRight = 0.7f,
                    bgAmbientGlow = false
                ),
                clock = ClockConfig(
                    style = ClockStylePreset.EDITORIAL_SERIF,
                    placement = ClockPlacement.OVERLAY_TOP,
                    fontFamily = AodFontFamily.PLAYFAIR_DISPLAY,
                    fontSizeSp = 56f,
                    colorMode = ClockColorMode.SOLID,
                    primaryColor = 0xFFFDE68A,
                    glowEnabled = false,
                    dateFontFamily = AodFontFamily.CINZEL,
                    dateColor = 0xFFCBD5E1,
                    showSignature = true,
                    signatureText = "STILLNESS",
                    signatureColor = 0xFF94A3B8
                ),
                battery = BatteryConfig(
                    style = BatteryStylePreset.MINIMAL_TEXT,
                    fontFamily = AodFontFamily.CINZEL,
                    pillEnabled = false,
                    colorMode = BatteryColorMode.SOLID,
                    normalColor = 0xFFFDE68A
                ),
                extras = ExtrasConfig(
                    edgeLightingEnabled = false,
                    starfieldEnabled = true,
                    starfieldCount = 35,
                    starfieldColor = 0xFFFDE68A,
                    showDayProgress = true,
                    dayProgressStyle = DayProgressStyle.THIN_LINE,
                    dayProgressColor = 0xFFFDE68A
                )
            )
        ),
        AodPreset(
            id = "prism_portal",
            name = "Prism Portal",
            category = "Vivid",
            description = "Circular blurred crystal orb with neon outline clock & rainbow edge lighting",
            config = AodConfig(
                activePresetId = "prism_portal",
                media = MediaConfig(
                    sourceType = MediaSourceType.BUILTIN_ART,
                    builtinArtwork = BuiltinArtwork.PRISM_ORB,
                    imageMotionEffect = ImageMotionEffect.BREATHING,
                    widthScale = 0.74f
                ),
                layout = LayoutShapeConfig(
                    pureBlackNoBg = true,
                    shapePreset = MediaShapePreset.CIRCLE,
                    blurredCornersEnabled = true,
                    cornerBlurIntensity = 0.6f,
                    bgAmbientGlow = true,
                    bgGlowIntensity = 0.55f
                ),
                clock = ClockConfig(
                    style = ClockStylePreset.NEON_OUTLINE,
                    fontFamily = AodFontFamily.SYNE,
                    fontSizeSp = 60f,
                    outlineMode = true,
                    outlineWidthDp = 2.0f,
                    primaryColor = 0xFFF472B6,
                    secondaryColor = 0xFF34D399,
                    glowColor = 0xFFA78BFA
                ),
                battery = BatteryConfig(
                    style = BatteryStylePreset.LIGHTNING_BAR,
                    fontFamily = AodFontFamily.SPACE_GROTESK
                ),
                extras = ExtrasConfig(
                    edgeLightingEnabled = true,
                    edgeLightingStyle = EdgeLightingStyle.RAINBOW_NEON,
                    edgeLightingThicknessDp = 4f
                )
            )
        ),
        AodPreset(
            id = "retro_arcade",
            name = "Pixel Retro CRT",
            category = "Retro",
            description = "Silkscreen pixel clock, CRT scanlines, chamfered cut frame & 10-bar battery gauge",
            config = AodConfig(
                activePresetId = "retro_arcade",
                media = MediaConfig(
                    sourceType = MediaSourceType.BUILTIN_ART,
                    builtinArtwork = BuiltinArtwork.PROCEDURAL_WAVES,
                    tintMode = ColorTintMode.EMERALD,
                    tintIntensity = 0.5f,
                    widthScale = 0.82f,
                    aspectPreset = AspectRatioPreset.WIDE_16_9
                ),
                layout = LayoutShapeConfig(
                    pureBlackNoBg = true,
                    shapePreset = MediaShapePreset.ROUNDED,
                    cornerStyle = CornerStyle.CUT,
                    topLeftCornerDp = 28f,
                    topRightCornerDp = 28f,
                    bottomRightCornerDp = 28f,
                    bottomLeftCornerDp = 28f,
                    blurredCornersEnabled = true,
                    cornerBlurIntensity = 0.35f,
                    frameBorderEnabled = true,
                    frameBorderStyle = FrameBorderStyle.DASHED,
                    frameBorderColor = 0xFFA3E635
                ),
                clock = ClockConfig(
                    style = ClockStylePreset.RETRO_FLIP,
                    fontFamily = AodFontFamily.SILKSCREEN,
                    fontSizeSp = 44f,
                    primaryColor = 0xFFA3E635,
                    secondaryColor = 0xFF34D399,
                    dateFontFamily = AodFontFamily.JETBRAINS_MONO,
                    dateColor = 0xFFA3E635
                ),
                battery = BatteryConfig(
                    style = BatteryStylePreset.SEGMENTED_BARS,
                    fillStyle = BatteryFillStyle.SEGMENTS_10,
                    fontFamily = AodFontFamily.SILKSCREEN,
                    normalColor = 0xFFA3E635
                ),
                extras = ExtrasConfig(
                    edgeLightingEnabled = true,
                    edgeLightingStyle = EdgeLightingStyle.HORIZON,
                    edgeLightingPrimaryColor = 0xFFA3E635,
                    edgeLightingSecondaryColor = 0xFF34D399,
                    scanlinesEnabled = true,
                    scanlinesOpacity = 0.22f
                )
            )
        ),
        AodPreset(
            id = "stealth_analog",
            name = "Stealth Analog",
            category = "Minimal",
            description = "Skeleton analog watch dial over procedural eclipse with sleek battery arc",
            config = AodConfig(
                activePresetId = "stealth_analog",
                media = MediaConfig(
                    sourceType = MediaSourceType.BUILTIN_ART,
                    builtinArtwork = BuiltinArtwork.PROCEDURAL_ECLIPSE,
                    widthScale = 0.72f
                ),
                layout = LayoutShapeConfig(
                    pureBlackNoBg = true,
                    shapePreset = MediaShapePreset.CIRCLE,
                    blurredCornersEnabled = true,
                    cornerBlurIntensity = 0.7f
                ),
                clock = ClockConfig(
                    style = ClockStylePreset.ANALOG_SKELETON,
                    placement = ClockPlacement.OVERLAY_CENTER,
                    analogDialStyle = AnalogDialStyle.ROMAN,
                    analogHourHandStyle = AnalogHandStyle.SWORD,
                    analogMinuteHandStyle = AnalogHandStyle.TAPERED,
                    primaryColor = 0xFFE2E8F0,
                    secondaryColor = 0xFFFB923C,
                    datePosition = DatePosition.BELOW,
                    fontFamily = AodFontFamily.CINZEL
                ),
                battery = BatteryConfig(
                    style = BatteryStylePreset.HALF_ARC,
                    fontFamily = AodFontFamily.JETBRAINS_MONO
                ),
                extras = ExtrasConfig(
                    edgeLightingEnabled = false,
                    showFingerprintPrompt = true,
                    fingerprintStyle = FingerprintPromptStyle.RING,
                    fingerprintColor = 0xFFFB923C
                )
            )
        ),
        AodPreset(
            id = "stacked_poster",
            name = "Poster Condensed",
            category = "Bold",
            description = "Giant Bebas Neue stacked clock with blurred-edge floating card & liquid battery",
            config = AodConfig(
                activePresetId = "stacked_poster",
                media = MediaConfig(
                    sourceType = MediaSourceType.BUILTIN_ART,
                    builtinArtwork = BuiltinArtwork.PRISM_ORB,
                    widthScale = 0.65f,
                    aspectPreset = AspectRatioPreset.PORTRAIT_4_5
                ),
                layout = LayoutShapeConfig(
                    pureBlackNoBg = true,
                    anchor = PlacementAnchor.BOTTOM_CENTER,
                    offsetYPercent = -0.06f,
                    shapePreset = MediaShapePreset.LEAF,
                    blurredCornersEnabled = true,
                    cornerBlurIntensity = 0.78f
                ),
                clock = ClockConfig(
                    style = ClockStylePreset.STACKED_BOLD,
                    placement = ClockPlacement.TOP,
                    fontFamily = AodFontFamily.BEBAS_NEUE,
                    fontSizeSp = 84f,
                    lineHeightMultiplier = 0.85f,
                    colorMode = ClockColorMode.DUAL_TONE,
                    primaryColor = 0xFFFFFFFF,
                    secondaryColor = 0xFFF472B6
                ),
                battery = BatteryConfig(
                    style = BatteryStylePreset.INSIDE_ICON,
                    fillStyle = BatteryFillStyle.LIQUID_WAVE,
                    anchor = PlacementAnchor.TOP_RIGHT,
                    offsetYPercent = 0.03f,
                    offsetXPercent = -0.04f
                ),
                extras = ExtrasConfig(
                    edgeLightingEnabled = true,
                    edgeLightingStyle = EdgeLightingStyle.BREATHING,
                    edgeLightingPrimaryColor = 0xFFF472B6,
                    edgeLightingSecondaryColor = 0xFF38BDF8
                )
            )
        ),
        AodPreset(
            id = "binary_matrix",
            name = "Binary Matrix",
            category = "Geek",
            description = "True binary LED dot clock with Major Mono date & full battery telemetry",
            config = AodConfig(
                activePresetId = "binary_matrix",
                media = MediaConfig(
                    sourceType = MediaSourceType.BUILTIN_ART,
                    builtinArtwork = BuiltinArtwork.NEBULA,
                    saturation = 0.6f,
                    widthScale = 0.7f
                ),
                layout = LayoutShapeConfig(
                    pureBlackNoBg = true,
                    shapePreset = MediaShapePreset.DIAMOND,
                    blurredCornersEnabled = true,
                    cornerBlurIntensity = 0.6f
                ),
                clock = ClockConfig(
                    style = ClockStylePreset.BINARY_DOTS,
                    fontFamily = AodFontFamily.MAJOR_MONO,
                    primaryColor = 0xFF38BDF8,
                    secondaryColor = 0xFF818CF8,
                    showSeconds = true
                ),
                battery = BatteryConfig(
                    style = BatteryStylePreset.DETAILED_STATS,
                    showTemperature = true,
                    showVoltage = true,
                    fontFamily = AodFontFamily.JETBRAINS_MONO
                ),
                extras = ExtrasConfig(
                    edgeLightingEnabled = true,
                    edgeLightingStyle = EdgeLightingStyle.DUAL_SPLIT,
                    showMemoBadge = true,
                    memoIcon = MemoIconType.BOLT,
                    memoText = "SYSTEM ONLINE"
                )
            )
        )
    )
}
