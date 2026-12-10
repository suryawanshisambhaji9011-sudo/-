package com.example.domain.logic

import com.example.domain.model.Question
import com.example.domain.model.TestApprovalStatus
import com.example.domain.model.TestPaperSummary

data class TestValidationResult(
  val totalQuestions: Int,
  val totalMarks: Int,
  val invalidQuestionIds: Set<Long>,
  val isExactTwentyMarks: Boolean,
) {
  val canApprove: Boolean
    get() = totalQuestions > 0 && isExactTwentyMarks && invalidQuestionIds.isEmpty()
}

object TestPaperValidator {
  const val REQUIRED_TOTAL_MARKS = 20

  fun isQuestionValid(question: Question): Boolean =
    question.questionText.isNotBlank() &&
      question.optionA.isNotBlank() &&
      question.optionB.isNotBlank() &&
      question.optionC.isNotBlank() &&
      question.optionD.isNotBlank() &&
      question.correctOptionIndex in 0..3 &&
      question.marks > 0

  fun validateForApproval(questions: List<Question>): TestValidationResult {
    val invalidIds = questions.filterNot(::isQuestionValid).map { it.id }.toSet()
    val totalMarks = questions.sumOf { it.marks }
    return TestValidationResult(
      totalQuestions = questions.size,
      totalMarks = totalMarks,
      invalidQuestionIds = invalidIds,
      isExactTwentyMarks = totalMarks == REQUIRED_TOTAL_MARKS,
    )
  }

  fun filterVisibleToStudents(papers: List<TestPaperSummary>): List<TestPaperSummary> =
    papers.filter { it.testPaper.status == TestApprovalStatus.APPROVED_LIVE }
}
