package io.github.facciofatica.sorso.ui.home

import android.view.HapticFeedbackConstants
import io.github.facciofatica.sorso.data.Drink
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import io.github.facciofatica.sorso.R
import io.github.facciofatica.sorso.data.DayClock
import io.github.facciofatica.sorso.data.Sip
import io.github.facciofatica.sorso.ui.theme.Bricolage
import io.github.facciofatica.sorso.ui.theme.BricolageDisplay
import io.github.facciofatica.sorso.ui.theme.SorsoPalette
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

private const val MIN_ML = 50
private const val MAX_ML = 1500
private const val STEP_ML = 10
private val QuickAmounts = listOf(100, 200, 330, 750)

/** Shared frame of both sheets: white (or night) card, handle, title row. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SorsoSheet(
    palette: SorsoPalette,
    onDismiss: () -> Unit,
    content: @Composable ColumnScope.(close: () -> Unit) -> Unit,
) {
    // Hidden or fully open, no half-way stop.
    val state = rememberBottomSheetState(SheetValue.Hidden, setOf(SheetValue.Hidden, SheetValue.Expanded))
    val scope = rememberCoroutineScope()
    val close: () -> Unit = {
        scope.launch { state.hide() }.invokeOnCompletion { if (!state.isVisible) onDismiss() }
    }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = state,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
        containerColor = palette.sheet,
        contentColor = palette.sheetContent,
        scrimColor = Color(0x73111111),
        dragHandle = {
            Box(
                Modifier
                    .padding(top = 14.dp, bottom = 6.dp)
                    .size(40.dp, 5.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(palette.sheetLine),
            )
        },
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(start = 28.dp, end = 28.dp, top = 10.dp, bottom = 28.dp),
        ) {
            content(close)
        }
    }
}

internal fun title(palette: SorsoPalette) = TextStyle(
    fontFamily = Bricolage,
    fontWeight = FontWeight.ExtraBold,
    fontSize = 22.sp,
    color = palette.sheetContent,
)

@Composable
fun OtherAmountSheet(
    palette: SorsoPalette,
    initialMl: Int,
    onDismiss: () -> Unit,
    onAdd: (Int, Drink) -> Unit,
    title: String = stringResource(R.string.other_amount),
    buttonLabel: (@Composable (Int) -> String)? = null,
    showQuickAmounts: Boolean = true,
    /** Sostenitore: choose what you drank, not only how much. */
    showDrinks: Boolean = false,
    initialDrink: Drink = Drink.Water,
    /** "Idratazione reale": the button says how much the drink counts. */
    realHydration: Boolean = false,
) {
    var value by remember { mutableFloatStateOf(initialMl.toFloat()) }
    var drink by remember { mutableStateOf(initialDrink) }
    val ml = (value / STEP_ML).roundToInt() * STEP_ML
    SorsoSheet(palette, onDismiss) { close ->
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            BasicText(title, Modifier.weight(1f), style = title(palette))
            CloseButton(palette, close)
        }
        if (showDrinks) {
            Spacer(Modifier.height(18.dp))
            DrinkPicker(palette, drink) {
                // Each drink brings its own sizes: a coffee starts from a cup, not from 330 ml.
                if (it != drink && showQuickAmounts) value = it.sizes[1].toFloat()
                drink = it
            }
        }
        Spacer(Modifier.height(22.dp))
        Row(Modifier.align(Alignment.CenterHorizontally), verticalAlignment = Alignment.Bottom) {
            BasicText(
                ml.toString(),
                style = TextStyle(
                    fontFamily = BricolageDisplay,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 72.sp,
                    letterSpacing = (-0.04).em,
                    lineHeight = 1.em,
                    fontFeatureSettings = "tnum",
                    color = palette.sheetContent,
                ),
            )
            Spacer(Modifier.size(6.dp))
            BasicText(
                "ml",
                Modifier.padding(bottom = 8.dp),
                style = TextStyle(fontFamily = Bricolage, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = palette.sheetContent),
            )
        }
        Spacer(Modifier.height(22.dp))
        Ruler(value = value, onValueChange = { value = it }, palette = palette)
        if (showQuickAmounts) Spacer(Modifier.height(22.dp))
        if (showQuickAmounts) Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
        ) {
            val amounts = if (showDrinks) drink.sizes else QuickAmounts
            amounts.forEachIndexed { i, amount ->
                val selected = amount == ml
                val name = sizeName(drink, i)
                Box(
                    Modifier
                        .height(40.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (selected) palette.accent else Color.Transparent)
                        .border(1.5.dp, if (selected) Color.Transparent else palette.sheetLine, RoundedCornerShape(20.dp))
                        .clickable(role = Role.Button) { value = amount.toFloat() }
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    BasicText(
                        if (showDrinks && name != null) "$name · $amount" else stringResource(R.string.ml_value, amount),
                        style = TextStyle(
                            fontFamily = Bricolage,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = if (selected) palette.accentContent else palette.sheetContent,
                        ),
                    )
                }
            }
        }
        Spacer(Modifier.height(22.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .height(60.dp)
                .clip(RoundedCornerShape(30.dp))
                .background(palette.accent)
                .clickable(role = Role.Button) {
                    onAdd(ml, drink)
                    close()
                },
            contentAlignment = Alignment.Center,
        ) {
            val base = when {
                buttonLabel != null -> buttonLabel(ml)
                showDrinks && drink != Drink.Water -> stringResource(R.string.add_drink, drinkName(drink).lowercase())
                else -> stringResource(R.string.add_ml, ml)
            }
            val counted = drink.counted(ml, realHydration)
            BasicText(
                when {
                    buttonLabel != null -> base
                    drink.alcohol -> stringResource(R.string.add_not_counted, base)
                    counted != ml -> stringResource(R.string.add_counts, base, counted)
                    else -> base
                },
                style = TextStyle(fontFamily = Bricolage, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = palette.accentContent),
            )
        }
    }
}

