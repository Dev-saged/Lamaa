package com.lamma.app.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.graphics.Color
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
import com.lamma.app.ui.components.ThemeSwatchCard
import com.lamma.app.ui.components.UniformSegmentedControl
import com.lamma.app.ui.theme.CrimsonAccent
import com.lamma.app.ui.theme.LocalLammaColors
import com.lamma.app.update.AppUpdateInfo
import com.lamma.app.update.UpdateManager
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    settings: UserSettings,
    savedPlayers: List<PlayerEntity>,
    preferences: UserPreferencesRepository,
    backupManager: BackupManager,
    audioManager: LammaAudioManager,
    commentaryEngine: PalestinianCommentaryEngine,
    updateManager: UpdateManager,
    onUpdateFound: (AppUpdateInfo) -> Unit,
    onDeletePlayer: (PlayerEntity) -> Unit,
    onLanguageChanged: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val ext = LocalLammaColors.current
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var updateStatusText by remember { mutableStateOf<String?>(null) }
    var checkingUpdate by remember { mutableStateOf(false) }
    var customAudioCount by remember { mutableIntStateOf(audioManager.listCustomAudioCount()) }
    val bundledVoiceCount = remember { audioManager.bundledVoicePackCount() }

    val backupSuccessText = stringResource(R.string.settings_backup_success)
    val restoreSuccessText = stringResource(R.string.settings_restore_success)
    val backupErrorText = stringResource(R.string.settings_backup_error)
    val upToDateText = stringResource(R.string.update_up_to_date, BuildConfig.VERSION_NAME, BuildConfig.BUILD_NUMBER)
    val updateErrText = stringResource(R.string.update_error)
    val checkingText = stringResource(R.string.update_checking)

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
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = ext.goldAccent.copy(alpha = 0.14f)),
                    border = BorderStroke(1.dp, ext.goldAccent)
                ) {
                    Text(statusMessage!!, modifier = Modifier.padding(12.dp))
                }
            }
        }

        // 1. Language (Uniform 2-Column Connected Bar)
        item {
            SettingsCard(title = stringResource(R.string.settings_language)) {
                UniformSegmentedControl(
                    options = listOf(
                        "ar" to stringResource(R.string.settings_lang_ar),
                        "en" to stringResource(R.string.settings_lang_en)
                    ),
                    selected = settings.languageCode,
                    onSelect = { code ->
                        scope.launch { preferences.setLanguage(code) }
                        onLanguageChanged(code)
                    }
                )
            }
        }

        // 2. Appearance (2x2 Symmetrical Visual Theme Swatch Grid)
        item {
            SettingsCard(title = stringResource(R.string.settings_theme)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ThemeSwatchCard(
                        title = stringResource(R.string.theme_royal_ivory),
                        paperColor = Color(0xFFF6F2EA),
                        primarySwatch = Color(0xFF181A1F),
                        accentSwatch = Color(0xFFC62828),
                        selected = settings.themePreset == ThemePreset.ROYAL_IVORY,
                        onClick = { scope.launch { preferences.setThemePreset(ThemePreset.ROYAL_IVORY) } },
                        modifier = Modifier.weight(1f)
                    )
                    ThemeSwatchCard(
                        title = stringResource(R.string.theme_pearl_crimson),
                        paperColor = Color(0xFFF4F5F7),
                        primarySwatch = Color(0xFFB71C1C),
                        accentSwatch = Color(0xFFC59B27),
                        selected = settings.themePreset == ThemePreset.PEARL_CRIMSON,
                        onClick = { scope.launch { preferences.setThemePreset(ThemePreset.PEARL_CRIMSON) } },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ThemeSwatchCard(
                        title = stringResource(R.string.theme_warm_diwan),
                        paperColor = Color(0xFFF3EFE6),
                        primarySwatch = Color(0xFF0F5132),
                        accentSwatch = Color(0xFFB8860B),
                        selected = settings.themePreset == ThemePreset.WARM_DIWAN,
                        onClick = { scope.launch { preferences.setThemePreset(ThemePreset.WARM_DIWAN) } },
                        modifier = Modifier.weight(1f)
                    )
                    ThemeSwatchCard(
                        title = stringResource(R.string.theme_night_felt),
                        paperColor = Color(0xFF07261E),
                        primarySwatch = Color(0xFFE6C86E),
                        accentSwatch = Color(0xFFE55353),
                        selected = settings.themePreset == ThemePreset.NIGHT_FELT,
                        onClick = { scope.launch { preferences.setThemePreset(ThemePreset.NIGHT_FELT) } },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 3. Multi-Voice Palestinian Audio & Slow-Kingdom Banter
        item {
            SettingsCard(title = stringResource(R.string.settings_audio)) {
                ToggleRow(
                    label = stringResource(R.string.settings_sfx_enabled),
                    checked = settings.sfxEnabled,
                    onCheckedChange = { scope.launch { preferences.setSfxEnabled(it) } }
                )
                ToggleRow(
                    label = stringResource(R.string.settings_commentary_enabled),
                    checked = settings.commentaryEnabled,
                    onCheckedChange = { scope.launch { preferences.setCommentaryEnabled(it) } }
                )
                ToggleRow(
                    label = stringResource(R.string.settings_idle_banter),
                    checked = settings.idleBanterEnabled,
                    onCheckedChange = { scope.launch { preferences.setIdleBanterEnabled(it) } }
                )

                Text(
                    text = "${stringResource(R.string.settings_volume)}: ${(settings.volume * 100).toInt()}%",
                    style = MaterialTheme.typography.labelLarge
                )
                Slider(
                    value = settings.volume,
                    onValueChange = { scope.launch { preferences.setVolume(it) } }
                )

                Text(stringResource(R.string.settings_intensity), style = MaterialTheme.typography.labelLarge)
                UniformSegmentedControl(
                    options = listOf(
                        CommentaryIntensity.MILD to stringResource(R.string.settings_intensity_mild),
                        CommentaryIntensity.BALANCED to stringResource(R.string.settings_intensity_balanced),
                        CommentaryIntensity.HEAVY_ROAST to stringResource(R.string.settings_intensity_heavy)
                    ),
                    selected = settings.commentaryIntensity,
                    onSelect = { scope.launch { preferences.setIntensity(it) } }
                )

                // Equal-Width Symmetrical Voice Test Buttons
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            val phrase = commentaryEngine.pickPhrase(
                                CommentaryCategory.LEADER_PRAISE,
                                settings.commentaryIntensity
                            )
                            audioManager.playSfx(SoundEffect.CELEBRATION, settings.volume, settings.sfxEnabled)
                            audioManager.playCommentary(phrase, settings.volume, true)
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).height(46.dp)
                    ) {
                        Text(stringResource(R.string.settings_test_voice), maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = {
                            val idle = commentaryEngine.pickIdlePhrase(settings.commentaryIntensity)
                            audioManager.playCommentary(idle, settings.volume, true)
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).height(46.dp)
                    ) {
                        Text(stringResource(R.string.settings_test_idle_voice), maxLines = 1)
                    }
                }

                OutlinedButton(
                    onClick = { audioImportLauncher.launch(arrayOf("audio/*")) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(46.dp)
                ) {
                    Text(stringResource(R.string.settings_import_audio))
                }

                Text(
                    text = stringResource(R.string.settings_bundled_voices, bundledVoiceCount, customAudioCount),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // 4. App Updates (GitHub Releases Auto-Checker)
        item {
            SettingsCard(title = stringResource(R.string.settings_updates)) {
                Text(
                    text = stringResource(R.string.update_current_build, BuildConfig.VERSION_NAME, BuildConfig.BUILD_NUMBER),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (updateStatusText != null) {
                    Text(
                        text = updateStatusText!!,
                        style = MaterialTheme.typography.labelLarge,
                        color = ext.goldAccent
                    )
                }
                Button(
                    enabled = !checkingUpdate,
                    onClick = {
                        checkingUpdate = true
                        updateStatusText = checkingText
                        scope.launch {
                            val res = updateManager.checkForUpdate()
                            checkingUpdate = false
                            res.onSuccess { info ->
                                if (info != null) {
                                    updateStatusText = null
                                    onUpdateFound(info)
                                } else {
                                    updateStatusText = upToDateText
                                }
                            }.onFailure {
                                updateStatusText = updateErrText
                            }
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    LammaIcon(R.drawable.ic_update, null, tint = MaterialTheme.colorScheme.onPrimary)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.update_check_now))
                }
            }
        }

        // 5. Backup & Restore (Symmetrical Aligned Buttons)
        item {
            SettingsCard(title = stringResource(R.string.settings_backup)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { exportLauncher.launch("lamma_backup.json") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        LammaIcon(R.drawable.ic_backup, null, tint = MaterialTheme.colorScheme.onPrimary)
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.settings_export_backup), maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { importLauncher.launch(arrayOf("application/json", "*/*")) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        LammaIcon(R.drawable.ic_restore, null)
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.settings_import_backup), maxLines = 1)
                    }
                }
            }
        }

        // 6. Saved Players
        if (savedPlayers.isNotEmpty()) {
            item {
                SettingsCard(title = stringResource(R.string.settings_players)) {
                    savedPlayers.forEach { player ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(player.name, style = MaterialTheme.typography.bodyLarge)
                            IconButton(onClick = { onDeletePlayer(player) }) {
                                LammaIcon(R.drawable.ic_delete, null, tint = CrimsonAccent)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ToggleRow(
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

@Composable
private fun SettingsCard(title: String, content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f))
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = LocalLammaColors.current.goldAccent)
            content()
        }
    }
}
