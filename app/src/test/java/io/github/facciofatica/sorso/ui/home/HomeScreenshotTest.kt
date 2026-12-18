package io.github.facciofatica.sorso.ui.home

import android.graphics.Bitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import io.github.facciofatica.sorso.ui.theme.SorsoTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.LocalDate

/** Renders the main screen to PNG files in build/screenshots, to check the look without a phone. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "it-w390dp-h844dp-xxhdpi")
class HomeScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    private fun shoot(name: String, dark: Boolean, total: Int) {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            SorsoTheme(dark = dark) {
                HomeScreen(
                    state = HomeState(LocalDate.of(2026, 12, 18), total, 2000, loaded = true),
                    onAdd = { _, _ -> },
                    onUndo = {},
                )
            }
        }
        compose.mainClock.advanceTimeBy(1200)
        val bitmap = compose.onRoot().captureToImage().asAndroidBitmap()
        val dir = File("build/screenshots").apply { mkdirs() }
        File(dir, "$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test fun light() = shoot("home_light", dark = false, total = 1250)

    @Test fun dark() = shoot("home_dark", dark = true, total = 1250)

    @Test fun lightReached() = shoot("home_light_reached", dark = false, total = 2150)

    @Test fun darkEmpty() = shoot("home_dark_empty", dark = true, total = 0)
}
