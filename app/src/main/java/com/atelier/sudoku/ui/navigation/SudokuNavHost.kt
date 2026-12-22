package com.atelier.sudoku.ui.navigation

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.atelier.sudoku.AppContainer
import com.atelier.sudoku.domain.model.Difficulty
import com.atelier.sudoku.ui.screens.GameScreen
import com.atelier.sudoku.ui.screens.HomeScreen
import com.atelier.sudoku.ui.screens.SettingsContent
import com.atelier.sudoku.ui.screens.SettingsScreen
import com.atelier.sudoku.ui.screens.StatsScreen
import com.atelier.sudoku.ui.theme.DynamicAmbientOrbsBackground
import com.atelier.sudoku.ui.theme.LocalRootBackdropProvided
import com.atelier.sudoku.ui.viewmodel.GameViewModel
import com.atelier.sudoku.ui.viewmodel.HomeViewModel
import com.atelier.sudoku.ui.viewmodel.SettingsViewModel
import com.atelier.sudoku.ui.viewmodel.StatsViewModel

object Routes {
    const val HOME = "home"
    const val STATS = "stats"
    const val SETTINGS = "settings"
    const val GAME_PATTERN = "game/{mode}/{difficulty}/{dailyDate}"

    fun gameRoute(
        mode: String,
        difficulty: Difficulty = Difficulty.MEDIUM,
        dailyDate: String = "none"
    ): String = "game/$mode/${difficulty.name}/$dailyDate"
}

