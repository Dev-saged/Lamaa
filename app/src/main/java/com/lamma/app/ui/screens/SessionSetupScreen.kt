package com.lamma.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import com.lamma.app.audio.LammaAudioManager
import com.lamma.app.audio.NameVoice
import com.lamma.app.audio.VoiceRecorderManager
import com.lamma.app.ui.components.NameVoiceSheet
import kotlinx.coroutines.delay
import androidx.compose.runtime.LaunchedEffect
import com.lamma.app.domain.model.bidsAsTeam
import com.lamma.app.ui.components.TEAM_SEAT_ORDER
import com.lamma.app.ui.components.TeamSetup
import com.lamma.app.ui.components.Emblem
import androidx.compose.foundation.BorderStroke
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.lamma.app.R
import com.lamma.app.data.local.entity.PlayerEntity
import com.lamma.app.domain.model.GameRulesConfig
import com.lamma.app.domain.model.GameType
import com.lamma.app.ui.components.LammaIcon
import com.lamma.app.ui.components.NumberStepperRow
import com.lamma.app.ui.components.SeatTable
import com.lamma.app.ui.components.bouncyClickable
import com.lamma.app.ui.components.titleRes
import com.lamma.app.ui.theme.LocalLammaColors
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private const val MAX_NAME_LENGTH = 24

