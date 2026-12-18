package com.example.model

import com.example.ui.theme.AodFontFamily
import com.squareup.moshi.JsonClass

enum class MediaSourceType(val label: String) {
    BUILTIN_ART("Built-in Art"),
    IMAGE("Image"),
    GIF("Animated GIF"),
    VIDEO_MP4("MP4 Video")
}

enum class BuiltinArtwork(val label: String, val subtitle: String) {
    NEBULA("Cosmic Nebula", "Electric cyan & magenta swirl"),
    CYBER_RING("Cyber Torus", "Holographic geometric ring"),
    ZEN_MOON("Zen Moon", "Luminous moon over ocean"),
    PRISM_ORB("Prism Orb", "Refractive crystal light"),
    PROCEDURAL_ECLIPSE("Live Eclipse", "Procedural solar corona"),
    PROCEDURAL_WAVES("Live Aurora", "Procedural OLED waves")
}

enum class LoopMode(val label: String) {
    INFINITE("Infinite Loop"),
    BOUNCE("Pulse Restart"),
    ONCE_FREEZE("Play Once & Freeze"),
    ONCE_FADE("Play Once & Fade")
}

enum class ImageMotionEffect(val label: String) {
    NONE("Static"),
    BREATHING("Breathing Pulse"),
    FLOAT("Gentle Float"),
    KEN_BURNS("Slow Ken Burns"),
    ORBIT("Subtle Orbit"),
    DRIFT("Horizon Drift")
}

enum class MediaFitMode(val label: String) {
    CONTAIN("Fit"),
    COVER("Crop"),
    FILL("Stretch"),
    ORIGINAL("Center")
}

enum class ColorTintMode(val label: String) {
    NONE("Original"),
    SEPIA("Sepia"),
    CYANOTYPE("Cyanotype"),
    CRIMSON("Crimson Night"),
    EMERALD("Emerald Matrix"),
    AMBER("Warm Amber"),
    VIOLET("Violet Neon"),
    CUSTOM("Custom Tint")
}

enum class AspectRatioPreset(val label: String, val ratio: Float?) {
    ORIGINAL("Auto", null),
    SQUARE("1:1", 1f),
    PORTRAIT_4_5("4:5", 0.8f),
    PORTRAIT_3_4("3:4", 0.75f),
    TALL_9_16("9:16", 9f / 16f),
    WIDE_16_9("16:9", 16f / 9f),
    CUSTOM("Custom", null)
}

enum class PlacementAnchor(val label: String, val normX: Float, val normY: Float) {
    TOP_LEFT("Top Left", -1f, -1f),
    TOP_CENTER("Top", 0f, -1f),
    TOP_RIGHT("Top Right", 1f, -1f),
    CENTER_LEFT("Left", -1f, 0f),
    CENTER("Center", 0f, 0f),
    CENTER_RIGHT("Right", 1f, 0f),
    BOTTOM_LEFT("Bottom Left", -1f, 1f),
    BOTTOM_CENTER("Bottom", 0f, 1f),
    BOTTOM_RIGHT("Bottom Right", 1f, 1f)
}

enum class MediaShapePreset(val label: String) {
    RECTANGLE("Rectangle"),
    ROUNDED("Rounded"),
    SQUIRCLE("Squircle"),
    CIRCLE("Circle"),
    PILL("Pill"),
    DIAMOND("Diamond"),
    HEXAGON("Hexagon"),
    OCTAGON("Octagon"),
    ARCH("Arch"),
    LEAF("Leaf"),
    STARBURST("Scallop"),
    CUSTOM("Custom Corners")
}

enum class CornerStyle(val label: String) {
    ROUNDED("Rounded"),
    CUT("Chamfer Cut"),
    CONCAVE("Scoop")
}

enum class CornerBlurFalloff(val label: String) {
    TIGHT("Tight"),
    SMOOTH("Smooth"),
    WIDE("Wide"),
    ULTRA_SOFT("Ultra Soft")
}

enum class FrameBorderStyle(val label: String) {
    SOLID("Solid"),
    DASHED("Dashed"),
    DOTTED("Dotted"),
    DOUBLE("Double"),
    NEON_GLOW("Neon Glow"),
    GRADIENT("Gradient")
}

enum class BgOverlayPattern(val label: String) {
    NONE("Pure"),
    DOTS("Micro Dots"),
    SCANLINES("Scanlines"),
    GRID("Subtle Grid"),
    STARLIGHT("Starlight")
}

