package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AppLanguage
import com.example.domain.model.AttemptReviewDetail
import com.example.ui.components.SpardhaTopBar

@Composable
fun TestResultScreen(
  attemptDetail: AttemptReviewDetail?,
  language: AppLanguage,
  onBackToTests: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(onBack = onBackToTests)

  Scaffold(
    modifier = modifier
      .fillMaxSize()
      .testTag("test_result_screen"),
    topBar = {
      SpardhaTopBar(
        title = stringResource(id = R.string.result_title),
        onBackClick = onBackToTests,
      )
    },
    containerColor = MaterialTheme.colorScheme.background,
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      if (attemptDetail == null) return@Box
      val summary = attemptDetail.summary
      val optionLabels = listOf("A", "B", "C", "D")

      LazyColumn(
        modifier = Modifier
          .fillMaxWidth()
          .widthIn(max = 760.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        item {
          Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
          ) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(58.dp),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(
                    imageVector = Icons.Rounded.EmojiEvents,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(32.dp),
                  )
                }
              }

              Text(
                text = summary.testPaper.localizedTitle(language),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )

              Text(
                text = stringResource(
                  id = R.string.result_score_format,
                  summary.score,
                  summary.totalMarks,
                ),
                style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.testTag("result_score_text"),
              )

              Text(
                text = stringResource(id = R.string.result_percentage_format, summary.percentage),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )

              Text(
                text = stringResource(
                  id = R.string.result_time_taken,
                  formatSecondsAsMmSs(summary.timeTakenSeconds),
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                ResultStatChip(
                  label = stringResource(id = R.string.result_correct_label),
                  count = summary.correctCount,
                  containerColor = MaterialTheme.colorScheme.primaryContainer,
                  contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                  modifier = Modifier.weight(1f),
                )
                ResultStatChip(
                  label = stringResource(id = R.string.result_wrong_label),
                  count = summary.wrongCount,
                  containerColor = MaterialTheme.colorScheme.errorContainer,
                  contentColor = MaterialTheme.colorScheme.error,
                  modifier = Modifier.weight(1f),
                )
                ResultStatChip(
                  label = stringResource(id = R.string.result_skipped_label),
                  count = summary.skippedCount,
                  containerColor = MaterialTheme.colorScheme.surfaceVariant,
                  contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.weight(1f),
                )
              }

              Spacer(modifier = Modifier.height(4.dp))
              Button(
                onClick = onBackToTests,
                modifier = Modifier
                  .fillMaxWidth()
                  .height(48.dp)
                  .testTag("result_back_to_tests_button"),
                shape = MaterialTheme.shapes.small,
              ) {
                Text(text = stringResource(id = R.string.result_back_to_tests))
              }
            }
          }
        }

        item {
          Text(
            text = stringResource(id = R.string.result_review_title),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
          )
        }

        itemsIndexed(attemptDetail.questions, key = { _, q -> q.id }) { idx, question ->
          val chosenIndex = attemptDetail.selectedAnswers[question.id]
          val isCorrect = chosenIndex == question.correctOptionIndex
          val correctText =
            "${optionLabels.getOrElse(question.correctOptionIndex) { "?" }}. ${question.options.getOrElse(question.correctOptionIndex) { "" }}"
          val chosenText = if (chosenIndex != null) {
            "${optionLabels.getOrElse(chosenIndex) { "?" }}. ${question.options.getOrElse(chosenIndex) { "" }}"
          } else {
            null
          }

          Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(
              width = 1.dp,
              color = if (isCorrect) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
              } else if (chosenIndex != null) {
                MaterialTheme.colorScheme.error.copy(alpha = 0.5f)
              } else {
                MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)
              },
            ),
          ) {
            Column(
              modifier = Modifier.padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                if (isCorrect) {
                  Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                  )
                }
                Text(
                  text = "${idx + 1}. ${question.questionText}",
                  style = MaterialTheme.typography.titleSmall,
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }

              Text(
                text = if (chosenText != null) {
                  stringResource(id = R.string.result_your_answer, chosenText)
                } else {
                  stringResource(id = R.string.result_not_answered)
                },
                style = MaterialTheme.typography.bodySmall,
                color = if (isCorrect) {
                  MaterialTheme.colorScheme.primary
                } else if (chosenText != null) {
                  MaterialTheme.colorScheme.error
                } else {
                  MaterialTheme.colorScheme.onSurfaceVariant
                },
              )

              Text(
                text = stringResource(id = R.string.result_correct_answer, correctText),
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.primary,
              )

              if (question.explanation.isNotBlank()) {
                Surface(
                  shape = MaterialTheme.shapes.small,
                  color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Text(
                    text = "${stringResource(id = R.string.result_explanation_label)} ${question.explanation}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(10.dp),
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun ResultStatChip(
  label: String,
  count: Int,
  containerColor: androidx.compose.ui.graphics.Color,
  contentColor: androidx.compose.ui.graphics.Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = MaterialTheme.shapes.small,
    color = containerColor,
  ) {
    Column(
      modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      Text(
        text = "$count",
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        color = contentColor,
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = contentColor,
      )
    }
  }
}
