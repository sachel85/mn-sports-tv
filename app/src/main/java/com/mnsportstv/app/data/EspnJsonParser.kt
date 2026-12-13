package com.mnsportstv.app.data

import com.mnsportstv.app.model.GameInfo
import com.mnsportstv.app.model.GameStatus
import com.mnsportstv.app.model.Level
import com.mnsportstv.app.model.ScheduleWindow
import com.mnsportstv.app.model.TeamConfig
import com.mnsportstv.app.model.TeamScheduleCard
import org.json.JSONArray
import org.json.JSONObject
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeParseException

data class LiveSummaryPatch(
    val status: GameStatus,
    val statusDetail: String,
    val minnesotaScore: String?,
    val opponentScore: String?,
    val tvChannel: String?,
    val periodScores: List<String>
)

object EspnJsonParser {

    fun parseTeamSchedule(
        team: TeamConfig,
        scheduleJson: String,
        now: Instant = Instant.now()
    ): TeamScheduleCard {
        val root = JSONObject(scheduleJson)
        val teamObj = root.optJSONObject("team")
        val record = teamObj?.optString("recordSummary")?.takeIf { it.isNotBlank() }

        val events = root.optJSONArray("events") ?: JSONArray()
        val parsedGames = mutableListOf<GameInfo>()
        for (i in 0 until events.length()) {
            val ev = events.optJSONObject(i) ?: continue
            parseEvent(team, ev)?.let { parsedGames.add(it) }
        }

        val liveGame = parsedGames.firstOrNull { it.status == GameStatus.LIVE }
        val upcomingGames = parsedGames
            .filter { it.status == GameStatus.UPCOMING }
            .sortedBy { it.startTime ?: Instant.MAX }

        val completedGames = parsedGames
            .filter { it.status == GameStatus.FINAL }
            .sortedByDescending { it.startTime ?: Instant.MIN }

        val featured = liveGame ?: upcomingGames.firstOrNull { game ->
            val t = game.startTime
            // Guard against stale "pre" entries far in the past
            t == null || t.isAfter(now.minusSeconds(6 * 3600))
        } ?: upcomingGames.firstOrNull()

        return TeamScheduleCard(
            team = team,
            featuredGame = featured,
            upcomingGames = upcomingGames.take(6),
            lastCompletedGame = completedGames.firstOrNull(),
            teamRecord = record
        )
    }

    fun parseEvent(team: TeamConfig, eventObj: JSONObject): GameInfo? {
        val eventId = eventObj.optString("id").takeIf { it.isNotBlank() } ?: return null
        val competitions = eventObj.optJSONArray("competitions") ?: return null
        val comp = competitions.optJSONObject(0) ?: return null

        val dateStr = comp.optString("date").ifBlank { eventObj.optString("date") }
        val startTime = parseInstant(dateStr)

        val statusObj = comp.optJSONObject("status")
        val statusType = statusObj?.optJSONObject("type")
        val stateRaw = statusType?.optString("state").orEmpty().lowercase()
        val shortDetail = statusType?.optString("shortDetail").orEmpty()
        val detail = statusType?.optString("detail").orEmpty()
        val description = statusType?.optString("description").orEmpty()

        val status = when (stateRaw) {
            "in" -> GameStatus.LIVE
            "post" -> GameStatus.FINAL
            else -> GameStatus.UPCOMING
        }

        val isTimeTbd = comp.optBoolean("timeValid", true).not() ||
            shortDetail.equals("TBD", ignoreCase = true) ||
            detail.equals("TBD", ignoreCase = true)

        val competitors = comp.optJSONArray("competitors") ?: return null
        var mnComp: JSONObject? = null
        var oppComp: JSONObject? = null

        for (i in 0 until competitors.length()) {
            val c = competitors.optJSONObject(i) ?: continue
            if (isMatchingMinnesotaCompetitor(team, c)) {
                mnComp = c
            } else {
                oppComp = c
            }
        }

        if (mnComp == null || oppComp == null) return null

        val isMnHome = mnComp.optString("homeAway").equals("home", ignoreCase = true)
        val oppTeamObj = oppComp.optJSONObject("team")
        val oppName = oppTeamObj?.optString("displayName")
            ?.takeIf { it.isNotBlank() }
            ?: oppTeamObj?.optString("name").orEmpty().ifBlank { "TBD" }
        val oppShortName = oppTeamObj?.optString("shortDisplayName")
            ?.takeIf { it.isNotBlank() }
            ?: oppName
        val oppAbbr = oppTeamObj?.optString("abbreviation")
            ?.takeIf { it.isNotBlank() }
            ?: oppShortName.take(4).uppercase()
        val oppLogo = extractLogoUrl(oppTeamObj)

        val mnScore = extractScore(mnComp)
        val oppScore = extractScore(oppComp)
        val tvChannel = extractBestBroadcast(comp, isMnHome)
        val venueName = comp.optJSONObject("venue")?.optString("fullName")?.takeIf { it.isNotBlank() }

        val cleanStatusDetail = when (status) {
            GameStatus.LIVE -> shortDetail.ifBlank { detail }.ifBlank { description }.ifBlank { "LIVE" }
            GameStatus.FINAL -> shortDetail.ifBlank { "Final" }
            else -> shortDetail.ifBlank { detail }
        }

        return GameInfo(
            eventId = eventId,
            startTime = startTime,
            isTimeTbd = isTimeTbd,
            status = status,
            statusDetail = cleanStatusDetail,
            isMinnesotaHome = isMnHome,
            minnesotaScore = mnScore,
            opponentName = oppName,
            opponentShortName = oppShortName,
            opponentAbbreviation = oppAbbr,
            opponentScore = oppScore,
            opponentLogoUrl = oppLogo,
            tvChannel = tvChannel,
            venueName = venueName
        )
    }