enum class ClockStylePreset(val label: String) {
    MINIMAL_DIGITAL("Minimal Digital"),
    STACKED_BOLD("Stacked Vertical"),
    SPLIT_WEIGHT("Split Contrast"),
    ANALOG_CLASSIC("Analog Classic"),
    ANALOG_MINIMAL("Analog Minimal"),
    ANALOG_SKELETON("Analog Skeleton"),
    BINARY_DOTS("Binary Matrix"),
    WORD_CLOCK("Word Clock"),
    RETRO_FLIP("Retro Flip Cards"),
    CIRCULAR_ARC("Orbital Ring"),
    EDITORIAL_SERIF("Editorial Serif"),
    NEON_OUTLINE("Neon Hollow")
}

enum class ClockPlacement(val label: String) {
    TOP("Top of Screen"),
    ABOVE_MEDIA("Above Media"),
    OVERLAY_TOP("Media Top"),
    OVERLAY_CENTER("Media Center"),
    OVERLAY_BOTTOM("Media Bottom"),
    BELOW_MEDIA("Below Media"),
    BOTTOM("Bottom of Screen")
}

enum class SecondsStyle(val label: String) {
    INLINE("Inline"),
    SUPERSCRIPT("Superscript"),
    SUBSCRIPT("Subscript"),
    RING("Pulse Ring"),
    DOT("Beat Dot")
}

enum class SeparatorStyle(val label: String, val glyph: String) {
    COLON("Colon :", ":"),
    DOT("Dot •", "•"),
    SLASH("Slash /", "/"),
    DASH("Dash –", "–"),
    SPACE("Space", " "),
    NONE("None", "")
}

enum class ClockColorMode(val label: String) {
    SOLID("Solid"),
    GRADIENT_VERTICAL("Vertical Grad"),
    GRADIENT_HORIZONTAL("Horizontal Grad"),
    DUAL_TONE("Dual Hour/Min"),
    AURORA("Aurora Prism")
}

enum class AnalogDialStyle(val label: String) {
    NONE("Clean"),
    MINIMAL_TICKS("12 Ticks"),
    FULL_TICKS("60 Ticks"),
    NUMERALS("Numerals"),
    DOTS("Dots"),
    ROMAN("Roman")
}

enum class AnalogHandStyle(val label: String) {
    LINE("Clean Line"),
    TAPERED("Tapered"),
    SWORD("Sword"),
    PILL("Modern Pill"),
    HOLLOW("Skeleton")
}

enum class DateFormatStyle(val label: String, val pattern: String) {
    SHORT_DAY_MONTH("Fri, Dec 17", "EEE, MMM d"),
    FULL_DAY_MONTH("Friday, December 17", "EEEE, MMMM d"),
    NUMERIC_DOT("17.12.2026", "dd.MM.yyyy"),
    ISO_DATE("2026-12-17", "yyyy-MM-dd"),
    COMPACT("DEC 17", "MMM d"),
    DAY_ONLY("FRIDAY", "EEEE")
}

enum class DatePosition(val label: String) {
    ABOVE("Above Clock"),
    BELOW("Below Clock"),
    INLINE("Beside Clock")
}

enum class BatteryStylePreset(val label: String) {
    MINIMAL_TEXT("Minimal %"),
    PILL_BADGE("Glass Pill"),
    CLASSIC_HORIZONTAL("Horizontal Icon"),
    VERTICAL_ICON("Vertical Icon"),
    CIRCULAR_RING("Circular Gauge"),
    HALF_ARC("Arc Meter"),
    SEGMENTED_BARS("Segmented Bars"),
    LIGHTNING_BAR("Power Bar"),
    DETAILED_STATS("Telemetry Readout"),
    INSIDE_ICON("% Inside Cell")
}

enum class BatteryFillStyle(val label: String) {
    SOLID("Solid"),
    SEGMENTS_4("4 Bars"),
    SEGMENTS_10("10 Bars"),
    LIQUID_WAVE("Liquid Wave"),
    GRADIENT("Gradient")
}

enum class BatteryColorMode(val label: String) {
    DYNAMIC("Dynamic Level"),
    SOLID("Custom Solid"),
    MATCH_CLOCK("Match Clock")
}

