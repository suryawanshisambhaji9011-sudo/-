package com.example

import com.example.domain.logic.AdminPinValidator
import com.example.domain.logic.TestPaperValidator
import com.example.domain.logic.TestScoringCalculator
import com.example.domain.model.Question
import com.example.domain.model.Subject
import com.example.domain.model.TestApprovalStatus
import com.example.domain.model.TestPaper
import com.example.domain.model.TestPaperSummary
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class Phase2LogicTest {

  private fun sampleQuestions(count: Int = 20): List<Question> =
    (1..count).map { index ->
      Question(
        id = index.toLong(),
        testPaperId = 1L,
        orderIndex = index,
        questionText = "Question $index",
        optionA = "Option A",
        optionB = "Option B",
        optionC = "Option C",
        optionD = "Option D",
        correctOptionIndex = index % 4,
        marks = 1,
        explanation = "Explanation $index",
      )
    }

  private fun sampleSubject(): Subject = Subject(
    id = 1L,
    nameMr = "मराठी व्याकरण",
    nameHi = "मराठी व्याकरण",
    nameEn = "Marathi Grammar",
    descriptionMr = "वर्णविचार",
    descriptionHi = "वर्णविचार",
    descriptionEn = "Grammar",
    studyNotesMr = "नोट्स",
    studyNotesHi = "नोट्स",
    studyNotesEn = "Notes",
    iconKey = "language",
  )

  @Test
  fun `admin pin validator accepts 2580 and rejects invalid pins`() {
    assertTrue(AdminPinValidator.verifyPin("2580"))
    assertFalse(AdminPinValidator.verifyPin("0000"))
    assertFalse(AdminPinValidator.verifyPin("258"))
    assertFalse(AdminPinValidator.verifyPin("25801"))
    assertFalse(AdminPinValidator.verifyPin("abcd"))
    assertFalse(AdminPinValidator.verifyPin(""))
  }

  @Test
  fun `test scoring calculator computes score, counts, percentage and serializes answers`() {
    val questions = sampleQuestions(20)
    val selected = buildMap {
      for (i in 0 until 15) {
        put(questions[i].id, questions[i].correctOptionIndex)
      }
      for (i in 15 until 18) {
        put(questions[i].id, (questions[i].correctOptionIndex + 1) % 4)
      }
    }

    val result = TestScoringCalculator.evaluate(
      questions = questions,
      selectedAnswers = selected,
      timeTakenSeconds = 425,
    )

    assertEquals(15, result.score)
    assertEquals(20, result.totalMarks)
    assertEquals(15, result.correctCount)
    assertEquals(3, result.wrongCount)
    assertEquals(2, result.skippedCount)
    assertEquals(75, result.percentage)
    assertEquals(425, result.timeTakenSeconds)

    val serialized = TestScoringCalculator.serializeAnswers(selected)
    assertEquals(selected, TestScoringCalculator.deserializeAnswers(serialized))
  }

  @Test
  fun `test paper validator requires 20 valid marks and filters only approved live tests`() {
    val valid20 = sampleQuestions(20)
    val okResult = TestPaperValidator.validateForApproval(valid20)
    assertTrue(okResult.canApprove)
    assertEquals(20, okResult.totalMarks)
    assertTrue(okResult.invalidQuestionIds.isEmpty())

    val only19 = sampleQuestions(19)
    val shortResult = TestPaperValidator.validateForApproval(only19)
    assertFalse(shortResult.canApprove)
    assertEquals(19, shortResult.totalMarks)

    val withBlankOption = valid20.toMutableList().apply {
      set(0, get(0).copy(optionC = "  "))
    }
    val blankResult = TestPaperValidator.validateForApproval(withBlankOption)
    assertFalse(blankResult.canApprove)
    assertTrue(1L in blankResult.invalidQuestionIds)

    val subject = sampleSubject()
    val draftPaper = TestPaperSummary(
      testPaper = TestPaper(
        id = 10L,
        subjectId = 1L,
        titleMr = "Draft",
        titleHi = "Draft",
        titleEn = "Draft",
        durationMinutes = 20,
        totalMarks = 20,
        status = TestApprovalStatus.DRAFT,
        updatedAtMillis = 0L,
      ),
      subject = subject,
      questionCount = 20,
      computedTotalMarks = 20,
    )
    val livePaper = TestPaperSummary(
      testPaper = draftPaper.testPaper.copy(id = 11L, status = TestApprovalStatus.APPROVED_LIVE),
      subject = subject,
      questionCount = 20,
      computedTotalMarks = 20,
    )

    val visibleToStudents = TestPaperValidator.filterVisibleToStudents(listOf(draftPaper, livePaper))
    assertEquals(1, visibleToStudents.size)
    assertEquals(11L, visibleToStudents.first().testPaper.id)
  }
}
