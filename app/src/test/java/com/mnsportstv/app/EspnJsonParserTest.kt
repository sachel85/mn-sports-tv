package com.mnsportstv.app

import com.mnsportstv.app.data.EspnJsonParser
import com.mnsportstv.app.data.MinnesotaTeams
import com.mnsportstv.app.model.GameInfo
import com.mnsportstv.app.model.GameStatus
import com.mnsportstv.app.model.ScheduleWindow
import com.mnsportstv.app.model.TeamScheduleCard
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.ZoneId

class EspnJsonParserTest {

    @Test
    fun teamRoster_containsTwinsAndGophersAndExcludesStThomas() {
        val ids = MinnesotaTeams.all.map { it.id }
        assertEquals(8, ids.size)
        assertTrue(ids.contains("mn_twins"))
        assertTrue(ids.contains("mn_vikings"))
        assertTrue(ids.contains("mn_timberwolves"))
        assertTrue(ids.contains("mn_lynx"))
        assertTrue(ids.contains("gophers_fb"))
        assertTrue(ids.contains("gophers_mbb"))
        assertTrue(ids.contains("gophers_wbb"))
        assertTrue(ids.contains("gophers_vb"))
        assertFalse(ids.any { it.startsWith("tommies_") })
    }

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
    fun sortAndFilterByWindow_keepsLiveAndUpTo7CalendarDaysOut() {
        val vikings = MinnesotaTeams.all.first { it.id == "mn_vikings" }
        val wolves = MinnesotaTeams.all.first { it.id == "mn_timberwolves" }
        val gophersFb = MinnesotaTeams.all.first { it.id == "gophers_fb" }
        val twins = MinnesotaTeams.all.first { it.id == "mn_twins" }

        val centralZone = ZoneId.of("America/Chicago")
        // Sunday, Dec 13, 2026 at 12:00 PM Central
        val now = Instant.parse("2026-12-13T18:00:00Z")

        val liveNow = TeamScheduleCard(
            team = wolves,
            featuredGame = sampleGame("1", Instant.parse("2026-12-13T17:00:00Z"), GameStatus.LIVE, "ESPN")
        )
        // Sunday, Dec 20, 2026 at 7:20 PM Central (exactly 7 calendar days out -> INCLUDED)
        val vikingsNextSunday = TeamScheduleCard(
            team = vikings,
            featuredGame = sampleGame("2", Instant.parse("2026-12-21T01:20:00Z"), GameStatus.UPCOMING, "NBC")
        )
        // Saturday, Dec 26, 2026 at 6:30 PM Central (13 days out -> EXCLUDED from Next 7 Days)
        val gophersBowl = TeamScheduleCard(
            team = gophersFb,
            featuredGame = sampleGame("3", Instant.parse("2026-12-27T00:30:00Z"), GameStatus.UPCOMING, "ABC")
        )
        val twinsOffseason = TeamScheduleCard(team = twins, featuredGame = null)

        val sorted = EspnJsonParser.sortCards(listOf(twinsOffseason, gophersBowl, vikingsNextSunday, liveNow))
        assertEquals(listOf("mn_timberwolves", "mn_vikings", "gophers_fb", "mn_twins"), sorted.map { it.team.id })

        val next7 = EspnJsonParser.filterByWindow(sorted, ScheduleWindow.NEXT_7_DAYS, centralZone, now)
        assertEquals(listOf("mn_timberwolves", "mn_vikings"), next7.map { it.team.id })

        val allTeams = EspnJsonParser.filterByWindow(sorted, ScheduleWindow.ALL_TEAMS, centralZone, now)
        assertEquals(4, allTeams.size)
        assertNull(twinsOffseason.featuredGame)
    }

    private fun sampleGame(id: String, start: Instant, status: GameStatus, tv: String): GameInfo {
        return GameInfo(
            eventId = id,
            startTime = start,
            isTimeTbd = false,
            status = status,
            statusDetail = if (status == GameStatus.LIVE) "Q3 5:10" else "",
            isMinnesotaHome = true,
            minnesotaScore = if (status == GameStatus.LIVE) "78" else null,
            opponentName = "Opponent",
            opponentShortName = "Opp",
            opponentAbbreviation = "OPP",
            opponentScore = if (status == GameStatus.LIVE) "72" else null,
            opponentLogoUrl = null,
            tvChannel = tv,
            venueName = null
        )
    }
}
