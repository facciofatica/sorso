package io.github.facciofatica.sorso.ui.settings

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import io.github.facciofatica.sorso.R
import io.github.facciofatica.sorso.data.Settings
import io.github.facciofatica.sorso.data.ThemeMode
import io.github.facciofatica.sorso.ui.common.BackHeader
import io.github.facciofatica.sorso.ui.home.ChoiceSheet
import io.github.facciofatica.sorso.ui.home.drinkName
import io.github.facciofatica.sorso.ui.home.SorsoIcons
import io.github.facciofatica.sorso.ui.common.HomeSide
import io.github.facciofatica.sorso.ui.home.OtherAmountSheet
import io.github.facciofatica.sorso.ui.home.StepperSheet
import io.github.facciofatica.sorso.ui.home.StepperSpec
import io.github.facciofatica.sorso.ui.home.groupThousands
import io.github.facciofatica.sorso.ui.theme.Bricolage
import io.github.facciofatica.sorso.ui.theme.LocalPalette
import io.github.facciofatica.sorso.ui.theme.SorsoPalette
import java.time.LocalDate

private sealed interface Editing {
    data object Goal : Editing
    data class Format(val index: Int) : Editing
    data object Window : Editing
    data object DayEnd : Editing
    data object Interval : Editing
}

@Composable
fun SettingsScreen(
    settings: Settings,
    goalMl: Int,
    onBack: () -> Unit,
    onUpdate: ((Settings) -> Settings) -> Unit,
    onSetGoal: (Int) -> Unit,
    onExport: (android.net.Uri, (Boolean) -> Unit) -> Unit,
    onImport: (android.net.Uri, (Boolean) -> Unit) -> Unit,
    onOpenSupporter: () -> Unit = {},
) {
    val palette = LocalPalette.current
    val context = LocalContext.current
    val locale = LocalConfiguration.current.locales[0]
    var editing by remember { mutableStateOf<Editing?>(null) }
    var pendingImport by remember { mutableStateOf<android.net.Uri?>(null) }

    fun toast(ok: Boolean, okText: Int) {
        Toast.makeText(context, if (ok) okText else R.string.data_error, Toast.LENGTH_SHORT).show()
    }

    val notificationPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            onUpdate { it.copy(remindersOn = true) }
        } else {
            Toast.makeText(context, R.string.notifications_denied, Toast.LENGTH_LONG).show()
        }
    }
    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) onExport(uri) { toast(it, R.string.export_done) }
    }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) pendingImport = uri
    }

    fun setReminders(on: Boolean) {
        if (!on) {
            onUpdate { it.copy(remindersOn = false) }
            return
        }
        // The only permission sorso asks for, and only here.
        val needsPermission = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        if (needsPermission) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            onUpdate { it.copy(remindersOn = true) }
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(palette.background)
            // The status bar stays clear: the page scrolls below it, not under the clock.
            .windowInsetsPadding(WindowInsets.systemBars.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
            .verticalScroll(rememberScrollState())
            .windowInsetsPadding(WindowInsets.systemBars.only(WindowInsetsSides.Bottom))
            .padding(start = 28.dp, end = 28.dp, top = 20.dp, bottom = 32.dp),
    ) {
        BackHeader(palette, HomeSide.Right, onBack)
        Spacer(Modifier.height(12.dp))
        BasicText(
            stringResource(R.string.settings_title),
            style = TextStyle(fontFamily = Bricolage, fontWeight = FontWeight.ExtraBold, fontSize = 34.sp, letterSpacing = (-0.03).em, color = palette.page),
        )

        SupporterCard(settings.supporter, palette, onOpenSupporter)

        Section(stringResource(R.string.section_goal), palette)
        ValueRow(stringResource(R.string.every_day), "${groupThousands(goalMl, locale)} ml", palette) { editing = Editing.Goal }

        Section(stringResource(R.string.section_quick_add), palette)
        Row(Modifier.fillMaxWidth().padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            settings.formats.forEachIndexed { i, ml ->
                Box(
                    Modifier
                        .weight(1f)
                        .height(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .border(1.5.dp, palette.line, RoundedCornerShape(14.dp))
                        .clickable(role = Role.Button) { editing = Editing.Format(i) },
                    contentAlignment = Alignment.Center,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        val drink = settings.drinks[i]
                        if (drink != io.github.facciofatica.sorso.data.Drink.Water) {
                            Image(SorsoIcons.forDrink(drink, ml), contentDescription = drinkName(drink), colorFilter = ColorFilter.tint(palette.page), modifier = Modifier.size(15.dp, 16.dp))
                            Spacer(Modifier.width(5.dp))
                        }
                        BasicText(
                            stringResource(R.string.ml_value, ml),
                            style = TextStyle(fontFamily = Bricolage, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, color = palette.page),
                        )
                    }
                }
            }
        }
        Note(stringResource(if (settings.supporter) R.string.quick_add_note_supporter else R.string.quick_add_note), palette)
        if (settings.supporter) {
            SwitchRow(stringResource(R.string.real_hydration_title), settings.realHydrationOn, palette) { on ->
                onUpdate { it.copy(realHydrationOn = on) }
            }
            Note(stringResource(R.string.real_hydration_note), palette)
            SwitchRow(stringResource(R.string.show_alcohol), settings.showAlcohol, palette) { on ->
                onUpdate { it.copy(showAlcohol = on) }
            }
            Note(stringResource(R.string.show_alcohol_note), palette)
        }

        Section(stringResource(R.string.section_reminders), palette)
        SwitchRow(stringResource(R.string.remind_me), settings.remindersOn, palette, onChange = { setReminders(it) })
        ValueRow(
            stringResource(R.string.from_to),
            stringResource(R.string.hours_range, "${settings.reminderFrom}:00", "${settings.reminderTo}:00"),
            palette,
            enabled = settings.remindersOn,
        ) { editing = Editing.Window }
        ValueRow(
            stringResource(R.string.reminder_every),
            intervalLabel(settings.reminderEvery),
            palette,
            enabled = settings.remindersOn,
            locked = !settings.supporter,
        ) { if (settings.supporter) editing = Editing.Interval else onOpenSupporter() }
        SwitchRow(stringResource(R.string.skip_if_recent), settings.skipIfRecent, palette, enabled = settings.remindersOn) { on ->
            onUpdate { it.copy(skipIfRecent = on) }
        }
        Note(stringResource(R.string.reminders_hint_every, intervalLabel(settings.reminderEvery)), palette)

        Section(stringResource(R.string.section_day), palette)
        ValueRow(stringResource(R.string.day_closes), "${settings.dayEndHour}:00", palette) { editing = Editing.DayEnd }

        Section(stringResource(R.string.section_look), palette)
        ThemeSelector(settings.theme, palette) { mode -> onUpdate { it.copy(theme = mode) } }
        Spacer(Modifier.height(14.dp))
        ColorPicker(settings, palette, onLocked = onOpenSupporter) { c -> onUpdate { it.copy(colors = c) } }
        Spacer(Modifier.height(14.dp))
        IconPicker(settings, palette, onLocked = onOpenSupporter) { i -> onUpdate { it.copy(icon = i) } }
        if (settings.supporter) Note(stringResource(R.string.icon_note), palette)

        Section(stringResource(R.string.section_data), palette)
        ValueRow(stringResource(R.string.export_data), "", palette) {
            exportLauncher.launch("sorso-${LocalDate.now()}.json")
        }
        ValueRow(stringResource(R.string.import_data), "", palette) {
            importLauncher.launch(arrayOf("application/json", "application/octet-stream", "text/plain"))
        }

        Section(stringResource(R.string.section_more), palette)
        ValueRow(stringResource(R.string.other_apps), "", palette) {
            runCatching {
                context.startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(io.github.facciofatica.sorso.BuildConfig.SITE_URL)))
            }
        }

        Spacer(Modifier.height(28.dp))
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(palette.card).padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Image(LockIcon, contentDescription = null, colorFilter = ColorFilter.tint(palette.muted), modifier = Modifier.size(16.dp))
            BasicText(
                stringResource(R.string.privacy_note),
                style = TextStyle(fontFamily = Bricolage, fontSize = 13.sp, lineHeight = 1.45.em, color = palette.muted),
            )
        }
    }

    when (val e = editing) {
        Editing.Goal -> StepperSheet(
            palette = palette,
            title = stringResource(R.string.daily_goal),
            note = stringResource(R.string.goal_from_today),
            steppers = listOf(
                StepperSpec(
                    value = goalMl, step = 250, min = 500, max = 6000,
                    display = { groupThousands(it, locale) }, unit = "ml",
                    decLabel = stringResource(R.string.minus_ml, 250), incLabel = stringResource(R.string.plus_ml, 250),
                ),
            ),
            onDismiss = { editing = null },
            onSave = { onSetGoal(it[0]) },
        )
        is Editing.Format -> OtherAmountSheet(
            palette = palette,
            initialMl = settings.formats[e.index],
            onDismiss = { editing = null },
            showDrinks = settings.supporter,
            showAlcohol = settings.showAlcohol,
            initialDrink = settings.drinks[e.index],
            onAdd = { ml, drink ->
                onUpdate { s ->
                    s.copy(
                        formats = s.formats.toMutableList().also { it[e.index] = ml },
                        formatDrinks = s.formatDrinks.toMutableList().also { it[e.index] = drink },
                    )
                }
            },
            title = stringResource(R.string.format_title),
            buttonLabel = { stringResource(R.string.save) },
            showQuickAmounts = false,
        )
        Editing.Window -> StepperSheet(
            palette = palette,
            title = stringResource(R.string.section_reminders),
            note = stringResource(R.string.reminders_hint_every, intervalLabel(settings.reminderEvery)),
            steppers = listOf(
                StepperSpec(
                    value = settings.reminderFrom, step = 1, min = 5, max = 13,
                    display = { "$it:00" }, unit = null,
                    decLabel = stringResource(R.string.minus_hour), incLabel = stringResource(R.string.plus_hour),
                    label = stringResource(R.string.from_label),
                ),
                StepperSpec(
                    value = settings.reminderTo, step = 1, min = 14, max = 23,
                    display = { "$it:00" }, unit = null,
                    decLabel = stringResource(R.string.minus_hour), incLabel = stringResource(R.string.plus_hour),
                    label = stringResource(R.string.to_label),
                ),
            ),
            onDismiss = { editing = null },
            onSave = { v -> onUpdate { it.copy(reminderFrom = v[0], reminderTo = v[1]) } },
        )
        Editing.DayEnd -> StepperSheet(
            palette = palette,
            title = stringResource(R.string.day_closes),
            note = stringResource(R.string.day_end_note),
            steppers = listOf(
                StepperSpec(
                    value = settings.dayEndHour, step = 1, min = 0, max = 6,
                    display = { "$it:00" }, unit = null,
                    decLabel = stringResource(R.string.minus_hour), incLabel = stringResource(R.string.plus_hour),
                ),
            ),
            onDismiss = { editing = null },
            onSave = { v -> onUpdate { it.copy(dayEndHour = v[0]) } },
        )
        Editing.Interval -> ChoiceSheet(
            palette = palette,
            title = stringResource(R.string.reminder_every),
            options = io.github.facciofatica.sorso.data.REMINDER_INTERVALS.map { it to intervalLabel(it) },
            selected = settings.reminderEveryMin,
            onDismiss = { editing = null },
            onSelect = { v -> onUpdate { it.copy(reminderEveryMin = v) } },
        )
        null -> Unit
    }

    pendingImport?.let { uri ->
        AlertDialog(
            onDismissRequest = { pendingImport = null },
            containerColor = palette.sheet,
            titleContentColor = palette.sheetContent,
            textContentColor = palette.sheetMuted,
            title = { Text(stringResource(R.string.import_confirm_title), fontFamily = Bricolage, fontWeight = FontWeight.ExtraBold) },
            text = { Text(stringResource(R.string.import_confirm_body), fontFamily = Bricolage) },
            confirmButton = {
                TextButton(onClick = {
                    pendingImport = null
                    onImport(uri) { toast(it, R.string.import_done) }
                }) {
                    Text(stringResource(R.string.import_confirm_yes), fontFamily = Bricolage, fontWeight = FontWeight.Bold, color = palette.accent)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingImport = null }) {
                    Text(stringResource(R.string.cancel), fontFamily = Bricolage, color = palette.sheetContent)
                }
            },
        )
    }
}

