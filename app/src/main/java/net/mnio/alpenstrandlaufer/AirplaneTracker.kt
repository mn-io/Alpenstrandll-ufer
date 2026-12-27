package net.mnio.alpenstrandlaufer

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import androidx.core.content.edit
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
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

    private val prefs = context.getSharedPreferences("airplane_prefs", Context.MODE_PRIVATE)

    /** Start time of the running session, null while airplane mode is off. */
    val startTime: Flow<Long?> = callbackFlow {
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ -> trySend(readStart()) }
        prefs.registerOnSharedPreferenceChangeListener(listener)
        trySend(readStart())
        awaitClose { prefs.unregisterOnSharedPreferenceChangeListener(listener) }
    }

    fun update(isOn: Boolean): TrackingState {
        val state = nextTrackingState(isOn, readStart(), System.currentTimeMillis())
        Log.d("App", "airplane mode on: $isOn, tracking state: $state")

        prefs.edit {
            if (state.start != null) putLong(PREF_START_TIME, state.start) else remove(PREF_START_TIME)
        }
        state.finished?.let { session ->
            GlobalScope.launch { AppDatabase.getDatabase(context).sessionDao().insert(session) }
        }
        return state
    }

    private fun readStart(): Long? = prefs.getLong(PREF_START_TIME, -1L).takeIf { it > 0 }
}
