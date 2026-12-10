package com.example.data.remote

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class CloudStudentProfile(
  @DocumentId val id: String = "",
  val userId: String = "",
  val fullName: String = "",
  val username: String = "",
  val email: String = "",
  val targetExam: String = "",
  val district: String = "",
  val bio: String = "",
  val photoBase64: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CloudTestAttempt(
  @DocumentId val id: String = "",
  val testPaperId: Long = 0L,
  val subjectId: Long = 0L,
  val testTitleMr: String = "",
  val testTitleHi: String = "",
  val testTitleEn: String = "",
  val subjectNameMr: String = "",
  val subjectNameHi: String = "",
  val subjectNameEn: String = "",
  val score: Int = 0,
  val totalMarks: Int = 20,
  val correctCount: Int = 0,
  val wrongCount: Int = 0,
  val skippedCount: Int = 0,
  val timeTakenSeconds: Int = 0,
  val selectedAnswersSerialized: String = "",
  val attemptedAtMillis: Long = 0L,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

enum class UsernameAvailability {
  IDLE,
  CHECKING,
  AVAILABLE,
  TAKEN,
  INVALID_FORMAT,
  ERROR,
}

sealed interface UiCloudState<out T> {
  data object Loading : UiCloudState<Nothing>
  data class Success<T>(val data: T) : UiCloudState<T>
  data class Error(val message: String) : UiCloudState<Nothing>
}
