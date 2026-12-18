package io.github.facciofatica.sorso.widget

import android.content.Context
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import androidx.core.content.res.ResourcesCompat
import io.github.facciofatica.sorso.R
import io.github.facciofatica.sorso.data.ThemeMode
import io.github.facciofatica.sorso.ui.home.groupThousands
import java.util.Locale
import kotlin.math.PI
import kotlin.math.min
import kotlin.math.sin

/**
 * Home screen widgets can't use the app's font or draw waves, so each widget is drawn here as one
 * picture, with exactly the app's look, and Glance only lays transparent tap areas on top of it.
 * Geometry is in dp and must match the tap areas in Widgets.kt.
 */
object WidgetRenderer {

    /** Corner radius of all widgets, close to the launcher's own. */
    const val RADIUS_DP = 24f
    const val PAD_DP = 14f
    const val PLUS_DP = 44f
    const val TILE_W_DP = 58f
    const val TILE_GAP_DP = 6f

    data class Colors(
        val paper: Int,
        val water: Int,
        val wave: Int,
        val ink: Int,
        val onWater: Int,
        val muted: Int,
        val mutedOnWater: Int,
        val accent: Int,
        val dot: Int,
        val line: Int,
        val tile: Int,
        val tileText: Int,
        val tileBorder: Int,
        val tileHi: Int,
        val tileHiText: Int,
        val tileHiBorder: Int,
        val strataA: Int,
        val strataB: Int,
        val streakTop: Int,
    )

    private val Light = Colors(
        paper = 0xFFF1ECE2.toInt(), water = 0xFF2340E8.toInt(), wave = 0xFF6F83F2.toInt(),
        ink = 0xFF111111.toInt(), onWater = 0xFFF1ECE2.toInt(),
        muted = 0xFF4A4740.toInt(), mutedOnWater = 0xD9F1ECE2.toInt(),
        accent = 0xFF2340E8.toInt(), dot = 0xFF2340E8.toInt(), line = 0x24111111,
        tile = 0xFF111111.toInt(), tileText = 0xFFF1ECE2.toInt(), tileBorder = 0,
        tileHi = 0xFFF1ECE2.toInt(), tileHiText = 0xFF111111.toInt(), tileHiBorder = 0xFF111111.toInt(),
        strataA = 0xFFA9B5F4.toInt(), strataB = 0xFFB9C3F7.toInt(), streakTop = 0xFF2340E8.toInt(),
    )

    private val Dark = Colors(
        paper = 0xFF06141B.toInt(), water = 0xFF0A857B.toInt(), wave = 0xFF07655E.toInt(),
        ink = 0xFFFFFFFF.toInt(), onWater = 0xFFFFFFFF.toInt(),
        muted = 0xB8FFFFFF.toInt(), mutedOnWater = 0xD9FFFFFF.toInt(),
        accent = 0xFFE4FF5C.toInt(), dot = 0xFFE4FF5C.toInt(), line = 0x24FFFFFF,
        tile = 0xFF0B2029.toInt(), tileText = 0xFFFFFFFF.toInt(), tileBorder = 0x24FFFFFF,
        tileHi = 0xFFE4FF5C.toInt(), tileHiText = 0xFF06141B.toInt(), tileHiBorder = 0,
        strataA = 0xFF0C9488.toInt(), strataB = 0xFF0A857B.toInt(), streakTop = 0xFFE4FF5C.toInt(),
    )

    fun isDark(context: Context, mode: ThemeMode): Boolean = when (mode) {
        ThemeMode.Light -> false
        ThemeMode.Dark -> true
        ThemeMode.Auto ->
            context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES
    }

    fun colors(dark: Boolean) = if (dark) Dark else Light

    private class Pen(context: Context, private val density: Float) {
        private val base: Typeface? = runCatching { ResourcesCompat.getFont(context, R.font.bricolage_grotesque) }.getOrNull()

        fun text(sizeDp: Float, weight: Int, color: Int, opsz: Int = 24, tight: Float = 0f) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = base
            textSize = sizeDp * density
            this.color = color
            fontVariationSettings = "'wght' $weight, 'opsz' $opsz"
            letterSpacing = tight
            isSubpixelText = true
        }

