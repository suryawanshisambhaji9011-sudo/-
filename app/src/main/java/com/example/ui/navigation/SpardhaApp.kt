package com.example.ui.navigation

import android.content.Context
import android.content.ContextWrapper
import androidx.activity.ComponentActivity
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.remote.CloudStudentProfile
import com.example.data.remote.FirestoreStudentCloudRepository
import com.example.data.remote.StudentCloudRepository
import com.example.data.remote.UiCloudState
import com.example.data.repository.SpardhaRepository
import com.example.domain.model.DashboardFeature
import com.example.ui.auth.AuthSessionState
import com.example.ui.auth.AuthSessionUser
import com.example.ui.auth.GoogleSignInHelper
import com.example.ui.components.AdminPinDialog
import com.example.ui.components.AppUpdateDialog
import com.example.ui.components.ComingSoonBottomSheet
import com.example.ui.components.SpardhaBottomBar
import com.example.ui.components.SpardhaNavigationRail
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.AdminTestEditorScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.EditProfileScreen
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
import com.example.ui.viewmodel.StudentAccountViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

@Composable
fun SpardhaApp(
  viewModel: MainViewModel,
  examViewModel: ExamContentViewModel,
  uiState: MainUiState,
  preferencesRepository: UserPreferencesRepository,
  spardhaRepository: SpardhaRepository,
  studentCloudRepository: StudentCloudRepository? = null,
  authSessionOverride: AuthSessionState? = null,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()

  if (authSessionOverride == null) {
    val activityContext = remember(context) { context.findActivityOrNull() ?: context }
    val credentialManager = remember(activityContext) { CredentialManager.create(activityContext) }

    var sessionState by remember {
      val current = GoogleSignInHelper.currentAuthSessionUser()
      mutableStateOf(
        if (current != null) AuthSessionState.SignedIn(current) else AuthSessionState.SignedOut,
      )
    }

    DisposableEffect(Unit) {
      val auth = try {
        Firebase.auth
      } catch (_: Exception) {
        null
      }
      if (auth == null) {
        onDispose { }
      } else {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
          val user = firebaseAuth.currentUser
          sessionState = if (user != null) {
            AuthSessionState.SignedIn(
              AuthSessionUser(
                uid = user.uid,
                displayName = user.displayName.orEmpty(),
                email = user.email.orEmpty(),
              ),
            )
          } else {
            AuthSessionState.SignedOut
          }
        }
        auth.addAuthStateListener(listener)
        onDispose { auth.removeAuthStateListener(listener) }
      }
    }

    LaunchedEffect(Unit) {
      GoogleSignInHelper.attemptAutoSignIn(
        context = activityContext,
        credentialManager = credentialManager,
        onAuthSuccess = {
          GoogleSignInHelper.currentAuthSessionUser()?.let {
            sessionState = AuthSessionState.SignedIn(it)
          }
        },
        onUnauthenticated = { },
        scope = scope,
      )
    }

    SpardhaAppContent(
      viewModel = viewModel,
      examViewModel = examViewModel,
      uiState = uiState,
      sessionState = sessionState,
      preferencesRepository = preferencesRepository,
      spardhaRepository = spardhaRepository,
      studentCloudRepository = studentCloudRepository,
      onAuthSuccess = {
        GoogleSignInHelper.currentAuthSessionUser()?.let {
          sessionState = AuthSessionState.SignedIn(it)
        }
      },
      onSignOut = {
        GoogleSignInHelper.signOut(credentialManager, scope) {
          sessionState = AuthSessionState.SignedOut
        }
      },
    )
  } else {
    SpardhaAppContent(
      viewModel = viewModel,
      examViewModel = examViewModel,
      uiState = uiState,
      sessionState = authSessionOverride,
      preferencesRepository = preferencesRepository,
      spardhaRepository = spardhaRepository,
      studentCloudRepository = studentCloudRepository,
      onAuthSuccess = { },
      onSignOut = { },
    )
  }
}

@Composable
private fun SpardhaAppContent(
  viewModel: MainViewModel,
  examViewModel: ExamContentViewModel,
  uiState: MainUiState,
  sessionState: AuthSessionState,
  preferencesRepository: UserPreferencesRepository,
  spardhaRepository: SpardhaRepository,
  studentCloudRepository: StudentCloudRepository?,
  onAuthSuccess: () -> Unit,
  onSignOut: () -> Unit,
) {
  if (!uiState.isSplashFinished) {
    SplashScreen(onSplashComplete = viewModel::completeSplash)
    return
  }

  when (sessionState) {
    AuthSessionState.SignedOut -> {
      AuthScreen(onAuthSuccess = onAuthSuccess)
    }
    is AuthSessionState.SignedIn -> {
      val context = LocalContext.current
      val uid = sessionState.user.uid
      key(uid) {
        val resolvedCloudRepo = remember(studentCloudRepository, context) {
          studentCloudRepository ?: FirestoreStudentCloudRepository(context.applicationContext)
        }
        val studentAccountViewModel: StudentAccountViewModel = viewModel(
          key = uid,
          factory = StudentAccountViewModel.Factory(
            currentUserId = uid,
            authDisplayName = sessionState.user.displayName,
            authEmail = sessionState.user.email,
            cloudRepository = resolvedCloudRepo,
            spardhaRepository = spardhaRepository,
            preferencesRepository = preferencesRepository,
          ),
        )

        AuthenticatedSpardhaApp(
          viewModel = viewModel,
          examViewModel = examViewModel,
          studentAccountViewModel = studentAccountViewModel,
          sessionUser = sessionState.user,
          uiState = uiState,
          onSignOut = onSignOut,
        )
      }
    }
  }

  uiState.availableUpdate?.let { updateInfo ->
    AppUpdateDialog(
      updateInfo = updateInfo,
      language = uiState.preferences.language,
      onUpdateLater = viewModel::snoozeAvailableUpdate,
    )
  }
}

