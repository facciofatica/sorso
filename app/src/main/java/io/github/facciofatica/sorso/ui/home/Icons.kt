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
    // Sostenitore drinks.
    val Tea = line("Tea", "M4 9h13v5a6 6 0 0 1-6 6h-1a6 6 0 0 1-6-6z", "M17 11h1.5a2.5 2.5 0 0 1 0 5H16.5", "M10.5 3v6", "M9 5h3")
    val Coffee = line("Coffee", "M5 8h11v6a5 5 0 0 1-5 5h-1a5 5 0 0 1-5-5z", "M16 10h1.5a2.5 2.5 0 0 1 0 5H15.5", "M3 21h16", "M9 3.5c-.8 1 .8 1.8 0 3", "M12.5 3.5c-.8 1 .8 1.8 0 3")
    val Milk = line("Milk", "M8 2h8v3l2 4v12a1 1 0 0 1-1 1H7a1 1 0 0 1-1-1V9l2-4z", "M6 9h12", "M8 5h8")
    val Sparkling = line("Sparkling", "M6 2h12l-1.4 20H7.4z", "M6.6 10h10.8", "M11 15.5v.01", "M13.5 13v.01", "M12.5 18.5v.01")
    val Herbal = line("Herbal", "M4 10h13v4a6 6 0 0 1-6 6h-1a6 6 0 0 1-6-6z", "M17 11.5h1.5a2.5 2.5 0 0 1 0 5H16.5", "M8 7c0-2.5 2-4.5 5-4.5 0 2.5-2 4.5-5 4.5z", "M8 7l2.5-2.5")
    val Sport = line("Sport", "M9 1.5h6", "M10 1.5v3h4v-3", "M8 4.5h8l1 4v12.5a1 1 0 0 1-1 1H8a1 1 0 0 1-1-1V8.5z", "M7 12h10")
    val Soda = line("Soda", "M7 4h10v17a1 1 0 0 1-1 1H8a1 1 0 0 1-1-1z", "M8 2h8", "M7 8h10", "M7 17h10")
    val Beer = line("Beer", "M5 6h10v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2z", "M15 9h2.5a2 2 0 0 1 2 2v4a2 2 0 0 1-2 2H15", "M5 6c0-2 1.5-3.5 3.5-3.5 1 0 1.8.4 2.4 1 .5-.4 1.2-.6 1.9-.6 1.8 0 3.2 1.3 3.2 3.1", "M8.5 10v8", "M11.5 10v8")
    val Wine = line("Wine", "M7 2h10l-.6 6a4.4 4.4 0 0 1-8.8 0z", "M12 12.5V21", "M8 21.5h8", "M7.4 6h9.2")
    val Spritz = line("Spritz", "M6.5 3h11v6.5a5.5 5.5 0 0 1-11 0z", "M12 15v6", "M8.5 21.5h7", "M6.5 7h11", "M15 3l3-1.5")
    // A plain tumbler with a sparkle: the user's own drink.
    val Prosecco = line("Prosecco", "M9 2h6l-.4 8a2.6 2.6 0 0 1-5.2 0z", "M12 12.6V21", "M8.5 21.5h7", "M9.2 6h5.6", "M11 8.5h.01", "M13 7.5h.01")
    val Cocktail = line("Cocktail", "M4 3h16l-8 9z", "M12 12v9", "M8 21.5h8", "M6.7 6h10.6", "M15 3l3.5-1.5")
    val Spirits = line("Spirits", "M7.5 9h9l-1 11.5a1 1 0 0 1-1 .9h-5a1 1 0 0 1-1-.9z", "M8 14h8")
    // A bottle with a star: the user's own drink, unlike any of the built-in ones.
    val Custom = line("Custom", "M9.5 2h5", "M10 2v3.5L7.5 9v11.5a1 1 0 0 0 1 1h7a1 1 0 0 0 1-1V9L14 5.5V2", "M12 11.5l1.1 2.2 2.4.3-1.8 1.6.5 2.4-2.2-1.2-2.2 1.2.5-2.4-1.8-1.6 2.4-.3z")
    val Juice = line("Juice", "M6 6h12l-1.4 16H7.4z", "M6.4 11h11.2", "M13 6l3-4.5h3")

    fun forDrink(drink: io.github.facciofatica.sorso.data.Drink, ml: Int): ImageVector = when (drink) {
        io.github.facciofatica.sorso.data.Drink.Water -> forMl(ml)
        io.github.facciofatica.sorso.data.Drink.Tea -> Tea
        io.github.facciofatica.sorso.data.Drink.Coffee -> Coffee
        io.github.facciofatica.sorso.data.Drink.Milk -> Milk
        io.github.facciofatica.sorso.data.Drink.Juice -> Juice
        io.github.facciofatica.sorso.data.Drink.Sparkling -> Sparkling
        io.github.facciofatica.sorso.data.Drink.Herbal -> Herbal
        io.github.facciofatica.sorso.data.Drink.Sport -> Sport
        io.github.facciofatica.sorso.data.Drink.Soda -> Soda
        io.github.facciofatica.sorso.data.Drink.Beer -> Beer
        io.github.facciofatica.sorso.data.Drink.Wine -> Wine
        io.github.facciofatica.sorso.data.Drink.Spritz -> Spritz
        io.github.facciofatica.sorso.data.Drink.Prosecco -> Prosecco
        io.github.facciofatica.sorso.data.Drink.Cocktail -> Cocktail
        io.github.facciofatica.sorso.data.Drink.Spirits -> Spirits
        else -> Custom
    }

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
