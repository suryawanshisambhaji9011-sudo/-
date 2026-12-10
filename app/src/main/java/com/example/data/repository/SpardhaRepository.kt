package com.example.data.repository

import com.example.data.local.SpardhaDatabase
import com.example.data.local.entity.QuestionEntity
import com.example.data.local.entity.SubjectEntity
import com.example.data.local.entity.TestAttemptEntity
import com.example.data.local.entity.TestPaperEntity
import com.example.data.local.seed.DatabaseSeeder
import com.example.data.remote.CloudTestAttempt
import com.example.domain.logic.TestPaperValidator
import com.example.domain.logic.TestScoringCalculator
import com.example.domain.model.AttemptReviewDetail
import com.example.domain.model.AttemptSummary
import com.example.domain.model.Question
import com.example.domain.model.Subject
import com.example.domain.model.SubjectWithStats
import com.example.domain.model.TestApprovalStatus
import com.example.domain.model.TestPaper
import com.example.domain.model.TestPaperSummary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext

interface SpardhaRepository {
  fun observeSubjectsWithStats(): Flow<List<SubjectWithStats>>
  fun observeLiveTestPapers(): Flow<List<TestPaperSummary>>
  fun observeAllTestPapersForAdmin(): Flow<List<TestPaperSummary>>
  fun observeSubjectById(subjectId: Long): Flow<Subject?>
  fun observeLiveTestsForSubject(subjectId: Long): Flow<List<TestPaperSummary>>
  fun observeTestPaperWithQuestions(testPaperId: Long): Flow<Pair<TestPaperSummary, List<Question>>?>
  fun observeAllAttempts(): Flow<List<AttemptSummary>>
  fun observeAttemptDetail(attemptId: Long): Flow<AttemptReviewDetail?>

  suspend fun submitTestAttempt(
    testPaperId: Long,
    selectedAnswers: Map<Long, Int>,
    timeTakenSeconds: Int,
  ): Long

  suspend fun saveSubject(subject: Subject): Long
  suspend fun saveQuestion(question: Question)
  suspend fun deleteQuestion(testPaperId: Long, questionId: Long)
  suspend fun approveAndPublishTest(testPaperId: Long): Boolean
  suspend fun unpublishToDraft(testPaperId: Long)

  suspend fun getAttemptForCloudSync(attemptId: Long): CloudTestAttempt? = null
  suspend fun getAllAttemptsForCloudSync(): List<CloudTestAttempt> = emptyList()
  suspend fun importCloudAttempts(cloudAttempts: List<CloudTestAttempt>) = Unit
  suspend fun clearAttemptsOnAccountSwitch() = Unit
}

