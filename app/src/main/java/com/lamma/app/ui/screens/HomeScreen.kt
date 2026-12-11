package com.lamma.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.lamma.app.R
import com.lamma.app.data.local.entity.SessionEntity
import com.lamma.app.domain.model.GameType
import com.lamma.app.ui.components.LammaIcon
import com.lamma.app.ui.components.descRes
import com.lamma.app.ui.components.iconRes
import com.lamma.app.ui.components.titleRes
import com.lamma.app.ui.theme.GoldPrimary

@Composable
fun HomeScreen(
    activeSession: SessionEntity?,
    onResumeSession: (Long) -> Unit,
    onSelectGame: (GameType) -> Unit
) {
    val trixModes = listOf(
        GameType.TRIX_CLASSIC,
        GameType.TRIX_COMPLEX,
        GameType.TRIX_PARTNERSHIP,
        GameType.TRIX_COMPLEX_PARTNERSHIP
    )
    val tarneebModes = listOf(
        GameType.TARNEEB_CLASSIC,
        GameType.TARNEEB_SYRIAN_41,
        GameType.TARNEEB_EGYPTIAN,
        GameType.TARNEEB_400,
        GameType.TARNEEB_CUSTOM
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = stringResource(R.string.app_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (activeSession != null) {
            item {
                val activeType = runCatching { GameType.valueOf(activeSession.gameType) }
                    .getOrDefault(GameType.TRIX_CLASSIC)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    border = BorderStroke(1.2.dp, GoldPrimary)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp).fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.home_resume_active),
                                style = MaterialTheme.typography.labelLarge,
                                color = GoldPrimary
                            )
                            Text(
                                text = stringResource(activeType.titleRes()),
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = activeSession.playerNames().joinToString(" - "),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Button(onClick = { onResumeSession(activeSession.id) }) {
                            LammaIcon(R.drawable.ic_play, null, tint = MaterialTheme.colorScheme.onPrimary)
                        }
                    }
                }
            }
        }

        item {
            SectionHeader(title = stringResource(R.string.section_trix), iconRes = R.drawable.ic_crown)
        }
        items(trixModes) { mode ->
            GameModeCard(mode = mode, onClick = { onSelectGame(mode) })
        }

        item {
            Spacer(Modifier.height(4.dp))
            SectionHeader(title = stringResource(R.string.section_tarneeb), iconRes = R.drawable.ic_spade)
        }
        items(tarneebModes) { mode ->
            GameModeCard(mode = mode, onClick = { onSelectGame(mode) })
        }
    }
}

@Composable
private fun SectionHeader(title: String, iconRes: Int) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 6.dp)) {
        LammaIcon(iconRes, null, modifier = Modifier.size(20.dp), tint = GoldPrimary)
        Spacer(Modifier.width(8.dp))
        Text(text = title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun GameModeCard(mode: GameType, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(46.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    LammaIcon(mode.iconRes(), null, modifier = Modifier.size(24.dp), tint = GoldPrimary)
                }
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(mode.titleRes()),
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = stringResource(mode.descRes()),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