/** Horizontal ruler: one tick every 10 ml, a tall one every 50 ml. Drag left to add. */
@Composable
private fun Ruler(value: Float, onValueChange: (Float) -> Unit, palette: SorsoPalette) {
    val view = LocalView.current
    val label = stringResource(R.string.drag_to_adjust)
    var lastStep by remember { mutableFloatStateOf((value / STEP_ML).roundToInt().toFloat()) }
    val current by androidx.compose.runtime.rememberUpdatedState(value)
    Canvas(
        Modifier
            .fillMaxWidth()
            .height(40.dp)
            .semantics { contentDescription = label }
            .pointerInput(Unit) {
                val spacing = 12.dp.toPx()
                detectHorizontalDragGestures(
                    onDragEnd = {
                        onValueChange(((current / STEP_ML).roundToInt() * STEP_ML).toFloat())
                    },
                ) { change, dx ->
                    change.consume()
                    val next = (current - dx / spacing * STEP_ML).coerceIn(MIN_ML.toFloat(), MAX_ML.toFloat())
                    onValueChange(next)
                    val step = (next / STEP_ML).roundToInt().toFloat()
                    if (step != lastStep) {
                        lastStep = step
                        view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                    }
                }
            },
    ) {
        val spacing = 12.dp.toPx()
        val w = 2.dp.toPx()
        val center = size.width / 2f
        val visible = (size.width / spacing / 2f).toInt() + 2
        val base = (value / STEP_ML).roundToInt()
        for (i in -visible..visible) {
            val tickMl = (base + i) * STEP_ML
            if (tickMl < MIN_ML || tickMl > MAX_ML) continue
            val x = center + (tickMl - value) / STEP_ML * spacing
            val major = tickMl % 50 == 0
            val h = if (major) 28.dp.toPx() else 14.dp.toPx()
            drawRoundRect(
                color = palette.sheetLine,
                topLeft = Offset(x - w / 2, size.height - h),
                size = Size(w, h),
                cornerRadius = CornerRadius(w / 2),
            )
        }
        val iw = 3.dp.toPx()
        drawRoundRect(
            color = palette.accent,
            topLeft = Offset(center - iw / 2, 0f),
            size = Size(iw, size.height),
            cornerRadius = CornerRadius(iw / 2),
        )
    }
}

