package com.lamma.app.ui

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.lamma.app.BuildConfig
import com.lamma.app.AppContainer
import com.lamma.app.R
import com.lamma.app.audio.VoicePackState
import com.lamma.app.data.preferences.UserSettings
import com.lamma.app.data.repository.FullStatisticsReport
import com.lamma.app.domain.model.GameType
import com.lamma.app.ui.components.DockNavItem
import com.lamma.app.ui.components.FloatingLuxuryNavBar
import com.lamma.app.ui.components.UpdateAvailableDialog
import com.lamma.app.ui.screens.HomeScreen
import com.lamma.app.ui.screens.ScoreboardScreen
import com.lamma.app.ui.screens.SessionSetupScreen
import com.lamma.app.ui.screens.SessionsScreen
import com.lamma.app.ui.screens.SettingsScreen
import com.lamma.app.ui.screens.StatsScreen
import com.lamma.app.update.AppUpdateInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private object Routes {
    const val HOME = "home"
    const val SESSIONS = "sessions"
    const val STATS = "stats"
    const val SETTINGS = "settings"
    const val SETUP = "setup/{gameType}"
    const val SCOREBOARD = "scoreboard/{sessionId}"
}

@Composable
fun LammaApp(
    container: AppContainer,
    settings: UserSettings,
    onLanguageChanged: (String) -> Unit
) {
    val navController = rememberNavController()
    val scope = rememberCoroutineScope()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val activeSession by container.repository.observeLatestActiveSession().collectAsState(initial = null)
    val allSessions by container.repository.observeSessions().collectAsState(initial = null)
    val voicePackState by container.voicePack.state.collectAsState()
    val savedPlayers by container.repository.observePlayers().collectAsState(initial = emptyList())
    val statsReport by container.repository.observeStatistics().collectAsState(initial = FullStatisticsReport())

    // Automatic silent update check against GitHub Releases on launch
    var availableUpdate by remember { mutableStateOf<AppUpdateInfo?>(null) }
    var isDownloadingUpdate by remember { mutableStateOf(false) }
    var downloadFailed by remember { mutableStateOf(false) }
    var downloadProgress by remember { mutableFloatStateOf(0f) }

    // أول استخدام فقط: بعد نجاح التنزيل لا يُلمس الإنترنت للصوت مرة أخرى
    LaunchedEffect(settings.commentaryEnabled) {
        if (settings.commentaryEnabled) {
            container.voicePack.ensureInstalled()
            container.voicePack.retryWhenOnline()
        }
    }

    LaunchedEffect(Unit) {
        // نسخة المتجر تتحدّث من المتجر وحده
        if (BuildConfig.FOR_PLAY) return@LaunchedEffect
        container.updateManager.checkForUpdate().onSuccess { info ->
            if (info != null) availableUpdate = info else container.updateManager.clearDownloads()
        }
    }

    val topLevelRoutes = setOf(Routes.HOME, Routes.SESSIONS, Routes.STATS, Routes.SETTINGS)
    val dockItems = listOf(
        DockNavItem(Routes.HOME, stringResource(R.string.nav_games), R.drawable.ic_cards),
        DockNavItem(Routes.SESSIONS, stringResource(R.string.nav_sessions), R.drawable.ic_history),
        DockNavItem(Routes.STATS, stringResource(R.string.nav_stats), R.drawable.ic_stats),
        DockNavItem(Routes.SETTINGS, stringResource(R.string.nav_settings), R.drawable.ic_settings)
    )

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (currentRoute in topLevelRoutes) {
                FloatingLuxuryNavBar(
                    items = dockItems,
                    currentRoute = currentRoute,
                    onNavigate = { route ->
                        navController.navigate(route) {
                            popUpTo(Routes.HOME) { inclusive = (route == Routes.HOME) }
                            launchSingleTop = true
                        }
                    }
                )
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Routes.HOME,
            enterTransition = { fadeIn(tween(220)) },
            exitTransition = { fadeOut(tween(120)) },
            modifier = Modifier.padding(padding)
        ) {
            composable(Routes.HOME) {
                HomeScreen(
                    activeSession = activeSession,
                    currentPreset = settings.themePreset,
                    voicePackState = if (settings.commentaryEnabled) voicePackState else VoicePackState.Ready,
                    onRetryVoicePack = container.voicePack::ensureInstalled,
                    onSelectThemePreset = { preset ->
                        scope.launch { container.preferences.setThemePreset(preset) }
                    },
                    onResumeSession = { id -> navController.navigate("scoreboard/$id") },
                    onSelectGame = { gt -> navController.navigate("setup/${gt.name}") }
                )
            }
            composable(Routes.SESSIONS) {
                SessionsScreen(
                    sessions = allSessions,
                    onOpenSession = { id -> navController.navigate("scoreboard/$id") },
                    onDeleteSession = { id -> scope.launch { container.repository.deleteSession(id) } },
                    onStartFirst = { navController.popBackStack(Routes.HOME, inclusive = false) }
                )
            }
            composable(Routes.STATS) {
                StatsScreen(report = statsReport)
            }
            composable(Routes.SETTINGS) {
                SettingsScreen(
                    settings = settings,
                    savedPlayers = savedPlayers,
                    preferences = container.preferences,
                    backupManager = container.backupManager,
                    audioManager = container.audioManager,
                    voiceRecorder = container.voiceRecorder,
                    commentaryEngine = container.commentaryEngine,
                    updateManager = container.updateManager,
                    voicePack = container.voicePack,
                    onUpdateFound = { info -> availableUpdate = info },
                    onDeletePlayer = { p -> scope.launch { container.repository.deletePlayer(p) } },
                    onLanguageChanged = onLanguageChanged
                )
            }
            composable(
                route = Routes.SETUP,
                arguments = listOf(navArgument("gameType") { type = NavType.StringType })
            ) { entry ->
                val rawType = entry.arguments?.getString("gameType") ?: GameType.TRIX_CLASSIC.name
                val gameType = runCatching { GameType.valueOf(rawType) }.getOrDefault(GameType.TRIX_CLASSIC)
                SessionSetupScreen(
                    gameType = gameType,
                    savedPlayers = savedPlayers,
                    volume = settings.volume,
                    audioManager = container.audioManager,
                    voiceRecorder = container.voiceRecorder,
                    onBack = { navController.popBackStack() },
                    onStartSession = { names, rules, startSeat, startKingdom ->
                        scope.launch {
                            val id = container.repository.createSession(gameType, rules, names, startSeat, startKingdom)
                            withContext(Dispatchers.Main.immediate) {
                                navController.navigate("scoreboard/$id") { popUpTo(Routes.HOME) }
                            }
                        }
                    }
                )
            }
            composable(
                route = Routes.SCOREBOARD,
                arguments = listOf(navArgument("sessionId") { type = NavType.LongType })
            ) { entry ->
                val sessionId = entry.arguments?.getLong("sessionId") ?: return@composable
                val session by container.repository.observeSession(sessionId).collectAsState(initial = null)
                val rounds by container.repository.observeRounds(sessionId).collectAsState(initial = emptyList())
                ScoreboardScreen(
                    session = session,
                    rounds = rounds,
                    settings = settings,
                    repository = container.repository,
                    audioManager = container.audioManager,
                    commentaryEngine = container.commentaryEngine,
                    onRoundMinutes = { minutes -> scope.launch { container.preferences.setRoundLimitMinutes(minutes) } },
                    onBack = { navController.popBackStack() },
                    onStartNewSession = { gt ->
                        navController.navigate("setup/${gt.name}") {
                            popUpTo(Routes.HOME)
                        }
                    }
                )
            }
        }
    }

    // لا يقاطع اللعب: يظهر في الشاشات الرئيسية فقط
    if (!BuildConfig.FOR_PLAY) availableUpdate?.takeIf { currentRoute in topLevelRoutes || isDownloadingUpdate }?.let { info ->
        UpdateAvailableDialog(
            updateInfo = info,
            isDownloading = isDownloadingUpdate,
            progress = downloadProgress,
            failed = downloadFailed,
            onDownloadAndInstall = {
                isDownloadingUpdate = true
                downloadFailed = false
                downloadProgress = 0f
                scope.launch {
                    val res = container.updateManager.downloadApk(info) { p ->
                        downloadProgress = p
                    }
                    isDownloadingUpdate = false
                    res.onSuccess { file ->
                        container.updateManager.launchInstaller(file)
                        availableUpdate = null
                    }.onFailure { downloadFailed = true }
                }
            },
            onDismiss = { availableUpdate = null }
        )
    }
}
