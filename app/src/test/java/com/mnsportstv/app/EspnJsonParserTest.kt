package com.mnsportstv.app

import com.mnsportstv.app.data.EspnJsonParser
import com.mnsportstv.app.data.MinnesotaTeams
import com.mnsportstv.app.model.FilterOption
import com.mnsportstv.app.model.GameInfo
import com.mnsportstv.app.model.GameStatus
import com.mnsportstv.app.model.TeamScheduleCard
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant

class EspnJsonParserTest {

    @Test
    fun parseTeamSchedule_selectsNextUpcomingAndTvChannel() {
        val vikings = MinnesotaTeams.all.first { it.id == "mn_vikings" }
        val json = """
        {
          "team": { "recordSummary": "10-4" },
          "events": [
            {
              "id": "1001",
              "date": "2026-12-11T01:15Z",
              "competitions": [{
                "date": "2026-12-11T01:15Z",
                "timeValid": true,
                "status": { "type": { "state": "post", "shortDetail": "Final" } },
                "broadcasts": [{ "market": { "type": "National" }, "media": { "shortName": "Prime Video" } }],
                "competitors": [
                  { "id": "16", "homeAway": "away", "score": { "displayValue": "27" }, "team": { "id": "16", "abbreviation": "MIN", "displayName": "Minnesota Vikings" } },
                  { "id": "17", "homeAway": "home", "score": { "displayValue": "20" }, "team": { "id": "17", "abbreviation": "NE", "displayName": "New England Patriots", "shortDisplayName": "Patriots" } }
                ]
              }]
            },
            {
              "id": "1002",
              "date": "2026-12-21T01:20Z",
              "competitions": [{
                "date": "2026-12-21T01:20Z",
                "timeValid": true,
                "status": { "type": { "state": "pre", "shortDetail": "12/20 - 8:20 PM EST" } },
                "broadcasts": [{ "market": { "type": "National" }, "media": { "shortName": "NBC" } }],
                "competitors": [
                  { "id": "16", "homeAway": "home", "team": { "id": "16", "abbreviation": "MIN", "displayName": "Minnesota Vikings" } },
                  { "id": "8", "homeAway": "away", "team": { "id": "8", "abbreviation": "DET", "displayName": "Detroit Lions", "shortDisplayName": "Lions" } }
                ]
              }]
            }
          ]
        }
        """.trimIndent()

        val card = EspnJsonParser.parseTeamSchedule(vikings, json, Instant.parse("2026-12-13T17:00:00Z"))
        assertEquals("10-4", card.teamRecord)
        assertNotNull(card.featuredGame)
        assertEquals("1002", card.featuredGame!!.eventId)
        assertEquals(GameStatus.UPCOMING, card.featuredGame!!.status)
        assertEquals("Detroit Lions", card.featuredGame!!.opponentName)
        assertEquals("vs", card.featuredGame!!.matchupPrefix)
        assertEquals("NBC", card.featuredGame!!.tvChannel)
        assertNotNull(card.lastCompletedGame)
        assertEquals("27", card.lastCompletedGame!!.minnesotaScore)
        assertEquals("20", card.lastCompletedGame!!.opponentScore)
    }

    @Test
    fun extractBestBroadcast_prioritizesMinnesotaMarketOverOpponentLocal() {
        val wolves = MinnesotaTeams.all.first { it.id == "mn_timberwolves" }
        val json = """
        {
          "events": [{
            "id": "2001",
            "date": "2026-12-15T02:00Z",
            "competitions": [{
              "date": "2026-12-15T02:00Z",
              "timeValid": true,
              "status": { "type": { "state": "pre", "shortDetail": "12/14 - 9:00 PM EST" } },
              "broadcasts": [
                { "market": { "type": "Home" }, "media": { "shortName": "KJZZ-TV" } },
                { "market": { "type": "Home" }, "media": { "shortName": "Jazz+" } },
                { "market": { "type": "Away" }, "media": { "shortName": "DAZN MIN" } }
              ],
              "competitors": [
                { "id": "26", "homeAway": "home", "team": { "id": "26", "abbreviation": "UTAH", "displayName": "Utah Jazz", "shortDisplayName": "Jazz" } },
                { "id": "16", "homeAway": "away", "team": { "id": "16", "abbreviation": "MIN", "displayName": "Minnesota Timberwolves" } }
              ]
            }]
          }]
        }
        """.trimIndent()

        val card = EspnJsonParser.parseTeamSchedule(wolves, json, Instant.parse("2026-12-13T17:00:00Z"))
        assertEquals("@", card.featuredGame!!.matchupPrefix)
        assertEquals("DAZN MIN", card.featuredGame!!.tvChannel)
    }

