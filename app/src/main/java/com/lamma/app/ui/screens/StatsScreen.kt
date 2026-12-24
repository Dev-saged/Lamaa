package com.lamma.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lamma.app.R
import com.lamma.app.ui.components.ltr
import com.lamma.app.ui.components.number
import com.lamma.app.data.repository.FullStatisticsReport
import com.lamma.app.data.repository.GameStatsSummary
import com.lamma.app.data.repository.PlayerStatsSummary
import com.lamma.app.ui.components.CardCornerPip
import com.lamma.app.ui.components.LammaIcon
import com.lamma.app.ui.components.SEAT_SUITS
import com.lamma.app.ui.components.UniformSegmentedControl
import com.lamma.app.ui.components.titleRes
import com.lamma.app.ui.theme.LocalLammaColors

@Composable
fun StatsScreen(report: FullStatisticsReport) {
    val ext = LocalLammaColors.current
    var activeTab by remember { mutableIntStateOf(0) } // 0 = Leaders, 1 = Games, 2 = Rivalries

    LazyColumn(
        modifier = Modifier.fillMaxSize().statusBarsPadding(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = stringResource(R.string.stats_title),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        if (report.totalSessions == 0) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LammaIcon(R.drawable.ic_trophy, null, modifier = Modifier.size(40.dp), tint = ext.goldAccent)
                        Text(
                            text = stringResource(R.string.stats_no_data),
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            return@LazyColumn
        }

        // Clean 3-Tab Analytics Switcher
        item {
            UniformSegmentedControl(
                options = listOf(
                    0 to stringResource(R.string.stats_tab_leaders),
                    1 to stringResource(R.string.stats_tab_games),
                    2 to stringResource(R.string.stats_tab_rivalries)
                ),
                selected = activeTab,
                onSelect = { activeTab = it }
            )
        }

        when (activeTab) {
            0 -> {
                // TAB 1: CHAMPIONS PODIUM + KPI STRIP + PLAYER PERFORMANCE CARDS
                if (report.leaderboard.isNotEmpty()) {
                    item {
                        ChampionsPodiumCard(topPlayers = report.leaderboard.take(3))
                    }
                }

                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        CompactStatPill(
                            label = stringResource(R.string.stats_total_sessions),
                            value = ltr("${report.completedSessions} / ${report.totalSessions}"),
                            accent = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f)
                        )
                        CompactStatPill(
                            label = stringResource(R.string.stats_highest_score),
                            value = report.highestScoreRecord?.let { number(it.second) } ?: "-",
                            subtitle = report.highestScoreRecord?.first ?: "",
                            accent = LocalLammaColors.current.positive,
                            modifier = Modifier.weight(1f)
                        )
                        CompactStatPill(
                            label = stringResource(R.string.stats_lowest_score),
                            value = report.lowestScoreRecord?.let { number(it.second) } ?: "-",
                            subtitle = report.lowestScoreRecord?.first ?: "",
                            accent = LocalLammaColors.current.negative,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                itemsIndexed(report.leaderboard) { idx, player ->
                    PlayerPerformanceCard(rank = idx + 1, player = player)
                }
            }

            1 -> {
                // TAB 2: DONUT RING CHART + PER-GAME BREAKDOWN
                item {
                    GamesDonutCard(byGame = report.byGame, totalSessions = report.totalSessions)
                }
                itemsIndexed(report.byGame) { idx, g ->
                    val ratio = if (report.totalSessions > 0) g.sessionsCount.toFloat() / report.totalSessions else 0f
                    val barColor = donutPalette[idx % donutPalette.size]
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(barColor))
                                    Text(stringResource(g.gameType.titleRes()), style = MaterialTheme.typography.titleMedium)
                                }
                                Text(
                                    text = ltr("${g.completedCount} / ${g.sessionsCount}"),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = barColor
                                )
                            }
                            HorizontalRatioBar(progress = ratio, color = barColor)
                        }
                    }
                }
            }

            2 -> {
                // TAB 3: PARTNERSHIPS & HEAD-TO-HEAD TUG-OF-WAR CARDS
                if (report.partnerships.isNotEmpty()) {
                    item {
                        Text(
                            text = stringResource(R.string.stats_partnerships),
                            style = MaterialTheme.typography.titleMedium,
                            color = ext.goldAccent
                        )
                    }
                    itemsIndexed(report.partnerships) { _, team ->
                        val winRate = if (team.matches > 0) (team.wins * 100) / team.matches else 0
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(team.teamLabel, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                                    Surface(shape = RoundedCornerShape(8.dp), color = LocalLammaColors.current.positive.copy(alpha = 0.14f)) {
                                        Text(
                                            text = ltr("${team.wins}/${team.matches} ($winRate%)"),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = LocalLammaColors.current.positive,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                                HorizontalRatioBar(progress = winRate / 100f, color = LocalLammaColors.current.positive)
                            }
                        }
                    }
                }

                if (report.headToHead.isNotEmpty()) {
                    item {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.stats_head_to_head),
                            style = MaterialTheme.typography.titleMedium,
                            color = ext.goldAccent
                        )
                    }
                    itemsIndexed(report.headToHead) { _, h ->
                        val totalDecided = (h.playerAWins + h.playerBWins).coerceAtLeast(1)
                        val aRatio = h.playerAWins.toFloat() / totalDecided
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("${h.playerA} (${h.playerAWins})", style = MaterialTheme.typography.labelLarge, color = ext.goldAccent)
                                    Text("VS", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("(${h.playerBWins}) ${h.playerB}", style = MaterialTheme.typography.labelLarge, color = LocalLammaColors.current.negative)
                                }
                                // Dual-Color Tug-of-War Ratio Bar
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                ) {
                                    if (aRatio > 0f) {
                                        Box(modifier = Modifier.weight(aRatio.coerceAtLeast(0.05f)).fillMaxHeight().background(ext.goldAccent))
                                    }
                                    if (1f - aRatio > 0f) {
                                        Box(modifier = Modifier.weight((1f - aRatio).coerceAtLeast(0.05f)).fillMaxHeight().background(LocalLammaColors.current.negative))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private val donutPalette = listOf(
    Color(0xFFC59B27),
    Color(0xFFC62828),
    Color(0xFF0F5132),
    Color(0xFF181A1F),
    Color(0xFF3949AB),
    Color(0xFF8E24AA)
)

@Composable
private fun ChampionsPodiumCard(topPlayers: List<PlayerStatsSummary>) {
    val ext = LocalLammaColors.current
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        border = BorderStroke(1.3.dp, ext.goldAccent.copy(alpha = 0.65f))
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LammaIcon(R.drawable.ic_crown, null, tint = ext.goldAccent, modifier = Modifier.size(20.dp))
                Text(stringResource(R.string.stats_podium_title), style = MaterialTheme.typography.titleMedium, color = ext.goldAccent)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                val p1 = topPlayers.getOrNull(0)
                val p2 = topPlayers.getOrNull(1)
                val p3 = topPlayers.getOrNull(2)

                if (p2 != null) PodiumColumn(rank = 2, player = p2, pillarHeight = 76.dp, accent = Color(0xFF8E9AAF), modifier = Modifier.weight(1f))
                if (p1 != null) PodiumColumn(rank = 1, player = p1, pillarHeight = 104.dp, accent = ext.goldAccent, modifier = Modifier.weight(1.15f))
                if (p3 != null) PodiumColumn(rank = 3, player = p3, pillarHeight = 62.dp, accent = Color(0xFFB87333), modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun PodiumColumn(
    rank: Int,
    player: PlayerStatsSummary,
    pillarHeight: Dp,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val decided = player.wins + player.losses
    val winRate = if (decided > 0) (player.wins * 100) / decided else 0
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (rank == 1) {
            LammaIcon(R.drawable.ic_crown, null, tint = accent, modifier = Modifier.size(22.dp))
        }
        Text(
            text = player.name,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Surface(
            modifier = Modifier.fillMaxWidth().heightIn(min = pillarHeight),
            shape = RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp, bottomStart = 8.dp, bottomEnd = 8.dp),
            color = accent.copy(alpha = 0.16f),
            border = BorderStroke(1.2.dp, accent)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text("#$rank", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = MaterialTheme.colorScheme.onSurface)
                Text(stringResource(R.string.stats_wins_short, player.wins), fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
                Text("$winRate%", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun CompactStatPill(
    label: String,
    value: String,
    accent: Color,
    subtitle: String = "",
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(label, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(value, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = accent, maxLines = 1)
            if (subtitle.isNotBlank()) {
                Text(subtitle, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun PlayerPerformanceCard(rank: Int, player: PlayerStatsSummary) {
    val ext = LocalLammaColors.current
    val decided = player.wins + player.losses
    val winRate = if (decided > 0) (player.wins * 100) / decided else 0
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(
            if (rank == 1) 1.5.dp else 1.dp,
            if (rank == 1) ext.goldAccent else MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
        )
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                    CardCornerPip(suit = SEAT_SUITS[(rank - 1) % 4])
                    Column {
                        Text("$rank. ${player.name}", style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(
                            text = stringResource(R.string.stats_hi_lo_short, number(player.highestScore), number(player.lowestScore)),
                            style = MaterialTheme.typography.bodyMedium,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = ext.goldAccent.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = stringResource(R.string.stats_wins_losses, player.wins, player.losses),
                        style = MaterialTheme.typography.labelLarge,
                        color = ext.goldAccent,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
            HorizontalRatioBar(progress = winRate / 100f, color = if (winRate >= 50) LocalLammaColors.current.positive else ext.goldAccent)
        }
    }
}

@Composable
private fun GamesDonutCard(byGame: List<GameStatsSummary>, totalSessions: Int) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(stringResource(R.string.stats_games_breakdown), style = MaterialTheme.typography.titleMedium)
            Box(modifier = Modifier.size(160.dp), contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.fillMaxSize().padding(10.dp)) {
                    var startAngle = -90f
                    val denom = totalSessions.coerceAtLeast(1).toFloat()
                    byGame.forEachIndexed { idx, g ->
                        val sweep = (g.sessionsCount / denom) * 360f
                        drawArc(
                            color = donutPalette[idx % donutPalette.size],
                            startAngle = startAngle,
                            sweepAngle = (sweep - 3f).coerceAtLeast(4f),
                            useCenter = false,
                            style = Stroke(width = 22.dp.toPx(), cap = StrokeCap.Butt)
                        )
                        startAngle += sweep
                    }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(totalSessions.toString(), fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
                    Text(stringResource(R.string.nav_sessions), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun HorizontalRatioBar(progress: Float, color: Color) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
    ) {
        if (progress > 0f) Box(
            modifier = Modifier
                .fillMaxWidth(progress.coerceIn(0.04f, 1f))
                .fillMaxHeight()
                .clip(RoundedCornerShape(4.dp))
                .background(color)
        )
    }
}