@Composable
fun TodaySipsSheet(
    palette: SorsoPalette,
    sips: List<Sip>,
    totalLabel: String,
    dayEndHour: Int = DayClock.DEFAULT_DAY_END_HOUR,
    onDismiss: () -> Unit,
    onDelete: (Sip) -> Unit,
) {
    val locale = LocalConfiguration.current.locales[0]
    val timeFormat = remember(locale) { DateTimeFormatter.ofPattern("HH:mm", locale) }
    SorsoSheet(palette, onDismiss) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
            BasicText(stringResource(R.string.today_sips), Modifier.weight(1f), style = title(palette))
            BasicText(
                "$totalLabel ml",
                Modifier.padding(bottom = 3.dp),
                style = TextStyle(fontFamily = Bricolage, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = palette.sheetContent),
            )
        }
        if (sips.any { Drink.of(it.drink) != Drink.Water }) {
            Spacer(Modifier.height(14.dp))
            DrinkBreakdown(palette, sips)
        }
        Spacer(Modifier.height(16.dp))
        if (sips.isEmpty()) {
            BasicText(
                stringResource(R.string.no_sips_yet),
                Modifier.fillMaxWidth().padding(vertical = 24.dp),
                style = TextStyle(fontFamily = Bricolage, fontSize = 15.sp, color = palette.sheetMuted, textAlign = TextAlign.Center),
            )
        } else {
            LazyColumn(Modifier.heightIn(max = 420.dp)) {
                items(sips, key = { it.id }) { sip ->
                    val time = timeFormat.format(Instant.ofEpochMilli(sip.atMillis).atZone(ZoneId.systemDefault()))
                    SipRow(palette, sip, time, onDelete)
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        BasicText(
            stringResource(R.string.day_closes_at, "$dayEndHour:00"),
            Modifier.fillMaxWidth(),
            style = TextStyle(fontFamily = Bricolage, fontSize = 13.sp, color = palette.sheetMuted, textAlign = TextAlign.Center),
        )
    }
}

/** One choice among a few, saved at once. */
@Composable
fun ChoiceSheet(
    palette: SorsoPalette,
    title: String,
    options: List<Pair<Int, String>>,
    selected: Int,
    onDismiss: () -> Unit,
    onSelect: (Int) -> Unit,
) {
    SorsoSheet(palette, onDismiss) { close ->
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            BasicText(title, Modifier.weight(1f), style = title(palette))
            CloseButton(palette, close)
        }
        Spacer(Modifier.height(16.dp))
        options.forEach { (value, label) ->
            val on = value == selected
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .height(52.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .background(if (on) palette.accent else Color.Transparent)
                    .border(1.5.dp, if (on) Color.Transparent else palette.sheetLine, RoundedCornerShape(26.dp))
                    .clickable(role = Role.RadioButton) {
                        onSelect(value)
                        close()
                    }
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BasicText(
                    label,
                    style = TextStyle(fontFamily = Bricolage, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = if (on) palette.accentContent else palette.sheetContent),
                )
            }
        }
    }
}

/** Name of a drink, for lists and pickers. */
@Composable
fun drinkName(drink: Drink): String = stringResource(
    when (drink) {
        Drink.Water -> R.string.drink_water
        Drink.Tea -> R.string.drink_tea
        Drink.Coffee -> R.string.drink_coffee
        Drink.Milk -> R.string.drink_milk
        Drink.Juice -> R.string.drink_juice
        Drink.Sparkling -> R.string.drink_sparkling
        Drink.Herbal -> R.string.drink_herbal
        Drink.Sport -> R.string.drink_sport
        Drink.Soda -> R.string.drink_soda
        Drink.Beer -> R.string.drink_beer
        Drink.Wine -> R.string.drink_wine
        Drink.Spritz -> R.string.drink_spritz
    },
)

/** Coffee comes in cups, not in millilitres. */
@Composable
private fun sizeName(drink: Drink, index: Int): String? = when (drink) {
    Drink.Coffee -> stringResource(listOf(R.string.size_espresso, R.string.size_cup, R.string.size_mug)[index])
    Drink.Beer -> stringResource(listOf(R.string.size_beer_small, R.string.size_beer_medium, R.string.size_pint)[index])
    Drink.Wine -> if (index == 1) stringResource(R.string.size_wine_glass) else null
    else -> null
}

/** The colour of a drink in the glass: water follows the palette, the others are fixed. */
fun drinkColor(drink: Drink, palette: SorsoPalette): Color = if (drink == Drink.Water) palette.water else Color(drink.color)

/** Eight drinks in two rows of four: a coloured dot, the icon and the name. */
@Composable
fun DrinkPicker(palette: SorsoPalette, selected: Drink, onSelect: (Drink) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Drink.entries.chunked(4).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                row.forEach { d ->
                    val on = d == selected
                    val name = drinkName(d)
                    Column(
                        Modifier
                            .weight(1f)
                            .height(64.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (on) palette.sheetChip else Color.Transparent)
                            .border(if (on) 2.dp else 1.dp, if (on) palette.sheetContent else palette.sheetLine, RoundedCornerShape(16.dp))
                            .clickable(role = Role.RadioButton) { onSelect(d) }
                            .semantics { contentDescription = name }
                            .padding(horizontal = 4.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Box(contentAlignment = Alignment.BottomEnd) {
                            Icon(SorsoIcons.forDrink(d, 250), palette.sheetContent, Modifier.size(20.dp, 22.dp))
                            Box(
                                Modifier
                                    .offset(x = 4.dp, y = 2.dp)
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(drinkColor(d, palette))
                                    .border(1.5.dp, palette.sheet, CircleShape),
                            )
                        }
                        BasicText(
                            name,
                            maxLines = 1,
                            style = TextStyle(fontFamily = Bricolage, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = palette.sheetContent, textAlign = TextAlign.Center),
                        )
                    }
                }
            }
        }
    }
}

