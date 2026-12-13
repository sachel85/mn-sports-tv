package com.mnsportstv.app.data

import com.mnsportstv.app.model.Level
import com.mnsportstv.app.model.Sport
import com.mnsportstv.app.model.TeamConfig

object MinnesotaTeams {
    val all: List<TeamConfig> = listOf(
        // Minnesota Pro Teams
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
        TeamConfig(
            id = "mn_twins",
            displayName = "Minnesota Twins",
            shortName = "Twins",
            abbreviation = "MIN",
            leagueLabel = "MLB",
            sport = Sport.BASEBALL,
            level = Level.PRO,
            espnSportPath = "baseball",
            espnLeaguePath = "mlb",
            espnTeamSlug = "min",
            espnNumericId = "9",
            primaryColorHex = 0xFF002B5C,
            accentColorHex = 0xFFD31145,
            logoUrl = "https://a.espncdn.com/i/teamlogos/mlb/500/min.png"
        ),

        // University of Minnesota Golden Gophers (NCAA D1)
        TeamConfig(
            id = "gophers_fb",
            displayName = "Gophers Football",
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
            displayName = "Gophers M. Basketball",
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
            displayName = "Gophers W. Basketball",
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
            displayName = "Gophers Volleyball",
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
        )
    )
}