@Composable
private fun Section(title: String, palette: SorsoPalette) {
    BasicText(
        title.uppercase(LocalConfiguration.current.locales[0]),
        Modifier.padding(top = 26.dp, bottom = 6.dp),
        style = TextStyle(fontFamily = Bricolage, fontWeight = FontWeight.Bold, fontSize = 13.sp, letterSpacing = 0.08.em, color = palette.muted),
    )
}

@Composable
private fun Note(text: String, palette: SorsoPalette) {
    BasicText(
        text,
        Modifier.padding(top = 4.dp),
        style = TextStyle(fontFamily = Bricolage, fontSize = 13.sp, lineHeight = 1.45.em, color = palette.muted),
    )
}

@Composable
private fun RowFrame(palette: SorsoPalette, modifier: Modifier, content: @Composable RowScope.() -> Unit) {
    Column(modifier) {
        Box(Modifier.fillMaxWidth().height(1.dp).background(palette.line))
        Row(Modifier.fillMaxWidth().heightIn(min = 56.dp), verticalAlignment = Alignment.CenterVertically) { content() }
    }
}

@Composable
private fun ValueRow(label: String, value: String, palette: SorsoPalette, enabled: Boolean = true, locked: Boolean = false, onClick: () -> Unit) {
    RowFrame(
        palette,
        Modifier
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .then(if (enabled) Modifier else Modifier.background(Color.Transparent)),
    ) {
        val alpha = if (enabled) 1f else 0.4f
        BasicText(
            label,
            Modifier.weight(1f),
            style = TextStyle(fontFamily = Bricolage, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = palette.page.copy(alpha = alpha)),
        )
        if (locked) {
            SupporterBadge(palette)
            Spacer(Modifier.width(8.dp))
        } else if (value.isNotEmpty()) {
            BasicText(value, style = TextStyle(fontFamily = Bricolage, fontSize = 15.sp, color = palette.muted.copy(alpha = palette.muted.alpha * alpha)))
            Spacer(Modifier.width(8.dp))
        }
        Image(ChevronIcon, contentDescription = null, colorFilter = ColorFilter.tint(palette.muted.copy(alpha = palette.muted.alpha * alpha)), modifier = Modifier.size(16.dp))
    }
}