enum class ChargingAnimStyle(val label: String) {
    NONE("Static"),
    PULSE_GLOW("Pulse Glow"),
    SHIMMER("Shimmer Wave"),
    ROTATING_RING("Spin Ring"),
    RISING_FILL("Rising Fill")
}

enum class EdgeLightingStyle(val label: String) {
    SOLID_FRAME("Solid Rim"),
    COMET("Running Comet"),
    BREATHING("Breathing Glow"),
    DUAL_SPLIT("Dual Split"),
    CORNER_BRACKETS("Corner Lights"),
    HORIZON("Top & Bottom"),
    RAINBOW_NEON("Prismatic Neon")
}

enum class EdgeLightingCondition(val label: String) {
    ALWAYS("Always Active"),
    CHARGING("While Charging"),
    LOW_BATTERY("Low Battery"),
    PREVIEW_PULSE("Breathing Accent")
}

enum class FingerprintPromptStyle(val label: String) {
    CLASSIC("Fingerprint"),
    CONCENTRIC("Concentric Pulse"),
    RING("Minimal Ring"),
    LOCK("Padlock")
}

enum class DayProgressStyle(val label: String) {
    THIN_LINE("Sleek Line"),
    PILL_BAR("Pill Bar"),
    MINI_ARC("Mini Ring")
}

enum class DividerStyle(val label: String) {
    SOLID("Solid Line"),
    GRADIENT_FADE("Gradient Fade"),
    DOTTED("Dotted"),
    DIAMOND("Diamond Center")
}

enum class MemoIconType(val label: String) {
    SPARKLES("Sparkles"),
    MOON("Moon"),
    BOLT("Bolt"),
    STAR("Star"),
    HEART("Heart"),
    MUSIC("Music"),
    SHIELD("Shield"),
    COFFEE("Coffee"),
    FLAME("Flame")
}

enum class AodDuration(val label: String, val seconds: Int?) {
    SEC_5("5s", 5),
    SEC_15("15s", 15),
    SEC_30("30s", 30),
    NEVER("Never", null)
}

enum class BrightnessMode(val label: String) {
    AUTO_DIM("Auto OLED Dim"),
    MANUAL("Manual"),
    ULTRA_LOW("Ultra-Low Night")
}

enum class ActivationMode(val label: String) {
    ALWAYS_ON_SCREEN_OFF("Always on Screen Off"),
    ONLY_CHARGING("Only When Charging"),
    ABOVE_BATTERY("Above Battery %"),
    SCHEDULED("Scheduled Hours")
}

enum class DismissGesture(val label: String) {
    DOUBLE_TAP("Double Tap"),
    SINGLE_TAP("Single Tap"),
    SWIPE_UP("Swipe Up"),
    LONG_PRESS("Long Press")
}

enum class OrientationLock(val label: String) {
    PORTRAIT("Portrait"),
    LANDSCAPE("Landscape"),
    AUTO("Auto")
}

enum class LayerOrder(val label: String) {
    FRONT("In Front of Media"),
    BEHIND("Behind Media")
}

enum class AodFontWeightOption(val label: String, val weight: Int) {
    THIN("Thin", 100),
    LIGHT("Light", 300),
    REGULAR("Regular", 400),
    MEDIUM("Medium", 500),
    SEMIBOLD("SemiBold", 600),
    BOLD("Bold", 700),
    BLACK("Black", 900)
}

@JsonClass(generateAdapter = true)
data class MediaConfig(
    val sourceType: MediaSourceType = MediaSourceType.BUILTIN_ART,
    val builtinArtwork: BuiltinArtwork = BuiltinArtwork.NEBULA,
    val customUri: String? = null,
    val customMimeType: String? = null,
    val playbackSpeed: Float = 1.0f,
    val loopMode: LoopMode = LoopMode.INFINITE,
    val muteAudio: Boolean = true,
    val audioVolume: Float = 0.0f,
    val imageMotionEffect: ImageMotionEffect = ImageMotionEffect.BREATHING,
    val motionSpeed: Float = 1.0f,
    val motionAmplitude: Float = 0.45f,
    val fitMode: MediaFitMode = MediaFitMode.COVER,
    val opacity: Float = 1.0f,
    val brightness: Float = 0.92f,
    val contrast: Float = 1.05f,
    val saturation: Float = 1.0f,
    val tintMode: ColorTintMode = ColorTintMode.NONE,
    val customTintColor: Long = 0xFF38BDF8,
    val tintIntensity: Float = 0.35f,
    val invertColors: Boolean = false,
    val flipHorizontal: Boolean = false,
    val flipVertical: Boolean = false,
    val rotationDegrees: Float = 0f,
    val widthScale: Float = 0.76f,
    val aspectPreset: AspectRatioPreset = AspectRatioPreset.SQUARE,
    val customAspectRatio: Float = 1.0f,
    val fadeInMs: Int = 550,
    val fadeOutMs: Int = 450,
    val pauseMotionOnLowBattery: Boolean = true,
    val gifSmoothInterpolation: Boolean = true
)

