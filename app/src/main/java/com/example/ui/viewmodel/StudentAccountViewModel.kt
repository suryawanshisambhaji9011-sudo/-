package com.example.ui.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.remote.CloudStudentProfile
import com.example.data.remote.CloudTestAttempt
import com.example.data.remote.ProfileValidationException
import com.example.data.remote.StudentCloudRepository
import com.example.data.remote.UiCloudState
import com.example.data.remote.UsernameAvailability
import com.example.data.remote.UsernameTakenException
import com.example.data.repository.SpardhaRepository
import com.example.domain.logic.ProfileValidationError
import com.example.domain.logic.ProfileValidator
import com.example.utils.PhotoCompressor
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface ProfileSaveOutcome {
  data object Idle : ProfileSaveOutcome
  data object Saved : ProfileSaveOutcome
  data object UsernameTaken : ProfileSaveOutcome
  data class ValidationFailed(val error: ProfileValidationError) : ProfileSaveOutcome
  data class Failed(val message: String?) : ProfileSaveOutcome
}

class StudentAccountViewModel(
  private val currentUserId: String,
  private val authDisplayName: String,
  private val authEmail: String,
  private val cloudRepository: StudentCloudRepository,
  private val spardhaRepository: SpardhaRepository,
  private val preferencesRepository: UserPreferencesRepository,
) : ViewModel() {

  val profileState: StateFlow<UiCloudState<CloudStudentProfile?>> =
    cloudRepository.observeStudentProfile(currentUserId)
      .map<CloudStudentProfile?, UiCloudState<CloudStudentProfile?>> { UiCloudState.Success(it) }
      .catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
          .filterIsInstance<FirebaseFirestoreException>()
          .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        emit(UiCloudState.Error(rootError.message ?: "Failed to load profile"))
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = UiCloudState.Loading,
      )

  val cloudAttemptsState: StateFlow<UiCloudState<List<CloudTestAttempt>>> =
    cloudRepository.observeCloudAttempts(currentUserId)
      .map<List<CloudTestAttempt>, UiCloudState<List<CloudTestAttempt>>> { UiCloudState.Success(it) }
      .catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
          .filterIsInstance<FirebaseFirestoreException>()
          .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        emit(UiCloudState.Error(rootError.message ?: "Failed to observe cloud attempts"))
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = UiCloudState.Loading,
      )

  private val _usernameAvailability = MutableStateFlow(UsernameAvailability.IDLE)
  val usernameAvailability: StateFlow<UsernameAvailability> = _usernameAvailability.asStateFlow()

  private val _isSavingProfile = MutableStateFlow(false)
  val isSavingProfile: StateFlow<Boolean> = _isSavingProfile.asStateFlow()

  private val _saveOutcome = MutableStateFlow<ProfileSaveOutcome>(ProfileSaveOutcome.Idle)
  val saveOutcome: StateFlow<ProfileSaveOutcome> = _saveOutcome.asStateFlow()

  private val _isCompressingPhoto = MutableStateFlow(false)
  val isCompressingPhoto: StateFlow<Boolean> = _isCompressingPhoto.asStateFlow()

  private var usernameCheckJob: Job? = null

  init {
    bootstrapAccountSync()
  }

  private fun bootstrapAccountSync() {
    if (currentUserId.isBlank()) return
    viewModelScope.launch {
      val previousUid = try {
        preferencesRepository.userPreferencesFlow.first().lastSignedInUid
      } catch (_: Exception) {
        ""
      }

      if (previousUid.isNotEmpty() && previousUid != currentUserId) {
        spardhaRepository.clearAttemptsOnAccountSwitch()
      }
      preferencesRepository.updateLastSignedInUid(currentUserId)

      cloudRepository.ensureInitialProfileExists(
        userId = currentUserId,
        displayName = authDisplayName,
        email = authEmail,
      )

      // Push any offline-taken local attempts for this account up to Firestore
      val localAttempts = spardhaRepository.getAllAttemptsForCloudSync()
      localAttempts.forEach { attempt ->
        cloudRepository.syncAttemptToCloud(currentUserId, attempt)
      }
    }

    // Mirror cloud attempts down into Room so any device gets full attempt history & review
    viewModelScope.launch {
      cloudAttemptsState.collect { state ->
        if (state is UiCloudState.Success) {
          spardhaRepository.importCloudAttempts(state.data)
        }
      }
    }
  }

  fun syncAttemptById(attemptId: Long) {
    if (currentUserId.isBlank() || attemptId <= 0L) return
    viewModelScope.launch {
      val attempt = spardhaRepository.getAttemptForCloudSync(attemptId) ?: return@launch
      cloudRepository.syncAttemptToCloud(currentUserId, attempt)
    }
  }

  fun checkUsernameAvailability(rawUsername: String, currentSavedUsername: String) {
    val normalized = ProfileValidator.normalizeUsername(rawUsername)
    val savedNormalized = ProfileValidator.normalizeUsername(currentSavedUsername)

    usernameCheckJob?.cancel()
    if (normalized.isEmpty()) {
      _usernameAvailability.value = UsernameAvailability.IDLE
      return
    }
    if (!ProfileValidator.isValidRequiredUsername(normalized)) {
      _usernameAvailability.value = UsernameAvailability.INVALID_FORMAT
      return
    }
    if (normalized == savedNormalized && savedNormalized.isNotEmpty()) {
      _usernameAvailability.value = UsernameAvailability.AVAILABLE
      return
    }

    usernameCheckJob = viewModelScope.launch {
      _usernameAvailability.value = UsernameAvailability.CHECKING
      val result = cloudRepository.checkUsernameAvailability(normalized, currentUserId)
      _usernameAvailability.value = result.getOrElse { UsernameAvailability.ERROR }
    }
  }

  fun compressPickedPhoto(
    context: Context,
    uri: Uri,
    onResult: (String?) -> Unit,
  ) {
    viewModelScope.launch {
      _isCompressingPhoto.value = true
      val base64 = PhotoCompressor.compressUriToBase64(context, uri)
      _isCompressingPhoto.value = false
      onResult(base64)
    }
  }

  fun saveProfile(
    previousUsername: String,
    fullName: String,
    rawUsername: String,
    targetExam: String,
    district: String,
    bio: String,
    photoBase64: String,
  ) {
    if (_isSavingProfile.value) return
    viewModelScope.launch {
      _isSavingProfile.value = true
      _saveOutcome.value = ProfileSaveOutcome.Idle

      val result = cloudRepository.saveProfileAndUsername(
        userId = currentUserId,
        previousUsername = previousUsername,
        fullName = fullName,
        rawUsername = rawUsername,
        email = authEmail,
        targetExam = targetExam,
        district = district,
        bio = bio,
        photoBase64 = photoBase64,
      )

      _isSavingProfile.value = false
      result.fold(
        onSuccess = {
          _saveOutcome.value = ProfileSaveOutcome.Saved
        },
        onFailure = { err ->
          _saveOutcome.value = when (err) {
            is UsernameTakenException -> ProfileSaveOutcome.UsernameTaken
            is ProfileValidationException -> ProfileSaveOutcome.ValidationFailed(err.validationError)
            else -> ProfileSaveOutcome.Failed(err.localizedMessage)
          }
        },
      )
    }
  }

  fun clearSaveOutcome() {
    _saveOutcome.value = ProfileSaveOutcome.Idle
  }

  fun resetUsernameAvailability() {
    _usernameAvailability.value = UsernameAvailability.IDLE
  }

  class Factory(
    private val currentUserId: String,
    private val authDisplayName: String,
    private val authEmail: String,
    private val cloudRepository: StudentCloudRepository,
    private val spardhaRepository: SpardhaRepository,
    private val preferencesRepository: UserPreferencesRepository,
  ) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      if (modelClass.isAssignableFrom(StudentAccountViewModel::class.java)) {
        return StudentAccountViewModel(
          currentUserId = currentUserId,
          authDisplayName = authDisplayName,
          authEmail = authEmail,
          cloudRepository = cloudRepository,
          spardhaRepository = spardhaRepository,
          preferencesRepository = preferencesRepository,
        ) as T
      }
      throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
  }
}