        fun fill(color: Int) = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color; style = Paint.Style.FILL }

        fun stroke(color: Int, widthDp: Float) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            style = Paint.Style.STROKE
            strokeWidth = widthDp * density
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
    }

    private fun frame(widthDp: Float, heightDp: Float, density: Float): Pair<Bitmap, Canvas> {
        // Keep the picture small enough for the launcher's memory limit.
        val scale = min(density, 1400f / maxOf(widthDp, heightDp))
        val bmp = Bitmap.createBitmap(
            (widthDp * scale).toInt().coerceAtLeast(1),
            (heightDp * scale).toInt().coerceAtLeast(1),
            Bitmap.Config.ARGB_8888,
        )
        return bmp to Canvas(bmp)
    }

    private fun Canvas.clipRounded(w: Float, h: Float, r: Float) {
        clipPath(Path().apply { addRoundRect(RectF(0f, 0f, w, h), r, r, Path.Direction.CW) })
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

    private fun Canvas.wordmark(pen: Pen, c: Colors, x: Float, baseline: Float, sizeDp: Float, water: Path? = null) {
        val p = pen.text(sizeDp, 800, c.ink, tight = -0.03f)
        val dotX = x + p.measureText("sorso")
        val dotPaint = pen.text(sizeDp, 800, c.dot, tight = -0.03f)
        if (water == null) {
            drawText("sorso", x, baseline, p)
            drawText(".", dotX, baseline, dotPaint)
        } else {
            // Over the water the dot switches to the paper colour, like the rest of the text.
            twoTone("sorso", x, baseline, p, c.ink, c.onWater, water)
            twoTone(".", dotX, baseline, dotPaint, c.dot, if (c.dot == c.water) c.onWater else c.dot, water)
        }
    }

    /** Draws [text] in [above] colour over paper and [below] colour where the water is, like the app's big number. */
    private fun Canvas.twoTone(text: String, x: Float, baseline: Float, paint: Paint, above: Int, below: Int, waterTop: Path) {
        save()
        clipOutPath(waterTop)
        paint.color = above
        drawText(text, x, baseline, paint)
        restore()
        save()
        clipPath(waterTop)
        paint.color = below
        drawText(text, x, baseline, paint)
        restore()
    }

    private fun plusGlyph(canvas: Canvas, cx: Float, cy: Float, half: Float, paint: Paint) {
        canvas.drawLine(cx - half, cy, cx + half, cy, paint)
        canvas.drawLine(cx, cy - half, cx, cy + half, paint)
    }

    /** Square: the water level, today's total and a + for the main size. */
    fun level(context: Context, data: WidgetData, widthDp: Float, heightDp: Float, dark: Boolean, locale: Locale): Bitmap {
        val c = colors(dark)
        val (bmp, canvas) = frame(widthDp, heightDp, context.resources.displayMetrics.density)
        val d = bmp.width / widthDp
        val pen = Pen(context, d)
        val w = bmp.width.toFloat()
        val h = bmp.height.toFloat()
        val pad = PAD_DP * d
        canvas.clipRounded(w, h, RADIUS_DP * d)
        canvas.drawColor(c.paper)

        val top = 40f * d
        val surface = if (data.fraction <= 0f) h + 14f * d else h - data.fraction * (h - top)
        val back = wavePath(w, h, surface - 5f * d, 3.5f * d, 110f * d, 0.35f)
        val front = wavePath(w, h, surface, 3.5f * d, 110f * d, 0f)
        canvas.drawPath(back, pen.fill(c.wave))
        canvas.drawPath(front, pen.fill(c.water))

        val waterArea = Path(back).apply { op(front, Path.Op.UNION) }
        canvas.wordmark(pen, c, pad, pad + 13f * d, 15f, waterArea)

        // Number and goal, bottom left, two-tone across the surface.
        val plus = PLUS_DP * d
        val numberSize = min(40f, (widthDp - PAD_DP * 2 - PLUS_DP - 8f) / 2.9f).coerceAtLeast(22f)
        val numberPaint = pen.text(numberSize, 800, c.ink, opsz = 96, tight = -0.035f).apply { fontFeatureSettings = "tnum" }
        val subPaint = pen.text(12f, 600, c.muted)
        val subBaseline = h - pad - 2f * d
        val numberBaseline = subBaseline - 16f * d
        canvas.twoTone(groupThousands(data.total, locale), pad, numberBaseline, numberPaint, c.ink, c.onWater, waterArea)
        val sub = context.getString(R.string.widget_of_goal, groupThousands(data.goal, locale))
        canvas.twoTone(sub, pad, subBaseline, subPaint, c.muted, c.mutedOnWater, waterArea)

        // The + uses the highlighted tile's look, so it reads on paper and on water alike.
        val cx = w - pad - plus / 2
        val cy = h - pad - plus / 2
        canvas.drawCircle(cx, cy, plus / 2, pen.fill(c.tileHi))
        if (c.tileHiBorder != 0) canvas.drawCircle(cx, cy, plus / 2 - 0.75f * d, pen.stroke(c.tileHiBorder, 1.5f))
        plusGlyph(canvas, cx, cy, 7f * d, pen.stroke(c.tileHiText, 2.2f))
        return bmp
    }

    /** Wide: water fills from the left, total, and the three sizes as tiles. */
    fun bar(context: Context, data: WidgetData, widthDp: Float, heightDp: Float, dark: Boolean, locale: Locale): Bitmap {
        val c = colors(dark)
        val (bmp, canvas) = frame(widthDp, heightDp, context.resources.displayMetrics.density)
        val d = bmp.width / widthDp
        val pen = Pen(context, d)
        val w = bmp.width.toFloat()
        val h = bmp.height.toFloat()
        val pad = PAD_DP * d
        canvas.clipRounded(w, h, RADIUS_DP * d)
        canvas.drawColor(c.paper)

        // Water level rises from the bottom, as in the app.
        val surface = if (data.fraction <= 0f) h + 14f * d else h - data.fraction * h * 0.92f
        val back = wavePath(w, h, surface - 4f * d, 3f * d, 110f * d, 0.35f)
        val front = wavePath(w, h, surface, 3f * d, 110f * d, 0f)
        canvas.drawPath(back, pen.fill(c.wave))
        canvas.drawPath(front, pen.fill(c.water))
        val waterArea = Path(back).apply { op(front, Path.Op.UNION) }

        val tiles = data.formats.size
        val tileW = TILE_W_DP * d
        val gap = TILE_GAP_DP * d
        val tilesLeft = w - pad + 4f * d - tiles * tileW - (tiles - 1) * gap
        val tileTop = 10f * d
        val tileBottom = h - 10f * d

        // Left side: wordmark on top, total below.
        canvas.wordmark(pen, c, pad + 2f * d, 10f * d + 15f * d, 14f, waterArea)
        val numberSize = min(28f, (heightDp - 46f).coerceAtLeast(18f))
        val numberPaint = pen.text(numberSize, 800, c.ink, opsz = 96, tight = -0.03f).apply { fontFeatureSettings = "tnum" }
        val numberBaseline = h - pad - 1f * d
        val total = groupThousands(data.total, locale)
        canvas.twoTone(total, pad + 2f * d, numberBaseline, numberPaint, c.ink, c.onWater, waterArea)
        val goalPaint = pen.text(12f, 600, c.muted)
        val goalText = " / " + groupThousands(data.goal, locale)
        if (pad + 2f * d + numberPaint.measureText(total) + goalPaint.measureText(goalText) < tilesLeft - 6f * d) {
            canvas.twoTone(goalText, pad + 2f * d + numberPaint.measureText(total), numberBaseline, goalPaint, c.muted, c.mutedOnWater, waterArea)
        }

        data.formats.forEachIndexed { i, ml ->
            val left = tilesLeft + i * (tileW + gap)
            val rect = RectF(left, tileTop, left + tileW, tileBottom)
            val hi = i == 1
            val r = 18f * d
            canvas.drawRoundRect(rect, r, r, pen.fill(if (hi) c.tileHi else c.tile))
            val border = if (hi) c.tileHiBorder else c.tileBorder
            if (border != 0) {
                val inset = RectF(rect).apply { inset(0.75f * d, 0.75f * d) }
                canvas.drawRoundRect(inset, r, r, pen.stroke(border, 1.5f))
            }
            val fg = if (hi) c.tileHiText else c.tileText
            val label = pen.text(17f, 800, fg, opsz = 72, tight = -0.03f)
            val unit = pen.text(10f, 600, fg)
            val text = "+$ml"
            val tw = label.measureText(text)
            canvas.drawText(text, rect.centerX() - tw / 2, rect.centerY() + 2f * d, label)
            val uw = unit.measureText("ml")
            canvas.drawText("ml", rect.centerX() - uw / 2, rect.centerY() + 15f * d, unit.apply { alpha = 200 })
        }
        return bmp
    }

    /** Square: a small tank of strata, the run in big numbers and the last seven days. */
    fun streak(context: Context, data: WidgetData, widthDp: Float, heightDp: Float, dark: Boolean, locale: Locale): Bitmap {
        val c = colors(dark)
        val (bmp, canvas) = frame(widthDp, heightDp, context.resources.displayMetrics.density)
        val d = bmp.width / widthDp
        val pen = Pen(context, d)
        val w = bmp.width.toFloat()
        val h = bmp.height.toFloat()
        val pad = PAD_DP * d
        canvas.clipRounded(w, h, RADIUS_DP * d)
        canvas.drawColor(c.paper)

        // Tank on the left, scaled to a month like the app.
        val tankW = min(44f * d, w * 0.28f)
        val tank = RectF(pad, pad, pad + tankW, h - pad)
        val r = 14f * d
        canvas.save()
        canvas.clipPath(Path().apply { addRoundRect(tank, r, r, Path.Direction.CW) })
        val scale = maxOf(30, data.streak + 3)
        val layer = tank.height() / scale
        for (i in 0 until data.streak) {
            val bottom = tank.bottom - i * layer
            val color = when {
                i == data.streak - 1 -> c.streakTop
                i % 2 == 1 -> c.strataB
                else -> c.strataA
            }
            canvas.drawRect(tank.left, bottom - layer, tank.right, bottom, pen.fill(color))
            canvas.drawRect(tank.left, bottom - layer, tank.right, bottom - layer + 0.75f * d, pen.fill((c.paper and 0x00FFFFFF) or 0x99000000.toInt()))
        }
        canvas.restore()
        canvas.drawRoundRect(RectF(tank).apply { inset(0.75f * d, 0.75f * d) }, r, r, pen.stroke(c.ink, 1.5f))

        val x = tank.right + 14f * d
        canvas.wordmark(pen, c, x, pad + 13f * d, 15f)
        val big = pen.text(min(52f, heightDp * 0.34f), 800, c.accent, opsz = 96, tight = -0.04f)
        val bigBaseline = h * 0.62f
        canvas.drawText(data.streak.toString(), x - 2f * d, bigBaseline, big)
        val caption = context.resources.getQuantityString(R.plurals.days_in_a_row, data.streak)
        canvas.drawText(caption, x, bigBaseline + 16f * d, pen.text(12f, 600, c.muted))

        // Last seven days, oldest first.
        val dots = data.week.size
        val avail = w - pad - x
        val dot = min(10f * d, (avail - (dots - 1) * 5f * d) / dots)
        val step = (avail - dot) / (dots - 1).coerceAtLeast(1)
        val cy = h - pad - dot / 2
        data.week.forEachIndexed { i, reached ->
            val cx = x + dot / 2 + i * step
            if (reached) canvas.drawCircle(cx, cy, dot / 2, pen.fill(c.accent))
            else canvas.drawCircle(cx, cy, dot / 2 - 0.75f * d, pen.stroke(c.muted, 1.5f).apply { alpha = 90 })
        }
        return bmp
    }
}
