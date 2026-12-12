package com.lamma.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
import com.lamma.app.ui.components.ThemeSwatchCard
import com.lamma.app.ui.components.UniformSegmentedControl
import com.lamma.app.ui.components.bouncyClickable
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    activeSession: SessionEntity?,
    currentPreset: ThemePreset,
    onSelectThemePreset: (ThemePreset) -> Unit,
    onResumeSession: (Long) -> Unit,
    onSelectGame: (GameType) -> Unit
) {
    val ext = LocalLammaColors.current
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Trix, 1 = Tarneeb
    var showThemeSheet by remember { mutableStateOf(false) }

    val trixModes = listOf(
        GameType.TRIX_COMPLEX,
        GameType.TRIX_COMPLEX_PARTNERSHIP,
        GameType.TRIX_CLASSIC,
        GameType.TRIX_PARTNERSHIP
    )
    val tarneebModes = listOf(
        GameType.TARNEEB_CLASSIC,
        GameType.TARNEEB_SYRIAN_41,
        GameType.TARNEEB_EGYPTIAN,
        GameType.TARNEEB_400,
        GameType.TARNEEB_CUSTOM
    )
    val visibleModes = if (selectedTab == 0) trixModes else tarneebModes

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Hero Banner with discreet top-end Theme Palette Trigger (Zero Clutter!)
        item {
            Box(modifier = Modifier.fillMaxWidth()) {
                PlayingCardHeroHeader(
                    appName = stringResource(R.string.app_name),
                    subtitle = stringResource(R.string.app_subtitle)
                )
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                        .size(38.dp)
                        .bouncyClickable { showThemeSheet = true },
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    border = BorderStroke(1.dp, ext.goldAccent.copy(alpha = 0.55f))
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            painter = painterResource(R.drawable.ic_palette),
                            contentDescription = stringResource(R.string.home_pick_theme),
                            tint = ext.goldAccent,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }
        }

        // Active Session Quick Resume Banner
        if (activeSession != null) {
            item {
                val activeType = runCatching { GameType.valueOf(activeSession.gameType) }
                    .getOrDefault(GameType.TRIX_COMPLEX)
                Card(
                    modifier = Modifier.fillMaxWidth().bouncyClickable { onResumeSession(activeSession.id) },
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    border = BorderStroke(1.5.dp, ext.goldAccent)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp).fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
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
                                text = activeSession.playerNames().joinToString(" • "),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.78f)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Button(onClick = { onResumeSession(activeSession.id) }, shape = RoundedCornerShape(12.dp)) {
                            LammaIcon(R.drawable.ic_play, null, tint = MaterialTheme.colorScheme.onPrimary)
                        }
                    }
                }
            }
        }

        // Clean 2-Tab Game Family Switcher (Trix | Tarneeb)
        item {
            UniformSegmentedControl(
                options = listOf(
                    0 to stringResource(R.string.section_trix),
                    1 to stringResource(R.string.section_tarneeb)
                ),
                selected = selectedTab,
                onSelect = { selectedTab = it }
            )
        }

        items(visibleModes, key = { it.name }) { mode ->
            GameModePlayingCard(mode = mode, onClick = { onSelectGame(mode) })
        }
    }

    if (showThemeSheet) {
        ModalBottomSheet(
            onDismissRequest = { showThemeSheet = false },
            containerColor = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = stringResource(R.string.settings_deck_style),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ThemeSwatchCard(
                        title = stringResource(R.string.theme_royal_ivory),
                        paperColor = Color(0xFFF6F2EA),
                        primarySwatch = Color(0xFF181A1F),
                        accentSwatch = Color(0xFFC62828),
                        selected = currentPreset == ThemePreset.ROYAL_IVORY,
                        onClick = { onSelectThemePreset(ThemePreset.ROYAL_IVORY); showThemeSheet = false },
                        modifier = Modifier.weight(1f)
                    )
                    ThemeSwatchCard(
                        title = stringResource(R.string.theme_pearl_crimson),
                        paperColor = Color(0xFFF4F5F7),
                        primarySwatch = Color(0xFFB71C1C),
                        accentSwatch = Color(0xFFC59B27),
                        selected = currentPreset == ThemePreset.PEARL_CRIMSON,
                        onClick = { onSelectThemePreset(ThemePreset.PEARL_CRIMSON); showThemeSheet = false },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ThemeSwatchCard(
                        title = stringResource(R.string.theme_warm_diwan),
                        paperColor = Color(0xFFF3EFE6),
                        primarySwatch = Color(0xFF0F5132),
                        accentSwatch = Color(0xFFB8860B),
                        selected = currentPreset == ThemePreset.WARM_DIWAN,
                        onClick = { onSelectThemePreset(ThemePreset.WARM_DIWAN); showThemeSheet = false },
                        modifier = Modifier.weight(1f)
                    )
                    ThemeSwatchCard(
                        title = stringResource(R.string.theme_night_felt),
                        paperColor = Color(0xFF07261E),
                        primarySwatch = Color(0xFFE6C86E),
                        accentSwatch = Color(0xFFE55353),
                        selected = currentPreset == ThemePreset.NIGHT_FELT,
                        onClick = { onSelectThemePreset(ThemePreset.NIGHT_FELT); showThemeSheet = false },
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(14.dp))
            }
        }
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
        modifier = Modifier.fillMaxWidth().bouncyClickable(onClick = onClick)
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
                Spacer(Modifier.height(3.dp))
                Text(
                    text = stringResource(mode.descRes()),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                painter = painterResource(R.drawable.ic_chevron),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
