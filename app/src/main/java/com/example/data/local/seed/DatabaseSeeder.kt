package com.example.data.local.seed

import androidx.room.withTransaction
import com.example.data.local.SpardhaDatabase
import com.example.data.local.entity.QuestionEntity
import com.example.data.local.entity.TestPaperEntity
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class DatabaseSeeder(private val database: SpardhaDatabase) {
  private val mutex = Mutex()

  suspend fun ensureSeeded() {
    if (database.subjectDao().getSubjectCount() > 0) return
    mutex.withLock {
      if (database.subjectDao().getSubjectCount() > 0) return
      database.withTransaction {
        val now = System.currentTimeMillis()
        SeedSubjectsData.buildBundles().forEach { bundle ->
          val subjectId = database.subjectDao().insertSubject(bundle.subject)
          val testPaperId = database.testPaperDao().insertTestPaper(
            TestPaperEntity(
              subjectId = subjectId,
              titleMr = bundle.testTitleMr,
              titleHi = bundle.testTitleHi,
              titleEn = bundle.testTitleEn,
              durationMinutes = 20,
              totalMarks = bundle.questions.size,
              status = bundle.initialStatus,
              updatedAtMillis = now,
            ),
          )
          val questionEntities = bundle.questions.mapIndexed { index, q ->
            QuestionEntity(
              testPaperId = testPaperId,
              orderIndex = index + 1,
              questionText = q.questionText,
              optionA = q.optionA,
              optionB = q.optionB,
              optionC = q.optionC,
              optionD = q.optionD,
              correctOptionIndex = q.correctOptionIndex,
              marks = 1,
              explanation = q.explanation,
            )
          }
          database.questionDao().insertQuestions(questionEntities)
        }
      }
    }
  }
}
