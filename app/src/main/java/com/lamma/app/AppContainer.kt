package com.lamma.app

import android.content.Context
import com.lamma.app.audio.LammaAudioManager
import com.lamma.app.audio.VoicePackManager
import com.lamma.app.audio.VoiceRecorderManager
import com.lamma.app.data.backup.BackupManager
import com.lamma.app.data.local.LammaDatabase
import com.lamma.app.data.preferences.UserPreferencesRepository
import com.lamma.app.data.repository.LammaRepository
import com.lamma.app.domain.commentary.PalestinianCommentaryEngine
import com.lamma.app.update.UpdateManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

class AppContainer(context: Context) {
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    val database: LammaDatabase = LammaDatabase.getInstance(context)
    val repository: LammaRepository = LammaRepository(database)
    val preferences: UserPreferencesRepository = UserPreferencesRepository(context)
    val backupManager: BackupManager = BackupManager(database)
    val voicePack: VoicePackManager = VoicePackManager(context, appScope)
    val audioManager: LammaAudioManager = LammaAudioManager(context, voicePack)
    val voiceRecorder: VoiceRecorderManager = VoiceRecorderManager(context)
    val commentaryEngine: PalestinianCommentaryEngine = PalestinianCommentaryEngine()
    val updateManager: UpdateManager = UpdateManager(context)
}
