package com.example.domain.usecase

import com.example.data.model.AppLanguage
import com.example.data.model.ThemeMode
import com.example.data.model.UserPreferences
import com.example.data.preferences.UserPreferencesRepository
import kotlinx.coroutines.flow.Flow

class ObserveUserPreferencesUseCase(
  private val repository: UserPreferencesRepository,
) {
  operator fun invoke(): Flow<UserPreferences> = repository.userPreferencesFlow
}

class UpdateThemeModeUseCase(
  private val repository: UserPreferencesRepository,
) {
  suspend operator fun invoke(themeMode: ThemeMode) = repository.updateThemeMode(themeMode)
}

class UpdateLanguageUseCase(
  private val repository: UserPreferencesRepository,
) {
  suspend operator fun invoke(language: AppLanguage) = repository.updateLanguage(language)
}

class UpdateSnoozedVersionCodeUseCase(
  private val repository: UserPreferencesRepository,
) {
  suspend operator fun invoke(versionCode: Int) = repository.updateSnoozedVersionCode(versionCode)
}
