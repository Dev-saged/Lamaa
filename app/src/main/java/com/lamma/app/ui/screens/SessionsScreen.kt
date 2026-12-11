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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.lamma.app.R
import com.lamma.app.data.local.entity.SessionEntity
import com.lamma.app.domain.model.GameType
import com.lamma.app.ui.components.LammaIcon
import com.lamma.app.ui.components.titleRes
import com.lamma.app.ui.theme.CrimsonAccent
import com.lamma.app.ui.theme.GoldPrimary
import com.lamma.app.ui.theme.PositiveGreen

@Composable
fun SessionsScreen(
    sessions: List<SessionEntity>,
    onOpenSession: (Long) -> Unit,
    onDeleteSession: (Long) -> Unit
) {
    var pendingDeleteId by remember { mutableStateOf<Long?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = stringResource(R.string.sessions_title),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }

        if (sessions.isEmpty()) {
            item {
                Text(
                    text = stringResource(R.string.sessions_empty),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            items(sessions, key = { it.id }) { session ->
                val gameType = runCatching { GameType.valueOf(session.gameType) }.getOrDefault(GameType.TRIX_CLASSIC)
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { onOpenSession(session.id) },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp).fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(stringResource(gameType.titleRes()), style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = if (session.isFinished) stringResource(R.string.sessions_completed) else stringResource(R.string.sessions_active),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (session.isFinished) PositiveGreen else GoldPrimary
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = session.playerNames().joinToString(" - "),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (session.isFinished && session.winnerLabel.isNotBlank()) {
                                Text(
                                    text = stringResource(R.string.score_winner, session.winnerLabel),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = GoldPrimary
                                )
                            }
                        }
                        IconButton(onClick = { pendingDeleteId = session.id }) {
                            LammaIcon(R.drawable.ic_delete, null, tint = CrimsonAccent)
                        }
                    }
                }
            }
        }
    }

    pendingDeleteId?.let { id ->
        AlertDialog(
            onDismissRequest = { pendingDeleteId = null },
            title = { Text(stringResource(R.string.sessions_delete_confirm)) },
            confirmButton = {
                Button(onClick = {
                    onDeleteSession(id)
                    pendingDeleteId = null
                }) {
                    Text(stringResource(R.string.score_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteId = null }) {
                    Text(stringResource(R.string.score_cancel))
                }
            }
        )
    }
}
