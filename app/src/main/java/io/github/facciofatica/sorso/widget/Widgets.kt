package io.github.facciofatica.sorso.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.dp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.LocalSize
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.ContentScale
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxHeight
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.semantics.contentDescription
import androidx.glance.semantics.semantics
import io.github.facciofatica.sorso.MainActivity
import io.github.facciofatica.sorso.R
import io.github.facciofatica.sorso.ui.home.groupThousands
import io.github.facciofatica.sorso.widget.WidgetRenderer.PAD_DP
import io.github.facciofatica.sorso.widget.WidgetRenderer.PLUS_DP
import io.github.facciofatica.sorso.widget.WidgetRenderer.RADIUS_DP
import io.github.facciofatica.sorso.widget.WidgetRenderer.TILE_GAP_DP
import io.github.facciofatica.sorso.widget.WidgetRenderer.TILE_W_DP
import java.util.Locale

private fun Context.locale(): Locale = resources.configuration.locales[0]

/** Common shell: the drawn picture, rounded, opening the app; [taps] go on top. */
@Composable
private fun Picture(
    data: WidgetData,
    description: String,
    draw: (Context, WidgetData, Float, Float, Boolean, Locale) -> android.graphics.Bitmap,
    taps: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val size = LocalSize.current
    val dark = WidgetRenderer.isDark(context, data.theme)
    val bitmap = remember(data, size, dark) {
        draw(context, data, size.width.value, size.height.value, dark, context.locale())
    }
    Box(
        GlanceModifier
            .fillMaxSize()
            .appWidgetBackground()
            .cornerRadius(RADIUS_DP.dp)
            .clickable(actionStartActivity<MainActivity>()),
    ) {
        Image(
            provider = ImageProvider(bitmap),
            contentDescription = description,
            contentScale = ContentScale.FillBounds,
            modifier = GlanceModifier.fillMaxSize(),
        )
        taps()
    }
}

@Composable
private fun TapArea(ml: Int, modifier: GlanceModifier) {
    val context = LocalContext.current
    Box(
        modifier
            .clickable(actionRunCallback<AddWaterAction>(AddWaterAction.params(ml)))
            .semantics { contentDescription = context.getString(R.string.add_ml, ml) },
    ) {}
}

abstract class LiveWidget : GlanceAppWidget() {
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
    abstract fun Content(data: WidgetData)
}

/** Square: the water level, today's total and a + for the main size. */
class LevelWidget : LiveWidget() {
    @Composable
    override fun Content(data: WidgetData) {
        val context = LocalContext.current
        val text = context.getString(R.string.widget_of_goal, groupThousands(data.goal, context.locale()))
        Picture(data, "${groupThousands(data.total, context.locale())} $text", WidgetRenderer::level) {
            Box(GlanceModifier.fillMaxSize().padding(PAD_DP.dp), contentAlignment = Alignment.BottomEnd) {
                TapArea(data.formats[1], GlanceModifier.size(PLUS_DP.dp).cornerRadius((PLUS_DP / 2).dp))
            }
        }
    }
}

/** Wide: water, today's total and the three sizes. */
class BarWidget : LiveWidget() {
    @Composable
    override fun Content(data: WidgetData) {
        val context = LocalContext.current
        val locale = context.locale()
        Picture(data, "${groupThousands(data.total, locale)} / ${groupThousands(data.goal, locale)} ml", WidgetRenderer::bar) {
            Row(
                GlanceModifier.fillMaxSize().padding(top = 10.dp, bottom = 10.dp, end = (PAD_DP - 4f).dp),
                horizontalAlignment = Alignment.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                data.formats.forEachIndexed { i, ml ->
                    if (i > 0) Spacer(GlanceModifier.width(TILE_GAP_DP.dp))
                    TapArea(ml, GlanceModifier.width(TILE_W_DP.dp).fillMaxHeight().cornerRadius(18.dp))
                }
            }
        }
    }
}

/** Square: the streak tank, the run and the last seven days. */
class StreakWidget : LiveWidget() {
    @Composable
    override fun Content(data: WidgetData) {
        val context = LocalContext.current
        val text = context.resources.getQuantityString(R.plurals.widget_days_in_a_row, data.streak, data.streak)
        Picture(data, text, WidgetRenderer::streak) {}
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
