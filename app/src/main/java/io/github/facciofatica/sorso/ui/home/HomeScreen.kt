package io.github.facciofatica.sorso.ui.home

import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.node.requireLayoutCoordinates
import android.os.Build
import android.provider.Settings
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseIn
import androidx.compose.animation.core.EaseOut
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.facciofatica.sorso.R
import io.github.facciofatica.sorso.data.Sip
import io.github.facciofatica.sorso.ui.theme.Bricolage
import io.github.facciofatica.sorso.ui.theme.BricolageDisplay
import io.github.facciofatica.sorso.ui.theme.LocalPalette
import io.github.facciofatica.sorso.ui.theme.SorsoPalette
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.text.DecimalFormatSymbols
import java.time.format.DateTimeFormatter
import io.github.facciofatica.sorso.data.Drink
import java.util.Locale
import kotlin.math.PI
import kotlin.math.min
import kotlin.math.sin

@Composable
fun HomeRoute(
    viewModel: HomeViewModel,
    onOpenStreak: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val sips by viewModel.todaySips.collectAsStateWithLifecycle()
    val streak by viewModel.streak.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    HomeScreen(
        formats = settings?.formats ?: listOf(150, 250, 500),
        drinks = settings?.drinks ?: List(3) { Drink.Water },
        supporter = settings?.supporter == true,
        realHydration = settings?.realHydration == true,
        showAlcohol = settings?.showAlcohol != false,
        state = state,
        sips = sips,
        streakDays = streak.current,
        onAdd = viewModel::add,
        onUndo = viewModel::undo,
        onOpenStreak = onOpenStreak,
        onOpenSettings = onOpenSettings,
    )
}

private data class Format(val ml: Int, val drink: Drink, val icon: ImageVector, val highlighted: Boolean)

private fun formatsOf(mls: List<Int>, drinks: List<Drink>) =
    mls.mapIndexed { i, ml -> Format(ml, drinks[i], SorsoIcons.forDrink(drinks[i], ml), highlighted = i == 1) }

private class Drop(val x: Float, val startY: Float, val color: Color? = null) {
    val fall = Animatable(0f)
}

private class Ripple(val x: Float) {
    val t = Animatable(0f)
}

/** [nudge]: no sip to undo, the offer of a glass of water after an alcoholic drink. */
private data class ToastData(val sipId: Long, val ml: Int, val counts: Boolean = true, val nudge: Boolean = false)

