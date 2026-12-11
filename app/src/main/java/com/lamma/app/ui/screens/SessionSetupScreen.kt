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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.lamma.app.R
import com.lamma.app.data.local.entity.PlayerEntity
import com.lamma.app.domain.model.GameRulesConfig
import com.lamma.app.domain.model.GameType
import com.lamma.app.ui.components.LammaIcon
import com.lamma.app.ui.components.NumberStepperRow
import com.lamma.app.ui.components.titleRes
import com.lamma.app.ui.theme.CrimsonAccent
import com.lamma.app.ui.theme.GoldPrimary

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SessionSetupScreen(
    gameType: GameType,
    savedPlayers: List<PlayerEntity>,
    onBack: () -> Unit,
    onStartSession: (
        playerNames: List<String>,
        rules: GameRulesConfig,
        startingSeat: Int,
        startingKingdom: Int
    ) -> Unit
) {
    val playerNames = remember { mutableStateListOf("", "", "", "") }
    var activeInputIndex by remember { mutableIntStateOf(0) }
    var rules by remember(gameType) { mutableStateOf(GameRulesConfig.defaultFor(gameType)) }
    var startingSeat by remember { mutableIntStateOf(0) }
    var startingKingdom by remember { mutableIntStateOf(0) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(gameType.titleRes())) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        LammaIcon(R.drawable.ic_back, null)
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = stringResource(R.string.setup_players),
                            style = MaterialTheme.typography.titleMedium,
                            color = GoldPrimary
                        )
                        if (rules.isPartnership) {
                            Text(
                                text = "${stringResource(R.string.setup_team_a)} | ${stringResource(R.string.setup_team_b)}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        for (i in 0..3) {
                            OutlinedTextField(
                                value = playerNames[i],
                                onValueChange = {
                                    playerNames[i] = it
                                    activeInputIndex = i
                                    errorMsg = null
                                },
                                label = { Text(stringResource(R.string.setup_player_hint, i + 1)) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        if (savedPlayers.isNotEmpty()) {
                            Text(
                                text = stringResource(R.string.setup_pick_saved),
                                style = MaterialTheme.typography.labelLarge
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                savedPlayers.take(12).forEach { saved ->
                                    AssistChip(
                                        onClick = {
                                            val emptyIdx = playerNames.indexOfFirst { it.isBlank() }
                                            val target = if (emptyIdx >= 0) emptyIdx else activeInputIndex
                                            playerNames[target] = saved.name
                                            activeInputIndex = (target + 1) % 4
                                        },
                                        label = { Text(saved.name) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = stringResource(R.string.setup_rules),
                            style = MaterialTheme.typography.titleMedium,
                            color = GoldPrimary
                        )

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
                                label = stringResource(R.string.setup_allow_doubling),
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

                        NumberStepperRow(
                            label = stringResource(R.string.setup_starting_seat),
                            value = startingSeat + 1,
                            min = 1,
                            max = 4,
                            onValueChange = { startingSeat = it - 1 }
                        )

                        if (gameType.isTrix) {
                            NumberStepperRow(
                                label = stringResource(R.string.setup_starting_kingdom),
                                value = startingKingdom + 1,
                                min = 1,
                                max = 4,
                                onValueChange = { startingKingdom = it - 1 }
                            )
                        }
                    }
                }
            }

            if (errorMsg != null) {
                item {
                    Text(
                        text = errorMsg!!,
                        color = CrimsonAccent,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            item {
                val namesErrorText = stringResource(R.string.setup_error_names)
                Button(
                    onClick = {
                        val cleaned = playerNames.map { it.trim() }
                        if (cleaned.any { it.isBlank() } || cleaned.toSet().size < 4) {
                            errorMsg = namesErrorText
                        } else {
                            onStartSession(cleaned, rules, startingSeat, startingKingdom)
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    LammaIcon(R.drawable.ic_play, null, tint = MaterialTheme.colorScheme.onPrimary)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.setup_start_session), style = MaterialTheme.typography.titleMedium)
                }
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
