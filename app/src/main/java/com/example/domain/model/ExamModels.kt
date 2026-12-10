package com.example.domain.model

import com.example.data.model.AppLanguage

enum class TestApprovalStatus(val dbValue: String) {
  DRAFT("DRAFT"),
  APPROVED_LIVE("APPROVED_LIVE");

  companion object {
    fun fromDbValue(value: String): TestApprovalStatus =
      entries.firstOrNull { it.dbValue == value } ?: DRAFT
  }
}

data class Subject(
  val id: Long,
  val nameMr: String,
  val nameHi: String,
  val nameEn: String,
  val descriptionMr: String,
  val descriptionHi: String,
  val descriptionEn: String,
  val studyNotesMr: String,
  val studyNotesHi: String,
  val studyNotesEn: String,
  val iconKey: String,
) {
  fun localizedName(language: AppLanguage): String =
    when (language) {
      AppLanguage.MARATHI -> nameMr
      AppLanguage.HINDI -> nameHi
      AppLanguage.ENGLISH -> nameEn
    }

  fun localizedDescription(language: AppLanguage): String =
    when (language) {
      AppLanguage.MARATHI -> descriptionMr
      AppLanguage.HINDI -> descriptionHi
      AppLanguage.ENGLISH -> descriptionEn
    }

  fun localizedNotes(language: AppLanguage): String =
    when (language) {
      AppLanguage.MARATHI -> studyNotesMr
      AppLanguage.HINDI -> studyNotesHi
      AppLanguage.ENGLISH -> studyNotesEn
    }
}

data class TestPaper(
  val id: Long,
  val subjectId: Long,
  val titleMr: String,
  val titleHi: String,
  val titleEn: String,
  val durationMinutes: Int,
  val totalMarks: Int,
  val status: TestApprovalStatus,
  val updatedAtMillis: Long,
) {
  fun localizedTitle(language: AppLanguage): String =
    when (language) {
      AppLanguage.MARATHI -> titleMr
      AppLanguage.HINDI -> titleHi
      AppLanguage.ENGLISH -> titleEn
    }
}

data class Question(
  val id: Long,
  val testPaperId: Long,
  val orderIndex: Int,
  val questionText: String,
  val optionA: String,
  val optionB: String,
  val optionC: String,
  val optionD: String,
  val correctOptionIndex: Int,
  val marks: Int,
  val explanation: String,
) {
  val options: List<String>
    get() = listOf(optionA, optionB, optionC, optionD)
}

data class SubjectWithStats(
  val subject: Subject,
  val liveTestCount: Int,
  val attemptCount: Int,
  val bestScore: Int?,
  val bestTotalMarks: Int,
)

data class TestPaperSummary(
  val testPaper: TestPaper,
  val subject: Subject,
  val questionCount: Int,
  val computedTotalMarks: Int,
)

data class AttemptSummary(
  val id: Long,
  val testPaper: TestPaper,
  val subject: Subject,
  val score: Int,
  val totalMarks: Int,
  val correctCount: Int,
  val wrongCount: Int,
  val skippedCount: Int,
  val timeTakenSeconds: Int,
  val attemptedAtMillis: Long,
) {
  val percentage: Int
    get() = if (totalMarks > 0) ((score * 100f) / totalMarks).toInt() else 0
}

data class AttemptReviewDetail(
  val summary: AttemptSummary,
  val questions: List<Question>,
  val selectedAnswers: Map<Long, Int>,
)
