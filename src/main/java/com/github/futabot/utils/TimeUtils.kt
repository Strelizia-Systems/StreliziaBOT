package com.github.futabot.utils

import java.util.concurrent.TimeUnit

object TimeUtils {

    fun parseDuration(input: String): Long? {
        val regex = Regex("(\\d+)([smhd])", RegexOption.IGNORE_CASE)
        var totalMs = 0L
        val matches = regex.findAll(input)
        for (match in matches) {
            val value = match.groupValues[1].toLongOrNull() ?: return null
            val unit = match.groupValues[2].lowercase()
            totalMs += when (unit) {
                "s" -> TimeUnit.SECONDS.toMillis(value)
                "m" -> TimeUnit.MINUTES.toMillis(value)
                "h" -> TimeUnit.HOURS.toMillis(value)
                "d" -> TimeUnit.DAYS.toMillis(value)
                else -> return null
            }
        }
        return if (totalMs > 0) totalMs else null
    }

    fun formatDuration(durationMs: Long): String {
        val hours = TimeUnit.MILLISECONDS.toHours(durationMs)
        val minutes = TimeUnit.MILLISECONDS.toMinutes(durationMs) % 60
        val seconds = TimeUnit.MILLISECONDS.toSeconds(durationMs) % 60
        val parts = mutableListOf<String>()
        if (hours > 0) parts.add("${hours}h")
        if (minutes > 0) parts.add("${minutes}m")
        if (seconds > 0 || parts.isEmpty()) parts.add("${seconds}s")
        return parts.joinToString("")
    }

    fun formatUptime(durationMs: Long): String {
        val days = TimeUnit.MILLISECONDS.toDays(durationMs)
        val hours = TimeUnit.MILLISECONDS.toHours(durationMs) % 24
        val minutes = TimeUnit.MILLISECONDS.toMinutes(durationMs) % 60
        val seconds = TimeUnit.MILLISECONDS.toSeconds(durationMs) % 60
        val parts = mutableListOf<String>()
        if (days > 0) parts.add("${days}d")
        if (hours > 0) parts.add("${hours}h")
        if (minutes > 0) parts.add("${minutes}m")
        parts.add("${seconds}s")
        return parts.joinToString(" ")
    }

    fun formatRelativeTime(timestampMs: Long): String {
        val diff = timestampMs - System.currentTimeMillis()
        if (diff <= 0) return "now"
        return "in ${formatDuration(diff)}"
    }
}
