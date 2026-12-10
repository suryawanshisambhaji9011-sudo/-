package com.example.ui.navigation

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.domain.model.DashboardFeature
import com.example.ui.components.ComingSoonBottomSheet
import com.example.ui.components.SpardhaBottomBar
import com.example.ui.components.SpardhaNavigationRail
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LearnScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.RankingScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.TestsScreen
import com.example.ui.viewmodel.MainUiState
import com.example.ui.viewmodel.MainViewModel

@Composable
fun SpardhaApp(
  viewModel: MainViewModel,
  uiState: MainUiState,
) {
  if (!uiState.isSplashFinished) {
    SplashScreen(onSplashComplete = viewModel::completeSplash)
    return
  }

  val navController = rememberNavController()
  val navBackStackEntry by navController.currentBackStackEntryAsState()
  val currentDestination = navBackStackEntry?.destination

  var selectedComingSoonFeature by remember { mutableStateOf<DashboardFeature?>(null) }

  val isTopLevelRoute = BottomNavDestination.entries.any { dest ->
    currentDestination?.hasRoute(dest.route::class) == true
  } || currentDestination == null

  val navigateToBottomTab: (BottomNavDestination) -> Unit = { destination ->
    navController.navigate(destination.route) {
      popUpTo<HomeRoute> {
        saveState = true
      }
      launchSingleTop = true
      restoreState = true
    }
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useNavigationRail = maxWidth >= 600.dp

    Row(modifier = Modifier.fillMaxSize()) {
      if (isTopLevelRoute && useNavigationRail) {
        SpardhaNavigationRail(
          currentDestination = currentDestination,
          onNavigate = navigateToBottomTab,
        )
      }

      Scaffold(
        modifier = Modifier.weight(1f),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
          if (isTopLevelRoute && !useNavigationRail) {
            SpardhaBottomBar(
              currentDestination = currentDestination,
              onNavigate = navigateToBottomTab,
            )
          }
        },
      ) { innerPadding ->
        NavHost(
          navController = navController,
          startDestination = HomeRoute,
          modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .consumeWindowInsets(innerPadding),
        ) {
          composable<HomeRoute> {
            HomeScreen(
              onFeatureClick = { feature -> selectedComingSoonFeature = feature },
              onProfileClick = { navigateToBottomTab(BottomNavDestination.PROFILE) },
              onSettingsClick = { navController.navigate(SettingsRoute) },
              modifier = Modifier.statusBarsPadding(),
            )
          }

          composable<TestsRoute> {
            TestsScreen(
              onFeatureClick = { feature -> selectedComingSoonFeature = feature },
              onSettingsClick = { navController.navigate(SettingsRoute) },
            )
          }

          composable<LearnRoute> {
            LearnScreen(
              onFeatureClick = { feature -> selectedComingSoonFeature = feature },
              onSettingsClick = { navController.navigate(SettingsRoute) },
            )
          }

          composable<RankingRoute> {
            RankingScreen(
              onFeatureClick = { feature -> selectedComingSoonFeature = feature },
              onSettingsClick = { navController.navigate(SettingsRoute) },
            )
          }

          composable<ProfileRoute> {
            ProfileScreen(
              preferences = uiState.preferences,
              onOpenSettings = { navController.navigate(SettingsRoute) },
              onOpenAbout = { navController.navigate(AboutRoute) },
            )
          }

          composable<SettingsRoute> {
            SettingsScreen(
              preferences = uiState.preferences,
              onSelectThemeMode = viewModel::updateThemeMode,
              onSelectLanguage = viewModel::updateLanguage,
              onBackClick = { navController.popBackStack() },
            )
          }

          composable<AboutRoute> {
            AboutScreen(
              onBackClick = { navController.popBackStack() },
            )
          }
        }
      }
    }
  }

  selectedComingSoonFeature?.let { feature ->
    ComingSoonBottomSheet(
      feature = feature,
      onDismiss = { selectedComingSoonFeature = null },
    )
  }
}
