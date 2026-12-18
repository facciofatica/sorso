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
