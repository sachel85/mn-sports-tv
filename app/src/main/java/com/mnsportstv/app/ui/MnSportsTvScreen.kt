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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.mnsportstv.app.R
import com.mnsportstv.app.data.TimeFormatter
import com.mnsportstv.app.model.GameInfo
import com.mnsportstv.app.model.GameStatus
import com.mnsportstv.app.model.ScheduleWindow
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
            val horizontalPad = if (isTvLayout) 28.dp else 14.dp
            val verticalPad = if (isTvLayout) 18.dp else 14.dp

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = horizontalPad, vertical = verticalPad)
            ) {
                TopHeaderBar(
                    liveCount = state.liveCount,
                    scheduleWindow = state.scheduleWindow,
                    lastUpdatedEpochMs = state.lastUpdatedEpochMs,
                    isRefreshing = state.isRefreshing,
                    onToggleWindow = { viewModel.toggleScheduleWindow() },
                    onRefresh = { viewModel.refreshNow() },
                    isTvLayout = isTvLayout
                )

                if (state.errorMessage != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = state.errorMessage!!,
                        color = MnColors.FocusGold,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                when {
                    state.isLoading && state.allCards.isEmpty() -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator(color = MnColors.FocusGold)
                                Spacer(modifier = Modifier.height(12.dp))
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
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "No Minnesota games scheduled in the next 7 days.",
                                    color = MnColors.TextSecondary,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Spacer(modifier = Modifier.height(14.dp))
                                TvFocusablePillButton(
                                    label = "Show All Teams",
                                    onClick = { viewModel.toggleScheduleWindow() }
                                )
                            }
                        }
                    }

                    else -> {
                        val cards = state.visibleCards
                        val columns = when {
                            !isTvLayout -> 1
                            cards.size <= 4 -> 2
                            else -> 3
                        }
                        val isCompactGrid = isTvLayout && cards.size > 6
                        val cardHeight = when {
                            !isTvLayout -> 154.dp
                            isCompactGrid -> 136.dp
                            columns == 3 -> 162.dp
                            else -> 174.dp
                        }
                        val spacing = if (isCompactGrid) 10.dp else 14.dp

                        LazyVerticalGrid(
                            columns = GridCells.Fixed(columns),
                            horizontalArrangement = Arrangement.spacedBy(spacing),
                            verticalArrangement = Arrangement.spacedBy(spacing),
                            contentPadding = PaddingValues(bottom = 8.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(cards, key = { it.team.id }) { card ->
                                TeamGameCard(
                                    card = card,
                                    cardHeight = cardHeight,
                                    compact = isCompactGrid || columns == 3,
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
    scheduleWindow: ScheduleWindow,
    lastUpdatedEpochMs: Long,
    isRefreshing: Boolean,
    onToggleWindow: () -> Unit,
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
                    .size(34.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(Color(0xFF4F2683)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = null,
                    tint = MnColors.FocusGold,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "MINNESOTA SPORTS",
                        color = MnColors.TextPrimary,
                        fontSize = if (isTvLayout) 21.sp else 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.8.sp
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFF1E293B))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = scheduleWindow.label.uppercase(),
                            color = MnColors.FocusGold,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        )
                    }
                    if (liveCount > 0) {
                        Spacer(modifier = Modifier.width(10.dp))
                        LiveStatusPill(text = "$liveCount LIVE")
                    }
                }
                Text(
                    text = "Football · Basketball · Baseball · Volleyball",
                    color = MnColors.TextSecondary,
                    fontSize = 12.sp
                )
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            val updated = TimeFormatter.formatLastUpdated(lastUpdatedEpochMs)
            if (updated.isNotEmpty() && isTvLayout) {
                Text(
                    text = "Updated $updated",
                    color = MnColors.TextMuted,
                    fontSize = 12.sp
                )
                Spacer(modifier = Modifier.width(10.dp))
            }

            TvFocusablePillButton(
                label = if (scheduleWindow == ScheduleWindow.NEXT_7_DAYS) "All Teams" else "Next 7 Days",
                onClick = onToggleWindow
            )

            Spacer(modifier = Modifier.width(8.dp))

            TvFocusableButton(
                label = if (isRefreshing) "Updating..." else "Refresh",
                icon = Icons.Rounded.Refresh,
                onClick = onRefresh
            )
        }
    }
}

