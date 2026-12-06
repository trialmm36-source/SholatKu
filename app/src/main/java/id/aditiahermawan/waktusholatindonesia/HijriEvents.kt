
package id.aditiahermawan.waktusholatindonesia

data class HijriEvent(
    val day: Int,
    val month: Int,
    val name: String
)

object HijriEvents {

    val events = listOf(
        HijriEvent(1, 1, "Tahun Baru Islam"),
        HijriEvent(10, 1, "Hari Asyura"),
        HijriEvent(12, 3, "Maulid Nabi Muhammad SAW"),
        HijriEvent(27, 7, "Isra Mikraj"),
        HijriEvent(1, 9, "Awal Ramadan"),
        HijriEvent(17, 9, "Nuzulul Quran"),
        HijriEvent(1, 10, "Idulfitri"),
        HijriEvent(9, 12, "Hari Arafah"),
        HijriEvent(10, 12, "Iduladha")
    )

    fun getEvent(day: Int, month: Int): String? {
        return events.firstOrNull {
            it.day == day && it.month == month
        }?.name
    }
}
