package net.mnio.alpenstrandlaufer

import net.mnio.alpenstrandlaufer.data.AirplaneSession
import org.junit.Assert.assertEquals
import org.junit.Test

class AirplaneSessionTest {
    private fun format(seconds: Long) = AirplaneSession(0, seconds * 1000).getDurationFormatted()

    @Test
    fun durationShowsTwoLargestUnits() {
        assertEquals("5 s", format(5))
        assertEquals("32 min 10 s", format(32 * 60 + 10))
        assertEquals("7 h 32 min", format(7 * 3600 + 32 * 60 + 10))
    }
}