    @Test
    fun parseLiveSummary_extractsLiveScoreClockPeriodsAndChannel() {
        val gophersMbb = MinnesotaTeams.all.first { it.id == "gophers_mbb" }
        val summaryJson = """
        {
          "header": {
            "competitions": [{
              "status": {
                "type": {
                  "state": "in",
                  "shortDetail": "8:42 - 2nd"
                }
              },
              "broadcasts": [
                { "isNational": true, "market": { "type": "National" }, "media": { "shortName": "BTN" } }
              ],
              "competitors": [
                {
                  "id": "135",
                  "homeAway": "home",
                  "score": "64",
                  "linescores": [{ "displayValue": "35" }, { "displayValue": "29" }],
                  "team": { "id": "135", "abbreviation": "MINN" }
                },
                {
                  "id": "275",
                  "homeAway": "away",
                  "score": "58",
                  "linescores": [{ "displayValue": "31" }, { "displayValue": "27" }],
                  "team": { "id": "275", "abbreviation": "WIS" }
                }
              ]
            }]
          }
        }
        """.trimIndent()

        val patch = EspnJsonParser.parseLiveSummary(gophersMbb, summaryJson)
        assertNotNull(patch)
        assertEquals(GameStatus.LIVE, patch!!.status)
        assertEquals("8:42 - 2nd", patch.statusDetail)
        assertEquals("64", patch.minnesotaScore)
        assertEquals("58", patch.opponentScore)
        assertEquals("BTN", patch.tvChannel)
        assertEquals(listOf("35-31", "29-27"), patch.periodScores)
    }

    @Test
    fun sortAndFilterCards_pinsLiveFirstThenChronologicalThenOffseason() {
        val vikings = MinnesotaTeams.all.first { it.id == "mn_vikings" }
        val wolves = MinnesotaTeams.all.first { it.id == "mn_timberwolves" }
        val gophersVb = MinnesotaTeams.all.first { it.id == "gophers_vb" }
        val lynx = MinnesotaTeams.all.first { it.id == "mn_lynx" }

        val upcomingLate = TeamScheduleCard(
            team = vikings,
            featuredGame = GameInfo(
                eventId = "1",
                startTime = Instant.parse("2026-12-21T01:20:00Z"),
                isTimeTbd = false,
                status = GameStatus.UPCOMING,
                statusDetail = "",
                isMinnesotaHome = true,
                minnesotaScore = null,
                opponentName = "Detroit Lions",
                opponentShortName = "Lions",
                opponentAbbreviation = "DET",
                opponentScore = null,
                opponentLogoUrl = null,
                tvChannel = "NBC",
                venueName = null
            )
        )
        val liveNow = TeamScheduleCard(
            team = wolves,
            featuredGame = GameInfo(
                eventId = "2",
                startTime = Instant.parse("2026-12-13T17:00:00Z"),
                isTimeTbd = false,
                status = GameStatus.LIVE,
                statusDetail = "Q3 5:10",
                isMinnesotaHome = true,
                minnesotaScore = "78",
                opponentName = "LA Lakers",
                opponentShortName = "Lakers",
                opponentAbbreviation = "LAL",
                opponentScore = "72",
                opponentLogoUrl = null,
                tvChannel = "ESPN",
                venueName = null
            )
        )
        val offseason = TeamScheduleCard(team = lynx, featuredGame = null)
        val upcomingSoon = TeamScheduleCard(
            team = gophersVb,
            featuredGame = GameInfo(
                eventId = "3",
                startTime = Instant.parse("2026-12-14T23:00:00Z"),
                isTimeTbd = false,
                status = GameStatus.UPCOMING,
                statusDetail = "",
                isMinnesotaHome = true,
                minnesotaScore = null,
                opponentName = "Nebraska",
                opponentShortName = "Nebraska",
                opponentAbbreviation = "NEB",
                opponentScore = null,
                opponentLogoUrl = null,
                tvChannel = "BTN",
                venueName = null
            )
        )

        val sorted = EspnJsonParser.sortCards(listOf(offseason, upcomingLate, upcomingSoon, liveNow))
        assertEquals(listOf("mn_timberwolves", "gophers_vb", "mn_vikings", "mn_lynx"), sorted.map { it.team.id })

        val volleyballOnly = EspnJsonParser.filterCards(sorted, FilterOption.VOLLEYBALL)
        assertEquals(1, volleyballOnly.size)
        assertEquals("gophers_vb", volleyballOnly.first().team.id)

        val proOnly = EspnJsonParser.filterCards(sorted, FilterOption.PRO)
        assertEquals(3, proOnly.size)
        assertTrue(proOnly.all { it.team.id in setOf("mn_timberwolves", "mn_vikings", "mn_lynx") })

        assertNull(offseason.featuredGame)
    }
}
