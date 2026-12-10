package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.local.entity.QuestionEntity
import com.example.data.local.entity.SubjectEntity
import com.example.data.local.entity.TestAttemptEntity
import com.example.data.local.entity.TestPaperEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SubjectDao {
  @Query("SELECT * FROM subjects ORDER BY id ASC")
  fun observeAllSubjects(): Flow<List<SubjectEntity>>

  @Query("SELECT * FROM subjects WHERE id = :subjectId LIMIT 1")
  fun observeSubjectById(subjectId: Long): Flow<SubjectEntity?>

  @Query("SELECT * FROM subjects WHERE id = :subjectId LIMIT 1")
  suspend fun getSubjectByIdOnce(subjectId: Long): SubjectEntity?

  @Query("SELECT COUNT(*) FROM subjects")
  suspend fun getSubjectCount(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertSubject(subject: SubjectEntity): Long

  @Update
  suspend fun updateSubject(subject: SubjectEntity)
}

@Dao
interface TestPaperDao {
  @Query("SELECT * FROM test_papers ORDER BY id ASC")
  fun observeAllTestPapers(): Flow<List<TestPaperEntity>>

  @Query("SELECT * FROM test_papers WHERE status = :status ORDER BY id ASC")
  fun observeTestPapersByStatus(status: String): Flow<List<TestPaperEntity>>

  @Query("SELECT * FROM test_papers WHERE subjectId = :subjectId AND status = :status ORDER BY id ASC")
  fun observeSubjectTestPapersByStatus(subjectId: Long, status: String): Flow<List<TestPaperEntity>>

  @Query("SELECT * FROM test_papers WHERE id = :testPaperId LIMIT 1")
  fun observeTestPaperById(testPaperId: Long): Flow<TestPaperEntity?>

  @Query("SELECT * FROM test_papers WHERE id = :testPaperId LIMIT 1")
  suspend fun getTestPaperById(testPaperId: Long): TestPaperEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertTestPaper(testPaper: TestPaperEntity): Long

  @Update
  suspend fun updateTestPaper(testPaper: TestPaperEntity)

  @Query("SELECT id FROM test_papers")
  suspend fun getAllTestPaperIds(): List<Long>

  @Query("UPDATE test_papers SET status = :status, totalMarks = :totalMarks, updatedAtMillis = :updatedAt WHERE id = :testPaperId")
  suspend fun updateStatusAndMarks(testPaperId: Long, status: String, totalMarks: Int, updatedAt: Long)
}

@Dao
interface QuestionDao {
  @Query("SELECT * FROM questions WHERE testPaperId = :testPaperId ORDER BY orderIndex ASC, id ASC")
  fun observeQuestionsForTest(testPaperId: Long): Flow<List<QuestionEntity>>

  @Query("SELECT * FROM questions ORDER BY testPaperId ASC, orderIndex ASC")
  fun observeAllQuestions(): Flow<List<QuestionEntity>>

  @Query("SELECT * FROM questions WHERE testPaperId = :testPaperId ORDER BY orderIndex ASC, id ASC")
  suspend fun getQuestionsForTest(testPaperId: Long): List<QuestionEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertQuestion(question: QuestionEntity): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertQuestions(questions: List<QuestionEntity>)

  @Update
  suspend fun updateQuestion(question: QuestionEntity)

  @Query("DELETE FROM questions WHERE id = :questionId")
  suspend fun deleteQuestionById(questionId: Long)
}

@Dao
interface TestAttemptDao {
  @Query("SELECT * FROM test_attempts ORDER BY attemptedAtMillis DESC")
  fun observeAllAttempts(): Flow<List<TestAttemptEntity>>

  @Query("SELECT * FROM test_attempts WHERE id = :attemptId LIMIT 1")
  fun observeAttemptById(attemptId: Long): Flow<TestAttemptEntity?>

  @Query("SELECT * FROM test_attempts ORDER BY attemptedAtMillis DESC")
  suspend fun getAllAttemptsOnce(): List<TestAttemptEntity>

  @Query("SELECT * FROM test_attempts WHERE id = :attemptId LIMIT 1")
  suspend fun getAttemptByIdOnce(attemptId: Long): TestAttemptEntity?

  @Query("SELECT COUNT(*) FROM test_attempts WHERE testPaperId = :testPaperId AND attemptedAtMillis = :attemptedAtMillis")
  suspend fun countByPaperAndTime(testPaperId: Long, attemptedAtMillis: Long): Int

  @Query("DELETE FROM test_attempts")
  suspend fun clearAllAttempts()

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAttempt(attempt: TestAttemptEntity): Long
}
