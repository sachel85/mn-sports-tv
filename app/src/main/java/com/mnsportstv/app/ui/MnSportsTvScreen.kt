package com.mnsportstv.app.ui

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.mnsportstv.app.data.TimeFormatter
import com.mnsportstv.app.model.FilterOption
import com.mnsportstv.app.model.GameInfo
import com.mnsportstv.app.model.GameStatus
import com.mnsportstv.app.model.TeamConfig
import com.mnsportstv.app.model.TeamScheduleCard

@Composable
fun MnSportsTvApp(viewModel: SportsViewModel) {
    val state by viewModel.uiState.collectAsState()

    MnSportsTvTheme {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(MnColors.Background)
        ) {
            val isTvLayout = maxWidth >= 720.dp
            val horizontalPad = if (isTvLayout) 36.dp else 16.dp
            val verticalPad = if (isTvLayout) 24.dp else 16.dp

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = horizontalPad, vertical = verticalPad)
            ) {
                TopHeaderBar(
                    liveCount = state.liveCount,
                    lastUpdatedEpochMs = state.lastUpdatedEpochMs,
                    isRefreshing = state.isRefreshing,
                    onRefresh = { viewModel.refreshNow() },
                    isTvLayout = isTvLayout
                )

                Spacer(modifier = Modifier.height(14.dp))

                FilterBar(
                    selected = state.selectedFilter,
                    onSelect = { viewModel.selectFilter(it) }
                )

                if (state.errorMessage != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = state.errorMessage!!,
                        color = MnColors.FocusGold,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                when {
                    state.isLoading && state.allCards.isEmpty() -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator(color = MnColors.FocusGold)
                                Spacer(modifier = Modifier.height(14.dp))
                                Text(
                                    text = "Loading Minnesota Sports schedules...",
                                    color = MnColors.TextSecondary,
                                    fontSize = 16.sp
                                )
                            }
                        }
                    }

                    state.visibleCards.isEmpty() -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No teams match this filter.",
                                color = MnColors.TextSecondary,
                                fontSize = 18.sp
                            )
                        }
                    }

                    else -> {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(if (isTvLayout) 2 else 1),
                            horizontalArrangement = Arrangement.spacedBy(18.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            contentPadding = PaddingValues(bottom = 24.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(state.visibleCards, key = { it.team.id }) { card ->
                                TeamGameCard(
                                    card = card,
                                    onClick = { viewModel.openTeamDetail(card) }
                                )
                            }
                        }
                    }
                }
            }

            state.selectedTeamDetail?.let { detailCard ->
                TeamScheduleDialog(
                    card = detailCard,
                    onDismiss = { viewModel.closeTeamDetail() }
                )
            }
        }
    }
}

@Composable
private fun TopHeaderBar(
    liveCount: Int,
    lastUpdatedEpochMs: Long,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    isTvLayout: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF4F2683)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = null,
                    tint = MnColors.FocusGold,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "MINNESOTA SPORTS",
                    color = MnColors.TextPrimary,
                    fontSize = if (isTvLayout) 24.sp else 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "Football · Basketball · Volleyball",
                    color = MnColors.TextSecondary,
                    fontSize = if (isTvLayout) 13.sp else 12.sp
                )
            }

            if (liveCount > 0) {
                Spacer(modifier = Modifier.width(16.dp))
                LiveStatusPill(text = "$liveCount LIVE")
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            val updated = TimeFormatter.formatLastUpdated(lastUpdatedEpochMs)
            if (updated.isNotEmpty() && isTvLayout) {
                Text(
                    text = "Updated $updated",
                    color = MnColors.TextMuted,
                    fontSize = 13.sp
                )
                Spacer(modifier = Modifier.width(14.dp))
            }

            TvFocusableButton(
                label = if (isRefreshing) "Updating..." else "Refresh",
                icon = Icons.Rounded.Refresh,
                onClick = onRefresh
            )
        }
    }
}

