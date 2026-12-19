package io.github.facciofatica.sorso.data

import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class BackupTest {
    @Test
    fun roundTrip() {
        val sips = listOf(Sip(atMillis = 1000, day = 20000, ml = 250), Sip(atMillis = 2000, day = 20000, ml = 500))
        val goals = listOf(GoalChange(19990, 2000), GoalChange(20000, 2500))
        val (s, g) = Backup.decode(Backup.encode(sips, goals))
        assertEquals(sips, s)
        assertEquals(goals, g)
    }

    @Test
    fun roundTripCustomDrinks() {
        val drinks = listOf(CustomDrink(3, "Kombucha", 0xFF8AB17D, 50, 330), CustomDrink(4, "Orzo", 0xFF6D597A, 100, 150, archived = true))
        val sips = listOf(Sip(atMillis = 1000, day = 20000, ml = 330, drink = "custom:3", counted = 165))
        val data = Backup.decode(Backup.encode(sips, emptyList(), drinks))
        assertEquals(drinks, data.drinks)
        assertEquals(sips, data.sips)
    }

    @Test
    fun customDrinkCounts() {
        val half = Drink.custom(CustomDrink(3, "Kombucha", 0xFF8AB17D, 50, 330))
        assertEquals(165, half.counted(330, real = false))
        assertEquals(listOf(160, 330, 660), half.sizes)
        assertEquals(0, Drink.Beer.counted(400, real = true))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsOtherFiles() {
        Backup.decode("""{"hello": 1}""")
    }
}
