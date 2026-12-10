package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
  tableName = "questions",
  foreignKeys = [
    ForeignKey(
      entity = TestPaperEntity::class,
      parentColumns = ["id"],
      childColumns = ["testPaperId"],
      onDelete = ForeignKey.CASCADE,
    ),
  ],
  indices = [Index(value = ["testPaperId"])],
)
data class QuestionEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val testPaperId: Long,
  val orderIndex: Int,
  val questionText: String,
  val optionA: String,
  val optionB: String,
  val optionC: String,
  val optionD: String,
  val correctOptionIndex: Int,
  val marks: Int = 1,
  val explanation: String,
)
