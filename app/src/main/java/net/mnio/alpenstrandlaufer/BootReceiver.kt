package net.mnio.alpenstrandlaufer

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.core.content.ContextCompat

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED ||
            intent.action == Intent.ACTION_MY_PACKAGE_REPLACED
        ) {
            Log.d("App", "${intent.action}, starting service")
            val serviceIntent = Intent(context, AirplaneModeService::class.java)
            ContextCompat.startForegroundService(context, serviceIntent)
        }
    }
}
