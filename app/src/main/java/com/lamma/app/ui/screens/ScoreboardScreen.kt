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
import com.lamma.app.ui.components.RoundClock
import com.lamma.app.ui.components.RoundClockChip
import com.lamma.app.ui.components.RoundClockSheet
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalView
import com.lamma.app.domain.engine.TarneebEngine
import com.lamma.app.domain.model.TarneebRoundInput
import com.lamma.app.domain.model.bidsAsTeam
import com.lamma.app.domain.model.teamNames
import com.lamma.app.ui.components.TeamBoard
import com.lamma.app.ui.components.teamTitle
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
import androidx.compose.ui.platform.LocalDensity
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
import kotlinx.coroutines.Job
import kotlinx.coroutines.CompletableDeferred
import com.lamma.app.ui.components.KingdomStrip
import com.lamma.app.domain.engine.KingdomStatus
import androidx.compose.runtime.saveable.rememberSaveable
import com.lamma.app.ui.components.StampMoment
import com.lamma.app.ui.components.MomentStamp
import com.lamma.app.domain.commentary.RoundScene
import com.lamma.app.domain.commentary.MatchDirector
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
    onRoundMinutes: (Int) -> Unit,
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
    var editByHand by remember { mutableStateOf(false) }
    var showClockSheet by remember { mutableStateOf(false) }
    val lifecycleOwner = LocalLifecycleOwner.current
    var lastCommentary by remember { mutableStateOf("") }
    var stamp by remember { mutableStateOf<StampMoment?>(null) }
    val director = remember(session.id) { MatchDirector() }
    val talk = remember { mutableStateOf<Job?>(null) }
    var lastSubmitTime by remember { mutableStateOf(0L) }

    val names = session.playerNames()
    val totals = session.seatTotals()
    val lastRound = rounds.lastOrNull()
    val isTeamView = rules.isPartnership && gameType != GameType.TARNEEB_400

    val leaderSeat = (0..3).maxByOrNull { totals[it] } ?: 0

    // صوت المعلّق لا يلاحق المستخدم خارج الشاشة
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { audioManager.stopAll() }

    // يبقى النص ظاهراً أثناء حركة الاختفاء
    var shownCommentary by remember { mutableStateOf("") }
    LaunchedEffect(lastCommentary) {
        if (lastCommentary.isNotBlank()) {
            shownCommentary = lastCommentary
            delay(7_000L)
            lastCommentary = ""
        }
    }

    fun sideNames(side: Int): List<String> =
        if (rules.isPartnership) teamNames(names, side) else listOf(names[side])

    val firstKingdom = rounds.firstOrNull()?.kingdomIndex ?: session.currentKingdom
    fun kingdomAt(roundsPlayed: Int): KingdomStatus =
        TrixEngine.kingdomStatus(gameType, session.startingSeat, firstKingdom, roundsPlayed)
    val kingdom = kingdomAt(rounds.size)

    /** ينتظر المؤثر ثم يتكلم، ويعود عند انتهاء الكلام. يعيد false إن قُطع. */
    suspend fun speak(category: CommentaryCategory, calledNames: List<String>, cueMs: Long): Boolean {
        val phrase = commentaryEngine.pickPhrase(
            category, settings.spokenIntensity, calledNames, audioManager::hasClip
        )
        delay(if (settings.sfxEnabled) cueMs else QUIET_CUE_MS)
        if (!lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) return false
        if (!settings.commentaryEnabled) return true
        lastCommentary = phrase.arabicText
        val done = CompletableDeferred<Boolean>()
        val playing = audioManager.playCommentary(
            phrase, settings.volume, true, withMusic = settings.sfxEnabled, onDone = { done.complete(it) }
        )
        return if (playing) done.await() else true
    }

    // كل اللاعبين بالدور وبترتيب عشوائي، فلا يتكرر اسم قبل أن يُذكر الباقون
    val callQueue = remember(session.id) { ArrayDeque<String>() }
    fun nextCalled(): List<String> {
        if (callQueue.isEmpty()) callQueue.addAll(names.filter { it.isNotBlank() }.shuffled())
        return listOfNotNull(callQueue.removeFirstOrNull())
    }

    fun react(category: CommentaryCategory, cueMs: Long) {
        talk.value?.cancel()
        talk.value = scope.launch { speak(category, nextCalled(), cueMs) }
    }

    val clock = rememberSaveable(session.id, rounds.size, saver = RoundClock.Saver) { RoundClock() }
    val clockRuns = settings.idleBanterEnabled && !session.isFinished
    val limitMs = settings.roundLimitMinutes * 60_000L
    val canNag = !showEntrySheet && editingRound == null && !showFinishDialog

    LaunchedEffect(clock, clock.isPaused, clockRuns, settings, canNag) {
        if (!clockRuns || !settings.commentaryEnabled || clock.isPaused || !canNag) return@LaunchedEffect
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            var nags = 0
            while (true) {
                val left = limitMs - clock.elapsed()
                if (left > WARNING_MS) {
                    // مهلة الدقيقة أقصر من أن يسبقها تنبيه
                    val warns = limitMs >= 2 * 60_000L
                    delay(if (warns) left - WARNING_MS else left)
                    if (!warns) continue
                    talk.value?.join()
                    speak(CommentaryCategory.TIME_WARNING, nextCalled(), 0L)
                } else if (left > 0) {
                    delay(left)
                } else {
                    talk.value?.join()
                    audioManager.playSfx(SoundEffect.WAKE_UP, settings.volume, settings.sfxEnabled)
                    val category = when (nags++ % 4) {
                        2 -> CommentaryCategory.IDLE_SLEEPY
                        else -> CommentaryCategory.TIME_UP
                    }
                    speak(category, nextCalled(), SoundEffect.WAKE_UP.voiceCueMs)
                    delay((limitMs / 3).coerceIn(35_000L, 90_000L))
                }
            }
        }
    }

    val view = LocalView.current
    DisposableEffect(view, settings.keepScreenOn, session.isFinished) {
        view.keepScreenOn = settings.keepScreenOn && !session.isFinished
        onDispose { view.keepScreenOn = false }
    }

    suspend fun announceKingdom(category: CommentaryCategory, next: KingdomStatus) {
        val owner = names[next.ownerSeat]
        audioManager.playSfx(SoundEffect.KINGDOM, settings.volume, settings.sfxEnabled)
        stamp = StampMoment(category, owner, kingdomNumber = next.index + 1)
        speak(category, listOf(owner), SoundEffect.KINGDOM.voiceCueMs)
    }

    fun triggerAudioAndCommentary(updated: SessionEntity, result: RoundCalculationResult, label: String) {
        val scene = RoundScene(
            isTrix = gameType.isTrix,
            targetScore = rules.targetScore,
            totalsBefore = if (rules.isPartnership) listOf(session.teamATotal, session.teamBTotal) else totals,
            deltas = if (rules.isPartnership) listOf(result.teamADelta, result.teamBDelta) else result.seatDeltas,
            earlierDeltas = rounds.map { if (rules.isPartnership) listOf(it.teamADelta, it.teamBDelta) else it.seatDeltas() },
            isKaboot = result.isKaboot,
            isFinished = updated.isFinished,
            isTrixLayout = label == TrixContract.TRIX.name
        )
        val moment = director.read(scene)
        val rival = director.rivalOf(scene, moment)
        val calledNames = when {
            updated.isFinished -> updated.winnerNames()
            // الأول في التركس لاعب واحد حتى في الشراكة
            moment.category == CommentaryCategory.TRIX_FIRST ->
                listOf(names[result.seatDeltas.indexOf(result.seatDeltas.max())])
            else -> sideNames(moment.side)
        }
        val effect = when (moment.category) {
            CommentaryCategory.WINNER_ANNOUNCE -> SoundEffect.CELEBRATION
            CommentaryCategory.KABOOT -> SoundEffect.KABOOT
            CommentaryCategory.COMEBACK_FLIP,
            CommentaryCategory.TRIX_FIRST,
            CommentaryCategory.STREAK -> SoundEffect.COMEBACK
            CommentaryCategory.BIG_LOSS -> SoundEffect.BIG_LOSS
            else -> SoundEffect.ROUND_SAVED
        }
        val next = kingdomAt(rounds.size + 1)
        val entersKingdom = gameType.isTrix && !updated.isFinished && next.passed != kingdom.passed
        audioManager.stopVoice()
        audioManager.playSfx(effect, settings.volume, settings.sfxEnabled)
        stamp = StampMoment(moment.category, calledNames.joinToString(" و "))
        talk.value?.cancel()
        talk.value = scope.launch {
            val completed = speak(moment.category, calledNames, effect.voiceCueMs)
            if (!completed) return@launch
            if (updated.isFinished) {
                delay(BETWEEN_LINES_MS / 2)
                speak(CommentaryCategory.WINNER_CHANT, calledNames, 0L)
                return@launch
            }
            if (rival != null && !entersKingdom) {
                delay(BETWEEN_LINES_MS / 2)
                speak(CommentaryCategory.RIVAL_JAB, sideNames(rival), 0L)
            }
            if (!entersKingdom) return@launch
            delay(BETWEEN_LINES_MS)
            announceKingdom(
                if (next.isLast) CommentaryCategory.LAST_KINGDOM else CommentaryCategory.NEXT_KINGDOM, next
            )
        }
    }

    // افتتاح السهرة: مرة واحدة للجلسة الجديدة، لا عند الرجوع إليها
    var opened by rememberSaveable(session.id) { mutableStateOf(false) }
    LaunchedEffect(session.id) {
        val isNew = rounds.isEmpty() && !session.isFinished &&
            System.currentTimeMillis() - session.createdAt < NEW_SESSION_MS
        if (opened || !isNew) return@LaunchedEffect
        opened = true
        audioManager.playSfx(SoundEffect.GAME_START, settings.volume, settings.sfxEnabled)
        talk.value = scope.launch {
            val completed = speak(CommentaryCategory.GAME_START, emptyList(), SoundEffect.GAME_START.voiceCueMs) &&
                speak(CommentaryCategory.ROLL_CALL, names.filter { it.isNotBlank() }, 0L)
            if (!gameType.isTrix || !completed) return@launch
            delay(BETWEEN_LINES_MS)
            announceKingdom(CommentaryCategory.FIRST_KINGDOM, kingdom)
        }
    }

    Box {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(stringResource(gameType.titleRes()), style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        val subtitle = if (session.isFinished) {
                            stringResource(R.string.score_finished)
                        } else if (gameType.isTrix) {
                            stringResource(
                                R.string.score_kingdom_label,
                                (kingdom.index + 1).toString(), names[kingdom.ownerSeat],
                                kingdom.round.toString(), kingdom.rounds.toString()
                            )
                        } else {
                            stringResource(R.string.score_round_label, rounds.size + 1)
                        }
                        Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        LammaIcon(R.drawable.ic_back, stringResource(R.string.action_back))
                    }
                },
                actions = {
                    if (clockRuns) RoundClockChip(clock, limitMs, onClick = { showClockSheet = true })
                    if (!session.isFinished && rounds.isNotEmpty()) {
                        IconButton(onClick = { showFinishDialog = true }) {
                            LammaIcon(R.drawable.ic_finish, stringResource(R.string.score_finish_session), tint = ext.goldAccent)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
                expandedHeight = TopAppBarDefaults.TopAppBarExpandedHeight * LocalDensity.current.fontScale.coerceIn(1f, 1.6f)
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
                                react(CommentaryCategory.SCORE_FIX, 400L)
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
                    WinnerCard(session.winnerLabel.replace(" & ", stringResource(R.string.team_join)))
                }
            }

            if (gameType.isTrix) {
                item { KingdomStrip(kingdom, session.startingSeat, names, session.isFinished) }
            }

            item {
                if (rules.isPartnership) {
                    TeamBoard(
                        names = names,
                        teamTotals = listOf(session.teamATotal, session.teamBTotal),
                        target = if (gameType.isTrix) 0 else TarneebEngine.targetFor(gameType, rules),
                        partnerTotals = totals.takeIf { gameType == GameType.TARNEEB_400 }
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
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
                item {
                    val owners = if (gameType.isTrix) rounds.indices.map { kingdomAt(it).ownerSeat } else emptyList()
                    val bids = remember(rounds) { rounds.map { it.teamBid(gameType, rules) } }
                    Ledger(rounds, names, rules.isPartnership, owners, bids, onEdit = {
                        editByHand = false
                        editingRound = it
                    })
                }
            }
        }
    }
    MomentStamp(stamp)
    }

    if (showClockSheet) {
        RoundClockSheet(clock, settings.roundLimitMinutes, onRoundMinutes, onDismiss = { showClockSheet = false })
    }

    if (showEntrySheet) {
        val usedContractsInKingdom = remember(rounds, kingdom.index, gameType) {
            if (TrixEngine.isComplexMode(gameType)) {
                emptySet() // Palestinian Complex Free Mode: never lock contracts!
            } else {
                rounds.filter { it.kingdomIndex == kingdom.index }
                    .mapNotNull { runCatching { TrixContract.valueOf(it.contractOrBidLabel) }.getOrNull() }
                    .toSet()
            }
        }
        FastRoundEntrySheet(
            gameType = gameType,
            rules = rules,
            playerNames = names,
            currentSeatTotals = totals,
            kingdomIndex = kingdom.index,
            usedContractsInKingdom = usedContractsInKingdom,
            teamTotals = listOf(session.teamATotal, session.teamBTotal),
            onDismiss = { showEntrySheet = false },
            onValidationFailed = {
                audioManager.playSfx(SoundEffect.ERROR, settings.volume, settings.sfxEnabled)
                react(CommentaryCategory.SCORE_ERROR, 500L)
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
                        kingdomIndex = kingdom.index,
                        contractOrBidLabel = label,
                        payloadJson = payloadJson,
                        result = result,
                        isManualOverride = isManualOverride
                    )
                    if (updated != null) {
                        triggerAudioAndCommentary(updated, result, label)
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
                            talk.value?.cancel()
                            talk.value = scope.launch {
                                speak(
                                    CommentaryCategory.WINNER_ANNOUNCE,
                                    updated.winnerNames(),
                                    SoundEffect.CELEBRATION.voiceCueMs
                                )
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

    val editingBid = editingRound?.takeIf { !editByHand }?.teamBid(gameType, rules)
    if (editingBid != null) {
        val round = editingRound ?: return
        FastRoundEntrySheet(
            gameType = gameType,
            rules = rules,
            playerNames = names,
            currentSeatTotals = totals,
            kingdomIndex = 0,
            usedContractsInKingdom = emptySet(),
            teamTotals = listOf(session.teamATotal - round.teamADelta, session.teamBTotal - round.teamBDelta),
            initialTeamBid = editingBid,
            onEditByHand = { editByHand = true },
            onDismiss = { editingRound = null },
            onValidationFailed = {
                audioManager.playSfx(SoundEffect.ERROR, settings.volume, settings.sfxEnabled)
                react(CommentaryCategory.SCORE_ERROR, 500L)
            },
            onSave = { label, payloadJson, result, _ ->
                editingRound = null
                scope.launch {
                    repository.updateRound(
                        round.copy(
                            contractOrBidLabel = label,
                            payloadJson = payloadJson,
                            seat0Delta = result.seatDeltas[0],
                            seat1Delta = result.seatDeltas[1],
                            seat2Delta = result.seatDeltas[2],
                            seat3Delta = result.seatDeltas[3],
                            teamADelta = result.teamADelta,
                            teamBDelta = result.teamBDelta,
                            isKaboot = result.isKaboot
                        ),
                        "BID_CORRECTION"
                    )
                    audioManager.playSfx(SoundEffect.ROUND_SAVED, settings.volume, settings.sfxEnabled)
                }
            }
        )
    } else editingRound?.let { round ->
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

private const val QUIET_CUE_MS = 400L
private const val BETWEEN_LINES_MS = 1_300L
private const val WARNING_MS = 30_000L
private const val NEW_SESSION_MS = 60_000L

private val roundJson = Json { ignoreUnknownKeys = true }

/** طلب الفريق المسجّل في الجولة، أو null إن كانت النقاط معدّلة باليد ولا تطابقه. */
private fun RoundEntity.teamBid(gameType: GameType, rules: GameRulesConfig): TarneebRoundInput? {
    if (!rules.bidsAsTeam(gameType)) return null
    val input = runCatching { roundJson.decodeFromString<TarneebRoundInput>(payloadJson) }.getOrNull() ?: return null
    val result = TarneebEngine.calculateRound(gameType, input, rules)
    return input.takeIf { result.isValid && result.teamADelta == teamADelta && result.teamBDelta == teamBDelta }
}

private fun SessionEntity.winnerNames(): List<String> =
    winnerLabel.split("&", " و ").map { it.trim() }.filter { it.isNotEmpty() }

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
private fun Ledger(
    rounds: List<RoundEntity>,
    names: List<String>,
    isTeamView: Boolean,
    kingdomOwners: List<Int>,
    bids: List<TarneebRoundInput?>,
    onEdit: (RoundEntity) -> Unit
) {
    val ext = LocalLammaColors.current
    val columns = if (isTeamView) listOf(teamTitle(names, 0), teamTitle(names, 1)) else names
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
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            rounds.indices.reversed().forEach { position ->
                val round = rounds[position]
                val owner = kingdomOwners.getOrNull(position)
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                if (owner != null && owner != kingdomOwners.getOrNull(position + 1)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(ext.goldAccent.copy(alpha = 0.12f))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LammaIcon(R.drawable.ic_crown, null, modifier = Modifier.size(18.dp), tint = ext.goldAccent)
                        Text(
                            stringResource(R.string.kingdom_of, names[owner]),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClickLabel = stringResource(R.string.score_edit_round)) { onEdit(round) }
                        .heightIn(min = 48.dp)
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = round.roundNumber.toString(),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.width(32.dp)
                    )
                    val cells = if (isTeamView) listOf(round.teamADelta, round.teamBDelta) else round.seatDeltas()
                    cells.forEachIndexed { side, value ->
                        Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = signed(value),
                                style = MaterialTheme.typography.titleMedium,
                                color = when {
                                    value > 0 -> ext.positive
                                    value < 0 -> ext.negative
                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                maxLines = 1
                            )
                            bids[position]?.takeIf { it.biddingTeam == side }?.let { bid ->
                                Text(
                                    text = stringResource(R.string.team_bid_note, number(bid.teamBid)),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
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
                    SignedNumberField(teamTitle(playerNames, 0), teamA, 2000, { teamA = it })
                    SignedNumberField(teamTitle(playerNames, 1), teamB, 2000, { teamB = it })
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
