package io.github.facciofatica.sorso.ui.onboarding

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import io.github.facciofatica.sorso.R
import io.github.facciofatica.sorso.data.WaterRepository
import io.github.facciofatica.sorso.ui.common.Wordmark
import io.github.facciofatica.sorso.ui.home.Stepper
import io.github.facciofatica.sorso.ui.home.drawWave
import io.github.facciofatica.sorso.ui.home.groupThousands
import io.github.facciofatica.sorso.ui.theme.Bricolage
import io.github.facciofatica.sorso.ui.theme.LocalPalette

/** First start: pick the daily goal, nothing else. No account, no sign-in. */
@Composable
fun OnboardingScreen(onStart: (goalMl: Int) -> Unit) {
    val palette = LocalPalette.current
    val locale = LocalConfiguration.current.locales[0]
    var goal by rememberSaveable { mutableIntStateOf(WaterRepository.DEFAULT_GOAL_ML) }
    Box(Modifier.fillMaxSize().background(palette.background)) {
        Canvas(Modifier.fillMaxSize()) {
            val surface = size.height * 0.74f
            val wavelength = 200.dp.toPx()
            drawWave(surface - 8.dp.toPx(), 6.dp.toPx(), wavelength, 0.3f, palette.waveBack)
            drawWave(surface, 6.dp.toPx(), wavelength, 0f, palette.water)
        }
        Column(
            Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.systemBars)
                .padding(start = 28.dp, end = 28.dp, top = 20.dp, bottom = 24.dp),
        ) {
            Row(Modifier.height(44.dp), verticalAlignment = Alignment.CenterVertically) {
                Wordmark(palette.page, palette.accent)
            }
            Spacer(Modifier.height(48.dp))
            BasicText(
                stringResource(R.string.onboarding_title),
                style = TextStyle(
                    fontFamily = Bricolage,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 40.sp,
                    letterSpacing = (-0.03).em,
                    lineHeight = 1.05.em,
                    color = palette.page,
                ),
            )
            Spacer(Modifier.height(14.dp))
            BasicText(
                stringResource(R.string.onboarding_body),
                style = TextStyle(fontFamily = Bricolage, fontSize = 15.sp, lineHeight = 1.45.em, color = palette.muted),
            )
            Spacer(Modifier.height(40.dp))
            Stepper(
                value = goal,
                display = { groupThousands(it, locale) },
                unit = "ml",
                canDec = goal > 500,
                canInc = goal < 6000,
                decLabel = stringResource(R.string.minus_ml, 250),
                incLabel = stringResource(R.string.plus_ml, 250),
                fg = palette.page,
                buttonBg = palette.card,
                line = palette.line,
                onDec = { goal -= 250 },
                onInc = { goal += 250 },
            )
            Spacer(Modifier.weight(1f))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(Lock, contentDescription = null, colorFilter = ColorFilter.tint(OnWater), modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(8.dp))
                BasicText(
                    stringResource(R.string.onboarding_privacy),
                    style = TextStyle(fontFamily = Bricolage, fontWeight = FontWeight.Medium, fontSize = 14.sp, color = OnWater),
                )
            }
            Spacer(Modifier.height(16.dp))
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .clip(RoundedCornerShape(30.dp))
                    .background(palette.tileHighlight)
                    .clickable(role = Role.Button) { onStart(goal) },
                contentAlignment = Alignment.Center,
            ) {
                BasicText(
                    stringResource(R.string.onboarding_start),
                    style = TextStyle(fontFamily = Bricolage, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = palette.tileHighlightContent),
                )
            }
        }
    }
}

private val OnWater = Color(0xFFE3E7FD)

private val Lock = ImageVector.Builder("Lock", 16.dp, 16.dp, 16f, 16f).apply {
    addPath(addPathNodes("M5 7V5a3 3 0 0 1 6 0v2"), stroke = SolidColor(Color.Black), strokeLineWidth = 1.6f, strokeLineCap = StrokeCap.Round)
    addPath(addPathNodes("M3 7h10v7H3z"), stroke = SolidColor(Color.Black), strokeLineWidth = 1.6f)
}.build()