class RoomSpardhaRepository(
  private val database: SpardhaDatabase,
  private val seeder: DatabaseSeeder = DatabaseSeeder(database),
) : SpardhaRepository {

  private val subjectDao = database.subjectDao()
  private val testPaperDao = database.testPaperDao()
  private val questionDao = database.questionDao()
  private val attemptDao = database.testAttemptDao()

  private fun seededTrigger(): Flow<Unit> = flow {
    seeder.ensureSeeded()
    emit(Unit)
  }.flowOn(Dispatchers.IO)

  override fun observeSubjectsWithStats(): Flow<List<SubjectWithStats>> =
    combine(
      seededTrigger(),
      subjectDao.observeAllSubjects(),
      testPaperDao.observeTestPapersByStatus(TestPaperEntity.STATUS_APPROVED_LIVE),
      attemptDao.observeAllAttempts(),
    ) { _, subjects, livePapers, attempts ->
      subjects.map { subjectEntity ->
        val subject = subjectEntity.toDomain()
        val subjectLiveCount = livePapers.count { it.subjectId == subject.id }
        val subjectAttempts = attempts.filter { it.subjectId == subject.id }
        val bestAttempt = subjectAttempts.maxByOrNull { it.score }
        SubjectWithStats(
          subject = subject,
          liveTestCount = subjectLiveCount,
          attemptCount = subjectAttempts.size,
          bestScore = bestAttempt?.score,
          bestTotalMarks = bestAttempt?.totalMarks ?: 20,
        )
      }
    }

  override fun observeLiveTestPapers(): Flow<List<TestPaperSummary>> =
    observeAllTestPapersForAdmin().combine(seededTrigger()) { allPapers, _ ->
      TestPaperValidator.filterVisibleToStudents(allPapers)
    }

  override fun observeAllTestPapersForAdmin(): Flow<List<TestPaperSummary>> =
    combine(
      seededTrigger(),
      testPaperDao.observeAllTestPapers(),
      subjectDao.observeAllSubjects(),
      questionDao.observeAllQuestions(),
    ) { _, papers, subjects, questions ->
      val subjectMap = subjects.associateBy { it.id }
      val questionsByTest = questions.groupBy { it.testPaperId }
      papers.mapNotNull { paperEntity ->
        val subject = subjectMap[paperEntity.subjectId]?.toDomain() ?: return@mapNotNull null
        val paperQuestions = questionsByTest[paperEntity.id].orEmpty()
        val computedMarks = paperQuestions.sumOf { it.marks }
        TestPaperSummary(
          testPaper = paperEntity.toDomain(),
          subject = subject,
          questionCount = paperQuestions.size,
          computedTotalMarks = if (paperQuestions.isNotEmpty()) computedMarks else paperEntity.totalMarks,
        )
      }
    }

  override fun observeSubjectById(subjectId: Long): Flow<Subject?> =
    combine(seededTrigger(), subjectDao.observeSubjectById(subjectId)) { _, entity ->
      entity?.toDomain()
    }

  override fun observeLiveTestsForSubject(subjectId: Long): Flow<List<TestPaperSummary>> =
    observeLiveTestPapers().combine(seededTrigger()) { liveTests, _ ->
      liveTests.filter { it.subject.id == subjectId }
    }

  override fun observeTestPaperWithQuestions(
    testPaperId: Long,
  ): Flow<Pair<TestPaperSummary, List<Question>>?> =
    combine(
      seededTrigger(),
      testPaperDao.observeTestPaperById(testPaperId),
      subjectDao.observeAllSubjects(),
      questionDao.observeQuestionsForTest(testPaperId),
    ) { _, paperEntity, subjects, questionEntities ->
      val paper = paperEntity?.toDomain() ?: return@combine null
      val subject = subjects.firstOrNull { it.id == paper.subjectId }?.toDomain() ?: return@combine null
      val questions = questionEntities.map { it.toDomain() }
      val summary = TestPaperSummary(
        testPaper = paper,
        subject = subject,
        questionCount = questions.size,
        computedTotalMarks = questions.sumOf { it.marks },
      )
      summary to questions
    }

  override fun observeAllAttempts(): Flow<List<AttemptSummary>> =
    combine(
      seededTrigger(),
      attemptDao.observeAllAttempts(),
      testPaperDao.observeAllTestPapers(),
      subjectDao.observeAllSubjects(),
    ) { _, attempts, papers, subjects ->
      val paperMap = papers.associateBy { it.id }
      val subjectMap = subjects.associateBy { it.id }
      attempts.mapNotNull { attempt ->
        val paper = paperMap[attempt.testPaperId]?.toDomain() ?: return@mapNotNull null
        val subject = subjectMap[attempt.subjectId]?.toDomain() ?: return@mapNotNull null
        AttemptSummary(
          id = attempt.id,
          testPaper = paper,
          subject = subject,
          score = attempt.score,
          totalMarks = attempt.totalMarks,
          correctCount = attempt.correctCount,
          wrongCount = attempt.wrongCount,
          skippedCount = attempt.skippedCount,
          timeTakenSeconds = attempt.timeTakenSeconds,
          attemptedAtMillis = attempt.attemptedAtMillis,
        )
      }
    }

  override fun observeAttemptDetail(attemptId: Long): Flow<AttemptReviewDetail?> =
    combine(
      seededTrigger(),
      attemptDao.observeAttemptById(attemptId),
      testPaperDao.observeAllTestPapers(),
      subjectDao.observeAllSubjects(),
      questionDao.observeAllQuestions(),
    ) { _, attemptEntity, papers, subjects, allQuestions ->
      val attempt = attemptEntity ?: return@combine null
      val paper = papers.firstOrNull { it.id == attempt.testPaperId }?.toDomain() ?: return@combine null
      val subject = subjects.firstOrNull { it.id == attempt.subjectId }?.toDomain() ?: return@combine null
      val questions = allQuestions
        .filter { it.testPaperId == paper.id }
        .sortedBy { it.orderIndex }
        .map { it.toDomain() }

      val summary = AttemptSummary(
        id = attempt.id,
        testPaper = paper,
        subject = subject,
        score = attempt.score,
        totalMarks = attempt.totalMarks,
        correctCount = attempt.correctCount,
        wrongCount = attempt.wrongCount,
        skippedCount = attempt.skippedCount,
        timeTakenSeconds = attempt.timeTakenSeconds,
        attemptedAtMillis = attempt.attemptedAtMillis,
      )
      AttemptReviewDetail(
        summary = summary,
        questions = questions,
        selectedAnswers = TestScoringCalculator.deserializeAnswers(attempt.selectedAnswersSerialized),
      )
    }

  override suspend fun submitTestAttempt(
    testPaperId: Long,
    selectedAnswers: Map<Long, Int>,
    timeTakenSeconds: Int,
  ): Long = withContext(Dispatchers.IO) {
    seeder.ensureSeeded()
    val paper = testPaperDao.getTestPaperById(testPaperId)
      ?: throw IllegalArgumentException("Test paper $testPaperId not found")
    val questions = questionDao.getQuestionsForTest(testPaperId).map { it.toDomain() }
    val evaluation = TestScoringCalculator.evaluate(
      questions = questions,
      selectedAnswers = selectedAnswers,
      timeTakenSeconds = timeTakenSeconds,
    )
    attemptDao.insertAttempt(
      TestAttemptEntity(
        testPaperId = testPaperId,
        subjectId = paper.subjectId,
        score = evaluation.score,
        totalMarks = evaluation.totalMarks,
        correctCount = evaluation.correctCount,
        wrongCount = evaluation.wrongCount,
        skippedCount = evaluation.skippedCount,
        timeTakenSeconds = evaluation.timeTakenSeconds,
        selectedAnswersSerialized = TestScoringCalculator.serializeAnswers(selectedAnswers),
      ),
    )
  }

  override suspend fun saveSubject(subject: Subject): Long = withContext(Dispatchers.IO) {
    seeder.ensureSeeded()
    val entity = SubjectEntity(
      id = subject.id,
      nameMr = subject.nameMr.trim(),
      nameHi = subject.nameHi.trim().ifBlank { subject.nameMr.trim() },
      nameEn = subject.nameEn.trim().ifBlank { subject.nameMr.trim() },
      descriptionMr = subject.descriptionMr.trim(),
      descriptionHi = subject.descriptionHi.trim().ifBlank { subject.descriptionMr.trim() },
      descriptionEn = subject.descriptionEn.trim().ifBlank { subject.descriptionMr.trim() },
      studyNotesMr = subject.studyNotesMr.trim(),
      studyNotesHi = subject.studyNotesHi.trim().ifBlank { subject.studyNotesMr.trim() },
      studyNotesEn = subject.studyNotesEn.trim().ifBlank { subject.studyNotesMr.trim() },
      iconKey = subject.iconKey,
    )
    if (subject.id == 0L) {
      val newSubjectId = subjectDao.insertSubject(entity)
      testPaperDao.insertTestPaper(
        TestPaperEntity(
          subjectId = newSubjectId,
          titleMr = "${entity.nameMr} — २० गुण चाचणी १",
          titleHi = "${entity.nameHi} — 20 अंक टेस्ट 1",
          titleEn = "${entity.nameEn} — 20 Marks Test 1",
          durationMinutes = 20,
          totalMarks = 0,
          status = TestPaperEntity.STATUS_DRAFT,
        ),
      )
      newSubjectId
    } else {
      subjectDao.updateSubject(entity)
      subject.id
    }
  }

  override suspend fun saveQuestion(question: Question) = withContext(Dispatchers.IO) {
    seeder.ensureSeeded()
    val existingQuestions = questionDao.getQuestionsForTest(question.testPaperId)
    val orderIdx = if (question.id == 0L) {
      (existingQuestions.maxOfOrNull { it.orderIndex } ?: 0) + 1
    } else {
      question.orderIndex
    }
    val entity = QuestionEntity(
      id = question.id,
      testPaperId = question.testPaperId,
      orderIndex = orderIdx,
      questionText = question.questionText.trim(),
      optionA = question.optionA.trim(),
      optionB = question.optionB.trim(),
      optionC = question.optionC.trim(),
      optionD = question.optionD.trim(),
      correctOptionIndex = question.correctOptionIndex.coerceIn(0, 3),
      marks = question.marks.coerceAtLeast(1),
      explanation = question.explanation.trim(),
    )
    if (question.id == 0L) {
      questionDao.insertQuestion(entity)
    } else {
      questionDao.updateQuestion(entity)
    }
    refreshPaperMarksKeepingStatus(question.testPaperId)
  }

  override suspend fun deleteQuestion(testPaperId: Long, questionId: Long) = withContext(Dispatchers.IO) {
    seeder.ensureSeeded()
    questionDao.deleteQuestionById(questionId)
    val remaining = questionDao.getQuestionsForTest(testPaperId)
    remaining.forEachIndexed { idx, q ->
      if (q.orderIndex != idx + 1) {
        questionDao.updateQuestion(q.copy(orderIndex = idx + 1))
      }
    }
    val validation = TestPaperValidator.validateForApproval(remaining.map { it.toDomain() })
    val paper = testPaperDao.getTestPaperById(testPaperId) ?: return@withContext
    val nextStatus = if (paper.status == TestPaperEntity.STATUS_APPROVED_LIVE && !validation.canApprove) {
      TestPaperEntity.STATUS_DRAFT
    } else {
      paper.status
    }
    testPaperDao.updateStatusAndMarks(
      testPaperId = testPaperId,
      status = nextStatus,
      totalMarks = validation.totalMarks,
      updatedAt = System.currentTimeMillis(),
    )
  }

  override suspend fun approveAndPublishTest(testPaperId: Long): Boolean = withContext(Dispatchers.IO) {
    seeder.ensureSeeded()
    val questions = questionDao.getQuestionsForTest(testPaperId).map { it.toDomain() }
    val validation = TestPaperValidator.validateForApproval(questions)
    if (!validation.canApprove) {
      return@withContext false
    }
    testPaperDao.updateStatusAndMarks(
      testPaperId = testPaperId,
      status = TestPaperEntity.STATUS_APPROVED_LIVE,
      totalMarks = validation.totalMarks,
      updatedAt = System.currentTimeMillis(),
    )
    true
  }

  override suspend fun unpublishToDraft(testPaperId: Long) = withContext(Dispatchers.IO) {
    seeder.ensureSeeded()
    val questions = questionDao.getQuestionsForTest(testPaperId).map { it.toDomain() }
    testPaperDao.updateStatusAndMarks(
      testPaperId = testPaperId,
      status = TestPaperEntity.STATUS_DRAFT,
      totalMarks = questions.sumOf { it.marks },
      updatedAt = System.currentTimeMillis(),
    )
  }

  private suspend fun refreshPaperMarksKeepingStatus(testPaperId: Long) {
    val paper = testPaperDao.getTestPaperById(testPaperId) ?: return
    val questions = questionDao.getQuestionsForTest(testPaperId).map { it.toDomain() }
    val validation = TestPaperValidator.validateForApproval(questions)
    val nextStatus = if (paper.status == TestPaperEntity.STATUS_APPROVED_LIVE && !validation.canApprove) {
      TestPaperEntity.STATUS_DRAFT
    } else {
      paper.status
    }
    testPaperDao.updateStatusAndMarks(
      testPaperId = testPaperId,
      status = nextStatus,
      totalMarks = validation.totalMarks,
      updatedAt = System.currentTimeMillis(),
    )
  }

  override suspend fun getAttemptForCloudSync(attemptId: Long): CloudTestAttempt? = withContext(Dispatchers.IO) {
    seeder.ensureSeeded()
    val attempt = attemptDao.getAttemptByIdOnce(attemptId) ?: return@withContext null
    toCloudAttempt(attempt)
  }

  override suspend fun getAllAttemptsForCloudSync(): List<CloudTestAttempt> = withContext(Dispatchers.IO) {
    seeder.ensureSeeded()
    attemptDao.getAllAttemptsOnce().mapNotNull { toCloudAttempt(it) }
  }

  override suspend fun importCloudAttempts(cloudAttempts: List<CloudTestAttempt>) = withContext(Dispatchers.IO) {
    seeder.ensureSeeded()
    val validPaperIds = testPaperDao.getAllTestPaperIds().toHashSet()
    cloudAttempts.forEach { cloud ->
      if (cloud.testPaperId in validPaperIds && cloud.attemptedAtMillis > 0L) {
        val count = attemptDao.countByPaperAndTime(cloud.testPaperId, cloud.attemptedAtMillis)
        if (count == 0) {
          attemptDao.insertAttempt(
            TestAttemptEntity(
              testPaperId = cloud.testPaperId,
              subjectId = cloud.subjectId,
              score = cloud.score,
              totalMarks = cloud.totalMarks,
              correctCount = cloud.correctCount,
              wrongCount = cloud.wrongCount,
              skippedCount = cloud.skippedCount,
              timeTakenSeconds = cloud.timeTakenSeconds,
              selectedAnswersSerialized = cloud.selectedAnswersSerialized,
              attemptedAtMillis = cloud.attemptedAtMillis,
            ),
          )
        }
      }
    }
  }

  override suspend fun clearAttemptsOnAccountSwitch() = withContext(Dispatchers.IO) {
    attemptDao.clearAllAttempts()
  }

  private suspend fun toCloudAttempt(attempt: TestAttemptEntity): CloudTestAttempt? {
    val paper = testPaperDao.getTestPaperById(attempt.testPaperId) ?: return null
    val subject = subjectDao.getSubjectByIdOnce(attempt.subjectId) ?: return null
    return CloudTestAttempt(
      testPaperId = attempt.testPaperId,
      subjectId = attempt.subjectId,
      testTitleMr = paper.titleMr,
      testTitleHi = paper.titleHi,
      testTitleEn = paper.titleEn,
      subjectNameMr = subject.nameMr,
      subjectNameHi = subject.nameHi,
      subjectNameEn = subject.nameEn,
      score = attempt.score,
      totalMarks = attempt.totalMarks,
      correctCount = attempt.correctCount,
      wrongCount = attempt.wrongCount,
      skippedCount = attempt.skippedCount,
      timeTakenSeconds = attempt.timeTakenSeconds,
      selectedAnswersSerialized = attempt.selectedAnswersSerialized,
      attemptedAtMillis = attempt.attemptedAtMillis,
    )
  }
}

private fun SubjectEntity.toDomain(): Subject = Subject(
  id = id,
  nameMr = nameMr,
  nameHi = nameHi,
  nameEn = nameEn,
  descriptionMr = descriptionMr,
  descriptionHi = descriptionHi,
  descriptionEn = descriptionEn,
  studyNotesMr = studyNotesMr,
  studyNotesHi = studyNotesHi,
  studyNotesEn = studyNotesEn,
  iconKey = iconKey,
)

private fun TestPaperEntity.toDomain(): TestPaper = TestPaper(
  id = id,
  subjectId = subjectId,
  titleMr = titleMr,
  titleHi = titleHi,
  titleEn = titleEn,
  durationMinutes = durationMinutes,
  totalMarks = totalMarks,
  status = TestApprovalStatus.fromDbValue(status),
  updatedAtMillis = updatedAtMillis,
)

private fun QuestionEntity.toDomain(): Question = Question(
  id = id,
  testPaperId = testPaperId,
  orderIndex = orderIndex,
  questionText = questionText,
  optionA = optionA,
  optionB = optionB,
  optionC = optionC,
  optionD = optionD,
  correctOptionIndex = correctOptionIndex,
  marks = marks,
  explanation = explanation,
)
