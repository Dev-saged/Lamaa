package com.lamma.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lamma.app.R
import com.lamma.app.domain.engine.SlotState
import com.lamma.app.domain.engine.SmartScoreBalancer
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
import com.lamma.app.ui.theme.CrimsonAccent
import com.lamma.app.ui.theme.GoldPrimary
import com.lamma.app.ui.theme.LocalLammaColors
import com.lamma.app.ui.theme.PositiveGreen
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FastRoundEntrySheet(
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
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.background,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (gameType.isTrix) {
                FastTrixEntryContent(
                    gameType = gameType,
                    rules = rules,
                    playerNames = playerNames,
                    kingdomIndex = kingdomIndex,
                    usedContractsInKingdom = usedContractsInKingdom,
                    onValidationFailed = onValidationFailed,
                    onSave = onSave
                )
            } else {
                FastTarneebEntryContent(
                    gameType = gameType,
                    rules = rules,
                    playerNames = playerNames,
                    currentSeatTotals = currentSeatTotals,
                    onValidationFailed = onValidationFailed,
                    onSave = onSave
                )
            }
            Spacer(Modifier.height(10.dp))
        }
    }
}

private fun defaultTargetForContract(contract: TrixContract, rules: GameRulesConfig): Int = when (contract) {
    TrixContract.COMPLEX -> rules.kingOfHeartsValue + 13 * rules.diamondValue + 4 * rules.queenValue + 13 * rules.collectionValue
    TrixContract.KING_OF_HEARTS -> rules.kingOfHeartsValue
    TrixContract.DIAMONDS -> 13 * rules.diamondValue
    TrixContract.QUEENS -> 4 * rules.queenValue
    TrixContract.COLLECTIONS -> 13 * rules.collectionValue
    TrixContract.TRIX -> rules.trixFirstPoints + rules.trixSecondPoints + rules.trixThirdPoints + rules.trixFourthPoints
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FastTrixEntryContent(
    gameType: GameType,
    rules: GameRulesConfig,
    playerNames: List<String>,
    kingdomIndex: Int,
    usedContractsInKingdom: Set<TrixContract>,
    onValidationFailed: () -> Unit,
    onSave: (label: String, payloadJson: String, result: RoundCalculationResult, isManualOverride: Boolean) -> Unit
) {
    val json = remember { Json { ignoreUnknownKeys = true } }
    val availableContracts = remember(gameType) { TrixEngine.availableContractsForMode(gameType) }
    var selectedContract by remember {
        mutableStateOf(availableContracts.firstOrNull { it !in usedContractsInKingdom } ?: availableContracts.first())
    }
    var useDetailedCards by remember { mutableStateOf(false) }
    var issues by remember { mutableStateOf<List<ValidationIssue>>(emptyList()) }

    val isPartnershipTrix = gameType == GameType.TRIX_PARTNERSHIP || gameType == GameType.TRIX_COMPLEX_PARTNERSHIP
    val slotCount = if (isPartnershipTrix) 2 else 4
    val slotLabels = remember(playerNames, isPartnershipTrix) {
        if (isPartnershipTrix) {
            listOf("${playerNames[0]} & ${playerNames[2]}", "${playerNames[1]} & ${playerNames[3]}")
        } else {
            playerNames
        }
    }

    // Fast Auto-Balance State
    var balanceState by remember(selectedContract, slotCount) {
        mutableStateOf(SmartScoreBalancer.initial(slotCount, defaultTargetForContract(selectedContract, rules)))
    }
    var activeSlot by remember(selectedContract) { mutableIntStateOf(0) }

    // 3-Tap Trix (+500) State
    val tappedOrder = remember(selectedContract) { mutableStateListOf<Int>() }

    // Optional Detailed Cards State
    var kingHolder by remember { mutableIntStateOf(0) }
    var kingDoubler by remember { mutableIntStateOf(-1) }
    val diamonds = remember { mutableStateListOf(4, 3, 3, 3) }
    val queens = remember { mutableStateListOf(1, 1, 1, 1) }
    val collections = remember { mutableStateListOf(4, 3, 3, 3) }

    // Header & Mode Switch
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = stringResource(R.string.score_add_round),
            style = MaterialTheme.typography.titleLarge,
            color = GoldPrimary
        )
        if (selectedContract != TrixContract.TRIX) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChip(
                    selected = !useDetailedCards,
                    onClick = { useDetailedCards = false; issues = emptyList() },
                    label = { Text(stringResource(R.string.fast_mode_quick)) }
                )
                FilterChip(
                    selected = useDetailedCards,
                    onClick = { useDetailedCards = true; issues = emptyList() },
                    label = { Text(stringResource(R.string.fast_mode_cards)) }
                )
            }
        }
    }

    // Contract Selector Chips
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        availableContracts.forEach { contract ->
            FilterChip(
                selected = selectedContract == contract,
                enabled = TrixEngine.isComplexMode(gameType) || contract !in usedContractsInKingdom,
                onClick = {
                    selectedContract = contract
                    issues = emptyList()
                },
                label = { Text(stringResource(contract.labelRes())) }
            )
        }
    }

    ValidationErrorBanner(issues = issues)

    if (selectedContract == TrixContract.TRIX) {
        // 3-Tap Trix (+500) UI
        Text(
            text = stringResource(R.string.fast_trix_tap_hint),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        val rewards = listOf(rules.trixFirstPoints, rules.trixSecondPoints, rules.trixThirdPoints, rules.trixFourthPoints)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            for (row in 0..1) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    for (col in 0..1) {
                        val seat = row * 2 + col
                        val rankIdx = tappedOrder.indexOf(seat)
                        val isPicked = rankIdx >= 0
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .height(84.dp)
                                .clickable {
                                    if (isPicked) {
                                        tappedOrder.remove(seat)
                                    } else if (tappedOrder.size < 4) {
                                        tappedOrder.add(seat)
                                        // Auto-assign 4th player immediately when 3 are picked!
                                        if (tappedOrder.size == 3) {
                                            val remainingSeat = (0..3).first { it !in tappedOrder }
                                            tappedOrder.add(remainingSeat)
                                        }
                                    }
                                },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isPicked) GoldPrimary.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surface
                            ),
                            border = BorderStroke(
                                if (isPicked) 1.8.dp else 1.dp,
                                if (isPicked) GoldPrimary else MaterialTheme.colorScheme.outline
                            )
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = playerNames[seat],
                                    style = MaterialTheme.typography.titleMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(4.dp))
                                if (isPicked) {
                                    Text(
                                        text = "#${rankIdx + 1}  (+${rewards[rankIdx]})",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = GoldPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                } else {
                                    Text(
                                        text = "-",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = { tappedOrder.clear() },
                modifier = Modifier.weight(1f).height(50.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(stringResource(R.string.fast_trix_reset))
            }
            Button(
                enabled = tappedOrder.size == 4,
                onClick = {
                    val input = TrixRoundInput(
                        contract = TrixContract.TRIX,
                        kingdomIndex = kingdomIndex,
                        trixFinishOrderSeats = tappedOrder.toList()
                    )
                    val res = TrixEngine.calculateRound(gameType, input, rules, usedContractsInKingdom)
                    if (res.isValid) {
                        onSave(TrixContract.TRIX.name, json.encodeToString(input), res, false)
                    } else {
                        issues = res.issues
                        onValidationFailed()
                    }
                },
                modifier = Modifier.weight(1.5f).height(50.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(stringResource(R.string.score_save_round), style = MaterialTheme.typography.titleMedium)
            }
        }
    } else if (!useDetailedCards) {
        // ULTRA-FAST NUMBERS AUTO-BALANCE MODE
        // 1. Target / Self-Double quick bar (shown for Complex & King/Queens)
        if (selectedContract == TrixContract.COMPLEX || selectedContract == TrixContract.KING_OF_HEARTS || selectedContract == TrixContract.QUEENS) {
            val baseTarget = defaultTargetForContract(selectedContract, rules)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChip(
                    selected = !balanceState.freeMode && balanceState.targetSum == baseTarget,
                    onClick = { balanceState = SmartScoreBalancer.setTargetSum(balanceState, baseTarget, false) },
                    label = { Text(baseTarget.toString()) }
                )
                if (selectedContract == TrixContract.COMPLEX) {
                    FilterChip(
                        selected = !balanceState.freeMode && balanceState.targetSum == baseTarget - 25,
                        onClick = { balanceState = SmartScoreBalancer.setTargetSum(balanceState, baseTarget - 25, false) },
                        label = { Text(stringResource(R.string.fast_target_queen_self)) }
                    )
                    FilterChip(
                        selected = !balanceState.freeMode && balanceState.targetSum == baseTarget - 50,
                        onClick = { balanceState = SmartScoreBalancer.setTargetSum(balanceState, baseTarget - 50, false) },
                        label = { Text(stringResource(R.string.fast_target_550)) }
                    )
                    FilterChip(
                        selected = !balanceState.freeMode && balanceState.targetSum == baseTarget - 75,
                        onClick = { balanceState = SmartScoreBalancer.setTargetSum(balanceState, baseTarget - 75, false) },
                        label = { Text(stringResource(R.string.fast_target_king_self)) }
                    )
                    FilterChip(
                        selected = !balanceState.freeMode && balanceState.targetSum == baseTarget - 100,
                        onClick = { balanceState = SmartScoreBalancer.setTargetSum(balanceState, baseTarget - 100, false) },
                        label = { Text(stringResource(R.string.fast_target_600)) }
                    )
                }
                FilterChip(
                    selected = balanceState.freeMode,
                    onClick = { balanceState = SmartScoreBalancer.setTargetSum(balanceState, baseTarget, true) },
                    label = { Text(stringResource(R.string.fast_target_free)) }
                )
            }
        }

        // 2. Player / Team Score Slots Grid
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            val rows = if (slotCount == 2) 1 else 2
            for (r in 0 until rows) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    for (c in 0..1) {
                        val idx = r * 2 + c
                        if (idx >= slotCount) continue
                        val slot = balanceState.slots[idx]
                        val isActive = activeSlot == idx
                        val isAuto = slot.state == SlotState.AUTO
                        val displayVal = when {
                            slot.state == SlotState.EMPTY -> "--"
                            slot.value > 0 -> "+${slot.value}"
                            else -> slot.value.toString()
                        }
                        val valueColor = when {
                            slot.state == SlotState.EMPTY -> MaterialTheme.colorScheme.onSurfaceVariant
                            slot.value > 0 -> PositiveGreen
                            slot.value < 0 -> CrimsonAccent
                            else -> MaterialTheme.colorScheme.onSurface
                        }
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { activeSlot = idx },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isActive) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surface
                                }
                            ),
                            border = BorderStroke(
                                if (isActive) 2.dp else 1.dp,
                                if (isActive) GoldPrimary else MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
                            )
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
                                        CardCornerPip(suit = SEAT_SUITS[idx % 4])
                                        Text(
                                        text = slotLabels[idx],
                                        style = MaterialTheme.typography.labelLarge,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    }
                                    if (isAuto) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = GoldPrimary.copy(alpha = 0.22f)
                                        ) {
                                            Text(
                                                text = stringResource(R.string.fast_auto_badge),
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontSize = 11.sp,
                                                color = GoldPrimary,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = displayVal,
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = valueColor
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. Live Balance Status Bar
        val statusColor = when {
            balanceState.isBalanced -> PositiveGreen
            balanceState.allFilled && !balanceState.isBalanced -> CrimsonAccent
            else -> GoldPrimary
        }
        val statusText = when {
            balanceState.isBalanced -> stringResource(R.string.fast_balance_ok, balanceState.currentSum)
            balanceState.allFilled && !balanceState.isBalanced -> stringResource(R.string.fast_balance_diff, balanceState.remaining)
            else -> stringResource(R.string.fast_balance_remaining, balanceState.remaining)
        }
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = statusColor.copy(alpha = 0.14f),
            border = BorderStroke(1.dp, statusColor.copy(alpha = 0.6f))
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = statusText, style = MaterialTheme.typography.labelLarge, color = statusColor)
                Text(
                    text = stringResource(R.string.fast_sign_hint),
                    style = MaterialTheme.typography.bodyMedium,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // 4. Quick Presets Bar (-25, -50, -75, -100, -150, +/-)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            val presets = listOf(-25, -50, -75, -100, -150)
            presets.forEach { preset ->
                FilledTonalButton(
                    onClick = {
                        balanceState = SmartScoreBalancer.setManualValue(balanceState, activeSlot, preset)
                        val nextEmpty = balanceState.slots.indexOfFirst { it.state == SlotState.EMPTY }
                        if (nextEmpty >= 0) activeSlot = nextEmpty
                    },
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f).height(40.dp)
                ) {
                    Text(preset.toString(), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
            Button(
                onClick = { balanceState = SmartScoreBalancer.toggleSign(balanceState, activeSlot) },
                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary),
                modifier = Modifier.weight(1f).height(40.dp)
            ) {
                Text(stringResource(R.string.fast_toggle_sign), fontWeight = FontWeight.Bold, color = Color.Black)
            }
        }

        // 5. Custom In-App Numpad (Zero System Keyboard!)
        CustomInAppNumpad(
            onDigit = { digit ->
                val slot = balanceState.slots[activeSlot]
                val treatEmpty = slot.state != SlotState.MANUAL
                val nextVal = SmartScoreBalancer.appendDigit(slot.value, treatEmpty, digit, defaultNegative = true)
                balanceState = SmartScoreBalancer.setManualValue(balanceState, activeSlot, nextVal)
            },
            onBackspace = {
                val slot = balanceState.slots[activeSlot]
                if (slot.state == SlotState.MANUAL) {
                    val next = SmartScoreBalancer.backspaceDigit(slot.value)
                    balanceState = if (next == null) {
                        SmartScoreBalancer.clearSlot(balanceState, activeSlot)
                    } else {
                        SmartScoreBalancer.setManualValue(balanceState, activeSlot, next)
                    }
                } else {
                    balanceState = SmartScoreBalancer.clearSlot(balanceState, activeSlot)
                }
            },
            onClear = {
                balanceState = SmartScoreBalancer.clearSlot(balanceState, activeSlot)
            },
            onNext = {
                activeSlot = (activeSlot + 1) % slotCount
            }
        )

        // 6. Save Button
        Button(
            enabled = balanceState.isBalanced,
            onClick = {
                val vals = balanceState.values()
                val seatDeltas = if (isPartnershipTrix) {
                    // Store team delta cleanly on seats 0 and 1 so teamA = s0+s2, teamB = s1+s3
                    listOf(vals[0], vals[1], 0, 0)
                } else {
                    vals
                }
                val teamA = if (isPartnershipTrix) vals[0] else vals[0] + vals[2]
                val teamB = if (isPartnershipTrix) vals[1] else vals[1] + vals[3]
                val res = RoundCalculationResult(
                    seatDeltas = seatDeltas,
                    teamADelta = teamA,
                    teamBDelta = teamB,
                    isKaboot = false,
                    isValid = true,
                    summaryLabel = selectedContract.name
                )
                val payload = json.encodeToString(
                    TrixRoundInput(contract = selectedContract, kingdomIndex = kingdomIndex)
                )
                onSave(selectedContract.name, payload, res, balanceState.freeMode)
            },
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            LammaIcon(R.drawable.ic_check, null, tint = MaterialTheme.colorScheme.onPrimary)
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.score_save_round), style = MaterialTheme.typography.titleMedium)
        }
    } else {
        // OPTIONAL SECONDARY DETAILED BY-CARDS MODE
        if (selectedContract == TrixContract.KING_OF_HEARTS || selectedContract == TrixContract.COMPLEX) {
            Text(stringResource(R.string.label_king_holder), style = MaterialTheme.typography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                playerNames.forEachIndexed { idx, name ->
                    FilterChip(selected = kingHolder == idx, onClick = { kingHolder = idx }, label = { Text(name) })
                }
            }
            if (rules.allowDoubling) {
                Text(stringResource(R.string.label_king_doubler), style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(selected = kingDoubler == -1, onClick = { kingDoubler = -1 }, label = { Text(stringResource(R.string.label_none)) })
                    playerNames.forEachIndexed { idx, name ->
                        FilterChip(selected = kingDoubler == idx, onClick = { kingDoubler = idx }, label = { Text(name) })
                    }
                }
            }
        }
        if (selectedContract == TrixContract.DIAMONDS || selectedContract == TrixContract.COMPLEX) {
            Text("${stringResource(R.string.label_diamonds_count)} (${diamonds.sum()}/13)", style = MaterialTheme.typography.labelLarge)
            for (i in 0..3) NumberStepperRow(playerNames[i], diamonds[i], 0, 13, { diamonds[i] = it })
        }
        if (selectedContract == TrixContract.QUEENS || selectedContract == TrixContract.COMPLEX) {
            Text("${stringResource(R.string.label_queens_count)} (${queens.sum()}/4)", style = MaterialTheme.typography.labelLarge)
            for (i in 0..3) NumberStepperRow(playerNames[i], queens[i], 0, 4, { queens[i] = it })
        }
        if (selectedContract == TrixContract.COLLECTIONS || selectedContract == TrixContract.COMPLEX) {
            Text("${stringResource(R.string.label_ltoosh_count)} (${collections.sum()}/13)", style = MaterialTheme.typography.labelLarge)
            for (i in 0..3) NumberStepperRow(playerNames[i], collections[i], 0, 13, { collections[i] = it })
        }
        Button(
            onClick = {
                val input = TrixRoundInput(
                    contract = selectedContract,
                    kingdomIndex = kingdomIndex,
                    kingHolderSeat = kingHolder,
                    kingDoublerSeat = kingDoubler,
                    diamondsBySeat = diamonds.toList(),
                    queensBySeat = queens.toList(),
                    collectionsBySeat = collections.toList()
                )
                val res = TrixEngine.calculateRound(gameType, input, rules, usedContractsInKingdom)
                if (res.isValid) {
                    onSave(selectedContract.name, json.encodeToString(input), res, false)
                } else {
                    issues = res.issues
                    onValidationFailed()
                }
            },
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text(stringResource(R.string.score_save_round), style = MaterialTheme.typography.titleMedium)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FastTarneebEntryContent(
    gameType: GameType,
    rules: GameRulesConfig,
    playerNames: List<String>,
    currentSeatTotals: List<Int>,
    onValidationFailed: () -> Unit,
    onSave: (label: String, payloadJson: String, result: RoundCalculationResult, isManualOverride: Boolean) -> Unit
) {
    val json = remember { Json { ignoreUnknownKeys = true } }
    var issues by remember { mutableStateOf<List<ValidationIssue>>(emptyList()) }

    val isIndividual = gameType == GameType.TARNEEB_SYRIAN_41 ||
        gameType == GameType.TARNEEB_400 ||
        (gameType == GameType.TARNEEB_CUSTOM && !rules.isPartnership)

    var biddingTeam by remember { mutableIntStateOf(0) }
    var teamBid by remember { mutableIntStateOf(rules.minBid.coerceAtLeast(7)) }
    var teamATricks by remember { mutableIntStateOf(7) }
    var multiplier by remember { mutableStateOf(Multiplier.NORMAL) }
    var kabootDeclared by remember { mutableStateOf(false) }

    val indBids = remember { mutableStateListOf(3, 3, 3, 2) }
    var tricksBalance by remember { mutableStateOf(SmartScoreBalancer.initial(4, 13)) }

    Text(
        text = stringResource(R.string.score_add_round),
        style = MaterialTheme.typography.titleLarge,
        color = GoldPrimary
    )

    ValidationErrorBanner(issues = issues)

    if (!isIndividual) {
        val teamAName = "${playerNames[0]} & ${playerNames[2]}"
        val teamBName = "${playerNames[1]} & ${playerNames[3]}"

        // 1. Bidding Team (2 Large Cards)
        Text(stringResource(R.string.label_bidding_team), style = MaterialTheme.typography.labelLarge)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf(0 to teamAName, 1 to teamBName).forEach { (teamIdx, label) ->
                val selected = biddingTeam == teamIdx
                Card(
                    modifier = Modifier.weight(1f).clickable { biddingTeam = teamIdx },
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (selected) GoldPrimary.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surface
                    ),
                    border = BorderStroke(if (selected) 1.8.dp else 1.dp, if (selected) GoldPrimary else MaterialTheme.colorScheme.outline)
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.titleMedium,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp, horizontal = 8.dp)
                    )
                }
            }
        }

        // 2. Instant Bid Tap Row (7..13)
        Text(stringResource(R.string.label_bid_value), style = MaterialTheme.typography.labelLarge)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            for (b in rules.minBid..rules.maxBid) {
                val sel = teamBid == b
                Surface(
                    modifier = Modifier.weight(1f).height(44.dp).clickable {
                        teamBid = b
                        if (b == 13) kabootDeclared = true
                    },
                    shape = RoundedCornerShape(10.dp),
                    color = if (sel) GoldPrimary else MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = b.toString(),
                            fontWeight = FontWeight.Bold,
                            color = if (sel) Color.Black else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // 3. Instant Tricks Tap Grid (0..13) - Auto-fills Team B!
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(stringResource(R.string.fast_tarneeb_team_a_tricks, teamAName), style = MaterialTheme.typography.labelLarge)
            Text(
                text = stringResource(R.string.fast_tarneeb_team_b_auto, teamBName, 13 - teamATricks),
                style = MaterialTheme.typography.bodyMedium,
                color = GoldPrimary
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            for (row in 0..1) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (col in 0..6) {
                        val t = row * 7 + col
                        val sel = teamATricks == t
                        Surface(
                            modifier = Modifier.weight(1f).height(42.dp).clickable { teamATricks = t },
                            shape = RoundedCornerShape(10.dp),
                            color = if (sel) GoldPrimary else MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = t.toString(),
                                    fontWeight = FontWeight.Bold,
                                    color = if (sel) Color.Black else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }

        // Multiplier & Kaboot
        if (gameType == GameType.TARNEEB_EGYPTIAN || (gameType == GameType.TARNEEB_CUSTOM && rules.allowDoubling)) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
            Text(stringResource(R.string.label_kaboot_declared), style = MaterialTheme.typography.bodyLarge)
            Switch(checked = kabootDeclared, onCheckedChange = { kabootDeclared = it })
        }

        // Live Round Preview Card
        val previewInput = TarneebRoundInput(
            biddingTeam = biddingTeam,
            teamBid = teamBid,
            teamATricks = teamATricks,
            teamBTricks = 13 - teamATricks,
            multiplier = multiplier,
            kabootDeclared = kabootDeclared
        )
        val previewResult = TarneebEngine.calculateRound(gameType, previewInput, rules, currentSeatTotals)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
            border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.6f))
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(stringResource(R.string.fast_tarneeb_preview), style = MaterialTheme.typography.labelLarge, color = GoldPrimary)
                Text(
                    text = "${if (previewResult.teamADelta > 0) "+" else ""}${previewResult.teamADelta}  |  ${if (previewResult.teamBDelta > 0) "+" else ""}${previewResult.teamBDelta}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Button(
            onClick = {
                if (previewResult.isValid) {
                    onSave(previewResult.summaryLabel, json.encodeToString(previewInput), previewResult, false)
                } else {
                    issues = previewResult.issues
                    onValidationFailed()
                }
            },
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            LammaIcon(R.drawable.ic_check, null, tint = MaterialTheme.colorScheme.onPrimary)
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.score_save_round), style = MaterialTheme.typography.titleMedium)
        }
    } else {
        // Syrian 41 & Tarneeb 400 (4 Players with Auto-Fill 4th Player Tricks)
        val minSum = TarneebEngine.requiredMinTotalBidForSyrianOr400(currentSeatTotals, rules.use400PointScale)
        val tricksList = tricksBalance.values()
        Text(
            text = "${stringResource(R.string.label_player_bid)}: ${indBids.sum()} (min $minSum)  |  ${stringResource(R.string.label_player_tricks)}: ${tricksList.sum()}/13",
            style = MaterialTheme.typography.labelLarge,
            color = GoldPrimary
        )

        for (i in 0..3) {
            val slot = tricksBalance.slots[i]
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(playerNames[i], style = MaterialTheme.typography.titleMedium)
                        if (slot.state == SlotState.AUTO) {
                            Text(stringResource(R.string.fast_auto_badge), color = GoldPrimary, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                    NumberStepperRow(stringResource(R.string.label_player_bid), indBids[i], rules.minBid, rules.maxBid, { indBids[i] = it })
                    NumberStepperRow(
                        label = stringResource(R.string.label_player_tricks),
                        value = tricksList[i],
                        min = 0,
                        max = 13,
                        onValueChange = { tricksBalance = SmartScoreBalancer.setManualValue(tricksBalance, i, it) }
                    )
                }
            }
        }

        Button(
            onClick = {
                val input = TarneebRoundInput(
                    individualBids = indBids.toList(),
                    individualTricks = tricksBalance.values()
                )
                val res = TarneebEngine.calculateRound(gameType, input, rules, currentSeatTotals)
                if (res.isValid) {
                    onSave(res.summaryLabel, json.encodeToString(input), res, false)
                } else {
                    issues = res.issues
                    onValidationFailed()
                }
            },
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text(stringResource(R.string.score_save_round), style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun CustomInAppNumpad(
    onDigit: (Int) -> Unit,
    onBackspace: () -> Unit,
    onClear: () -> Unit,
    onNext: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        val digitRows = listOf(
            listOf(1, 2, 3),
            listOf(4, 5, 6),
            listOf(7, 8, 9)
        )
        digitRows.forEach { row ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { d ->
                    FilledTonalButton(
                        onClick = { haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove); onDigit(d) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Text(d.toString(), style = MaterialTheme.typography.titleLarge)
                    }
                }
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = onClear,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f).height(48.dp)
            ) {
                Text(stringResource(R.string.fast_clear), fontWeight = FontWeight.Bold)
            }
            FilledTonalButton(
                onClick = { haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove); onDigit(0) },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f).height(48.dp)
            ) {
                Text("0", style = MaterialTheme.typography.titleLarge)
            }
            FilledTonalButton(
                onClick = onBackspace,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(0.75f).height(48.dp)
            ) {
                LammaIcon(R.drawable.ic_back, null)
            }
            Button(
                onClick = { haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove); onNext() },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary),
                modifier = Modifier.weight(1.1f).height(48.dp)
            ) {
                Text(stringResource(R.string.fast_next_player), color = Color.Black, fontWeight = FontWeight.Bold)
            }
        }
    }
}
