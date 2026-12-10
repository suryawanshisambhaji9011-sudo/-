package com.example

import com.example.data.model.AppLanguage
import com.example.data.model.ThemeMode
import com.example.data.model.UserPreferences
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.remote.CloudStudentProfile
import com.example.data.remote.CloudTestAttempt
import com.example.data.remote.StudentCloudRepository
import com.example.data.remote.UsernameAvailability
import com.example.data.remote.UsernameTakenException
import com.example.data.repository.SpardhaRepository
import com.example.domain.logic.ProfileValidationError
import com.example.domain.logic.ProfileValidator
import com.example.domain.model.AttemptReviewDetail
import com.example.domain.model.AttemptSummary
import com.example.domain.model.Question
import com.example.domain.model.Subject
import com.example.domain.model.SubjectWithStats
import com.example.domain.model.TestPaperSummary
import com.example.ui.viewmodel.ProfileSaveOutcome
import com.example.ui.viewmodel.StudentAccountViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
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
class CloudProfileValidationTest {

  private val testDispatcher = StandardTestDispatcher()

  private class FakePrefsRepo(initialUid: String = "") : UserPreferencesRepository {
    val state = MutableStateFlow(UserPreferences(lastSignedInUid = initialUid))
    override val userPreferencesFlow: Flow<UserPreferences> = state
    override suspend fun updateThemeMode(themeMode: ThemeMode) = Unit
    override suspend fun updateLanguage(language: AppLanguage) = Unit
    override suspend fun updateSnoozedVersionCode(versionCode: Int) = Unit
    override suspend fun updateLastSignedInUid(uid: String) {
      state.value = state.value.copy(lastSignedInUid = uid)
    }
  }

  private class FakeSpardhaSyncRepo : SpardhaRepository {
    var clearedOnSwitch = false
    val importedAttempts = mutableListOf<CloudTestAttempt>()
    val localAttemptsToUpload = mutableListOf<CloudTestAttempt>()

    override fun observeSubjectsWithStats(): Flow<List<SubjectWithStats>> = flowOf(emptyList())
    override fun observeLiveTestPapers(): Flow<List<TestPaperSummary>> = flowOf(emptyList())
    override fun observeAllTestPapersForAdmin(): Flow<List<TestPaperSummary>> = flowOf(emptyList())
    override fun observeSubjectById(subjectId: Long): Flow<Subject?> = flowOf(null)
    override fun observeLiveTestsForSubject(subjectId: Long): Flow<List<TestPaperSummary>> = flowOf(emptyList())
    override fun observeTestPaperWithQuestions(testPaperId: Long): Flow<Pair<TestPaperSummary, List<Question>>?> = flowOf(null)
    override fun observeAllAttempts(): Flow<List<AttemptSummary>> = flowOf(emptyList())
    override fun observeAttemptDetail(attemptId: Long): Flow<AttemptReviewDetail?> = flowOf(null)
    override suspend fun submitTestAttempt(testPaperId: Long, selectedAnswers: Map<Long, Int>, timeTakenSeconds: Int) = 1L
    override suspend fun saveSubject(subject: Subject) = 1L
    override suspend fun saveQuestion(question: Question) = Unit
    override suspend fun deleteQuestion(testPaperId: Long, questionId: Long) = Unit
    override suspend fun approveAndPublishTest(testPaperId: Long) = true
    override suspend fun unpublishToDraft(testPaperId: Long) = Unit

    override suspend fun getAttemptForCloudSync(attemptId: Long): CloudTestAttempt? =
      localAttemptsToUpload.firstOrNull()

    override suspend fun getAllAttemptsForCloudSync(): List<CloudTestAttempt> =
      localAttemptsToUpload.toList()

    override suspend fun importCloudAttempts(cloudAttempts: List<CloudTestAttempt>) {
      importedAttempts.addAll(cloudAttempts)
    }

    override suspend fun clearAttemptsOnAccountSwitch() {
      clearedOnSwitch = true
    }
  }

