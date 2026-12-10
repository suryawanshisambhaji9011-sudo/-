package com.example.ui.screens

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Publish
import androidx.compose.material.icons.rounded.Unpublished
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AppLanguage
import com.example.domain.logic.TestPaperValidator
import com.example.domain.model.Question
import com.example.domain.model.TestApprovalStatus
import com.example.domain.model.TestPaperSummary
import com.example.ui.components.SpardhaTopBar
import kotlinx.coroutines.launch

@Composable
fun AdminTestEditorScreen(
  testWithQuestions: Pair<TestPaperSummary, List<Question>>?,
  language: AppLanguage,
  onSaveQuestion: (Question) -> Unit,
  onDeleteQuestion: (testPaperId: Long, questionId: Long) -> Unit,
  onApproveAndPublish: (Long, (Boolean) -> Unit) -> Unit,
  onUnpublishToDraft: (Long) -> Unit,
  onBackClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val snackbarHostState = remember { SnackbarHostState() }
  val coroutineScope = rememberCoroutineScope()

  var editingQuestion by remember { mutableStateOf<Question?>(null) }
  var showQuestionDialog by remember { mutableStateOf(false) }
  var questionToDelete by remember { mutableStateOf<Question?>(null) }

  val summary = testWithQuestions?.first
  val questions = testWithQuestions?.second.orEmpty()
  val validation = remember(questions) { TestPaperValidator.validateForApproval(questions) }
  val statusLiveMsg = stringResource(id = R.string.admin_status_live)
  val statusDraftMsg = stringResource(id = R.string.admin_status_draft)
  val incompleteMsg = stringResource(id = R.string.admin_validation_incomplete)

  Scaffold(
    modifier = modifier
      .fillMaxSize()
      .testTag("admin_test_editor_screen"),
    topBar = {
      SpardhaTopBar(
        title = summary?.subject?.localizedName(language)
          ?: stringResource(id = R.string.admin_editor_title),
        onBackClick = onBackClick,
      )
    },
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    floatingActionButton = {
      if (summary != null) {
        FloatingActionButton(
          onClick = {
            editingQuestion = null
            showQuestionDialog = true
          },
          modifier = Modifier.testTag("admin_add_question_fab"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Add,
            contentDescription = stringResource(id = R.string.admin_add_question),
          )
        }
      }
    },
    containerColor = MaterialTheme.colorScheme.background,
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      if (summary == null) return@Box
      val isLive = summary.testPaper.status == TestApprovalStatus.APPROVED_LIVE

      LazyColumn(
        modifier = Modifier
          .fillMaxWidth()
          .widthIn(max = 800.dp),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 88.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        item {
          Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(
              containerColor = if (validation.canApprove) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
              } else {
                MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f)
              },
            ),
          ) {
            Column(
              modifier = Modifier.padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(
                  imageVector = if (validation.canApprove) {
                    Icons.Rounded.CheckCircle
                  } else {
                    Icons.Rounded.Warning
                  },
                  contentDescription = null,
                  tint = if (validation.canApprove) {
                    MaterialTheme.colorScheme.primary
                  } else {
                    MaterialTheme.colorScheme.error
                  },
                )
                Text(
                  text = stringResource(
                    id = R.string.admin_marks_validation,
                    validation.totalMarks,
                    validation.totalQuestions,
                  ),
                  style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }

              Text(
                text = stringResource(
                  id = if (validation.canApprove) {
                    R.string.admin_validation_ok
                  } else {
                    R.string.admin_validation_incomplete
                  },
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
              )

              if (isLive) {
                OutlinedButton(
                  onClick = {
                    onUnpublishToDraft(summary.testPaper.id)
                    coroutineScope.launch { snackbarHostState.showSnackbar(statusDraftMsg) }
                  },
                  modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("admin_unpublish_button"),
                  shape = MaterialTheme.shapes.small,
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Unpublished,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                  )
                  Spacer(modifier = Modifier.size(6.dp))
                  Text(text = stringResource(id = R.string.admin_unpublish_draft))
                }
              } else {
                Button(
                  onClick = {
                    onApproveAndPublish(summary.testPaper.id) { approved ->
                      coroutineScope.launch {
                        snackbarHostState.showSnackbar(
                          if (approved) statusLiveMsg else incompleteMsg,
                        )
                      }
                    }
                  },
                  enabled = validation.canApprove,
                  modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("admin_approve_publish_button"),
                  shape = MaterialTheme.shapes.small,
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Publish,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                  )
                  Spacer(modifier = Modifier.size(6.dp))
                  Text(text = stringResource(id = R.string.admin_approve_publish))
                }
              }
            }
          }
        }

        itemsIndexed(questions, key = { _, q -> q.id }) { idx, question ->
          val isInvalid = question.id in validation.invalidQuestionIds
          val labels = listOf("A", "B", "C", "D")

          Card(
            modifier = Modifier
              .fillMaxWidth()
              .testTag("admin_question_card_${question.id}"),
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(
              width = 1.dp,
              color = if (isInvalid) {
                MaterialTheme.colorScheme.error
              } else {
                MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)
              },
            ),
          ) {
            Column(
              modifier = Modifier.padding(14.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Row(
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer,
                  ) {
                    Text(
                      text = "${idx + 1}. ${stringResource(id = R.string.test_marks_chip, question.marks)}",
                      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                      color = MaterialTheme.colorScheme.onPrimaryContainer,
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                  }
                  if (isInvalid) {
                    Surface(
                      shape = RoundedCornerShape(50),
                      color = MaterialTheme.colorScheme.errorContainer,
                    ) {
                      Text(
                        text = stringResource(id = R.string.admin_incomplete_badge),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                      )
                    }
                  }
                }

                Row {
                  IconButton(
                    onClick = {
                      editingQuestion = question
                      showQuestionDialog = true
                    },
                    modifier = Modifier.testTag("admin_edit_question_${question.id}"),
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.Edit,
                      contentDescription = stringResource(id = R.string.admin_edit_question),
                      tint = MaterialTheme.colorScheme.primary,
                    )
                  }
                  IconButton(
                    onClick = { questionToDelete = question },
                    modifier = Modifier.testTag("admin_delete_question_${question.id}"),
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.Delete,
                      contentDescription = stringResource(id = R.string.action_delete),
                      tint = MaterialTheme.colorScheme.error,
                    )
                  }
                }
              }

              Text(
                text = question.questionText,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
              )

              question.options.forEachIndexed { optIdx, optText ->
                val isCorrect = optIdx == question.correctOptionIndex
                Text(
                  text = "${labels[optIdx]}. $optText",
                  style = MaterialTheme.typography.bodySmall.copy(
                    fontWeight = if (isCorrect) FontWeight.Bold else FontWeight.Normal,
                  ),
                  color = if (isCorrect) {
                    MaterialTheme.colorScheme.primary
                  } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                  },
                )
              }

              if (question.explanation.isNotBlank()) {
                Text(
                  text = "${stringResource(id = R.string.result_explanation_label)} ${question.explanation}",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        }
      }
    }
  }

  if (showQuestionDialog && summary != null) {
    QuestionEditorDialog(
      testPaperId = summary.testPaper.id,
      initialQuestion = editingQuestion,
      nextOrderIndex = questions.size + 1,
      onDismiss = { showQuestionDialog = false },
      onSave = { saved ->
        onSaveQuestion(saved)
        showQuestionDialog = false
      },
    )
  }

  questionToDelete?.let { target ->
    AlertDialog(
      onDismissRequest = { questionToDelete = null },
      title = { Text(text = stringResource(id = R.string.action_delete)) },
      text = { Text(text = target.questionText) },
      confirmButton = {
        Button(onClick = {
          onDeleteQuestion(target.testPaperId, target.id)
          questionToDelete = null
        }) {
          Text(text = stringResource(id = R.string.action_delete))
        }
      },
      dismissButton = {
        TextButton(onClick = { questionToDelete = null }) {
          Text(text = stringResource(id = R.string.action_cancel))
        }
      },
    )
  }
}

