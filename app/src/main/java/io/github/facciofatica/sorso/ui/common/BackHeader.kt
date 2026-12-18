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
import androidx.compose.ui.draw.rotate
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

/** Which side of the main screen a page sits on: the chevron points back towards Home. */
enum class HomeSide { Left, Right }

/**
 * Same frame as the main screen: wordmark always top left, controls always top right.
 * The pages sit beside the main screen (swipe or tap), so the "Home" pill points towards it.
 */
@Composable
fun BackHeader(palette: SorsoPalette, homeIs: HomeSide, onBack: () -> Unit, label: String? = null) {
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
                .padding(
                    start = if (homeIs == HomeSide.Left) 10.dp else 14.dp,
                    end = if (homeIs == HomeSide.Left) 14.dp else 10.dp,
                ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // The Down chevron turned towards Home: a quarter turn clockwise points left.
            val chevron = @Composable {
                Image(
                    SorsoIcons.Down,
                    contentDescription = null,
                    colorFilter = ColorFilter.tint(palette.page),
                    modifier = Modifier.size(16.dp).rotate(if (homeIs == HomeSide.Left) 90f else -90f),
                )
            }
            val text = label ?: stringResource(R.string.back_home)
            val label = @Composable {
                BasicText(
                    text,
                    style = TextStyle(fontFamily = Bricolage, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = palette.page),
                )
            }
            if (homeIs == HomeSide.Left) {
                chevron(); Spacer(Modifier.width(6.dp)); label()
            } else {
                label(); Spacer(Modifier.width(6.dp)); chevron()
            }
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
