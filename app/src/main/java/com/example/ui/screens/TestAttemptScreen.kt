package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AppLanguage
import com.example.domain.model.Question
import com.example.domain.model.TestPaperSummary
import java.util.Locale
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TestAttemptScreen(
  testWithQuestions: Pair<TestPaperSummary, List<Question>>?,
  language: AppLanguage,
  onSubmitTest: (selectedAnswers: Map<Long, Int>, timeTakenSeconds: Int) -> Unit,
  onExitWithoutSubmit: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var currentIndex by remember { mutableIntStateOf(0) }
  val selectedAnswers = remember { mutableStateMapOf<Long, Int>() }
  var showPaletteSheet by remember { mutableStateOf(false) }
  var showSubmitDialog by remember { mutableStateOf(false) }
  var showExitDialog by remember { mutableStateOf(false) }
  var hasSubmitted by remember { mutableStateOf(false) }

  val summary = testWithQuestions?.first
  val questions = testWithQuestions?.second.orEmpty()
  val totalDurationSeconds = remember(summary?.testPaper?.id) {
    ((summary?.testPaper?.durationMinutes ?: 20) * 60).coerceAtLeast(60)
  }
  var remainingSeconds by remember(summary?.testPaper?.id) {
    mutableIntStateOf(totalDurationSeconds)
  }

  fun performSubmit() {
    if (hasSubmitted || questions.isEmpty()) return
    hasSubmitted = true
    val timeTaken = (totalDurationSeconds - remainingSeconds).coerceIn(0, totalDurationSeconds)
    onSubmitTest(selectedAnswers.toMap(), timeTaken)
  }

  LaunchedEffect(summary?.testPaper?.id, questions.size) {
    if (summary == null || questions.isEmpty()) return@LaunchedEffect
    while (remainingSeconds > 0 && !hasSubmitted) {
      delay(1_000L)
      remainingSeconds -= 1
    }
    if (remainingSeconds <= 0 && !hasSubmitted) {
      performSubmit()
    }
  }

  BackHandler(enabled = !hasSubmitted) {
    showExitDialog = true
  }

  val safeIndex = currentIndex.coerceIn(0, (questions.size - 1).coerceAtLeast(0))
  val currentQuestion = questions.getOrNull(safeIndex)

  Scaffold(
    modifier = modifier
      .fillMaxSize()
      .testTag("test_attempt_screen"),
    topBar = {
      TopAppBar(
        title = {
          Column {
            Text(
              text = summary?.subject?.localizedName(language)
                ?: stringResource(id = R.string.nav_tests),
              style = MaterialTheme.typography.titleMedium,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            if (questions.isNotEmpty()) {
              Text(
                text = stringResource(
                  id = R.string.test_question_progress,
                  safeIndex + 1,
                  questions.size,
                ),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        },
        navigationIcon = {
          IconButton(
            onClick = { showExitDialog = true },
            modifier = Modifier.testTag("test_attempt_back_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
              contentDescription = stringResource(id = R.string.cd_back),
            )
          }
        },
        actions = {
          Surface(
            shape = RoundedCornerShape(50),
            color = if (remainingSeconds <= 120) {
              MaterialTheme.colorScheme.errorContainer
            } else {
              MaterialTheme.colorScheme.primaryContainer
            },
            modifier = Modifier.padding(end = 4.dp),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.Schedule,
                contentDescription = null,
                tint = if (remainingSeconds <= 120) {
                  MaterialTheme.colorScheme.error
                } else {
                  MaterialTheme.colorScheme.primary
                },
                modifier = Modifier.size(16.dp),
              )
              Text(
                text = formatSecondsAsMmSs(remainingSeconds),
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = if (remainingSeconds <= 120) {
                  MaterialTheme.colorScheme.error
                } else {
                  MaterialTheme.colorScheme.onPrimaryContainer
                },
                modifier = Modifier.testTag("test_timer_text"),
              )
            }
          }

          IconButton(
            onClick = { showPaletteSheet = true },
            modifier = Modifier.testTag("test_palette_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Apps,
              contentDescription = stringResource(id = R.string.test_palette_title),
            )
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(
          containerColor = MaterialTheme.colorScheme.background,
        ),
      )
    },
    bottomBar = {
      if (questions.isNotEmpty()) {
        Surface(
          tonalElevation = 3.dp,
          color = MaterialTheme.colorScheme.surface,
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            OutlinedButton(
              onClick = { if (safeIndex > 0) currentIndex = safeIndex - 1 },
              enabled = safeIndex > 0,
              modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .testTag("test_prev_button"),
              shape = MaterialTheme.shapes.small,
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.size(4.dp))
              Text(text = stringResource(id = R.string.test_prev_button))
            }

            if (safeIndex < questions.lastIndex) {
              Button(
                onClick = { currentIndex = safeIndex + 1 },
                modifier = Modifier
                  .weight(1f)
                  .height(48.dp)
                  .testTag("test_next_button"),
                shape = MaterialTheme.shapes.small,
              ) {
                Text(text = stringResource(id = R.string.test_next_button))
                Spacer(modifier = Modifier.size(4.dp))
                Icon(
                  imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
              }
            } else {
              Button(
                onClick = { showSubmitDialog = true },
                modifier = Modifier
                  .weight(1f)
                  .height(48.dp)
                  .testTag("test_submit_button"),
                shape = MaterialTheme.shapes.small,
              ) {
                Icon(
                  imageVector = Icons.Rounded.CheckCircle,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.size(4.dp))
                Text(
                  text = stringResource(id = R.string.test_submit_button),
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          }
        }
      }
    },
    containerColor = MaterialTheme.colorScheme.background,
  ) { innerPadding ->
    if (currentQuestion == null) return@Scaffold

    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .widthIn(max = 760.dp)
          .verticalScroll(rememberScrollState())
          .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        LinearProgressIndicator(
          progress = { (safeIndex + 1).toFloat() / questions.size.toFloat() },
          modifier = Modifier
            .fillMaxWidth()
            .height(6.dp)
            .clip(RoundedCornerShape(50)),
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Surface(
            shape = RoundedCornerShape(50),
            color = MaterialTheme.colorScheme.primaryContainer,
          ) {
            Text(
              text = stringResource(id = R.string.test_marks_chip, currentQuestion.marks),
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
            )
          }
          TextButton(
            onClick = { showSubmitDialog = true },
            modifier = Modifier.testTag("test_header_submit_button"),
          ) {
            Text(text = stringResource(id = R.string.test_submit_button))
          }
        }

        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = MaterialTheme.shapes.large,
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
        ) {
          Text(
            text = "${safeIndex + 1}. ${currentQuestion.questionText}",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(18.dp),
          )
        }

        val labels = listOf("A", "B", "C", "D")
        val selectedForCurrent = selectedAnswers[currentQuestion.id]

        currentQuestion.options.forEachIndexed { optionIndex, optionText ->
          val isSelected = selectedForCurrent == optionIndex
          Card(
            modifier = Modifier
              .fillMaxWidth()
              .clip(MaterialTheme.shapes.medium)
              .clickable {
                selectedAnswers[currentQuestion.id] = optionIndex
              }
              .testTag("test_option_$optionIndex"),
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(
              containerColor = if (isSelected) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.8f)
              } else {
                MaterialTheme.colorScheme.surface
              },
            ),
            border = BorderStroke(
              width = if (isSelected) 2.dp else 1.dp,
              color = if (isSelected) {
                MaterialTheme.colorScheme.primary
              } else {
                MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)
              },
            ),
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Surface(
                shape = CircleShape,
                color = if (isSelected) {
                  MaterialTheme.colorScheme.primary
                } else {
                  MaterialTheme.colorScheme.surfaceVariant
                },
                modifier = Modifier.size(32.dp),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Text(
                    text = labels[optionIndex],
                    style = MaterialTheme.typography.labelLarge,
                    color = if (isSelected) {
                      MaterialTheme.colorScheme.onPrimary
                    } else {
                      MaterialTheme.colorScheme.onSurfaceVariant
                    },
                  )
                }
              }
              Text(
                text = optionText,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
              )
            }
          }
        }
      }
    }
  }

  if (showPaletteSheet) {
    ModalBottomSheet(onDismissRequest = { showPaletteSheet = false }) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Text(
          text = stringResource(id = R.string.test_palette_title),
          style = MaterialTheme.typography.titleLarge,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
          Text(
            text = "${stringResource(id = R.string.test_answered_label)}: ${selectedAnswers.size}",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
          )
          Text(
            text = "${stringResource(id = R.string.test_unanswered_label)}: ${(questions.size - selectedAnswers.size).coerceAtLeast(0)}",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        LazyVerticalGrid(
          columns = GridCells.Adaptive(minSize = 52.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier
            .fillMaxWidth()
            .height(260.dp),
        ) {
          itemsIndexed(questions) { idx, q ->
            val isCurrent = idx == safeIndex
            val isAnswered = selectedAnswers.containsKey(q.id)
            FilledTonalButton(
              onClick = {
                currentIndex = idx
                showPaletteSheet = false
              },
              shape = MaterialTheme.shapes.small,
              border = if (isCurrent) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
              modifier = Modifier.height(48.dp),
              contentPadding = PaddingValues(0.dp),
            ) {
              Text(
                text = "${idx + 1}",
                fontWeight = if (isAnswered || isCurrent) FontWeight.Bold else FontWeight.Normal,
                color = if (isAnswered) {
                  MaterialTheme.colorScheme.primary
                } else {
                  MaterialTheme.colorScheme.onSurfaceVariant
                },
              )
            }
          }
        }
        Spacer(modifier = Modifier.height(12.dp))
      }
    }
  }

  if (showSubmitDialog) {
    AlertDialog(
      onDismissRequest = { showSubmitDialog = false },
      title = { Text(text = stringResource(id = R.string.test_submit_confirm_title)) },
      text = {
        Text(
          text = stringResource(
            id = R.string.test_submit_confirm_body,
            questions.size,
            selectedAnswers.size,
          ),
        )
      },
      confirmButton = {
        Button(
          onClick = {
            showSubmitDialog = false
            performSubmit()
          },
          modifier = Modifier.testTag("test_confirm_submit_button"),
        ) {
          Text(text = stringResource(id = R.string.test_submit_button))
        }
      },
      dismissButton = {
        TextButton(onClick = { showSubmitDialog = false }) {
          Text(text = stringResource(id = R.string.action_cancel))
        }
      },
    )
  }

  if (showExitDialog) {
    AlertDialog(
      onDismissRequest = { showExitDialog = false },
      title = { Text(text = stringResource(id = R.string.test_exit_confirm_title)) },
      text = { Text(text = stringResource(id = R.string.test_exit_confirm_body)) },
      confirmButton = {
        Button(onClick = {
          showExitDialog = false
          onExitWithoutSubmit()
        }) {
          Text(text = stringResource(id = R.string.test_exit_confirm_yes))
        }
      },
      dismissButton = {
        TextButton(onClick = { showExitDialog = false }) {
          Text(text = stringResource(id = R.string.action_cancel))
        }
      },
    )
  }
}

internal fun formatSecondsAsMmSs(seconds: Int): String {
  val safe = seconds.coerceAtLeast(0)
  val mins = safe / 60
  val secs = safe % 60
  return String.format(Locale.US, "%02d:%02d", mins, secs)
}