@Composable
fun SudokuNavHost(
    container: AppContainer,
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()
    val settingsViewModel: SettingsViewModel = viewModel(
        factory = SettingsViewModel.factory(container.preferencesRepository)
    )
    val sharedPrefs by settingsViewModel.preferences.collectAsStateWithLifecycle()

    // Single continuous animated orb layer beneath all screens so orbs drift seamlessly across routes
    Box(modifier = modifier.fillMaxSize()) {
        DynamicAmbientOrbsBackground()

        CompositionLocalProvider(LocalRootBackdropProvided provides true) {
            NavHost(
                navController = navController,
                startDestination = Routes.HOME,
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Transparent),
                enterTransition = { fadeIn(animationSpec = tween(200, delayMillis = 30, easing = FastOutSlowInEasing)) },
                exitTransition = { fadeOut(animationSpec = tween(140, easing = FastOutSlowInEasing)) },
                popEnterTransition = { fadeIn(animationSpec = tween(200, delayMillis = 30, easing = FastOutSlowInEasing)) },
                popExitTransition = { fadeOut(animationSpec = tween(140, easing = FastOutSlowInEasing)) }
            ) {
        composable(Routes.HOME) {
            val homeViewModel: HomeViewModel = viewModel(
                factory = HomeViewModel.factory(
                    sudokuRepository = container.sudokuRepository,
                    preferencesRepository = container.preferencesRepository
                )
            )
            val state by homeViewModel.uiState.collectAsStateWithLifecycle()

            HomeScreen(
                state = state,
                onSelectDifficulty = homeViewModel::selectDifficulty,
                onStartNewGame = { diff ->
                    navController.navigate(Routes.gameRoute(mode = "new", difficulty = diff))
                },
                onContinueGame = {
                    navController.navigate(Routes.gameRoute(mode = "resume"))
                },
                onStartDailyChallenge = { dateIso ->
                    navController.navigate(
                        Routes.gameRoute(
                            mode = "daily",
                            difficulty = Difficulty.MEDIUM,
                            dailyDate = dateIso
                        )
                    )
                },
                onToggleDailyCalendar = homeViewModel::toggleDailyCalendarSheet,
                onShiftCalendarMonth = homeViewModel::shiftCalendarMonth,
                onOpenStats = { navController.navigate(Routes.STATS) },
                onOpenSettings = { navController.navigate(Routes.SETTINGS) }
            )
        }

        composable(
            route = Routes.GAME_PATTERN,
            arguments = listOf(
                navArgument("mode") { type = NavType.StringType },
                navArgument("difficulty") { type = NavType.StringType },
                navArgument("dailyDate") { type = NavType.StringType }
            )
        ) {
            val gameViewModel: GameViewModel = viewModel(
                factory = GameViewModel.factory(
                    sudokuRepository = container.sudokuRepository,
                    preferencesRepository = container.preferencesRepository,
                    feedbackController = container.feedbackController
                )
            )
            val state by gameViewModel.uiState.collectAsStateWithLifecycle()

            GameScreen(
                state = state,
                onBack = {
                    gameViewModel.stopAutoFill()
                    navController.popBackStack()
                },
                onCellClick = gameViewModel::onCellTapped,
                onDigitClick = gameViewModel::onDigitTapped,
                onUndo = gameViewModel::onUndo,
                onErase = gameViewModel::onErase,
                onToggleNotes = gameViewModel::toggleNotesMode,
                onHint = gameViewModel::onRequestOrApplyHint,
                onDismissHint = gameViewModel::dismissHint,
                onApplyHint = gameViewModel::applyActiveHint,
                onToggleInputMode = gameViewModel::toggleInputMode,
                onToggleAutoFill = gameViewModel::onToggleAutoFill,
                onToggleAutoFillPause = gameViewModel::toggleAutoFillPause,
                onAutoFillNextStep = gameViewModel::stepAutoFillNext,
                onSelectAutoFillSpeed = gameViewModel::selectAutoFillSpeed,
                onStopAutoFill = gameViewModel::stopAutoFill,
                onSetPaused = gameViewModel::setPaused,
                onNewPuzzle = { gameViewModel.startNewPuzzle() },
                onContinueAfterMistakes = gameViewModel::continueAfterMistakeLimit,
                settingsSheetContent = {
                    SettingsContent(
                        preferences = sharedPrefs,
                        onSelectTheme = settingsViewModel::setTheme,
                        onSelectDarkConfig = settingsViewModel::setDarkConfig,
                        onToggleSound = settingsViewModel::setSoundEnabled,
                        onToggleHaptics = settingsViewModel::setHapticsEnabled,
                        onToggleShowTimer = settingsViewModel::setShowTimer,
                        onToggleMistakeLimit = settingsViewModel::setMistakeLimitEnabled,
                        onToggleAutoPruneNotes = settingsViewModel::setAutoPruneNotes,
                        onToggleHighlightSelected = settingsViewModel::setHighlightSelected,
                        onToggleHighlightPeerZones = settingsViewModel::setHighlightPeerZones,
                        onToggleHighlightMatchingDigits = settingsViewModel::setHighlightMatchingDigits,
                        onToggleHighlightConflicts = settingsViewModel::setHighlightConflicts,
                        onToggleDimCompletedDigits = settingsViewModel::setDimCompletedDigits,
                        modifier = Modifier.verticalScroll(rememberScrollState())
                    )
                }
            )
        }

        composable(Routes.STATS) {
            val statsViewModel: StatsViewModel = viewModel(
                factory = StatsViewModel.factory(container.sudokuRepository)
            )
            val state by statsViewModel.uiState.collectAsStateWithLifecycle()

            StatsScreen(
                state = state,
                onBack = { navController.popBackStack() },
                onSelectDifficulty = statsViewModel::selectDifficulty,
                onShiftMonth = statsViewModel::shiftMonth
            )
        }

        composable(Routes.SETTINGS) {
            SettingsScreen(
                preferences = sharedPrefs,
                onBack = { navController.popBackStack() },
                onSelectTheme = settingsViewModel::setTheme,
                onSelectDarkConfig = settingsViewModel::setDarkConfig,
                onToggleSound = settingsViewModel::setSoundEnabled,
                onToggleHaptics = settingsViewModel::setHapticsEnabled,
                onToggleShowTimer = settingsViewModel::setShowTimer,
                onToggleMistakeLimit = settingsViewModel::setMistakeLimitEnabled,
                onToggleAutoPruneNotes = settingsViewModel::setAutoPruneNotes,
                onToggleHighlightSelected = settingsViewModel::setHighlightSelected,
                onToggleHighlightPeerZones = settingsViewModel::setHighlightPeerZones,
                onToggleHighlightMatchingDigits = settingsViewModel::setHighlightMatchingDigits,
                onToggleHighlightConflicts = settingsViewModel::setHighlightConflicts,
                        onToggleDimCompletedDigits = settingsViewModel::setDimCompletedDigits
                    )
                }
            }
        }
    }
}
