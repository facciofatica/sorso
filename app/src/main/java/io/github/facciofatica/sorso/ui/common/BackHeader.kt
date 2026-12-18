package io.github.facciofatica.sorso.ui.common

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import io.github.facciofatica.sorso.R
import io.github.facciofatica.sorso.ui.home.SorsoIcons
import io.github.facciofatica.sorso.ui.theme.Bricolage
import io.github.facciofatica.sorso.ui.theme.SorsoPalette

/**
 * Same frame as the main screen: wordmark always top left, controls always top right.
 * The pages slide up from the main screen, so "Oggi" with a down chevron takes you back down.
 */
@Composable
fun BackHeader(palette: SorsoPalette, onBack: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().height(44.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Wordmark(palette.page, palette.accent)
        Row(
            Modifier
                .height(36.dp)
                .clip(RoundedCornerShape(18.dp))
                .border(1.5.dp, palette.line, RoundedCornerShape(18.dp))
                .clickable(role = Role.Button, onClick = onBack)
                .padding(start = 10.dp, end = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(SorsoIcons.Down, contentDescription = null, colorFilter = ColorFilter.tint(palette.page), modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            BasicText(
                stringResource(R.string.back_today),
                style = TextStyle(fontFamily = Bricolage, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = palette.page),
            )
        }
    }
}

@Composable
fun Wordmark(color: androidx.compose.ui.graphics.Color, dot: androidx.compose.ui.graphics.Color) {
    val style = TextStyle(
        fontFamily = Bricolage,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 20.sp,
        letterSpacing = (-0.03).em,
        color = color,
    )
    Row {
        BasicText("sorso", style = style)
        BasicText(".", style = style.copy(color = dot))
    }
}
