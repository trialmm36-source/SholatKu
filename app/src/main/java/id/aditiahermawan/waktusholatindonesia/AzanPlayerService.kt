
package id.aditiahermawan.waktusholatindonesia

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.media.MediaPlayer
import android.os.Build
import android.os.IBinder

class AzanPlayerService : Service() {

    private var mediaPlayer: MediaPlayer? = null

    companion object {
        private const val CHANNEL_ID = "azan_channel"
        private const val NOTIFICATION_ID = 2001
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int
    ): Int {

        val prayerName =
            intent?.getStringExtra("prayer_name") ?: "Waktu salat"

        val notification = Notification.Builder(this, CHANNEL_ID)
            .setContentTitle("Waktu salat telah tiba")
            .setContentText("Sedang memutar azan: $prayerName")
            .setSmallIcon(android.R.drawable.ic_lock_silent_mode_off)
            .setOngoing(true)
            .build()

        startForeground(NOTIFICATION_ID, notification)

        mediaPlayer?.release()
        mediaPlayer = null

        try {
            mediaPlayer = MediaPlayer.create(this, R.raw.azan)

            if (mediaPlayer == null) {
                stopSelf()
                return START_NOT_STICKY
            }

            mediaPlayer?.setOnCompletionListener {
                it.release()
                mediaPlayer = null
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
            }

            mediaPlayer?.start()

        } catch (e: Exception) {
            mediaPlayer?.release()
            mediaPlayer = null
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
        }

        return START_NOT_STICKY
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Pemutar Azan",
                NotificationManager.IMPORTANCE_LOW
            )

            val manager = getSystemService(
                NotificationManager::class.java
            )

            manager.createNotificationChannel(channel)
        }
    }

    override fun onDestroy() {
        mediaPlayer?.release()
        mediaPlayer = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