@JsonClass(generateAdapter = true)
data class LayoutShapeConfig(
    val pureBlackNoBg: Boolean = true,
    val customBgColor: Long = 0xFF070B14,
    val bgAmbientGlow: Boolean = true,
    val bgGlowRadiusDp: Float = 36f,
    val bgGlowIntensity: Float = 0.4f,
    val bgOverlayPattern: BgOverlayPattern = BgOverlayPattern.NONE,
    val anchor: PlacementAnchor = PlacementAnchor.CENTER,
    val offsetXPercent: Float = 0f,
    val offsetYPercent: Float = 0.04f,
    val edgePaddingDp: Float = 16f,
    val shapePreset: MediaShapePreset = MediaShapePreset.SQUIRCLE,
    val cornerStyle: CornerStyle = CornerStyle.ROUNDED,
    val uniformCorners: Boolean = true,
    val topLeftCornerDp: Float = 44f,
    val topRightCornerDp: Float = 44f,
    val bottomRightCornerDp: Float = 44f,
    val bottomLeftCornerDp: Float = 44f,
    val blurredCornersEnabled: Boolean = true,
    val cornerBlurIntensity: Float = 0.65f,
    val cornerBlurFalloff: CornerBlurFalloff = CornerBlurFalloff.SMOOTH,
    val edgeBlurTop: Float = 0.55f,
    val edgeBlurBottom: Float = 0.55f,
    val edgeBlurLeft: Float = 0.55f,
    val edgeBlurRight: Float = 0.55f,
    val outerHaloBlurDp: Float = 16f,
    val frameBorderEnabled: Boolean = false,
    val frameBorderWidthDp: Float = 2f,
    val frameBorderStyle: FrameBorderStyle = FrameBorderStyle.GRADIENT,
    val frameBorderColor: Long = 0xFF38BDF8,
    val frameBorderSecondaryColor: Long = 0xFFA78BFA,
    val frameBorderOpacity: Float = 0.7f,
    val burnInShiftEnabled: Boolean = true,
    val burnInShiftIntervalSec: Int = 60,
    val burnInShiftDistanceDp: Float = 8f
)

