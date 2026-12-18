package io.github.facciofatica.sorso.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import io.github.facciofatica.sorso.R

/** Colours of one theme. Names follow the role in the design, not the hue. */
@Immutable
data class SorsoPalette(
    val isDark: Boolean,
    val background: Color,
    val water: Color,
    val waveBack: Color,
    val drop: Color,
    val content: Color,
    /** Light theme: text is white drawn with "difference", so it reads on both paper and water. */
    val contentUsesDifference: Boolean,
    val accentDot: Color,
    val tile: Color,
    val tileContent: Color,
    val tileBorder: Color,
    val tileHighlight: Color,
    val tileHighlightContent: Color,
    val tileHighlightBorder: Color,
    val toast: Color,
    val toastContent: Color,
    val toastAction: Color,
    val toastActionContent: Color,
    /** Bottom sheets (Altra quantità, Sorsi di oggi). */
    val sheet: Color,
    val sheetContent: Color,
    val sheetMuted: Color,
    val sheetLine: Color,
    val sheetChip: Color,
    val accent: Color,
    val accentContent: Color,
    /** Pages on plain background (streak, settings, first start). */
    val page: Color,
    val muted: Color,
    val line: Color,
    val card: Color,
    val streak: Color,
    val streakContent: Color,
    val reachedDay: Color,
    val reachedDayContent: Color,
    val strataA: Color,
    val strataB: Color,
    val tankBorder: Color,
)

val CartaCobalto = SorsoPalette(
    isDark = false,
    background = Color(0xFFF1ECE2),
    water = Color(0xFF2340E8),
    waveBack = Color(0xFF6F83F2),
    drop = Color(0xFF2340E8),
    content = Color.White,
    contentUsesDifference = true,
    // Drawn in "difference": over the paper this comes out as the cobalt dot of the other pages.
    accentDot = Color(0xFFCEAC00),
    tile = Color(0xFF111111),
    tileContent = Color(0xFFF1ECE2),
    tileBorder = Color.Transparent,
    tileHighlight = Color(0xFFF1ECE2),
    tileHighlightContent = Color(0xFF111111),
    // Without an outline the paper tile vanishes on the paper background when the glass is empty.
    tileHighlightBorder = Color(0xFF111111),
    toast = Color(0xFF111111),
    toastContent = Color(0xFFF1ECE2),
    toastAction = Color(0xFFF1ECE2),
    toastActionContent = Color(0xFF111111),
    sheet = Color.White,
    sheetContent = Color(0xFF111111),
    sheetMuted = Color(0xFF4A4740),
    sheetLine = Color(0x24111111),
    sheetChip = Color(0xFFF1ECE2),
    accent = Color(0xFF2340E8),
    accentContent = Color.White,
    page = Color(0xFF111111),
    muted = Color(0xFF4A4740),
    line = Color(0x24111111),
    card = Color.White,
    streak = Color(0xFF2340E8),
    streakContent = Color.White,
    reachedDay = Color(0xFFB9C3F7),
    reachedDayContent = Color(0xFF111111),
    strataA = Color(0xFFA9B5F4),
    strataB = Color(0xFFB9C3F7),
    tankBorder = Color(0xFF111111),
)

val NotteTurchese = SorsoPalette(
    isDark = true,
    background = Color(0xFF06141B),
    water = Color(0xFF0A857B),
    waveBack = Color(0xFF07655E),
    drop = Color(0xFF5FE3D3),
    content = Color.White,
    contentUsesDifference = false,
    accentDot = Color(0xFFE4FF5C),
    tile = Color(0x6B06141B),
    tileContent = Color.White,
    tileBorder = Color(0x24FFFFFF),
    tileHighlight = Color(0xFFE4FF5C),
    tileHighlightContent = Color(0xFF06141B),
    tileHighlightBorder = Color.Transparent,
    toast = Color(0xFF06141B),
    toastContent = Color.White,
    toastAction = Color(0xFFE4FF5C),
    toastActionContent = Color(0xFF06141B),
    sheet = Color(0xFF0E222B),
    sheetContent = Color.White,
    sheetMuted = Color(0xB8FFFFFF),
    sheetLine = Color(0x24FFFFFF),
    sheetChip = Color(0x14FFFFFF),
    accent = Color(0xFFE4FF5C),
    accentContent = Color(0xFF06141B),
    page = Color.White,
    muted = Color(0xB8FFFFFF),
    line = Color(0x1FFFFFFF),
    card = Color(0x0FFFFFFF),
    streak = Color(0xFFE4FF5C),
    streakContent = Color(0xFF06141B),
    reachedDay = Color(0xFF0A857B),
    reachedDayContent = Color.White,
    strataA = Color(0xFF0C9488),
    strataB = Color(0xFF0A857B),
    tankBorder = Color(0x38FFFFFF),
)

@OptIn(ExperimentalTextApi::class)
private fun bricolage(weight: Int, opsz: Float) = Font(
    resId = R.font.bricolage_grotesque,
    weight = FontWeight(weight),
    variationSettings = FontVariation.Settings(
        FontVariation.weight(weight),
        FontVariation.Setting("opsz", opsz),
    ),
)

/** Bricolage Grotesque, a single variable font file. */
val Bricolage = FontFamily(
    bricolage(400, 14f),
    bricolage(500, 14f),
    bricolage(600, 14f),
    bricolage(700, 24f),
    bricolage(800, 24f),
)

/** Same family tuned for the big number (optical size 96). */
val BricolageDisplay = FontFamily(bricolage(800, 96f))

val LocalPalette = staticCompositionLocalOf { CartaCobalto }

@Composable
fun SorsoTheme(dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalPalette provides if (dark) NotteTurchese else CartaCobalto, content = content)
}
