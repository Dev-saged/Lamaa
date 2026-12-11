package com.lamma.app.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.lamma.app.BuildConfig
import com.lamma.app.R
import com.lamma.app.audio.LammaAudioManager
import com.lamma.app.audio.SoundEffect
import com.lamma.app.data.backup.BackupManager
import com.lamma.app.data.local.entity.PlayerEntity
import com.lamma.app.data.preferences.ThemePreset
import com.lamma.app.data.preferences.UserPreferencesRepository
import com.lamma.app.data.preferences.UserSettings
import com.lamma.app.domain.commentary.CommentaryCategory
import com.lamma.app.domain.commentary.CommentaryIntensity
import com.lamma.app.domain.commentary.PalestinianCommentaryEngine
import com.lamma.app.ui.components.LammaIcon
import com.lamma.app.ui.theme.CrimsonAccent
import com.lamma.app.ui.theme.LocalLammaColors
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    settings: UserSettings,
    savedPlayers: List<PlayerEntity>,
    preferences: UserPreferencesRepository,
    backupManager: BackupManager,
    audioManager: LammaAudioManager,
    commentaryEngine: PalestinianCommentaryEngine,
    onDeletePlayer: (PlayerEntity) -> Unit,
    onLanguageChanged: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val ext = LocalLammaColors.current
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var customAudioCount by remember { mutableIntStateOf(audioManager.listCustomAudioCount()) }
    val bundledVoiceCount = remember { audioManager.bundledVoicePackCount() }

    val backupSuccessText = stringResource(R.string.settings_backup_success)
    val restoreSuccessText = stringResource(R.string.settings_restore_success)
    val backupErrorText = stringResource(R.string.settings_backup_error)

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    val data = backupManager.exportToJson()
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(data.toByteArray(Charsets.UTF_8))
                    }
                }.onSuccess { statusMessage = backupSuccessText }
                    .onFailure { statusMessage = backupErrorText }
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    val raw = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() } ?: ""
                    backupManager.importFromJson(raw).getOrThrow()
                }.onSuccess { statusMessage = restoreSuccessText }
                    .onFailure { statusMessage = backupErrorText }
            }
        }
    }

    val audioImportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            val filename = "clip_${System.currentTimeMillis()}.mp3"
            if (audioManager.importLocalAudioClip(uri, filename)) {
                customAudioCount = audioManager.listCustomAudioCount()
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = stringResource(R.string.settings_title),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }

        if (statusMessage != null) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = ext.goldAccent.copy(alpha = 0.14f)),
                    border = BorderStroke(1.dp, ext.goldAccent)
                ) {
                    Text(statusMessage!!, modifier = Modifier.padding(12.dp))
                }
            }
        }

        // Language & 3 Light Playing-Card Themes
        item {
            SettingsCard(title = stringResource(R.string.settings_language)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = settings.languageCode == "ar",
                        onClick = {
                            scope.launch { preferences.setLanguage("ar") }
                            onLanguageChanged("ar")
                        },
                        label = { Text(stringResource(R.string.settings_lang_ar)) }
                    )
                    FilterChip(
                        selected = settings.languageCode == "en",
                        onClick = {
                            scope.launch { preferences.setLanguage("en") }
                            onLanguageChanged("en")
                        },
                        label = { Text(stringResource(R.string.settings_lang_en)) }
                    )
                }

                Text(stringResource(R.string.settings_theme), style = MaterialTheme.typography.labelLarge)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    FilterChip(
                        selected = settings.themePreset == ThemePreset.ROYAL_IVORY,
                        onClick = { scope.launch { preferences.setThemePreset(ThemePreset.ROYAL_IVORY) } },
                        label = { Text(stringResource(R.string.theme_royal_ivory)) }
                    )
                    FilterChip(
                        selected = settings.themePreset == ThemePreset.PEARL_CRIMSON,
                        onClick = { scope.launch { preferences.setThemePreset(ThemePreset.PEARL_CRIMSON) } },
                        label = { Text(stringResource(R.string.theme_pearl_crimson)) }
                    )
                    FilterChip(
                        selected = settings.themePreset == ThemePreset.WARM_DIWAN,
                        onClick = { scope.launch { preferences.setThemePreset(ThemePreset.WARM_DIWAN) } },
                        label = { Text(stringResource(R.string.theme_warm_diwan)) }
                    )
                    FilterChip(
                        selected = settings.themePreset == ThemePreset.NIGHT_FELT,
                        onClick = { scope.launch { preferences.setThemePreset(ThemePreset.NIGHT_FELT) } },
                        label = { Text(stringResource(R.string.theme_night_felt)) }
                    )
                }
            }
        }

        // Audio & Palestinian Commentary
        item {
            SettingsCard(title = stringResource(R.string.settings_audio)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(stringResource(R.string.settings_sfx_enabled))
                    Switch(
                        checked = settings.sfxEnabled,
                        onCheckedChange = { scope.launch { preferences.setSfxEnabled(it) } }
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(stringResource(R.string.settings_commentary_enabled))
                    Switch(
                        checked = settings.commentaryEnabled,
                        onCheckedChange = { scope.launch { preferences.setCommentaryEnabled(it) } }
                    )
                }

                Text("${stringResource(R.string.settings_volume)}: ${(settings.volume * 100).toInt()}%")
                Slider(
                    value = settings.volume,
                    onValueChange = { scope.launch { preferences.setVolume(it) } }
                )

                Text(stringResource(R.string.settings_intensity), style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = settings.commentaryIntensity == CommentaryIntensity.MILD,
                        onClick = { scope.launch { preferences.setIntensity(CommentaryIntensity.MILD) } },
                        label = { Text(stringResource(R.string.settings_intensity_mild)) }
                    )
                    FilterChip(
                        selected = settings.commentaryIntensity == CommentaryIntensity.BALANCED,
                        onClick = { scope.launch { preferences.setIntensity(CommentaryIntensity.BALANCED) } },
                        label = { Text(stringResource(R.string.settings_intensity_balanced)) }
                    )
                    FilterChip(
                        selected = settings.commentaryIntensity == CommentaryIntensity.HEAVY_ROAST,
                        onClick = { scope.launch { preferences.setIntensity(CommentaryIntensity.HEAVY_ROAST) } },
                        label = { Text(stringResource(R.string.settings_intensity_heavy)) }
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            val phrase = commentaryEngine.pickPhrase(
                                CommentaryCategory.LEADER_PRAISE,
                                settings.commentaryIntensity
                            )
                            audioManager.playSfx(SoundEffect.CELEBRATION, settings.volume, settings.sfxEnabled)
                            audioManager.playCommentary(phrase, settings.volume, true)
                        }
                    ) {
                        Text(stringResource(R.string.settings_test_voice))
                    }
                    OutlinedButton(
                        onClick = { audioImportLauncher.launch(arrayOf("audio/*")) }
                    ) {
                        Text(stringResource(R.string.settings_import_audio))
                    }
                }
                Text(
                    text = stringResource(R.string.settings_bundled_voices, bundledVoiceCount, customAudioCount),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Backup & Restore
        item {
            SettingsCard(title = stringResource(R.string.settings_backup)) {
                Button(
                    onClick = { exportLauncher.launch("lamma_backup.json") },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    LammaIcon(R.drawable.ic_backup, null, tint = MaterialTheme.colorScheme.onPrimary)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.settings_export_backup))
                }
                OutlinedButton(
                    onClick = { importLauncher.launch(arrayOf("application/json", "*/*")) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    LammaIcon(R.drawable.ic_restore, null)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.settings_import_backup))
                }
            }
        }

        // Saved Players
        if (savedPlayers.isNotEmpty()) {
            item {
                SettingsCard(title = stringResource(R.string.settings_players)) {
                    savedPlayers.forEach { player ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(player.name)
                            IconButton(onClick = { onDeletePlayer(player) }) {
                                LammaIcon(R.drawable.ic_delete, null, tint = CrimsonAccent)
                            }
                        }
                    }
                }
            }
        }

        // About
        item {
            SettingsCard(title = stringResource(R.string.settings_about)) {
                Text(
                    text = stringResource(R.string.settings_version, BuildConfig.VERSION_NAME),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun SettingsCard(title: String, content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f))
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = LocalLammaColors.current.goldAccent)
            content()
        }
    }
}
