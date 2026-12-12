package com.lamma.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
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

@OptIn(ExperimentalMaterial3Api::class)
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
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 4.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (gameType.isTrix) {
                LuxuryTrixEntryPanel(
                    gameType = gameType,
                    rules = rules,
                    playerNames = playerNames,
                    kingdomIndex = kingdomIndex,
                    usedContractsInKingdom = usedContractsInKingdom,
                    onValidationFailed = onValidationFailed,
                    onSave = onSave
                )
            } else {
                LuxuryTarneebEntryPanel(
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
private fun LuxuryTrixEntryPanel(
    gameType: GameType,
    rules: GameRulesConfig,
    playerNames: List<String>,
    kingdomIndex: Int,
    usedContractsInKingdom: Set<TrixContract>,
    onValidationFailed: () -> Unit,
    onSave: (label: String, payloadJson: String, result: RoundCalculationResult, isManualOverride: Boolean) -> Unit
) {
    val ext = LocalLammaColors.current
    val haptic = LocalHapticFeedback.current
    val json = remember { Json { ignoreUnknownKeys = true } }
    val availableContracts = remember(gameType) { TrixEngine.availableContractsForMode(gameType) }
    val isComplex = TrixEngine.isComplexMode(gameType)

    var selectedContract by remember {
        mutableStateOf(
            if (isComplex) TrixContract.COMPLEX
            else availableContracts.firstOrNull { it !in usedContractsInKingdom } ?: availableContracts.first()
        )
    }
    var useDetailedCards by remember { mutableStateOf(false) }
    var showCeilingOptions by remember { mutableStateOf(false) }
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

    var balanceState by remember(selectedContract, slotCount) {
        mutableStateOf(SmartScoreBalancer.initial(slotCount, defaultTargetForContract(selectedContract, rules)))
    }
    var activeSlot by remember(selectedContract) { mutableIntStateOf(0) }

    // 3-Tap Trix (+500) State
    val tappedOrder = remember(selectedContract) { mutableStateListOf<Int>() }

    // Optional Secondary Detailed Cards State
    var kingHolder by remember { mutableIntStateOf(0) }
    var kingDoubler by remember { mutableIntStateOf(-1) }
    val diamonds = remember { mutableStateListOf(4, 3, 3, 3) }
    val queens = remember { mutableStateListOf(1, 1, 1, 1) }
    val collections = remember { mutableStateListOf(4, 3, 3, 3) }

    // 1. Clean Luxury Header Row
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(
                painter = painterResource(if (selectedContract == TrixContract.TRIX) R.drawable.ic_crown else R.drawable.ic_diamond),
                contentDescription = null,
                tint = if (selectedContract == TrixContract.TRIX) ext.goldAccent else ext.suitRed,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = stringResource(R.string.score_add_round),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold
            )
        }

        if (selectedContract != TrixContract.TRIX) {
            Surface(
                modifier = Modifier.bouncyClickable { useDetailedCards = !useDetailedCards; issues = emptyList() },
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
            ) {
                Text(
                    text = if (useDetailedCards) stringResource(R.string.fast_mode_quick) else stringResource(R.string.fast_mode_cards),
                    style = MaterialTheme.typography.labelLarge,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }
    }

    // 2. Contract Selector (Clean 2-Tab Segmented Bar for Complex, Scrollable Luxury Pills for Classic)
    if (isComplex) {
        UniformSegmentedControl(
            options = listOf(
                TrixContract.COMPLEX to stringResource(R.string.fast_tab_complex_short),
                TrixContract.TRIX to stringResource(R.string.fast_tab_trix_short)
            ),
            selected = selectedContract,
            onSelect = { selectedContract = it; issues = emptyList() }
        )
    } else {
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            availableContracts.forEach { contract ->
                val isSelected = selectedContract == contract
                val isAvailable = contract !in usedContractsInKingdom
                Surface(
                    modifier = Modifier.bouncyClickable(enabled = isAvailable) {
                        selectedContract = contract
                        issues = emptyList()
                    },
                    shape = RoundedCornerShape(14.dp),
                    color = when {
                        isSelected -> MaterialTheme.colorScheme.primary
                        !isAvailable -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                        else -> ext.cardFace
                    },
                    border = BorderStroke(
                        if (isSelected) 1.5.dp else 1.dp,
                        if (isSelected) ext.goldAccent else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                    )
                ) {
                    Text(
                        text = stringResource(contract.labelRes()),
                        style = MaterialTheme.typography.labelLarge,
                        fontSize = 12.sp,
                        color = when {
                            isSelected -> MaterialTheme.colorScheme.onPrimary
                            !isAvailable -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                            else -> MaterialTheme.colorScheme.onSurface
                        },
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                    )
                }
            }
        }
    }

    ValidationErrorBanner(issues = issues)

    if (selectedContract == TrixContract.TRIX) {
        // LUXURY 3-TAP TRIX (+500) PODIUM DECK
        Text(
            text = stringResource(R.string.fast_trix_tap_hint),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        val rewards = listOf(rules.trixFirstPoints, rules.trixSecondPoints, rules.trixThirdPoints, rules.trixFourthPoints)
        val medalColors = listOf(ext.goldAccent, Color(0xFF8E9AAF), Color(0xFFB87333), MaterialTheme.colorScheme.outline)

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            for (row in 0..1) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    for (col in 0..1) {
                        val seat = row * 2 + col
                        val rankIdx = tappedOrder.indexOf(seat)
                        val isPicked = rankIdx >= 0
                        val accent = if (isPicked) medalColors[rankIdx] else MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)

                        LuxuryPlayingCard(
                            suit = SEAT_SUITS[seat],
                            borderColor = accent,
                            borderWidthDp = if (isPicked) 2.2f else 1.1f,
                            elevationDp = if (isPicked) 6f else 2f,
                            modifier = Modifier
                                .weight(1f)
                                .bouncyClickable {
                                    if (isPicked) {
                                        tappedOrder.remove(seat)
                                    } else if (tappedOrder.size < 4) {
                                        tappedOrder.add(seat)
                                        if (tappedOrder.size == 3) {
                                            val remainingSeat = (0..3).first { it !in tappedOrder }
                                            tappedOrder.add(remainingSeat)
                                        }
                                    }
                                }
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CardCornerPip(suit = SEAT_SUITS[seat])
                                    if (isPicked) {
                                        Surface(shape = CircleShape, color = accent) {
                                            Text(
                                                text = "#${rankIdx + 1}",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = playerNames[seat],
                                    style = MaterialTheme.typography.titleMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (isPicked) "+${rewards[rankIdx]}" else "--",
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isPicked) PositiveGreen else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                )
                            }
                        }
                    }
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(
                onClick = { tappedOrder.clear() },
                modifier = Modifier.weight(1f).height(52.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(stringResource(R.string.fast_trix_reset), fontWeight = FontWeight.Bold)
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
                modifier = Modifier.weight(1.6f).height(52.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                LammaIcon(R.drawable.ic_check, null, tint = MaterialTheme.colorScheme.onPrimary)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.score_save_round), style = MaterialTheme.typography.titleMedium)
            }
        }
    } else if (!useDetailedCards) {
        // ============================================================
        // FLAGSHIP LUXURY AUTO-BALANCE CONSOLE (ZERO CLUTTER!)
        // ============================================================

        // 1. Mini Playing-Card Player Score Deck (2x2 or 1x2)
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
                        val suit = SEAT_SUITS[idx % 4]

                        val displayVal = when {
                            slot.state == SlotState.EMPTY -> "--"
                            slot.value > 0 -> "+${slot.value}"
                            else -> slot.value.toString()
                        }
                        val valueColor = when {
                            slot.state == SlotState.EMPTY -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                            slot.value > 0 -> PositiveGreen
                            slot.value < 0 -> CrimsonAccent
                            else -> MaterialTheme.colorScheme.onSurface
                        }
                        val borderColor by animateColorAsState(
                            targetValue = when {
                                isActive -> ext.goldAccent
                                isAuto -> PositiveGreen.copy(alpha = 0.7f)
                                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
                            },
                            label = "slot_border"
                        )
                        val cardBg by animateColorAsState(
                            targetValue = if (isActive) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f) else ext.cardFace,
                            label = "slot_bg"
                        )

                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .bouncyClickable { activeSlot = idx },
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = cardBg),
                            elevation = CardDefaults.cardElevation(defaultElevation = if (isActive) 6.dp else 2.dp),
                            border = BorderStroke(if (isActive) 2.2.dp else 1.dp, borderColor)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        CardCornerPip(suit = suit)
                                        if (isAuto) {
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = PositiveGreen.copy(alpha = 0.16f)
                                            ) {
                                                Text(
                                                    text = stringResource(R.string.fast_auto_badge),
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = PositiveGreen,
                                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }

                                    Text(
                                        text = slotLabels[idx],
                                        style = MaterialTheme.typography.titleMedium,
                                        fontSize = 14.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )

                                    Text(
                                        text = displayVal,
                                        fontSize = 28.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = valueColor
                                    )
                                }
                                // Sleek glowing active indicator bar at card bottom
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(3.5.dp)
                                        .background(if (isActive) ext.goldAccent else Color.Transparent)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. Unified Live Balance & Collapsible Doubling Ceiling Strip
        val baseTarget = defaultTargetForContract(selectedContract, rules)
        val statusColor = when {
            balanceState.isBalanced -> PositiveGreen
            balanceState.allFilled && !balanceState.isBalanced -> CrimsonAccent
            else -> ext.goldAccent
        }
        val statusText = when {
            balanceState.isBalanced -> stringResource(R.string.fast_balance_ok, balanceState.currentSum)
            balanceState.allFilled && !balanceState.isBalanced -> stringResource(R.string.fast_balance_diff, balanceState.remaining)
            else -> stringResource(R.string.fast_balance_remaining, balanceState.remaining)
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = statusColor.copy(alpha = 0.11f),
            border = BorderStroke(1.dp, statusColor.copy(alpha = 0.55f))
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        painter = painterResource(if (balanceState.isBalanced) R.drawable.ic_check else R.drawable.ic_spark),
                        contentDescription = null,
                        tint = statusColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.labelLarge,
                        fontSize = 13.sp,
                        color = statusColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (selectedContract == TrixContract.COMPLEX || selectedContract == TrixContract.KING_OF_HEARTS || selectedContract == TrixContract.QUEENS) {
                    val ceilingLabel = if (balanceState.freeMode) {
                        stringResource(R.string.fast_ceiling_free)
                    } else {
                        balanceState.targetSum.toString()
                    }
                    Surface(
                        modifier = Modifier.bouncyClickable { showCeilingOptions = !showCeilingOptions },
                        shape = RoundedCornerShape(10.dp),
                        color = ext.cardFace,
                        border = BorderStroke(1.dp, ext.goldAccent.copy(alpha = 0.65f))
                    ) {
                        Text(
                            text = stringResource(R.string.fast_ceiling_pill, ceilingLabel),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }

        // Smoothly expandable doubling strip (Hidden by default so screen stays crisp!)
        AnimatedVisibility(
            visible = showCeilingOptions,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            val targets = if (selectedContract == TrixContract.COMPLEX) {
                listOf(
                    (baseTarget to false) to "-500",
                    (baseTarget - 25 to false) to "-525",
                    (baseTarget - 50 to false) to "-550",
                    (baseTarget - 75 to false) to "-575",
                    (baseTarget - 100 to false) to "-600",
                    (baseTarget to true) to stringResource(R.string.fast_target_free)
                )
            } else {
                listOf(
                    (baseTarget to false) to baseTarget.toString(),
                    (baseTarget to true) to stringResource(R.string.fast_target_free)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                targets.forEach { (pair, lbl) ->
                    val (tVal, isFree) = pair
                    val sel = (balanceState.freeMode == isFree) && (isFree || balanceState.targetSum == tVal)
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(36.dp)
                            .bouncyClickable {
                                balanceState = SmartScoreBalancer.setTargetSum(balanceState, tVal, isFree)
                                showCeilingOptions = false
                            },
                        shape = RoundedCornerShape(10.dp),
                        color = if (sel) MaterialTheme.colorScheme.primary else ext.cardFace,
                        border = BorderStroke(1.dp, if (sel) ext.goldAccent else MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = lbl,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (sel) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        // 3. Generous Evenly-Spaced Quick Preset Pills (-25, -50, -75, -100, -150)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(-25, -50, -75, -100, -150).forEach { preset ->
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                        .bouncyClickable {
                            balanceState = SmartScoreBalancer.setManualValue(balanceState, activeSlot, preset)
                            val nextEmpty = balanceState.slots.indexOfFirst { it.state == SlotState.EMPTY }
                            if (nextEmpty >= 0) activeSlot = nextEmpty
                        },
                    shape = RoundedCornerShape(12.dp),
                    color = ext.cardFace,
                    shadowElevation = 2.dp,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f))
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = preset.toString(),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = CrimsonAccent
                        )
                    }
                }
            }
        }

        // 4. Precision 4-Column Architectural Keypad Console
        LuxurySymmetricalKeypad(
            onDigit = { digit ->
                val slot = balanceState.slots[activeSlot]
                val treatEmpty = slot.state != SlotState.MANUAL
                val nextVal = SmartScoreBalancer.appendDigit(slot.value, treatEmpty, digit, defaultNegative = true)
                balanceState = SmartScoreBalancer.setManualValue(balanceState, activeSlot, nextVal)
            },
            onDoubleZero = {
                val slot = balanceState.slots[activeSlot]
                val treatEmpty = slot.state != SlotState.MANUAL
                var nextVal = SmartScoreBalancer.appendDigit(slot.value, treatEmpty, 0, defaultNegative = true)
                nextVal = SmartScoreBalancer.appendDigit(nextVal, false, 0, defaultNegative = true)
                balanceState = SmartScoreBalancer.setManualValue(balanceState, activeSlot, nextVal)
            },
            onToggleSign = {
                balanceState = SmartScoreBalancer.toggleSign(balanceState, activeSlot)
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

        // 5. Elevated Luxury Save Round Button
        val saveBg by animateColorAsState(
            targetValue = if (balanceState.isBalanced) PositiveGreen else MaterialTheme.colorScheme.surfaceVariant,
            label = "save_bg"
        )
        Button(
            enabled = balanceState.isBalanced,
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                val vals = balanceState.values()
                val seatDeltas = if (isPartnershipTrix) listOf(vals[0], vals[1], 0, 0) else vals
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
            colors = ButtonDefaults.buttonColors(
                containerColor = saveBg,
                contentColor = Color.White,
                disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
            ),
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            LammaIcon(
                R.drawable.ic_check,
                null,
                tint = if (balanceState.isBalanced) Color.White else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = if (balanceState.isBalanced) {
                    stringResource(R.string.fast_save_balanced, balanceState.currentSum)
                } else {
                    stringResource(R.string.score_save_round)
                },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold
            )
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
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(stringResource(R.string.score_save_round), style = MaterialTheme.typography.titleMedium)
        }
    }
}

/**
 * Perfectly Aligned 4-Column Luxury Keypad:
 * Left 3 columns: Classic 1-9 + 00/0/Clear numeric matrix (crisp card-white elevated keys)
 * Right 4th column: Dedicated Action Rail (+/- Sign Flip, Backspace, Tall 2-Row "Next" Jump Button)
 */
@Composable
private fun LuxurySymmetricalKeypad(
    onDigit: (Int) -> Unit,
    onDoubleZero: () -> Unit,
    onToggleSign: () -> Unit,
    onBackspace: () -> Unit,
    onClear: () -> Unit,
    onNext: () -> Unit
) {
    val ext = LocalLammaColors.current
    val keyH = 50.dp
    val gap = 8.dp

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(gap)
    ) {
        // Left 3 Columns (Numbers Matrix)
        Column(
            modifier = Modifier.weight(3f),
            verticalArrangement = Arrangement.spacedBy(gap)
        ) {
            listOf(listOf(1, 2, 3), listOf(4, 5, 6), listOf(7, 8, 9)).forEach { row ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(gap)) {
                    row.forEach { d ->
                        KeypadTile(
                            text = d.toString(),
                            containerColor = ext.cardFace,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                            borderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f),
                            modifier = Modifier.weight(1f).height(keyH),
                            onClick = { onDigit(d) }
                        )
                    }
                }
            }
            // Bottom numeric row: Clear | 0 | 00
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(gap)) {
                KeypadTile(
                    text = stringResource(R.string.fast_clear),
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = CrimsonAccent,
                    borderColor = CrimsonAccent.copy(alpha = 0.35f),
                    fontSize = 14.sp,
                    modifier = Modifier.weight(1f).height(keyH),
                    onClick = onClear
                )
                KeypadTile(
                    text = "0",
                    containerColor = ext.cardFace,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    borderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f),
                    modifier = Modifier.weight(1f).height(keyH),
                    onClick = { onDigit(0) }
                )
                KeypadTile(
                    text = "00",
                    containerColor = ext.cardFace,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    borderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f),
                    fontSize = 17.sp,
                    modifier = Modifier.weight(1f).height(keyH),
                    onClick = onDoubleZero
                )
            }
        }

        // Right 4th Column (Action Rail: +/- | Backspace | 2-Row Tall Next)
        Column(
            modifier = Modifier.weight(1.1f),
            verticalArrangement = Arrangement.spacedBy(gap)
        ) {
            KeypadTile(
                text = stringResource(R.string.fast_toggle_sign),
                containerColor = ext.goldAccent,
                contentColor = Color.White,
                borderColor = ext.goldAccent,
                fontSize = 18.sp,
                modifier = Modifier.fillMaxWidth().height(keyH),
                onClick = onToggleSign
            )
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(keyH)
                    .bouncyClickable(onClick = onBackspace),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                shadowElevation = 2.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
            ) {
                Box(contentAlignment = Alignment.Center) {
                    LammaIcon(R.drawable.ic_back, null, tint = MaterialTheme.colorScheme.onSurface)
                }
            }
            // Tall 2-Row "Next Player" Key (height = 50 + 8 + 50 = 108dp)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(108.dp)
                    .bouncyClickable(onClick = onNext),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primary,
                shadowElevation = 4.dp
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp)) {
                    Text(
                        text = stringResource(R.string.fast_next_player),
                        style = MaterialTheme.typography.titleMedium,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onPrimary,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun KeypadTile(
    text: String,
    containerColor: Color,
    contentColor: Color,
    borderColor: Color,
    modifier: Modifier = Modifier,
    fontSize: androidx.compose.ui.unit.TextUnit = 20.sp,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier.bouncyClickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = containerColor,
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = text,
                fontSize = fontSize,
                fontWeight = FontWeight.ExtraBold,
                color = contentColor,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun LuxuryTarneebEntryPanel(
    gameType: GameType,
    rules: GameRulesConfig,
    playerNames: List<String>,
    currentSeatTotals: List<Int>,
    onValidationFailed: () -> Unit,
    onSave: (label: String, payloadJson: String, result: RoundCalculationResult, isManualOverride: Boolean) -> Unit
) {
    val ext = LocalLammaColors.current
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

    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(painterResource(R.drawable.ic_spade), null, tint = ext.suitBlack, modifier = Modifier.size(22.dp))
        Text(
            text = stringResource(R.string.score_add_round),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold
        )
    }

    ValidationErrorBanner(issues = issues)

    if (!isIndividual) {
        val teamAName = "${playerNames[0]} & ${playerNames[2]}"
        val teamBName = "${playerNames[1]} & ${playerNames[3]}"

        // 1. Luxury Playing-Card Team Selector
        Text(stringResource(R.string.label_bidding_team), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf(Triple(0, teamAName, SEAT_SUITS[0]), Triple(1, teamBName, SEAT_SUITS[1])).forEach { (teamIdx, label, suit) ->
                val selected = biddingTeam == teamIdx
                LuxuryPlayingCard(
                    suit = suit,
                    borderColor = if (selected) ext.goldAccent else MaterialTheme.colorScheme.outline.copy(alpha = 0.6f),
                    borderWidthDp = if (selected) 2.2f else 1f,
                    elevationDp = if (selected) 5f else 2f,
                    modifier = Modifier.weight(1f).bouncyClickable { biddingTeam = teamIdx }
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        CardCornerPip(suit = suit)
                        Text(
                            text = label,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // 2. Crisp Horizontal Bid Strip (7..13)
        Text(stringResource(R.string.label_bid_value), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            for (b in rules.minBid..rules.maxBid) {
                val sel = teamBid == b
                Surface(
                    modifier = Modifier.weight(1f).height(46.dp).bouncyClickable {
                        teamBid = b
                        if (b == 13) kabootDeclared = true
                    },
                    shape = RoundedCornerShape(12.dp),
                    color = if (sel) MaterialTheme.colorScheme.primary else ext.cardFace,
                    shadowElevation = if (sel) 4.dp else 1.dp,
                    border = BorderStroke(1.dp, if (sel) ext.goldAccent else MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = b.toString(),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (sel) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // 3. Instant 2-Row Tricks Grid (0..13) with Auto Team B
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(stringResource(R.string.fast_tarneeb_team_a_tricks, teamAName), style = MaterialTheme.typography.labelLarge)
            Surface(shape = RoundedCornerShape(8.dp), color = ext.goldAccent.copy(alpha = 0.14f)) {
                Text(
                    text = stringResource(R.string.fast_tarneeb_team_b_auto, teamBName, 13 - teamATricks),
                    style = MaterialTheme.typography.labelLarge,
                    fontSize = 12.sp,
                    color = ext.goldAccent,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            for (row in 0..1) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (col in 0..6) {
                        val t = row * 7 + col
                        val sel = teamATricks == t
                        Surface(
                            modifier = Modifier.weight(1f).height(42.dp).bouncyClickable { teamATricks = t },
                            shape = RoundedCornerShape(11.dp),
                            color = if (sel) ext.goldAccent else ext.cardFace,
                            border = BorderStroke(1.dp, if (sel) ext.goldAccent else MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = t.toString(),
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (sel) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }

        if (gameType == GameType.TARNEEB_EGYPTIAN || (gameType == GameType.TARNEEB_CUSTOM && rules.allowDoubling)) {
            UniformSegmentedControl(
                options = listOf(
                    Multiplier.NORMAL to stringResource(R.string.label_mult_normal),
                    Multiplier.DOUBLE to stringResource(R.string.label_mult_double),
                    Multiplier.REDOUBLE to stringResource(R.string.label_mult_redouble)
                ),
                selected = multiplier,
                onSelect = { multiplier = it }
            )
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = ext.cardFace,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(stringResource(R.string.label_kaboot_declared), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                Switch(checked = kabootDeclared, onCheckedChange = { kabootDeclared = it })
            }
        }

        // Live Round Outcome Preview Banner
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
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
            border = BorderStroke(1.2.dp, ext.goldAccent.copy(alpha = 0.7f))
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(stringResource(R.string.fast_tarneeb_preview), style = MaterialTheme.typography.labelLarge, color = ext.goldAccent)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    val aCol = if (previewResult.teamADelta >= 0) PositiveGreen else CrimsonAccent
                    val bCol = if (previewResult.teamBDelta >= 0) PositiveGreen else CrimsonAccent
                    Text(
                        text = "${if (previewResult.teamADelta > 0) "+" else ""}${previewResult.teamADelta}",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = aCol
                    )
                    Text("|", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        text = "${if (previewResult.teamBDelta > 0) "+" else ""}${previewResult.teamBDelta}",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = bCol
                    )
                }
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
            colors = ButtonDefaults.buttonColors(containerColor = PositiveGreen, contentColor = Color.White),
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            LammaIcon(R.drawable.ic_check, null, tint = Color.White)
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.score_save_round), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
        }
    } else {
        // SYRIAN 41 & TARNEEB 400 (Clean Luxury Compact Rows + Auto 4th Tricks)
        val minSum = TarneebEngine.requiredMinTotalBidForSyrianOr400(currentSeatTotals, rules.use400PointScale)
        val tricksList = tricksBalance.values()
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = ext.goldAccent.copy(alpha = 0.12f),
            border = BorderStroke(1.dp, ext.goldAccent.copy(alpha = 0.5f))
        ) {
            Text(
                text = "${stringResource(R.string.label_player_bid)}: ${indBids.sum()} (min $minSum)   •   ${stringResource(R.string.label_player_tricks)}: ${tricksList.sum()}/13",
                style = MaterialTheme.typography.labelLarge,
                color = ext.goldAccent,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
            )
        }

        for (i in 0..3) {
            val slot = tricksBalance.slots[i]
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = ext.cardFace),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            CardCornerPip(suit = SEAT_SUITS[i])
                            Text(playerNames[i], style = MaterialTheme.typography.titleMedium)
                        }
                        if (slot.state == SlotState.AUTO) {
                            Surface(shape = RoundedCornerShape(8.dp), color = PositiveGreen.copy(alpha = 0.14f)) {
                                Text(
                                    text = stringResource(R.string.fast_auto_badge),
                                    color = PositiveGreen,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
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
            colors = ButtonDefaults.buttonColors(containerColor = PositiveGreen, contentColor = Color.White),
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            LammaIcon(R.drawable.ic_check, null, tint = Color.White)
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.score_save_round), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
        }
    }
}
