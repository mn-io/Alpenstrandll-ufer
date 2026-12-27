package net.mnio.alpenstrandlaufer

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import android.widget.Toast

/** Registered by [AirplaneModeService]; Android 8+ does not deliver this broadcast via manifest. */
class AirplaneModeReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_AIRPLANE_MODE_CHANGED) {
            Log.d("App", "non airplane intent received: ${intent.action}")
            return
        }

        val isOn = intent.getBooleanExtra("state", false)
        val finished = AirplaneTracker(context).update(isOn).finished

        if (isOn) {
            Toast.makeText(
                context,
                context.getString(R.string.airplane_mode_enabled), Toast.LENGTH_SHORT
            ).show()
        } else if (finished != null) {
            Toast.makeText(
                context,
                context.getString(R.string.airplane_mode_disabled, finished.getDurationFormatted()),
                Toast.LENGTH_LONG
            ).show()
        }
    }
}
