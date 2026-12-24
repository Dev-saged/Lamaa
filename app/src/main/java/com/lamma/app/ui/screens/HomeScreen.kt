package com.lamma.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lamma.app.R
import com.lamma.app.audio.VoicePackState
import com.lamma.app.data.local.entity.SessionEntity
import com.lamma.app.data.preferences.ThemePreset
import com.lamma.app.data.repository.rules
import com.lamma.app.domain.model.GameType
import com.lamma.app.ui.components.CardCornerPip
import com.lamma.app.ui.components.LammaIcon
import com.lamma.app.ui.components.PlayingCardSuit
import com.lamma.app.ui.components.ThemePickerSheet
import com.lamma.app.ui.components.UniformSegmentedControl
import com.lamma.app.ui.components.VoicePackStatus
import com.lamma.app.ui.components.bouncyClickable
import com.lamma.app.ui.components.descRes
import com.lamma.app.ui.components.number
import com.lamma.app.ui.components.titleRes
import com.lamma.app.ui.motion.staggeredEntrance
import com.lamma.app.ui.theme.LocalLammaColors

private val TRIX_MODES = listOf(
    GameType.TRIX_COMPLEX,
    GameType.TRIX_COMPLEX_PARTNERSHIP,
    GameType.TRIX_CLASSIC,
    GameType.TRIX_PARTNERSHIP
)
private val TARNEEB_MODES = listOf(
    GameType.TARNEEB_CLASSIC,
    GameType.TARNEEB_SYRIAN_41,
    GameType.TARNEEB_EGYPTIAN,
    GameType.TARNEEB_400,
    GameType.TARNEEB_CUSTOM
)

private fun GameType.cardSuit(): PlayingCardSuit = when (this) {
    GameType.TRIX_CLASSIC -> PlayingCardSuit("K", R.drawable.ic_heart, isRed = true)
    GameType.TRIX_COMPLEX -> PlayingCardSuit("Q", R.drawable.ic_diamond, isRed = true)
    GameType.TRIX_PARTNERSHIP -> PlayingCardSuit("A", R.drawable.ic_spade, isRed = false)
    GameType.TRIX_COMPLEX_PARTNERSHIP -> PlayingCardSuit("J", R.drawable.ic_club, isRed = false)
    GameType.TARNEEB_CLASSIC -> PlayingCardSuit("A", R.drawable.ic_spade, isRed = false)
    GameType.TARNEEB_SYRIAN_41 -> PlayingCardSuit("K", R.drawable.ic_club, isRed = false)
    GameType.TARNEEB_EGYPTIAN -> PlayingCardSuit("Q", R.drawable.ic_heart, isRed = true)
    GameType.TARNEEB_400 -> PlayingCardSuit("A", R.drawable.ic_heart, isRed = true)
    GameType.TARNEEB_CUSTOM -> PlayingCardSuit("J", R.drawable.ic_diamond, isRed = true)
}

@Composable
fun HomeScreen(
    activeSession: SessionEntity?,
    currentPreset: ThemePreset,
    voicePackState: VoicePackState,
    onRetryVoicePack: () -> Unit,
    onSelectThemePreset: (ThemePreset) -> Unit,
    onResumeSession: (Long) -> Unit,
    onSelectGame: (GameType) -> Unit
) {
    val ext = LocalLammaColors.current
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var showThemeSheet by rememberSaveable { mutableStateOf(false) }
    val modes = if (selectedTab == 0) TRIX_MODES else TARNEEB_MODES

    LazyColumn(
        modifier = Modifier.fillMaxSize().statusBarsPadding(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item(key = "header") {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = stringResource(R.string.app_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = { showThemeSheet = true }) {
                    LammaIcon(
                        R.drawable.ic_palette,
                        stringResource(R.string.home_pick_theme),
                        tint = ext.goldAccent,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }

        if (voicePackState != VoicePackState.Ready) {
            item(key = "voice") { VoicePackStatus(voicePackState, onRetryVoicePack) }
        }

        if (activeSession != null) {
            item(key = "active") {
                ActiveSessionCard(
                    session = activeSession,
                    onResume = { onResumeSession(activeSession.id) },
                    modifier = Modifier.staggeredEntrance(0)
                )
            }
        }

        item(key = "tabs") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = stringResource(R.string.home_new_session),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                UniformSegmentedControl(
                    options = listOf(
                        0 to stringResource(R.string.section_trix),
                        1 to stringResource(R.string.section_tarneeb)
                    ),
                    selected = selectedTab,
                    onSelect = { selectedTab = it }
                )
            }
        }

        itemsIndexed(modes.chunked(2), key = { _, row -> row.first().name }) { index, row ->
            Row(
                modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max).staggeredEntrance(index + 1),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                row.forEach { mode ->
                    GameModeCard(
                        mode = mode,
                        onClick = { onSelectGame(mode) },
                        modifier = Modifier.weight(1f).fillMaxHeight()
                    )
                }
            }
        }
    }

    if (showThemeSheet) {
        ThemePickerSheet(currentPreset, onSelectThemePreset, onDismiss = { showThemeSheet = false })
    }
}

@Composable
private fun ActiveSessionCard(session: SessionEntity, onResume: () -> Unit, modifier: Modifier = Modifier) {
    val type = remember(session.gameType) {
        runCatching { GameType.valueOf(session.gameType) }.getOrDefault(GameType.TRIX_COMPLEX)
    }
    val names = session.playerNames()
    val totals = session.seatTotals()
    // نفس قاعدة لوحة النتائج: الفرق تُعرض كفريقين إلا في 400
    val teams = remember(session.rulesJson) { session.rules(type).isPartnership } && type != GameType.TARNEEB_400
    val entries = if (teams) {
        listOf(
            "${names[0]} & ${names[2]}" to session.teamATotal,
            "${names[1]} & ${names[3]}" to session.teamBTotal
        )
    } else {
        names.zip(totals)
    }
    val best = entries.maxOf { it.second }
    val anyScore = entries.any { it.second != 0 }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = LocalLammaColors.current.cardFace,
        shadowElevation = 3.dp
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text(
                text = stringResource(R.string.home_active_title, stringResource(type.titleRes())),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            entries.chunked(if (LocalDensity.current.fontScale > 1.25f) 2 else 4).forEach { row ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEach { (name, total) ->
                        Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = number(total),
                                style = MaterialTheme.typography.headlineSmall,
                                maxLines = 1,
                                color = if (anyScore && total == best) LocalLammaColors.current.goldAccent
                                else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = name,
                                style = MaterialTheme.typography.bodyMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            Button(
                onClick = onResume,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
            ) {
                LammaIcon(R.drawable.ic_play, null, tint = MaterialTheme.colorScheme.onPrimary)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.home_resume_active), style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

@Composable
private fun GameModeCard(mode: GameType, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val suit = mode.cardSuit()
    Surface(
        modifier = modifier.bouncyClickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = LocalLammaColors.current.cardFace,
        shadowElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            CardCornerPip(suit = suit)
            Spacer(Modifier.height(4.dp))
            Text(
                text = stringResource(mode.titleRes()),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = stringResource(mode.descRes()),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
