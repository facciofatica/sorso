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

    @Test(expected = IllegalArgumentException::class)
    fun rejectsOtherFiles() {
        Backup.decode("""{"hello": 1}""")
    }
}
