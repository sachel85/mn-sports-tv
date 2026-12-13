package com.mnsportstv.app.data

import com.mnsportstv.app.model.Level
import com.mnsportstv.app.model.Sport
import com.mnsportstv.app.model.TeamConfig

object MinnesotaTeams {
    val all: List<TeamConfig> = listOf(
        // Pro Teams
        TeamConfig(
            id = "mn_vikings",
            displayName = "Minnesota Vikings",
            shortName = "Vikings",
            abbreviation = "MIN",
            leagueLabel = "NFL",
            sport = Sport.FOOTBALL,
            level = Level.PRO,
            espnSportPath = "football",
            espnLeaguePath = "nfl",
            espnTeamSlug = "min",
            espnNumericId = "16",
            primaryColorHex = 0xFF4F2683,
            accentColorHex = 0xFFFFC62F,
            logoUrl = "https://a.espncdn.com/i/teamlogos/nfl/500/min.png"
        ),
        TeamConfig(
            id = "mn_timberwolves",
            displayName = "Minnesota Timberwolves",
            shortName = "Timberwolves",
            abbreviation = "MIN",
            leagueLabel = "NBA",
            sport = Sport.MENS_BASKETBALL,
            level = Level.PRO,
            espnSportPath = "basketball",
            espnLeaguePath = "nba",
            espnTeamSlug = "min",
            espnNumericId = "16",
            primaryColorHex = 0xFF0C2340,
            accentColorHex = 0xFF78BE20,
            logoUrl = "https://a.espncdn.com/i/teamlogos/nba/500/min.png"
        ),
        TeamConfig(
            id = "mn_lynx",
            displayName = "Minnesota Lynx",
            shortName = "Lynx",
            abbreviation = "MIN",
            leagueLabel = "WNBA",
            sport = Sport.WOMENS_BASKETBALL,
            level = Level.PRO,
            espnSportPath = "basketball",
            espnLeaguePath = "wnba",
            espnTeamSlug = "min",
            espnNumericId = "8",
            primaryColorHex = 0xFF236192,
            accentColorHex = 0xFF78BE20,
            logoUrl = "https://a.espncdn.com/i/teamlogos/wnba/500/min.png"
        ),

        // University of Minnesota Golden Gophers (NCAA D1 - Big Ten)
        TeamConfig(
            id = "gophers_fb",
            displayName = "Golden Gophers Football",
            shortName = "Gophers FB",
            abbreviation = "MINN",
            leagueLabel = "NCAA FB",
            sport = Sport.FOOTBALL,
            level = Level.COLLEGE,
            espnSportPath = "football",
            espnLeaguePath = "college-football",
            espnTeamSlug = "135",
            espnNumericId = "135",
            primaryColorHex = 0xFF7A0019,
            accentColorHex = 0xFFFFCC33,
            logoUrl = "https://a.espncdn.com/i/teamlogos/ncaa/500/135.png"
        ),
        TeamConfig(
            id = "gophers_mbb",
            displayName = "Golden Gophers Men's Basketball",
            shortName = "Gophers MBB",
            abbreviation = "MINN",
            leagueLabel = "NCAA MBB",
            sport = Sport.MENS_BASKETBALL,
            level = Level.COLLEGE,
            espnSportPath = "basketball",
            espnLeaguePath = "mens-college-basketball",
            espnTeamSlug = "135",
            espnNumericId = "135",
            primaryColorHex = 0xFF7A0019,
            accentColorHex = 0xFFFFCC33,
            logoUrl = "https://a.espncdn.com/i/teamlogos/ncaa/500/135.png"
        ),
        TeamConfig(
            id = "gophers_wbb",
            displayName = "Golden Gophers Women's Basketball",
            shortName = "Gophers WBB",
            abbreviation = "MINN",
            leagueLabel = "NCAA WBB",
            sport = Sport.WOMENS_BASKETBALL,
            level = Level.COLLEGE,
            espnSportPath = "basketball",
            espnLeaguePath = "womens-college-basketball",
            espnTeamSlug = "135",
            espnNumericId = "135",
            primaryColorHex = 0xFF7A0019,
            accentColorHex = 0xFFFFCC33,
            logoUrl = "https://a.espncdn.com/i/teamlogos/ncaa/500/135.png"
        ),
        TeamConfig(
            id = "gophers_vb",
            displayName = "Golden Gophers Volleyball",
            shortName = "Gophers VB",
            abbreviation = "MINN",
            leagueLabel = "NCAA VB",
            sport = Sport.VOLLEYBALL,
            level = Level.COLLEGE,
            espnSportPath = "volleyball",
            espnLeaguePath = "womens-college-volleyball",
            espnTeamSlug = "135",
            espnNumericId = "135",
            primaryColorHex = 0xFF7A0019,
            accentColorHex = 0xFFFFCC33,
            logoUrl = "https://a.espncdn.com/i/teamlogos/ncaa/500/135.png"
        ),

        // University of St. Thomas Tommies (NCAA D1)
        TeamConfig(
            id = "tommies_fb",
            displayName = "St. Thomas Football",
            shortName = "Tommies FB",
            abbreviation = "STMN",
            leagueLabel = "NCAA FB",
            sport = Sport.FOOTBALL,
            level = Level.COLLEGE,
            espnSportPath = "football",
            espnLeaguePath = "college-football",
            espnTeamSlug = "2900",
            espnNumericId = "2900",
            primaryColorHex = 0xFF510C76,
            accentColorHex = 0xFFC4B5FD,
            logoUrl = "https://a.espncdn.com/i/teamlogos/ncaa/500/2900.png"
        ),
        TeamConfig(
            id = "tommies_mbb",
            displayName = "St. Thomas Men's Basketball",
            shortName = "Tommies MBB",
            abbreviation = "STMN",
            leagueLabel = "NCAA MBB",
            sport = Sport.MENS_BASKETBALL,
            level = Level.COLLEGE,
            espnSportPath = "basketball",
            espnLeaguePath = "mens-college-basketball",
            espnTeamSlug = "2900",
            espnNumericId = "2900",
            primaryColorHex = 0xFF510C76,
            accentColorHex = 0xFFC4B5FD,
            logoUrl = "https://a.espncdn.com/i/teamlogos/ncaa/500/2900.png"
        ),
        TeamConfig(
            id = "tommies_wbb",
            displayName = "St. Thomas Women's Basketball",
            shortName = "Tommies WBB",
            abbreviation = "STMN",
            leagueLabel = "NCAA WBB",
            sport = Sport.WOMENS_BASKETBALL,
            level = Level.COLLEGE,
            espnSportPath = "basketball",
            espnLeaguePath = "womens-college-basketball",
            espnTeamSlug = "2900",
            espnNumericId = "2900",
            primaryColorHex = 0xFF510C76,
            accentColorHex = 0xFFC4B5FD,
            logoUrl = "https://a.espncdn.com/i/teamlogos/ncaa/500/2900.png"
        ),
        TeamConfig(
            id = "tommies_vb",
            displayName = "St. Thomas Volleyball",
            shortName = "Tommies VB",
            abbreviation = "STMN",
            leagueLabel = "NCAA VB",
            sport = Sport.VOLLEYBALL,
            level = Level.COLLEGE,
            espnSportPath = "volleyball",
            espnLeaguePath = "womens-college-volleyball",
            espnTeamSlug = "2900",
            espnNumericId = "2900",
            primaryColorHex = 0xFF510C76,
            accentColorHex = 0xFFC4B5FD,
            logoUrl = "https://a.espncdn.com/i/teamlogos/ncaa/500/2900.png"
        )
    )
}
