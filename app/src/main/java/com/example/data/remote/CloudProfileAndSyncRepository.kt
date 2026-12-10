package com.example.data.remote

import android.content.Context
import com.example.R
import com.example.domain.logic.ProfileValidator
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class UsernameTakenException(val username: String) :
  IllegalStateException("Username @$username is already taken")

class ProfileValidationException(val validationError: com.example.domain.logic.ProfileValidationError) :
  IllegalArgumentException("Profile validation failed: $validationError")

interface StudentCloudRepository {
  fun observeStudentProfile(userId: String): Flow<CloudStudentProfile?>
  fun observeCloudAttempts(userId: String): Flow<List<CloudTestAttempt>>
  suspend fun ensureInitialProfileExists(userId: String, displayName: String, email: String): Result<Unit>
  suspend fun checkUsernameAvailability(rawUsername: String, currentUid: String): Result<UsernameAvailability>
  suspend fun saveProfileAndUsername(
    userId: String,
    previousUsername: String,
    fullName: String,
    rawUsername: String,
    email: String,
    targetExam: String,
    district: String,
    bio: String,
    photoBase64: String,
  ): Result<Unit>
  suspend fun syncAttemptToCloud(userId: String, attempt: CloudTestAttempt): Result<Unit>
}

class FirestoreStudentCloudRepository(
  private val db: FirebaseFirestore,
  private val auth: FirebaseAuth = Firebase.auth,
) : StudentCloudRepository {

  constructor(context: Context) : this(
    db = FirebaseFirestore.getInstance(
      context.applicationContext.getString(R.string.firestore_database_id),
    ),
    auth = Firebase.auth,
  )

  private fun requireSignedInUid(expectedUid: String): String {
    val activeUid = auth.currentUser?.uid
      ?: throw IllegalStateException("User must sign in with Google before accessing Firestore.")
    require(expectedUid.isNotBlank() && activeUid == expectedUid) {
      "Authenticated UID mismatch."
    }
    return activeUid
  }

  override fun observeStudentProfile(userId: String): Flow<CloudStudentProfile?> = flow {
    if (userId.isBlank() || auth.currentUser?.uid != userId) {
      emit(null)
      return@flow
    }
    val path = "users/$userId"
    emitAll(
      db.collection("users").document(userId)
        .snapshots()
        .map { snapshot ->
          snapshot.toObject(
            CloudStudentProfile::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          )
        }
        .catch { error ->
          val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val exceptionToLog = firestoreError ?: (error as? Exception)
          if (exceptionToLog != null && auth.currentUser?.uid == userId) {
            handleFirestoreError(exceptionToLog, OperationType.GET, path)
          }
          throw error
        },
    )
  }

  override fun observeCloudAttempts(userId: String): Flow<List<CloudTestAttempt>> = flow {
    if (userId.isBlank() || auth.currentUser?.uid != userId) {
      emit(emptyList())
      return@flow
    }
    val path = "users/$userId/attempts"
    emitAll(
      db.collection("users").document(userId).collection("attempts")
        .orderBy("attemptedAtMillis", Query.Direction.DESCENDING)
        .snapshots()
        .map { snapshot ->
          snapshot.toObjects(
            CloudTestAttempt::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          )
        }
        .catch { error ->
          val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val exceptionToLog = firestoreError ?: (error as? Exception)
          if (exceptionToLog != null && auth.currentUser?.uid == userId) {
            handleFirestoreError(exceptionToLog, OperationType.LIST, path)
          }
          throw error
        },
    )
  }

  override suspend fun ensureInitialProfileExists(
    userId: String,
    displayName: String,
    email: String,
  ): Result<Unit> {
    val docPath = "users/$userId"
    return try {
      val uid = requireSignedInUid(userId)
      val docRef = db.collection("users").document(uid)
      val existing = docRef.get().await()
      if (!existing.exists()) {
        val payload = mapOf(
          "userId" to uid,
          "fullName" to displayName.trim().take(ProfileValidator.MAX_FULL_NAME),
          "username" to "",
          "email" to email.trim().take(ProfileValidator.MAX_EMAIL),
          "targetExam" to "",
          "district" to "",
          "bio" to "",
          "photoBase64" to "",
          "createdAt" to FieldValue.serverTimestamp(),
          "updatedAt" to FieldValue.serverTimestamp(),
        )
        docRef.set(payload).await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, docPath)
      Result.failure(e)
    }
  }

  override suspend fun checkUsernameAvailability(
    rawUsername: String,
    currentUid: String,
  ): Result<UsernameAvailability> {
    val normalized = ProfileValidator.normalizeUsername(rawUsername)
    if (!ProfileValidator.isValidRequiredUsername(normalized)) {
      return Result.success(UsernameAvailability.INVALID_FORMAT)
    }
    val docPath = "usernames/$normalized"
    return try {
      requireSignedInUid(currentUid)
      val snapshot = db.collection("usernames").document(normalized).get().await()
      val available = !snapshot.exists() || snapshot.getString("userId") == currentUid
      Result.success(if (available) UsernameAvailability.AVAILABLE else UsernameAvailability.TAKEN)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.GET, docPath)
      Result.failure(e)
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
    val docPath = "users/$userId"
    return try {
      val uid = requireSignedInUid(userId)
      val validation = ProfileValidator.validate(
        fullName = fullName,
        rawUsername = rawUsername,
        targetExam = targetExam,
        district = district,
        bio = bio,
        photoBase64 = photoBase64,
        requireUsername = true,
      )
      if (!validation.isValid && validation.error != null) {
        return Result.failure(ProfileValidationException(validation.error))
      }

      val newUsername = ProfileValidator.normalizeUsername(rawUsername)
      val oldUsername = ProfileValidator.normalizeUsername(previousUsername)

      val newClaimRef = db.collection("usernames").document(newUsername)
      val existingNewClaim = newClaimRef.get().await()
      if (existingNewClaim.exists() && existingNewClaim.getString("userId") != uid) {
        return Result.failure(UsernameTakenException(newUsername))
      }

      val userRef = db.collection("users").document(uid)
      val existingUserSnapshot = userRef.get().await()

      val batch = db.batch()
      if (oldUsername.isNotEmpty() && oldUsername != newUsername) {
        val oldClaimRef = db.collection("usernames").document(oldUsername)
        val oldClaimSnapshot = oldClaimRef.get().await()
        if (oldClaimSnapshot.exists() && oldClaimSnapshot.getString("userId") == uid) {
          batch.delete(oldClaimRef)
        }
      }

      if (!existingNewClaim.exists()) {
        batch.set(
          newClaimRef,
          mapOf(
            "userId" to uid,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
          ),
        )
      }

      val cleanName = fullName.trim().take(ProfileValidator.MAX_FULL_NAME)
      val cleanEmail = email.trim().take(ProfileValidator.MAX_EMAIL)
      val cleanExam = targetExam.trim().take(ProfileValidator.MAX_TARGET_EXAM)
      val cleanDistrict = district.trim().take(ProfileValidator.MAX_DISTRICT)
      val cleanBio = bio.trim().take(ProfileValidator.MAX_BIO)

      if (existingUserSnapshot.exists()) {
        batch.update(
          userRef,
          mapOf(
            "fullName" to cleanName,
            "username" to newUsername,
            "email" to cleanEmail,
            "targetExam" to cleanExam,
            "district" to cleanDistrict,
            "bio" to cleanBio,
            "photoBase64" to photoBase64,
            "updatedAt" to FieldValue.serverTimestamp(),
          ),
        )
      } else {
        batch.set(
          userRef,
          mapOf(
            "userId" to uid,
            "fullName" to cleanName,
            "username" to newUsername,
            "email" to cleanEmail,
            "targetExam" to cleanExam,
            "district" to cleanDistrict,
            "bio" to cleanBio,
            "photoBase64" to photoBase64,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
          ),
        )
      }

      batch.commit().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, docPath)
      Result.failure(e)
    }
  }

  override suspend fun syncAttemptToCloud(
    userId: String,
    attempt: CloudTestAttempt,
  ): Result<Unit> {
    val attemptDocId = "att_${attempt.attemptedAtMillis}_${attempt.testPaperId}"
    val docPath = "users/$userId/attempts/$attemptDocId"
    return try {
      val uid = requireSignedInUid(userId)
      if (attempt.testPaperId <= 0L || attempt.subjectId <= 0L || attempt.attemptedAtMillis <= 0L) {
        return Result.failure(IllegalArgumentException("Invalid attempt identifiers for cloud sync."))
      }
      val docRef = db.collection("users").document(uid)
        .collection("attempts").document(attemptDocId)
      val existing = docRef.get().await()
      if (!existing.exists()) {
        val payload = mapOf(
          "testPaperId" to attempt.testPaperId,
          "subjectId" to attempt.subjectId,
          "testTitleMr" to attempt.testTitleMr.take(160),
          "testTitleHi" to attempt.testTitleHi.take(160),
          "testTitleEn" to attempt.testTitleEn.take(160),
          "subjectNameMr" to attempt.subjectNameMr.take(100),
          "subjectNameHi" to attempt.subjectNameHi.take(100),
          "subjectNameEn" to attempt.subjectNameEn.take(100),
          "score" to attempt.score.coerceIn(0, 1000),
          "totalMarks" to attempt.totalMarks.coerceIn(1, 1000),
          "correctCount" to attempt.correctCount.coerceIn(0, 500),
          "wrongCount" to attempt.wrongCount.coerceIn(0, 500),
          "skippedCount" to attempt.skippedCount.coerceIn(0, 500),
          "timeTakenSeconds" to attempt.timeTakenSeconds.coerceIn(0, 36000),
          "selectedAnswersSerialized" to attempt.selectedAnswersSerialized.take(5000),
          "attemptedAtMillis" to attempt.attemptedAtMillis,
          "createdAt" to FieldValue.serverTimestamp(),
          "updatedAt" to FieldValue.serverTimestamp(),
        )
        docRef.set(payload).await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, docPath)
      Result.failure(e)
    }
  }
}