  private class FakeCloudRepo(
    private val takenUsernames: Set<String> = setOf("taken_user"),
  ) : StudentCloudRepository {
    val profileFlow = MutableStateFlow<CloudStudentProfile?>(null)
    val cloudAttemptsFlow = MutableStateFlow<List<CloudTestAttempt>>(emptyList())
    val syncedAttempts = mutableListOf<CloudTestAttempt>()

    override fun observeStudentProfile(userId: String): Flow<CloudStudentProfile?> = profileFlow
    override fun observeCloudAttempts(userId: String): Flow<List<CloudTestAttempt>> = cloudAttemptsFlow
    override suspend fun ensureInitialProfileExists(userId: String, displayName: String, email: String): Result<Unit> =
      Result.success(Unit)

    override suspend fun checkUsernameAvailability(rawUsername: String, currentUid: String): Result<UsernameAvailability> {
      val norm = ProfileValidator.normalizeUsername(rawUsername)
      return if (norm in takenUsernames) {
        Result.success(UsernameAvailability.TAKEN)
      } else {
        Result.success(UsernameAvailability.AVAILABLE)
      }
    }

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
      val norm = ProfileValidator.normalizeUsername(rawUsername)
      if (norm in takenUsernames) {
        return Result.failure(UsernameTakenException(norm))
      }
      profileFlow.value = CloudStudentProfile(
        id = userId,
        userId = userId,
        fullName = fullName,
        username = norm,
        email = email,
        targetExam = targetExam,
        district = district,
        bio = bio,
        photoBase64 = photoBase64,
      )
      return Result.success(Unit)
    }

    override suspend fun syncAttemptToCloud(userId: String, attempt: CloudTestAttempt): Result<Unit> {
      syncedAttempts.add(attempt)
      return Result.success(Unit)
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
  fun `profile validator enforces username regex and field boundaries matching security rules`() {
    assertEquals("rahul_mpsc", ProfileValidator.normalizeUsername("  @Rahul_MPSC "))
    assertTrue(ProfileValidator.isValidRequiredUsername("rahul_01"))
    assertFalse(ProfileValidator.isValidRequiredUsername("ab"))
    assertFalse(ProfileValidator.isValidRequiredUsername("bad name!"))
    assertFalse(ProfileValidator.isValidRequiredUsername("a".repeat(25)))

    val blankName = ProfileValidator.validate(
      fullName = "  ",
      rawUsername = "rahul_01",
      targetExam = "MPSC",
      district = "Pune",
      bio = "Study",
      photoBase64 = "",
    )
    assertFalse(blankName.isValid)
    assertEquals(ProfileValidationError.FULL_NAME_REQUIRED, blankName.error)

    val oversizedPhoto = ProfileValidator.validate(
      fullName = "Rahul",
      rawUsername = "rahul_01",
      targetExam = "MPSC",
      district = "Pune",
      bio = "Study",
      photoBase64 = "A".repeat(ProfileValidator.MAX_PHOTO_BASE64 + 1),
    )
    assertFalse(oversizedPhoto.isValid)
    assertEquals(ProfileValidationError.PHOTO_TOO_LARGE, oversizedPhoto.error)

    val valid = ProfileValidator.validate(
      fullName = "Rahul Patil",
      rawUsername = "@rahul_patil",
      targetExam = "MPSC",
      district = "Satara",
      bio = "Daily 20-mark practice",
      photoBase64 = "abc123",
    )
    assertTrue(valid.isValid)
  }

  @Test
  fun `student account viewmodel clears local attempts when switching accounts and tracks taken username`() = runTest {
    val prefsRepo = FakePrefsRepo(initialUid = "old_uid")
    val spardhaRepo = FakeSpardhaSyncRepo()
    val cloudRepo = FakeCloudRepo(takenUsernames = setOf("taken_user"))

    val vm = StudentAccountViewModel(
      currentUserId = "new_uid",
      authDisplayName = "Sneha Joshi",
      authEmail = "sneha@example.com",
      cloudRepository = cloudRepo,
      spardhaRepository = spardhaRepo,
      preferencesRepository = prefsRepo,
    )
    testDispatcher.scheduler.advanceUntilIdle()

    assertTrue(spardhaRepo.clearedOnSwitch)
    assertEquals("new_uid", prefsRepo.state.value.lastSignedInUid)

    vm.checkUsernameAvailability("taken_user", "")
    testDispatcher.scheduler.advanceUntilIdle()
    assertEquals(UsernameAvailability.TAKEN, vm.usernameAvailability.value)

    vm.saveProfile(
      previousUsername = "",
      fullName = "Sneha Joshi",
      rawUsername = "taken_user",
      targetExam = "Talathi",
      district = "Nashik",
      bio = "Preparing",
      photoBase64 = "",
    )
    testDispatcher.scheduler.advanceUntilIdle()
    assertEquals(ProfileSaveOutcome.UsernameTaken, vm.saveOutcome.value)

    vm.saveProfile(
      previousUsername = "",
      fullName = "Sneha Joshi",
      rawUsername = "sneha_talathi",
      targetExam = "Talathi",
      district = "Nashik",
      bio = "Preparing",
      photoBase64 = "base64thumb",
    )
    testDispatcher.scheduler.advanceUntilIdle()
    assertEquals(ProfileSaveOutcome.Saved, vm.saveOutcome.value)
    assertEquals("sneha_talathi", cloudRepo.profileFlow.value?.username)
  }
}