@Composable
private fun TeamGameCard(
    card: TeamScheduleCard,
    cardHeight: Dp,
    compact: Boolean,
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
        isLive -> 2.dp
        else -> 1.dp
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = cardBg,
        border = BorderStroke(borderWidth, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .height(cardHeight)
            .scale(scale)
            .onFocusChanged { isFocused = it.isFocused }
            .clickable { onClick() }
            .focusable()
    ) {
        Row(modifier = Modifier.fillMaxSize()) {
            // Left Minnesota Team Color Accent Strip
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .fillMaxHeight()
                    .background(Color(card.team.primaryColorHex))
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(
                        horizontal = if (compact) 12.dp else 16.dp,
                        vertical = if (compact) 10.dp else 13.dp
                    ),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Header Row: Team Logo + Name + League/Record + LIVE/Countdown Pill
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        TeamLogoBadge(
                            team = card.team,
                            size = if (compact) 32.dp else 38.dp
                        )
                        Spacer(modifier = Modifier.width(9.dp))
                        Column {
                            Text(
                                text = card.team.displayName,
                                color = if (isOffseason) MnColors.TextSecondary else MnColors.TextPrimary,
                                fontSize = if (compact) 14.sp else 17.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = card.team.leagueLabel,
                                    color = MnColors.TextSecondary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                if (!card.teamRecord.isNullOrBlank()) {
                                    Text(
                                        text = " · ${card.teamRecord}",
                                        color = MnColors.TextMuted,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    when {
                        isLive -> LiveStatusPill(text = "LIVE", compact = compact)
                        game != null -> {
                            val countdown = TimeFormatter.formatRelativeCountdown(
                                game.startTime,
                                game.isTimeTbd
                            )
                            if (countdown != null) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color(0xFF1E293B))
                                        .padding(horizontal = 7.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        text = countdown,
                                        color = MnColors.FocusGold,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                        else -> {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0xFF1E293B))
                                    .padding(horizontal = 7.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = "OFFSEASON",
                                    color = MnColors.TextMuted,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }

                // Middle Row: LIVE Scoreboard vs Next Upcoming vs Offseason
                when {
                    game != null && isLive -> {
                        LiveScoreSection(team = card.team, game = game, compact = compact)
                    }
                    game != null -> {
                        UpcomingGameSection(game = game, compact = compact)
                    }
                    else -> {
                        OffseasonSection(lastGame = card.lastCompletedGame, compact = compact)
                    }
                }

                // Footer Row: TV Channel Badge + subtle OK schedule hint
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    if (game != null) {
                        TvChannelBadge(channel = game.tvChannel, compact = compact)
                    } else {
                        Text(
                            text = "No games in next 7 days",
                            color = MnColors.TextMuted,
                            fontSize = 11.sp
                        )
                    }

                    if (card.upcomingGames.size > 1) {
                        Text(
                            text = if (isFocused) "OK: schedule ›" else "${card.upcomingGames.size} upcoming ›",
                            color = if (isFocused) MnColors.FocusGold else MnColors.TextMuted,
                            fontSize = 11.sp,
                            fontWeight = if (isFocused) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LiveScoreSection(team: TeamConfig, game: GameInfo, compact: Boolean) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF26121A))
            .border(1.dp, Color(0xFF88212E), RoundedCornerShape(10.dp))
            .padding(
                horizontal = if (compact) 10.dp else 12.dp,
                vertical = if (compact) 6.dp else 8.dp
            )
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
                    fontSize = if (compact) 13.sp else 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = game.minnesotaScore ?: "0",
                    color = MnColors.TextPrimary,
                    fontSize = if (compact) 21.sp else 25.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = " — ",
                    color = MnColors.TextMuted,
                    fontSize = if (compact) 15.sp else 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = game.opponentScore ?: "0",
                    color = MnColors.TextPrimary,
                    fontSize = if (compact) 21.sp else 25.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = game.opponentAbbreviation,
                    color = MnColors.TextSecondary,
                    fontSize = if (compact) 13.sp else 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Text(
                text = game.statusDetail.ifBlank { "LIVE" },
                color = Color(0xFFFCA5A5),
                fontSize = if (compact) 12.sp else 13.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        if (!compact && game.periodScores.isNotEmpty()) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "By period: ${game.periodScores.joinToString(" · ")}",
                color = MnColors.TextSecondary,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun UpcomingGameSection(game: GameInfo, compact: Boolean) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "${game.matchupPrefix} ${game.opponentName}",
            color = MnColors.TextPrimary,
            fontSize = if (compact) 14.sp else 16.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                painter = painterResource(R.drawable.ic_schedule),
                contentDescription = null,
                tint = MnColors.FocusGold,
                modifier = Modifier.size(if (compact) 14.dp else 15.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = TimeFormatter.formatGameDateTime(game.startTime, game.isTimeTbd),
                color = Color(0xFFE2E8F0),
                fontSize = if (compact) 13.sp else 15.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun OffseasonSection(lastGame: GameInfo?, compact: Boolean) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "No upcoming games",
            color = MnColors.TextSecondary,
            fontSize = if (compact) 13.sp else 14.sp,
            fontWeight = FontWeight.Medium
        )
        if (lastGame != null) {
            Spacer(modifier = Modifier.height(2.dp))
            val scorePart = if (lastGame.minnesotaScore != null && lastGame.opponentScore != null) {
                "${lastGame.minnesotaScore}-${lastGame.opponentScore}"
            } else {
                ""
            }
            Text(
                text = "Last: ${lastGame.matchupPrefix} ${lastGame.opponentShortName} $scorePart",
                color = MnColors.TextMuted,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun TvChannelBadge(channel: String?, compact: Boolean = false) {
    val hasChannel = !channel.isNullOrBlank()
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(7.dp))
            .background(if (hasChannel) MnColors.TvBadgeBg else Color(0xFF1E293B))
            .border(
                width = 1.dp,
                color = if (hasChannel) MnColors.TvBadgeBorder else MnColors.BorderSubtle,
                shape = RoundedCornerShape(7.dp)
            )
            .padding(
                horizontal = if (compact) 8.dp else 10.dp,
                vertical = if (compact) 3.dp else 4.dp
            )
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_tv),
            contentDescription = "TV Channel",
            tint = if (hasChannel) MnColors.TvBadgeBorder else MnColors.TextMuted,
            modifier = Modifier.size(if (compact) 13.dp else 14.dp)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = channel ?: "TV TBD",
            color = if (hasChannel) MnColors.TvBadgeText else MnColors.TextMuted,
            fontSize = if (compact) 11.sp else 12.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun LiveStatusPill(text: String, compact: Boolean = false) {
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
            .padding(
                horizontal = if (compact) 7.dp else 9.dp,
                vertical = if (compact) 3.dp else 4.dp
            )
    ) {
        Box(
            modifier = Modifier
                .size(if (compact) 6.dp else 7.dp)
                .alpha(dotAlpha)
                .clip(CircleShape)
                .background(MnColors.LiveRed)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = text,
            color = Color(0xFFFECACA),
            fontSize = if (compact) 10.sp else 11.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.6.sp
        )
    }
}

@Composable
private fun TeamLogoBadge(team: TeamConfig, size: Dp = 36.dp) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(8.dp))
            .background(Color(team.primaryColorHex).copy(alpha = 0.25f))
            .border(1.dp, Color(team.primaryColorHex).copy(alpha = 0.7f), RoundedCornerShape(8.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = team.abbreviation,
            color = MnColors.TextPrimary,
            fontSize = 10.sp,
            fontWeight = FontWeight.ExtraBold
        )
        AsyncImage(
            model = team.logoUrl,
            contentDescription = team.displayName,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .size(size - 8.dp)
                .padding(1.dp)
        )
    }
}

@Composable
private fun TvFocusablePillButton(
    label: String,
    onClick: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }
    Box(
        modifier = Modifier
            .onFocusChanged { isFocused = it.isFocused }
            .scale(if (isFocused) 1.05f else 1f)
            .clip(RoundedCornerShape(9.dp))
            .background(if (isFocused) MnColors.FocusGold else MnColors.Surface)
            .border(
                width = if (isFocused) 2.dp else 1.dp,
                color = if (isFocused) Color.White else MnColors.BorderSubtle,
                shape = RoundedCornerShape(9.dp)
            )
            .clickable { onClick() }
            .focusable()
            .padding(horizontal = 12.dp, vertical = 7.dp)
    ) {
        Text(
            text = label,
            color = if (isFocused) Color(0xFF090E1A) else MnColors.TextPrimary,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold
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
            .clip(RoundedCornerShape(9.dp))
            .background(if (isFocused) MnColors.FocusGold else MnColors.Surface)
            .border(
                width = if (isFocused) 2.dp else 1.dp,
                color = if (isFocused) Color.White else MnColors.BorderSubtle,
                shape = RoundedCornerShape(9.dp)
            )
            .clickable { onClick() }
            .focusable()
            .padding(horizontal = 12.dp, vertical = 7.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (isFocused) Color(0xFF090E1A) else MnColors.TextPrimary,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = label,
            color = if (isFocused) Color(0xFF090E1A) else MnColors.TextPrimary,
            fontSize = 13.sp,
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
            shape = RoundedCornerShape(18.dp),
            color = MnColors.Surface,
            border = BorderStroke(2.dp, MnColors.FocusGold),
            modifier = Modifier
                .fillMaxWidth(0.75f)
                .padding(20.dp)
        ) {
            Column(modifier = Modifier.padding(22.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TeamLogoBadge(team = card.team, size = 40.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = card.team.displayName,
                                color = MnColors.TextPrimary,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${card.team.leagueLabel} · Upcoming Schedule",
                                color = MnColors.TextSecondary,
                                fontSize = 13.sp
                            )
                        }
                    }

                    TvFocusableButton(
                        label = "Close",
                        icon = Icons.Rounded.Close,
                        onClick = onDismiss
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = MnColors.BorderSubtle)
                Spacer(modifier = Modifier.height(10.dp))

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
                        fontSize = 15.sp,
                        modifier = Modifier.padding(vertical = 18.dp)
                    )
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(gamesToShow, key = { it.eventId }) { g ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MnColors.SurfaceMuted)
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${g.matchupPrefix} ${g.opponentName}",
                                        color = MnColors.TextPrimary,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = if (g.status == GameStatus.LIVE) {
                                            "LIVE: ${card.team.abbreviation} ${g.minnesotaScore ?: "0"} - ${g.opponentScore ?: "0"} ${g.opponentAbbreviation} (${g.statusDetail})"
                                        } else {
                                            TimeFormatter.formatGameDateTime(g.startTime, g.isTimeTbd)
                                        },
                                        color = if (g.status == GameStatus.LIVE) Color(0xFFFCA5A5) else MnColors.TextSecondary,
                                        fontSize = 13.sp
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                TvChannelBadge(channel = g.tvChannel, compact = true)
                            }
                        }
                    }
                }
            }
        }
    }
}
