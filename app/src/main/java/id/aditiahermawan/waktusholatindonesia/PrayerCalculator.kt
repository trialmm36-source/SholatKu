
package id.aditiahermawan.waktusholatindonesia

import java.util.Calendar
import java.util.TimeZone
import kotlin.math.*

data class PrayerTimes(
    val subuh: Double,
    val dzuhur: Double,
    val ashar: Double,
    val maghrib: Double,
    val isya: Double
)

object PrayerCalculator {

    private const val FAJR_ANGLE = 20.0
    private const val ISHA_ANGLE = 18.0

    private fun toRad(deg: Double) = Math.toRadians(deg)
    private fun toDeg(rad: Double) = Math.toDegrees(rad)

    private fun normalize(value: Double, max: Double): Double {
        return ((value % max) + max) % max
    }

    private fun julianDay(calendar: Calendar): Double {
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH) + 1
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val a = (14 - month) / 12
        val y = year + 4800 - a
        val m = month + 12 * a - 3

        return day + (153 * m + 2) / 5 +
            365 * y + y / 4 - y / 100 +
            y / 400 - 32045 - 0.5
    }

    fun calculate(
        latitude: Double,
        longitude: Double,
        calendar: Calendar = Calendar.getInstance(),
        asrFactor: Double = 1.0
    ): PrayerTimes {

        val jd = julianDay(calendar)
        val t = (jd - 2451545.0) / 36525.0

        val l0 = normalize(
            280.46646 + t * (36000.76983 + t * 0.0003032),
            360.0
        )

        val m = 357.52911 + t * (35999.05029 - 0.0001537 * t)
        val e = 0.016708634 - t * (0.000042037 + 0.0000001267 * t)

        val c = sin(toRad(m)) *
            (1.914602 - t * (0.004817 + 0.000014 * t)) +
            sin(toRad(2 * m)) * (0.019993 - 0.000101 * t) +
            sin(toRad(3 * m)) * 0.000289

        val trueLong = l0 + c
        val omega = 125.04 - 1934.136 * t
        val apparentLong = trueLong - 0.00569 -
            0.00478 * sin(toRad(omega))

        val meanObliquity = 23.0 +
            (26.0 + (21.448 - t * (46.815 +
                t * (0.00059 - t * 0.001813))) / 60.0) / 60.0

        val obliquity = meanObliquity +
            0.00256 * cos(toRad(omega))

        val declination = toDeg(
            asin(sin(toRad(obliquity)) *
                sin(toRad(apparentLong)))
        )

        val y = tan(toRad(obliquity / 2)).pow(2)

        val equation = 4 * toDeg(
            y * sin(2 * toRad(l0)) -
                2 * e * sin(toRad(m)) +
                4 * e * y * sin(toRad(m)) *
                cos(2 * toRad(l0)) -
                0.5 * y * y * sin(4 * toRad(l0)) -
                1.25 * e * e * sin(2 * toRad(m))
        )

        val timezone = TimeZone.getDefault()
            .getOffset(calendar.timeInMillis) / 3600000.0

        val noon = 12 + timezone -
            longitude / 15.0 - equation / 60.0

        val lat = toRad(latitude)
        val dec = toRad(declination)

        fun hourAngle(angle: Double): Double {
            val cosH = (
                sin(toRad(angle)) -
                    sin(lat) * sin(dec)
                ) / (cos(lat) * cos(dec))

            if (cosH !in -1.0..1.0) return Double.NaN

            return toDeg(acos(cosH)) / 15.0
        }

        val fajr = noon - hourAngle(-FAJR_ANGLE)
        val sunrise = noon - hourAngle(-0.833)
        val sunset = noon + hourAngle(-0.833)

        val asrAltitude = toDeg(
            atan(
                1.0 / (
                    asrFactor +
                        tan(abs(lat - dec))
                    )
            )
        )

        val asr = noon + hourAngle(asrAltitude)
        val isha = noon + hourAngle(-ISHA_ANGLE)

        return PrayerTimes(
            subuh = fajr,
            dzuhur = noon,
            ashar = asr,
            maghrib = sunset,
            isya = isha
        )
    }

    fun formatTime(hours: Double): String {
        if (!hours.isFinite()) return "--:--"

        val minutes = (hours * 60).roundToInt()
        val normalized = ((minutes % 1440) + 1440) % 1440

        return String.format(
            "%02d:%02d",
            normalized / 60,
            normalized % 60
        )
    }
}
