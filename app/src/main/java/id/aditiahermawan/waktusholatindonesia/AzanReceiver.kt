
package id.aditiahermawan.waktusholatindonesia

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class AzanReceiver : BroadcastReceiver() {

    override fun onReceive(
        context: Context,
        intent: Intent
    ) {
        val prayerName = intent.getStringExtra("prayer_name") ?: "Salat"

        val serviceIntent = Intent(
            context,
            AzanPlayerService::class.java
        ).apply {
            action = "PLAY_AZAN"
            putExtra("prayer_name", prayerName)
        }

        context.startForegroundService(serviceIntent)

        AzanScheduler.scheduleAll(context)
    }
}