/** Today in one bar: how much of each drink, in the order of the list below. */
@Composable
private fun DrinkBreakdown(palette: SorsoPalette, sips: List<Sip>) {
    // What each drink added, so the parts sum to the total in the title (also with Idratazione reale).
    val byDrink = sips.groupBy { Drink.of(it.drink) }.mapValues { (d, l) -> l.sumOf { if (d.alcohol) it.ml else it.counted } }
        .toList().sortedBy { it.first.ordinal }
    val total = byDrink.filter { !it.first.alcohol }.sumOf { it.second }.coerceAtLeast(1)
    Column {
        Row(Modifier.fillMaxWidth().height(12.dp).clip(RoundedCornerShape(6.dp))) {
            // Alcohol is listed below but takes no room in the bar: it adds nothing to the total.
            byDrink.filter { !it.first.alcohol && it.second > 0 }.forEach { (d, ml) ->
                Box(Modifier.weight(ml.toFloat() / total).fillMaxHeight().background(drinkColor(d, palette)))
            }
        }
        Spacer(Modifier.height(10.dp))
        androidx.compose.foundation.layout.FlowRow(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            byDrink.forEach { (d, ml) ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(9.dp).clip(CircleShape).background(drinkColor(d, palette)))
                    Spacer(Modifier.size(6.dp))
                    BasicText(
                        "${drinkName(d)} $ml",
                        style = TextStyle(fontFamily = Bricolage, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = palette.sheetMuted),
                    )
                }
            }
        }
    }
}

@Composable
private fun SipRow(palette: SorsoPalette, sip: Sip, time: String, onDelete: (Sip) -> Unit) {
    val deleteLabel = stringResource(R.string.delete_sip, sip.ml, time)
    Column {
        Box(Modifier.fillMaxWidth().height(1.dp).background(palette.sheetLine))
        Row(
            Modifier.fillMaxWidth().heightIn(min = 64.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier.size(40.dp).clip(RoundedCornerShape(14.dp)).background(palette.sheetChip),
                contentAlignment = Alignment.Center,
            ) {
                Icon(SorsoIcons.forDrink(Drink.of(sip.drink), sip.ml), palette.sheetContent, Modifier.size(20.dp, 22.dp))
                Box(
                    Modifier
                        .align(Alignment.BottomEnd)
                        .padding(3.dp)
                        .size(9.dp)
                        .clip(CircleShape)
                        .background(drinkColor(Drink.of(sip.drink), palette))
                        .border(1.5.dp, palette.sheetChip, CircleShape),
                )
            }
            Spacer(Modifier.size(14.dp))
            Column(Modifier.weight(1f)) {
                BasicText(
                    stringResource(R.string.ml_value, sip.ml),
                    style = TextStyle(fontFamily = Bricolage, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp, color = palette.sheetContent),
                )
                val drink = Drink.of(sip.drink)
                val parts = buildList {
                    add(time)
                    if (drink != Drink.Water) add(drinkName(drink))
                    if (sip.counted in 1 until sip.ml) add(stringResource(R.string.sip_counts, sip.counted))
                    if (drink.alcohol) add(stringResource(R.string.sip_not_counted))
                }
                BasicText(
                    parts.joinToString(" · "),
                    style = TextStyle(fontFamily = Bricolage, fontSize = 13.sp, color = palette.sheetMuted),
                )
            }
            Box(
                Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .clickable(role = Role.Button) { onDelete(sip) }
                    .semantics { contentDescription = deleteLabel },
                contentAlignment = Alignment.Center,
            ) {
                Icon(SorsoIcons.Trash, palette.sheetMuted, Modifier.size(18.dp))
            }
        }
    }
}

