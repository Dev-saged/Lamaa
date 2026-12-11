package com.lamma.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.lamma.app.R
import com.lamma.app.audio.LammaAudioManager
import com.lamma.app.audio.SoundEffect
import com.lamma.app.data.local.entity.RoundEntity
import com.lamma.app.data.local.entity.SessionEntity
import com.lamma.app.data.preferences.UserSettings
import com.lamma.app.data.repository.LammaRepository
import com.lamma.app.domain.commentary.PalestinianCommentaryEngine
import com.lamma.app.domain.engine.TarneebEngine
import com.lamma.app.domain.engine.TrixEngine
import com.lamma.app.domain.model.GameRulesConfig
import com.lamma.app.domain.model.GameType
import com.lamma.app.domain.model.Multiplier
import com.lamma.app.domain.model.RoundCalculationResult
import com.lamma.app.domain.model.TarneebRoundInput
import com.lamma.app.domain.model.TrixContract
import com.lamma.app.domain.model.TrixRoundInput
import com.lamma.app.domain.model.ValidationIssue
import com.lamma.app.ui.components.CommentaryBanner
import com.lamma.app.ui.components.LammaIcon
import com.lamma.app.ui.components.NumberStepperRow
import com.lamma.app.ui.components.ValidationErrorBanner
import com.lamma.app.ui.components.labelRes
import com.lamma.app.ui.components.titleRes
import com.lamma.app.ui.theme.CrimsonAccent
import com.lamma.app.ui.theme.GoldPrimary
import com.lamma.app.ui.theme.PositiveGreen
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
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

    val scope = rememberCoroutineScope()
    val json = remember { Json { ignoreUnknownKeys = true } }
    val gameType = remember(session.gameType) {
        runCatching { GameType.valueOf(session.gameType) }.getOrDefault(GameType.TRIX_CLASSIC)
    }
    val rules = remember(session.rulesJson) {
        runCatching { json.decodeFromString<GameRulesConfig>(session.rulesJson) }
            .getOrDefault(GameRulesConfig.defaultFor(gameType))
    }

    val redoStack = remember { mutableStateListOf<RoundEntity>() }
    var showEntryDialog by remember { mutableStateOf(false) }
    var editingRound by remember { mutableStateOf<RoundEntity?>(null) }
    var lastCommentary by remember { mutableStateOf("") }
    var lastSubmitTime by remember { mutableStateOf(0L) }

    val names = session.playerNames()
    val totals = session.seatTotals()
    val lastRound = rounds.lastOrNull()
    val isTeamView = rules.isPartnership && !gameType.isTrix && gameType != GameType.TARNEEB_400

    val rankedSeats = remember(totals) {
        (0..3).sortedByDescending { totals[it] }
    }
    val leaderSeat = rankedSeats.first()
    val trailerSeat = rankedSeats.last()

    fun triggerAudioAndCommentary(
        updated: SessionEntity,
        result: RoundCalculationResult,
        prevLeader: Int,
        roundCount: Int
    ) {
        val newTotals = updated.seatTotals()
        val newLeader = (0..3).maxByOrNull { newTotals[it] } ?: 0
        val newTrailer = (0..3).minByOrNull { newTotals[it] } ?: 0
        val leadChanged = prevLeader != newLeader
        val biggestNeg = result.seatDeltas.minOrNull() ?: 0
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
        val targetName = when {
            updated.isFinished -> updated.winnerLabel
            biggestNeg <= (if (gameType.isTrix) -150 else -8) -> names[newTrailer]
            else -> names[newLeader]
        }
        val phrase = commentaryEngine.pickPhrase(category, settings.commentaryIntensity, targetName)
        lastCommentary = phrase.arabicText
        audioManager.playCommentary(phrase, settings.volume, settings.commentaryEnabled)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(stringResource(gameType.titleRes()), style = MaterialTheme.typography.titleMedium)
                        val subtitle = if (gameType.isTrix) {
                            val kingOwner = names[(session.startingSeat + session.currentKingdom) % 4]
                            stringResource(R.string.score_kingdom_label, session.currentKingdom + 1, kingOwner)
                        } else {
                            stringResource(R.string.score_round_label, rounds.size + 1)
                        }
                        Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = GoldPrimary)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        LammaIcon(R.drawable.ic_back, null)
                    }
                },
                actions = {
                    IconButton(
                        enabled = rounds.isNotEmpty(),
                        onClick = {
                            val toRemove = rounds.lastOrNull() ?: return@IconButton
                            scope.launch {
                                redoStack.add(toRemove)
                                repository.deleteRound(toRemove)
                                audioManager.playSfx(SoundEffect.UNDO, settings.volume, settings.sfxEnabled)
                            }
                        }
                    ) {
                        LammaIcon(R.drawable.ic_undo, stringResource(R.string.score_undo))
                    }
                    IconButton(
                        enabled = redoStack.isNotEmpty(),
                        onClick = {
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
                        }
                    ) {
                        LammaIcon(R.drawable.ic_redo, stringResource(R.string.score_redo))
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (lastCommentary.isNotBlank()) {
                item { CommentaryBanner(lastCommentary) }
            }

            if (session.isFinished) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = GoldPrimary.copy(alpha = 0.2f)),
                        border = BorderStroke(1.5.dp, GoldPrimary)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp).fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            LammaIcon(R.drawable.ic_trophy, null, modifier = Modifier.size(34.dp), tint = GoldPrimary)
                            Text(
                                text = stringResource(R.string.score_finished),
                                style = MaterialTheme.typography.titleLarge,
                                color = GoldPrimary
                            )
                            Text(
                                text = stringResource(R.string.score_winner, session.winnerLabel),
                                style = MaterialTheme.typography.titleMedium
                            )
                            Button(onClick = { onStartNewSession(gameType) }) {
                                Text(stringResource(R.string.score_new_session))
                            }
                        }
                    }
                }
            }

            // Live Scoreboard Card (Teams or 4 Players with Prev / Delta / Total & Ranking)
            item {
                if (isTeamView) {
                    val prevA = session.teamATotal - (lastRound?.teamADelta ?: 0)
                    val prevB = session.teamBTotal - (lastRound?.teamBDelta ?: 0)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        TeamScoreCard(
                            title = "${names[0]} & ${names[2]}",
                            prev = prevA,
                            delta = lastRound?.teamADelta ?: 0,
                            total = session.teamATotal,
                            isLeader = session.teamATotal >= session.teamBTotal,
                            modifier = Modifier.weight(1f)
                        )
                        TeamScoreCard(
                            title = "${names[1]} & ${names[3]}",
                            prev = prevB,
                            delta = lastRound?.teamBDelta ?: 0,
                            total = session.teamBTotal,
                            isLeader = session.teamBTotal > session.teamATotal,
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (rules.isPartnership) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "${names[0]} & ${names[2]}: ${session.teamATotal}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = GoldPrimary
                                    )
                                    Text(
                                        text = "${names[1]} & ${names[3]}: ${session.teamBTotal}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = GoldPrimary
                                    )
                                }
                                HorizontalDivider()
                            }
                            Row(modifier = Modifier.fillMaxWidth()) {
                                Text("", modifier = Modifier.weight(1.8f))
                                Text(stringResource(R.string.score_prev), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(0.8f))
                                Text(stringResource(R.string.score_delta), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(0.8f))
                                Text(stringResource(R.string.score_total), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.9f))
                            }
                            rankedSeats.forEachIndexed { rankIdx, seat ->
                                val delta = lastRound?.seatDeltas()?.get(seat) ?: 0
                                val total = totals[seat]
                                val prev = total - delta
                                val badge = when {
                                    rounds.isEmpty() -> ""
                                    seat == leaderSeat -> stringResource(R.string.score_leader)
                                    seat == trailerSeat -> stringResource(R.string.score_trailer)
                                    else -> ""
                                }
                                val badgeColor = if (seat == leaderSeat) GoldPrimary else CrimsonAccent
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1.8f)) {
                                        Text(
                                            text = "${rankIdx + 1}. ${names[seat]}",
                                            style = MaterialTheme.typography.titleMedium
                                        )
                                        if (badge.isNotEmpty()) {
                                            Text(badge, style = MaterialTheme.typography.bodyMedium, color = badgeColor)
                                        }
                                    }
                                    Text(prev.toString(), modifier = Modifier.weight(0.8f))
                                    Text(
                                        text = if (delta > 0) "+$delta" else delta.toString(),
                                        color = when {
                                            delta > 0 -> PositiveGreen
                                            delta < 0 -> CrimsonAccent
                                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                        modifier = Modifier.weight(0.8f)
                                    )
                                    Text(
                                        text = total.toString(),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (seat == leaderSeat && rounds.isNotEmpty()) GoldPrimary else MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(0.9f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Record Round Action Button
            if (!session.isFinished) {
                item {
                    Button(
                        onClick = { showEntryDialog = true },
                        modifier = Modifier.fillMaxWidth().height(54.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        LammaIcon(R.drawable.ic_add, null, tint = MaterialTheme.colorScheme.onPrimary)
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.score_add_round), style = MaterialTheme.typography.titleMedium)
                    }
                }
            }

            // Round History Timeline
            item {
                Text(
                    text = stringResource(R.string.score_history),
                    style = MaterialTheme.typography.titleMedium,
                    color = GoldPrimary
                )
            }
            items(rounds.reversed(), key = { it.id }) { round ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp).fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${stringResource(R.string.score_round_label, round.roundNumber)} - ${round.contractOrBidLabel}",
                                style = MaterialTheme.typography.labelLarge
                            )
                            val summary = if (isTeamView) {
                                "${names[0]}&${names[2]}: ${round.teamADelta} | ${names[1]}&${names[3]}: ${round.teamBDelta}"
                            } else {
                                round.seatDeltas().mapIndexed { i, d -> "${names[i]}: $d" }.joinToString(" | ")
                            }
                            Text(
                                text = summary,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { editingRound = round }) {
                            LammaIcon(R.drawable.ic_edit, stringResource(R.string.score_edit_round))
                        }
                    }
                }
            }
        }
    }

    // Fast Round Entry Dialog
    if (showEntryDialog) {
        val usedContractsInKingdom = remember(rounds, session.currentKingdom) {
            rounds.filter { it.kingdomIndex == session.currentKingdom }
                .mapNotNull { runCatching { TrixContract.valueOf(it.contractOrBidLabel) }.getOrNull() }
                .toSet()
        }
        RoundEntryDialog(
            gameType = gameType,
            rules = rules,
            playerNames = names,
            currentSeatTotals = totals,
            kingdomIndex = session.currentKingdom,
            usedContractsInKingdom = usedContractsInKingdom,
            onDismiss = { showEntryDialog = false },
            onValidationFailed = {
                audioManager.playSfx(SoundEffect.ERROR, settings.volume, settings.sfxEnabled)
            },
            onSave = { label, payloadJson, result, isManualOverride ->
                val now = System.currentTimeMillis()
                if (now - lastSubmitTime < 650L) return@RoundEntryDialog
                lastSubmitTime = now
                showEntryDialog = false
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

    // Edit Past Round Dialog (Manual Correction with Audit Log)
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
private fun TeamScoreCard(
    title: String,
    prev: Int,
    delta: Int,
    total: Int,
    isLeader: Boolean,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(if (isLeader) 1.5.dp else 1.dp, if (isLeader) GoldPrimary else MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, maxLines = 1)
            Text(
                text = total.toString(),
                style = MaterialTheme.typography.headlineMedium,
                color = if (isLeader) GoldPrimary else MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "${stringResource(R.string.score_prev)}: $prev | ${stringResource(R.string.score_delta)}: ${if (delta > 0) "+$delta" else delta}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RoundEntryDialog(
    gameType: GameType,
    rules: GameRulesConfig,
    playerNames: List<String>,
    currentSeatTotals: List<Int>,
    kingdomIndex: Int,
    usedContractsInKingdom: Set<TrixContract>,
    onDismiss: () -> Unit,
    onValidationFailed: () -> Unit,
    onSave: (label: String, payloadJson: String, result: RoundCalculationResult, isManualOverride: Boolean) -> Unit
) {
    val json = remember { Json { ignoreUnknownKeys = true } }
    var issues by remember { mutableStateOf<List<ValidationIssue>>(emptyList()) }

    // Trix State
    val availableContracts = remember(gameType) { TrixEngine.availableContractsForMode(gameType) }
    var selectedContract by remember {
        mutableStateOf(availableContracts.firstOrNull { it !in usedContractsInKingdom } ?: availableContracts.first())
    }
    var kingHolder by remember { mutableIntStateOf(0) }
    var kingDoubler by remember { mutableIntStateOf(-1) }
    val diamonds = remember { mutableStateListOf(4, 3, 3, 3) }
    val queens = remember { mutableStateListOf(1, 1, 1, 1) }
    val collections = remember { mutableStateListOf(4, 3, 3, 3) }
    val trixOrder = remember { mutableStateListOf(0, 1, 2, 3) }

    // Tarneeb State
    var biddingTeam by remember { mutableIntStateOf(0) }
    var teamBid by remember { mutableIntStateOf(7) }
    var teamATricks by remember { mutableIntStateOf(7) }
    var multiplier by remember { mutableStateOf(Multiplier.NORMAL) }
    var kabootDeclared by remember { mutableStateOf(false) }
    val indBids = remember { mutableStateListOf(3, 3, 3, 2) }
    val indTricks = remember { mutableStateListOf(4, 3, 3, 3) }

    val isIndividualTarneeb = gameType == GameType.TARNEEB_SYRIAN_41 ||
        gameType == GameType.TARNEEB_400 ||
        (gameType == GameType.TARNEEB_CUSTOM && !rules.isPartnership)

    fun evaluate(allowOverride: Boolean = false) {
        if (gameType.isTrix) {
            val input = TrixRoundInput(
                contract = selectedContract,
                kingdomIndex = kingdomIndex,
                kingHolderSeat = kingHolder,
                kingDoublerSeat = kingDoubler,
                diamondsBySeat = diamonds.toList(),
                queensBySeat = queens.toList(),
                collectionsBySeat = collections.toList(),
                trixFinishOrderSeats = trixOrder.toList()
            )
            val result = TrixEngine.calculateRound(gameType, input, rules, usedContractsInKingdom)
            if (result.isValid) {
                onSave(selectedContract.name, json.encodeToString(input), result, false)
            } else if (allowOverride) {
                val forced = TrixEngine.calculateRound(gameType, input, rules, emptySet())
                onSave(selectedContract.name, json.encodeToString(input), forced.copy(isValid = true), true)
            } else {
                issues = result.issues
                onValidationFailed()
            }
        } else {
            val input = TarneebRoundInput(
                biddingTeam = biddingTeam,
                teamBid = teamBid,
                teamATricks = teamATricks,
                teamBTricks = 13 - teamATricks,
                multiplier = multiplier,
                kabootDeclared = kabootDeclared,
                individualBids = indBids.toList(),
                individualTricks = indTricks.toList()
            )
            val result = TarneebEngine.calculateRound(gameType, input, rules, currentSeatTotals)
            if (result.isValid) {
                onSave(result.summaryLabel, json.encodeToString(input), result, false)
            } else if (allowOverride) {
                onSave("Override", json.encodeToString(input), result.copy(isValid = true), true)
            } else {
                issues = result.issues
                onValidationFailed()
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.score_add_round)) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ValidationErrorBanner(
                    issues = issues,
                    onManualOverride = if (issues.isNotEmpty()) { { evaluate(allowOverride = true) } } else null
                )

                if (gameType.isTrix) {
                    Text(stringResource(R.string.label_select_contract), style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        availableContracts.forEach { contract ->
                            FilterChip(
                                selected = selectedContract == contract,
                                enabled = contract !in usedContractsInKingdom,
                                onClick = { selectedContract = contract; issues = emptyList() },
                                label = { Text(stringResource(contract.labelRes())) }
                            )
                        }
                    }

                    if (selectedContract == TrixContract.KING_OF_HEARTS || selectedContract == TrixContract.COMPLEX) {
                        Text(stringResource(R.string.label_king_holder), style = MaterialTheme.typography.labelLarge)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            playerNames.forEachIndexed { idx, name ->
                                FilterChip(
                                    selected = kingHolder == idx,
                                    onClick = { kingHolder = idx },
                                    label = { Text(name) }
                                )
                            }
                        }
                        if (rules.allowDoubling) {
                            Text(stringResource(R.string.label_king_doubler), style = MaterialTheme.typography.labelLarge)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                FilterChip(
                                    selected = kingDoubler == -1,
                                    onClick = { kingDoubler = -1 },
                                    label = { Text(stringResource(R.string.label_none)) }
                                )
                                playerNames.forEachIndexed { idx, name ->
                                    FilterChip(
                                        selected = kingDoubler == idx,
                                        onClick = { kingDoubler = idx },
                                        label = { Text(name) }
                                    )
                                }
                            }
                        }
                    }

                    if (selectedContract == TrixContract.DIAMONDS || selectedContract == TrixContract.COMPLEX) {
                        Text("${stringResource(R.string.label_diamonds_count)} (${diamonds.sum()}/13)", style = MaterialTheme.typography.labelLarge)
                        for (i in 0..3) {
                            NumberStepperRow(playerNames[i], diamonds[i], 0, 13, { diamonds[i] = it })
                        }
                    }

                    if (selectedContract == TrixContract.QUEENS || selectedContract == TrixContract.COMPLEX) {
                        Text("${stringResource(R.string.label_queens_count)} (${queens.sum()}/4)", style = MaterialTheme.typography.labelLarge)
                        for (i in 0..3) {
                            NumberStepperRow(playerNames[i], queens[i], 0, 4, { queens[i] = it })
                        }
                    }

                    if (selectedContract == TrixContract.COLLECTIONS || selectedContract == TrixContract.COMPLEX) {
                        Text("${stringResource(R.string.label_ltoosh_count)} (${collections.sum()}/13)", style = MaterialTheme.typography.labelLarge)
                        for (i in 0..3) {
                            NumberStepperRow(playerNames[i], collections[i], 0, 13, { collections[i] = it })
                        }
                    }

                    if (selectedContract == TrixContract.TRIX) {
                        Text(stringResource(R.string.label_trix_order), style = MaterialTheme.typography.labelLarge)
                        val rankLabels = listOf(
                            stringResource(R.string.label_rank_1),
                            stringResource(R.string.label_rank_2),
                            stringResource(R.string.label_rank_3),
                            stringResource(R.string.label_rank_4)
                        )
                        for (rank in 0..3) {
                            Text(rankLabels[rank], style = MaterialTheme.typography.bodyMedium, color = GoldPrimary)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                playerNames.forEachIndexed { seat, name ->
                                    FilterChip(
                                        selected = trixOrder[rank] == seat,
                                        onClick = { trixOrder[rank] = seat },
                                        label = { Text(name) }
                                    )
                                }
                            }
                        }
                    }
                } else if (isIndividualTarneeb) {
                    val minSum = TarneebEngine.requiredMinTotalBidForSyrianOr400(currentSeatTotals, rules.use400PointScale)
                    Text(
                        text = "${stringResource(R.string.label_player_bid)} (${indBids.sum()} / min $minSum) | ${stringResource(R.string.label_player_tricks)} (${indTricks.sum()}/13)",
                        style = MaterialTheme.typography.labelLarge,
                        color = GoldPrimary
                    )
                    for (i in 0..3) {
                        Text(playerNames[i], style = MaterialTheme.typography.titleMedium)
                        NumberStepperRow(stringResource(R.string.label_player_bid), indBids[i], rules.minBid, rules.maxBid, { indBids[i] = it })
                        NumberStepperRow(stringResource(R.string.label_player_tricks), indTricks[i], 0, 13, { indTricks[i] = it })
                    }
                } else {
                    Text(stringResource(R.string.label_bidding_team), style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = biddingTeam == 0,
                            onClick = { biddingTeam = 0 },
                            label = { Text("${playerNames[0]} & ${playerNames[2]}") }
                        )
                        FilterChip(
                            selected = biddingTeam == 1,
                            onClick = { biddingTeam = 1 },
                            label = { Text("${playerNames[1]} & ${playerNames[3]}") }
                        )
                    }
                    NumberStepperRow(stringResource(R.string.label_bid_value), teamBid, rules.minBid, rules.maxBid, { teamBid = it })
                    NumberStepperRow("${playerNames[0]} & ${playerNames[2]} ${stringResource(R.string.label_tricks_won)}", teamATricks, 0, 13, { teamATricks = it })
                    Text(
                        text = "${playerNames[1]} & ${playerNames[3]}: ${13 - teamATricks}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (gameType == GameType.TARNEEB_EGYPTIAN || (gameType == GameType.TARNEEB_CUSTOM && rules.allowDoubling)) {
                        Text(stringResource(R.string.label_multiplier), style = MaterialTheme.typography.labelLarge)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            FilterChip(selected = multiplier == Multiplier.NORMAL, onClick = { multiplier = Multiplier.NORMAL }, label = { Text(stringResource(R.string.label_mult_normal)) })
                            FilterChip(selected = multiplier == Multiplier.DOUBLE, onClick = { multiplier = Multiplier.DOUBLE }, label = { Text(stringResource(R.string.label_mult_double)) })
                            FilterChip(selected = multiplier == Multiplier.REDOUBLE, onClick = { multiplier = Multiplier.REDOUBLE }, label = { Text(stringResource(R.string.label_mult_redouble)) })
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(stringResource(R.string.label_kaboot_declared))
                        Switch(checked = kabootDeclared, onCheckedChange = { kabootDeclared = it })
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { evaluate(allowOverride = false) }) {
                Text(stringResource(R.string.score_save_round))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.score_cancel))
            }
        }
    )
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
                    NumberStepperRow("${playerNames[0]} & ${playerNames[2]}", teamA, -200, 200, { teamA = it })
                    NumberStepperRow("${playerNames[1]} & ${playerNames[3]}", teamB, -200, 200, { teamB = it })
                } else {
                    for (i in 0..3) {
                        NumberStepperRow(playerNames[i], deltas[i], -500, 500, { deltas[i] = it })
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
                        seat2Delta = teamA,
                        seat3Delta = teamB,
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
