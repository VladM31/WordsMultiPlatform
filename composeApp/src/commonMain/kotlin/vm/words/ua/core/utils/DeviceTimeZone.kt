package vm.words.ua.core.utils

import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.offsetAt

/** Часовой пояс устройства в формате Java ZoneId (например `Europe/Kyiv`) и смещение от UTC в минутах. */
data class DeviceTimeZone(
    val zoneId: String,
    val utcOffsetMinutes: Int
) {
    companion object {
        fun current(): DeviceTimeZone {
            val zone = TimeZone.currentSystemDefault()
            val offsetSeconds = zone.offsetAt(Clock.System.now()).totalSeconds
            return DeviceTimeZone(
                zoneId = zone.id,
                utcOffsetMinutes = (offsetSeconds / 60).coerceIn(-840, 840)
            )
        }
    }
}
