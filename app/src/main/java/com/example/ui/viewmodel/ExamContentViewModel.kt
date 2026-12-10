package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.repository.SpardhaRepository
import com.example.domain.model.AttemptReviewDetail
import com.example.domain.model.AttemptSummary
import com.example.domain.model.Question
import com.example.domain.model.Subject
import com.example.domain.model.SubjectWithStats
import com.example.domain.model.TestPaperSummary
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ExamContentViewModel(
  private val repository: SpardhaRepository,
) : ViewModel() {

  val subjectsWithStats: StateFlow<List<SubjectWithStats>> =
    repository.observeSubjectsWithStats().stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5_000),
      initialValue = emptyList(),
    )

  val liveTestPapers: StateFlow<List<TestPaperSummary>> =
    repository.observeLiveTestPapers().stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5_000),
      initialValue = emptyList(),
    )

  val allAdminTestPapers: StateFlow<List<TestPaperSummary>> =
    repository.observeAllTestPapersForAdmin().stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5_000),
      initialValue = emptyList(),
    )

  val attempts: StateFlow<List<AttemptSummary>> =
    repository.observeAllAttempts().stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5_000),
      initialValue = emptyList(),
    )

  fun observeSubject(subjectId: Long): Flow<Subject?> =
    repository.observeSubjectById(subjectId)

  fun observeLiveTestsForSubject(subjectId: Long): Flow<List<TestPaperSummary>> =
    repository.observeLiveTestsForSubject(subjectId)

  fun observeTestWithQuestions(testPaperId: Long): Flow<Pair<TestPaperSummary, List<Question>>?> =
    repository.observeTestPaperWithQuestions(testPaperId)

  fun observeAttemptDetail(attemptId: Long): Flow<AttemptReviewDetail?> =
    repository.observeAttemptDetail(attemptId)

  fun submitTestAttempt(
    testPaperId: Long,
    selectedAnswers: Map<Long, Int>,
    timeTakenSeconds: Int,
    onSaved: (Long) -> Unit,
  ) {
    viewModelScope.launch {
      val attemptId = repository.submitTestAttempt(
        testPaperId = testPaperId,
        selectedAnswers = selectedAnswers,
        timeTakenSeconds = timeTakenSeconds,
      )
      onSaved(attemptId)
    }
  }

  fun saveSubject(subject: Subject, onSaved: () -> Unit = {}) {
    viewModelScope.launch {
      repository.saveSubject(subject)
      onSaved()
    }
  }

  fun saveQuestion(question: Question, onSaved: () -> Unit = {}) {
    viewModelScope.launch {
      repository.saveQuestion(question)
      onSaved()
    }
  }

  fun deleteQuestion(testPaperId: Long, questionId: Long) {
    viewModelScope.launch {
      repository.deleteQuestion(testPaperId = testPaperId, questionId = questionId)
    }
  }

  fun approveAndPublishTest(testPaperId: Long, onResult: (Boolean) -> Unit = {}) {
    viewModelScope.launch {
      val approved = repository.approveAndPublishTest(testPaperId)
      onResult(approved)
    }
  }

  fun unpublishToDraft(testPaperId: Long) {
    viewModelScope.launch {
      repository.unpublishToDraft(testPaperId)
    }
  }

  class Factory(
    private val repository: SpardhaRepository,
  ) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      if (modelClass.isAssignableFrom(ExamContentViewModel::class.java)) {
        return ExamContentViewModel(repository) as T
      }
      throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
  }
}
