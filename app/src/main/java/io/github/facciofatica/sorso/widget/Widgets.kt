package io.github.facciofatica.sorso.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.LocalContext
import androidx.glance.LocalSize
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.action.actionStartActivity
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.semantics.contentDescription
import androidx.glance.semantics.semantics
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import io.github.facciofatica.sorso.MainActivity
import io.github.facciofatica.sorso.R
import io.github.facciofatica.sorso.ui.home.groupThousands
import java.util.Locale

private fun locale(context: Context): Locale = context.resources.configuration.locales[0]

@Composable
private fun Wordmark(size: Int = 14) {
    Row {
        Text("sorso", style = TextStyle(color = WidgetColors.ink, fontSize = size.sp, fontWeight = FontWeight.Bold))
        Text(".", style = TextStyle(color = WidgetColors.dot, fontSize = size.sp, fontWeight = FontWeight.Bold))
    }
}

@Composable
private fun AddButton(
    ml: Int,
    label: String,
    highlighted: Boolean,
    modifier: GlanceModifier,
    background: androidx.glance.unit.ColorProvider = if (highlighted) WidgetColors.accent else WidgetColors.paper,
    content: androidx.glance.unit.ColorProvider = if (highlighted) WidgetColors.onAccent else WidgetColors.ink,
) {
    val context = LocalContext.current
    Box(
        modifier
            .cornerRadius(18.dp)
            .background(background)
            .clickable(actionRunCallback<AddWaterAction>(AddWaterAction.params(ml)))
            .semantics { contentDescription = context.getString(R.string.add_ml, ml) },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            label,
            style = TextStyle(
                color = content,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
            ),
        )
    }
}

/** Square: the glass fills up, one tap adds the main format. */
class LevelWidget : GlanceAppWidget() {
    override val sizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val initial = WidgetData.load(context)
        val live = WidgetData.flow(context)
        provideContent {
            val data by live.collectAsState(initial)
            Content(data)
        }
    }

    @Composable
    private fun Content(data: WidgetData) {
        val context = LocalContext.current
        val size = LocalSize.current
        val main = data.formats[1]
        Box(
            GlanceModifier
                .fillMaxSize()
                .appWidgetBackground()
                .cornerRadius(28.dp)
                .background(WidgetColors.paper)
                .clickable(actionStartActivity<MainActivity>()),
            contentAlignment = Alignment.BottomStart,
        ) {
            Spacer(GlanceModifier.fillMaxWidth().height(size.height * data.fraction).background(WidgetColors.water))
            Column(GlanceModifier.fillMaxSize().padding(16.dp)) {
                Wordmark()
                Spacer(GlanceModifier.defaultWeight())
                Row(GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
                    val onWater = data.fraction > 0.35f
                    Column(GlanceModifier.defaultWeight()) {
                        Text(
                            groupThousands(data.total, locale(context)),
                            style = TextStyle(
                                color = if (onWater) WidgetColors.onWater else WidgetColors.ink,
                                fontSize = 30.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                        )
                        Text(
                            context.getString(R.string.widget_of_goal, groupThousands(data.goal, locale(context))),
                            style = TextStyle(
                                color = if (onWater) WidgetColors.onWater else WidgetColors.muted,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                            ),
                        )
                    }
                    AddButton(
                        main, "+", highlighted = true, modifier = GlanceModifier.size(40.dp),
                        background = WidgetColors.plus, content = WidgetColors.onPlus,
                    )
                }
            }
        }
    }
}

/** Wide bar: total and the three formats. */
class BarWidget : GlanceAppWidget() {
    override val sizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val initial = WidgetData.load(context)
        val live = WidgetData.flow(context)
        provideContent {
            val data by live.collectAsState(initial)
            Content(data)
        }
    }

    @Composable
    private fun Content(data: WidgetData) {
        val context = LocalContext.current
        val locale = locale(context)
        Row(
            GlanceModifier
                .fillMaxSize()
                .appWidgetBackground()
                .cornerRadius(28.dp)
                .background(WidgetColors.paper)
                .padding(start = 18.dp, end = 12.dp)
                .clickable(actionStartActivity<MainActivity>()),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(GlanceModifier.defaultWeight(), verticalAlignment = Alignment.Bottom) {
                Text(
                    groupThousands(data.total, locale),
                    style = TextStyle(color = WidgetColors.ink, fontSize = 16.sp, fontWeight = FontWeight.Bold),
                )
                Text(
                    " / " + groupThousands(data.goal, locale),
                    style = TextStyle(color = WidgetColors.muted, fontSize = 12.sp, fontWeight = FontWeight.Medium),
                )
            }
            data.formats.forEachIndexed { i, ml ->
                if (i > 0) Spacer(GlanceModifier.width(6.dp))
                AddButton(ml, "+$ml", highlighted = i == 1, modifier = GlanceModifier.height(52.dp).width(64.dp))
            }
        }
    }
}

/** Streak in numbers and the last seven days. */
class StreakWidget : GlanceAppWidget() {
    override val sizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val initial = WidgetData.load(context)
        val live = WidgetData.flow(context)
        provideContent {
            val data by live.collectAsState(initial)
            Content(data)
        }
    }

    @Composable
    private fun Content(data: WidgetData) {
        val context = LocalContext.current
        Column(
            GlanceModifier
                .fillMaxSize()
                .appWidgetBackground()
                .cornerRadius(28.dp)
                .background(WidgetColors.paper)
                .padding(16.dp)
                .clickable(actionStartActivity<MainActivity>()),
        ) {
            Text(
                context.resources.getQuantityString(R.plurals.widget_days_in_a_row, data.streak, data.streak),
                style = TextStyle(color = WidgetColors.muted, fontSize = 13.sp),
            )
            Spacer(GlanceModifier.defaultWeight())
            Text(
                data.streak.toString(),
                style = TextStyle(color = WidgetColors.accent, fontSize = 44.sp, fontWeight = FontWeight.Bold),
            )
            Spacer(GlanceModifier.defaultWeight())
            Row(GlanceModifier.fillMaxWidth()) {
                data.week.forEachIndexed { i, reached ->
                    if (i > 0) Spacer(GlanceModifier.width(4.dp))
                    Spacer(
                        GlanceModifier
                            .defaultWeight()
                            .height(8.dp)
                            .cornerRadius(4.dp)
                            .background(if (reached) WidgetColors.accent else WidgetColors.line),
                    )
                }
            }
        }
    }
}

class LevelWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = LevelWidget()
}

class BarWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = BarWidget()
}

class StreakWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = StreakWidget()
}