/** A value changed with − and +, then saved. Used for the goal, the reminder window and the day end. */
@Composable
fun StepperSheet(
    palette: SorsoPalette,
    title: String,
    note: String?,
    steppers: List<StepperSpec>,
    onDismiss: () -> Unit,
    onSave: (List<Int>) -> Unit,
) {
    val values = remember { androidx.compose.runtime.mutableStateListOf(*steppers.map { it.value }.toTypedArray()) }
    SorsoSheet(palette, onDismiss) { close ->
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            BasicText(title, Modifier.weight(1f), style = title(palette))
            CloseButton(palette, close)
        }
        if (note != null) {
            Spacer(Modifier.height(8.dp))
            BasicText(note, style = TextStyle(fontFamily = Bricolage, fontSize = 14.sp, lineHeight = 1.45.em, color = palette.sheetMuted))
        }
        steppers.forEachIndexed { i, spec ->
            Spacer(Modifier.height(24.dp))
            if (spec.label != null) {
                BasicText(spec.label, style = TextStyle(fontFamily = Bricolage, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = palette.sheetMuted))
                Spacer(Modifier.height(8.dp))
            }
            Stepper(
                value = values[i],
                display = spec.display,
                unit = spec.unit,
                canDec = values[i] - spec.step >= spec.min,
                canInc = values[i] + spec.step <= spec.max,
                decLabel = spec.decLabel,
                incLabel = spec.incLabel,
                fg = palette.sheetContent,
                buttonBg = palette.sheetChip,
                line = palette.sheetLine,
                numberSize = if (steppers.size > 1) 44 else 64,
                onDec = { values[i] -= spec.step },
                onInc = { values[i] += spec.step },
            )
        }
        Spacer(Modifier.height(28.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .height(60.dp)
                .clip(RoundedCornerShape(30.dp))
                .background(palette.accent)
                .clickable(role = Role.Button) {
                    onSave(values.toList())
                    close()
                },
            contentAlignment = Alignment.Center,
        ) {
            BasicText(
                stringResource(R.string.save),
                style = TextStyle(fontFamily = Bricolage, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = palette.accentContent),
            )
        }
    }
}

data class StepperSpec(
    val value: Int,
    val step: Int,
    val min: Int,
    val max: Int,
    val display: (Int) -> String,
    val unit: String?,
    val decLabel: String,
    val incLabel: String,
    val label: String? = null,
)

/** − value + , as in the first start screen. */
@Composable
fun Stepper(
    value: Int,
    display: (Int) -> String,
    unit: String?,
    canDec: Boolean,
    canInc: Boolean,
    decLabel: String,
    incLabel: String,
    fg: Color,
    buttonBg: Color,
    line: Color,
    numberSize: Int = 64,
    onDec: () -> Unit,
    onInc: () -> Unit,
) {
    val view = LocalView.current
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        StepButton("−", decLabel, canDec, fg, buttonBg, line) {
            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
            onDec()
        }
        Row(Modifier.weight(1f), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.Bottom) {
            BasicText(
                display(value),
                style = TextStyle(
                    fontFamily = BricolageDisplay,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = numberSize.sp,
                    letterSpacing = (-0.04).em,
                    lineHeight = 1.em,
                    fontFeatureSettings = "tnum",
                    color = fg,
                ),
            )
            if (unit != null) {
                Spacer(Modifier.size(6.dp))
                BasicText(
                    unit,
                    Modifier.padding(bottom = (numberSize / 9).dp),
                    style = TextStyle(fontFamily = Bricolage, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = fg),
                )
            }
        }
        StepButton("+", incLabel, canInc, fg, buttonBg, line) {
            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
            onInc()
        }
    }
}

@Composable
private fun StepButton(symbol: String, label: String, enabled: Boolean, fg: Color, bg: Color, line: Color, onClick: () -> Unit) {
    Box(
        Modifier
            .size(56.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(bg)
            .border(1.5.dp, line, RoundedCornerShape(28.dp))
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        BasicText(
            symbol,
            style = TextStyle(fontFamily = Bricolage, fontWeight = FontWeight.SemiBold, fontSize = 28.sp, color = fg.copy(alpha = if (enabled) 1f else 0.3f)),
        )
    }
}

@Composable
internal fun CloseButton(palette: SorsoPalette, onClick: () -> Unit) {
    val label = stringResource(R.string.close)
    Box(
        Modifier
            .size(44.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(palette.sheetChip)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Icon(SorsoIcons.Close, palette.sheetContent, Modifier.size(16.dp))
    }
}

@Composable
internal fun Icon(image: ImageVector, tint: Color, modifier: Modifier) {
    Image(image, contentDescription = null, colorFilter = ColorFilter.tint(tint), modifier = modifier)
}
