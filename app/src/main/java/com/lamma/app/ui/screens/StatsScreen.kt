package com.lamma.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.lamma.app.R
import com.lamma.app.data.repository.FullStatisticsReport
import com.lamma.app.data.repository.PlayerStatsSummary
import com.lamma.app.ui.components.titleRes
import com.lamma.app.ui.theme.CrimsonAccent
import com.lamma.app.ui.theme.GoldPrimary
import com.lamma.app.ui.theme.PositiveGreen

@Composable
fun StatsScreen(report: FullStatisticsReport) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = stringResource(R.string.stats_title),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }

        if (report.totalSessions == 0) {
            item {
                Text(
                    text = stringResource(R.string.stats_no_data),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            return@LazyColumn
        }

        // KPI Row 1
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiCard(
                    title = stringResource(R.string.stats_total_sessions),
                    value = report.totalSessions.toString(),
                    modifier = Modifier.weight(1f)
                )
                KpiCard(
                    title = stringResource(R.string.stats_completed),
                    value = report.completedSessions.toString(),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // KPI Row 2
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiCard(
                    title = stringResource(R.string.stats_top_winner),
                    value = report.topWinner?.let { "${it.name} (${it.wins})" } ?: "-",
                    modifier = Modifier.weight(1f)
                )
                KpiCard(
                    title = stringResource(R.string.stats_most_losses),
                    value = report.mostLosses?.let { "${it.name} (${it.losses})" } ?: "-",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // KPI Row 3
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiCard(
                    title = stringResource(R.string.stats_highest_score),
                    value = report.highestScoreRecord?.let { "${it.first}: ${it.second}" } ?: "-",
                    modifier = Modifier.weight(1f)
                )
                KpiCard(
                    title = stringResource(R.string.stats_lowest_score),
                    value = report.lowestScoreRecord?.let { "${it.first}: ${it.second}" } ?: "-",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Leaderboard & Visual Chart
        if (report.leaderboard.isNotEmpty()) {
            item {
                SectionCard(title = stringResource(R.string.stats_leaderboard)) {
                    WinsBarChart(players = report.leaderboard.take(6))
                    Spacer(Modifier.height(10.dp))
                    report.leaderboard.forEachIndexed { idx, p ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("${idx + 1}. ${p.name}", fontWeight = FontWeight.SemiBold)
                            Text(
                                text = stringResource(R.string.stats_wins_losses, p.wins, p.losses),
                                color = GoldPrimary
                            )
                        }
                    }
                }
            }
        }

        // Stats by Game
        if (report.byGame.isNotEmpty()) {
            item {
                SectionCard(title = stringResource(R.string.stats_by_game)) {
                    report.byGame.forEach { g ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(stringResource(g.gameType.titleRes()))
                            Text("${g.sessionsCount} (${g.completedCount})", color = GoldPrimary)
                        }
                    }
                }
            }
        }

        // Partnerships
        if (report.partnerships.isNotEmpty()) {
            item {
                SectionCard(title = stringResource(R.string.stats_partnerships)) {
                    report.partnerships.forEach { team ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(team.teamLabel)
                            Text("${team.wins} / ${team.matches}", color = PositiveGreen)
                        }
                    }
                }
            }
        }

        // Head-to-Head
        if (report.headToHead.isNotEmpty()) {
            item {
                SectionCard(title = stringResource(R.string.stats_head_to_head)) {
                    report.headToHead.forEach { h ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("${h.playerA} vs ${h.playerB}")
                            Text("${h.playerAWins} - ${h.playerBWins}", color = GoldPrimary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KpiCard(title: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.titleMedium, color = GoldPrimary, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun SectionCard(title: String, content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = GoldPrimary)
            content()
        }
    }
}

@Composable
private fun WinsBarChart(players: List<PlayerStatsSummary>) {
    val maxVal = (players.maxOfOrNull { maxOf(it.wins, it.losses) } ?: 1).coerceAtLeast(1)
    Canvas(modifier = Modifier.fillMaxWidth().height(110.dp)) {
        val count = players.size.coerceAtLeast(1)
        val groupWidth = size.width / count
        val barWidth = (groupWidth * 0.28f).coerceAtMost(32f)
        players.forEachIndexed { idx, p ->
            val baseX = idx * groupWidth + groupWidth * 0.2f
            val winH = (p.wins.toFloat() / maxVal) * (size.height - 16f)
            val lossH = (p.losses.toFloat() / maxVal) * (size.height - 16f)
            drawRoundRect(
                color = GoldPrimary,
                topLeft = Offset(baseX, size.height - winH),
                size = Size(barWidth, winH.coerceAtLeast(4f)),
                cornerRadius = CornerRadius(6f, 6f)
            )
            drawRoundRect(
                color = CrimsonAccent.copy(alpha = 0.75f),
                topLeft = Offset(baseX + barWidth + 6f, size.height - lossH),
                size = Size(barWidth, lossH.coerceAtLeast(4f)),
                cornerRadius = CornerRadius(6f, 6f)
            )
        }
    }
}
