package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

enum class AodFontFamily(
    val displayName: String,
    val category: String,
    val fontFamily: FontFamily
) {
    OUTFIT("Outfit", "Geometric", FontFamily(Font(R.font.outfit, FontWeight.Normal))),
    SPACE_GROTESK("Space Grotesk", "Tech Sans", FontFamily(Font(R.font.space_grotesk, FontWeight.Normal))),
    JETBRAINS_MONO("JetBrains Mono", "Monospace", FontFamily(Font(R.font.jetbrains_mono, FontWeight.Normal))),
    ORBITRON("Orbitron", "Sci-Fi", FontFamily(Font(R.font.orbitron, FontWeight.Normal))),
    PLAYFAIR_DISPLAY("Playfair Display", "Editorial Serif", FontFamily(Font(R.font.playfair_display, FontWeight.Normal))),
    BEBAS_NEUE("Bebas Neue", "Condensed", FontFamily(Font(R.font.bebas_neue, FontWeight.Normal))),
    SYNE("Syne", "Avant-Garde", FontFamily(Font(R.font.syne, FontWeight.Normal))),
    FRAUNCES("Fraunces", "Soft Serif", FontFamily(Font(R.font.fraunces, FontWeight.Normal))),
    MAJOR_MONO("Major Mono", "Art Mono", FontFamily(Font(R.font.major_mono_display, FontWeight.Normal))),
    CHAKRA_PETCH("Chakra Petch", "Mecha", FontFamily(Font(R.font.chakra_petch, FontWeight.Normal))),
    SILKSCREEN("Silkscreen", "Pixel Retro", FontFamily(Font(R.font.silkscreen, FontWeight.Normal))),
    AUDIOWIDE("Audiowide", "Wide Future", FontFamily(Font(R.font.audiowide, FontWeight.Normal))),
    CINZEL("Cinzel", "Classical", FontFamily(Font(R.font.cinzel, FontWeight.Normal))),
    RIGHTEOUS("Righteous", "Rounded Bold", FontFamily(Font(R.font.righteous, FontWeight.Normal))),
    PLUS_JAKARTA("Plus Jakarta Sans", "Clean UI", FontFamily(Font(R.font.plus_jakarta_sans, FontWeight.Normal))),
    SYSTEM_SANS("System Sans", "System", FontFamily.SansSerif),
    SYSTEM_MONO("System Mono", "System", FontFamily.Monospace)
}

val StudioDisplayFont = AodFontFamily.OUTFIT.fontFamily
val StudioBodyFont = AodFontFamily.PLUS_JAKARTA.fontFamily
val StudioMonoFont = AodFontFamily.JETBRAINS_MONO.fontFamily

val Typography = Typography(
    displayLarge = TextStyle(
        fontFamily = StudioDisplayFont,
        fontWeight = FontWeight.Bold,
        fontSize = 36.sp,
        lineHeight = 42.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = StudioDisplayFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp,
        lineHeight = 30.sp
    ),
    titleLarge = TextStyle(
        fontFamily = StudioDisplayFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 26.sp
    ),
    titleMedium = TextStyle(
        fontFamily = StudioBodyFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = StudioBodyFont,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = StudioBodyFont,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    labelLarge = TextStyle(
        fontFamily = StudioBodyFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    labelSmall = TextStyle(
        fontFamily = StudioMonoFont,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp
    )
)
