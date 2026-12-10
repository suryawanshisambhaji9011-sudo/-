package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
  tableName = "test_attempts",
  foreignKeys = [
    ForeignKey(
      entity = TestPaperEntity::class,
      parentColumns = ["id"],
      childColumns = ["testPaperId"],
      onDelete = ForeignKey.CASCADE,
    ),
  ],
  indices = [Index(value = ["testPaperId"]), Index(value = ["subjectId"])],
)
data class TestAttemptEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val testPaperId: Long,
  val subjectId: Long,
  val score: Int,
  val totalMarks: Int,
  val correctCount: Int,
  val wrongCount: Int,
  val skippedCount: Int,
  val timeTakenSeconds: Int,
  val selectedAnswersSerialized: String,
  val attemptedAtMillis: Long = System.currentTimeMillis(),
)
