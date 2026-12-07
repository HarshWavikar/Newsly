package com.harshcode.newsly.util

import java.time.Duration
import java.time.Instant
import java.time.OffsetDateTime
import java.time.ZonedDateTime

fun String?.formatAgo(): String {
    if (this.isNullOrBlank()) return ""
    return try {
        val parsedTime = try {
            Instant.parse(this)
        } catch (_: Exception) {
            try {
                OffsetDateTime.parse(this).toInstant()
            } catch (_: Exception) {
                ZonedDateTime.parse(this).toInstant()
            }
        }
        val now = Instant.now()
        val duration = Duration.between(parsedTime, now)
        val seconds = duration.seconds

        when {
            seconds < 0 -> "just now"
            seconds < 60 -> "just now"
            seconds < 3600 -> "${seconds / 60}m ago"
            seconds < 86400 -> "${seconds / 3600}h ago"
            seconds < 2592000 -> "${seconds / 86400}d ago"
            seconds < 31536000 -> "${seconds / 2592000}mo ago"
            else -> "${seconds / 31536000}y ago"
        }
    } catch (_: Exception) {
        this
    }
}
