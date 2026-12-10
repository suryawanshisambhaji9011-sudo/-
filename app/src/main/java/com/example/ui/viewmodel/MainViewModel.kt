package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.AppLanguage
import com.example.data.model.ThemeMode
import com.example.data.model.UserPreferences
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.update.AppUpdateChecker
import com.example.data.update.GitHubAppUpdateChecker
import com.example.domain.model.AppUpdateEvaluator
import com.example.domain.model.AppUpdateInfo
import com.example.domain.model.UpdateCheckStatus
import com.example.domain.usecase.ObserveUserPreferencesUseCase
import com.example.domain.usecase.UpdateLanguageUseCase
import com.example.domain.usecase.UpdateSnoozedVersionCodeUseCase
import com.example.domain.usecase.UpdateThemeModeUseCase
import com.example.utils.AppMetadata
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class MainUiState(
  val preferences: UserPreferences = UserPreferences(),
  val isPreferencesLoaded: Boolean = false,
  val isSplashFinished: Boolean = false,
  val availableUpdate: AppUpdateInfo? = null,
  val isCheckingForUpdate: Boolean = false,
  val updateCheckStatus: UpdateCheckStatus = UpdateCheckStatus.NONE,
)

class MainViewModel(
  private val observeUserPreferences: ObserveUserPreferencesUseCase,
  private val updateThemeModeUseCase: UpdateThemeModeUseCase,
  private val updateLanguageUseCase: UpdateLanguageUseCase,
  private val updateSnoozedVersionCodeUseCase: UpdateSnoozedVersionCodeUseCase? = null,
  private val appUpdateChecker: AppUpdateChecker? = null,
  private val currentVersionCode: Int = AppMetadata.versionCode,
) : ViewModel() {

  private val splashFinishedFlow = MutableStateFlow(false)
  private val availableUpdateFlow = MutableStateFlow<AppUpdateInfo?>(null)
  private val checkingUpdateFlow = MutableStateFlow(false)
  private val updateCheckStatusFlow = MutableStateFlow(UpdateCheckStatus.NONE)

  val uiState: StateFlow<MainUiState> =
    combine(
      observeUserPreferences(),
      splashFinishedFlow,
      availableUpdateFlow,
      checkingUpdateFlow,
      updateCheckStatusFlow,
    ) { preferences, splashFinished, availableUpdate, isChecking, checkStatus ->
      MainUiState(
        preferences = preferences,
        isPreferencesLoaded = true,
        isSplashFinished = splashFinished,
        availableUpdate = availableUpdate,
        isCheckingForUpdate = isChecking,
        updateCheckStatus = checkStatus,
      )
    }.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5_000),
      initialValue = MainUiState(),
    )

  init {
    if (appUpdateChecker != null) {
      checkForUpdates(manual = false)
    }
  }

  fun completeSplash() {
    splashFinishedFlow.value = true
  }

  fun updateThemeMode(themeMode: ThemeMode) {
    viewModelScope.launch {
      updateThemeModeUseCase(themeMode)
    }
  }

  fun updateLanguage(language: AppLanguage) {
    viewModelScope.launch {
      updateLanguageUseCase(language)
    }
  }

  fun checkForUpdates(manual: Boolean = true) {
    val checker = appUpdateChecker ?: return
    if (checkingUpdateFlow.value) return
    viewModelScope.launch {
      checkingUpdateFlow.value = true
      if (manual) {
        updateCheckStatusFlow.value = UpdateCheckStatus.NONE
      }
      val manifest = checker.fetchLatestVersionManifest()
      if (manifest == null) {
        if (manual) {
          updateCheckStatusFlow.value = UpdateCheckStatus.FAILED
        }
        checkingUpdateFlow.value = false
        return@launch
      }

      val prefs = observeUserPreferences().first()
      val evaluated = AppUpdateEvaluator.evaluate(
        manifest = manifest,
        currentVersionCode = currentVersionCode,
        snoozedVersionCode = prefs.snoozedUpdateVersionCode,
        ignoreSnooze = manual,
      )
      availableUpdateFlow.value = evaluated
      if (manual && evaluated == null) {
        updateCheckStatusFlow.value = UpdateCheckStatus.UP_TO_DATE
      }
      checkingUpdateFlow.value = false
    }
  }

  fun snoozeAvailableUpdate() {
    val update = availableUpdateFlow.value ?: return
    if (update.isForceUpdate) return
    availableUpdateFlow.value = null
    viewModelScope.launch {
      updateSnoozedVersionCodeUseCase?.invoke(update.latestVersionCode)
    }
  }

  fun clearUpdateCheckStatus() {
    updateCheckStatusFlow.value = UpdateCheckStatus.NONE
  }

  class Factory(
    private val repository: UserPreferencesRepository,
    private val appUpdateChecker: AppUpdateChecker = GitHubAppUpdateChecker(),
  ) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
        return MainViewModel(
          observeUserPreferences = ObserveUserPreferencesUseCase(repository),
          updateThemeModeUseCase = UpdateThemeModeUseCase(repository),
          updateLanguageUseCase = UpdateLanguageUseCase(repository),
          updateSnoozedVersionCodeUseCase = UpdateSnoozedVersionCodeUseCase(repository),
          appUpdateChecker = appUpdateChecker,
        ) as T
      }
      throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
  }
}