@Composable
private fun QuestionEditorDialog(
  testPaperId: Long,
  initialQuestion: Question?,
  nextOrderIndex: Int,
  onDismiss: () -> Unit,
  onSave: (Question) -> Unit,
) {
  var questionText by remember(initialQuestion) {
    mutableStateOf(initialQuestion?.questionText.orEmpty())
  }
  var optionA by remember(initialQuestion) { mutableStateOf(initialQuestion?.optionA.orEmpty()) }
  var optionB by remember(initialQuestion) { mutableStateOf(initialQuestion?.optionB.orEmpty()) }
  var optionC by remember(initialQuestion) { mutableStateOf(initialQuestion?.optionC.orEmpty()) }
  var optionD by remember(initialQuestion) { mutableStateOf(initialQuestion?.optionD.orEmpty()) }
  var correctIdx by remember(initialQuestion) {
    mutableIntStateOf(initialQuestion?.correctOptionIndex ?: 0)
  }
  var explanation by remember(initialQuestion) {
    mutableStateOf(initialQuestion?.explanation.orEmpty())
  }

  val isFormValid = questionText.isNotBlank() &&
    optionA.isNotBlank() &&
    optionB.isNotBlank() &&
    optionC.isNotBlank() &&
    optionD.isNotBlank()

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Text(
        text = stringResource(
          id = if (initialQuestion == null) R.string.admin_add_question else R.string.admin_edit_question,
        ),
      )
    },
    text = {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        OutlinedTextField(
          value = questionText,
          onValueChange = { questionText = it },
          label = { Text(stringResource(id = R.string.admin_question_label)) },
          minLines = 2,
          maxLines = 4,
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = optionA,
          onValueChange = { optionA = it },
          label = { Text(stringResource(id = R.string.admin_option_label, "A")) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = optionB,
          onValueChange = { optionB = it },
          label = { Text(stringResource(id = R.string.admin_option_label, "B")) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = optionC,
          onValueChange = { optionC = it },
          label = { Text(stringResource(id = R.string.admin_option_label, "C")) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = optionD,
          onValueChange = { optionD = it },
          label = { Text(stringResource(id = R.string.admin_option_label, "D")) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        Text(
          text = stringResource(id = R.string.admin_correct_option_label),
          style = MaterialTheme.typography.labelMedium,
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          listOf("A", "B", "C", "D").forEachIndexed { idx, label ->
            FilterChip(
              selected = correctIdx == idx,
              onClick = { correctIdx = idx },
              label = { Text(label) },
              modifier = Modifier.weight(1f),
            )
          }
        }
        OutlinedTextField(
          value = explanation,
          onValueChange = { explanation = it },
          label = { Text(stringResource(id = R.string.admin_explanation_label)) },
          minLines = 2,
          maxLines = 4,
          modifier = Modifier.fillMaxWidth(),
        )
      }
    },
    confirmButton = {
      Button(
        onClick = {
          onSave(
            Question(
              id = initialQuestion?.id ?: 0L,
              testPaperId = testPaperId,
              orderIndex = initialQuestion?.orderIndex ?: nextOrderIndex,
              questionText = questionText.trim(),
              optionA = optionA.trim(),
              optionB = optionB.trim(),
              optionC = optionC.trim(),
              optionD = optionD.trim(),
              correctOptionIndex = correctIdx,
              marks = initialQuestion?.marks ?: 1,
              explanation = explanation.trim(),
            ),
          )
        },
        enabled = isFormValid,
      ) {
        Text(text = stringResource(id = R.string.action_save))
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text(text = stringResource(id = R.string.action_cancel))
      }
    },
  )
}
