package com.lamma.app.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.lamma.app.AppContainer
import com.lamma.app.R
import com.lamma.app.data.preferences.UserSettings
import com.lamma.app.data.repository.FullStatisticsReport
import com.lamma.app.domain.model.GameType
import com.lamma.app.ui.components.LammaIcon
import com.lamma.app.ui.screens.HomeScreen
import com.lamma.app.ui.screens.ScoreboardScreen
import com.lamma.app.ui.screens.SessionSetupScreen
import com.lamma.app.ui.screens.SessionsScreen
import com.lamma.app.ui.screens.SettingsScreen
import com.lamma.app.ui.screens.StatsScreen
import kotlinx.coroutines.launch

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
    val allSessions by container.repository.observeSessions().collectAsState(initial = emptyList())
    val savedPlayers by container.repository.observePlayers().collectAsState(initial = emptyList())
    val statsReport by container.repository.observeStatistics().collectAsState(initial = FullStatisticsReport())

    val topLevelRoutes = setOf(Routes.HOME, Routes.SESSIONS, Routes.STATS, Routes.SETTINGS)

    Scaffold(
        bottomBar = {
            if (currentRoute in topLevelRoutes) {
                NavigationBar {
                    NavigationBarItem(
                        selected = currentRoute == Routes.HOME,
                        onClick = {
                            navController.navigate(Routes.HOME) {
                                popUpTo(Routes.HOME) { inclusive = true }
                                launchSingleTop = true
                            }
                        },
                        icon = { LammaIcon(R.drawable.ic_cards, null) },
                        label = { Text(stringResource(R.string.nav_games)) }
                    )
                    NavigationBarItem(
                        selected = currentRoute == Routes.SESSIONS,
                        onClick = {
                            navController.navigate(Routes.SESSIONS) {
                                popUpTo(Routes.HOME)
                                launchSingleTop = true
                            }
                        },
                        icon = { LammaIcon(R.drawable.ic_history, null) },
                        label = { Text(stringResource(R.string.nav_sessions)) }
                    )
                    NavigationBarItem(
                        selected = currentRoute == Routes.STATS,
                        onClick = {
                            navController.navigate(Routes.STATS) {
                                popUpTo(Routes.HOME)
                                launchSingleTop = true
                            }
                        },
                        icon = { LammaIcon(R.drawable.ic_stats, null) },
                        label = { Text(stringResource(R.string.nav_stats)) }
                    )
                    NavigationBarItem(
                        selected = currentRoute == Routes.SETTINGS,
                        onClick = {
                            navController.navigate(Routes.SETTINGS) {
                                popUpTo(Routes.HOME)
                                launchSingleTop = true
                            }
                        },
                        icon = { LammaIcon(R.drawable.ic_settings, null) },
                        label = { Text(stringResource(R.string.nav_settings)) }
                    )
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Routes.HOME,
            modifier = Modifier.padding(padding)
        ) {
            composable(Routes.HOME) {
                HomeScreen(
                    activeSession = activeSession,
                    currentPreset = settings.themePreset,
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
                    onDeleteSession = { id -> scope.launch { container.repository.deleteSession(id) } }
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
                    commentaryEngine = container.commentaryEngine,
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
                    onBack = { navController.popBackStack() },
                    onStartSession = { names, rules, startSeat, startKingdom ->
                        scope.launch {
                            val id = container.repository.createSession(gameType, rules, names, startSeat, startKingdom)
                            navController.navigate("scoreboard/$id") {
                                popUpTo(Routes.HOME)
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
}
