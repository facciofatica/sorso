package io.github.facciofatica.sorso.widget

import android.graphics.Bitmap
import org.robolectric.RuntimeEnvironment
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.util.Locale

/** Draws the widgets to build/screenshots, to check them without a launcher. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "it-xxhdpi")
class WidgetScreenshotTest {
    private val context = RuntimeEnvironment.getApplication()
    private val it = Locale.ITALY
    private val week = listOf(true, true, false, true, true, true, true)

    private fun save(name: String, bmp: Bitmap) {
        val dir = File("build/screenshots").apply { mkdirs() }
        File(dir, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test
    fun all() {
        for (dark in listOf(false, true)) {
            val tag = if (dark) "dark" else "light"
            for ((label, total) in listOf("half" to 1050, "empty" to 0, "full" to 2400)) {
                val data = WidgetData(total, 2250, 12, week, listOf(150, 250, 500))
                save("widget_level_${label}_$tag", WidgetRenderer.flatten(WidgetRenderer.level(context, data, 170f, 170f, it), dark))
                save("widget_bar_${label}_$tag", WidgetRenderer.flatten(WidgetRenderer.bar(context, data, 350f, 90f, it), dark))
            }
            val wk = WidgetData(1250, 2000, 12, week, listOf(150, 250, 500), supporter = true, weekTotals = listOf(2100, 1800, 2250, 900, 2000, 2400, 1250))
            save("widget_week_$tag", WidgetRenderer.flatten(WidgetRenderer.week(context, wk, 350f, 180f, it), dark))
            save("widget_week_coral_$tag", WidgetRenderer.flatten(WidgetRenderer.week(context, wk, 350f, 180f, it), dark, io.github.facciofatica.sorso.data.ColorTheme.Coral))
            save("widget_week_locked_$tag", WidgetRenderer.flatten(WidgetRenderer.week(context, wk.copy(supporter = false), 350f, 180f, it), dark))
            save("widget_level_forest_$tag", WidgetRenderer.flatten(WidgetRenderer.level(context, wk, 170f, 170f, it), dark, io.github.facciofatica.sorso.data.ColorTheme.Forest))
            save("widget_streak_$tag", WidgetRenderer.flatten(WidgetRenderer.streak(context, WidgetData(1050, 2250, 12, week, listOf(150, 250, 500)), 170f, 170f), dark))
        }
    }

    /**
     * The pictures the launcher's widget picker shows (res/drawable-nodpi and drawable-night-nodpi).
     * After changing the widgets' look, run this test and copy build/previews into res.
     */
    @Test
    fun pickerPreviews() {
        val data = WidgetData(1250, 2000, 12, week, listOf(150, 250, 500))
        for ((folder, dark) in listOf("drawable-nodpi" to false, "drawable-night-nodpi" to true)) {
            val dir = File("build/previews/$folder").apply { mkdirs() }
            fun out(name: String, bmp: Bitmap) =
                File(dir, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
            out("widget_preview_level", WidgetRenderer.flatten(WidgetRenderer.level(context, data, 170f, 170f, it), dark))
            out("widget_preview_bar", WidgetRenderer.flatten(WidgetRenderer.bar(context, data, 350f, 90f, it), dark))
            out("widget_preview_streak", WidgetRenderer.flatten(WidgetRenderer.streak(context, data, 170f, 170f), dark))
            val weekData = data.copy(supporter = true, weekTotals = listOf(2100, 1800, 2250, 900, 2000, 2400, 1250), weekGoals = List(7) { 2000 })
            out("widget_preview_week", WidgetRenderer.flatten(WidgetRenderer.week(context, weekData, 350f, 180f, it), dark))
        }
    }
}
