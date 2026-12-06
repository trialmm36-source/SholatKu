
package id.aditiahermawan.waktusholatindonesia

import java.util.Calendar
import kotlin.math.ceil
import kotlin.math.floor

data class HijriDate(
    val day: Int,
    val month: Int,
    val year: Int
) {
    fun monthName(): String =
        HijriCalendarConverter.monthName(month)

    fun formatted(): String =
        "$day ${monthName()} $year H"
}

object HijriCalendarConverter {

    private val months = listOf(
        "Muharram",
        "Safar",
        "Rabiul Awal",
        "Rabiul Akhir",
        "Jumadil Awal",
        "Jumadil Akhir",
        "Rajab",
        "Syaban",
        "Ramadan",
        "Syawal",
        "Zulkaidah",
        "Zulhijah"
    )

    fun monthName(month: Int): String {
        return months[(month - 1).coerceIn(0, 11)]
    }

    fun fromGregorian(
        calendar: Calendar,
        correctionDays: Int = 0
    ): HijriDate {

        val date = (calendar.clone() as Calendar).apply {
            add(
                Calendar.DAY_OF_MONTH,
                correctionDays.coerceIn(-1, 1)
            )
        }

        val year = date.get(Calendar.YEAR)
        val month = date.get(Calendar.MONTH) + 1
        val day = date.get(Calendar.DAY_OF_MONTH)

        val jd = gregorianToJulianDay(year, month, day)

        val hijriYear = floor(
            (30.0 * (jd - 1948439.5) + 10646.0) / 10631.0
        ).toInt().coerceAtLeast(1)

        var hijriMonth = ceil(
            (jd - 29.0 - islamicToJulianDay(hijriYear, 1, 1)) / 29.5
        ).toInt() + 1

        hijriMonth = hijriMonth.coerceIn(1, 12)

        while (
            hijriMonth > 1 &&
            jd < islamicToJulianDay(hijriYear, hijriMonth, 1)
        ) {
            hijriMonth--
        }

        while (
            hijriMonth < 12 &&
            jd >= islamicToJulianDay(hijriYear, hijriMonth + 1, 1)
        ) {
            hijriMonth++
        }

        val hijriDay = (
            jd - islamicToJulianDay(hijriYear, hijriMonth, 1) + 1
        ).toInt().coerceIn(1, 30)

        return HijriDate(
            day = hijriDay,
            month = hijriMonth,
            year = hijriYear
        )
    }

    private fun gregorianToJulianDay(
        year: Int,
        month: Int,
        day: Int
    ): Int {
        val a = (14 - month) / 12
        val y = year + 4800 - a
        val m = month + 12 * a - 3

        return day +
            (153 * m + 2) / 5 +
            365 * y +
            y / 4 -
            y / 100 +
            y / 400 -
            32045
    }

    private fun islamicToJulianDay(
        year: Int,
        month: Int,
        day: Int
    ): Double {
        return day +
            ceil(29.5 * (month - 1)) +
            (year - 1) * 354 +
            floor((3.0 + 11.0 * year) / 30.0) +
            1948439.5
    }
}
