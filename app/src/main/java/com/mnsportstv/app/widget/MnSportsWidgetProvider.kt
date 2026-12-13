package com.mnsportstv.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.view.View
import android.widget.RemoteViews
import com.mnsportstv.app.MainActivity
import com.mnsportstv.app.R
import com.mnsportstv.app.data.ScheduleCache
import com.mnsportstv.app.data.TimeFormatter
import com.mnsportstv.app.model.GameStatus
import com.mnsportstv.app.model.TeamScheduleCard

class MnSportsWidgetProvider : AppWidgetProvider() {

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        WidgetRefreshWorker.schedulePeriodic(context)
        WidgetRefreshWorker.enqueueImmediate(context)
    }

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        WidgetRefreshWorker.schedulePeriodic(context)
        for (widgetId in appWidgetIds) {
            updateSingleWidget(context, appWidgetManager, widgetId)
        }
        WidgetRefreshWorker.enqueueImmediate(context)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_REFRESH) {
            WidgetRefreshWorker.enqueueImmediate(context)
        }
    }

    companion object {
        const val ACTION_REFRESH = "com.mnsportstv.app.ACTION_REFRESH_WIDGET"

        private data class RowIds(
            val container: Int,
            val title: Int,
            val subtitle: Int,
            val tvBadge: Int
        )

        private val rowIds = listOf(
            RowIds(R.id.row_1, R.id.row_1_title, R.id.row_1_sub, R.id.row_1_tv),
            RowIds(R.id.row_2, R.id.row_2_title, R.id.row_2_sub, R.id.row_2_tv),
            RowIds(R.id.row_3, R.id.row_3_title, R.id.row_3_sub, R.id.row_3_tv),
            RowIds(R.id.row_4, R.id.row_4_title, R.id.row_4_sub, R.id.row_4_tv)
        )

        fun updateAllWidgets(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val component = ComponentName(context, MnSportsWidgetProvider::class.java)
            val ids = manager.getAppWidgetIds(component)
            if (ids.isEmpty()) return
            for (id in ids) {
                updateSingleWidget(context, manager, id)
            }
        }

        private fun updateSingleWidget(
            context: Context,
            manager: AppWidgetManager,
            widgetId: Int
        ) {
            val views = RemoteViews(context.packageName, R.layout.widget_mn_sports)

            // Tap anywhere on widget to open MN Sports TV
            val openAppIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val openAppPending = PendingIntent.getActivity(
                context,
                0,
                openAppIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, openAppPending)

            // Tap refresh button to fetch fresh scores/schedules
            val refreshIntent = Intent(context, MnSportsWidgetProvider::class.java).apply {
                action = ACTION_REFRESH
            }
            val refreshPending = PendingIntent.getBroadcast(
                context,
                1,
                refreshIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_refresh_btn, refreshPending)

            val snapshot = ScheduleCache(context).load()
            val allCards = snapshot?.cards.orEmpty()
            val weekCards = com.mnsportstv.app.data.EspnJsonParser.filterByWindow(
                allCards,
                com.mnsportstv.app.model.ScheduleWindow.NEXT_7_DAYS
            )
            val activeCards = (if (weekCards.isNotEmpty()) weekCards else allCards.filter { it.featuredGame != null })
                .take(rowIds.size)

            val liveCount = activeCards.count { it.effectiveStatus == GameStatus.LIVE }
            val headerTitle = if (liveCount > 0) {
                "★ MN SPORTS · $liveCount LIVE"
            } else {
                "★ MN SPORTS · NEXT UP"
            }
            views.setTextViewText(R.id.widget_title, headerTitle)

            val updatedLabel = snapshot?.let { TimeFormatter.formatLastUpdated(it.updatedAtEpochMs) }.orEmpty()
            views.setTextViewText(R.id.widget_updated, updatedLabel)

            if (activeCards.isEmpty()) {
                views.setViewVisibility(R.id.widget_empty_text, View.VISIBLE)
                rowIds.forEach { views.setViewVisibility(it.container, View.GONE) }
            } else {
                views.setViewVisibility(R.id.widget_empty_text, View.GONE)
                rowIds.forEachIndexed { index, ids ->
                    val card = activeCards.getOrNull(index)
                    if (card == null || card.featuredGame == null) {
                        views.setViewVisibility(ids.container, View.GONE)
                    } else {
                        bindRow(views, ids, card)
                    }
                }
            }

            manager.updateAppWidget(widgetId, views)
        }

        private fun bindRow(views: RemoteViews, ids: RowIds, card: TeamScheduleCard) {
            val game = card.featuredGame ?: return
            val isLive = game.status == GameStatus.LIVE

            views.setViewVisibility(ids.container, View.VISIBLE)
            views.setInt(
                ids.container,
                "setBackgroundResource",
                if (isLive) R.drawable.widget_live_row_bg else R.drawable.widget_row_bg
            )

            val titleText = if (isLive) {
                "● LIVE  ${card.team.shortName} ${game.matchupPrefix} ${game.opponentShortName}"
            } else {
                "${card.team.shortName} ${game.matchupPrefix} ${game.opponentShortName}"
            }

            val subtitleText = if (isLive) {
                val mn = game.minnesotaScore ?: "0"
                val opp = game.opponentScore ?: "0"
                val detail = game.statusDetail.ifBlank { "In Progress" }
                "${card.team.abbreviation} $mn - $opp ${game.opponentAbbreviation}  ·  $detail"
            } else {
                "${card.team.leagueLabel}  ·  ${TimeFormatter.formatGameDateTime(game.startTime, game.isTimeTbd)}"
            }

            views.setTextViewText(ids.title, titleText)
            views.setTextViewText(ids.subtitle, subtitleText)
            views.setTextViewText(ids.tvBadge, game.tvChannel ?: "TV TBD")
        }
    }
}