private val RulesSaver = Saver<GameRulesConfig, String>(
    save = { Json.encodeToString(it) },
    restore = { Json.decodeFromString<GameRulesConfig>(it) }
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SessionSetupScreen(
    gameType: GameType,
    savedPlayers: List<PlayerEntity>,
    volume: Float,
    audioManager: LammaAudioManager,
    voiceRecorder: VoiceRecorderManager,
    onBack: () -> Unit,
    onStartSession: (
        playerNames: List<String>,
        rules: GameRulesConfig,
        startingSeat: Int,
        startingKingdom: Int
    ) -> Unit
) {
    val focus = LocalFocusManager.current
    var playerNames by rememberSaveable { mutableStateOf(arrayListOf("", "", "", "")) }
    var seat by rememberSaveable { mutableIntStateOf(0) }
    var rules by rememberSaveable(gameType, stateSaver = RulesSaver) { mutableStateOf(GameRulesConfig.defaultFor(gameType)) }
    var startingSeat by rememberSaveable { mutableIntStateOf(0) }
    var startingKingdom by rememberSaveable { mutableIntStateOf(0) }
    var showRules by rememberSaveable { mutableStateOf(gameType == GameType.TARNEEB_CUSTOM) }
    var showError by rememberSaveable { mutableStateOf(false) }
    var starting by remember { mutableStateOf(false) }

    fun setName(index: Int, value: String) {
        playerNames = ArrayList(playerNames).also { it[index] = value.take(MAX_NAME_LENGTH) }
        showError = false
    }

    val byTeams = !gameType.isTrix && rules.isPartnership
    val partnerOptional = rules.bidsAsTeam(gameType)

    fun nextEmptySeat(): Int? = if (byTeams) {
        TEAM_SEAT_ORDER.firstOrNull { playerNames[it].isBlank() }
    } else {
        (1..4).map { (seat + it) % 4 }.firstOrNull { playerNames[it].isBlank() }
    }

    val chosen = playerNames.map { it.trim() }
    val available = savedPlayers.filter { it.name !in chosen }

    // بعد توقف الكتابة فقط، حتى لا يظهر التنبيه على نصف اسم
    var unknownNames by remember { mutableStateOf(emptyList<String>()) }
    var showNameSheet by remember { mutableStateOf(false) }
    LaunchedEffect(playerNames, showNameSheet) {
        if (showNameSheet) return@LaunchedEffect
        delay(900L)
        unknownNames = playerNames.map { it.trim() }
            .filter { it.length > 1 && audioManager.nameVoice(it) == NameVoice.UNKNOWN }.distinct()
    }
    if (showNameSheet) {
        NameVoiceSheet(unknownNames, volume, audioManager, voiceRecorder, onDismiss = { showNameSheet = false })
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(gameType.titleRes()), style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        LammaIcon(R.drawable.ic_back, stringResource(R.string.action_back))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        bottomBar = {
            Surface(color = MaterialTheme.colorScheme.background) {
                Button(
                    enabled = !starting,
                    onClick = {
                        // من كتب اسم الشريك وحده يصير هو اللاعب الأول
                        val seated = chosen.toMutableList()
                        if (partnerOptional) {
                            for (side in 0..1) if (seated[side].isBlank()) {
                                seated[side] = seated[side + 2]
                                seated[side + 2] = ""
                            }
                        }
                        val written = seated.filter { it.isNotBlank() }
                        val missing = if (partnerOptional) seated.take(2).any { it.isBlank() } else written.size < 4
                        if (missing || written.toSet().size < written.size) {
                            showError = true
                            playerNames.indexOfFirst { it.isBlank() }.takeIf { it >= 0 }?.let { seat = it }
                        } else {
                            starting = true
                            onStartSession(seated, rules, startingSeat, startingKingdom)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .heightIn(min = 56.dp),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    LammaIcon(R.drawable.ic_play, null, tint = MaterialTheme.colorScheme.onPrimary)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.setup_start_session), style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (byTeams) item {
                TeamSetup(
                    names = playerNames,
                    partnerOptional = partnerOptional,
                    isError = showError,
                    onNameChange = { index, value -> setName(index, value) },
                    onSeatFocused = { seat = it }
                )
            } else item {
                SeatTable(
                    names = playerNames,
                    selectedSeat = seat,
                    startingSeat = if (gameType.isTrix) startingSeat else -1,
                    isPartnership = rules.isPartnership,
                    onSelectSeat = { seat = it }
                )
            }

            if (unknownNames.isNotEmpty()) item {
                val colors = LocalLammaColors.current
                Surface(
                    onClick = { showNameSheet = true },
                    shape = RoundedCornerShape(18.dp),
                    color = colors.goldAccent.copy(alpha = 0.12f),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LammaIcon(R.drawable.ic_mic, null, tint = colors.goldAccent)
                        Text(
                            stringResource(R.string.name_voice_missing, unknownNames.joinToString("، ")),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (byTeams) {
                        if (showError) {
                            Text(
                                stringResource(
                                    if (partnerOptional) R.string.setup_error_teams else R.string.setup_error_names
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    } else OutlinedTextField(
                        value = playerNames[seat],
                        onValueChange = { setName(seat, it) },
                        label = { Text(stringResource(R.string.setup_player_hint, seat + 1)) },
                        singleLine = true,
                        isError = showError,
                        supportingText = if (showError) {
                            { Text(stringResource(R.string.setup_error_names)) }
                        } else null,
                        shape = RoundedCornerShape(16.dp),
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words,
                            imeAction = if (nextEmptySeat() != null) ImeAction.Next else ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onNext = { nextEmptySeat()?.let { seat = it } },
                            onDone = { focus.clearFocus() }
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (available.isNotEmpty()) {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            available.take(12).forEach { saved ->
                                AssistChip(
                                    onClick = {
                                        val target = if (byTeams && playerNames[seat].isNotBlank()) nextEmptySeat() ?: seat else seat
                                        setName(target, saved.name)
                                        seat = nextEmptySeat() ?: target
                                    },
                                    label = { Text(saved.name, style = MaterialTheme.typography.bodyMedium) },
                                    modifier = Modifier.heightIn(min = 40.dp)
                                )
                            }
                        }
                    }
                }
            }

            item {
                RulesCard(
                    summary = rulesSummary(gameType, rules),
                    expanded = showRules,
                    onToggle = { showRules = !showRules }
                ) {
                    if (gameType.isTrix) {
                        Text(stringResource(R.string.setup_starting_seat), style = MaterialTheme.typography.labelLarge)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            playerNames.forEachIndexed { index, name ->
                                FilterChip(
                                    selected = startingSeat == index,
                                    onClick = { startingSeat = index },
                                    label = { Text(name.ifBlank { stringResource(R.string.setup_seat_empty, index + 1) }) }
                                )
                            }
                        }
                    }
                    if (gameType.isTrix) {
                        NumberStepperRow(
                            label = stringResource(R.string.setup_starting_kingdom),
                            value = startingKingdom + 1,
                            min = 1,
                            max = 4,
                            onValueChange = { startingKingdom = it - 1 }
                        )
                    }
                if (gameType == GameType.TARNEEB_CUSTOM) {
                    RuleSwitchRow(
                        label = stringResource(R.string.setup_is_partnership),
                        checked = rules.isPartnership,
                        onCheckedChange = { rules = rules.copy(isPartnership = it) }
                    )
                }

                if (!gameType.isTrix) {
                    val targetOptions = if (gameType == GameType.TARNEEB_400 && rules.use400PointScale) {
                        listOf(310, 400, 410, 610)
                    } else {
                        listOf(31, 41, 61, 100)
                    }
                    Text(stringResource(R.string.setup_target_score), style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        targetOptions.forEach { score ->
                            FilterChip(
                                selected = rules.targetScore == score,
                                onClick = { rules = rules.copy(targetScore = score) },
                                label = { Text(score.toString()) }
                            )
                        }
                    }
                }

                if (gameType.isTrix || gameType == GameType.TARNEEB_EGYPTIAN || gameType == GameType.TARNEEB_CUSTOM) {
                    RuleSwitchRow(
                        label = stringResource(
                            if (gameType.isTrix) R.string.setup_allow_doubling else R.string.setup_allow_doubling_tarneeb
                        ),
                        checked = rules.allowDoubling,
                        onCheckedChange = { rules = rules.copy(allowDoubling = it) }
                    )
                }

                if (gameType == GameType.TARNEEB_CLASSIC || gameType == GameType.TARNEEB_EGYPTIAN || gameType == GameType.TARNEEB_CUSTOM) {
                    RuleSwitchRow(
                        label = stringResource(R.string.setup_actual_tricks),
                        checked = rules.awardActualTricksOnSuccess,
                        onCheckedChange = { rules = rules.copy(awardActualTricksOnSuccess = it) }
                    )
                    NumberStepperRow(
                        label = stringResource(R.string.setup_kaboot_bonus),
                        value = rules.kabootDeclaredBonus,
                        min = 13,
                        max = 40,
                        onValueChange = { rules = rules.copy(kabootDeclaredBonus = it) }
                    )
                }

                if (gameType == GameType.TARNEEB_400) {
                    RuleSwitchRow(
                        label = stringResource(R.string.setup_use_400_scale),
                        checked = rules.use400PointScale,
                        onCheckedChange = { use400 ->
                            rules = rules.copy(
                                use400PointScale = use400,
                                targetScore = if (use400) 400 else 41
                            )
                        }
                    )
                    RuleSwitchRow(
                        label = stringResource(R.string.setup_partner_non_neg),
                        checked = rules.requirePartnerNonNegativeToWin,
                        onCheckedChange = { rules = rules.copy(requirePartnerNonNegativeToWin = it) }
                    )
                }
                }
            }
        }
    }
}

@Composable
private fun rulesSummary(gameType: GameType, rules: GameRulesConfig): String {
    val parts = buildList {
        if (gameType == GameType.TARNEEB_CUSTOM) {
            add(stringResource(if (rules.isPartnership) R.string.rules_partnership else R.string.rules_solo))
        }
        if (!gameType.isTrix) add(stringResource(R.string.rules_target, rules.targetScore))
        if (gameType.isTrix || gameType == GameType.TARNEEB_EGYPTIAN || gameType == GameType.TARNEEB_CUSTOM) {
            add(stringResource(if (rules.allowDoubling) R.string.rules_doubling_on else R.string.rules_doubling_off))
        }
    }
    return parts.joinToString("، ")
}

@Composable
private fun RulesCard(summary: String, expanded: Boolean, onToggle: () -> Unit, content: @Composable () -> Unit) {
    val ext = LocalLammaColors.current
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = ext.cardFace,
        border = BorderStroke(1.dp, ext.cardInnerBorder),
        shadowElevation = 3.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .bouncyClickable(onClick = onToggle)
                    .heightIn(min = 64.dp)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Emblem(R.drawable.ic_settings, ext.goldAccent)
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.setup_rules), style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = summary,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = stringResource(if (expanded) R.string.action_hide else R.string.action_edit),
                    style = MaterialTheme.typography.labelLarge,
                    color = ext.goldAccent
                )
            }
            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) { content() }
            }
        }
    }
}

@Composable
private fun RuleSwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
