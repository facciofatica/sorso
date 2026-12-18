package io.github.facciofatica.sorso.ui.settings

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import io.github.facciofatica.sorso.R
import io.github.facciofatica.sorso.data.AppIcon
import io.github.facciofatica.sorso.data.ColorTheme
import io.github.facciofatica.sorso.data.Settings
import io.github.facciofatica.sorso.ui.theme.Bricolage
import io.github.facciofatica.sorso.ui.theme.SorsoPalette
import io.github.facciofatica.sorso.ui.theme.paletteFor

/** "every 2 hours", "every hour and a half"… */
@Composable
fun intervalLabel(minutes: Int): String = when (minutes) {
    90 -> stringResource(R.string.every_90)
    else -> pluralStringResource(R.plurals.every_hours, minutes / 60, minutes / 60)
}

/** Small pill on things that come with Sostenitore. */
@Composable
fun SupporterBadge(palette: SorsoPalette) {
    Box(
        Modifier
            .clip(RoundedCornerShape(10.dp))
            .border(1.5.dp, palette.accent, RoundedCornerShape(10.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp),
    ) {
        BasicText(
            stringResource(R.string.supporter_badge),
            style = TextStyle(fontFamily = Bricolage, fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 0.04.em, color = palette.accent),
        )
    }
}

/** Top of the settings: what Sostenitore is, or a thank-you once bought. */
@Composable
fun SupporterCard(supporter: Boolean, palette: SorsoPalette, onClick: () -> Unit) {
    Column(
        Modifier
            .padding(top = 18.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(if (supporter) palette.card else palette.accent)
            .border(1.dp, if (supporter) palette.line else Color.Transparent, RoundedCornerShape(20.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 16.dp),
    ) {
        val fg = if (supporter) palette.page else palette.accentContent
        BasicText(
            stringResource(if (supporter) R.string.supporter_card_thanks else R.string.supporter_card_title),
            style = TextStyle(fontFamily = Bricolage, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = fg),
        )
        Spacer(Modifier.height(4.dp))
        BasicText(
            stringResource(if (supporter) R.string.supporter_card_thanks_body else R.string.supporter_card_body),
            style = TextStyle(fontFamily = Bricolage, fontSize = 14.sp, lineHeight = 1.4.em, color = fg.copy(alpha = 0.85f)),
        )
    }
}

private fun colorName(c: ColorTheme) = when (c) {
    ColorTheme.Classic -> R.string.colors_classic
    ColorTheme.Coral -> R.string.colors_coral
    ColorTheme.Forest -> R.string.colors_forest
    ColorTheme.Lavender -> R.string.colors_lavender
    ColorTheme.Mint -> R.string.colors_mint
    ColorTheme.Apricot -> R.string.colors_apricot
    ColorTheme.Blueberry -> R.string.colors_blueberry
    ColorTheme.Raspberry -> R.string.colors_raspberry
    ColorTheme.Ink -> R.string.colors_ink
}

/** Nine colour pairs in a grid of three: each tile is a tiny glass, light half and dark half. */
@Composable
fun ColorPicker(settings: Settings, palette: SorsoPalette, onLocked: () -> Unit, onSelect: (ColorTheme) -> Unit) {
    PickerHeader(stringResource(R.string.colors_title), settings.supporter, palette)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ColorTheme.entries.chunked(3).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { c ->
                    val on = c == settings.effectiveColors
                    val name = stringResource(colorName(c))
                    Column(
                        Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .border(if (on) 2.dp else 1.dp, if (on) palette.page else palette.line, RoundedCornerShape(16.dp))
                            .clickable(role = Role.RadioButton) { if (settings.supporter || c == ColorTheme.Classic) onSelect(c) else onLocked() }
                            .semantics { contentDescription = name }
                            .padding(8.dp),
                    ) {
                        Row(Modifier.fillMaxWidth().height(44.dp).clip(RoundedCornerShape(10.dp))) {
                            GlassHalf(paletteFor(c, false), Modifier.weight(1f))
                            GlassHalf(paletteFor(c, true), Modifier.weight(1f))
                        }
                        Spacer(Modifier.height(6.dp))
                        BasicText(name, style = TextStyle(fontFamily = Bricolage, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = palette.page))
                    }
                }
            }
        }
    }
}

