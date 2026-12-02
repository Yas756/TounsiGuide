package com.tounsiguide.mobile.ui.components

/**
 * "2026-09-05T08:00:00Z" -> "05/09/2026 08:00".
 * Plain string handling, so it works on every Android version without extra libraries.
 */
fun formatDate(isoDate: String?): String {
    if (isoDate == null || isoDate.length < 16) return ""
    val year = isoDate.substring(0, 4)
    val month = isoDate.substring(5, 7)
    val day = isoDate.substring(8, 10)
    val time = isoDate.substring(11, 16)
    return "$day/$month/$year $time"
}
