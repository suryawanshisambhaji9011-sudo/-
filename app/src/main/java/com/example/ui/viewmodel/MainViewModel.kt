package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.AppLanguage
import com.example.data.model.ThemeMode
import com.example.data.model.UserPreferences
import com.example.data.preferences.UserPreferencesRepository
import com.example.domain.usecase.ObserveUserPreferencesUseCase
import com.example.domain.usecase.UpdateLanguageUseCase
import com.example.domain.usecase.UpdateThemeModeUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class MainUiState(
  val preferences: UserPreferences = UserPreferences(),
  val isPreferencesLoaded: Boolean = false,
  val isSplashFinished: Boolean = false,
)

class MainViewModel(
  observeUserPreferences: ObserveUserPreferencesUseCase,
  private val updateThemeModeUseCase: UpdateThemeModeUseCase,
  private val updateLanguageUseCase: UpdateLanguageUseCase,
) : ViewModel() {

  private val splashFinishedFlow = MutableStateFlow(false)

  val uiState: StateFlow<MainUiState> =
    combine(
      observeUserPreferences(),
      splashFinishedFlow,
    ) { preferences, splashFinished ->
      MainUiState(
        preferences = preferences,
        isPreferencesLoaded = true,
        isSplashFinished = splashFinished,
      )
    }.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5_000),
      initialValue = MainUiState(),
    )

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

  class Factory(
    private val repository: UserPreferencesRepository,
  ) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
        return MainViewModel(
          observeUserPreferences = ObserveUserPreferencesUseCase(repository),
          updateThemeModeUseCase = UpdateThemeModeUseCase(repository),
          updateLanguageUseCase = UpdateLanguageUseCase(repository),
        ) as T
      }
      throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
  }
}
