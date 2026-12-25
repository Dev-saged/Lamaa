package com.lamma.app.ui.screens

import android.text.format.DateUtils
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import com.lamma.app.ui.components.teamTitle
import com.lamma.app.data.repository.rules
import com.lamma.app.ui.components.suitTintColor
import com.lamma.app.ui.components.Emblem
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.BorderStroke
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lamma.app.R
import com.lamma.app.data.local.entity.SessionEntity
import com.lamma.app.domain.model.GameType
import com.lamma.app.ui.components.LammaIcon
import com.lamma.app.ui.components.bouncyClickable
import com.lamma.app.ui.components.latinDigits
import com.lamma.app.ui.components.titleRes
import com.lamma.app.ui.motion.staggeredEntrance
import com.lamma.app.ui.theme.LocalLammaColors

@Composable
fun SessionsScreen(
    sessions: List<SessionEntity>?,
    onOpenSession: (Long) -> Unit,
    onDeleteSession: (Long) -> Unit,
    onStartFirst: () -> Unit
) {
    var pendingDelete by remember { mutableStateOf<SessionEntity?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().statusBarsPadding(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = stringResource(R.string.sessions_title),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
        when {
            sessions == null -> Unit
            sessions.isEmpty() -> item { EmptySessions(onStartFirst) }
            else -> itemsIndexed(sessions, key = { _, session -> session.id }) { index, session ->
                SessionRow(
                    session = session,
                    onOpen = { onOpenSession(session.id) },
                    onDelete = { pendingDelete = session },
                    modifier = Modifier.staggeredEntrance(index, enabled = index < 8)
                )
            }
        }
    }

    pendingDelete?.let { session ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text(stringResource(R.string.sessions_delete_confirm)) },
            text = { Text(playersLine(session)) },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    ),
                    onClick = {
                        onDeleteSession(session.id)
                        pendingDelete = null
                    }
                ) { Text(stringResource(R.string.action_delete)) }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) { Text(stringResource(R.string.score_cancel)) }
            }
        )
    }
}

@Composable
private fun EmptySessions(onStart: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 56.dp, horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Emblem(R.drawable.ic_history, LocalLammaColors.current.goldAccent, size = 80.dp)
        Text(
            text = stringResource(R.string.sessions_empty),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Button(onClick = onStart, shape = RoundedCornerShape(16.dp), modifier = Modifier.heightIn(min = 52.dp)) {
            Text(stringResource(R.string.home_new_session), style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun SessionRow(session: SessionEntity, onOpen: () -> Unit, onDelete: () -> Unit, modifier: Modifier = Modifier) {
    val ext = LocalLammaColors.current
    val gameType = remember(session.gameType) {
        runCatching { GameType.valueOf(session.gameType) }.getOrDefault(GameType.TRIX_CLASSIC)
    }
    val played = remember(session.updatedAt) {
        val now = System.currentTimeMillis()
        if (now - session.updatedAt < DateUtils.MINUTE_IN_MILLIS) null
        else latinDigits(DateUtils.getRelativeTimeSpanString(session.updatedAt, now, DateUtils.MINUTE_IN_MILLIS).toString())
    }
    Surface(
        modifier = modifier.fillMaxWidth().bouncyClickable(onClick = onOpen),
        shape = RoundedCornerShape(24.dp),
        color = ext.cardFace,
        border = BorderStroke(1.dp, ext.cardInnerBorder),
        shadowElevation = 3.dp
    ) {
        Row(
            modifier = Modifier.padding(start = 16.dp, top = 12.dp, bottom = 12.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val suit = gameType.cardSuit()
            Emblem(suit.iconRes, suitTintColor(suit.isRed), size = 48.dp)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                if (session.isFinished && session.winnerLabel.isNotBlank()) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        LammaIcon(R.drawable.ic_crown, null, tint = ext.goldAccent, modifier = Modifier.size(18.dp))
                        Text(
                            text = session.winnerLabel.replace(" & ", stringResource(R.string.team_join)),
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                } else {
                    Text(
                        text = stringResource(R.string.sessions_active),
                        style = MaterialTheme.typography.titleMedium,
                        color = ext.positive
                    )
                }
                Text(
                    text = playersLine(session),
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${stringResource(gameType.titleRes())}، ${played ?: stringResource(R.string.time_now)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onDelete) {
                LammaIcon(
                    R.drawable.ic_delete,
                    stringResource(R.string.action_delete),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun playersLine(session: SessionEntity): String {
    val names = session.playerNames()
    val teams = remember(session.rulesJson) {
        val type = runCatching { GameType.valueOf(session.gameType) }.getOrDefault(GameType.TRIX_CLASSIC)
        session.rules(type).isPartnership
    }
    return if (teams) stringResource(R.string.team_versus, teamTitle(names, 0), teamTitle(names, 1))
    else names.joinToString("، ")
}
