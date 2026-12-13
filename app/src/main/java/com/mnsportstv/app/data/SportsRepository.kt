package com.mnsportstv.app.data

import android.content.Context
import com.mnsportstv.app.model.TeamScheduleCard
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

class SportsRepository(
    context: Context,
    private val apiClient: EspnApiClient = EspnApiClient()
) {
    private val cache = ScheduleCache(context)

    fun loadCached(): CachedSportsSnapshot? = cache.load()

    suspend fun refreshFromNetwork(): CachedSportsSnapshot {
        val freshCards = apiClient.fetchAllMinnesotaSchedules()
        val hasAnyData = freshCards.any { it.featuredGame != null || it.lastCompletedGame != null }
        val nowMs = System.currentTimeMillis()
        if (hasAnyData) {
            cache.save(freshCards, nowMs)
            return CachedSportsSnapshot(freshCards, nowMs)
        }
        // If offline and cache exists, return cache; otherwise return fresh (empty/offseason)
        return cache.load() ?: CachedSportsSnapshot(freshCards, nowMs)
    }
}

object TimeFormatter {
    private val timeOnly = DateTimeFormatter.ofPattern("h:mm a")
    private val dayAndDate = DateTimeFormatter.ofPattern("EEE, MMM d")
    private val fullDateTime = DateTimeFormatter.ofPattern("EEE, MMM d · h:mm a")
    private val shortUpdated = DateTimeFormatter.ofPattern("h:mm a")

    fun formatGameDateTime(
        startTime: Instant?,
        isTimeTbd: Boolean,
        zoneId: ZoneId = ZoneId.systemDefault(),
        now: Instant = Instant.now()
    ): String {
        if (startTime == null) return "Time TBD"
        val zoned = startTime.atZone(zoneId)
        val today = LocalDate.now(zoneId)
        val gameDate = zoned.toLocalDate()

        val datePart = when {
            gameDate == today -> "Today"
            gameDate == today.plusDays(1) -> "Tomorrow"
            else -> zoned.format(dayAndDate)
        }

        return if (isTimeTbd) {
            "$datePart · Time TBD"
        } else {
            "$datePart · ${zoned.format(timeOnly)}"
        }
    }

    fun formatRelativeCountdown(
        startTime: Instant?,
        isTimeTbd: Boolean,
        now: Instant = Instant.now()
    ): String? {
        if (startTime == null || isTimeTbd) return null
        val mins = ChronoUnit.MINUTES.between(now, startTime)
        return when {
            mins < -10 -> null
            mins <= 0 -> "Starting now"
            mins < 60 -> "In ${mins}m"
            mins < 24 * 60 -> {
                val h = mins / 60
                val m = mins % 60
                if (m == 0L) "In ${h}h" else "In ${h}h ${m}m"
            }
            else -> {
                val days = (mins + 720) / (24 * 60)
                if (days == 1L) "In 1 day" else "In $days days"
            }
        }
    }

    fun formatCompactDateTime(
        startTime: Instant?,
        isTimeTbd: Boolean,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): String {
        if (startTime == null) return "TBD"
        val zoned = startTime.atZone(zoneId)
        return if (isTimeTbd) {
            "${zoned.format(dayAndDate)} · TBD"
        } else {
            zoned.format(fullDateTime)
        }
    }

    fun formatLastUpdated(epochMs: Long, zoneId: ZoneId = ZoneId.systemDefault()): String {
        if (epochMs <= 0L) return ""
        return Instant.ofEpochMilli(epochMs).atZone(zoneId).format(shortUpdated)
    }
}
