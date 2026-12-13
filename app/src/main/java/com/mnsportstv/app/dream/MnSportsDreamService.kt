package com.mnsportstv.app.dream

import android.graphics.Color
import android.service.dreams.DreamService
import android.view.LayoutInflater
import android.widget.LinearLayout
import android.widget.TextView
import com.mnsportstv.app.R
import com.mnsportstv.app.data.SportsRepository
import com.mnsportstv.app.data.TimeFormatter
import com.mnsportstv.app.model.GameStatus
import com.mnsportstv.app.model.TeamScheduleCard
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Google TV / Android TV Ambient Screensaver ("MN Sports Live Board").
 * Selectable in Google TV Settings -> System -> Ambient Mode / Screen Saver
 * so the TV shows live scores, upcoming game times, and TV channels while idle.
 */
class MnSportsDreamService : DreamService() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private lateinit var repository: SportsRepository

    private var rowsContainer: LinearLayout? = null
    private var subtitleView: TextView? = null
    private var footerView: TextView? = null
    private var rootView: LinearLayout? = null
    private var shiftStep = 0

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        isInteractive = false
        isFullscreen = true
        setContentView(R.layout.dream_mn_sports)

        repository = SportsRepository(applicationContext)
        rootView = findViewById(R.id.dream_root)
        rowsContainer = findViewById(R.id.dream_rows_container)
        subtitleView = findViewById(R.id.dream_subtitle)
        footerView = findViewById(R.id.dream_footer)
    }

    override fun onDreamingStarted() {
        super.onDreamingStarted()

        // Render cached snapshot immediately
        repository.loadCached()?.let { cached ->
            renderSnapshot(cached.cards, cached.updatedAtEpochMs)
        }

        // Refresh live data every 60 seconds while screensaver is active
        scope.launch {
            while (isActive) {
                val snapshot = withContext(Dispatchers.IO) {
                    runCatching { repository.refreshFromNetwork() }.getOrNull()
                }
                if (snapshot != null) {
                    renderSnapshot(snapshot.cards, snapshot.updatedAtEpochMs)
                }
                applySubtleBurnInShift()
                delay(60_000L)
            }
        }
    }

    override fun onDreamingStopped() {
        super.onDreamingStopped()
        scope.cancel()
    }

    private fun renderSnapshot(cards: List<TeamScheduleCard>, updatedAtEpochMs: Long) {
        val container = rowsContainer ?: return
        container.removeAllViews()

        val weekCards = com.mnsportstv.app.data.EspnJsonParser.filterByWindow(
            cards,
            com.mnsportstv.app.model.ScheduleWindow.NEXT_7_DAYS
        )
        val activeCards = (if (weekCards.isNotEmpty()) weekCards else cards.filter { it.featuredGame != null })
            .take(6)
        val liveCount = activeCards.count { it.effectiveStatus == GameStatus.LIVE }

        subtitleView?.text = if (liveCount > 0) {
            "● $liveCount LIVE NOW  ·  Next 7 Days  ·  Football · Basketball · Baseball · Volleyball"
        } else {
            "Next 7 Days & TV Channels  ·  Football · Basketball · Baseball · Volleyball"
        }

        val inflater = LayoutInflater.from(this)
        for (card in activeCards) {
            val game = card.featuredGame ?: continue
            val isLive = game.status == GameStatus.LIVE
            val row = inflater.inflate(R.layout.dream_game_row, container, false)

            val rowRoot = row.findViewById<LinearLayout>(R.id.dream_row_root)
            val teamTv = row.findViewById<TextView>(R.id.dream_row_team)
            val leagueTv = row.findViewById<TextView>(R.id.dream_row_league)
            val primaryStatusTv = row.findViewById<TextView>(R.id.dream_row_status_primary)
            val secondaryStatusTv = row.findViewById<TextView>(R.id.dream_row_status_secondary)
            val channelTv = row.findViewById<TextView>(R.id.dream_row_tv)

            rowRoot.setBackgroundResource(
                if (isLive) R.drawable.widget_live_row_bg else R.drawable.widget_row_bg
            )

            teamTv.text = "${card.team.shortName} ${game.matchupPrefix} ${game.opponentName}"
            leagueTv.text = "${card.team.leagueLabel} · ${card.team.level.displayName}"

            if (isLive) {
                val mn = game.minnesotaScore ?: "0"
                val opp = game.opponentScore ?: "0"
                primaryStatusTv.text = "● LIVE  ${card.team.abbreviation} $mn — $opp ${game.opponentAbbreviation}"
                primaryStatusTv.setTextColor(Color.parseColor("#FCA5A5"))
                secondaryStatusTv.text = game.statusDetail.ifBlank { "In Progress" }
            } else {
                primaryStatusTv.text = TimeFormatter.formatGameDateTime(game.startTime, game.isTimeTbd)
                primaryStatusTv.setTextColor(Color.parseColor("#F8FAFC"))
                secondaryStatusTv.text = TimeFormatter.formatRelativeCountdown(game.startTime, game.isTimeTbd)
                    ?: "Upcoming"
            }

            channelTv.text = game.tvChannel ?: "TV TBD"
            container.addView(row)
        }

        val updatedStr = TimeFormatter.formatLastUpdated(updatedAtEpochMs)
        footerView?.text = if (updatedStr.isNotEmpty()) {
            "MN Sports TV  ·  Updated $updatedStr  ·  Press any button to exit"
        } else {
            "MN Sports TV  ·  Press any button to exit"
        }
    }

    private fun applySubtleBurnInShift() {
        val root = rootView ?: return
        shiftStep = (shiftStep + 1) % 4
        val density = resources.displayMetrics.density
        val baseH = (48 * density).toInt()
        val baseV = (36 * density).toInt()
        val delta = ((shiftStep - 1) * 4 * density).toInt()
        root.setPadding(baseH + delta, baseV + delta, baseH - delta, baseV - delta)
    }
}
