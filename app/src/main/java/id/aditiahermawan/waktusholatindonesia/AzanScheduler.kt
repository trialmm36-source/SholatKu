
package id.aditiahermawan.waktusholatindonesia

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import java.util.Calendar

object AzanScheduler {

    private val prayerNames = listOf(
        "Subuh",
        "Zuhur",
        "Asar",
        "Magrib",
        "Isya"
    )

    private val alarmIds = listOf(
        101, 102, 103, 104, 105
    )

    fun scheduleAll(context: Context) {
        val prefs = context.getSharedPreferences(
            "azan_settings",
            Context.MODE_PRIVATE
        )

        val latitude = prefs.getFloat("latitude", Float.NaN).toDouble()
        val longitude = prefs.getFloat("longitude", Float.NaN).toDouble()

        if (!latitude.isFinite() || !longitude.isFinite()) return

        val offset = prefs.getInt("offset", 0)
        val asrFactor = prefs.getInt("asr_factor", 1)

        val enabled = listOf(
            prefs.getBoolean("subuh", true),
            prefs.getBoolean("zuhur", true),
            prefs.getBoolean("asar", true),
            prefs.getBoolean("magrib", true),
            prefs.getBoolean("isya", true)
        )

        val alarmManager = context.getSystemService(
            Context.ALARM_SERVICE
        ) as AlarmManager

        val now = Calendar.getInstance()

        val prayer = PrayerCalculator.calculate(
            latitude,
            longitude,
            now,
            asrFactor.toDouble()
        )

        val prayerHours = listOf(
            prayer.subuh,
            prayer.dzuhur,
            prayer.ashar,
            prayer.maghrib,
            prayer.isya
        )

        for (index in prayerNames.indices) {
            val intent = Intent(
                context,
                AzanReceiver::class.java
            ).apply {
                action = "PLAY_AZAN_${alarmIds[index]}"
                putExtra("prayer_name", prayerNames[index])
            }

            val pendingIntent = PendingIntent.getBroadcast(
                context,
                alarmIds[index],
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or
                    PendingIntent.FLAG_IMMUTABLE
            )

            alarmManager.cancel(pendingIntent)

            if (!enabled[index]) continue

            val totalMinutes =
                (prayerHours[index] * 60).toInt() + offset

            val normalizedMinutes =
                ((totalMinutes % 1440) + 1440) % 1440

            val target = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, normalizedMinutes / 60)
                set(Calendar.MINUTE, normalizedMinutes % 60)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)

                if (timeInMillis <= now.timeInMillis) {
                    add(Calendar.DAY_OF_YEAR, 1)
                }
            }

            if (
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                alarmManager.canScheduleExactAlarms()
            ) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    target.timeInMillis,
                    pendingIntent
                )
            } else {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    target.timeInMillis,
                    pendingIntent
                )
            }
        }
    }
}
