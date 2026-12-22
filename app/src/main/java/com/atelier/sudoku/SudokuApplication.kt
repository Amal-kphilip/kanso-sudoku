package com.atelier.sudoku

import android.app.Application
import com.atelier.sudoku.audio.AndroidFeedbackController
import com.atelier.sudoku.data.local.SudokuDatabase
import com.atelier.sudoku.data.preferences.UserPreferencesRepository
import com.atelier.sudoku.data.repository.SudokuRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

class AppContainer(application: Application) {
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    val database: SudokuDatabase = SudokuDatabase.getInstance(application)
    val sudokuRepository: SudokuRepository = SudokuRepository(database.gameDao())
    val preferencesRepository: UserPreferencesRepository = UserPreferencesRepository(application)
    val feedbackController: AndroidFeedbackController = AndroidFeedbackController(application)

    init {
        preferencesRepository.preferencesFlow
            .onEach { prefs ->
                feedbackController.soundEnabled = prefs.soundEnabled
                feedbackController.hapticsEnabled = prefs.hapticsEnabled
            }
            .launchIn(appScope)
    }
}

class SudokuApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }

    override fun onTerminate() {
        container.feedbackController.release()
        super.onTerminate()
    }
}
