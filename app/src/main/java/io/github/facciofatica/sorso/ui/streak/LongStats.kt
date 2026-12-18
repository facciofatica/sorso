package io.github.facciofatica.sorso.ui.streak

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.size
import androidx.compose.ui.draw.rotate
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import io.github.facciofatica.sorso.R
import io.github.facciofatica.sorso.data.StreakStats
import io.github.facciofatica.sorso.ui.home.groupThousands
import io.github.facciofatica.sorso.ui.settings.SupporterBadge
import io.github.facciofatica.sorso.ui.theme.Bricolage
import io.github.facciofatica.sorso.ui.theme.SorsoPalette
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.TextStyle as DateStyle

/**
 * End of the streak page. With Sostenitore: a card that opens the statistics page (also a swipe away).
 * Without: a card that says what the statistics hold.
 */
@Composable
fun LongStats(supporter: Boolean, palette: SorsoPalette, onOpenSupporter: () -> Unit, onOpenStats: () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(if (supporter) palette.accent else androidx.compose.ui.graphics.Color.Transparent)
            .border(1.dp, if (supporter) androidx.compose.ui.graphics.Color.Transparent else palette.line, RoundedCornerShape(20.dp))
            .clickable(role = Role.Button, onClick = if (supporter) onOpenStats else onOpenSupporter)
            .padding(18.dp),
    ) {
        val fg = if (supporter) palette.accentContent else palette.page
        Row(verticalAlignment = Alignment.CenterVertically) {
            BasicText(stringResource(R.string.perk_stats_title), Modifier.weight(1f), style = TextStyle(fontFamily = Bricolage, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = fg))
            if (supporter) {
                androidx.compose.foundation.Image(
                    io.github.facciofatica.sorso.ui.home.SorsoIcons.Down,
                    contentDescription = null,
                    colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(fg),
                    modifier = Modifier.size(18.dp).rotate(-90f),
                )
            } else {
                SupporterBadge(palette)
            }
        }
        Spacer(Modifier.height(6.dp))
        BasicText(
            stringResource(if (supporter) R.string.stats_open_body else R.string.perk_stats_body),
            style = TextStyle(fontFamily = Bricolage, fontSize = 14.sp, lineHeight = 1.4.em, color = if (supporter) fg.copy(alpha = 0.85f) else palette.muted),
        )
    }
}