/** Half a glass: background on top, wave and water below, accent dot. */
@Composable
private fun GlassHalf(p: SorsoPalette, modifier: Modifier) {
    Column(modifier.fillMaxHeight().background(p.background)) {
        Box(Modifier.fillMaxWidth().weight(0.42f), contentAlignment = Alignment.Center) {
            Box(Modifier.size(6.dp).clip(CircleShape).background(if (p.isDark) p.accent else p.water))
        }
        Box(Modifier.fillMaxWidth().height(4.dp).background(p.waveBack))
        Box(Modifier.fillMaxWidth().weight(0.58f).background(p.water))
    }
}

@Composable
fun IconPicker(settings: Settings, palette: SorsoPalette, onLocked: () -> Unit, onSelect: (AppIcon) -> Unit) {
    PickerRow(stringResource(R.string.icon_title), settings.supporter, palette) {
        AppIcon.entries.forEach { icon ->
            val on = icon == settings.effectiveIcon
            // Compose cannot draw adaptive icons: background and foreground layers, cropped like a launcher.
            val (bg, fg) = when (icon) {
                AppIcon.Classic -> R.drawable.ic_launcher_background to R.drawable.ic_launcher_foreground
                AppIcon.Paper -> R.drawable.ic_launcher_paper_background to R.drawable.ic_launcher_paper_foreground
                AppIcon.Lime -> R.drawable.ic_launcher_lime_background to R.drawable.ic_launcher_lime_foreground
                AppIcon.Match -> matchIcon(settings.effectiveColors)
            }
            val name = stringResource(
                R.string.icon_name,
                stringResource(
                    when (icon) {
                        AppIcon.Classic -> R.string.icon_classic
                        AppIcon.Paper -> R.string.icon_paper
                        AppIcon.Lime -> R.string.icon_lime
                        AppIcon.Match -> R.string.icon_match
                    },
                ),
            )
            Box(
                Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .border(if (on) 2.dp else 1.dp, if (on) palette.page else palette.line, RoundedCornerShape(16.dp))
                    .clickable(role = Role.RadioButton) { if (settings.supporter || icon == AppIcon.Classic) onSelect(icon) else onLocked() }
                    .semantics { contentDescription = name }
                    .padding(10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Box(Modifier.size(48.dp).clip(RoundedCornerShape(14.dp))) {
                    // The 108-unit canvas drawn at 72dp and centred: the 48dp box shows the inner 72 units, like a launcher mask.
                    Image(painterResource(bg), null, Modifier.requiredSize(72.dp), contentScale = androidx.compose.ui.layout.ContentScale.FillBounds)
                    Image(painterResource(fg), null, Modifier.requiredSize(72.dp), contentScale = androidx.compose.ui.layout.ContentScale.FillBounds)
                }
            }
        }
    }
}

/** The two layers of the icon that matches a palette. */
private fun matchIcon(c: ColorTheme): Pair<Int, Int> = when (c) {
    ColorTheme.Classic -> R.drawable.ic_launcher_background to R.drawable.ic_launcher_foreground
    ColorTheme.Coral -> R.drawable.ic_launcher_t_coral_background to R.drawable.ic_launcher_t_coral_foreground
    ColorTheme.Forest -> R.drawable.ic_launcher_t_forest_background to R.drawable.ic_launcher_t_forest_foreground
    ColorTheme.Lavender -> R.drawable.ic_launcher_t_lavender_background to R.drawable.ic_launcher_t_lavender_foreground
    ColorTheme.Mint -> R.drawable.ic_launcher_t_mint_background to R.drawable.ic_launcher_t_mint_foreground
    ColorTheme.Apricot -> R.drawable.ic_launcher_t_apricot_background to R.drawable.ic_launcher_t_apricot_foreground
    ColorTheme.Blueberry -> R.drawable.ic_launcher_t_blueberry_background to R.drawable.ic_launcher_t_blueberry_foreground
    ColorTheme.Raspberry -> R.drawable.ic_launcher_t_raspberry_background to R.drawable.ic_launcher_t_raspberry_foreground
    ColorTheme.Ink -> R.drawable.ic_launcher_t_ink_background to R.drawable.ic_launcher_t_ink_foreground
}

@Composable
private fun PickerHeader(title: String, supporter: Boolean, palette: SorsoPalette) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        BasicText(title, Modifier.weight(1f), style = TextStyle(fontFamily = Bricolage, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = palette.page))
        if (!supporter) SupporterBadge(palette)
    }
    Spacer(Modifier.height(10.dp))
}

@Composable
private fun PickerRow(title: String, supporter: Boolean, palette: SorsoPalette, content: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            BasicText(title, Modifier.weight(1f), style = TextStyle(fontFamily = Bricolage, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = palette.page))
            if (!supporter) SupporterBadge(palette)
        }
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), content = content)
    }
}
