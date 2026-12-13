package com.mnsportstv.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.mnsportstv.app.data.EspnJsonParser
import com.mnsportstv.app.data.SportsRepository
import com.mnsportstv.app.model.GameStatus
import com.mnsportstv.app.model.ScheduleWindow
import com.mnsportstv.app.model.TeamScheduleCard
import com.mnsportstv.app.widget.MnSportsWidgetProvider
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class SportsUiState(
    val allCards: List<TeamScheduleCard> = emptyList(),
    val scheduleWindow: ScheduleWindow = ScheduleWindow.NEXT_7_DAYS,
    val selectedTeamDetail: TeamScheduleCard? = null,
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val lastUpdatedEpochMs: Long = 0L,
    val errorMessage: String? = null
) {
    val visibleCards: List<TeamScheduleCard>
        get() = EspnJsonParser.filterByWindow(allCards, scheduleWindow)

    val liveCount: Int
        get() = allCards.count { it.effectiveStatus == GameStatus.LIVE }
}

class SportsViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = SportsRepository(application.applicationContext)

    private val _uiState = MutableStateFlow(SportsUiState())
    val uiState: StateFlow<SportsUiState> = _uiState.asStateFlow()

    init {
        loadCachedFirstThenRefresh()
        startAutoRefreshLoop()
    }

    private fun loadCachedFirstThenRefresh() {
        val cached = repository.loadCached()
        if (cached != null && cached.cards.isNotEmpty()) {
            _uiState.update {
                it.copy(
                    allCards = cached.cards,
                    lastUpdatedEpochMs = cached.updatedAtEpochMs,
                    isLoading = false
                )
            }
        }
        refreshNow()
    }

    fun refreshNow() {
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true, errorMessage = null) }
            try {
                val snapshot = repository.refreshFromNetwork()
                _uiState.update { state ->
                    val updatedDetail = state.selectedTeamDetail?.let { prev ->
                        snapshot.cards.firstOrNull { it.team.id == prev.team.id }
                    }
                    state.copy(
                        allCards = snapshot.cards,
                        selectedTeamDetail = updatedDetail,
                        lastUpdatedEpochMs = snapshot.updatedAtEpochMs,
                        isLoading = false,
                        isRefreshing = false,
                        errorMessage = if (snapshot.cards.all { it.featuredGame == null && it.lastCompletedGame == null }) {
                            "Unable to reach live schedules. Check TV internet connection."
                        } else {
                            null
                        }
                    )
                }
                MnSportsWidgetProvider.updateAllWidgets(getApplication())
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isRefreshing = false,
                        errorMessage = "Could not refresh schedules. Showing cached data."
                    )
                }
            }
        }
    }

    fun toggleScheduleWindow() {
        _uiState.update { state ->
            val next = if (state.scheduleWindow == ScheduleWindow.NEXT_7_DAYS) {
                ScheduleWindow.ALL_TEAMS
            } else {
                ScheduleWindow.NEXT_7_DAYS
            }
            state.copy(scheduleWindow = next)
        }
    }

    fun openTeamDetail(card: TeamScheduleCard) {
        _uiState.update { it.copy(selectedTeamDetail = card) }
    }

    fun closeTeamDetail() {
        _uiState.update { it.copy(selectedTeamDetail = null) }
    }

    private fun startAutoRefreshLoop() {
        viewModelScope.launch {
            while (isActive) {
                val intervalMs = if (_uiState.value.liveCount > 0) 30_000L else 5 * 60_000L
                delay(intervalMs)
                refreshNow()
            }
        }
    }
}
