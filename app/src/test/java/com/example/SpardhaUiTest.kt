package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.example.data.model.AppLanguage
import com.example.data.model.ThemeMode
import com.example.data.model.UserPreferences
import com.example.data.preferences.UserPreferencesRepository
import com.example.domain.usecase.ObserveUserPreferencesUseCase
import com.example.domain.usecase.UpdateLanguageUseCase
import com.example.domain.usecase.UpdateThemeModeUseCase
import com.example.ui.navigation.SpardhaApp
import com.example.ui.theme.SpardhaLiveTheme
import com.example.ui.viewmodel.MainUiState
import com.example.ui.viewmodel.MainViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SpardhaUiTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  private class InMemoryPreferencesRepo : UserPreferencesRepository {
    private val prefs = MutableStateFlow(UserPreferences())
    override val userPreferencesFlow: Flow<UserPreferences> = prefs

    override suspend fun updateThemeMode(themeMode: ThemeMode) {
      prefs.value = prefs.value.copy(themeMode = themeMode)
    }

    override suspend fun updateLanguage(language: AppLanguage) {
      prefs.value = prefs.value.copy(language = language)
    }
  }

  private fun createViewModel(): MainViewModel {
    val repo = InMemoryPreferencesRepo()
    return MainViewModel(
      observeUserPreferences = ObserveUserPreferencesUseCase(repo),
      updateThemeModeUseCase = UpdateThemeModeUseCase(repo),
      updateLanguageUseCase = UpdateLanguageUseCase(repo),
    ).apply {
      completeSplash()
    }
  }

  @Test
  fun `home dashboard displays cards and shows coming soon sheet on tap`() {
    val viewModel = createViewModel()
    composeTestRule.setContent {
      SpardhaLiveTheme {
        SpardhaApp(
          viewModel = viewModel,
          uiState = MainUiState(
            preferences = UserPreferences(),
            isPreferencesLoaded = true,
            isSplashFinished = true,
          ),
        )
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("home_screen").assertIsDisplayed()
    composeTestRule.onNodeWithTag("card_live_test").assertIsDisplayed()
    composeTestRule.onNodeWithTag("card_live_test").performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("coming_soon_message_text").assertIsDisplayed()
    composeTestRule.onNodeWithTag("coming_soon_dismiss_button").performClick()
    composeTestRule.waitForIdle()
  }

  @Test
  fun `bottom navigation switches across all five screens and settings`() {
    val viewModel = createViewModel()
    composeTestRule.setContent {
      SpardhaLiveTheme {
        SpardhaApp(
          viewModel = viewModel,
          uiState = MainUiState(
            preferences = UserPreferences(),
            isPreferencesLoaded = true,
            isSplashFinished = true,
          ),
        )
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("nav_tests").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("tests_screen").assertIsDisplayed()

    composeTestRule.onNodeWithTag("nav_learn").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("learn_screen").assertIsDisplayed()

    composeTestRule.onNodeWithTag("nav_ranking").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("ranking_screen").assertIsDisplayed()

    composeTestRule.onNodeWithTag("nav_profile").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("profile_screen").assertIsDisplayed()

    composeTestRule.onNodeWithTag("profile_about_row").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("about_screen").assertIsDisplayed()

    composeTestRule.onNodeWithTag("topbar_back_button").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("profile_language_row").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("settings_screen").assertIsDisplayed()
  }
}
