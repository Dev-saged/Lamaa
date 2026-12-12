package com.lamma.app.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.core.content.ContextCompat
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lamma.app.BuildConfig
import com.lamma.app.R
import com.lamma.app.audio.LammaAudioManager
import com.lamma.app.audio.VoiceRecorderManager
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
import com.lamma.app.ui.components.bouncyClickable
import com.lamma.app.ui.theme.CrimsonAccent
import com.lamma.app.ui.theme.LocalLammaColors
import com.lamma.app.ui.theme.PositiveGreen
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
    onUpdateFound: (AppUpdateInfo) -> Unit,
    onDeletePlayer: (PlayerEntity) -> Unit,
    onLanguageChanged: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val ext = LocalLammaColors.current

    var statusBanner by remember { mutableStateOf<String?>(null) }
    var checkingUpdate by remember { mutableStateOf(false) }
    var customAudioCount by remember { mutableIntStateOf(audioManager.listCustomAudioCount()) }
    val bundledVoiceCount = remember { audioManager.bundledVoicePackCount() }
    val activeVoiceEngine = remember { audioManager.bundledEngineName() }
    var recordingPhraseKey by remember { mutableStateOf<String?>(null) }
    var studioRefreshTick by remember { mutableIntStateOf(0) }

    // Progressive Disclosure Sheets (keeps main screen razor-clean!)
    var showThemeSheet by remember { mutableStateOf(false) }
    var showBackupSheet by remember { mutableStateOf(false) }
    var showPlayersSheet by remember { mutableStateOf(false) }
    var showVoicePackSheet by remember { mutableStateOf(false) }

    val backupSuccessText = stringResource(R.string.settings_backup_success)
    val restoreSuccessText = stringResource(R.string.settings_restore_success)
    val backupErrorText = stringResource(R.string.settings_backup_error)
    val upToDateText = stringResource(R.string.update_up_to_date, BuildConfig.VERSION_NAME, BuildConfig.BUILD_NUMBER)
    val updateErrText = stringResource(R.string.update_error)
    val checkingText = stringResource(R.string.update_checking)
    val micDeniedText = stringResource(R.string.voice_studio_mic_denied)
    val micPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (!granted) statusBanner = micDeniedText
    }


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
                }.onSuccess { statusBanner = backupSuccessText; showBackupSheet = false }
                    .onFailure { statusBanner = backupErrorText }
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
                }.onSuccess { statusBanner = restoreSuccessText; showBackupSheet = false }
                    .onFailure { statusBanner = backupErrorText }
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

    val currentThemeLabel = when (settings.themePreset) {
        ThemePreset.ROYAL_IVORY -> stringResource(R.string.theme_royal_ivory)
        ThemePreset.PEARL_CRIMSON -> stringResource(R.string.theme_pearl_crimson)
        ThemePreset.WARM_DIWAN -> stringResource(R.string.theme_warm_diwan)
        ThemePreset.NIGHT_FELT -> stringResource(R.string.theme_night_felt)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = stringResource(R.string.settings_title),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        if (statusBanner != null) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = ext.goldAccent.copy(alpha = 0.14f)),
                    border = BorderStroke(1.dp, ext.goldAccent)
                ) {
                    Text(
                        text = statusBanner!!,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        }

        // GROUP 1: APPEARANCE & LANGUAGE
        item {
            SettingsGroup(title = stringResource(R.string.settings_group_appearance)) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        IconBadge(R.drawable.ic_globe, MaterialTheme.colorScheme.primary)
                        Text(stringResource(R.string.settings_language), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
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
                    subtitle = currentThemeLabel,
                    onClick = { showThemeSheet = true }
                )
            }
        }

        // GROUP 2: PALESTINIAN COMMENTATOR & AUDIO
        item {
            SettingsGroup(title = stringResource(R.string.settings_group_voice)) {
                SettingsToggleRow(
                    iconRes = R.drawable.ic_sound_on,
                    iconTint = PositiveGreen,
                    title = stringResource(R.string.settings_commentary_enabled),
                    checked = settings.commentaryEnabled,
                    onCheckedChange = { scope.launch { preferences.setCommentaryEnabled(it) } }
                )
                SettingsDivider()
                SettingsToggleRow(
                    iconRes = R.drawable.ic_spark,
                    iconTint = ext.goldAccent,
                    title = stringResource(R.string.settings_idle_banter),
                    checked = settings.idleBanterEnabled,
                    onCheckedChange = { scope.launch { preferences.setIdleBanterEnabled(it) } }
                )
                SettingsDivider()
                SettingsToggleRow(
                    iconRes = R.drawable.ic_cards,
                    iconTint = MaterialTheme.colorScheme.primary,
                    title = stringResource(R.string.settings_sfx_enabled),
                    checked = settings.sfxEnabled,
                    onCheckedChange = { scope.launch { preferences.setSfxEnabled(it) } }
                )
                SettingsDivider()
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(stringResource(R.string.settings_volume), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                        Text("${(settings.volume * 100).toInt()}%", style = MaterialTheme.typography.labelLarge, color = ext.goldAccent)
                    }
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
                    Spacer(Modifier.height(2.dp))
                    Button(
                        onClick = {
                            val phrase = commentaryEngine.pickPhrase(
                                CommentaryCategory.LEADER_PRAISE,
                                settings.commentaryIntensity,
                                listOf("ساجد")
                            )
                            statusBanner = phrase.arabicText
                            audioManager.playCommentary(phrase, settings.volume, true)
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        LammaIcon(R.drawable.ic_mic, null, tint = MaterialTheme.colorScheme.onPrimary)
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.settings_test_voice_sample), style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        // GROUP 3: DATA & SYSTEM (Clean Progressive Disclosure Rows)
        item {
            SettingsGroup(title = stringResource(R.string.settings_group_data)) {
                SettingsActionRow(
                    iconRes = R.drawable.ic_update,
                    iconTint = ext.goldAccent,
                    title = stringResource(R.string.settings_updates),
                    subtitle = stringResource(R.string.update_current_build, BuildConfig.VERSION_NAME, BuildConfig.BUILD_NUMBER),
                    onClick = {
                        if (checkingUpdate) return@SettingsActionRow
                        checkingUpdate = true
                        statusBanner = checkingText
                        scope.launch {
                            val res = updateManager.checkForUpdate()
                            checkingUpdate = false
                            res.onSuccess { info ->
                                if (info != null) {
                                    statusBanner = null
                                    onUpdateFound(info)
                                } else {
                                    statusBanner = upToDateText
                                }
                            }.onFailure {
                                statusBanner = updateErrText
                            }
                        }
                    }
                )
                SettingsDivider()
                SettingsActionRow(
                    iconRes = R.drawable.ic_backup,
                    iconTint = PositiveGreen,
                    title = stringResource(R.string.settings_backup),
                    subtitle = "${stringResource(R.string.settings_export_backup)} / ${stringResource(R.string.settings_import_backup)}",
                    onClick = { showBackupSheet = true }
                )
                SettingsDivider()
                SettingsActionRow(
                    iconRes = R.drawable.ic_players,
                    iconTint = MaterialTheme.colorScheme.primary,
                    title = stringResource(R.string.settings_players),
                    subtitle = stringResource(R.string.settings_players_count, savedPlayers.size),
                    onClick = { showPlayersSheet = true }
                )
                SettingsDivider()
                SettingsActionRow(
                    iconRes = R.drawable.ic_sound_on,
                    iconTint = ext.suitRed,
                    title = stringResource(R.string.settings_voice_pack_row),
                    subtitle = stringResource(R.string.settings_bundled_voices, bundledVoiceCount, customAudioCount),
                    onClick = { showVoicePackSheet = true }
                )
            }
        }
    }

    // SHEET 1: Deck Style Selector
    if (showThemeSheet) {
        ModalBottomSheet(onDismissRequest = { showThemeSheet = false }, containerColor = MaterialTheme.colorScheme.background) {
            Column(
                modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(stringResource(R.string.settings_deck_style), style = MaterialTheme.typography.titleLarge)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ThemeSwatchCard(
                        title = stringResource(R.string.theme_royal_ivory),
                        paperColor = Color(0xFFF6F2EA), primarySwatch = Color(0xFF181A1F), accentSwatch = Color(0xFFC62828),
                        selected = settings.themePreset == ThemePreset.ROYAL_IVORY,
                        onClick = { scope.launch { preferences.setThemePreset(ThemePreset.ROYAL_IVORY) }; showThemeSheet = false },
                        modifier = Modifier.weight(1f)
                    )
                    ThemeSwatchCard(
                        title = stringResource(R.string.theme_pearl_crimson),
                        paperColor = Color(0xFFF4F5F7), primarySwatch = Color(0xFFB71C1C), accentSwatch = Color(0xFFC59B27),
                        selected = settings.themePreset == ThemePreset.PEARL_CRIMSON,
                        onClick = { scope.launch { preferences.setThemePreset(ThemePreset.PEARL_CRIMSON) }; showThemeSheet = false },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ThemeSwatchCard(
                        title = stringResource(R.string.theme_warm_diwan),
                        paperColor = Color(0xFFF3EFE6), primarySwatch = Color(0xFF0F5132), accentSwatch = Color(0xFFB8860B),
                        selected = settings.themePreset == ThemePreset.WARM_DIWAN,
                        onClick = { scope.launch { preferences.setThemePreset(ThemePreset.WARM_DIWAN) }; showThemeSheet = false },
                        modifier = Modifier.weight(1f)
                    )
                    ThemeSwatchCard(
                        title = stringResource(R.string.theme_night_felt),
                        paperColor = Color(0xFF07261E), primarySwatch = Color(0xFFE6C86E), accentSwatch = Color(0xFFE55353),
                        selected = settings.themePreset == ThemePreset.NIGHT_FELT,
                        onClick = { scope.launch { preferences.setThemePreset(ThemePreset.NIGHT_FELT) }; showThemeSheet = false },
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(14.dp))
            }
        }
    }

    // SHEET 2: Backup & Restore
    if (showBackupSheet) {
        ModalBottomSheet(onDismissRequest = { showBackupSheet = false }, containerColor = MaterialTheme.colorScheme.background) {
            Column(
                modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(stringResource(R.string.settings_backup), style = MaterialTheme.typography.titleLarge)
                Button(
                    onClick = { exportLauncher.launch("lamma_backup.json") },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                ) {
                    LammaIcon(R.drawable.ic_backup, null, tint = MaterialTheme.colorScheme.onPrimary)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.settings_export_backup))
                }
                OutlinedButton(
                    onClick = { importLauncher.launch(arrayOf("application/json", "*/*")) },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                ) {
                    LammaIcon(R.drawable.ic_restore, null)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.settings_import_backup))
                }
                Spacer(Modifier.height(14.dp))
            }
        }
    }

    // SHEET 3: Saved Players Manager
    if (showPlayersSheet) {
        ModalBottomSheet(onDismissRequest = { showPlayersSheet = false }, containerColor = MaterialTheme.colorScheme.background) {
            Column(
                modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(stringResource(R.string.settings_players), style = MaterialTheme.typography.titleLarge)
                if (savedPlayers.isEmpty()) {
                    Text(stringResource(R.string.sessions_empty), color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    savedPlayers.forEach { player ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(player.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                            IconButton(onClick = { onDeletePlayer(player) }) {
                                LammaIcon(R.drawable.ic_delete, null, tint = CrimsonAccent)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
            }
        }
    }

    // SHEET 4: In-App Palestinian Voice Studio (Engine Diagnostics + Real Voice Recording + Import)
    if (showVoicePackSheet) {
        ModalBottomSheet(
            onDismissRequest = {
                if (recordingPhraseKey != null) {
                    voiceRecorder.stopRecording()
                    recordingPhraseKey = null
                }
                showVoicePackSheet = false
            },
            containerColor = MaterialTheme.colorScheme.background
        ) {
            val featuredStudioPhrases = remember {
                listOf("lp_1", "lp_2", "tr_4", "bl_2", "kb_2", "wn_3", "id_1", "id_5")
                    .mapNotNull { id -> commentaryEngine.catalog.firstOrNull { it.id == id } }
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 10.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(stringResource(R.string.voice_studio_title), style = MaterialTheme.typography.titleLarge)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = ext.goldAccent.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, ext.goldAccent.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = stringResource(R.string.voice_studio_engine, activeVoiceEngine),
                            style = MaterialTheme.typography.labelLarge,
                            color = ext.goldAccent
                        )
                        Text(
                            text = stringResource(R.string.settings_bundled_voices, bundledVoiceCount, customAudioCount),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Text(
                    text = stringResource(R.string.voice_studio_record_hint),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Key studioRefreshTick ensures UI updates immediately after recording/deleting
                val tick = studioRefreshTick
                featuredStudioPhrases.forEach { itemPhrase ->
                    val isRecThis = recordingPhraseKey == itemPhrase.audioKey
                    val hasCustom = remember(tick, itemPhrase.audioKey) { voiceRecorder.hasCustomRecording(itemPhrase.audioKey) }
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, if (isRecThis) CrimsonAccent else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = itemPhrase.arabicText.replace("{name}", "ساجد"),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                if (hasCustom) {
                                    Text(
                                        text = stringResource(R.string.voice_studio_custom_badge),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = PositiveGreen
                                    )
                                }
                            }
                            IconButton(onClick = {
                                val demo = itemPhrase.copy(
                                    arabicText = itemPhrase.arabicText.replace("{name}", "ساجد"),
                                    targetNames = if (itemPhrase.hasNameSlot) listOf("ساجد") else emptyList()
                                )
                                audioManager.playCommentary(demo, settings.volume, true)
                            }) {
                                LammaIcon(R.drawable.ic_play, null, tint = ext.goldAccent)
                            }
                            Button(
                                onClick = {
                                    if (isRecThis) {
                                        voiceRecorder.stopRecording()
                                        recordingPhraseKey = null
                                        customAudioCount = audioManager.listCustomAudioCount()
                                        studioRefreshTick++
                                    } else {
                                        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
                                        if (!granted) {
                                            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                        } else {
                                            if (voiceRecorder.startRecording(itemPhrase.audioKey)) {
                                                recordingPhraseKey = itemPhrase.audioKey
                                            }
                                        }
                                    }
                                },
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = if (isRecThis) stringResource(R.string.voice_studio_stop) else stringResource(R.string.voice_studio_rec),
                                    fontSize = 12.sp
                                )
                            }
                            if (hasCustom && !isRecThis) {
                                IconButton(onClick = {
                                    voiceRecorder.deleteCustomRecording(itemPhrase.audioKey)
                                    customAudioCount = audioManager.listCustomAudioCount()
                                    studioRefreshTick++
                                }) {
                                    LammaIcon(R.drawable.ic_delete, null, tint = CrimsonAccent)
                                }
                            }
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            val idle = commentaryEngine.pickIdlePhrase(settings.commentaryIntensity)
                            statusBanner = idle.arabicText
                            audioManager.playCommentary(idle, settings.volume, true)
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Text(stringResource(R.string.settings_test_idle_voice), maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { audioImportLauncher.launch(arrayOf("audio/*")) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Text(stringResource(R.string.settings_import_audio), maxLines = 1)
                    }
                }
                Spacer(Modifier.height(14.dp))
            }
        }
    }
}

@Composable
private fun SettingsGroup(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = LocalLammaColors.current.goldAccent,
            modifier = Modifier.padding(horizontal = 6.dp)
        )
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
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
private fun IconBadge(@DrawableRes iconRes: Int, tint: Color) {
    Surface(
        shape = CircleShape,
        color = tint.copy(alpha = 0.13f),
        modifier = Modifier.size(36.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun SettingsToggleRow(
    @DrawableRes iconRes: Int,
    iconTint: Color,
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        IconBadge(iconRes, iconTint)
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f)
        )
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
        IconBadge(iconRes, iconTint)
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(text = title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
            Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Icon(
            painter = painterResource(id = R.drawable.ic_chevron),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
            modifier = Modifier.size(20.dp)
        )
    }
}
