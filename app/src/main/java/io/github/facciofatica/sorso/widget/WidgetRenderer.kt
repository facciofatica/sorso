package io.github.facciofatica.sorso.widget

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffColorFilter
import android.graphics.RectF
import android.graphics.Typeface
import androidx.core.content.res.ResourcesCompat
import io.github.facciofatica.sorso.R
import io.github.facciofatica.sorso.ui.home.groupThousands
import java.util.Locale
import kotlin.math.PI
import kotlin.math.min
import kotlin.math.sin
import androidx.compose.ui.graphics.toArgb

/**
 * Home screen widgets can't use the app's font or draw waves. So each widget is drawn here, once per
 * colour role, as white shapes on transparent; the widget stacks these layers and tints each one with
 * its day/night colour. The launcher then switches light/dark by itself, without redrawing.
 * Geometry is in dp and must match the tap areas in Widgets.kt.
 */

object WidgetRenderer {

    const val RADIUS_DP = 24f
    const val PAD_DP = 14f
    const val ADD_W_DP = 64f
    const val ADD_H_DP = 44f
    const val TILE_W_DP = 58f
    const val TILE_GAP_DP = 6f

    /** Colour roles: light theme value, dark theme value. */
    enum class Role(val day: Int, val night: Int) {
        Paper(0xFFF1ECE2.toInt(), 0xFF06141B.toInt()),
        Wave(0xFF6F83F2.toInt(), 0xFF07655E.toInt()),
        Water(0xFF2340E8.toInt(), 0xFF0A857B.toInt()),
        Ink(0xFF111111.toInt(), 0xFFFFFFFF.toInt()),
        OnWater(0xFFF1ECE2.toInt(), 0xFFFFFFFF.toInt()),
        Muted(0xFF4A4740.toInt(), 0xB8FFFFFF.toInt()),
        MutedOnWater(0xD9F1ECE2.toInt(), 0xD9FFFFFF.toInt()),
        Dot(0xFF2340E8.toInt(), 0xFFE4FF5C.toInt()),
        DotOnWater(0xFFF1ECE2.toInt(), 0xFFE4FF5C.toInt()),
        Accent(0xFF2340E8.toInt(), 0xFFE4FF5C.toInt()),
        Faint(0x5A4A4740, 0x5AFFFFFF),
        Tile(0xFF111111.toInt(), 0xFF0B2029.toInt()),
        TileBorder(0x00000000, 0x24FFFFFF),
        TileText(0xFFF1ECE2.toInt(), 0xFFFFFFFF.toInt()),
        TileHi(0xFFF1ECE2.toInt(), 0xFFE4FF5C.toInt()),
        TileHiBorder(0xFF111111.toInt(), 0x00000000),
        TileHiText(0xFF111111.toInt(), 0xFF06141B.toInt()),
        StrataA(0xFFA9B5F4.toInt(), 0xFF0C9488.toInt()),
        StrataB(0xFFB9C3F7.toInt(), 0xFF0A857B.toInt()),
        Seam(0x99F1ECE2.toInt(), 0x9906141B.toInt()),
    }