@Composable
private fun SwitchRow(label: String, checked: Boolean, palette: SorsoPalette, enabled: Boolean = true, onChange: (Boolean) -> Unit) {
    val alpha = if (enabled) 1f else 0.4f
    RowFrame(
        palette,
        Modifier.toggleable(value = checked, enabled = enabled, role = Role.Switch, onValueChange = onChange),
    ) {
        BasicText(
            label,
            Modifier.weight(1f),
            style = TextStyle(fontFamily = Bricolage, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = palette.page.copy(alpha = alpha)),
        )
        val knob by animateDpAsState(if (checked) 22.dp else 2.dp, label = "knob")
        Box(
            Modifier
                .size(48.dp, 28.dp)
                .clip(RoundedCornerShape(14.dp))
                // Off: a track of the text colour, so it reads as a switch on every palette (cream knob on cream looked like a pill).
                .background((if (checked) palette.accent else palette.page.copy(alpha = 0.18f)).let { it.copy(alpha = it.alpha * if (enabled) 1f else 0.4f) }),
        ) {
            Box(
                Modifier
                    .offset { androidx.compose.ui.unit.IntOffset(knob.roundToPx(), 2.dp.roundToPx()) }
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(if (checked) palette.accentContent else Color.White),
            )
        }
    }
}