    fun parseLiveSummary(team: TeamConfig, summaryJson: String): LiveSummaryPatch? {
        val root = JSONObject(summaryJson)
        val header = root.optJSONObject("header") ?: return null
        val comp = header.optJSONArray("competitions")?.optJSONObject(0) ?: return null

        val statusObj = comp.optJSONObject("status")
        val statusType = statusObj?.optJSONObject("type")
        val stateRaw = statusType?.optString("state").orEmpty().lowercase()
        val status = when (stateRaw) {
            "in" -> GameStatus.LIVE
            "post" -> GameStatus.FINAL
            else -> GameStatus.UPCOMING
        }
        val statusDetail = statusType?.optString("shortDetail").orEmpty()
            .ifBlank { statusType?.optString("detail").orEmpty() }
            .ifBlank { if (status == GameStatus.LIVE) "LIVE" else "" }

        val competitors = comp.optJSONArray("competitors") ?: return null
        var mnComp: JSONObject? = null
        var oppComp: JSONObject? = null
        for (i in 0 until competitors.length()) {
            val c = competitors.optJSONObject(i) ?: continue
            if (isMatchingMinnesotaCompetitor(team, c)) {
                mnComp = c
            } else {
                oppComp = c
            }
        }
        if (mnComp == null || oppComp == null) return null

        val isMnHome = mnComp.optString("homeAway").equals("home", ignoreCase = true)
        val mnScore = extractScore(mnComp)
        val oppScore = extractScore(oppComp)
        val tvChannel = extractBestBroadcast(comp, isMnHome)

        val mnLines = extractLinescores(mnComp)
        val oppLines = extractLinescores(oppComp)
        val periodScores = if (mnLines.isNotEmpty() && mnLines.size == oppLines.size) {
            mnLines.indices.map { idx -> "${mnLines[idx]}-${oppLines[idx]}" }
        } else {
            emptyList()
        }

        return LiveSummaryPatch(
            status = status,
            statusDetail = statusDetail,
            minnesotaScore = mnScore,
            opponentScore = oppScore,
            tvChannel = tvChannel,
            periodScores = periodScores
        )
    }

    /**
     * Prioritizes National broadcasts and Minnesota's own regional market (Home if MN is home,
     * Away if MN is away) so we avoid showing the opponent's local TV network when MN has its own.
     */
    fun extractBestBroadcast(comp: JSONObject, isMinnesotaHome: Boolean): String? {
        val mnMarketType = if (isMinnesotaHome) "home" else "away"
        val nationalChannels = linkedSetOf<String>()
        val mnLocalChannels = linkedSetOf<String>()
        val otherChannels = linkedSetOf<String>()

        fun processBroadcastArray(arr: JSONArray?) {
            if (arr == null) return
            for (i in 0 until arr.length()) {
                val item = arr.optJSONObject(i) ?: continue

                // Shape A (schedule & summary & geoBroadcasts): { market: { type: "National" }, media: { shortName: "NBC" } }
                val mediaObj = item.optJSONObject("media")
                val mediaName = mediaObj?.optString("shortName")?.trim().orEmpty()
                if (mediaName.isNotEmpty()) {
                    val marketType = item.optJSONObject("market")?.optString("type").orEmpty().lowercase()
                    val isNational = item.optBoolean("isNational", false) || marketType == "national"
                    when {
                        isNational -> nationalChannels.add(mediaName)
                        marketType == mnMarketType -> mnLocalChannels.add(mediaName)
                        else -> otherChannels.add(mediaName)
                    }
                    continue
                }

                // Shape B (scoreboard broadcasts): { market: "national", names: ["Fox", "CBS"] }
                val marketStr = item.optString("market").lowercase()
                val names = item.optJSONArray("names")
                if (names != null) {
                    for (j in 0 until names.length()) {
                        val n = names.optString(j).trim()
                        if (n.isNotEmpty()) {
                            when (marketStr) {
                                "national" -> nationalChannels.add(n)
                                mnMarketType -> mnLocalChannels.add(n)
                                else -> otherChannels.add(n)
                            }
                        }
                    }
                }
            }
        }

        processBroadcastArray(comp.optJSONArray("geoBroadcasts"))
        processBroadcastArray(comp.optJSONArray("broadcasts"))

        val preferred = linkedSetOf<String>()
        preferred.addAll(nationalChannels)
        preferred.addAll(mnLocalChannels)

        val chosen = if (preferred.isNotEmpty()) preferred else otherChannels
        if (chosen.isEmpty()) return null

        return chosen.take(2).joinToString(" / ")
    }

