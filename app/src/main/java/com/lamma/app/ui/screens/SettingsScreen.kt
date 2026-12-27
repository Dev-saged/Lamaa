package com.lamma.app.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.lamma.app.ui.components.NameVoiceSheet
import com.lamma.app.ui.components.PrivacySheet
import com.lamma.app.ui.components.RoundLimitStepper
import com.lamma.app.ui.components.Emblem
import androidx.compose.foundation.BorderStroke
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.lamma.app.BuildConfig
import com.lamma.app.R
import com.lamma.app.ui.components.sheetWindowInsets
import com.lamma.app.audio.LammaAudioManager
import com.lamma.app.audio.VoicePackManager
import com.lamma.app.audio.VoicePackState
import com.lamma.app.audio.VoiceRecorderManager
import com.lamma.app.data.backup.BackupManager
import com.lamma.app.data.local.entity.PlayerEntity
import com.lamma.app.data.preferences.UserPreferencesRepository
import com.lamma.app.data.preferences.UserSettings
import com.lamma.app.domain.commentary.CommentaryCategory
import com.lamma.app.domain.commentary.CommentaryIntensity
import com.lamma.app.domain.commentary.PalestinianCommentaryEngine
import com.lamma.app.ui.components.LammaIcon
import com.lamma.app.ui.components.ThemePickerSheet
import com.lamma.app.ui.components.UniformSegmentedControl
import com.lamma.app.ui.components.VoicePackStatus
import com.lamma.app.ui.components.bouncyClickable
import com.lamma.app.ui.components.ltr
import com.lamma.app.ui.components.titleRes
import com.lamma.app.ui.theme.LocalLammaColors
import com.lamma.app.update.AppUpdateInfo
import com.lamma.app.update.UpdateManager
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settings: UserSettings,
    savedPlayers: List<PlayerEntity>,
    preferences: UserPreferencesRepository,
    backupManager: BackupManager,
    audioManager: LammaAudioManager,
    voiceRecorder: VoiceRecorderManager,
    commentaryEngine: PalestinianCommentaryEngine,
    updateManager: UpdateManager,
    voicePack: VoicePackManager,
    onUpdateFound: (AppUpdateInfo) -> Unit,
    onDeletePlayer: (PlayerEntity) -> Unit,
    onLanguageChanged: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val ext = LocalLammaColors.current

    var checkingUpdate by remember { mutableStateOf(false) }
    val snackbar = remember { SnackbarHostState() }
    val voiceState by voicePack.state.collectAsState()
    var volume by remember(settings.volume) { mutableFloatStateOf(settings.volume) }

    var showThemeSheet by remember { mutableStateOf(false) }
    var showBackupSheet by remember { mutableStateOf(false) }
    var showPlayersSheet by remember { mutableStateOf(false) }
    var showVoicePackSheet by remember { mutableStateOf(false) }
    var showBoldTalkDialog by remember { mutableStateOf(false) }
    var showNameSheet by remember { mutableStateOf(false) }
    var showPrivacySheet by remember { mutableStateOf(false) }

    val backupSuccessText = stringResource(R.string.settings_backup_success)
    val restoreSuccessText = stringResource(R.string.settings_restore_success)
    val backupErrorText = stringResource(R.string.settings_backup_error)
    val upToDateText = stringResource(R.string.update_up_to_date, BuildConfig.VERSION_NAME, BuildConfig.BUILD_NUMBER)
    val updateErrText = stringResource(R.string.update_error)
    val checkingText = stringResource(R.string.update_checking)
    fun notify(message: String) {
        scope.launch {
            snackbar.currentSnackbarData?.dismiss()
            snackbar.showSnackbar(message)
        }
    }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    val data = backupManager.exportToJson()
                    val out = context.contentResolver.openOutputStream(uri, "wt") ?: error("No output")
                    out.use { it.write(data.toByteArray(Charsets.UTF_8)) }
                }.onSuccess { notify(backupSuccessText); showBackupSheet = false }
                    .onFailure { notify(backupErrorText); showBackupSheet = false }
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
                }.onSuccess { notify(restoreSuccessText); showBackupSheet = false }
                    .onFailure { notify(backupErrorText); showBackupSheet = false }
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = stringResource(R.string.settings_title),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        item {
            SettingsGroup(title = stringResource(R.string.settings_group_voice)) {
                SettingsToggleRow(
                    iconRes = R.drawable.ic_mic,
                    iconTint = ext.goldAccent,
                    title = stringResource(R.string.settings_commentary_enabled),
                    checked = settings.commentaryEnabled,
                    onCheckedChange = { scope.launch { preferences.setCommentaryEnabled(it) } }
                )
                AnimatedVisibility(visible = settings.commentaryEnabled) {
                    Column {
                        Column(
                            modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            VoicePackStatus(voiceState, onRetry = voicePack::ensureInstalled)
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
                            Button(
                                enabled = voiceState == VoicePackState.Ready,
                                onClick = {
                                    val phrase = commentaryEngine.pickPhrase(
                                        CommentaryCategory.LEADER_PRAISE,
                                        settings.spokenIntensity,
                                        listOf(savedPlayers.firstOrNull()?.name ?: "ساجد")
                                    )
                                    notify(phrase.arabicText)
                                    audioManager.playCommentary(phrase, volume, true)
                                },
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
                            ) {
                                Text(stringResource(R.string.settings_test_voice), style = MaterialTheme.typography.titleMedium)
                            }
                        }
                        SettingsDivider()
                        SettingsToggleRow(
                            iconRes = R.drawable.ic_spark,
                            iconTint = ext.negative,
                            title = stringResource(R.string.settings_bold_talk),
                            subtitle = stringResource(R.string.settings_bold_talk_desc),
                            checked = settings.boldTalkEnabled,
                            onCheckedChange = { enable ->
                                if (enable) showBoldTalkDialog = true
                                else scope.launch { preferences.setBoldTalkEnabled(false) }
                            }
                        )
                        SettingsDivider()
                        SettingsToggleRow(
                            iconRes = R.drawable.ic_clock,
                            iconTint = ext.goldAccent,
                            title = stringResource(R.string.settings_round_limit),
                            subtitle = stringResource(R.string.settings_round_limit_desc),
                            checked = settings.idleBanterEnabled,
                            onCheckedChange = { scope.launch { preferences.setIdleBanterEnabled(it) } }
                        )
                        AnimatedVisibility(visible = settings.idleBanterEnabled) {
                            Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp)) {
                                RoundLimitStepper(settings.roundLimitMinutes) {
                                    scope.launch { preferences.setRoundLimitMinutes(it) }
                                }
                            }
                        }
                        SettingsDivider()
                        SettingsActionRow(
                            iconRes = R.drawable.ic_mic,
                            iconTint = ext.goldAccent,
                            title = stringResource(R.string.name_voice_title),
                            subtitle = stringResource(R.string.name_voice_row_desc),
                            onClick = { showNameSheet = true }
                        )
                        SettingsDivider()
                        SettingsActionRow(
                            iconRes = R.drawable.ic_players,
                            iconTint = ext.goldAccent,
                            title = stringResource(R.string.settings_voice_pack_row),
                            subtitle = stringResource(R.string.settings_voice_pack_desc),
                            onClick = { showVoicePackSheet = true }
                        )
                    }
                }
            }
        }

        item {
            SettingsGroup(title = stringResource(R.string.settings_group_sound)) {
                SettingsToggleRow(
                    iconRes = R.drawable.ic_sound_on,
                    iconTint = ext.goldAccent,
                    title = stringResource(R.string.settings_sfx_enabled),
                    checked = settings.sfxEnabled,
                    onCheckedChange = { scope.launch { preferences.setSfxEnabled(it) } }
                )
                SettingsDivider()
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(stringResource(R.string.settings_volume), style = MaterialTheme.typography.bodyLarge)
                        Text(ltr("${(volume * 100).toInt()}%"), style = MaterialTheme.typography.labelLarge, color = ext.goldAccent)
                    }
                    Slider(
                        value = volume,
                        onValueChange = { volume = it },
                        onValueChangeFinished = { scope.launch { preferences.setVolume(volume) } }
                    )
                }
            }
        }

        item {
            SettingsGroup(title = stringResource(R.string.settings_group_appearance)) {
                SettingsToggleRow(
                    iconRes = R.drawable.ic_screen,
                    iconTint = ext.goldAccent,
                    title = stringResource(R.string.settings_keep_screen),
                    subtitle = stringResource(R.string.settings_keep_screen_desc),
                    checked = settings.keepScreenOn,
                    onCheckedChange = { scope.launch { preferences.setKeepScreenOn(it) } }
                )
                SettingsDivider()
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Emblem(R.drawable.ic_globe, ext.goldAccent)
                        Text(stringResource(R.string.settings_language), style = MaterialTheme.typography.bodyLarge)
                    }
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
                SettingsDivider()
                SettingsActionRow(
                    iconRes = R.drawable.ic_palette,
                    iconTint = ext.goldAccent,
                    title = stringResource(R.string.settings_deck_style),
                    subtitle = stringResource(settings.themePreset.titleRes()),
                    onClick = { showThemeSheet = true }
                )
            }
        }

        item {
            SettingsGroup(title = stringResource(R.string.settings_group_data)) {
                if (!BuildConfig.FOR_PLAY) {
                    SettingsActionRow(
                        iconRes = R.drawable.ic_update,
                        iconTint = ext.goldAccent,
                        title = stringResource(R.string.settings_updates),
                        subtitle = stringResource(R.string.update_current_build, BuildConfig.VERSION_NAME, BuildConfig.BUILD_NUMBER),
                        onClick = {
                            if (checkingUpdate) return@SettingsActionRow
                            checkingUpdate = true
                            notify(checkingText)
                            scope.launch {
                                val res = updateManager.checkForUpdate()
                                checkingUpdate = false
                                res.onSuccess { info ->
                                    if (info != null) {
                                        onUpdateFound(info)
                                    } else {
                                        notify(upToDateText)
                                    }
                                }.onFailure {
                                    notify(updateErrText)
                                }
                            }
                        }
                    )
                    SettingsDivider()
                }
                SettingsActionRow(
                    iconRes = R.drawable.ic_backup,
                    iconTint = ext.goldAccent,
                    title = stringResource(R.string.settings_backup),
                    subtitle = "${stringResource(R.string.settings_export_backup)} / ${stringResource(R.string.settings_import_backup)}",
                    onClick = { showBackupSheet = true }
                )
                SettingsDivider()
                SettingsActionRow(
                    iconRes = R.drawable.ic_players,
                    iconTint = ext.goldAccent,
                    title = stringResource(R.string.settings_players),
                    subtitle = stringResource(R.string.settings_players_count, savedPlayers.size),
                    onClick = { showPlayersSheet = true }
                )
                SettingsDivider()
                SettingsActionRow(
                    iconRes = R.drawable.ic_shield,
                    iconTint = ext.goldAccent,
                    title = stringResource(R.string.settings_privacy),
                    subtitle = stringResource(R.string.settings_privacy_desc),
                    onClick = { showPrivacySheet = true }
                )
            }
        }
    }

        SnackbarHost(snackbar, modifier = Modifier.align(Alignment.BottomCenter).padding(12.dp))
    }

    if (showThemeSheet) {
        ThemePickerSheet(
            current = settings.themePreset,
            onSelect = { scope.launch { preferences.setThemePreset(it) } },
            onDismiss = { showThemeSheet = false }
        )
    }

    if (showBackupSheet) {
        ModalBottomSheet(contentWindowInsets = { sheetWindowInsets() }, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true), onDismissRequest = { showBackupSheet = false }, containerColor = MaterialTheme.colorScheme.background) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(stringResource(R.string.settings_backup), style = MaterialTheme.typography.titleLarge)
                Button(
                    onClick = { exportLauncher.launch("lamma_backup.json") },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
                ) {
                    LammaIcon(R.drawable.ic_backup, null, tint = MaterialTheme.colorScheme.onPrimary)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.settings_export_backup))
                }
                OutlinedButton(
                    onClick = { importLauncher.launch(arrayOf("application/json", "*/*")) },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
                ) {
                    LammaIcon(R.drawable.ic_restore, null)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.settings_import_backup))
                }
                Spacer(Modifier.height(14.dp))
            }
        }
    }

    if (showPlayersSheet) {
        ModalBottomSheet(contentWindowInsets = { sheetWindowInsets() }, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true), onDismissRequest = { showPlayersSheet = false }, containerColor = MaterialTheme.colorScheme.background) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(stringResource(R.string.settings_players), style = MaterialTheme.typography.titleLarge)
                if (savedPlayers.isEmpty()) {
                    Text(stringResource(R.string.settings_players_empty), color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    savedPlayers.forEach { player ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(player.name, style = MaterialTheme.typography.bodyLarge)
                            IconButton(onClick = { onDeletePlayer(player) }) {
                                LammaIcon(R.drawable.ic_delete, stringResource(R.string.action_delete), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
            }
        }
    }

    if (showNameSheet) {
        NameVoiceSheet(
            names = savedPlayers.map { it.name },
            volume = volume,
            audioManager = audioManager,
            recorder = voiceRecorder,
            onDismiss = { showNameSheet = false }
        )
    }

    if (showPrivacySheet) PrivacySheet(onDismiss = { showPrivacySheet = false })

    if (showBoldTalkDialog) {
        AlertDialog(
            onDismissRequest = { showBoldTalkDialog = false },
            title = { Text(stringResource(R.string.settings_bold_talk)) },
            text = { Text(stringResource(R.string.settings_bold_talk_confirm)) },
            confirmButton = {
                Button(onClick = {
                    showBoldTalkDialog = false
                    scope.launch { preferences.setBoldTalkEnabled(true) }
                }) { Text(stringResource(R.string.settings_bold_talk_yes)) }
            },
            dismissButton = {
                TextButton(onClick = { showBoldTalkDialog = false }) { Text(stringResource(R.string.score_cancel)) }
            }
        )
    }

    if (showVoicePackSheet) {
        VoiceStudioSheet(
            catalog = commentaryEngine.catalog.filter {
                settings.boldTalkEnabled || it.minIntensity != CommentaryIntensity.NO_LIMITS
            },
            voicePackState = voiceState,
            volume = volume,
            audioManager = audioManager,
            recorder = voiceRecorder,
            onDownload = voicePack::ensureInstalled,
            onDismiss = { showVoicePackSheet = false }
        )
    }
}

@Composable
private fun SettingsGroup(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 6.dp)
        )
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
            border = BorderStroke(1.dp, LocalLammaColors.current.cardInnerBorder)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                content()
            }
        }
    }
}

@Composable
private fun SettingsDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 16.dp),
        thickness = 0.6.dp,
        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
    )
}

@Composable
private fun SettingsToggleRow(
    @DrawableRes iconRes: Int,
    iconTint: Color,
    title: String,
    checked: Boolean,
    subtitle: String? = null,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Emblem(iconRes, iconTint)
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.bodyLarge)
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun SettingsActionRow(
    @DrawableRes iconRes: Int,
    iconTint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .bouncyClickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Emblem(iconRes, iconTint)
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(text = title, style = MaterialTheme.typography.bodyLarge)
            Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Icon(
            painter = painterResource(id = R.drawable.ic_chevron),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
            modifier = Modifier.size(20.dp)
        )
    }
}
