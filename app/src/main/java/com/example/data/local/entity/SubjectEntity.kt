package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "subjects")
data class SubjectEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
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
)
