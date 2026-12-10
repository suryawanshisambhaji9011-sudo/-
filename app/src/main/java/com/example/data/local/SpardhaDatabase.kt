package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.local.dao.QuestionDao
import com.example.data.local.dao.SubjectDao
import com.example.data.local.dao.TestAttemptDao
import com.example.data.local.dao.TestPaperDao
import com.example.data.local.entity.QuestionEntity
import com.example.data.local.entity.SubjectEntity
import com.example.data.local.entity.TestAttemptEntity
import com.example.data.local.entity.TestPaperEntity

@Database(
  entities = [
    SubjectEntity::class,
    TestPaperEntity::class,
    QuestionEntity::class,
    TestAttemptEntity::class,
  ],
  version = 1,
  exportSchema = false,
)
abstract class SpardhaDatabase : RoomDatabase() {
  abstract fun subjectDao(): SubjectDao
  abstract fun testPaperDao(): TestPaperDao
  abstract fun questionDao(): QuestionDao
  abstract fun testAttemptDao(): TestAttemptDao

  companion object {
    @Volatile
    private var INSTANCE: SpardhaDatabase? = null

    fun getInstance(context: Context): SpardhaDatabase {
      return INSTANCE ?: synchronized(this) {
        INSTANCE ?: Room.databaseBuilder(
          context.applicationContext,
          SpardhaDatabase::class.java,
          "spardha_live_db",
        ).build().also { INSTANCE = it }
      }
    }
  }
}
