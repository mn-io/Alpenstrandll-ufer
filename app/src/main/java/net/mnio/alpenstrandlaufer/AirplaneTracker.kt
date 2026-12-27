package net.mnio.alpenstrandlaufer

import android.content.Context
import android.util.Log
import androidx.core.content.edit
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import net.mnio.alpenstrandlaufer.data.AirplaneSession
import net.mnio.alpenstrandlaufer.data.AppDatabase

private const val PREF_START_TIME = "airplane_start"

/** Start time of the running session (null if none) and the session that just ended, if any. */
data class TrackingState(val start: Long?, val finished: AirplaneSession? = null)

fun nextTrackingState(isOn: Boolean, start: Long?, now: Long): TrackingState = when {
    isOn -> TrackingState(start = start ?: now)
    start != null -> TrackingState(start = null, finished = AirplaneSession(start, now))
    else -> TrackingState(start = null)
}

/** Applies the current airplane mode state, whether reported by broadcast or read at service start. */
class AirplaneTracker(private val context: Context) {

    fun update(isOn: Boolean): TrackingState {
        val prefs = context.getSharedPreferences("airplane_prefs", Context.MODE_PRIVATE)
        val start = prefs.getLong(PREF_START_TIME, -1L).takeIf { it > 0 }
        val state = nextTrackingState(isOn, start, System.currentTimeMillis())
        Log.d("App", "airplane mode on: $isOn, tracking state: $state")

        prefs.edit {
            if (state.start != null) putLong(PREF_START_TIME, state.start) else remove(PREF_START_TIME)
        }
        state.finished?.let { session ->
            GlobalScope.launch { AppDatabase.getDatabase(context).sessionDao().insert(session) }
        }
        return state
    }
}
