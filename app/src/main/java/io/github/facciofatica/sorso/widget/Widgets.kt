package io.github.facciofatica.sorso.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import androidx.glance.ColorFilter
import androidx.glance.GlanceId
import androidx.glance.background
import androidx.glance.unit.ColorProvider
import io.github.facciofatica.sorso.data.ThemeMode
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
import io.github.facciofatica.sorso.widget.WidgetRenderer.ADD_H_DP
import io.github.facciofatica.sorso.widget.WidgetRenderer.ADD_W_DP
import io.github.facciofatica.sorso.widget.WidgetRenderer.RADIUS_DP
import io.github.facciofatica.sorso.widget.WidgetRenderer.TILE_GAP_DP
import io.github.facciofatica.sorso.widget.WidgetRenderer.TILE_W_DP
import java.util.Locale

private fun Context.locale(): Locale = resources.configuration.locales[0]

/** Day/night colour of a role, or a fixed one when the app forces a theme. */
private fun provider(day: Int, night: Int, theme: ThemeMode): ColorProvider = when (theme) {
    ThemeMode.Auto -> androidx.glance.color.ColorProvider(day = Color(day), night = Color(night))
    ThemeMode.Light -> ColorProvider(Color(day))
    ThemeMode.Dark -> ColorProvider(Color(night))
}

private const val MAX_CHILDREN = 8

/** Common shell: the drawn layers, rounded, opening the app; [taps] go on top. */
@Composable
private fun Picture(
    data: WidgetData,
    description: String,
    draw: (Context, WidgetData, Float, Float) -> WidgetRenderer.Layers,
    taps: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val size = LocalSize.current
    val layers = remember(data, size) { draw(context, data, size.width.value, size.height.value) }
    val paper = WidgetRenderer.Role.Paper
    Box(
        GlanceModifier
            .fillMaxSize()
            .appWidgetBackground()
            .cornerRadius(RADIUS_DP.dp)
            .background(WidgetRenderer.colorsOf(paper, data.colors).let { (day, night) -> provider(day, night, data.theme) })
            .clickable(actionStartActivity<MainActivity>())
            .semantics { contentDescription = description },
    ) {
        // Glance keeps at most 10 children per container and silently drops the rest,
        // so the layers go in nested groups, leaving room for the tap areas on top.
        layers.order.chunked(MAX_CHILDREN).forEach { group ->
            Box(GlanceModifier.fillMaxSize()) {
                group.forEach { role ->
                    Image(
                        provider = ImageProvider(layers.masks.getValue(role)),
                        contentDescription = null,
                        contentScale = ContentScale.FillBounds,
                        colorFilter = ColorFilter.tint(WidgetRenderer.colorsOf(role, data.colors).let { (day, night) -> provider(day, night, data.theme) }),
                        modifier = GlanceModifier.fillMaxSize(),
                    )
                }
            }
        }
        taps()
    }
}

@Composable
private fun TapArea(ml: Int, drink: io.github.facciofatica.sorso.data.Drink, modifier: GlanceModifier) {
    val context = LocalContext.current
    Box(
        modifier
            .clickable(actionRunCallback<AddWaterAction>(AddWaterAction.params(ml, drink)))
            .semantics {
                contentDescription = if (drink == io.github.facciofatica.sorso.data.Drink.Water) {
                    context.getString(R.string.add_ml, ml)
                } else {
                    context.getString(R.string.add_ml_drink, ml, unitName(context, drink))
                }
            },
    ) {}
}

private fun unitName(context: Context, drink: io.github.facciofatica.sorso.data.Drink) = (drink.customName ?: context.getString(
    when (drink) {
        io.github.facciofatica.sorso.data.Drink.Tea -> R.string.drink_tea
        io.github.facciofatica.sorso.data.Drink.Coffee -> R.string.drink_coffee
        io.github.facciofatica.sorso.data.Drink.Milk -> R.string.drink_milk
        io.github.facciofatica.sorso.data.Drink.Juice -> R.string.drink_juice
        io.github.facciofatica.sorso.data.Drink.Sparkling -> R.string.drink_sparkling
        io.github.facciofatica.sorso.data.Drink.Herbal -> R.string.drink_herbal
        io.github.facciofatica.sorso.data.Drink.Sport -> R.string.drink_sport
        io.github.facciofatica.sorso.data.Drink.Soda -> R.string.drink_soda
        io.github.facciofatica.sorso.data.Drink.Beer -> R.string.drink_beer
        io.github.facciofatica.sorso.data.Drink.Wine -> R.string.drink_wine
        io.github.facciofatica.sorso.data.Drink.Spritz -> R.string.drink_spritz
        io.github.facciofatica.sorso.data.Drink.Prosecco -> R.string.drink_prosecco
        io.github.facciofatica.sorso.data.Drink.Cocktail -> R.string.drink_cocktail
        io.github.facciofatica.sorso.data.Drink.Spirits -> R.string.drink_spirits
        io.github.facciofatica.sorso.data.Drink.Water -> R.string.drink_water
        else -> R.string.drink_custom
    },
)).lowercase()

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
        Picture(data, "${groupThousands(data.total, context.locale())} $text", { c, d, w, h -> WidgetRenderer.level(c, d, w, h, c.locale()) }) {
            Box(GlanceModifier.fillMaxSize().padding(PAD_DP.dp), contentAlignment = Alignment.BottomEnd) {
                TapArea(data.formats[1], data.drinks[1], GlanceModifier.size(ADD_W_DP.dp, ADD_H_DP.dp).cornerRadius(16.dp))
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
        Picture(data, "${groupThousands(data.total, locale)} / ${groupThousands(data.goal, locale)} ml", { c, d, w, h -> WidgetRenderer.bar(c, d, w, h, c.locale()) }) {
            Row(
                GlanceModifier.fillMaxSize().padding(top = 10.dp, bottom = 10.dp, end = (PAD_DP - 4f).dp),
                horizontalAlignment = Alignment.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                data.formats.forEachIndexed { i, ml ->
                    if (i > 0) Spacer(GlanceModifier.width(TILE_GAP_DP.dp))
                    TapArea(ml, data.drinks[i], GlanceModifier.width(TILE_W_DP.dp).fillMaxHeight().cornerRadius(18.dp))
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

/** Wide, two rows (Sostenitore): the week in columns. */
class WeekWidget : LiveWidget() {
    @Composable
    override fun Content(data: WidgetData) {
        val context = LocalContext.current
        Picture(data, context.getString(R.string.widget_week_name), { c, d, w, h -> WidgetRenderer.week(c, d, w, h, c.locale()) }) {}
    }
}

class WeekWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = WeekWidget()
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