@Composable
fun HomeScreen(
    state: HomeState,
    sips: List<Sip> = emptyList(),
    onAdd: (ml: Int, drink: Drink, onAdded: (Long) -> Unit) -> Unit,
    onUndo: (Long) -> Unit,
    streakDays: Int = 0,
    formats: List<Int> = listOf(150, 250, 500),
    drinks: List<Drink> = List(3) { Drink.Water },
    supporter: Boolean = false,
    realHydration: Boolean = false,
    showAlcohol: Boolean = true,
    onOpenStreak: () -> Unit = {},
    onOpenSettings: () -> Unit = {},
) {
    val palette = LocalPalette.current
    val view = LocalView.current
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val reduceMotion = rememberReduceMotion()
    val tilt by rememberTilt(enabled = !reduceMotion)

    // What is on screen. It follows the data, but only once every falling drop has landed.
    val level = remember { Animatable(0f) }
    val shownTotal = remember { Animatable(0f) }
    var initialised by remember { mutableStateOf(false) }
    var dropsInFlight by remember { mutableIntStateOf(0) }
    val drops = remember { mutableStateListOf<Drop>() }
    val ripples = remember { mutableStateListOf<Ripple>() }
    val bump = remember { Animatable(0f) }
    val tone = remember { ContentTone() }
    val sheen = remember { Animatable(0f) }
    var reachedPop by remember { mutableIntStateOf(0) }
    var toast by remember { mutableStateOf<ToastData?>(null) }
    var showOtherAmount by remember { mutableStateOf(false) }
    var showTodaySips by remember { mutableStateOf(false) }
    var lastOtherMl by remember { mutableIntStateOf(330) }
    var screenHeight by remember { mutableFloatStateOf(0f) }
    val locale = LocalConfiguration.current.locales[0]
    // Keyed by position: two tiles may hold the same amount.
    val tileBounds = remember { mutableStateMapOf<Int, androidx.compose.ui.geometry.Rect>() }

    val target = min(state.progress, 1f)
    val reached = state.loaded && state.totalMl >= state.goalMl

    LaunchedEffect(state.loaded, state.totalMl, state.goalMl) {
        if (!state.loaded) return@LaunchedEffect
        if (!initialised || reduceMotion) {
            val wasBelow = shownTotal.value < state.goalMl
            level.snapTo(target)
            shownTotal.snapTo(state.totalMl.toFloat())
            if (initialised && wasBelow && reached) haptic(view, double = true)
            initialised = true
            return@LaunchedEffect
        }
        snapshotFlow { dropsInFlight }.first { it == 0 }
        val crossedGoal = shownTotal.value < state.goalMl && state.totalMl >= state.goalMl
        launch { level.animateTo(target, spring(dampingRatio = 0.55f, stiffness = 55f)) }
        launch { shownTotal.animateTo(state.totalMl.toFloat(), tween(650, easing = EaseOut)) }
        if (crossedGoal) {
            delay(500)
            reachedPop++
            haptic(view, double = true)
            repeat(2) {
                sheen.snapTo(0f)
                sheen.animateTo(1f, tween(1400, easing = LinearEasing))
            }
            sheen.snapTo(0f)
        }
    }

    LaunchedEffect(toast) {
        val shown = toast ?: return@LaunchedEffect
        delay(if (shown.nudge) 5000 else 3500)
        // After a beer or a spritz, once undo is no longer on offer: a glass of water beside it? Never a lecture.
        toast = if (!shown.counts && !shown.nudge) ToastData(0, NUDGE_ML, nudge = true) else null
    }

    val waveAmp = with(density) { 6.dp.toPx() }
    val topReserve = with(density) { 44.dp.toPx() }
    val surfaceOffset = with(density) { 12.dp.toPx() }
    fun surfaceY(): Float = screenHeight + surfaceOffset - level.value * (screenHeight - topReserve)

    /** Saves [ml] and lets a drop fall from [from] (a tile), or from the middle of the screen. */
    fun add(ml: Int, drink: Drink, from: androidx.compose.ui.geometry.Rect?) {
        onAdd(ml, drink) { id -> toast = ToastData(id, ml, counts = !drink.alcohol) }
        if (reduceMotion || screenHeight == 0f) return
        val startX = from?.center?.x ?: (tileBounds[1]?.center?.x ?: 0f)
        val startY = from?.top?.minus(with(density) { 14.dp.toPx() }) ?: with(density) { 120.dp.toPx() }
        val drop = Drop(x = startX, startY = startY, color = if (drink == Drink.Water) null else Color(drink.color))
        drops += drop
        dropsInFlight++
        scope.launch {
            drop.fall.animateTo(1f, tween(450, easing = EaseIn))
            drops -= drop
            haptic(view, double = false)
            val ripple = Ripple(drop.x)
            ripples += ripple
            launch {
                ripple.t.animateTo(1f, tween(700, easing = EaseOut))
                ripples -= ripple
            }
            launch {
                bump.animateTo(1f, tween(120, easing = EaseOut))
                bump.animateTo(0f, tween(780, easing = EaseOut))
            }
            dropsInFlight--
        }
    }

    Box(
        Modifier
            .fillMaxSize()
            .onGloballyPositioned {
                screenHeight = it.size.height.toFloat()
                tone.origin = it.positionInRoot()
                tone.width = it.size.width.toFloat()
            }
            // Lets the light theme's text use "difference" against water and paper. The paper must be
            // drawn inside this layer, otherwise the text blends with nothing and stays white.
            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
            .background(palette.background),
    ) {
        val infinite = rememberInfiniteTransition(label = "waves")
        val phaseFront by infinite.animateFloat(
            0f, 1f, infiniteRepeatable(tween(5000, easing = LinearEasing), RepeatMode.Restart), label = "front",
        )
        val phaseBack by infinite.animateFloat(
            1f, 0f, infiniteRepeatable(tween(7000, easing = LinearEasing), RepeatMode.Restart), label = "back",
        )

        // Coloured themes (Corallo, Bosco) colour the text by hand: ink above the water, paper below.
        tone.water = {
            waterPath(tone.width, surfaceY(), waveAmp * (1f + 1.4f * bump.value), with(density) { 200.dp.toPx() }, if (reduceMotion) 0f else phaseFront, tilt)
        }

        // What sits on the water: paper on light themes, white at night (dark text on Ink's light water).
        val rulerInk = if (palette.isDark && !palette.contentTwoTone) Color.White else palette.background
        val split = remember(sips) { drinkSplit(sips) }
        Canvas(Modifier.fillMaxSize()) {
            val surface = surfaceY()
            val amp = waveAmp * (1f + 1.4f * bump.value)
            val wavelength = 200.dp.toPx()
            val pf = if (reduceMotion) 0f else phaseFront
            val pb = if (reduceMotion) 0.3f else phaseBack
            rotate(degrees = tilt, pivot = Offset(size.width / 2f, surface)) {
                drawWave(surface - 8.dp.toPx(), amp, wavelength, pb, palette.waveBack)
                drawWave(surface, amp, wavelength, pf, palette.water)
                if (sheen.value > 0f) drawSheen(surface, sheen.value)
            }
            ripples.forEach { r ->
                val t = r.t.value
                val radius = 8.dp.toPx() + 56.dp.toPx() * t
                drawOval(
                    color = Color.White.copy(alpha = 0.55f * (1f - t)),
                    topLeft = Offset(r.x - radius, surface - radius * 0.28f),
                    size = Size(radius * 2, radius * 0.56f),
                    style = Stroke(width = 2.dp.toPx()),
                )
            }
            drops.forEach { d ->
                val p = d.fall.value
                val y = d.startY + (surface - d.startY) * p
                val alpha = (p / 0.15f).coerceAtMost(1f)
                drawDrop(Offset(d.x, y), (d.color ?: palette.drop).copy(alpha = alpha))
            }
        }

        var splitAt by remember { mutableStateOf(Offset.Zero) }
        var splitWidth by remember { mutableIntStateOf(0) }
        Column(
            Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.systemBars)
                .padding(start = 28.dp, end = 28.dp, top = 20.dp, bottom = 20.dp),
        ) {
            Header(palette, tone, streakDays, onOpenStreak, onOpenSettings)

            Column(
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .contentBlend(palette, tone),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                ReachedChip(visible = reached, popKey = reachedPop, palette = palette)
                BasicText(
                    text = groupThousands(shownTotal.value.toInt(), locale),
                    modifier = Modifier.pointerInput(Unit) {
                        detectTapGestures(
                            onTap = { if (sips.isNotEmpty()) showTodaySips = true },
                            onLongPress = {
                                haptic(view, double = false, tick = true)
                                showTodaySips = true
                            },
                        )
                    },
                    maxLines = 1,
                    autoSize = TextAutoSize.StepBased(minFontSize = 48.sp, maxFontSize = fixedSp(104.dp)),
                    style = TextStyle(
                        fontFamily = BricolageDisplay,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-0.035).em,
                        lineHeight = 0.95.em,
                        fontFeatureSettings = "tnum",
                        color = palette.content,
                        textAlign = TextAlign.Center,
                    ),
                )
                Spacer(Modifier.height(6.dp))
                BasicText(
                    text = stringResource(
                        R.string.of_goal,
                        groupThousands(state.goalMl, locale),
                        // Follows the counting number, not the saved total.
                        if (state.goalMl > 0) Math.round(shownTotal.value * 100f / state.goalMl) else 0,
                    ),
                    style = TextStyle(
                        fontFamily = Bricolage,
                        fontWeight = FontWeight.Medium,
                        fontSize = 17.sp,
                        color = palette.content.copy(alpha = if (palette.isDark) 0.88f else 1f),
                    ),
                )
                // Today's list, in plain sight once there is something in it (also: tap or hold the number).
                // What was drunk, when it was not only water (user's choice, 19 dec: "B · Barra che si divide").
                // Only its room here: the bar itself is drawn outside this blended layer, in its true colours.
                if (split.isNotEmpty()) Spacer(
                    Modifier
                        .padding(top = 18.dp)
                        .fillMaxWidth()
                        .height(DrinkSplitHeight)
                        .onGloballyPositioned { splitAt = it.positionInRoot() - tone.origin; splitWidth = it.size.width },
                )
                SipsLink(count = sips.size, palette = palette) { showTodaySips = true }
            }

            Box(Modifier.fillMaxWidth().height(44.dp), contentAlignment = Alignment.Center) {
                // The hint fades in its own layer, so "difference" keeps working while it fades.
                val hintAlpha by animateFloatAsState(
                    targetValue = if (toast == null) 1f else 0f,
                    animationSpec = tween(if (toast == null) 280 else 160),
                    label = "hint",
                )
                BasicText(
                    text = stringResource(R.string.hint_tap),
                    modifier = Modifier
                        .graphicsLayer {
                            alpha = hintAlpha
                            if (palette.contentUsesDifference) blendMode = BlendMode.Difference
                        }
                        .contentBlend(palette.copy(contentUsesDifference = false), tone),
                    style = TextStyle(
                        fontFamily = Bricolage,
                        fontWeight = FontWeight.Medium,
                        fontSize = 14.sp,
                        color = palette.content.copy(alpha = if (palette.isDark) 0.9f else 1f),
                    ),
                )
                AnimatedContent(
                    targetState = toast,
                    transitionSpec = {
                        (fadeIn(tween(280)) + slideInVertically(tween(280)) { it / 5 })
                            .togetherWith(fadeOut(tween(160)))
                    },
                    label = "toast",
                ) { current ->
                    if (current != null) {
                        Toast(current, palette) {
                            haptic(view, double = false, tick = true)
                            toast = null
                            if (current.nudge) add(NUDGE_ML, Drink.Water, from = null) else onUndo(current.sipId)
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                formatsOf(formats, drinks).forEachIndexed { index, format ->
                    Tile(
                        format = format,
                        palette = palette,
                        modifier = Modifier
                            .weight(1f)
                            .onGloballyPositioned { tileBounds[index] = it.boundsInRoot() },
                        onPress = { haptic(view, double = false, tick = true) },
                        onClick = { add(format.ml, format.drink, tileBounds[index]) },
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(
                Modifier
                    .align(Alignment.CenterHorizontally)
                    .height(44.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .clickable(role = Role.Button) { showOtherAmount = true }
                    .padding(horizontal = 16.dp)
                    .contentBlend(palette, tone),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Image(
                    SorsoIcons.Plus,
                    contentDescription = null,
                    colorFilter = ColorFilter.tint(palette.content.copy(alpha = if (palette.isDark) 0.9f else 1f)),
                    modifier = Modifier.size(16.dp),
                )
                BasicText(
                    text = stringResource(R.string.other_amount),
                    style = TextStyle(
                        fontFamily = Bricolage,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = palette.content.copy(alpha = if (palette.isDark) 0.9f else 1f),
                    ),
                )
            }
        }
        // The drinks bar, laid over the place kept for it (user's choice, 19 dec: "B · Barra che si divide").
        if (split.isNotEmpty() && splitWidth > 0) {
            // Ink on paper above the water, paper (or white) on the water.
            val ink = if (splitAt.y + with(density) { 7.dp.toPx() } > surfaceY()) rulerInk else palette.page
            DrinkSplit(
                split,
                palette,
                ink,
                Modifier
                    .offset { androidx.compose.ui.unit.IntOffset(splitAt.x.toInt(), splitAt.y.toInt()) }
                    .width(with(density) { splitWidth.toDp() }),
            )
        }
    }

    if (showOtherAmount) {
        OtherAmountSheet(
            palette = palette,
            initialMl = lastOtherMl,
            onDismiss = { showOtherAmount = false },
            showDrinks = supporter,
            showAlcohol = showAlcohol,
            realHydration = realHydration,
            title = if (supporter) stringResource(R.string.what_did_you_drink) else stringResource(R.string.other_amount),
            onAdd = { ml, drink ->
                lastOtherMl = ml
                add(ml, drink, from = null)
            },
        )
    }
    if (showTodaySips) {
        TodaySipsSheet(
            palette = palette,
            sips = sips,
            totalLabel = groupThousands(state.totalMl, locale),
            onDismiss = { showTodaySips = false },
            onDelete = { sip ->
                haptic(view, double = false, tick = true)
                onUndo(sip.id)
            },
        )
    }
}

@Composable
private fun Header(palette: SorsoPalette, tone: ContentTone, streakDays: Int, onOpenStreak: () -> Unit, onOpenSettings: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().height(44.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Same modifiers for every palette (see contentBlend). Two-tone: ink and the coloured dot above
        // the water, paper below; otherwise plain white with the accent dot.
        val style = TextStyle(fontFamily = Bricolage, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, letterSpacing = (-0.03).em, color = palette.content)
        Row {
            BasicText("sorso", Modifier.contentBlend(palette, tone), style = style)
            BasicText(
                ".",
                Modifier.contentBlend(palette, tone, above = palette.accent),
                style = style.copy(color = if (palette.contentTwoTone || palette.contentUsesDifference) palette.content else palette.accentDot),
            )
        }
        Row(
            Modifier.contentBlend(palette, tone),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val settingsLabel = stringResource(R.string.open_settings)
            Box(
                Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .clickable(role = Role.Button, onClick = onOpenSettings)
                    .semantics { contentDescription = settingsLabel },
                contentAlignment = Alignment.Center,
            ) {
                Image(SorsoIcons.Settings, contentDescription = null, colorFilter = ColorFilter.tint(palette.content))
            }
            Spacer(Modifier.size(4.dp))
            val streakLabel = stringResource(R.string.open_streak, streakDays)
            Row(
                Modifier
                    .height(36.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .border(1.5.dp, palette.content.copy(alpha = if (palette.isDark) 0.35f else 1f), RoundedCornerShape(18.dp))
                    .clickable(role = Role.Button, onClick = onOpenStreak)
                    .semantics(mergeDescendants = true) { contentDescription = streakLabel }
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Image(SorsoIcons.Layers, contentDescription = null, colorFilter = ColorFilter.tint(palette.content))
                Spacer(Modifier.size(6.dp))
                BasicText(
                    streakDays.toString(),
                    style = TextStyle(fontFamily = Bricolage, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, color = palette.content),
                )
            }
        }
    }
}

@Composable
private fun SipsLink(count: Int, palette: SorsoPalette, onClick: () -> Unit) {
    // Keeps its height when empty, so the number does not jump at the first sip.
    Box(Modifier.padding(top = 14.dp).height(34.dp), contentAlignment = Alignment.Center) {
        if (count == 0) return@Box
        val label = stringResource(R.string.open_today_sips)
        Row(
            Modifier
                .height(34.dp)
                .clip(RoundedCornerShape(17.dp))
                .border(1.5.dp, palette.content.copy(alpha = if (palette.isDark) 0.35f else 1f), RoundedCornerShape(17.dp))
                .clickable(role = Role.Button, onClick = onClick)
                .semantics(mergeDescendants = true) { contentDescription = label }
                .padding(start = 14.dp, end = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BasicText(
                pluralStringResource(R.plurals.sips_today_link, count, count),
                style = TextStyle(fontFamily = Bricolage, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = palette.content),
            )
            Spacer(Modifier.size(4.dp))
            Image(
                SorsoIcons.Down,
                contentDescription = null,
                colorFilter = ColorFilter.tint(palette.content),
                modifier = Modifier.size(14.dp).rotate(-90f),
            )
        }
    }
}

@Composable
private fun ReachedChip(visible: Boolean, popKey: Int, palette: SorsoPalette) {
    if (!visible) return
    val scale = remember(popKey) { Animatable(if (popKey == 0) 1f else 0.6f) }
    LaunchedEffect(popKey) {
        if (popKey > 0) scale.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMediumLow))
    }
    BasicText(
        text = stringResource(R.string.goal_reached),
        modifier = Modifier
            .padding(bottom = 10.dp)
            .graphicsLayer { scaleX = scale.value; scaleY = scale.value }
            .border(1.5.dp, palette.content, RoundedCornerShape(50))
            .padding(horizontal = 14.dp, vertical = 6.dp),
        style = TextStyle(
            fontFamily = Bricolage,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = palette.content,
        ),
    )
}

@Composable
private fun Toast(data: ToastData, palette: SorsoPalette, onUndo: () -> Unit) {
    Row(
        Modifier
            .height(44.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(palette.toast)
            .padding(start = 18.dp, end = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BasicText(
            when {
                data.nudge -> stringResource(R.string.water_nudge)
                data.counts -> stringResource(R.string.added, data.ml)
                else -> stringResource(R.string.add_not_counted, stringResource(R.string.added, data.ml))
            },
            style = TextStyle(fontFamily = Bricolage, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = palette.toastContent),
        )
        Spacer(Modifier.size(12.dp))
        Box(
            Modifier
                .height(34.dp)
                .clip(RoundedCornerShape(17.dp))
                .background(palette.toastAction)
                .clickable(role = Role.Button, onClick = onUndo)
                .padding(horizontal = 14.dp),
            contentAlignment = Alignment.Center,
        ) {
            BasicText(
                if (data.nudge) stringResource(R.string.added, data.ml) else stringResource(R.string.undo),
                style = TextStyle(fontFamily = Bricolage, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = palette.toastActionContent),
            )
        }
    }
}

@Composable
private fun Tile(
    format: Format,
    palette: SorsoPalette,
    modifier: Modifier,
    onPress: () -> Unit,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    LaunchedEffect(pressed) { if (pressed) onPress() }
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.93f else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMedium),
        label = "tileScale",
    )
    val bg = if (format.highlighted) palette.tileHighlight else palette.tile
    val fg = if (format.highlighted) palette.tileHighlightContent else palette.tileContent
    val shape = RoundedCornerShape(28.dp)
    val drinkLabel = if (format.drink == Drink.Water) null else drinkName(format.drink).lowercase()
    val label = if (drinkLabel == null) stringResource(R.string.add_ml, format.ml) else stringResource(R.string.add_ml_drink, format.ml, drinkLabel)
    Column(
        modifier
            .height(128.dp)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(shape)
            .background(bg)
            .border(
                width = if (format.highlighted) 1.5.dp else 1.dp,
                color = if (format.highlighted) palette.tileHighlightBorder else palette.tileBorder,
                shape = shape,
            )
            .clickable(interactionSource = interaction, indication = null, role = Role.Button, onClick = onClick)
            .semantics { contentDescription = label }
            .padding(start = 15.dp, end = 12.dp, top = 18.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Image(format.icon, contentDescription = null, colorFilter = ColorFilter.tint(fg))
        Column {
        // Not only the icon: a drink of one's own has a generic one, so the key says its name.
        if (drinkLabel != null) BasicText(
            drinkLabel,
            maxLines = 1,
            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
            style = TextStyle(fontFamily = Bricolage, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = fg.copy(alpha = 0.75f)),
        )
        Row(verticalAlignment = Alignment.Bottom) {
            BasicText(
                format.ml.toString(),
                maxLines = 1,
                softWrap = false,
                style = TextStyle(
                    fontFamily = BricolageDisplay,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 32.sp,
                    letterSpacing = (-0.03).em,
                    lineHeight = 1.em,
                    color = fg,
                ),
            )
            Spacer(Modifier.size(3.dp))
            BasicText(
                "ml",
                maxLines = 1,
                softWrap = false,
                modifier = Modifier.padding(bottom = 3.dp),
                style = TextStyle(fontFamily = Bricolage, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = fg.copy(alpha = 0.8f)),
            )
        }
        }
    }
}

/** One stretch of the glass filled by the same drink, as fractions of today's total from the bottom. */
private val DrinkSplitHeight = 62.dp

private const val NUDGE_ML = 250

/** Today by drink, by what each added to the day, biggest first. Empty when it was all water. */
private fun drinkSplit(sips: List<Sip>): List<Pair<Drink, Int>> {
    val parts = sips.filter { it.counted > 0 }.groupBy { Drink.of(it.drink) }
        .map { (d, l) -> d to l.sumOf { it.counted } }
        .sortedByDescending { it.second }
    return if (parts.all { it.first == Drink.Water }) emptyList() else parts
}

/** One bar split by drink, an icon and the millilitres under each piece wide enough to hold them. */
@Composable
private fun DrinkSplit(parts: List<Pair<Drink, Int>>, palette: SorsoPalette, ink: Color, modifier: Modifier) {
    val total = parts.sumOf { it.second }.coerceAtLeast(1).toFloat()
    // A sip of coffee next to two litres of water still gets a sliver.
    // Every piece is wide enough for its icon and number, also a coffee next to two litres of water.
    val weights = parts.map { (it.second / total).coerceAtLeast(0.11f) }
    val locale = androidx.compose.ui.platform.LocalConfiguration.current.locales[0]
    val names = parts.map { drinkName(it.first).lowercase() }
    val description = parts.mapIndexed { i, (_, ml) -> "${names[i]} ${groupThousands(ml, locale)} ml" }.joinToString(", ")
    Column(
        modifier
            .height(DrinkSplitHeight)
            .padding(horizontal = 8.dp)
            .semantics(mergeDescendants = true) { contentDescription = description },
    ) {
        Row(
            Modifier.fillMaxWidth().height(14.dp).clip(RoundedCornerShape(7.dp)),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            parts.forEachIndexed { i, (d, _) ->
                // An edge in the ink colour: a drink must not melt into water of a similar colour.
                Box(
                    Modifier
                        .weight(weights[i])
                        .fillMaxHeight()
                        .background(if (d == Drink.Water) ink else Color(d.color))
                        .then(if (d == Drink.Water) Modifier else Modifier.border(1.5.dp, ink, RoundedCornerShape(if (i == 0) 7.dp else 0.dp, if (i == parts.lastIndex) 7.dp else 0.dp, if (i == parts.lastIndex) 7.dp else 0.dp, if (i == 0) 7.dp else 0.dp))),
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            parts.forEachIndexed { i, (d, ml) ->
                Column(Modifier.weight(weights[i]), horizontalAlignment = Alignment.CenterHorizontally) {
                    run {
                        Image(SorsoIcons.forDrink(d, 250), contentDescription = null, colorFilter = ColorFilter.tint(ink), modifier = Modifier.size(16.dp, 18.dp))
                        Spacer(Modifier.height(2.dp))
                        BasicText(
                            groupThousands(ml, locale),
                            maxLines = 1,
                            softWrap = false,
                            style = TextStyle(fontFamily = Bricolage, fontWeight = FontWeight.Bold, fontSize = 12.sp, fontFeatureSettings = "tnum", color = ink),
                        )
                    }
                }
            }
        }
    }
}

/** Where the water is, for text that changes colour across it. Positions are in the screen box. */
private class ContentTone {
    var origin: Offset = Offset.Zero
    var width: Float = 0f
    var water: () -> Path = { Path() }
}

/** The front wave's area, as drawn (including the tilt). */
private fun waterPath(width: Float, surface: Float, amp: Float, wavelength: Float, phase: Float, tilt: Float): Path {
    val extra = width * 0.25f
    val path = Path()
    var x = -extra
    path.moveTo(x, surface + 100_000f)
    while (x <= width + extra) {
        path.lineTo(x, surface + amp * sin(((x / wavelength) + phase) * 2f * PI.toFloat()))
        x += 6f
    }
    path.lineTo(width + extra, surface + 100_000f)
    path.close()
    if (tilt != 0f) {
        val m = android.graphics.Matrix().apply { setRotate(tilt, width / 2f, surface) }
        path.asAndroidPath().transform(m)
    }
    return path
}

/**
 * Light theme text reads on both paper and water. Classic: white drawn in "difference" (the approved look).
 * Other colours: difference would give odd hues, so the white text is recoloured, ink above the water, paper below.
 */
private fun Modifier.contentBlend(
    palette: SorsoPalette,
    tone: ContentTone,
    above: Color = palette.page,
    below: Color = palette.background,
): Modifier {
    // One shape of modifier chain for every palette: swapping layers in and out while the screen is
    // open (dark to light, or a new palette) left the text blank.
    val difference = palette.contentUsesDifference
    val twoTone = palette.contentTwoTone && !difference
    return this
        .graphicsLayer {
            blendMode = if (difference) BlendMode.Difference else BlendMode.SrcOver
            compositingStrategy = if (twoTone) CompositingStrategy.Offscreen else CompositingStrategy.Auto
        }
        .then(TwoToneElement(tone, above, below, twoTone))
}

/**
 * Reads its own position while drawing, so it is right from the first frame, also when the palette
 * changes while the screen is open (a remembered position started at zero and painted all text paper).
 */
private data class TwoToneElement(val tone: ContentTone, val above: Color, val below: Color, val on: Boolean) :
    androidx.compose.ui.node.ModifierNodeElement<TwoToneNode>() {
    override fun create() = TwoToneNode(tone, above, below, on)
    override fun update(node: TwoToneNode) {
        node.tone = tone
        node.above = above
        node.below = below
        node.on = on
        node.invalidateDraw()
    }
}

private class TwoToneNode(var tone: ContentTone, var above: Color, var below: Color, var on: Boolean) :
    Modifier.Node(), androidx.compose.ui.node.DrawModifierNode {
    override fun androidx.compose.ui.graphics.drawscope.ContentDrawScope.draw() {
        drawContent()
        if (!on) return
        val local = requireLayoutCoordinates().positionInRoot() - tone.origin
        drawRect(above, blendMode = BlendMode.SrcIn)
        translate(-local.x, -local.y) {
            drawPath(tone.water(), below, blendMode = BlendMode.SrcIn)
        }
    }
}

internal fun DrawScope.drawWave(baseline: Float, amp: Float, wavelength: Float, phase: Float, color: Color) {
    val extra = size.width * 0.25f // room for the tilt rotation
    val path = Path()
    val start = -extra
    val end = size.width + extra
    val step = 6f
    path.moveTo(start, size.height * 2)
    var x = start
    while (x <= end) {
        val y = baseline + amp * sin(((x / wavelength) + phase) * 2f * PI.toFloat())
        path.lineTo(x, y)
        x += step
    }
    path.lineTo(end, size.height * 2)
    path.close()
    drawPath(path, color)
}

private fun DrawScope.drawSheen(surface: Float, t: Float) {
    val band = size.width * 0.5f
    val x = -band + (size.width + 2 * band) * t
    drawRect(
        brush = Brush.linearGradient(
            0f to Color.Transparent,
            0.5f to Color.White.copy(alpha = 0.18f),
            1f to Color.Transparent,
            start = Offset(x - band / 2, surface),
            end = Offset(x + band / 2, surface + band),
        ),
        topLeft = Offset(0f, surface),
        size = Size(size.width, size.height - surface),
    )
}

/** The drop from the design: 20×26, pointed top. */
private fun DrawScope.drawDrop(center: Offset, color: Color) {
    val s = 1.dp.toPx()
    val left = center.x - 10 * s
    val top = center.y - 26 * s
    val p = Path().apply {
        moveTo(left + 10 * s, top + 1 * s)
        cubicTo(left + 10 * s, top + 1 * s, left + 2 * s, top + 11 * s, left + 2 * s, top + 17 * s)
        cubicTo(left + 2 * s, top + 21.4f * s, left + 5.6f * s, top + 25 * s, left + 10 * s, top + 25 * s)
        cubicTo(left + 14.4f * s, top + 25 * s, left + 18 * s, top + 21.4f * s, left + 18 * s, top + 17 * s)
        cubicTo(left + 18 * s, top + 11 * s, left + 10 * s, top + 1 * s, left + 10 * s, top + 1 * s)
        close()
    }
    drawPath(p, color)
}

/** 1250 → "1.250" in Italian, "1,250" in English (also for 4-digit numbers). */
internal fun groupThousands(value: Int, locale: Locale): String {
    val sep = DecimalFormatSymbols.getInstance(locale).groupingSeparator
    val digits = kotlin.math.abs(value).toString()
    val grouped = digits.reversed().chunked(3).joinToString(sep.toString()).reversed()
    return if (value < 0) "-$grouped" else grouped
}

@Composable
private fun fixedSp(size: Dp): TextUnit = with(LocalDensity.current) { size.toSp() }

@Composable
fun rememberReduceMotion(): Boolean {
    val context = LocalContext.current
    return remember {
        Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
    }
}

private fun haptic(view: View, double: Boolean, tick: Boolean = false) {
    val constant = when {
        tick -> HapticFeedbackConstants.CLOCK_TICK
        double && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R -> HapticFeedbackConstants.CONFIRM
        double -> HapticFeedbackConstants.LONG_PRESS
        else -> HapticFeedbackConstants.VIRTUAL_KEY
    }
    view.performHapticFeedback(constant)
}