@Composable
private fun AuthenticatedSpardhaApp(
  viewModel: MainViewModel,
  examViewModel: ExamContentViewModel,
  studentAccountViewModel: StudentAccountViewModel,
  sessionUser: AuthSessionUser,
  uiState: MainUiState,
  onSignOut: () -> Unit,
) {
  val context = LocalContext.current
  val navController = rememberNavController()
  val navBackStackEntry by navController.currentBackStackEntryAsState()
  val currentDestination = navBackStackEntry?.destination
  val currentLanguage = uiState.preferences.language

  val subjectsWithStats by examViewModel.subjectsWithStats.collectAsStateWithLifecycle()
  val liveTestPapers by examViewModel.liveTestPapers.collectAsStateWithLifecycle()
  val allAdminTestPapers by examViewModel.allAdminTestPapers.collectAsStateWithLifecycle()
  val attempts by examViewModel.attempts.collectAsStateWithLifecycle()

  val profileCloudState by studentAccountViewModel.profileState.collectAsStateWithLifecycle()
  val studentProfile: CloudStudentProfile? = (profileCloudState as? UiCloudState.Success)?.data
  val usernameAvailability by studentAccountViewModel.usernameAvailability.collectAsStateWithLifecycle()
  val isCompressingPhoto by studentAccountViewModel.isCompressingPhoto.collectAsStateWithLifecycle()
  val isSavingProfile by studentAccountViewModel.isSavingProfile.collectAsStateWithLifecycle()
  val saveOutcome by studentAccountViewModel.saveOutcome.collectAsStateWithLifecycle()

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
              studentProfile = studentProfile,
              fallbackDisplayName = sessionUser.displayName,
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
              studentProfile = studentProfile,
              fallbackDisplayName = sessionUser.displayName,
              fallbackEmail = sessionUser.email,
              onEditProfile = {
                studentAccountViewModel.resetUsernameAvailability()
                navController.navigate(EditProfileRoute)
              },
              onSignOut = onSignOut,
              onOpenSettings = { navController.navigate(SettingsRoute) },
              onOpenAbout = { navController.navigate(AboutRoute) },
              isCheckingForUpdate = uiState.isCheckingForUpdate,
              updateCheckStatus = uiState.updateCheckStatus,
              onCheckForUpdates = { viewModel.checkForUpdates(manual = true) },
              onClearUpdateStatus = viewModel::clearUpdateCheckStatus,
            )
          }

          composable<EditProfileRoute> {
            EditProfileScreen(
              profile = studentProfile,
              fallbackDisplayName = sessionUser.displayName,
              usernameAvailability = usernameAvailability,
              isCompressingPhoto = isCompressingPhoto,
              isSaving = isSavingProfile,
              saveOutcome = saveOutcome,
              onCheckUsername = { input, saved ->
                studentAccountViewModel.checkUsernameAvailability(input, saved)
              },
              onPickPhotoUri = { uri, onResult ->
                studentAccountViewModel.compressPickedPhoto(context, uri, onResult)
              },
              onSaveProfile = { prevUsername, fullName, uname, exam, district, bio, photo ->
                studentAccountViewModel.saveProfile(
                  previousUsername = prevUsername,
                  fullName = fullName,
                  rawUsername = uname,
                  targetExam = exam,
                  district = district,
                  bio = bio,
                  photoBase64 = photo,
                )
              },
              onClearSaveOutcome = studentAccountViewModel::clearSaveOutcome,
              onBackClick = { navController.popBackStack() },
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
                  studentAccountViewModel.syncAttemptById(attemptId)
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

  selectedComingSoonFeature?.let { feature ->
    ComingSoonBottomSheet(
      feature = feature,
      onDismiss = { selectedComingSoonFeature = null },
    )
  }
}

private tailrec fun Context.findActivityOrNull(): ComponentActivity? = when (this) {
  is ComponentActivity -> this
  is ContextWrapper -> baseContext.findActivityOrNull()
  else -> null
}
