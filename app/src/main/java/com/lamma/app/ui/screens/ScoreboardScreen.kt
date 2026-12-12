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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lamma.app.R
import com.lamma.app.audio.LammaAudioManager
import com.lamma.app.audio.SoundEffect
import com.lamma.app.data.local.entity.RoundEntity
import com.lamma.app.data.local.entity.SessionEntity
import com.lamma.app.data.preferences.UserSettings
import com.lamma.app.data.repository.LammaRepository
import com.lamma.app.domain.commentary.CommentaryCategory
import com.lamma.app.domain.commentary.PalestinianCommentaryEngine
import com.lamma.app.domain.engine.TrixEngine
import com.lamma.app.domain.model.GameRulesConfig
import com.lamma.app.domain.model.GameType
import com.lamma.app.domain.model.RoundCalculationResult
import com.lamma.app.domain.model.TrixContract
import com.lamma.app.ui.components.AnimatedScoreText
import com.lamma.app.ui.components.CardCornerPip
import com.lamma.app.ui.components.CommentaryBanner
import com.lamma.app.ui.components.FastRoundEntrySheet
import com.lamma.app.ui.components.LammaIcon
import com.lamma.app.ui.components.LuxuryPlayingCard
import com.lamma.app.ui.components.NumberStepperRow
import com.lamma.app.ui.components.PlayingCardSuit
import com.lamma.app.ui.components.SEAT_SUITS
import com.lamma.app.ui.components.bouncyClickable
import com.lamma.app.ui.components.titleRes
import com.lamma.app.ui.theme.CrimsonAccent
import com.lamma.app.ui.theme.LocalLammaColors
import com.lamma.app.ui.theme.PositiveGreen
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScoreboardScreen(
    session: SessionEntity?,
    rounds: List<RoundEntity>,
    settings: UserSettings,
    repository: LammaRepository,
    audioManager: LammaAudioManager,
    commentaryEngine: PalestinianCommentaryEngine,
    onBack: () -> Unit,
    onStartNewSession: (GameType) -> Unit
) {
    if (session == null) return

    val ext = LocalLammaColors.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val json = remember { Json { ignoreUnknownKeys = true } }
    val gameType = remember(session.gameType) {
        runCatching { GameType.valueOf(session.gameType) }.getOrDefault(GameType.TRIX_COMPLEX)
    }
    val rules = remember(session.rulesJson) {
        runCatching { json.decodeFromString<GameRulesConfig>(session.rulesJson) }
            .getOrDefault(GameRulesConfig.defaultFor(gameType))
    }

    val redoStack = remember { mutableStateListOf<RoundEntity>() }
    var showEntrySheet by remember { mutableStateOf(false) }
    var showFinishDialog by remember { mutableStateOf(false) }
    var editingRound by remember { mutableStateOf<RoundEntity?>(null) }
    var lastCommentary by remember { mutableStateOf("") }
    var lastSubmitTime by remember { mutableStateOf(0L) }

    val names = session.playerNames()
    val teamAName = "${names[0]} & ${names[2]}"
    val teamBName = "${names[1]} & ${names[3]}"
    val totals = session.seatTotals()
    val lastRound = rounds.lastOrNull()
    val isTeamView = rules.isPartnership && gameType != GameType.TARNEEB_400

    val rankedSeats = remember(totals) { (0..3).sortedByDescending { totals[it] } }
    val leaderSeat = rankedSeats.first()
    val trailerSeat = rankedSeats.last()

    // Automatic Palestinian Idle / Slow-Kingdom Banter Timer
    // Fires when a round/kingdom drags on without recording a score (95s initial, then every 115s)
    LaunchedEffect(session.id, rounds.size, session.isFinished, settings.idleBanterEnabled, settings.commentaryEnabled) {
        if (session.isFinished || !settings.idleBanterEnabled || !settings.commentaryEnabled) return@LaunchedEffect
        delay(95_000L)
        while (!session.isFinished) {
            if (!showEntrySheet && editingRound == null) {
                val idlePhrase = commentaryEngine.pickIdlePhrase(settings.commentaryIntensity)
                lastCommentary = idlePhrase.arabicText
                audioManager.playCommentary(idlePhrase, settings.volume, true)
            }
            delay(115_000L)
        }
    }

    fun triggerAudioAndCommentary(
        updated: SessionEntity,
        result: RoundCalculationResult,
        prevLeader: Int,
        roundCount: Int
    ) {
        val newTotals = updated.seatTotals()
        val newLeader = (0..3).maxByOrNull { newTotals[it] } ?: 0
        val newTrailer = (0..3).minByOrNull { newTotals[it] } ?: 0
        val leadChanged = if (rules.isPartnership) {
            (session.teamATotal >= session.teamBTotal) != (updated.teamATotal >= updated.teamBTotal)
        } else {
            prevLeader != newLeader
        }
        val biggestNeg = if (rules.isPartnership) {
            minOf(result.teamADelta, result.teamBDelta)
        } else {
            result.seatDeltas.minOrNull() ?: 0
        }
        val isNearWin = !gameType.isTrix && !updated.isFinished && (
            maxOf(updated.teamATotal, updated.teamBTotal, newTotals.maxOrNull() ?: 0) >= (rules.targetScore * 0.8).toInt()
        )

        val sfx = when {
            updated.isFinished -> SoundEffect.CELEBRATION
            result.isKaboot -> SoundEffect.KABOOT
            biggestNeg <= (if (gameType.isTrix) -150 else -8) -> SoundEffect.BIG_LOSS
            else -> SoundEffect.ROUND_SAVED
        }
        audioManager.playSfx(sfx, settings.volume, settings.sfxEnabled)

        val category = commentaryEngine.selectContextCategory(
            isFinished = updated.isFinished,
            isKaboot = result.isKaboot,
            leadChanged = leadChanged,
            biggestNegativeDelta = biggestNeg,
            isTrix = gameType.isTrix,
            isNearWin = isNearWin,
            roundNumber = roundCount
        )

        // Partnership & Name-Aware Voice Injection (middle/end of phrase)
        val leaderNames = if (rules.isPartnership) {
            if (updated.teamATotal >= updated.teamBTotal) listOf(names[0], names[2]) else listOf(names[1], names[3])
        } else {
            listOf(names[newLeader])
        }
        val trailerNames = if (rules.isPartnership) {
            if (updated.teamATotal < updated.teamBTotal) listOf(names[0], names[2]) else listOf(names[1], names[3])
        } else {
            listOf(names[newTrailer])
        }

        val targetNamesList = when {
            updated.isFinished -> updated.winnerLabel.split("&", " و ").map { it.trim() }.filter { it.isNotEmpty() }
            category == CommentaryCategory.BIG_LOSS || category == CommentaryCategory.TRAILER_ROAST -> trailerNames
            else -> leaderNames
        }
        val phrase = commentaryEngine.pickPhrase(category, settings.commentaryIntensity, targetNamesList)
        // Dramatic 1.2s delay after round-saved SFX so commentary hits cleanly as phone rests on table
        scope.launch {
            delay(1200L)
            lastCommentary = phrase.arabicText
            audioManager.playCommentary(phrase, settings.volume, settings.commentaryEnabled)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(stringResource(gameType.titleRes()), style = MaterialTheme.typography.titleMedium)
                        val subtitle = if (gameType.isTrix) {
                            val kingOwner = if (rules.isPartnership) {
                                if (session.currentKingdom % 2 == 0) teamAName else teamBName
                            } else {
                                names[(session.startingSeat + session.currentKingdom) % 4]
                            }
                            stringResource(R.string.score_kingdom_label, session.currentKingdom + 1, kingOwner)
                        } else {
                            stringResource(R.string.score_round_label, rounds.size + 1)
                        }
                        Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = ext.goldAccent, fontWeight = FontWeight.Bold)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        LammaIcon(R.drawable.ic_back, null)
                    }
                },
                actions = {
                    if (!session.isFinished && rounds.isNotEmpty()) {
                        IconButton(onClick = { showFinishDialog = true }) {
                            LammaIcon(R.drawable.ic_finish, stringResource(R.string.score_finish_session), tint = ext.goldAccent)
                        }
                    }
                }
            )
        },
        bottomBar = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                tonalElevation = 8.dp,
                shadowElevation = 12.dp,
                color = ext.cardFace,
                border = BorderStroke(0.8.dp, ext.goldAccent.copy(alpha = 0.3f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FilledTonalIconButton(
                        enabled = rounds.isNotEmpty(),
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            val toRemove = rounds.lastOrNull() ?: return@FilledTonalIconButton
                            scope.launch {
                                redoStack.add(toRemove)
                                repository.deleteRound(toRemove)
                                audioManager.playSfx(SoundEffect.UNDO, settings.volume, settings.sfxEnabled)
                            }
                        },
                        modifier = Modifier.size(52.dp)
                    ) {
                        LammaIcon(R.drawable.ic_undo, stringResource(R.string.score_undo))
                    }

                    Button(
                        enabled = !session.isFinished,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            showEntrySheet = true
                        },
                        modifier = Modifier.weight(1f).height(52.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        LammaIcon(R.drawable.ic_add, null, tint = MaterialTheme.colorScheme.onPrimary)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (session.isFinished) stringResource(R.string.score_finished) else stringResource(R.string.score_add_round),
                            style = MaterialTheme.typography.titleMedium
                        )
                    }

                    FilledTonalIconButton(
                        enabled = redoStack.isNotEmpty(),
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            val toRestore = redoStack.removeAt(redoStack.lastIndex)
                            scope.launch {
                                repository.recordRound(
                                    sessionId = session.id,
                                    kingdomIndex = toRestore.kingdomIndex,
                                    contractOrBidLabel = toRestore.contractOrBidLabel,
                                    payloadJson = toRestore.payloadJson,
                                    result = RoundCalculationResult(
                                        seatDeltas = toRestore.seatDeltas(),
                                        teamADelta = toRestore.teamADelta,
                                        teamBDelta = toRestore.teamBDelta,
                                        isKaboot = toRestore.isKaboot
                                    ),
                                    isManualOverride = toRestore.isManualOverride
                                )
                                audioManager.playSfx(SoundEffect.ROUND_SAVED, settings.volume, settings.sfxEnabled)
                            }
                        },
                        modifier = Modifier.size(52.dp)
                    ) {
                        LammaIcon(R.drawable.ic_redo, stringResource(R.string.score_redo))
                    }
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (lastCommentary.isNotBlank()) {
                item { CommentaryBanner(lastCommentary) }
            }

            if (session.isFinished) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                        border = BorderStroke(1.8.dp, ext.goldAccent)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp).fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            LammaIcon(R.drawable.ic_trophy, null, modifier = Modifier.size(34.dp), tint = ext.goldAccent)
                            Text(
                                text = stringResource(R.string.score_finished),
                                style = MaterialTheme.typography.titleLarge,
                                color = ext.goldAccent
                            )
                            Text(
                                text = stringResource(R.string.score_winner, session.winnerLabel),
                                style = MaterialTheme.typography.titleMedium
                            )
                            Button(onClick = { onStartNewSession(gameType) }, shape = RoundedCornerShape(12.dp)) {
                                Text(stringResource(R.string.score_new_session))
                            }
                        }
                    }
                }
            }

            // LUXURY PLAYING-CARD SCORE DECK
            item {
                if (isTeamView) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        PlayingCardScoreTile(
                            name = teamAName,
                            suit = SEAT_SUITS[0],
                            total = session.teamATotal,
                            lastDelta = lastRound?.teamADelta,
                            isLeader = rounds.isNotEmpty() && session.teamATotal >= session.teamBTotal,
                            isTrailer = rounds.isNotEmpty() && session.teamATotal < session.teamBTotal,
                            modifier = Modifier.weight(1f)
                        )
                        PlayingCardScoreTile(
                            name = teamBName,
                            suit = SEAT_SUITS[1],
                            total = session.teamBTotal,
                            lastDelta = lastRound?.teamBDelta,
                            isLeader = rounds.isNotEmpty() && session.teamBTotal > session.teamATotal,
                            isTrailer = rounds.isNotEmpty() && session.teamBTotal < session.teamATotal,
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (rules.isPartnership) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "$teamAName: ${session.teamATotal}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = ext.goldAccent
                                )
                                Text(
                                    text = "$teamBName: ${session.teamBTotal}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = ext.goldAccent
                                )
                            }
                        }
                        for (row in 0..1) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                for (col in 0..1) {
                                    val seat = row * 2 + col
                                    PlayingCardScoreTile(
                                        name = names[seat],
                                        suit = SEAT_SUITS[seat],
                                        total = totals[seat],
                                        lastDelta = lastRound?.seatDeltas()?.get(seat),
                                        isLeader = rounds.isNotEmpty() && seat == leaderSeat,
                                        isTrailer = rounds.isNotEmpty() && seat == trailerSeat && leaderSeat != trailerSeat,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // CLASSIC LEDGER TABLE
            item {
                Text(
                    text = stringResource(R.string.score_history),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            if (rounds.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
                    ) {
                        Text(
                            text = stringResource(R.string.ledger_empty_hint),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth().padding(24.dp)
                        )
                    }
                }
            } else {
                item {
                    LedgerHeaderRow(names = names, isTeamView = isTeamView)
                }
                items(rounds.reversed(), key = { it.id }) { round ->
                    LedgerDataRow(
                        round = round,
                        isTeamView = isTeamView,
                        onClick = { editingRound = round }
                    )
                }
            }
        }
    }

    if (showEntrySheet) {
        val usedContractsInKingdom = remember(rounds, session.currentKingdom, gameType) {
            if (TrixEngine.isComplexMode(gameType)) {
                emptySet() // Palestinian Complex Free Mode: never lock contracts!
            } else {
                rounds.filter { it.kingdomIndex == session.currentKingdom }
                    .mapNotNull { runCatching { TrixContract.valueOf(it.contractOrBidLabel) }.getOrNull() }
                    .toSet()
            }
        }
        FastRoundEntrySheet(
            gameType = gameType,
            rules = rules,
            playerNames = names,
            currentSeatTotals = totals,
            kingdomIndex = session.currentKingdom,
            usedContractsInKingdom = usedContractsInKingdom,
            onDismiss = { showEntrySheet = false },
            onValidationFailed = {
                audioManager.playSfx(SoundEffect.ERROR, settings.volume, settings.sfxEnabled)
            },
            onSave = { label, payloadJson, result, isManualOverride ->
                val now = System.currentTimeMillis()
                if (now - lastSubmitTime < 650L) return@FastRoundEntrySheet
                lastSubmitTime = now
                showEntrySheet = false
                redoStack.clear()
                scope.launch {
                    val updated = repository.recordRound(
                        sessionId = session.id,
                        kingdomIndex = session.currentKingdom,
                        contractOrBidLabel = label,
                        payloadJson = payloadJson,
                        result = result,
                        isManualOverride = isManualOverride
                    )
                    if (updated != null) {
                        triggerAudioAndCommentary(updated, result, leaderSeat, rounds.size + 1)
                    }
                }
            }
        )
    }

    if (showFinishDialog) {
        AlertDialog(
            onDismissRequest = { showFinishDialog = false },
            title = { Text(stringResource(R.string.score_finish_session)) },
            text = { Text(stringResource(R.string.score_finish_confirm)) },
            confirmButton = {
                Button(onClick = {
                    showFinishDialog = false
                    scope.launch {
                        val updated = repository.finishSessionManually(session.id)
                        if (updated != null) {
                            audioManager.playSfx(SoundEffect.CELEBRATION, settings.volume, settings.sfxEnabled)
                            val phrase = commentaryEngine.pickPhrase(
                                CommentaryCategory.WINNER_ANNOUNCE,
                                settings.commentaryIntensity,
                                updated.winnerLabel
                            )
                            lastCommentary = phrase.arabicText
                            audioManager.playCommentary(phrase, settings.volume, settings.commentaryEnabled)
                        }
                    }
                }) {
                    Text(stringResource(R.string.score_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { showFinishDialog = false }) {
                    Text(stringResource(R.string.score_cancel))
                }
            }
        )
    }

    editingRound?.let { round ->
        EditRoundDialog(
            round = round,
            playerNames = names,
            isTeamView = isTeamView,
            onDismiss = { editingRound = null },
            onSave = { updatedRound, note ->
                editingRound = null
                scope.launch {
                    repository.updateRound(updatedRound, note)
                    audioManager.playSfx(SoundEffect.ROUND_SAVED, settings.volume, settings.sfxEnabled)
                }
            }
        )
    }
}

@Composable
private fun PlayingCardScoreTile(
    name: String,
    suit: PlayingCardSuit,
    total: Int,
    lastDelta: Int?,
    isLeader: Boolean,
    isTrailer: Boolean,
    modifier: Modifier = Modifier
) {
    val ext = LocalLammaColors.current
    val borderColor = when {
        isLeader -> ext.goldAccent
        isTrailer -> CrimsonAccent.copy(alpha = 0.72f)
        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.75f)
    }
    LuxuryPlayingCard(
        suit = suit,
        borderColor = borderColor,
        borderWidthDp = if (isLeader) 2f else 1.1f,
        elevationDp = if (isLeader) 6f else 3f,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                CardCornerPip(suit = suit)
                if (isLeader) {
                    LammaIcon(R.drawable.ic_crown, null, modifier = Modifier.size(19.dp), tint = ext.goldAccent)
                }
            }

            Text(
                text = name,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onSurface
            )

            AnimatedScoreText(
                score = total,
                color = if (isLeader) ext.goldAccent else MaterialTheme.colorScheme.onSurface
            )

            if (lastDelta != null) {
                val deltaText = if (lastDelta > 0) "+$lastDelta" else lastDelta.toString()
                val deltaColor = when {
                    lastDelta > 0 -> PositiveGreen
                    lastDelta < 0 -> CrimsonAccent
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = deltaColor.copy(alpha = 0.12f)
                ) {
                    Text(
                        text = stringResource(R.string.score_last_round_pill, deltaText),
                        style = MaterialTheme.typography.bodyMedium,
                        fontSize = 11.sp,
                        color = deltaColor,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun LedgerHeaderRow(names: List<String>, isTeamView: Boolean) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp),
        color = MaterialTheme.colorScheme.primaryContainer
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.ledger_round_col),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.weight(0.55f)
            )
            if (isTeamView) {
                Text(
                    text = "${names[0]} & ${names[2]}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1.5f)
                )
                Text(
                    text = "${names[1]} & ${names[3]}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1.5f)
                )
            } else {
                for (i in 0..3) {
                    Text(
                        text = names[i],
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun LedgerDataRow(
    round: RoundEntity,
    isTeamView: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = round.roundNumber.toString(),
                style = MaterialTheme.typography.bodyMedium,
                color = LocalLammaColors.current.goldAccent,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(0.55f)
            )
            val cells = if (isTeamView) {
                listOf(round.teamADelta, round.teamBDelta)
            } else {
                round.seatDeltas()
            }
            val weight = if (isTeamView) 1.5f else 1f
            cells.forEach { value ->
                val color = when {
                    value > 0 -> PositiveGreen
                    value < 0 -> CrimsonAccent
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                }
                Text(
                    text = if (value > 0) "+$value" else value.toString(),
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    color = color,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(weight)
                )
            }
        }
    }
}

@Composable
private fun EditRoundDialog(
    round: RoundEntity,
    playerNames: List<String>,
    isTeamView: Boolean,
    onDismiss: () -> Unit,
    onSave: (RoundEntity, String) -> Unit
) {
    val deltas = remember { mutableStateListOf(round.seat0Delta, round.seat1Delta, round.seat2Delta, round.seat3Delta) }
    var teamA by remember { mutableIntStateOf(round.teamADelta) }
    var teamB by remember { mutableIntStateOf(round.teamBDelta) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${stringResource(R.string.score_edit_round)} #${round.roundNumber}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (isTeamView) {
                    NumberStepperRow("${playerNames[0]} & ${playerNames[2]}", teamA, -800, 800, { teamA = it })
                    NumberStepperRow("${playerNames[1]} & ${playerNames[3]}", teamB, -800, 800, { teamB = it })
                } else {
                    for (i in 0..3) {
                        NumberStepperRow(playerNames[i], deltas[i], -800, 800, { deltas[i] = it })
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val updated = if (isTeamView) {
                    round.copy(
                        seat0Delta = teamA,
                        seat1Delta = teamB,
                        seat2Delta = 0,
                        seat3Delta = 0,
                        teamADelta = teamA,
                        teamBDelta = teamB,
                        isManualOverride = true
                    )
                } else {
                    round.copy(
                        seat0Delta = deltas[0],
                        seat1Delta = deltas[1],
                        seat2Delta = deltas[2],
                        seat3Delta = deltas[3],
                        teamADelta = deltas[0] + deltas[2],
                        teamBDelta = deltas[1] + deltas[3],
                        isManualOverride = true
                    )
                }
                onSave(updated, "Manual score correction")
            }) {
                Text(stringResource(R.string.score_confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.score_cancel))
            }
        }
    )
}
