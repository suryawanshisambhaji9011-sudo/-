package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
  tableName = "test_papers",
  foreignKeys = [
    ForeignKey(
      entity = SubjectEntity::class,
      parentColumns = ["id"],
      childColumns = ["subjectId"],
      onDelete = ForeignKey.CASCADE,
    ),
  ],
  indices = [Index(value = ["subjectId"]), Index(value = ["status"])],
)
data class TestPaperEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val subjectId: Long,
  val titleMr: String,
  val titleHi: String,
  val titleEn: String,
  val durationMinutes: Int = 20,
  val totalMarks: Int = 20,
  val status: String = STATUS_DRAFT,
  val updatedAtMillis: Long = System.currentTimeMillis(),
) {
  companion object {
    const val STATUS_DRAFT = "DRAFT"
    const val STATUS_APPROVED_LIVE = "APPROVED_LIVE"
  }
}
