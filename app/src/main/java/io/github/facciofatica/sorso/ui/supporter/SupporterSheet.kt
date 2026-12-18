package io.github.facciofatica.sorso.ui.supporter

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import io.github.facciofatica.sorso.BuildConfig
import io.github.facciofatica.sorso.R
import io.github.facciofatica.sorso.supporter.SupporterOffer
import io.github.facciofatica.sorso.ui.home.CloseButton
import io.github.facciofatica.sorso.ui.home.SorsoSheet
import io.github.facciofatica.sorso.ui.theme.Bricolage
import io.github.facciofatica.sorso.ui.theme.SorsoPalette

private val Perks = listOf(
    R.string.perk_stats_title to R.string.perk_stats_body,
    R.string.perk_drinks_title to R.string.perk_drinks_body,
    R.string.perk_colors_title to R.string.perk_colors_body,
    R.string.perk_widget_title to R.string.perk_widget_body,
    R.string.perk_reminders_title to R.string.perk_reminders_body,
)

/** What Sostenitore gives, and the one button to get it. */
@Composable
fun SupporterSheet(
    palette: SorsoPalette,
    supporter: Boolean,
    offer: SupporterOffer,
    onBuy: () -> Unit,
    onPreview: (Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    SorsoSheet(palette, onDismiss) { close ->
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Row(Modifier.weight(1f)) {
                val style = TextStyle(fontFamily = Bricolage, fontWeight = FontWeight.ExtraBold, fontSize = 24.sp, letterSpacing = (-0.03).em, color = palette.sheetContent)
                BasicText("sorso", style = style)
                BasicText(".", style = style.copy(color = palette.accent))
                BasicText(" " + stringResource(R.string.supporter_name), style = style)
            }
            CloseButton(palette, close)
        }
        Spacer(Modifier.height(6.dp))
        BasicText(
            stringResource(if (supporter) R.string.supporter_thanks else R.string.supporter_tagline),
            style = TextStyle(fontFamily = Bricolage, fontSize = 15.sp, lineHeight = 1.4.em, color = palette.sheetMuted),
        )
        Spacer(Modifier.height(18.dp))
        Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState())) {
            Perks.forEach { (title, body) ->
                Row(Modifier.padding(vertical = 8.dp)) {
                    Box(Modifier.padding(top = 7.dp).size(8.dp).clip(CircleShape).background(palette.accent))
                    Spacer(Modifier.width(12.dp))
                    Column {
                        BasicText(stringResource(title), style = TextStyle(fontFamily = Bricolage, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = palette.sheetContent))
                        BasicText(stringResource(body), style = TextStyle(fontFamily = Bricolage, fontSize = 14.sp, lineHeight = 1.4.em, color = palette.sheetMuted))
                    }
                }
            }
        }
        Spacer(Modifier.height(20.dp))
        when {
            supporter -> {
                if (BuildConfig.SUPPORTER_PREVIEW && !offer.available) {
                    Link(stringResource(R.string.supporter_preview_off), palette) { onPreview(false) }
                }
            }
            offer.pending -> Note(stringResource(R.string.supporter_pending), palette)
            offer.available -> BigButton(stringResource(R.string.supporter_buy, offer.price ?: ""), palette, onBuy)
            BuildConfig.SUPPORTER_PREVIEW -> {
                BigButton(stringResource(R.string.supporter_preview_on), palette) { onPreview(true) }
                Spacer(Modifier.height(8.dp))
                Note(stringResource(R.string.supporter_preview_note), palette)
            }
            else -> Note(stringResource(R.string.supporter_unavailable), palette)
        }
        Spacer(Modifier.height(10.dp))
        Note(stringResource(R.string.supporter_free_note), palette)
    }
}

@Composable
private fun BigButton(text: String, palette: SorsoPalette, onClick: () -> Unit) {
    Box(
        Modifier
            .fillMaxWidth()
            .height(60.dp)
            .clip(RoundedCornerShape(30.dp))
            .background(palette.accent)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        BasicText(text, style = TextStyle(fontFamily = Bricolage, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp, color = palette.accentContent))
    }
}

@Composable
private fun Link(text: String, palette: SorsoPalette, onClick: () -> Unit) {
    Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).clickable(role = Role.Button, onClick = onClick).padding(12.dp), contentAlignment = Alignment.Center) {
        BasicText(text, style = TextStyle(fontFamily = Bricolage, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = palette.sheetContent))
    }
}

@Composable
private fun Note(text: String, palette: SorsoPalette) {
    BasicText(
        text,
        Modifier.fillMaxWidth(),
        style = TextStyle(fontFamily = Bricolage, fontSize = 13.sp, lineHeight = 1.45.em, color = palette.sheetMuted, textAlign = TextAlign.Center),
    )
}
