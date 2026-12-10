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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.FactCheck
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AppLanguage
import com.example.domain.model.Subject
import com.example.domain.model.SubjectWithStats
import com.example.domain.model.TestApprovalStatus
import com.example.domain.model.TestPaperSummary
import com.example.ui.components.SpardhaTopBar
import com.example.ui.components.subjectIconForKey

private val SubjectIconKeys = listOf(
  "language",
  "public",
  "calculate",
  "menu_book",
  "newspaper",
  "school",
)

@Composable
fun AdminPanelScreen(
  subjectsWithStats: List<SubjectWithStats>,
  allTestPapers: List<TestPaperSummary>,
  language: AppLanguage,
  onSaveSubject: (Subject) -> Unit,
  onOpenTestEditor: (Long) -> Unit,
  onBackClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var selectedTab by remember { mutableIntStateOf(0) }
  var editingSubject by remember { mutableStateOf<Subject?>(null) }
  var showSubjectDialog by remember { mutableStateOf(false) }

  val draftPapers = remember(allTestPapers) {
    allTestPapers.filter { it.testPaper.status == TestApprovalStatus.DRAFT }
  }
  val livePapers = remember(allTestPapers) {
    allTestPapers.filter { it.testPaper.status == TestApprovalStatus.APPROVED_LIVE }
  }
  val displayedPapers = if (selectedTab == 0) draftPapers else livePapers

  Scaffold(
    modifier = modifier
      .fillMaxSize()
      .testTag("admin_panel_screen"),
    topBar = {
      SpardhaTopBar(
        title = stringResource(id = R.string.admin_panel_title),
        onBackClick = onBackClick,
      )
    },
    floatingActionButton = {
      ExtendedFloatingActionButton(
        onClick = {
          editingSubject = null
          showSubjectDialog = true
        },
        icon = { Icon(imageVector = Icons.Rounded.Add, contentDescription = null) },
        text = { Text(text = stringResource(id = R.string.admin_add_subject)) },
        modifier = Modifier.testTag("admin_add_subject_fab"),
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
      Column(
        modifier = Modifier
          .fillMaxSize()
          .widthIn(max = 800.dp),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          AdminStatCard(
            value = "${subjectsWithStats.size}",
            label = stringResource(id = R.string.admin_stat_subjects),
            modifier = Modifier.weight(1f),
          )
          AdminStatCard(
            value = "${draftPapers.size}",
            label = stringResource(id = R.string.admin_stat_drafts),
            modifier = Modifier.weight(1f),
          )
          AdminStatCard(
            value = "${livePapers.size}",
            label = stringResource(id = R.string.admin_stat_live),
            modifier = Modifier.weight(1f),
          )
        }

        if (subjectsWithStats.isNotEmpty()) {
          LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(bottom = 8.dp),
          ) {
            items(subjectsWithStats, key = { "admin_sub_${it.subject.id}" }) { item ->
              FilterChip(
                selected = false,
                onClick = {
                  editingSubject = item.subject
                  showSubjectDialog = true
                },
                leadingIcon = {
                  Icon(
                    imageVector = subjectIconForKey(item.subject.iconKey),
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                  )
                },
                trailingIcon = {
                  Icon(
                    imageVector = Icons.Rounded.Edit,
                    contentDescription = stringResource(id = R.string.admin_edit_subject),
                    modifier = Modifier.size(14.dp),
                  )
                },
                label = {
                  Text(
                    text = item.subject.localizedName(language),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                },
              )
            }
          }
        }

        TabRow(selectedTabIndex = selectedTab) {
          Tab(
            selected = selectedTab == 0,
            onClick = { selectedTab = 0 },
            text = { Text(text = stringResource(id = R.string.admin_tab_draft, draftPapers.size)) },
            modifier = Modifier.testTag("admin_tab_draft"),
          )
          Tab(
            selected = selectedTab == 1,
            onClick = { selectedTab = 1 },
            text = { Text(text = stringResource(id = R.string.admin_tab_live, livePapers.size)) },
            modifier = Modifier.testTag("admin_tab_live"),
          )
        }

        LazyColumn(
          modifier = Modifier.fillMaxSize(),
          contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 88.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          if (displayedPapers.isEmpty()) {
            item {
              Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              ) {
                Text(
                  text = stringResource(
                    id = if (selectedTab == 0) R.string.admin_no_drafts else R.string.admin_no_live,
                  ),
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.padding(20.dp),
                )
              }
            }
          } else {
            items(displayedPapers, key = { it.testPaper.id }) { summary ->
              AdminTestPaperCard(
                summary = summary,
                language = language,
                onEditSubject = {
                  editingSubject = summary.subject
                  showSubjectDialog = true
                },
                onOpenEditor = { onOpenTestEditor(summary.testPaper.id) },
              )
            }
          }
        }
      }
    }
  }

  if (showSubjectDialog) {
    SubjectEditorDialog(
      initialSubject = editingSubject,
      onDismiss = { showSubjectDialog = false },
      onSave = { subject ->
        onSaveSubject(subject)
        showSubjectDialog = false
      },
    )
  }
}

