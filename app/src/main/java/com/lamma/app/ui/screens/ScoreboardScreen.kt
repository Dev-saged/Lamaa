package com.lamma.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import com.lamma.app.ui.components.felt
import androidx.compose.ui.draw.shadow
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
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
import com.lamma.app.ui.components.CommentaryBanner
import com.lamma.app.ui.components.FastRoundEntrySheet
import com.lamma.app.ui.components.LammaIcon
import com.lamma.app.ui.components.PlayingCardSuit
import com.lamma.app.ui.components.SEAT_SUITS
import com.lamma.app.ui.components.SignedNumberField
import com.lamma.app.ui.components.number
import com.lamma.app.ui.components.signed
import com.lamma.app.ui.components.suitTintColor
import com.lamma.app.ui.components.titleRes
import com.lamma.app.ui.theme.GoldLight
import com.lamma.app.ui.theme.LocalLammaColors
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
    var changingRounds by remember { mutableStateOf(false) }
    var showEntrySheet by remember { mutableStateOf(false) }
    var showFinishDialog by remember { mutableStateOf(false) }
    var editingRound by remember { mutableStateOf<RoundEntity?>(null) }
    val lifecycleOwner = LocalLifecycleOwner.current
    var lastCommentary by remember { mutableStateOf("") }
    var lastSubmitTime by remember { mutableStateOf(0L) }

    val names = session.playerNames()
    val teamAName = "${names[0]} & ${names[2]}"
    val teamBName = "${names[1]} & ${names[3]}"
    val totals = session.seatTotals()
    val lastRound = rounds.lastOrNull()
    val isTeamView = rules.isPartnership && gameType != GameType.TARNEEB_400

    val leaderSeat = (0..3).maxByOrNull { totals[it] } ?: 0

    // الطقطقة عند التأخر: فقط والشاشة ظاهرة، وتتوقف بمجرد خروج التطبيق للخلفية
    LaunchedEffect(session.id, rounds.size, session.isFinished, settings) {
        if (session.isFinished || !settings.idleBanterEnabled || !settings.commentaryEnabled) return@LaunchedEffect
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            delay(95_000L)
            while (true) {
                if (!showEntrySheet && editingRound == null && !showFinishDialog) {
                    val idlePhrase = commentaryEngine.pickIdlePhrase(settings.commentaryIntensity)
                    lastCommentary = idlePhrase.arabicText
                    audioManager.playCommentary(idlePhrase, settings.volume, true)
                }
                delay(115_000L)
            }
        }
    }

    // صوت المعلّق لا يلاحق المستخدم خارج الشاشة
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { audioManager.stopVoice() }

    // يبقى النص ظاهراً أثناء حركة الاختفاء
    var shownCommentary by remember { mutableStateOf("") }
    LaunchedEffect(lastCommentary) {
        if (lastCommentary.isNotBlank()) {
            shownCommentary = lastCommentary
            delay(7_000L)
            lastCommentary = ""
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

        // خسارة الجولة وكبوتها لصاحبها، لا للمتصدر أو الأخير في المجموع
        fun roundNames(pick: (List<Int>) -> Int): List<String> = if (rules.isPartnership) {
            val teams = listOf(result.teamADelta, result.teamBDelta)
            val team = teams.indexOf(pick(teams))
            listOf(names[team], names[team + 2])
        } else {
            listOf(names[result.seatDeltas.indexOf(pick(result.seatDeltas))])
        }

        val targetNamesList = when {
            updated.isFinished -> updated.winnerLabel.split("&", " و ").map { it.trim() }.filter { it.isNotEmpty() }
            category == CommentaryCategory.BIG_LOSS -> roundNames { deltas -> deltas.min() }
            category == CommentaryCategory.KABOOT -> roundNames { deltas -> deltas.max() }
            category == CommentaryCategory.TRAILER_ROAST -> trailerNames
            else -> leaderNames
        }
        val phrase = commentaryEngine.pickPhrase(category, settings.commentaryIntensity, targetNamesList)
        // Dramatic 1.2s delay after round-saved SFX so commentary hits cleanly as phone rests on table
        scope.launch {
            delay(1200L)
            if (settings.commentaryEnabled && lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
                lastCommentary = phrase.arabicText
                audioManager.playCommentary(phrase, settings.volume, true)
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(stringResource(gameType.titleRes()), style = MaterialTheme.typography.titleMedium)
                        val subtitle = if (session.isFinished) {
                            stringResource(R.string.score_finished)
                        } else if (gameType.isTrix) {
                            val kingOwner = if (rules.isPartnership) {
                                if ((session.startingSeat + session.currentKingdom) % 2 == 0) teamAName else teamBName
                            } else {
                                names[(session.startingSeat + session.currentKingdom) % 4]
                            }
                            stringResource(R.string.score_kingdom_label, session.currentKingdom + 1, kingOwner)
                        } else {
                            stringResource(R.string.score_round_label, rounds.size + 1)
                        }
                        Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        LammaIcon(R.drawable.ic_back, stringResource(R.string.action_back))
                    }
                },
                actions = {
                    if (!session.isFinished && rounds.isNotEmpty()) {
                        IconButton(onClick = { showFinishDialog = true }) {
                            LammaIcon(R.drawable.ic_finish, stringResource(R.string.score_finish_session), tint = ext.goldAccent)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        bottomBar = {
            Column(modifier = Modifier.fillMaxWidth()) {
                AnimatedVisibility(
                    visible = lastCommentary.isNotBlank(),
                    enter = fadeIn() + slideInVertically { it / 2 },
                    exit = fadeOut()
                ) {
                    Box(modifier = Modifier.padding(horizontal = 16.dp)) { CommentaryBanner(shownCommentary) }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FilledTonalIconButton(
                        enabled = rounds.isNotEmpty() && !changingRounds,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            val toRemove = rounds.lastOrNull() ?: return@FilledTonalIconButton
                            if (redoStack.any { it.id == toRemove.id }) return@FilledTonalIconButton
                            changingRounds = true
                            scope.launch {
                                try {
                                    repository.deleteRound(toRemove)
                                    redoStack.add(toRemove)
                                } finally {
                                    changingRounds = false
                                }
                                audioManager.playSfx(SoundEffect.UNDO, settings.volume, settings.sfxEnabled)
                            }
                        },
                        modifier = Modifier.size(56.dp)
                    ) {
                        LammaIcon(R.drawable.ic_undo, stringResource(R.string.score_undo), tint = LocalContentColor.current)
                    }

                    Button(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            if (session.isFinished) onStartNewSession(gameType) else showEntrySheet = true
                        },
                        modifier = Modifier.weight(1f).heightIn(min = 56.dp),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        LammaIcon(R.drawable.ic_add, null, tint = MaterialTheme.colorScheme.onPrimary)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (session.isFinished) stringResource(R.string.score_new_session) else stringResource(R.string.score_add_round),
                            style = MaterialTheme.typography.titleMedium
                        )
                    }

                    if (redoStack.isNotEmpty()) FilledTonalIconButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            if (changingRounds) return@FilledTonalIconButton
                            changingRounds = true
                            val toRestore = redoStack.removeAt(redoStack.lastIndex)
                            scope.launch {
                                try {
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
                                } finally {
                                    changingRounds = false
                                }
                                audioManager.playSfx(SoundEffect.ROUND_SAVED, settings.volume, settings.sfxEnabled)
                            }
                        },
                        modifier = Modifier.size(56.dp)
                    ) {
                        LammaIcon(R.drawable.ic_redo, stringResource(R.string.score_redo), tint = LocalContentColor.current)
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
            if (session.isFinished) {
                item {
                    WinnerCard(session.winnerLabel)
                }
            }

            item {
                if (isTeamView) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ScoreTile(
                            name = teamAName,
                            suit = SEAT_SUITS[0],
                            total = session.teamATotal,
                            lastDelta = lastRound?.teamADelta,
                            isLeader = rounds.isNotEmpty() && session.teamATotal >= session.teamBTotal,
                            modifier = Modifier.weight(1f)
                        )
                        ScoreTile(
                            name = teamBName,
                            suit = SEAT_SUITS[1],
                            total = session.teamBTotal,
                            lastDelta = lastRound?.teamBDelta,
                            isLeader = rounds.isNotEmpty() && session.teamBTotal > session.teamATotal,
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        if (rules.isPartnership) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "$teamAName: ${number(session.teamATotal)}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = ext.goldAccent
                                )
                                Text(
                                    text = "$teamBName: ${number(session.teamBTotal)}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = ext.goldAccent
                                )
                            }
                        }
                        for (row in 0..1) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                for (col in 0..1) {
                                    val seat = row * 2 + col
                                    ScoreTile(
                                        name = names[seat],
                                        suit = SEAT_SUITS[seat],
                                        total = totals[seat],
                                        lastDelta = lastRound?.seatDeltas()?.get(seat),
                                        isLeader = rounds.isNotEmpty() && seat == leaderSeat,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (rounds.isEmpty()) {
                item {
                    Text(
                        text = stringResource(R.string.ledger_empty_hint),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 32.dp)
                    )
                }
            } else {
                item {
                    Column(modifier = Modifier.padding(top = 8.dp)) {
                        Text(
                            text = stringResource(R.string.score_history),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = stringResource(R.string.ledger_edit_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                item { Ledger(rounds, names, isTeamView, onEdit = { editingRound = it }) }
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
                            if (settings.commentaryEnabled) {
                                lastCommentary = phrase.arabicText
                                audioManager.playCommentary(phrase, settings.volume, true)
                            }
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
private fun WinnerCard(winner: String) {
    val ext = LocalLammaColors.current
    Box(modifier = Modifier.fillMaxWidth().felt(ext, RoundedCornerShape(28.dp), elevation = 8.dp)) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LammaIcon(R.drawable.ic_trophy, null, modifier = Modifier.size(56.dp), tint = GoldLight)
            Text(stringResource(R.string.score_winner_caption), style = MaterialTheme.typography.bodyLarge, color = ext.onFelt)
            Text(winner, style = MaterialTheme.typography.headlineMedium, color = ext.onFelt, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun ScoreTile(
    name: String,
    suit: PlayingCardSuit,
    total: Int,
    lastDelta: Int?,
    isLeader: Boolean,
    modifier: Modifier = Modifier
) {
    val ext = LocalLammaColors.current
    val content by animateColorAsState(
        if (isLeader) ext.onFelt else MaterialTheme.colorScheme.onSurface,
        label = "tile_content"
    )
    val shape = RoundedCornerShape(24.dp)
    val surface = if (isLeader) {
        Modifier.felt(ext, shape)
    } else {
        Modifier
            .shadow(3.dp, shape)
            .background(ext.cardFace, shape)
            .border(1.dp, ext.cardInnerBorder, shape)
    }
    Box(modifier = modifier.then(surface)) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                LammaIcon(
                    if (isLeader) R.drawable.ic_crown else suit.iconRes,
                    null,
                    modifier = Modifier.size(18.dp),
                    tint = if (isLeader) GoldLight else suitTintColor(suit.isRed)
                )
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = content
                )
            }
            AnimatedScoreText(score = total, color = content)
            if (lastDelta != null) Text(
                text = stringResource(R.string.score_last_round_pill, signed(lastDelta)),
                style = MaterialTheme.typography.bodySmall,
                color = when {
                    isLeader -> ext.onFelt
                    lastDelta > 0 -> ext.positive
                    lastDelta < 0 -> ext.negative
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
        }
    }
}

@Composable
private fun Ledger(rounds: List<RoundEntity>, names: List<String>, isTeamView: Boolean, onEdit: (RoundEntity) -> Unit) {
    val ext = LocalLammaColors.current
    val columns = if (isTeamView) listOf("${names[0]} & ${names[2]}", "${names[1]} & ${names[3]}") else names
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = ext.cardFace,
        border = BorderStroke(1.dp, ext.cardInnerBorder),
        shadowElevation = 3.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 12.dp)) {
                Text(
                    text = stringResource(R.string.ledger_round_col),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.width(32.dp)
                )
                columns.forEach { name ->
                    Text(
                        text = name,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            rounds.asReversed().forEach { round ->
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClickLabel = stringResource(R.string.score_edit_round)) { onEdit(round) }
                        .heightIn(min = 48.dp)
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = round.roundNumber.toString(),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.width(32.dp)
                    )
                    val cells = if (isTeamView) listOf(round.teamADelta, round.teamBDelta) else round.seatDeltas()
                    cells.forEach { value ->
                        Text(
                            text = signed(value),
                            style = MaterialTheme.typography.titleMedium,
                            color = when {
                                value > 0 -> ext.positive
                                value < 0 -> ext.negative
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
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
                    SignedNumberField("${playerNames[0]} & ${playerNames[2]}", teamA, 2000, { teamA = it })
                    SignedNumberField("${playerNames[1]} & ${playerNames[3]}", teamB, 2000, { teamB = it })
                } else {
                    for (i in 0..3) {
                        SignedNumberField(playerNames[i], deltas[i], 2000, { deltas[i] = it })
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
                onSave(updated, "MANUAL_CORRECTION")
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
