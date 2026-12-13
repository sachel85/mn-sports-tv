package com.mnsportstv.app.data

import android.content.Context
import com.mnsportstv.app.model.GameInfo
import com.mnsportstv.app.model.GameStatus
import com.mnsportstv.app.model.TeamScheduleCard
import org.json.JSONArray
import org.json.JSONObject
import java.time.Instant

data class CachedSportsSnapshot(
    val cards: List<TeamScheduleCard>,
    val updatedAtEpochMs: Long
)

class ScheduleCache(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun save(cards: List<TeamScheduleCard>, updatedAtEpochMs: Long = System.currentTimeMillis()) {
        val root = JSONObject()
        root.put("updatedAt", updatedAtEpochMs)
        val arr = JSONArray()
        for (card in cards) {
            arr.put(serializeCard(card))
        }
        root.put("cards", arr)
        prefs.edit().putString(KEY_SNAPSHOT, root.toString()).apply()
    }

    fun load(): CachedSportsSnapshot? {
        val raw = prefs.getString(KEY_SNAPSHOT, null) ?: return null
        return try {
            val root = JSONObject(raw)
            val updatedAt = root.optLong("updatedAt", 0L)
            val arr = root.optJSONArray("cards") ?: return null
            val teamMap = MinnesotaTeams.all.associateBy { it.id }
            val cards = mutableListOf<TeamScheduleCard>()
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val teamId = obj.optString("teamId")
                val team = teamMap[teamId] ?: continue
                val featured = obj.optJSONObject("featured")?.let { deserializeGame(it) }
                val lastCompleted = obj.optJSONObject("lastCompleted")?.let { deserializeGame(it) }
                val upcomingArr = obj.optJSONArray("upcoming") ?: JSONArray()
                val upcoming = mutableListOf<GameInfo>()
                for (j in 0 until upcomingArr.length()) {
                    upcomingArr.optJSONObject(j)?.let { upcoming.add(deserializeGame(it)) }
                }
                val record = obj.optString("record").takeIf { it.isNotBlank() }
                cards.add(
                    TeamScheduleCard(
                        team = team,
                        featuredGame = featured,
                        upcomingGames = upcoming,
                        lastCompletedGame = lastCompleted,
                        teamRecord = record
                    )
                )
            }
            CachedSportsSnapshot(EspnJsonParser.sortCards(cards), updatedAt)
        } catch (_: Exception) {
            null
        }
    }

    private fun serializeCard(card: TeamScheduleCard): JSONObject {
        val obj = JSONObject()
        obj.put("teamId", card.team.id)
        if (card.teamRecord != null) obj.put("record", card.teamRecord)
        if (card.featuredGame != null) obj.put("featured", serializeGame(card.featuredGame))
        if (card.lastCompletedGame != null) obj.put("lastCompleted", serializeGame(card.lastCompletedGame))
        val upcomingArr = JSONArray()
        for (g in card.upcomingGames) {
            upcomingArr.put(serializeGame(g))
        }
        obj.put("upcoming", upcomingArr)
        return obj
    }

    private fun serializeGame(g: GameInfo): JSONObject {
        val obj = JSONObject()
        obj.put("eventId", g.eventId)
        if (g.startTime != null) obj.put("startEpoch", g.startTime.epochSecond)
        obj.put("isTimeTbd", g.isTimeTbd)
        obj.put("status", g.status.name)
        obj.put("statusDetail", g.statusDetail)
        obj.put("isMinnesotaHome", g.isMinnesotaHome)
        if (g.minnesotaScore != null) obj.put("mnScore", g.minnesotaScore)
        obj.put("oppName", g.opponentName)
        obj.put("oppShortName", g.opponentShortName)
        obj.put("oppAbbr", g.opponentAbbreviation)
        if (g.opponentScore != null) obj.put("oppScore", g.opponentScore)
        if (g.opponentLogoUrl != null) obj.put("oppLogo", g.opponentLogoUrl)
        if (g.tvChannel != null) obj.put("tvChannel", g.tvChannel)
        if (g.venueName != null) obj.put("venue", g.venueName)
        val periods = JSONArray()
        g.periodScores.forEach { periods.put(it) }
        obj.put("periods", periods)
        return obj
    }

    private fun deserializeGame(obj: JSONObject): GameInfo {
        val startEpoch = if (obj.has("startEpoch")) obj.optLong("startEpoch") else null
        val statusName = obj.optString("status", GameStatus.UPCOMING.name)
        val status = runCatching { GameStatus.valueOf(statusName) }.getOrDefault(GameStatus.UPCOMING)
        val periodsArr = obj.optJSONArray("periods") ?: JSONArray()
        val periods = mutableListOf<String>()
        for (i in 0 until periodsArr.length()) {
            val s = periodsArr.optString(i)
            if (s.isNotBlank()) periods.add(s)
        }
        return GameInfo(
            eventId = obj.optString("eventId"),
            startTime = startEpoch?.let { Instant.ofEpochSecond(it) },
            isTimeTbd = obj.optBoolean("isTimeTbd", false),
            status = status,
            statusDetail = obj.optString("statusDetail"),
            isMinnesotaHome = obj.optBoolean("isMinnesotaHome", true),
            minnesotaScore = obj.optString("mnScore").takeIf { it.isNotBlank() },
            opponentName = obj.optString("oppName"),
            opponentShortName = obj.optString("oppShortName"),
            opponentAbbreviation = obj.optString("oppAbbr"),
            opponentScore = obj.optString("oppScore").takeIf { it.isNotBlank() },
            opponentLogoUrl = obj.optString("oppLogo").takeIf { it.isNotBlank() },
            tvChannel = obj.optString("tvChannel").takeIf { it.isNotBlank() },
            venueName = obj.optString("venue").takeIf { it.isNotBlank() },
            periodScores = periods
        )
    }

    companion object {
        private const val PREFS_NAME = "mn_sports_tv_cache"
        private const val KEY_SNAPSHOT = "snapshot_v1"
    }
}
