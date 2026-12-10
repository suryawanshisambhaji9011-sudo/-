package com.example.domain.logic

import com.example.domain.model.Question

data class TestEvaluationResult(
  val score: Int,
  val totalMarks: Int,
  val correctCount: Int,
  val wrongCount: Int,
  val skippedCount: Int,
  val percentage: Int,
  val timeTakenSeconds: Int,
)

object TestScoringCalculator {
  fun evaluate(
    questions: List<Question>,
    selectedAnswers: Map<Long, Int>,
    timeTakenSeconds: Int,
  ): TestEvaluationResult {
    var score = 0
    var totalMarks = 0
    var correctCount = 0
    var wrongCount = 0
    var skippedCount = 0

    questions.forEach { question ->
      totalMarks += question.marks
      val chosen = selectedAnswers[question.id]
      when {
        chosen == null -> skippedCount++
        chosen == question.correctOptionIndex -> {
          correctCount++
          score += question.marks
        }
        else -> wrongCount++
      }
    }

    val percentage = if (totalMarks > 0) ((score * 100f) / totalMarks).toInt() else 0
    return TestEvaluationResult(
      score = score,
      totalMarks = totalMarks,
      correctCount = correctCount,
      wrongCount = wrongCount,
      skippedCount = skippedCount,
      percentage = percentage,
      timeTakenSeconds = timeTakenSeconds.coerceAtLeast(0),
    )
  }

  fun serializeAnswers(selectedAnswers: Map<Long, Int>): String =
    selectedAnswers.entries.joinToString(separator = ";") { "${it.key}:${it.value}" }

  fun deserializeAnswers(serialized: String): Map<Long, Int> {
    if (serialized.isBlank()) return emptyMap()
    return serialized.split(";")
      .mapNotNull { entry ->
        val parts = entry.split(":")
        if (parts.size == 2) {
          val qId = parts[0].toLongOrNull()
          val optIdx = parts[1].toIntOrNull()
          if (qId != null && optIdx != null) qId to optIdx else null
        } else {
          null
        }
      }
      .toMap()
  }
}