@JsonClass(generateAdapter = true)
data class ClockConfig(
    val showClock: Boolean = true,
    val style: ClockStylePreset = ClockStylePreset.SPLIT_WEIGHT,
    val placement: ClockPlacement = ClockPlacement.TOP,
    val offsetXPercent: Float = 0f,
    val offsetYPercent: Float = 0f,
    val scale: Float = 1.0f,
    val opacity: Float = 0.96f,
    val rotationDegrees: Float = 0f,
    val fontFamily: AodFontFamily = AodFontFamily.OUTFIT,
    val fontWeight: AodFontWeightOption = AodFontWeightOption.BOLD,
    val splitHourMinuteWeight: Boolean = true,
    val hourWeight: AodFontWeightOption = AodFontWeightOption.BOLD,
    val minuteWeight: AodFontWeightOption = AodFontWeightOption.LIGHT,
    val fontSizeSp: Float = 62f,
    val letterSpacingSp: Float = 1.5f,
    val lineHeightMultiplier: Float = 0.92f,
    val use24Hour: Boolean = false,
    val leadingZero: Boolean = true,
    val showSeconds: Boolean = false,
    val secondsStyle: SecondsStyle = SecondsStyle.SUPERSCRIPT,
    val showAmPm: Boolean = true,
    val blinkingColon: Boolean = true,
    val separatorStyle: SeparatorStyle = SeparatorStyle.COLON,
    val tabularNumerals: Boolean = true,
    val colorMode: ClockColorMode = ClockColorMode.GRADIENT_VERTICAL,
    val primaryColor: Long = 0xFFF8FAFC,
    val secondaryColor: Long = 0xFF38BDF8,
    val glowEnabled: Boolean = true,
    val glowRadiusDp: Float = 12f,
    val glowColor: Long = 0xFF38BDF8,
    val outlineMode: Boolean = false,
    val outlineWidthDp: Float = 1.5f,
    val pillEnabled: Boolean = false,
    val pillColor: Long = 0xFF0F172A,
    val pillOpacity: Float = 0.65f,
    val pillBorderEnabled: Boolean = true,
    val pillCornerRadiusDp: Float = 24f,
    val analogDialStyle: AnalogDialStyle = AnalogDialStyle.MINIMAL_TICKS,
    val analogHourHandStyle: AnalogHandStyle = AnalogHandStyle.TAPERED,
    val analogMinuteHandStyle: AnalogHandStyle = AnalogHandStyle.LINE,
    val analogShowSecondHand: Boolean = true,
    val analogSmoothSweep: Boolean = true,
    val analogCenterCapDot: Boolean = true,
    val analogRingThicknessDp: Float = 2.5f,
    val showDate: Boolean = true,
    val dateFormat: DateFormatStyle = DateFormatStyle.SHORT_DAY_MONTH,
    val datePosition: DatePosition = DatePosition.BELOW,
    val dateMatchClockFont: Boolean = false,
    val dateFontFamily: AodFontFamily = AodFontFamily.JETBRAINS_MONO,
    val dateFontSizeSp: Float = 13f,
    val dateColor: Long = 0xFF94A3B8,
    val dateUppercase: Boolean = true,
    val dateLetterSpacingSp: Float = 2.2f,
    val showSignature: Boolean = false,
    val signatureText: String = "ECLIPSE STUDIO",
    val signatureFontSizeSp: Float = 11f,
    val signatureColor: Long = 0xFF64748B,
    val layerOrder: LayerOrder = LayerOrder.FRONT
)

@JsonClass(generateAdapter = true)
data class BatteryConfig(
    val showBattery: Boolean = true,
    val style: BatteryStylePreset = BatteryStylePreset.PILL_BADGE,
    val anchor: PlacementAnchor = PlacementAnchor.BOTTOM_CENTER,
    val offsetXPercent: Float = 0f,
    val offsetYPercent: Float = -0.04f,
    val scale: Float = 1.0f,
    val opacity: Float = 0.94f,
    val matchClockFont: Boolean = false,
    val fontFamily: AodFontFamily = AodFontFamily.JETBRAINS_MONO,
    val fontSizeSp: Float = 14f,
    val fontWeight: AodFontWeightOption = AodFontWeightOption.SEMIBOLD,
    val letterSpacingSp: Float = 0.8f,
    val showPercentSign: Boolean = true,
    val showIcon: Boolean = true,
    val iconHorizontal: Boolean = true,
    val fillStyle: BatteryFillStyle = BatteryFillStyle.GRADIENT,
    val colorMode: BatteryColorMode = BatteryColorMode.DYNAMIC,
    val normalColor: Long = 0xFF34D399,
    val mediumColor: Long = 0xFFFBBF24,
    val lowColor: Long = 0xFFF87171,
    val chargingColor: Long = 0xFF38BDF8,
    val lowThreshold: Int = 20,
    val showChargingBolt: Boolean = true,
    val chargingAnimStyle: ChargingAnimStyle = ChargingAnimStyle.PULSE_GLOW,
    val showChargingLabel: Boolean = true,
    val showTemperature: Boolean = false,
    val temperatureCelsius: Boolean = true,
    val showVoltage: Boolean = false,
    val pillEnabled: Boolean = true,
    val pillBorderEnabled: Boolean = true,
    val pillCornerRadiusDp: Float = 20f,
    val ringThicknessDp: Float = 4f,
    val ringTrackOpacity: Float = 0.22f,
    val iconCornerRadiusDp: Float = 4f,
    val glowEnabled: Boolean = false,
    val glowColor: Long = 0xFF34D399,
    val glowRadiusDp: Float = 8f,
    val lowBatteryPulse: Boolean = true,
    val hideWhenFull: Boolean = false,
    val showOnlyWhenCharging: Boolean = false,
    val layerOrder: LayerOrder = LayerOrder.FRONT
)

