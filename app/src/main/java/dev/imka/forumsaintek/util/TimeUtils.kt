package dev.imka.forumsaintek.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object TimeUtils {

    private val isoFormats = listOf(
        SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        },
        SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        },
        SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS", Locale.US),
        SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US)
    )

    private val displayDateFormat = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id", "ID"))
    private val shortDateFormat = SimpleDateFormat("dd MMM yyyy", Locale("id", "ID"))

    fun toRelativeTime(isoString: String?): String {
        if (isoString.isNullOrBlank()) return ""

        var parsedDate: Date? = null
        for (format in isoFormats) {
            try {
                parsedDate = format.parse(isoString)
                if (parsedDate != null) break
            } catch (_: Exception) {
            }
        }

        if (parsedDate == null) return isoString

        val now = System.currentTimeMillis()
        val diff = now - parsedDate.time

        val seconds = diff / 1000
        val minutes = seconds / 60
        val hours = minutes / 60
        val days = hours / 24

        return when {
            diff < 0 -> "Baru saja"
            seconds < 60 -> "Baru saja"
            minutes < 60 -> "${minutes} mnt lalu"
            hours < 24 -> "${hours} jam lalu"
            days == 1L -> "Kemarin"
            days < 7 -> "${days} hari lalu"
            else -> shortDateFormat.format(parsedDate)
        }
    }

    fun toFormattedDate(isoString: String?): String {
        if (isoString.isNullOrBlank()) return ""

        for (format in isoFormats) {
            try {
                val date = format.parse(isoString)
                if (date != null) {
                    return displayDateFormat.format(date)
                }
            } catch (_: Exception) {
            }
        }
        return isoString
    }
}
