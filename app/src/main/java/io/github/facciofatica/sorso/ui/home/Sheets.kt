package io.github.facciofatica.sorso.ui.home

import android.view.HapticFeedbackConstants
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
private fun SorsoSheet(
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

private fun title(palette: SorsoPalette) = TextStyle(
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
    onAdd: (Int) -> Unit,
) {
    var value by remember { mutableFloatStateOf(initialMl.toFloat()) }
    val ml = (value / STEP_ML).roundToInt() * STEP_ML
    SorsoSheet(palette, onDismiss) { close ->
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            BasicText(stringResource(R.string.other_amount), Modifier.weight(1f), style = title(palette))
            CloseButton(palette, close)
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
        Spacer(Modifier.height(22.dp))
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
        ) {
            QuickAmounts.forEach { amount ->
                val selected = amount == ml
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
                        stringResource(R.string.ml_value, amount),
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
                    onAdd(ml)
                    close()
                },
            contentAlignment = Alignment.Center,
        ) {
            BasicText(
                stringResource(R.string.add_ml, ml),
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
                Icon(SorsoIcons.forMl(sip.ml), palette.sheetContent, Modifier.size(20.dp, 22.dp))
            }
            Spacer(Modifier.size(14.dp))
            Column(Modifier.weight(1f)) {
                BasicText(
                    stringResource(R.string.ml_value, sip.ml),
                    style = TextStyle(fontFamily = Bricolage, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp, color = palette.sheetContent),
                )
                BasicText(time, style = TextStyle(fontFamily = Bricolage, fontSize = 13.sp, color = palette.sheetMuted))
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

@Composable
private fun CloseButton(palette: SorsoPalette, onClick: () -> Unit) {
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
private fun Icon(image: ImageVector, tint: Color, modifier: Modifier) {
    Image(image, contentDescription = null, colorFilter = ColorFilter.tint(tint), modifier = modifier)
}