@JsonClass(generateAdapter = true)
data class ExtrasConfig(
    val edgeLightingEnabled: Boolean = true,
    val edgeLightingStyle: EdgeLightingStyle = EdgeLightingStyle.COMET,
    val edgeLightingThicknessDp: Float = 3f,
    val edgeLightingCornerRadiusDp: Float = 36f,
    val edgeLightingPrimaryColor: Long = 0xFF38BDF8,
    val edgeLightingSecondaryColor: Long = 0xFFA78BFA,
    val edgeLightingSpeed: Float = 1.0f,
    val edgeLightingOpacity: Float = 0.85f,
    val edgeLightingGlowBlurDp: Float = 10f,
    val edgeLightingCondition: EdgeLightingCondition = EdgeLightingCondition.ALWAYS,
    val showFingerprintPrompt: Boolean = false,
    val fingerprintStyle: FingerprintPromptStyle = FingerprintPromptStyle.CONCENTRIC,
    val fingerprintColor: Long = 0xFF38BDF8,
    val fingerprintSizeDp: Float = 48f,
    val fingerprintOffsetYPercent: Float = 0.36f,
    val showDayProgress: Boolean = false,
    val dayProgressStyle: DayProgressStyle = DayProgressStyle.PILL_BAR,
    val dayProgressColor: Long = 0xFFA78BFA,
    val showYearProgress: Boolean = false,
    val showMemoBadge: Boolean = false,
    val memoIcon: MemoIconType = MemoIconType.SPARKLES,
    val memoText: String = "Stay Focused",
    val memoColor: Long = 0xFF38BDF8,
    val showSessionTimer: Boolean = false,
    val showDivider: Boolean = false,
    val dividerStyle: DividerStyle = DividerStyle.GRADIENT_FADE,
    val dividerWidthFraction: Float = 0.45f,
    val dividerThicknessDp: Float = 1.5f,
    val dividerColor: Long = 0xFF38BDF8,
    val showCornerBrackets: Boolean = false,
    val bracketColor: Long = 0xFF38BDF8,
    val vignetteEnabled: Boolean = false,
    val vignetteStrength: Float = 0.45f,
    val scanlinesEnabled: Boolean = false,
    val scanlinesOpacity: Float = 0.14f,
    val starfieldEnabled: Boolean = false,
    val starfieldCount: Int = 28,
    val starfieldSpeed: Float = 0.8f,
    val starfieldColor: Long = 0xFFFFFFFF,
    val elementSpacingMultiplier: Float = 1.0f
)

@JsonClass(generateAdapter = true)
data class BehaviorConfig(
    val serviceEnabled: Boolean = false,
    val duration: AodDuration = AodDuration.SEC_15,
    val fadeWarningBeforeTimeout: Boolean = true,
    val brightnessMode: BrightnessMode = BrightnessMode.AUTO_DIM,
    val manualBrightness: Float = 0.35f,
    val nightDimEnabled: Boolean = true,
    val nightDimStartHour: Int = 22,
    val nightDimEndHour: Int = 7,
    val nightDimBrightness: Float = 0.15f,
    val activationMode: ActivationMode = ActivationMode.ALWAYS_ON_SCREEN_OFF,
    val minBatteryThreshold: Int = 10,
    val scheduleStartHour: Int = 7,
    val scheduleEndHour: Int = 23,
    val dismissGesture: DismissGesture = DismissGesture.DOUBLE_TAP,
    val tapToBrighten: Boolean = true,
    val pocketDetection: Boolean = true,
    val motionToWake: Boolean = false,
    val orientationLock: OrientationLock = OrientationLock.PORTRAIT,
    val immersiveSticky: Boolean = true,
    val showDismissHint: Boolean = true,
    val keepCpuAwakeForMotion: Boolean = true,
    val hapticFeedback: Boolean = true,
    val volumeButtonsDismiss: Boolean = true,
    val autoStartOnBoot: Boolean = false,
    val silentNotification: Boolean = true
)

@JsonClass(generateAdapter = true)
data class AodConfig(
    val activePresetId: String = "nebula_eclipse",
    val media: MediaConfig = MediaConfig(),
    val layout: LayoutShapeConfig = LayoutShapeConfig(),
    val clock: ClockConfig = ClockConfig(),
    val battery: BatteryConfig = BatteryConfig(),
    val extras: ExtrasConfig = ExtrasConfig(),
    val behavior: BehaviorConfig = BehaviorConfig()
)

@JsonClass(generateAdapter = true)
data class AodPreset(
    val id: String,
    val name: String,
    val category: String,
    val description: String,
    val isBuiltIn: Boolean = true,
    val config: AodConfig
)
