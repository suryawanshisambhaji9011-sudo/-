package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextReplacement
import com.example.data.model.AppLanguage
import com.example.data.model.ThemeMode
import com.example.data.model.UserPreferences
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.remote.CloudStudentProfile
import com.example.data.remote.CloudTestAttempt
import com.example.data.remote.StudentCloudRepository
import com.example.data.remote.UsernameAvailability
import com.example.data.repository.SpardhaRepository
import com.example.domain.model.AttemptReviewDetail
import com.example.domain.model.AttemptSummary
import com.example.domain.model.Question
import com.example.domain.model.Subject
import com.example.domain.model.SubjectWithStats
import com.example.domain.model.TestApprovalStatus
import com.example.domain.model.TestPaper
import com.example.domain.model.TestPaperSummary
import com.example.domain.usecase.ObserveUserPreferencesUseCase
import com.example.domain.usecase.UpdateLanguageUseCase
import com.example.domain.usecase.UpdateThemeModeUseCase
import com.example.ui.auth.AuthSessionState
import com.example.ui.auth.AuthSessionUser
import com.example.ui.navigation.SpardhaApp
import com.example.ui.theme.SpardhaLiveTheme
import com.example.ui.viewmodel.ExamContentViewModel
import com.example.ui.viewmodel.MainUiState
import com.example.ui.viewmodel.MainViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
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

    override suspend fun updateSnoozedVersionCode(versionCode: Int) {
      prefs.value = prefs.value.copy(snoozedUpdateVersionCode = versionCode)
    }

    override suspend fun updateLastSignedInUid(uid: String) {
      prefs.value = prefs.value.copy(lastSignedInUid = uid)
    }
  }

  private class FakeStudentCloudRepository : StudentCloudRepository {
    val profileFlow = MutableStateFlow<CloudStudentProfile?>(
      CloudStudentProfile(
        id = "test_uid_1",
        userId = "test_uid_1",
        fullName = "Aarav Patil",
        username = "aarav_mpsc",
        email = "aarav@example.com",
        targetExam = "MPSC",
        district = "Pune",
      ),
    )
    val attemptsFlow = MutableStateFlow<List<CloudTestAttempt>>(emptyList())

    override fun observeStudentProfile(userId: String): Flow<CloudStudentProfile?> = profileFlow

    override fun observeCloudAttempts(userId: String): Flow<List<CloudTestAttempt>> = attemptsFlow

    override suspend fun ensureInitialProfileExists(
      userId: String,
      displayName: String,
      email: String,
    ): Result<Unit> = Result.success(Unit)

    override suspend fun checkUsernameAvailability(
      rawUsername: String,
      currentUid: String,
    ): Result<UsernameAvailability> = Result.success(UsernameAvailability.AVAILABLE)

    override suspend fun saveProfileAndUsername(
      userId: String,
      previousUsername: String,
      fullName: String,
      rawUsername: String,
      email: String,
      targetExam: String,
      district: String,
      bio: String,
      photoBase64: String,
    ): Result<Unit> {
      profileFlow.value = CloudStudentProfile(
        id = userId,
        userId = userId,
        fullName = fullName.trim(),
        username = rawUsername.trim().lowercase(),
        email = email,
        targetExam = targetExam.trim(),
        district = district.trim(),
        bio = bio.trim(),
        photoBase64 = photoBase64,
      )
      return Result.success(Unit)
    }

    override suspend fun syncAttemptToCloud(
      userId: String,
      attempt: CloudTestAttempt,
    ): Result<Unit> = Result.success(Unit)
  }

  private class FakeSpardhaRepository : SpardhaRepository {
    private val sampleSubject = Subject(
      id = 1L,
      nameMr = "मराठी व्याकरण",
      nameHi = "मराठी व्याकरण",
      nameEn = "Marathi Grammar",
      descriptionMr = "वर्णविचार व शब्दांच्या जाती",
      descriptionHi = "वर्णविचार",
      descriptionEn = "Grammar",
      studyNotesMr = "अभ्यास नोट्स",
      studyNotesHi = "नोट्स",
      studyNotesEn = "Study notes",
      iconKey = "language",
    )
    private val samplePaper = TestPaper(
      id = 1L,
      subjectId = 1L,
      titleMr = "मराठी व्याकरण — २० गुण चाचणी १",
      titleHi = "मराठी व्याकरण — 20 अंक टेस्ट 1",
      titleEn = "Marathi Grammar — 20 Marks Test 1",
      durationMinutes = 20,
      totalMarks = 20,
      status = TestApprovalStatus.APPROVED_LIVE,
      updatedAtMillis = 0L,
    )
    private val summary = TestPaperSummary(
      testPaper = samplePaper,
      subject = sampleSubject,
      questionCount = 20,
      computedTotalMarks = 20,
    )

    override fun observeSubjectsWithStats(): Flow<List<SubjectWithStats>> = flowOf(
      listOf(
        SubjectWithStats(
          subject = sampleSubject,
          liveTestCount = 1,
          attemptCount = 0,
          bestScore = null,
          bestTotalMarks = 20,
        ),
      ),
    )

    override fun observeLiveTestPapers(): Flow<List<TestPaperSummary>> = flowOf(listOf(summary))
    override fun observeAllTestPapersForAdmin(): Flow<List<TestPaperSummary>> = flowOf(listOf(summary))
    override fun observeSubjectById(subjectId: Long): Flow<Subject?> = flowOf(sampleSubject)
    override fun observeLiveTestsForSubject(subjectId: Long): Flow<List<TestPaperSummary>> = flowOf(listOf(summary))
    override fun observeTestPaperWithQuestions(testPaperId: Long): Flow<Pair<TestPaperSummary, List<Question>>?> = flowOf(null)
    override fun observeAllAttempts(): Flow<List<AttemptSummary>> = flowOf(emptyList())
    override fun observeAttemptDetail(attemptId: Long): Flow<AttemptReviewDetail?> = flowOf(null)

    override suspend fun submitTestAttempt(
      testPaperId: Long,
      selectedAnswers: Map<Long, Int>,
      timeTakenSeconds: Int,
    ): Long = 1L

    override suspend fun saveSubject(subject: Subject): Long = 1L
    override suspend fun saveQuestion(question: Question) = Unit
    override suspend fun deleteQuestion(testPaperId: Long, questionId: Long) = Unit
    override suspend fun approveAndPublishTest(testPaperId: Long): Boolean = true
    override suspend fun unpublishToDraft(testPaperId: Long) = Unit
  }

  private fun createMainViewModel(prefsRepo: InMemoryPreferencesRepo): MainViewModel =
    MainViewModel(
      observeUserPreferences = ObserveUserPreferencesUseCase(prefsRepo),
      updateThemeModeUseCase = UpdateThemeModeUseCase(prefsRepo),
      updateLanguageUseCase = UpdateLanguageUseCase(prefsRepo),
    ).apply {
      completeSplash()
    }

  private fun signedInSession(): AuthSessionState = AuthSessionState.SignedIn(
    AuthSessionUser(
      uid = "test_uid_1",
      displayName = "Aarav Patil",
      email = "aarav@example.com",
    ),
  )

  @Test
  fun `signed out state displays AuthScreen with Google Sign-In button`() {
    val prefsRepo = InMemoryPreferencesRepo()
    val mainViewModel = createMainViewModel(prefsRepo)
    val spardhaRepo = FakeSpardhaRepository()
    val examViewModel = ExamContentViewModel(spardhaRepo)

    composeTestRule.setContent {
      SpardhaLiveTheme {
        SpardhaApp(
          viewModel = mainViewModel,
          examViewModel = examViewModel,
          uiState = MainUiState(
            preferences = UserPreferences(),
            isPreferencesLoaded = true,
            isSplashFinished = true,
          ),
          preferencesRepository = prefsRepo,
          spardhaRepository = spardhaRepo,
          studentCloudRepository = FakeStudentCloudRepository(),
          authSessionOverride = AuthSessionState.SignedOut,
        )
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("auth_screen").assertIsDisplayed()
    composeTestRule.onNodeWithTag("google_sign_in_button").performScrollTo().assertIsDisplayed()
  }

  @Test
  fun `home dashboard navigates live test and shows coming soon for AI learning`() {
    val prefsRepo = InMemoryPreferencesRepo()
    val mainViewModel = createMainViewModel(prefsRepo)
    val spardhaRepo = FakeSpardhaRepository()
    val examViewModel = ExamContentViewModel(spardhaRepo)

    composeTestRule.setContent {
      SpardhaLiveTheme {
        SpardhaApp(
          viewModel = mainViewModel,
          examViewModel = examViewModel,
          uiState = MainUiState(
            preferences = UserPreferences(),
            isPreferencesLoaded = true,
            isSplashFinished = true,
          ),
          preferencesRepository = prefsRepo,
          spardhaRepository = spardhaRepo,
          studentCloudRepository = FakeStudentCloudRepository(),
          authSessionOverride = signedInSession(),
        )
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("home_screen").assertIsDisplayed()
    composeTestRule.onNodeWithTag("home_screen").performScrollToNode(hasTestTag("card_ai_learning"))
    composeTestRule.onNodeWithTag("card_ai_learning").performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("coming_soon_message_text").assertIsDisplayed()
    composeTestRule.onNodeWithTag("coming_soon_dismiss_button").performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("home_screen").performScrollToNode(hasTestTag("card_live_test"))
    composeTestRule.onNodeWithTag("card_live_test").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("tests_screen").assertIsDisplayed()
  }

  @Test
  fun `bottom navigation switches across all five screens and settings`() {
    val prefsRepo = InMemoryPreferencesRepo()
    val mainViewModel = createMainViewModel(prefsRepo)
    val spardhaRepo = FakeSpardhaRepository()
    val examViewModel = ExamContentViewModel(spardhaRepo)

    composeTestRule.setContent {
      SpardhaLiveTheme {
        SpardhaApp(
          viewModel = mainViewModel,
          examViewModel = examViewModel,
          uiState = MainUiState(
            preferences = UserPreferences(),
            isPreferencesLoaded = true,
            isSplashFinished = true,
          ),
          preferencesRepository = prefsRepo,
          spardhaRepository = spardhaRepo,
          studentCloudRepository = FakeStudentCloudRepository(),
          authSessionOverride = signedInSession(),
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

  @Test
  fun `profile screen opens edit profile and saves updated username`() {
    val prefsRepo = InMemoryPreferencesRepo()
    val mainViewModel = createMainViewModel(prefsRepo)
    val spardhaRepo = FakeSpardhaRepository()
    val examViewModel = ExamContentViewModel(spardhaRepo)

    composeTestRule.setContent {
      SpardhaLiveTheme {
        SpardhaApp(
          viewModel = mainViewModel,
          examViewModel = examViewModel,
          uiState = MainUiState(
            preferences = UserPreferences(),
            isPreferencesLoaded = true,
            isSplashFinished = true,
          ),
          preferencesRepository = prefsRepo,
          spardhaRepository = spardhaRepo,
          studentCloudRepository = FakeStudentCloudRepository(),
          authSessionOverride = signedInSession(),
        )
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("nav_profile").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("edit_profile_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("edit_profile_screen").assertIsDisplayed()
    composeTestRule.onNodeWithTag("edit_username_input").performScrollTo().performTextReplacement("aarav_topper")
    composeTestRule.onNodeWithTag("save_profile_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("profile_screen").assertIsDisplayed()
    composeTestRule.onNodeWithText("@aarav_topper").assertIsDisplayed()
  }

  @Test
  fun `five taps on logo opens admin pin dialog and pin 2580 opens admin panel`() {
    val prefsRepo = InMemoryPreferencesRepo()
    val mainViewModel = createMainViewModel(prefsRepo)
    val spardhaRepo = FakeSpardhaRepository()
    val examViewModel = ExamContentViewModel(spardhaRepo)

    composeTestRule.setContent {
      SpardhaLiveTheme {
        SpardhaApp(
          viewModel = mainViewModel,
          examViewModel = examViewModel,
          uiState = MainUiState(
            preferences = UserPreferences(),
            isPreferencesLoaded = true,
            isSplashFinished = true,
          ),
          preferencesRepository = prefsRepo,
          spardhaRepository = spardhaRepo,
          studentCloudRepository = FakeStudentCloudRepository(),
          authSessionOverride = signedInSession(),
        )
      }
    }

    composeTestRule.waitForIdle()
    repeat(5) {
      composeTestRule.onNodeWithTag("spardha_logo_admin_trigger").performClick()
    }
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("admin_pin_dialog").assertIsDisplayed()

    composeTestRule.onNodeWithTag("pin_key_2").performClick()
    composeTestRule.onNodeWithTag("pin_key_5").performClick()
    composeTestRule.onNodeWithTag("pin_key_8").performClick()
    composeTestRule.onNodeWithTag("pin_key_0").performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("admin_panel_screen").assertIsDisplayed()
  }

  @Test
  fun `app update dialog displays update now and update later options`() {
    val prefsRepo = InMemoryPreferencesRepo()
    val mainViewModel = createMainViewModel(prefsRepo)
    val spardhaRepo = FakeSpardhaRepository()
    val examViewModel = ExamContentViewModel(spardhaRepo)
    val updateInfo = com.example.domain.model.AppUpdateInfo(
      latestVersionCode = 4,
      latestVersionName = "1.3",
      apkDownloadUrl = "https://github.com/suryawanshisambhaji9011-sudo/-/releases/download/latest/app-debug.apk",
      releaseNotesMr = "नवीन सुधारणा",
      releaseNotesHi = "नए सुधार",
      releaseNotesEn = "New updates",
      isForceUpdate = false,
    )

    composeTestRule.setContent {
      SpardhaLiveTheme {
        SpardhaApp(
          viewModel = mainViewModel,
          examViewModel = examViewModel,
          uiState = MainUiState(
            preferences = UserPreferences(),
            isPreferencesLoaded = true,
            isSplashFinished = true,
            availableUpdate = updateInfo,
          ),
          preferencesRepository = prefsRepo,
          spardhaRepository = spardhaRepo,
          studentCloudRepository = FakeStudentCloudRepository(),
          authSessionOverride = signedInSession(),
        )
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("app_update_dialog").assertIsDisplayed()
    composeTestRule.onNodeWithTag("update_now_button").assertIsDisplayed()
    composeTestRule.onNodeWithTag("update_later_button").assertIsDisplayed()
    composeTestRule.onNodeWithTag("update_later_button").performClick()
    composeTestRule.waitForIdle()
  }
}
