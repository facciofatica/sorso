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
import io.github.facciofatica.sorso.data.ColorTheme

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
    /** Light coloured themes: white text recoloured by hand, ink above the water and paper below. */
    val contentTwoTone: Boolean = false,
)

val CartaCobalto = SorsoPalette(
    isDark = false,
    background = Color(0xFFF1ECE2),
    water = Color(0xFF2340E8),
    waveBack = Color(0xFF6F83F2),
    drop = Color(0xFF2340E8),
    content = Color.White,
    // White text recoloured by hand: ink above the water, paper below (user's choice, 18 dec).
    contentUsesDifference = false,
    contentTwoTone = true,
    accentDot = Color(0xFF2340E8),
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

// Sostenitore colour pairs: same structure, other water. Light themes keep the paper.

val CartaCorallo = CartaCobalto.copy(
    water = Color(0xFFE0492F),
    waveBack = Color(0xFFF08A73),
    drop = Color(0xFFE0492F),
    // Difference over the paper gives the coral dot.
    accentDot = Color(0xFF11A3B3),
    accent = Color(0xFFE0492F),
    streak = Color(0xFFE0492F),
    reachedDay = Color(0xFFF6C2B6),
    strataA = Color(0xFFF2A897),
    strataB = Color(0xFFF6C2B6),
)

val NotteAmbra = NotteTurchese.copy(
    background = Color(0xFF170D10),
    water = Color(0xFFB4412D),
    waveBack = Color(0xFF8A2F22),
    drop = Color(0xFFFF9C85),
    accentDot = Color(0xFFFFC94D),
    tile = Color(0x6B170D10),
    tileHighlight = Color(0xFFFFC94D),
    tileHighlightContent = Color(0xFF170D10),
    toast = Color(0xFF170D10),
    toastAction = Color(0xFFFFC94D),
    toastActionContent = Color(0xFF170D10),
    sheet = Color(0xFF2A171B),
    accent = Color(0xFFFFC94D),
    accentContent = Color(0xFF170D10),
    streak = Color(0xFFFFC94D),
    streakContent = Color(0xFF170D10),
    reachedDay = Color(0xFFB4412D),
    strataA = Color(0xFFC54E38),
    strataB = Color(0xFFB4412D),
)

val CartaBosco = CartaCobalto.copy(
    water = Color(0xFF1E7A4C),
    waveBack = Color(0xFF64A886),
    drop = Color(0xFF1E7A4C),
    accentDot = Color(0xFFD37296),
    accent = Color(0xFF1E7A4C),
    streak = Color(0xFF1E7A4C),
    reachedDay = Color(0xFFB4D8C4),
    strataA = Color(0xFF9CCBB2),
    strataB = Color(0xFFB4D8C4),
)

val NotteMuschio = NotteTurchese.copy(
    background = Color(0xFF0A1410),
    water = Color(0xFF2E7D4F),
    waveBack = Color(0xFF1E5D39),
    drop = Color(0xFF8FE3B0),
    accentDot = Color(0xFFF2C14E),
    tile = Color(0x6B0A1410),
    tileHighlight = Color(0xFFF2C14E),
    tileHighlightContent = Color(0xFF0A1410),
    toast = Color(0xFF0A1410),
    toastAction = Color(0xFFF2C14E),
    toastActionContent = Color(0xFF0A1410),
    sheet = Color(0xFF13251C),
    accent = Color(0xFFF2C14E),
    accentContent = Color(0xFF0A1410),
    streak = Color(0xFFF2C14E),
    streakContent = Color(0xFF0A1410),
    reachedDay = Color(0xFF2E7D4F),
    strataA = Color(0xFF358D5A),
    strataB = Color(0xFF2E7D4F),
)

/** A light theme from the paper one: only the water family changes. */
private fun paper(water: Long, wave: Long, reached: Long, strata: Long) = CartaCobalto.copy(
    water = Color(water),
    waveBack = Color(wave),
    drop = Color(water),
    accentDot = Color(water),
    accent = Color(water),
    streak = Color(water),
    reachedDay = Color(reached),
    strataA = Color(strata),
    strataB = Color(reached),
)

/** A dark theme from the night one: own background, water and accent; the sheets are a lift of the background. */
private fun night(background: Long, water: Long, wave: Long, drop: Long, accent: Long, sheet: Long, strata: Long) = NotteTurchese.copy(
    background = Color(background),
    water = Color(water),
    waveBack = Color(wave),
    drop = Color(drop),
    accentDot = Color(accent),
    tile = Color(background).copy(alpha = 0.42f),
    tileHighlight = Color(accent),
    tileHighlightContent = Color(background),
    toast = Color(background),
    toastAction = Color(accent),
    toastActionContent = Color(background),
    sheet = Color(sheet),
    accent = Color(accent),
    accentContent = Color(background),
    streak = Color(accent),
    streakContent = Color(background),
    reachedDay = Color(water),
    strataA = Color(strata),
    strataB = Color(water),
)

val CartaLavanda = paper(0xFF6A4FE0, 0xFFA796F2, 0xFFD3CBF8, 0xFFBDB0F5)
val NotteIndaco = night(0xFF110E1F, 0xFF5B45C9, 0xFF43339A, 0xFFC4B8FF, 0xFFFF9ED2, 0xFF1E1A33, 0xFF6852D6)

val CartaMenta = paper(0xFF0F9C83, 0xFF6FD3BE, 0xFFB7E6DB, 0xFF9BDCCD)
val NottePetrolio = night(0xFF08171A, 0xFF0F7F70, 0xFF0B5F55, 0xFF7FE8D4, 0xFFFFE26B, 0xFF12272B, 0xFF128F7E)

val CartaAlbicocca = paper(0xFFE8761A, 0xFFF6B572, 0xFFF8D7B5, 0xFFF5C597)
val NotteCaramello = night(0xFF1A1006, 0xFFB0601A, 0xFF844712, 0xFFFFC18A, 0xFFFFF1C9, 0xFF2B1D10, 0xFFC06C20)

val CartaMirtillo = paper(0xFF2A2F8F, 0xFF6970C9, 0xFFC2C5EC, 0xFFA9ADE3)
val NotteMirtillo = night(0xFF0A0B1E, 0xFF2C34A8, 0xFF20267E, 0xFF9CA3FF, 0xFF7CF0FF, 0xFF171935, 0xFF343DBA)

val CartaLampone = paper(0xFFD93A6E, 0xFFEE8DAE, 0xFFF5C3D3, 0xFFF1A9C1)
val NotteVino = night(0xFF1A0A12, 0xFFA8335C, 0xFF7E2645, 0xFFFF9EBF, 0xFFB8FFDE, 0xFF2D1520, 0xFFB93D68)

/** Black water on paper. The paper tiles would vanish on black, so plain tiles get a lighter grey. */
val CartaInchiostro = paper(0xFF1B1B1B, 0xFF6B6B6B, 0xFFCFCBC2, 0xFFB9B5AC).copy(
    tile = Color(0xFF3A3A3A),
)

/** The reverse: light water at night. Text over it turns ink, like the light themes. */
val NotteInchiostro = night(0xFF0E0E0E, 0xFFE9E6DF, 0xFFA8A49C, 0xFFFFFFFF, 0xFFFFFFFF, 0xFF1C1C1C, 0xFFD6D2CA).copy(
    contentTwoTone = true,
    tileHighlightBorder = Color(0xFF0E0E0E),
    reachedDay = Color(0xFFE9E6DF),
    reachedDayContent = Color(0xFF0E0E0E),
    strataB = Color(0xFFBDB9B1),
    strataA = Color(0xFFD6D2CA),
)

fun paletteFor(colors: ColorTheme, dark: Boolean): SorsoPalette = when (colors) {
    ColorTheme.Classic -> if (dark) NotteTurchese else CartaCobalto
    ColorTheme.Coral -> if (dark) NotteAmbra else CartaCorallo
    ColorTheme.Forest -> if (dark) NotteMuschio else CartaBosco
    ColorTheme.Lavender -> if (dark) NotteIndaco else CartaLavanda
    ColorTheme.Mint -> if (dark) NottePetrolio else CartaMenta
    ColorTheme.Apricot -> if (dark) NotteCaramello else CartaAlbicocca
    ColorTheme.Blueberry -> if (dark) NotteMirtillo else CartaMirtillo
    ColorTheme.Raspberry -> if (dark) NotteVino else CartaLampone
    ColorTheme.Ink -> if (dark) NotteInchiostro else CartaInchiostro
}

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
fun SorsoTheme(dark: Boolean = isSystemInDarkTheme(), colors: ColorTheme = ColorTheme.Classic, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalPalette provides paletteFor(colors, dark), content = content)
}
