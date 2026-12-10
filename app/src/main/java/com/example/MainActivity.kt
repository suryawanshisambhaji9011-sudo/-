package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.SpardhaDatabase
import com.example.data.preferences.DataStoreUserPreferencesRepository
import com.example.data.repository.RoomSpardhaRepository
import com.example.ui.navigation.SpardhaApp
import com.example.ui.theme.SpardhaLiveTheme
import com.example.ui.viewmodel.ExamContentViewModel
import com.example.ui.viewmodel.MainViewModel
import com.example.utils.createLocalizedContext

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    val preferencesRepository = DataStoreUserPreferencesRepository(applicationContext)
    val mainFactory = MainViewModel.Factory(preferencesRepository)

    val database = SpardhaDatabase.getInstance(applicationContext)
    val examRepository = RoomSpardhaRepository(database)
    val examFactory = ExamContentViewModel.Factory(examRepository)

    setContent {
      val mainViewModel: MainViewModel = viewModel(factory = mainFactory)
      val examViewModel: ExamContentViewModel = viewModel(factory = examFactory)
      val uiState by mainViewModel.uiState.collectAsStateWithLifecycle()

      val baseContext = this@MainActivity
      val localizedContext = remember(uiState.preferences.language) {
        baseContext.createLocalizedContext(uiState.preferences.language)
      }

      CompositionLocalProvider(
        LocalContext provides localizedContext,
        LocalConfiguration provides localizedContext.resources.configuration,
      ) {
        SpardhaLiveTheme(
          themeMode = uiState.preferences.themeMode,
          language = uiState.preferences.language,
          isSplashScreen = !uiState.isSplashFinished,
        ) {
          SpardhaApp(
            viewModel = mainViewModel,
            examViewModel = examViewModel,
            uiState = uiState,
            preferencesRepository = preferencesRepository,
            spardhaRepository = examRepository,
          )
        }
      }
    }
  }
}
