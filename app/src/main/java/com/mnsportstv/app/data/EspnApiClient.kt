package com.mnsportstv.app.data

import com.mnsportstv.app.model.GameStatus
import com.mnsportstv.app.model.TeamConfig
import com.mnsportstv.app.model.TeamScheduleCard
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.time.Instant
import java.util.concurrent.TimeUnit

class EspnApiClient(
    private val httpClient: OkHttpClient = defaultHttpClient()
) {
    suspend fun fetchAllMinnesotaSchedules(
        teams: List<TeamConfig> = MinnesotaTeams.all
    ): List<TeamScheduleCard> = coroutineScope {
        val cards = teams.map { team ->
            async(Dispatchers.IO) {
                fetchTeamCard(team)
            }
        }.awaitAll()

        EspnJsonParser.sortCards(cards)
    }

    private suspend fun fetchTeamCard(team: TeamConfig): TeamScheduleCard {
        val scheduleUrl =
            "https://site.api.espn.com/apis/site/v2/sports/${team.espnSportPath}/${team.espnLeaguePath}/teams/${team.espnTeamSlug}/schedule"

        val scheduleJson = fetchString(scheduleUrl)
            ?: return TeamScheduleCard(team = team, featuredGame = null)

        val now = Instant.now()
        var card = try {
            EspnJsonParser.parseTeamSchedule(team, scheduleJson, now)
        } catch (_: Exception) {
            return TeamScheduleCard(team = team, featuredGame = null)
        }

        // Enrich with live score, game clock, period scores, and broadcast via /summary
        // whenever a game is LIVE or within 15 minutes of tipoff/kickoff
        val featured = card.featuredGame
        if (featured != null && shouldFetchLiveSummary(featured.status, featured.startTime, now)) {
            val summaryUrl =
                "https://site.api.espn.com/apis/site/v2/sports/${team.espnSportPath}/${team.espnLeaguePath}/summary?event=${featured.eventId}"
            val summaryJson = fetchString(summaryUrl)
            if (summaryJson != null) {
                val patch = runCatching { EspnJsonParser.parseLiveSummary(team, summaryJson) }.getOrNull()
                if (patch != null) {
                    val updatedFeatured = featured.copy(
                        status = patch.status,
                        statusDetail = patch.statusDetail.ifBlank { featured.statusDetail },
                        minnesotaScore = patch.minnesotaScore ?: featured.minnesotaScore,
                        opponentScore = patch.opponentScore ?: featured.opponentScore,
                        tvChannel = patch.tvChannel ?: featured.tvChannel,
                        periodScores = patch.periodScores.ifEmpty { featured.periodScores }
                    )
                    card = card.copy(featuredGame = updatedFeatured)
                }
            }
        }

        return card
    }

    private fun shouldFetchLiveSummary(
        status: GameStatus,
        startTime: Instant?,
        now: Instant
    ): Boolean {
        if (status == GameStatus.LIVE) return true
        if (status == GameStatus.UPCOMING && startTime != null) {
            val secondsUntilStart = startTime.epochSecond - now.epochSecond
            return secondsUntilStart <= 15 * 60 && secondsUntilStart >= -6 * 3600
        }
        return false
    }

    private suspend fun fetchString(url: String): String? = withContext(Dispatchers.IO) {
        try {
            val request = Request.Builder()
                .url(url)
                .header("User-Agent", "MNSportsTV-Android/1.0")
                .header("Accept", "application/json")
                .build()
            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@withContext null
                response.body?.string()
            }
        } catch (_: Exception) {
            null
        }
    }

    companion object {
        fun defaultHttpClient(): OkHttpClient = OkHttpClient.Builder()
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()
    }
}
