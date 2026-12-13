package com.mnsportstv.app.model

import java.time.Instant

enum class Sport(val displayName: String, val shortLabel: String) {
    FOOTBALL("Football", "Football"),
    MENS_BASKETBALL("Men's Basketball", "Men's Hoops"),
    WOMENS_BASKETBALL("Women's Basketball", "Women's Hoops"),
    VOLLEYBALL("Volleyball", "Volleyball")
}

enum class Level(val displayName: String) {
    PRO("Pro"),
    COLLEGE("College")
}

enum class GameStatus {
    LIVE,
    UPCOMING,
    FINAL,
    OFFSEASON
}

data class TeamConfig(
    val id: String,
    val displayName: String,
    val shortName: String,
    val abbreviation: String,
    val leagueLabel: String,
    val sport: Sport,
    val level: Level,
    val espnSportPath: String,
    val espnLeaguePath: String,
    val espnTeamSlug: String,
    val espnNumericId: String,
    val primaryColorHex: Long,
    val accentColorHex: Long,
    val logoUrl: String
)

data class GameInfo(
    val eventId: String,
    val startTime: Instant?,
    val isTimeTbd: Boolean,
    val status: GameStatus,
    val statusDetail: String,
    val isMinnesotaHome: Boolean,
    val minnesotaScore: String?,
    val opponentName: String,
    val opponentShortName: String,
    val opponentAbbreviation: String,
    val opponentScore: String?,
    val opponentLogoUrl: String?,
    val tvChannel: String?,
    val venueName: String?,
    val periodScores: List<String> = emptyList()
) {
    val matchupPrefix: String
        get() = if (isMinnesotaHome) "vs" else "@"
}

data class TeamScheduleCard(
    val team: TeamConfig,
    val featuredGame: GameInfo?,
    val upcomingGames: List<GameInfo> = emptyList(),
    val lastCompletedGame: GameInfo? = null,
    val teamRecord: String? = null
) {
    val effectiveStatus: GameStatus
        get() = featuredGame?.status ?: GameStatus.OFFSEASON
}

enum class FilterOption(val label: String) {
    ALL("All"),
    FOOTBALL("Football"),
    MENS_BASKETBALL("Men's Basketball"),
    WOMENS_BASKETBALL("Women's Basketball"),
    VOLLEYBALL("Volleyball"),
    PRO("Pro"),
    COLLEGE("College")
}