@Composable
private fun FilterBar(
    selected: FilterOption,
    onSelect: (FilterOption) -> Unit
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        items(FilterOption.entries) { option ->
            var isFocused by remember { mutableStateOf(false) }
            val isSelected = option == selected
            val bgColor = when {
                isSelected -> MnColors.FocusGold
                isFocused -> MnColors.SurfaceFocused
                else -> MnColors.Surface
            }
            val textColor = if (isSelected) Color(0xFF090E1A) else MnColors.TextPrimary
            val borderColor = when {
                isFocused -> Color.White
                isSelected -> MnColors.FocusGold
                else -> MnColors.BorderSubtle
            }

            Box(
                modifier = Modifier
                    .onFocusChanged { isFocused = it.isFocused }
                    .scale(if (isFocused) 1.05f else 1f)
                    .clip(RoundedCornerShape(24.dp))
                    .background(bgColor)
                    .border(
                        width = if (isFocused) 2.dp else 1.dp,
                        color = borderColor,
                        shape = RoundedCornerShape(24.dp)
                    )
                    .clickable { onSelect(option) }
                    .focusable()
                    .padding(horizontal = 16.dp, vertical = 9.dp)
            ) {
                Text(
                    text = option.label,
                    color = textColor,
                    fontSize = 14.sp,
                    fontWeight = if (isSelected || isFocused) FontWeight.Bold else FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun TeamGameCard(
    card: TeamScheduleCard,
    onClick: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.02f else 1f,
        label = "cardScale"
    )
    val game = card.featuredGame
    val isLive = game?.status == GameStatus.LIVE
    val isOffseason = game == null

    val cardBg = when {
        isFocused -> MnColors.SurfaceFocused
        isOffseason -> MnColors.SurfaceMuted
        else -> MnColors.Surface
    }
    val borderColor = when {
        isFocused -> MnColors.FocusGold
        isLive -> MnColors.LiveRed
        else -> MnColors.BorderSubtle
    }
    val borderWidth = when {
        isFocused -> 2.5.dp
        isLive -> 1.5.dp
        else -> 1.dp
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = cardBg,
        border = BorderStroke(borderWidth, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .onFocusChanged { isFocused = it.isFocused }
            .clickable { onClick() }
            .focusable()
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            // Left Minnesota Team Color Accent Strip
            Box(
                modifier = Modifier
                    .width(7.dp)
                    .height(176.dp)
                    .background(Color(card.team.primaryColorHex))
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Header Row: Team logo + name + league pill + LIVE/Status indicator
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        TeamLogoBadge(team = card.team)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = card.team.displayName,
                                color = if (isOffseason) MnColors.TextSecondary else MnColors.TextPrimary,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "${card.team.leagueLabel} · ${card.team.level.displayName}",
                                    color = MnColors.TextSecondary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                if (!card.teamRecord.isNullOrBlank()) {
                                    Text(
                                        text = " · ${card.teamRecord}",
                                        color = MnColors.TextMuted,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    when {
                        isLive -> LiveStatusPill(text = "LIVE")
                        game != null -> {
                            val countdown = TimeFormatter.formatRelativeCountdown(
                                game.startTime,
                                game.isTimeTbd
                            )
                            if (countdown != null) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(0xFF1E293B))
                                        .padding(horizontal = 9.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = countdown,
                                        color = MnColors.FocusGold,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                        else -> {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF1E293B))
                                    .padding(horizontal = 9.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "OFFSEASON",
                                    color = MnColors.TextMuted,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Body Row: LIVE SCOREBOARD vs NEXT UPCOMING vs OFFSEASON
                when {
                    game != null && isLive -> {
                        LiveScoreSection(team = card.team, game = game)
                    }
                    game != null -> {
                        UpcomingGameSection(game = game)
                    }
                    else -> {
                        OffseasonSection(lastGame = card.lastCompletedGame)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Footer Row: Prominent TV Channel Badge + schedule hint
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    if (game != null) {
                        TvChannelBadge(channel = game.tvChannel)
                    } else {
                        Text(
                            text = "No upcoming broadcast listed",
                            color = MnColors.TextMuted,
                            fontSize = 12.sp
                        )
                    }

                    if (card.upcomingGames.size > 1) {
                        Text(
                            text = if (isFocused) "OK for full schedule ›" else "${card.upcomingGames.size} upcoming ›",
                            color = if (isFocused) MnColors.FocusGold else MnColors.TextMuted,
                            fontSize = 12.sp,
                            fontWeight = if (isFocused) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LiveScoreSection(team: TeamConfig, game: GameInfo) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF1F1420))
            .border(1.dp, Color(0xFF6B1E28), RoundedCornerShape(12.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = team.abbreviation,
                    color = MnColors.FocusGold,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = game.minnesotaScore ?: "0",
                    color = MnColors.TextPrimary,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "  —  ",
                    color = MnColors.TextMuted,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = game.opponentScore ?: "0",
                    color = MnColors.TextPrimary,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = game.opponentAbbreviation,
                    color = MnColors.TextSecondary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Text(
                text = game.statusDetail.ifBlank { "In Progress" },
                color = Color(0xFFFCA5A5),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }

        if (game.periodScores.isNotEmpty()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "By period: ${game.periodScores.joinToString(" · ")}",
                color = MnColors.TextSecondary,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun UpcomingGameSection(game: GameInfo) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "${game.matchupPrefix} ${game.opponentName}",
                color = MnColors.TextPrimary,
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Rounded.Schedule,
                contentDescription = null,
                tint = MnColors.FocusGold,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = TimeFormatter.formatGameDateTime(game.startTime, game.isTimeTbd),
                color = Color(0xFFE2E8F0),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun OffseasonSection(lastGame: GameInfo?) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "No upcoming games scheduled",
            color = MnColors.TextSecondary,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium
        )
        if (lastGame != null) {
            Spacer(modifier = Modifier.height(4.dp))
            val scorePart = if (lastGame.minnesotaScore != null && lastGame.opponentScore != null) {
                "${lastGame.minnesotaScore}-${lastGame.opponentScore}"
            } else {
                ""
            }
            Text(
                text = "Last: ${lastGame.matchupPrefix} ${lastGame.opponentShortName} $scorePart (${lastGame.statusDetail})",
                color = MnColors.TextMuted,
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun TvChannelBadge(channel: String?) {
    val hasChannel = !channel.isNullOrBlank()
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (hasChannel) MnColors.TvBadgeBg else Color(0xFF1E293B))
            .border(
                width = 1.dp,
                color = if (hasChannel) MnColors.TvBadgeBorder else MnColors.BorderSubtle,
                shape = RoundedCornerShape(8.dp)
            )
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.Tv,
            contentDescription = "TV Channel",
            tint = if (hasChannel) MnColors.TvBadgeBorder else MnColors.TextMuted,
            modifier = Modifier.size(15.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = channel ?: "TV TBD",
            color = if (hasChannel) MnColors.TvBadgeText else MnColors.TextMuted,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun LiveStatusPill(text: String) {
    val transition = rememberInfiniteTransition(label = "livePulse")
    val dotAlpha by transition.animateFloat(
        initialValue = 1f,
        targetValue = 0.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(750),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(MnColors.LiveRedBg)
            .border(1.dp, MnColors.LiveRed, RoundedCornerShape(999.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .alpha(dotAlpha)
                .clip(CircleShape)
                .background(MnColors.LiveRed)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = text,
            color = Color(0xFFFECACA),
            fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.8.sp
        )
    }
}

@Composable
private fun TeamLogoBadge(team: TeamConfig) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(Color(team.primaryColorHex).copy(alpha = 0.25f))
            .border(1.dp, Color(team.primaryColorHex).copy(alpha = 0.7f), RoundedCornerShape(10.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = team.abbreviation,
            color = MnColors.TextPrimary,
            fontSize = 11.sp,
            fontWeight = FontWeight.ExtraBold
        )
        AsyncImage(
            model = team.logoUrl,
            contentDescription = team.displayName,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .size(34.dp)
                .padding(2.dp)
        )
    }
}

@Composable
private fun TvFocusableButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .onFocusChanged { isFocused = it.isFocused }
            .scale(if (isFocused) 1.05f else 1f)
            .clip(RoundedCornerShape(10.dp))
            .background(if (isFocused) MnColors.FocusGold else MnColors.Surface)
            .border(
                width = if (isFocused) 2.dp else 1.dp,
                color = if (isFocused) Color.White else MnColors.BorderSubtle,
                shape = RoundedCornerShape(10.dp)
            )
            .clickable { onClick() }
            .focusable()
            .padding(horizontal = 14.dp, vertical = 9.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (isFocused) Color(0xFF090E1A) else MnColors.TextPrimary,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            color = if (isFocused) Color(0xFF090E1A) else MnColors.TextPrimary,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun TeamScheduleDialog(
    card: TeamScheduleCard,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MnColors.Surface,
            border = BorderStroke(2.dp, MnColors.FocusGold),
            modifier = Modifier
                .fillMaxWidth(0.75f)
                .padding(24.dp)
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TeamLogoBadge(team = card.team)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = card.team.displayName,
                                color = MnColors.TextPrimary,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${card.team.leagueLabel} · Upcoming Schedule",
                                color = MnColors.TextSecondary,
                                fontSize = 14.sp
                            )
                        }
                    }

                    TvFocusableButton(
                        label = "Close",
                        icon = Icons.Rounded.Close,
                        onClick = onDismiss
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = MnColors.BorderSubtle)
                Spacer(modifier = Modifier.height(12.dp))

                val gamesToShow = buildList {
                    if (card.featuredGame?.status == GameStatus.LIVE) {
                        add(card.featuredGame)
                    }
                    addAll(card.upcomingGames.filter { it.eventId != card.featuredGame?.eventId || it.status != GameStatus.LIVE })
                }.distinctBy { it.eventId }

                if (gamesToShow.isEmpty()) {
                    Text(
                        text = "No upcoming games are currently scheduled for this team.",
                        color = MnColors.TextSecondary,
                        fontSize = 16.sp,
                        modifier = Modifier.padding(vertical = 20.dp)
                    )
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(gamesToShow, key = { it.eventId }) { g ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MnColors.SurfaceMuted)
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${g.matchupPrefix} ${g.opponentName}",
                                        color = MnColors.TextPrimary,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = if (g.status == GameStatus.LIVE) {
                                            "LIVE: ${card.team.abbreviation} ${g.minnesotaScore ?: "0"} - ${g.opponentScore ?: "0"} ${g.opponentAbbreviation} (${g.statusDetail})"
                                        } else {
                                            TimeFormatter.formatGameDateTime(g.startTime, g.isTimeTbd)
                                        },
                                        color = if (g.status == GameStatus.LIVE) Color(0xFFFCA5A5) else MnColors.TextSecondary,
                                        fontSize = 14.sp
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                TvChannelBadge(channel = g.tvChannel)
                            }
                        }
                    }
                }
            }
        }
    }
}