@Composable
private fun AdminStatCard(
  value: String,
  label: String,
  modifier: Modifier = Modifier,
) {
  Card(
    modifier = modifier,
    shape = MaterialTheme.shapes.medium,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(10.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      Text(
        text = value,
        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
        color = MaterialTheme.colorScheme.primary,
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun AdminTestPaperCard(
  summary: TestPaperSummary,
  language: AppLanguage,
  onEditSubject: () -> Unit,
  onOpenEditor: () -> Unit,
) {
  val isLive = summary.testPaper.status == TestApprovalStatus.APPROVED_LIVE
  Card(
    modifier = Modifier
      .fillMaxWidth()
      .testTag("admin_test_card_${summary.testPaper.id}"),
    shape = MaterialTheme.shapes.medium,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = MaterialTheme.colorScheme.primaryContainer,
          modifier = Modifier.size(42.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = subjectIconForKey(summary.subject.iconKey),
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(22.dp),
            )
          }
        }
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = summary.subject.localizedName(language),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
          )
          Text(
            text = summary.testPaper.localizedTitle(language),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
        IconButton(onClick = onEditSubject) {
          Icon(
            imageVector = Icons.Rounded.Edit,
            contentDescription = stringResource(id = R.string.admin_edit_subject),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = stringResource(
            id = R.string.test_meta_format,
            summary.questionCount,
            summary.computedTotalMarks,
            summary.testPaper.durationMinutes,
          ),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Surface(
          shape = RoundedCornerShape(50),
          color = if (isLive) {
            MaterialTheme.colorScheme.primaryContainer
          } else {
            MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f)
          },
        ) {
          Text(
            text = stringResource(
              id = if (isLive) R.string.admin_status_live else R.string.admin_status_draft,
            ),
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = if (isLive) {
              MaterialTheme.colorScheme.onPrimaryContainer
            } else {
              MaterialTheme.colorScheme.error
            },
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          )
        }
      }

      Button(
        onClick = onOpenEditor,
        modifier = Modifier
          .fillMaxWidth()
          .height(48.dp)
          .testTag("admin_review_button_${summary.testPaper.id}"),
        shape = MaterialTheme.shapes.small,
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.FactCheck,
          contentDescription = null,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.size(6.dp))
        Text(text = stringResource(id = R.string.admin_review_edit_button))
      }
    }
  }
}

@Composable
private fun SubjectEditorDialog(
  initialSubject: Subject?,
  onDismiss: () -> Unit,
  onSave: (Subject) -> Unit,
) {
  var nameMr by remember(initialSubject) { mutableStateOf(initialSubject?.nameMr.orEmpty()) }
  var nameHi by remember(initialSubject) { mutableStateOf(initialSubject?.nameHi.orEmpty()) }
  var nameEn by remember(initialSubject) { mutableStateOf(initialSubject?.nameEn.orEmpty()) }
  var descMr by remember(initialSubject) { mutableStateOf(initialSubject?.descriptionMr.orEmpty()) }
  var notesMr by remember(initialSubject) { mutableStateOf(initialSubject?.studyNotesMr.orEmpty()) }
  var iconKey by remember(initialSubject) { mutableStateOf(initialSubject?.iconKey ?: "school") }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Text(
        text = stringResource(
          id = if (initialSubject == null) R.string.admin_add_subject else R.string.admin_edit_subject,
        ),
      )
    },
    text = {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedTextField(
          value = nameMr,
          onValueChange = { nameMr = it },
          label = { Text(stringResource(id = R.string.admin_subject_name_mr)) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = nameHi,
          onValueChange = { nameHi = it },
          label = { Text(stringResource(id = R.string.admin_subject_name_hi)) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = nameEn,
          onValueChange = { nameEn = it },
          label = { Text(stringResource(id = R.string.admin_subject_name_en)) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = descMr,
          onValueChange = { descMr = it },
          label = { Text(stringResource(id = R.string.admin_subject_desc)) },
          maxLines = 2,
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = notesMr,
          onValueChange = { notesMr = it },
          label = { Text(stringResource(id = R.string.admin_subject_notes)) },
          minLines = 3,
          maxLines = 5,
          modifier = Modifier.fillMaxWidth(),
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          items(SubjectIconKeys) { key ->
            FilterChip(
              selected = iconKey == key,
              onClick = { iconKey = key },
              label = {
                Icon(
                  imageVector = subjectIconForKey(key),
                  contentDescription = key,
                  modifier = Modifier.size(18.dp),
                )
              },
            )
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          onSave(
            Subject(
              id = initialSubject?.id ?: 0L,
              nameMr = nameMr.trim(),
              nameHi = nameHi.trim().ifBlank { nameMr.trim() },
              nameEn = nameEn.trim().ifBlank { nameMr.trim() },
              descriptionMr = descMr.trim(),
              descriptionHi = initialSubject?.descriptionHi?.ifBlank { descMr.trim() } ?: descMr.trim(),
              descriptionEn = initialSubject?.descriptionEn?.ifBlank { descMr.trim() } ?: descMr.trim(),
              studyNotesMr = notesMr.trim(),
              studyNotesHi = initialSubject?.studyNotesHi?.ifBlank { notesMr.trim() } ?: notesMr.trim(),
              studyNotesEn = initialSubject?.studyNotesEn?.ifBlank { notesMr.trim() } ?: notesMr.trim(),
              iconKey = iconKey,
            ),
          )
        },
        enabled = nameMr.isNotBlank(),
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