    /** Light and dark colour of a role in a colour pair. Classic keeps the hand-tuned values above. */
    fun colorsOf(role: Role, theme: io.github.facciofatica.sorso.data.ColorTheme): Pair<Int, Int> {
        if (theme == io.github.facciofatica.sorso.data.ColorTheme.Classic) return role.day to role.night
        val l = io.github.facciofatica.sorso.ui.theme.paletteFor(theme, dark = false)
        val d = io.github.facciofatica.sorso.ui.theme.paletteFor(theme, dark = true)
        fun c(x: androidx.compose.ui.graphics.Color) = x.toArgb()
        return when (role) {
            Role.Paper -> c(l.background) to c(d.background)
            Role.Wave -> c(l.waveBack) to c(d.waveBack)
            Role.Water -> c(l.water) to c(d.water)
            Role.Dot, Role.Accent -> c(l.accent) to c(d.accent)
            Role.DotOnWater -> role.day to (if (d.contentTwoTone) c(d.background) else c(d.accent))
            Role.Tile -> c(l.tile) to c(androidx.compose.ui.graphics.lerp(d.background, androidx.compose.ui.graphics.Color.White, 0.04f))
            // Ink at night has light water: what sits on it turns dark.
            Role.OnWater -> role.day to (if (d.contentTwoTone) c(d.background) else role.night)
            Role.MutedOnWater -> role.day to (if (d.contentTwoTone) (c(d.background) and 0x00FFFFFF or 0xD9000000.toInt()) else role.night)
            Role.TileHi -> role.day to c(d.accent)
            Role.TileHiText -> role.day to c(d.background)
            Role.StrataA -> c(l.strataA) to c(d.strataA)
            Role.StrataB -> c(l.strataB) to c(d.strataB)
            Role.Seam -> (c(l.background) and 0x00FFFFFF or 0x99000000.toInt()) to (c(d.background) and 0x00FFFFFF or 0x99000000.toInt())
            else -> role.day to role.night
        }
    }

    /** One white mask per role, in drawing order (bottom first). */
    class Layers(val order: List<Role>, val masks: Map<Role, Bitmap>)

    private class Pen(context: Context, val d: Float) {
        private val base: Typeface? = runCatching { ResourcesCompat.getFont(context, R.font.bricolage_grotesque) }.getOrNull()

        fun text(sizeDp: Float, weight: Int, opsz: Int = 24, tight: Float = 0f, tabular: Boolean = false) =
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                typeface = base
                textSize = sizeDp * d
                color = Color.WHITE
                fontVariationSettings = "'wght' $weight, 'opsz' $opsz"
                letterSpacing = tight
                if (tabular) fontFeatureSettings = "tnum"
            }

