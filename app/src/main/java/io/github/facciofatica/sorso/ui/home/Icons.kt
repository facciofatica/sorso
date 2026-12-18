package io.github.facciofatica.sorso.ui.home

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/** Line icons from the design (24×24, stroke 1.7). Tinted at draw time. */
object SorsoIcons {
    val GlassSmall = line("SmallGlass", "M5 6h14l-1.6 14H6.6z", "M6 12h12")
    val Glass = line("Glass", "M6 2h12l-1.4 20H7.4z", "M6.6 10h10.8")
    val Bottle = line(
        "Bottle",
        "M10 1.5h4v3.5c2.6.9 4 2.8 4 5.5v10a2 2 0 0 1-2 2H8a2 2 0 0 1-2-2v-10c0-2.7 1.4-4.6 4-5.5z",
        "M6 13h12",
    )
    val Plus = ImageVector.Builder("Plus", 16.dp, 16.dp, 16f, 16f).apply {
        addPath(addPathNodes("M8 3v10M3 8h10"), stroke = SolidColor(Color.Black), strokeLineWidth = 1.8f, strokeLineCap = StrokeCap.Round)
    }.build()

    val Close = ImageVector.Builder("Close", 16.dp, 16.dp, 16f, 16f).apply {
        addPath(addPathNodes("M3 3l10 10M13 3 3 13"), stroke = SolidColor(Color.Black), strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round)
    }.build()
    val Trash = ImageVector.Builder("Trash", 18.dp, 18.dp, 18f, 18f).apply {
        addPath(
            addPathNodes("M3 5h12M7 5V3h4v2M5 5l1 10h6l1-10"),
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 1.7f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        )
    }.build()

    val Back = ImageVector.Builder("Back", 18.dp, 18.dp, 18f, 18f).apply {
        addPath(
            addPathNodes("M11 3 5 9l6 6"),
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 2f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        )
    }.build()

    val Down = ImageVector.Builder("Down", 16.dp, 16.dp, 16f, 16f).apply {
        addPath(
            addPathNodes("M3 6l5 5 5-5"),
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 2f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        )
    }.build()

    /** Three strata, as in the streak tank. */
    val Layers = ImageVector.Builder("Layers", 16.dp, 16.dp, 16f, 16f).apply {
        listOf("M3 3.5h10", "M3 8h10", "M3 12.5h10").forEach {
            addPath(addPathNodes(it), stroke = SolidColor(Color.Black), strokeLineWidth = 2.2f, strokeLineCap = StrokeCap.Round)
        }
    }.build()

    val Settings = ImageVector.Builder("Settings", 20.dp, 20.dp, 20f, 20f).apply {
        listOf("M3 6h8", "M15 6h2", "M3 14h2", "M9 14h8").forEach {
            addPath(addPathNodes(it), stroke = SolidColor(Color.Black), strokeLineWidth = 1.8f, strokeLineCap = StrokeCap.Round)
        }
        listOf("M13 6m-2 0a2 2 0 1 0 4 0a2 2 0 1 0 -4 0", "M7 14m-2 0a2 2 0 1 0 4 0a2 2 0 1 0 -4 0").forEach {
            addPath(addPathNodes(it), stroke = SolidColor(Color.Black), strokeLineWidth = 1.8f)
        }
    }.build()

    /** Icon that best matches a quantity. */
    fun forMl(ml: Int): ImageVector = when {
        ml <= 150 -> GlassSmall
        ml <= 330 -> Glass
        else -> Bottle
    }

    private fun line(name: String, vararg paths: String): ImageVector =
        ImageVector.Builder(name, 22.dp, 24.dp, 24f, 24f).apply {
            paths.forEach {
                addPath(
                    pathData = addPathNodes(it),
                    stroke = SolidColor(Color.Black),
                    strokeLineWidth = 1.7f,
                    strokeLineCap = StrokeCap.Round,
                    strokeLineJoin = StrokeJoin.Round,
                )
            }
        }.build()
}
