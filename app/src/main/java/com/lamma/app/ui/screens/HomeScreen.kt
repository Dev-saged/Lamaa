package com.lamma.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.lamma.app.R
import com.lamma.app.data.local.entity.SessionEntity
import com.lamma.app.data.preferences.ThemePreset
import com.lamma.app.domain.model.GameType
import com.lamma.app.ui.components.CardCornerPip
import com.lamma.app.ui.components.LammaIcon
import com.lamma.app.ui.components.LuxuryPlayingCard
import com.lamma.app.ui.components.PlayingCardHeroHeader
import com.lamma.app.ui.components.PlayingCardSuit
import com.lamma.app.ui.components.descRes
import com.lamma.app.ui.components.titleRes
import com.lamma.app.ui.theme.LocalLammaColors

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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    activeSession: SessionEntity?,
    currentPreset: ThemePreset,
    onSelectThemePreset: (ThemePreset) -> Unit,
    onResumeSession: (Long) -> Unit,
    onSelectGame: (GameType) -> Unit
) {
    val ext = LocalLammaColors.current
    val trixModes = listOf(
        GameType.TRIX_CLASSIC,
        GameType.TRIX_COMPLEX,
        GameType.TRIX_PARTNERSHIP,
        GameType.TRIX_COMPLEX_PARTNERSHIP
    )
    val tarneebModes = listOf(
        GameType.TARNEEB_CLASSIC,
        GameType.TARNEEB_SYRIAN_41,
        GameType.TARNEEB_EGYPTIAN,
        GameType.TARNEEB_400,
        GameType.TARNEEB_CUSTOM
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Luxury Playing-Card Fanned Hero Header
        item {
            PlayingCardHeroHeader(
                appName = stringResource(R.string.app_name),
                subtitle = stringResource(R.string.app_subtitle)
            )
        }

        // Instant 3 Light Playing-Card Models Switcher
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = stringResource(R.string.home_theme_bar_label),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    FilterChip(
                        selected = currentPreset == ThemePreset.ROYAL_IVORY,
                        onClick = { onSelectThemePreset(ThemePreset.ROYAL_IVORY) },
                        label = { Text(stringResource(R.string.theme_royal_ivory)) }
                    )
                    FilterChip(
                        selected = currentPreset == ThemePreset.PEARL_CRIMSON,
                        onClick = { onSelectThemePreset(ThemePreset.PEARL_CRIMSON) },
                        label = { Text(stringResource(R.string.theme_pearl_crimson)) }
                    )
                    FilterChip(
                        selected = currentPreset == ThemePreset.WARM_DIWAN,
                        onClick = { onSelectThemePreset(ThemePreset.WARM_DIWAN) },
                        label = { Text(stringResource(R.string.theme_warm_diwan)) }
                    )
                }
            }
        }

        if (activeSession != null) {
            item {
                val activeType = runCatching { GameType.valueOf(activeSession.gameType) }
                    .getOrDefault(GameType.TRIX_CLASSIC)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    border = BorderStroke(1.4.dp, ext.goldAccent)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp).fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.home_resume_active),
                                style = MaterialTheme.typography.labelLarge,
                                color = ext.goldAccent
                            )
                            Text(
                                text = stringResource(activeType.titleRes()),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = activeSession.playerNames().joinToString(" - "),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.78f)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Button(onClick = { onResumeSession(activeSession.id) }) {
                            LammaIcon(R.drawable.ic_play, null, tint = MaterialTheme.colorScheme.onPrimary)
                        }
                    }
                }
            }
        }

        item {
            SectionHeader(title = stringResource(R.string.section_trix), iconRes = R.drawable.ic_heart, isRed = true)
        }
        items(trixModes) { mode ->
            GameModePlayingCard(mode = mode, onClick = { onSelectGame(mode) })
        }

        item {
            Spacer(Modifier.height(4.dp))
            SectionHeader(title = stringResource(R.string.section_tarneeb), iconRes = R.drawable.ic_spade, isRed = false)
        }
        items(tarneebModes) { mode ->
            GameModePlayingCard(mode = mode, onClick = { onSelectGame(mode) })
        }
    }
}

@Composable
private fun SectionHeader(title: String, iconRes: Int, isRed: Boolean) {
    val ext = LocalLammaColors.current
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 6.dp)) {
        Icon(
            painter = painterResource(id = iconRes),
            contentDescription = null,
            modifier = Modifier.size(20.dp),
            tint = if (isRed) ext.suitRed else ext.suitBlack
        )
        Spacer(Modifier.width(8.dp))
        Text(text = title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
private fun GameModePlayingCard(mode: GameType, onClick: () -> Unit) {
    val suit = mode.cardSuit()
    LuxuryPlayingCard(
        suit = suit,
        borderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.75f),
        borderWidthDp = 1.1f,
        elevationDp = 3f,
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CardCornerPip(suit = suit)
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(mode.titleRes()),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = stringResource(mode.descRes()),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