    fun sortCards(cards: List<TeamScheduleCard>): List<TeamScheduleCard> {
        return cards.sortedWith(
            compareBy<TeamScheduleCard> { card ->
                when (card.effectiveStatus) {
                    GameStatus.LIVE -> 0
                    GameStatus.UPCOMING -> 1
                    GameStatus.FINAL -> 2
                    GameStatus.OFFSEASON -> 3
                }
            }.thenBy { card ->
                card.featuredGame?.startTime ?: Instant.MAX
            }.thenBy { card ->
                if (card.team.level == Level.PRO) 0 else 1
            }.thenBy { card ->
                card.team.displayName
            }
        )
    }

    fun isWithinNextWeek(
        game: GameInfo,
        zoneId: ZoneId = ZoneId.systemDefault(),
        now: Instant = Instant.now()
    ): Boolean {
        if (game.status == GameStatus.LIVE) return true
        if (game.status != GameStatus.UPCOMING) return false
        val start = game.startTime ?: return false
        val today = now.atZone(zoneId).toLocalDate()
        val gameDate = start.atZone(zoneId).toLocalDate()
        return !gameDate.isBefore(today) && !gameDate.isAfter(today.plusDays(7))
    }

    fun filterByWindow(
        cards: List<TeamScheduleCard>,
        window: ScheduleWindow,
        zoneId: ZoneId = ZoneId.systemDefault(),
        now: Instant = Instant.now()
    ): List<TeamScheduleCard> {
        return when (window) {
            ScheduleWindow.NEXT_7_DAYS -> cards.filter { card ->
                val game = card.featuredGame ?: return@filter false
                isWithinNextWeek(game, zoneId, now)
            }
            ScheduleWindow.ALL_TEAMS -> cards
        }
    }

    private fun isMatchingMinnesotaCompetitor(team: TeamConfig, comp: JSONObject): Boolean {
        val compId = comp.optString("id")
        if (compId == team.espnNumericId) return true
        val teamObj = comp.optJSONObject("team")
        val nestedId = teamObj?.optString("id")
        if (nestedId == team.espnNumericId) return true
        val abbr = teamObj?.optString("abbreviation")
        return abbr.equals(team.abbreviation, ignoreCase = true)
    }

    private fun extractScore(comp: JSONObject): String? {
        if (!comp.has("score") || comp.isNull("score")) return null
        val raw = comp.opt("score") ?: return null
        return when (raw) {
            is JSONObject -> raw.optString("displayValue").takeIf { it.isNotBlank() }
                ?: raw.optDouble("value", Double.NaN).takeIf { !it.isNaN() }?.toInt()?.toString()
            is String -> raw.takeIf { it.isNotBlank() }
            is Number -> raw.toInt().toString()
            else -> null
        }
    }

    private fun extractLinescores(comp: JSONObject): List<String> {
        val arr = comp.optJSONArray("linescores") ?: return emptyList()
        val result = mutableListOf<String>()
        for (i in 0 until arr.length()) {
            val item = arr.optJSONObject(i) ?: continue
            val value = item.optString("displayValue").takeIf { it.isNotBlank() }
                ?: item.optDouble("value", Double.NaN).takeIf { !it.isNaN() }?.toInt()?.toString()
            if (value != null) result.add(value)
        }
        return result
    }

    private fun extractLogoUrl(teamObj: JSONObject?): String? {
        if (teamObj == null) return null
        val direct = teamObj.optString("logo")
        if (direct.isNotBlank()) return direct
        val logos = teamObj.optJSONArray("logos") ?: return null
        for (i in 0 until logos.length()) {
            val href = logos.optJSONObject(i)?.optString("href").orEmpty()
            if (href.isNotBlank()) return href
        }
        return null
    }

    private fun parseInstant(iso: String): Instant? {
        if (iso.isBlank()) return null
        return try {
            Instant.parse(iso)
        } catch (_: DateTimeParseException) {
            // Handle timestamps missing seconds like "2026-12-21T01:20Z"
            try {
                if (iso.endsWith("Z") && iso.length == 17) {
                    Instant.parse(iso.dropLast(1) + ":00Z")
                } else {
                    null
                }
            } catch (_: DateTimeParseException) {
                null
            }
        }
    }
}