        fun fill() = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; style = Paint.Style.FILL }

        fun stroke(widthDp: Float) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            style = Paint.Style.STROKE
            strokeWidth = widthDp * d
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
    }

    /** Draws only what belongs to [target]; also records the order in which roles appear. */
    private class Ink(val canvas: Canvas, val target: Role?, val seen: MutableList<Role>) {
        fun on(role: Role): Boolean {
            if (role !in seen) seen += role
            return role == target
        }
    }

    private fun render(
        widthDp: Float,
        heightDp: Float,
        density: Float,
        draw: Ink.(w: Float, h: Float, d: Float) -> Unit,
    ): Layers {
        // Several layers per widget: keep each one modest for the launcher's memory limit.
        val scale = min(min(density, 3f), 1000f / maxOf(widthDp, heightDp))
        val wPx = (widthDp * scale).toInt().coerceAtLeast(1)
        val hPx = (heightDp * scale).toInt().coerceAtLeast(1)
        val order = mutableListOf<Role>()
        val probe = Bitmap.createBitmap(1, 1, Bitmap.Config.ALPHA_8)
        Ink(Canvas(probe), null, order).draw(wPx.toFloat(), hPx.toFloat(), scale)
        val masks = order.associateWith { role ->
            // Alpha-only masks: a quarter of the memory, tinted by the launcher.
            Bitmap.createBitmap(wPx, hPx, Bitmap.Config.ALPHA_8).also { bmp ->
                val canvas = Canvas(bmp)
                canvas.clipPath(Path().apply {
                    addRoundRect(RectF(0f, 0f, wPx.toFloat(), hPx.toFloat()), RADIUS_DP * scale, RADIUS_DP * scale, Path.Direction.CW)
                })
                Ink(canvas, role, mutableListOf()).draw(wPx.toFloat(), hPx.toFloat(), scale)
            }
        }
        return Layers(order, masks)
    }

    private fun wavePath(w: Float, h: Float, surface: Float, amp: Float, wavelength: Float, phase: Float) = Path().apply {
        moveTo(0f, h)
        var x = 0f
        while (x <= w + 4f) {
            lineTo(x, surface + amp * sin(((x / wavelength) + phase) * 2f * PI.toFloat()))
            x += 3f
        }
        lineTo(w, h)
        close()
    }

    private fun Ink.path(path: Path, role: Role, paint: Paint) {
        if (on(role)) canvas.drawPath(path, paint)
    }

    private fun Ink.text(text: String, x: Float, baseline: Float, paint: Paint, role: Role) {
        if (on(role)) canvas.drawText(text, x, baseline, paint)
    }

    /** [above] over paper, [below] where the water is, like the app's big number. */
    private fun Ink.twoTone(text: String, x: Float, baseline: Float, paint: Paint, above: Role, below: Role, water: Path) {
        if (on(above)) {
            canvas.save()
            canvas.clipOutPath(water)
            canvas.drawText(text, x, baseline, paint)
            canvas.restore()
        }
        if (on(below)) {
            canvas.save()
            canvas.clipPath(water)
            canvas.drawText(text, x, baseline, paint)
            canvas.restore()
        }
    }

    private fun Ink.wordmark(pen: Pen, x: Float, baseline: Float, sizeDp: Float, water: Path?) {
        val p = pen.text(sizeDp, 800, tight = -0.03f)
        val dotX = x + p.measureText("sorso")
        if (water == null) {
            text("sorso", x, baseline, p, Role.Ink)
            text(".", dotX, baseline, p, Role.Dot)
        } else {
            twoTone("sorso", x, baseline, p, Role.Ink, Role.OnWater, water)
            twoTone(".", dotX, baseline, p, Role.Dot, Role.DotOnWater, water)
        }
    }

    private fun Ink.waters(pen: Pen, w: Float, h: Float, surface: Float, amp: Float): Path {
        val d = pen.d
        val back = wavePath(w, h, surface - 5f * d, amp, 110f * d, 0.35f)
        val front = wavePath(w, h, surface, amp, 110f * d, 0f)
        path(back, Role.Wave, pen.fill())
        path(front, Role.Water, pen.fill())
        return Path(back).apply { op(front, Path.Op.UNION) }
    }

    /** Square: the water level, today's total and a + for the main size. */
    fun level(context: Context, data: WidgetData, widthDp: Float, heightDp: Float, locale: Locale): Layers =
        render(widthDp, heightDp, context.resources.displayMetrics.density) { w, h, d ->
            val pen = Pen(context, d)
            val pad = PAD_DP * d
            // Full water stops under the wordmark: back wave and crest included, it never touches the logo.
            val top = 50f * d
            val surface = if (data.fraction <= 0f) h + 14f * d else h - data.fraction * (h - top)
            val water = waters(pen, w, h, surface, 3.5f * d)

            wordmark(pen, pad, pad + 13f * d, 15f, water)

            val numberSize = min(40f, (widthDp - PAD_DP * 2 - ADD_W_DP - 8f) / 2.9f).coerceAtLeast(22f)
            val number = pen.text(numberSize, 800, opsz = 96, tight = -0.035f, tabular = true)
            val sub = pen.text(12f, 600)
            val subBaseline = h - pad - 2f * d
            twoTone(groupThousands(data.total, locale), pad, subBaseline - 16f * d, number, Role.Ink, Role.OnWater, water)
            val goal = context.getString(R.string.widget_of_goal, groupThousands(data.goal, locale))
            twoTone(goal, pad, subBaseline, sub, Role.Muted, Role.MutedOnWater, water)

            // "+250" on a tile like the app's highlighted one: you see what a tap adds,
            // and it reads on paper and on water alike.
            val rect = RectF(w - pad - ADD_W_DP * d, h - pad - ADD_H_DP * d, w - pad, h - pad)
            val r = 16f * d
            if (on(Role.TileHi)) canvas.drawRoundRect(rect, r, r, pen.fill())
            if (on(Role.TileHiBorder)) {
                canvas.drawRoundRect(RectF(rect).apply { inset(0.75f * d, 0.75f * d) }, r, r, pen.stroke(1.5f))
            }
            val label = pen.text(16f, 800, opsz = 72, tight = -0.03f)
            val unit = pen.text(9.5f, 600)
            val text = "+${data.formats[1]}"
            text(text, rect.centerX() - label.measureText(text) / 2, rect.centerY() + 2f * d, label, Role.TileHiText)
            val under = unitLabel(context, data.drinks[1])
            text(under, rect.centerX() - unit.measureText(under) / 2, rect.centerY() + 14f * d, unit, Role.TileHiText)
        }

    /** Wide: water, today's total and the three sizes as tiles. */
    fun bar(context: Context, data: WidgetData, widthDp: Float, heightDp: Float, locale: Locale): Layers =
        render(widthDp, heightDp, context.resources.displayMetrics.density) { w, h, d ->
            val pen = Pen(context, d)
            val pad = PAD_DP * d
            // Full water stops just under the wordmark, so the logo is never cut by a wave.
            val top = 36f * d
            val surface = if (data.fraction <= 0f) h + 14f * d else h - data.fraction * (h - top)
            val water = waters(pen, w, h, surface, 3f * d)

            val tiles = data.formats.size
            val tileW = TILE_W_DP * d
            val gap = TILE_GAP_DP * d
            val tilesLeft = w - (PAD_DP - 4f) * d - tiles * tileW - (tiles - 1) * gap

            wordmark(pen, pad + 2f * d, 25f * d, 14f, water)
            val number = pen.text(min(28f, (heightDp - 46f).coerceAtLeast(18f)), 800, opsz = 96, tight = -0.03f, tabular = true)
            val baseline = h - pad - 1f * d
            val total = groupThousands(data.total, locale)
            twoTone(total, pad + 2f * d, baseline, number, Role.Ink, Role.OnWater, water)
            val goalPaint = pen.text(12f, 600)
            val goal = " / " + groupThousands(data.goal, locale)
            val goalX = pad + 2f * d + number.measureText(total)
            if (goalX + goalPaint.measureText(goal) < tilesLeft - 6f * d) {
                twoTone(goal, goalX, baseline, goalPaint, Role.Muted, Role.MutedOnWater, water)
            }

            data.formats.forEachIndexed { i, ml ->
                val left = tilesLeft + i * (tileW + gap)
                val rect = RectF(left, 10f * d, left + tileW, h - 10f * d)
                val hi = i == 1
                val r = 18f * d
                if (on(if (hi) Role.TileHi else Role.Tile)) canvas.drawRoundRect(rect, r, r, pen.fill())
                if (on(if (hi) Role.TileHiBorder else Role.TileBorder)) {
                    canvas.drawRoundRect(RectF(rect).apply { inset(0.75f * d, 0.75f * d) }, r, r, pen.stroke(1.5f))
                }
                val fg = if (hi) Role.TileHiText else Role.TileText
                val label = pen.text(17f, 800, opsz = 72, tight = -0.03f)
                val unit = pen.text(10f, 600)
                val text = "+$ml"
                text(text, rect.centerX() - label.measureText(text) / 2, rect.centerY() + 2f * d, label, fg)
                val under = unitLabel(context, data.drinks[i])
                text(under, rect.centerX() - unit.measureText(under) / 2, rect.centerY() + 15f * d, unit, fg)
            }
        }

    /** Square: a small tank of strata, the run in big numbers and the last seven days. */
    fun streak(context: Context, data: WidgetData, widthDp: Float, heightDp: Float): Layers =
        render(widthDp, heightDp, context.resources.displayMetrics.density) { w, h, d ->
            val pen = Pen(context, d)
            val pad = PAD_DP * d
            val tankW = min(44f * d, w * 0.28f)
            val tank = RectF(pad, pad, pad + tankW, h - pad)
            val r = 14f * d
            canvas.save()
            canvas.clipPath(Path().apply { addRoundRect(tank, r, r, Path.Direction.CW) })
            val scale = maxOf(30, data.streak + 3)
            val layer = tank.height() / scale
            for (i in 0 until data.streak) {
                val bottom = tank.bottom - i * layer
                val role = when {
                    i == data.streak - 1 -> Role.Accent
                    i % 2 == 1 -> Role.StrataB
                    else -> Role.StrataA
                }
                if (on(role)) canvas.drawRect(tank.left, bottom - layer, tank.right, bottom, pen.fill())
            }
            for (i in 1 until data.streak) {
                val y = tank.bottom - i * layer
                if (on(Role.Seam)) canvas.drawRect(tank.left, y, tank.right, y + 0.75f * d, pen.fill())
            }
            canvas.restore()
            if (on(Role.Ink)) canvas.drawRoundRect(RectF(tank).apply { inset(0.75f * d, 0.75f * d) }, r, r, pen.stroke(1.5f))

            val x = tank.right + 14f * d
            wordmark(pen, x, pad + 13f * d, 15f, null)
            val big = pen.text(min(52f, heightDp * 0.34f), 800, opsz = 96, tight = -0.04f)
            val bigBaseline = h * 0.62f
            text(data.streak.toString(), x - 2f * d, bigBaseline, big, Role.Accent)
            val caption = context.resources.getQuantityString(R.plurals.days_in_a_row, data.streak)
            text(caption, x, bigBaseline + 16f * d, pen.text(12f, 600), Role.Muted)

            val dots = data.week.size
            val avail = w - pad - x
            val dot = min(10f * d, (avail - (dots - 1) * 5f * d) / dots)
            val step = (avail - dot) / (dots - 1).coerceAtLeast(1)
            val cy = h - pad - dot / 2
            data.week.forEachIndexed { i, reached ->
                val cx = x + dot / 2 + i * step
                if (reached) {
                    if (on(Role.Accent)) canvas.drawCircle(cx, cy, dot / 2, pen.fill())
                } else {
                    if (on(Role.Faint)) canvas.drawCircle(cx, cy, dot / 2 - 0.75f * d, pen.stroke(1.5f))
                }
            }
        }

    /**
     * Wide, two rows (Sostenitore): the last seven days as columns against each day's goal.
     * Without Sostenitore it says where to unlock it.
     */
    fun week(context: Context, data: WidgetData, widthDp: Float, heightDp: Float, locale: Locale): Layers =
        render(widthDp, heightDp, context.resources.displayMetrics.density) { w, h, d ->
            val pen = Pen(context, d)
            val pad = PAD_DP * d
            wordmark(pen, pad, pad + 13f * d, 15f, null)
            if (!data.supporter) {
                val lines = context.getString(R.string.widget_week_locked).split("\n")
                val paint = pen.text(14f, 600)
                lines.forEachIndexed { i, line ->
                    text(line, pad, h - pad - (lines.size - 1 - i) * 19f * d, paint, if (i == 0) Role.Ink else Role.Muted)
                }
                return@render
            }
            val counted = data.weekTotals.dropLast(1).filter { it > 0 }
            if (counted.isNotEmpty()) {
                val avg = context.getString(R.string.widget_week_average, groupThousands(counted.sum() / counted.size, locale))
                val p = pen.text(12f, 600)
                text(avg, w - pad - p.measureText(avg), pad + 12f * d, p, Role.Muted)
            }
            val top = pad + 30f * d
            val labelH = 16f * d
            val bottom = h - pad - labelH
            val cols = data.weekTotals.size
            val gap = 8f * d
            val colW = (w - 2 * pad - (cols - 1) * gap) / cols
            val r = min(colW / 2, 10f * d)
            val scale = maxOf(data.weekTotals.maxOrNull() ?: 0, data.weekGoals.maxOrNull() ?: 1).coerceAtLeast(1)
            val today = java.time.LocalDate.ofEpochDay(data.today)
            val dayLetter = java.time.format.DateTimeFormatter.ofPattern("EEEEE", locale)
            for (i in 0 until cols) {
                val left = pad + i * (colW + gap)
                val track = RectF(left, top, left + colW, bottom)
                if (on(Role.Faint)) canvas.drawRoundRect(RectF(track).apply { inset(0.75f * d, 0.75f * d) }, r, r, pen.stroke(1.5f))
                val total = data.weekTotals[i]
                if (total > 0) {
                    val hBar = (track.height() * total / scale).coerceAtLeast(2 * r)
                    val role = if (total >= data.weekGoals[i]) Role.Accent else Role.Wave
                    if (on(role)) canvas.drawRoundRect(RectF(left, bottom - hBar, left + colW, bottom), r, r, pen.fill())
                }
                val goalY = bottom - track.height() * data.weekGoals[i] / scale
                if (on(Role.Ink)) canvas.drawRect(left - 2f * d, goalY - 0.75f * d, left + colW + 2f * d, goalY + 0.75f * d, pen.fill())
                val letter = today.minusDays((cols - 1 - i).toLong()).format(dayLetter).uppercase(locale)
                val lp = pen.text(11f, if (i == cols - 1) 800 else 500)
                text(letter, left + (colW - lp.measureText(letter)) / 2, h - pad, lp, if (i == cols - 1) Role.Ink else Role.Muted)
            }
        }

    /** Under the amount on a tile: "ml" for water, otherwise the drink ("caffè"). */
    private fun unitLabel(context: Context, drink: io.github.facciofatica.sorso.data.Drink): String = when (drink) {
        io.github.facciofatica.sorso.data.Drink.Water -> "ml"
        io.github.facciofatica.sorso.data.Drink.Tea -> context.getString(R.string.drink_tea)
        io.github.facciofatica.sorso.data.Drink.Coffee -> context.getString(R.string.drink_coffee)
        io.github.facciofatica.sorso.data.Drink.Milk -> context.getString(R.string.drink_milk)
        io.github.facciofatica.sorso.data.Drink.Juice -> context.getString(R.string.drink_juice)
        io.github.facciofatica.sorso.data.Drink.Sparkling -> context.getString(R.string.drink_sparkling)
        io.github.facciofatica.sorso.data.Drink.Herbal -> context.getString(R.string.drink_herbal)
        io.github.facciofatica.sorso.data.Drink.Sport -> context.getString(R.string.drink_sport)
        io.github.facciofatica.sorso.data.Drink.Soda -> context.getString(R.string.drink_soda)
        io.github.facciofatica.sorso.data.Drink.Beer -> context.getString(R.string.drink_beer)
        io.github.facciofatica.sorso.data.Drink.Wine -> context.getString(R.string.drink_wine)
        io.github.facciofatica.sorso.data.Drink.Spritz -> context.getString(R.string.drink_spritz)
        io.github.facciofatica.sorso.data.Drink.Prosecco -> context.getString(R.string.drink_prosecco)
        io.github.facciofatica.sorso.data.Drink.Cocktail -> context.getString(R.string.drink_cocktail)
        io.github.facciofatica.sorso.data.Drink.Spirits -> context.getString(R.string.drink_spirits)
        else -> (drink.customName ?: context.getString(R.string.drink_custom)).lowercase()
    }.lowercase()

    /** Flattens the layers with one theme's colours: for previews and tests. */
    fun flatten(layers: Layers, dark: Boolean, theme: io.github.facciofatica.sorso.data.ColorTheme = io.github.facciofatica.sorso.data.ColorTheme.Classic): Bitmap {
        val any = layers.masks.values.first()
        val out = Bitmap.createBitmap(any.width, any.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        val scale = any.width / 170f
        fun colorOf(role: Role) = colorsOf(role, theme).let { if (dark) it.second else it.first }
        val paper = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = colorOf(Role.Paper) }
        canvas.drawRoundRect(RectF(0f, 0f, any.width.toFloat(), any.height.toFloat()), RADIUS_DP * scale, RADIUS_DP * scale, paper)
        layers.order.forEach { role ->
            val paint = Paint().apply {
                colorFilter = PorterDuffColorFilter(colorOf(role), PorterDuff.Mode.SRC_IN)
            }
            canvas.drawBitmap(layers.masks.getValue(role), 0f, 0f, paint)
        }
        return out
    }
}
