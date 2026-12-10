package com.example

import com.example.data.model.AppLanguage
import com.example.data.model.ThemeMode
import com.example.data.model.UserPreferences
import com.example.data.preferences.UserPreferencesRepository
import com.example.domain.usecase.ObserveUserPreferencesUseCase
import com.example.domain.usecase.UpdateLanguageUseCase
import com.example.domain.usecase.UpdateThemeModeUseCase
import com.example.ui.viewmodel.MainViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModelTest {

  private val testDispatcher = StandardTestDispatcher()

  private class FakeUserPreferencesRepository : UserPreferencesRepository {
    private val state = MutableStateFlow(UserPreferences())
    override val userPreferencesFlow: Flow<UserPreferences> = state

    override suspend fun updateThemeMode(themeMode: ThemeMode) {
      state.value = state.value.copy(themeMode = themeMode)
    }

    override suspend fun updateLanguage(language: AppLanguage) {
      state.value = state.value.copy(language = language)
    }

    override suspend fun updateSnoozedVersionCode(versionCode: Int) {
      state.value = state.value.copy(snoozedUpdateVersionCode = versionCode)
    }
  }

  @Before
  fun setup() {
    Dispatchers.setMain(testDispatcher)
  }

  @After
  fun tearDown() {
    Dispatchers.resetMain()
  }

  @Test
  fun `default preferences start with Marathi and System theme`() = runTest {
    val repo = FakeUserPreferencesRepository()
    val viewModel = MainViewModel(
      observeUserPreferences = ObserveUserPreferencesUseCase(repo),
      updateThemeModeUseCase = UpdateThemeModeUseCase(repo),
      updateLanguageUseCase = UpdateLanguageUseCase(repo),
    )

    val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
      viewModel.uiState.collect {}
    }
    testDispatcher.scheduler.advanceUntilIdle()

    val state = viewModel.uiState.first { it.isPreferencesLoaded }
    assertEquals(AppLanguage.MARATHI, state.preferences.language)
    assertEquals(ThemeMode.SYSTEM, state.preferences.themeMode)
    assertFalse(state.isSplashFinished)

    viewModel.completeSplash()
    testDispatcher.scheduler.advanceUntilIdle()
    assertTrue(viewModel.uiState.value.isSplashFinished)

    collectJob.cancel()
  }

  @Test
  fun `updating theme mode and language updates uiState`() = runTest {
    val repo = FakeUserPreferencesRepository()
    val viewModel = MainViewModel(
      observeUserPreferences = ObserveUserPreferencesUseCase(repo),
      updateThemeModeUseCase = UpdateThemeModeUseCase(repo),
      updateLanguageUseCase = UpdateLanguageUseCase(repo),
    )

    val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
      viewModel.uiState.collect {}
    }

    viewModel.updateThemeMode(ThemeMode.DARK)
    viewModel.updateLanguage(AppLanguage.ENGLISH)
    testDispatcher.scheduler.advanceUntilIdle()

    assertEquals(ThemeMode.DARK, viewModel.uiState.value.preferences.themeMode)
    assertEquals(AppLanguage.ENGLISH, viewModel.uiState.value.preferences.language)

    collectJob.cancel()
  }

  @Test
  fun `available update shows and Update Later saves snoozed versionCode`() = runTest {
    val repo = FakeUserPreferencesRepository()
    val checker = object : com.example.data.update.AppUpdateChecker {
      override suspend fun fetchLatestVersionManifest() =
        com.example.domain.model.RemoteAppVersionManifest(
          latestVersionCode = 5,
          latestVersionName = "1.5",
          apkDownloadUrl = "https://github.com/suryawanshisambhaji9011-sudo/-/releases/download/latest/app-debug.apk",
          releaseNotesMr = "नवीन सुधारणा",
          isForceUpdate = false,
        )
    }
    val viewModel = MainViewModel(
      observeUserPreferences = ObserveUserPreferencesUseCase(repo),
      updateThemeModeUseCase = UpdateThemeModeUseCase(repo),
      updateLanguageUseCase = UpdateLanguageUseCase(repo),
      updateSnoozedVersionCodeUseCase = com.example.domain.usecase.UpdateSnoozedVersionCodeUseCase(repo),
      appUpdateChecker = checker,
      currentVersionCode = 2,
    )

    val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
      viewModel.uiState.collect {}
    }
    testDispatcher.scheduler.advanceUntilIdle()

    assertEquals(5, viewModel.uiState.value.availableUpdate?.latestVersionCode)

    viewModel.snoozeAvailableUpdate()
    testDispatcher.scheduler.advanceUntilIdle()

    assertEquals(null, viewModel.uiState.value.availableUpdate)
    assertEquals(5, viewModel.uiState.value.preferences.snoozedUpdateVersionCode)

    collectJob.cancel()
  }
}