@Composable
private fun ThemeSelector(selected: ThemeMode, palette: SorsoPalette, onSelect: (ThemeMode) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(palette.card)
            .border(1.dp, palette.line, RoundedCornerShape(22.dp))
            .padding(4.dp),
    ) {
        listOf(
            ThemeMode.Auto to R.string.theme_auto,
            ThemeMode.Light to R.string.theme_light,
            ThemeMode.Dark to R.string.theme_dark,
        ).forEach { (mode, label) ->
            val on = mode == selected
            Box(
                Modifier
                    .weight(1f)
                    .height(36.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(if (on) palette.accent else Color.Transparent)
                    .clickable(role = Role.RadioButton) { onSelect(mode) },
                contentAlignment = Alignment.Center,
            ) {
                BasicText(
                    stringResource(label),
                    style = TextStyle(
                        fontFamily = Bricolage,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = if (on) palette.accentContent else palette.page,
                        textAlign = TextAlign.Center,
                    ),
                )
            }
        }
    }
}

private val ChevronIcon = ImageVector.Builder("Chevron", 16.dp, 16.dp, 16f, 16f).apply {
    addPath(addPathNodes("M6 3l5 5-5 5"), stroke = SolidColor(Color.Black), strokeLineWidth = 1.8f, strokeLineCap = StrokeCap.Round)
}.build()

private val LockIcon = ImageVector.Builder("Lock", 16.dp, 16.dp, 16f, 16f).apply {
    addPath(addPathNodes("M5 7V5a3 3 0 0 1 6 0v2"), stroke = SolidColor(Color.Black), strokeLineWidth = 1.6f, strokeLineCap = StrokeCap.Round)
    addPath(addPathNodes("M3 7h10v7H3z"), stroke = SolidColor(Color.Black), strokeLineWidth = 1.6f)
}.build()
