package net.mnio.alpenstrandlaufer

import net.mnio.alpenstrandlaufer.data.AirplaneSession
import org.junit.Assert.assertEquals
import org.junit.Test

class AirplaneTrackerTest {
    @Test
    fun turningOn_startsSession() =
        assertEquals(TrackingState(start = 100), nextTrackingState(true, null, 100))

    @Test
    fun stillOn_keepsOriginalStart() =
        assertEquals(TrackingState(start = 100), nextTrackingState(true, 100, 500))

    @Test
    fun turningOff_finishesSession() =
        assertEquals(
            TrackingState(start = null, finished = AirplaneSession(100, 500)),
            nextTrackingState(false, 100, 500)
        )

    @Test
    fun stillOff_doesNothing() =
        assertEquals(TrackingState(start = null), nextTrackingState(false, null, 500))
}
