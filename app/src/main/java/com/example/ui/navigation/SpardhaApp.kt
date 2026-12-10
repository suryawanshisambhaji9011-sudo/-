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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.domain.model.DashboardFeature
import com.example.ui.components.AdminPinDialog
import com.example.ui.components.AppUpdateDialog
import com.example.ui.components.ComingSoonBottomSheet
import com.example.ui.components.SpardhaBottomBar
import com.example.ui.components.SpardhaNavigationRail
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.AdminTestEditorScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LearnScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.RankingScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.SubjectDetailScreen
import com.example.ui.screens.TestAttemptScreen
import com.example.ui.screens.TestResultScreen
import com.example.ui.screens.TestsScreen
import com.example.ui.viewmodel.ExamContentViewModel
import com.example.ui.viewmodel.MainUiState
import com.example.ui.viewmodel.MainViewModel

@Composable
fun SpardhaApp(
  viewModel: MainViewModel,
  examViewModel: ExamContentViewModel,
  uiState: MainUiState,
) {
  if (!uiState.isSplashFinished) {
    SplashScreen(onSplashComplete = viewModel::completeSplash)
    return
  }

  val navController = rememberNavController()
  val navBackStackEntry by navController.currentBackStackEntryAsState()
  val currentDestination = navBackStackEntry?.destination
  val currentLanguage = uiState.preferences.language

  val subjectsWithStats by examViewModel.subjectsWithStats.collectAsStateWithLifecycle()
  val liveTestPapers by examViewModel.liveTestPapers.collectAsStateWithLifecycle()
  val allAdminTestPapers by examViewModel.allAdminTestPapers.collectAsStateWithLifecycle()
  val attempts by examViewModel.attempts.collectAsStateWithLifecycle()

  var selectedComingSoonFeature by remember { mutableStateOf<DashboardFeature?>(null) }
  var showAdminPinDialog by remember { mutableStateOf(false) }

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
              onFeatureClick = { feature ->
                when (feature) {
                  DashboardFeature.LIVE_TEST,
                  DashboardFeature.PRACTICE_TEST,
                  -> navigateToBottomTab(BottomNavDestination.TESTS)

                  DashboardFeature.SUBJECT_STUDY ->
                    navigateToBottomTab(BottomNavDestination.LEARN)

                  DashboardFeature.CURRENT_AFFAIRS -> {
                    val currentAffairsId = subjectsWithStats
                      .firstOrNull { it.subject.iconKey == "newspaper" }
                      ?.subject
                      ?.id
                    if (currentAffairsId != null) {
                      navController.navigate(SubjectDetailRoute(currentAffairsId))
                    } else {
                      navigateToBottomTab(BottomNavDestination.LEARN)
                    }
                  }

                  DashboardFeature.MY_PROGRESS ->
                    navigateToBottomTab(BottomNavDestination.RANKING)

                  DashboardFeature.AI_LEARNING,
                  DashboardFeature.LEADERBOARD,
                  DashboardFeature.PREVIOUS_PAPERS,
                  -> selectedComingSoonFeature = feature
                }
              },
              onProfileClick = { navigateToBottomTab(BottomNavDestination.PROFILE) },
              onSettingsClick = { navController.navigate(SettingsRoute) },
              onAdminLogoTriggered = { showAdminPinDialog = true },
              modifier = Modifier.statusBarsPadding(),
            )
          }

          composable<TestsRoute> {
            TestsScreen(
              liveTests = liveTestPapers,
              subjects = subjectsWithStats,
              language = currentLanguage,
              onStartTest = { testPaperId ->
                navController.navigate(TestAttemptRoute(testPaperId))
              },
              onSettingsClick = { navController.navigate(SettingsRoute) },
            )
          }

          composable<LearnRoute> {
            LearnScreen(
              subjects = subjectsWithStats,
              language = currentLanguage,
              onSubjectClick = { subjectId ->
                navController.navigate(SubjectDetailRoute(subjectId))
              },
              onSettingsClick = { navController.navigate(SettingsRoute) },
            )
          }

          composable<RankingRoute> {
            RankingScreen(
              subjectsWithStats = subjectsWithStats,
              attempts = attempts,
              language = currentLanguage,
              onAttemptClick = { attemptId ->
                navController.navigate(TestResultRoute(attemptId))
              },
              onSettingsClick = { navController.navigate(SettingsRoute) },
            )
          }

          composable<ProfileRoute> {
            ProfileScreen(
              preferences = uiState.preferences,
              onOpenSettings = { navController.navigate(SettingsRoute) },
              onOpenAbout = { navController.navigate(AboutRoute) },
              isCheckingForUpdate = uiState.isCheckingForUpdate,
              updateCheckStatus = uiState.updateCheckStatus,
              onCheckForUpdates = { viewModel.checkForUpdates(manual = true) },
              onClearUpdateStatus = viewModel::clearUpdateCheckStatus,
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
              onAdminLogoTriggered = { showAdminPinDialog = true },
            )
          }

          composable<SubjectDetailRoute> { entry ->
            val args = entry.toRoute<SubjectDetailRoute>()
            val subject by remember(args.subjectId) {
              examViewModel.observeSubject(args.subjectId)
            }.collectAsStateWithLifecycle(initialValue = null)
            val subjectLiveTests by remember(args.subjectId) {
              examViewModel.observeLiveTestsForSubject(args.subjectId)
            }.collectAsStateWithLifecycle(initialValue = emptyList())

            SubjectDetailScreen(
              subject = subject,
              liveTests = subjectLiveTests,
              language = currentLanguage,
              onStartTest = { testPaperId ->
                navController.navigate(TestAttemptRoute(testPaperId))
              },
              onBackClick = { navController.popBackStack() },
            )
          }

          composable<TestAttemptRoute> { entry ->
            val args = entry.toRoute<TestAttemptRoute>()
            val testWithQuestions by remember(args.testPaperId) {
              examViewModel.observeTestWithQuestions(args.testPaperId)
            }.collectAsStateWithLifecycle(initialValue = null)

            TestAttemptScreen(
              testWithQuestions = testWithQuestions,
              language = currentLanguage,
              onSubmitTest = { selectedAnswers, timeTakenSeconds ->
                examViewModel.submitTestAttempt(
                  testPaperId = args.testPaperId,
                  selectedAnswers = selectedAnswers,
                  timeTakenSeconds = timeTakenSeconds,
                ) { attemptId ->
                  navController.navigate(TestResultRoute(attemptId)) {
                    popUpTo<TestAttemptRoute> { inclusive = true }
                  }
                }
              },
              onExitWithoutSubmit = { navController.popBackStack() },
            )
          }

          composable<TestResultRoute> { entry ->
            val args = entry.toRoute<TestResultRoute>()
            val attemptDetail by remember(args.attemptId) {
              examViewModel.observeAttemptDetail(args.attemptId)
            }.collectAsStateWithLifecycle(initialValue = null)

            TestResultScreen(
              attemptDetail = attemptDetail,
              language = currentLanguage,
              onBackToTests = { navController.popBackStack() },
            )
          }

          composable<AdminPanelRoute> {
            AdminPanelScreen(
              subjectsWithStats = subjectsWithStats,
              allTestPapers = allAdminTestPapers,
              language = currentLanguage,
              onSaveSubject = { subject -> examViewModel.saveSubject(subject) },
              onOpenTestEditor = { testPaperId ->
                navController.navigate(AdminTestEditorRoute(testPaperId))
              },
              onBackClick = { navController.popBackStack() },
            )
          }

          composable<AdminTestEditorRoute> { entry ->
            val args = entry.toRoute<AdminTestEditorRoute>()
            val testWithQuestions by remember(args.testPaperId) {
              examViewModel.observeTestWithQuestions(args.testPaperId)
            }.collectAsStateWithLifecycle(initialValue = null)

            AdminTestEditorScreen(
              testWithQuestions = testWithQuestions,
              language = currentLanguage,
              onSaveQuestion = { question -> examViewModel.saveQuestion(question) },
              onDeleteQuestion = { testId, questionId ->
                examViewModel.deleteQuestion(testPaperId = testId, questionId = questionId)
              },
              onApproveAndPublish = { testId, onResult ->
                examViewModel.approveAndPublishTest(testId, onResult)
              },
              onUnpublishToDraft = { testId ->
                examViewModel.unpublishToDraft(testId)
              },
              onBackClick = { navController.popBackStack() },
            )
          }
        }
      }
    }
  }

  if (showAdminPinDialog) {
    AdminPinDialog(
      onDismiss = { showAdminPinDialog = false },
      onPinVerified = {
        showAdminPinDialog = false
        navController.navigate(AdminPanelRoute)
      },
    )
  }

  uiState.availableUpdate?.let { updateInfo ->
    AppUpdateDialog(
      updateInfo = updateInfo,
      language = currentLanguage,
      onUpdateLater = viewModel::snoozeAvailableUpdate,
    )
  }

  selectedComingSoonFeature?.let { feature ->
    ComingSoonBottomSheet(
      feature = feature,
      onDismiss = { selectedComingSoonFeature = null },
    )
  }
}
