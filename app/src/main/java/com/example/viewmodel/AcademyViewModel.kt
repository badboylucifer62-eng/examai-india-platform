package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AcademyRepository
import com.example.data.CurriculumCatalog
import com.example.model.ActiveMockSession
import com.example.model.BookmarkedQuestion
import com.example.model.CurrentAffairsItem
import com.example.model.ExamCatalogItem
import com.example.model.LessonProgress
import com.example.model.MockTestItem
import com.example.model.MockTestResultSummary
import com.example.model.NotificationItem
import com.example.model.QuestionItem
import com.example.model.StudyMaterialItem
import com.example.model.StudyTask
import com.example.model.TestAttempt
import com.example.model.UiState
import com.example.model.UserProfile
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AcademyViewModel(
    private val repository: AcademyRepository,
    private val currentUserId: String,
    private val firebaseUser: FirebaseUser?
) : ViewModel() {

    private val _actionFeedback = MutableStateFlow<String?>(null)
    val actionFeedback: StateFlow<String?> = _actionFeedback.asStateFlow()

    private val _activeMock = MutableStateFlow<ActiveMockSession?>(null)
    val activeMock: StateFlow<ActiveMockSession?> = _activeMock.asStateFlow()

    private val _lastMockResult = MutableStateFlow<MockTestResultSummary?>(null)
    val lastMockResult: StateFlow<MockTestResultSummary?> = _lastMockResult.asStateFlow()

    private var timerJob: Job? = null

    init {
        if (firebaseUser != null) {
            viewModelScope.launch {
                repository.ensureUserProfile(firebaseUser).onFailure { err ->
                    Log.w(TAG, "Profile ensure warning: ${err.message}")
                }
            }
        }
    }

    val userProfile: StateFlow<UiState<UserProfile?>> =
        repository.observeUserProfile(currentUserId)
            .toUiState("Failed to load profile")

    val testAttempts: StateFlow<List<TestAttempt>> =
        repository.observeTestAttempts(currentUserId)
            .catch { unwrapError(it, "testAttempts"); emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val bookmarks: StateFlow<List<BookmarkedQuestion>> =
        repository.observeBookmarks(currentUserId)
            .catch { unwrapError(it, "bookmarks"); emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val studyTasks: StateFlow<List<StudyTask>> =
        repository.observeStudyTasks(currentUserId)
            .catch { unwrapError(it, "studyTasks"); emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val lessonProgress: StateFlow<List<LessonProgress>> =
        repository.observeLessonProgress(currentUserId)
            .catch { unwrapError(it, "lessonProgress"); emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val exams: StateFlow<List<ExamCatalogItem>> =
        repository.observePublishedExams(currentUserId)
            .map { remote -> (remote + CurriculumCatalog.exams).distinctBy { it.id } }
            .catch { unwrapError(it, "exams"); emit(CurriculumCatalog.exams) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), CurriculumCatalog.exams)

    val studyMaterials: StateFlow<List<StudyMaterialItem>> =
        repository.observePublishedMaterials(currentUserId)
            .map { remote -> (remote + CurriculumCatalog.studyMaterials).distinctBy { it.id } }
            .catch { unwrapError(it, "studyMaterials"); emit(CurriculumCatalog.studyMaterials) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), CurriculumCatalog.studyMaterials)

    val mockTests: StateFlow<List<MockTestItem>> =
        repository.observePublishedMockTests(currentUserId)
            .map { remote -> (remote + CurriculumCatalog.mockTests).distinctBy { it.id } }
            .catch { unwrapError(it, "mockTests"); emit(CurriculumCatalog.mockTests) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), CurriculumCatalog.mockTests)

    val questions: StateFlow<List<QuestionItem>> =
        repository.observePublishedQuestions(currentUserId)
            .map { remote -> (remote + CurriculumCatalog.questions).distinctBy { it.id } }
            .catch { unwrapError(it, "questions"); emit(CurriculumCatalog.questions) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), CurriculumCatalog.questions)

    val currentAffairs: StateFlow<List<CurrentAffairsItem>> =
        repository.observePublishedCurrentAffairs(currentUserId)
            .map { remote -> (remote + CurriculumCatalog.currentAffairs).distinctBy { it.id } }
            .catch { unwrapError(it, "currentAffairs"); emit(CurriculumCatalog.currentAffairs) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), CurriculumCatalog.currentAffairs)

    val notifications: StateFlow<List<NotificationItem>> =
        repository.observePublishedNotifications(currentUserId)
            .map { remote -> (remote + CurriculumCatalog.notifications).distinctBy { it.id } }
            .catch { unwrapError(it, "notifications"); emit(CurriculumCatalog.notifications) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), CurriculumCatalog.notifications)

    val isAdmin: StateFlow<Boolean> = userProfile.map { state ->
        val roleAdmin = (state as? UiState.Success)?.data?.role == "admin"
        roleAdmin || repository.isBootstrapAdmin(firebaseUser)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), repository.isBootstrapAdmin(firebaseUser))

    val adminUsers: StateFlow<List<UserProfile>> =
        isAdmin.let { adminFlow ->
            combine(
                adminFlow,
                repository.observeAllUsers(currentUserId).catch { emit(emptyList()) }
            ) { allowed, list ->
                if (allowed) list else emptyList()
            }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())
        }

    fun clearFeedback() {
        _actionFeedback.value = null
    }

    // --- STUDENT PROFILE & LESSONS ---

    fun updatePreferences(targetExam: String, dailyHours: Int) {
        viewModelScope.launch {
            repository.updateProfilePreferences(targetExam, dailyHours)
                .onSuccess { _actionFeedback.value = "Study target updated for $targetExam ($dailyHours hrs/day)" }
                .onFailure { _actionFeedback.value = it.localizedMessage ?: "Failed to update preferences" }
        }
    }

    fun toggleLessonComplete(material: StudyMaterialItem, completed: Boolean) {
        viewModelScope.launch {
            val currentCompleted = lessonProgress.value.filter { it.completed }.map { it.id }.toMutableSet()
            if (completed) currentCompleted.add(material.id) else currentCompleted.remove(material.id)
            repository.toggleLessonComplete(
                lessonId = material.id,
                subject = material.subject,
                chapterTitle = material.chapterTitle,
                completed = completed,
                newCompletedCount = currentCompleted.size.toLong()
            ).onFailure {
                _actionFeedback.value = it.localizedMessage ?: "Could not save lesson progress"
            }
        }
    }

    fun toggleBookmark(question: QuestionItem) {
        viewModelScope.launch {
            val isSaved = bookmarks.value.any { it.questionId == question.id }
            repository.toggleBookmark(question, isSaved)
                .onSuccess {
                    _actionFeedback.value = if (isSaved) "Removed from bookmarks" else "Saved to bookmarks"
                }
                .onFailure {
                    _actionFeedback.value = it.localizedMessage ?: "Failed to update bookmark"
                }
        }
    }

    // --- STUDY PLANNER ---

    fun addStudyTask(
        title: String,
        subject: String,
        examName: String,
        dayOfWeek: String,
        durationMinutes: Int,
        priority: String
    ) {
        if (title.isBlank()) {
            _actionFeedback.value = "Please enter a task title"
            return
        }
        viewModelScope.launch {
            repository.addStudyTask(title, subject, examName, dayOfWeek, durationMinutes, priority)
                .onSuccess { _actionFeedback.value = "Added '$title' to $dayOfWeek schedule" }
                .onFailure { _actionFeedback.value = it.localizedMessage ?: "Failed to add study task" }
        }
    }

    fun toggleStudyTask(task: StudyTask) {
        viewModelScope.launch {
            repository.toggleStudyTaskCompleted(task.id, !task.completed)
                .onFailure { _actionFeedback.value = it.localizedMessage ?: "Could not update task" }
        }
    }

    fun deleteStudyTask(taskId: String) {
        viewModelScope.launch {
            repository.deleteStudyTask(taskId)
                .onSuccess { _actionFeedback.value = "Study task removed" }
                .onFailure { _actionFeedback.value = it.localizedMessage ?: "Could not delete task" }
        }
    }

    // --- MOCK TEST ENGINE ---

    fun startMockTest(test: MockTestItem) {
        val testQuestions = questions.value.filter { it.testId == test.id }
            .ifEmpty { questions.value.filter { it.examName.contains(test.category, ignoreCase = true) }.take(6) }
            .ifEmpty { questions.value.take(6) }

        if (testQuestions.isEmpty()) {
            _actionFeedback.value = "No questions available for this test yet."
            return
        }

        _lastMockResult.value = null
        timerJob?.cancel()
        val totalSeconds = test.durationMinutes * 60L
        _activeMock.value = ActiveMockSession(
            test = test,
            questions = testQuestions,
            selectedAnswers = emptyMap(),
            markedForReview = emptySet(),
            currentIndex = 0,
            remainingSeconds = totalSeconds,
            submitted = false
        )

        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val current = _activeMock.value ?: break
                if (current.submitted) break
                val next = current.remainingSeconds - 1L
                if (next <= 0L) {
                    _activeMock.value = current.copy(remainingSeconds = 0L)
                    submitActiveMockTest()
                    break
                } else {
                    _activeMock.value = current.copy(remainingSeconds = next)
                }
            }
        }
    }

    fun selectAnswer(questionIndex: Int, optionIndex: Int) {
        val current = _activeMock.value ?: return
        if (current.submitted) return
        val updated = current.selectedAnswers.toMutableMap().apply { put(questionIndex, optionIndex) }
        _activeMock.value = current.copy(selectedAnswers = updated)
    }

    fun clearAnswer(questionIndex: Int) {
        val current = _activeMock.value ?: return
        if (current.submitted) return
        val updated = current.selectedAnswers.toMutableMap().apply { remove(questionIndex) }
        _activeMock.value = current.copy(selectedAnswers = updated)
    }

    fun toggleMarkForReview(questionIndex: Int) {
        val current = _activeMock.value ?: return
        val updated = current.markedForReview.toMutableSet()
        if (!updated.add(questionIndex)) updated.remove(questionIndex)
        _activeMock.value = current.copy(markedForReview = updated)
    }

    fun navigateToQuestion(index: Int) {
        val current = _activeMock.value ?: return
        if (index in current.questions.indices) {
            _activeMock.value = current.copy(currentIndex = index)
        }
    }

    fun submitActiveMockTest() {
        val session = _activeMock.value ?: return
        if (session.submitted) return
        timerJob?.cancel()

        var correct = 0
        var wrong = 0
        var unanswered = 0
        val wrongPerSubject = mutableMapOf<String, Int>()

        session.questions.forEachIndexed { idx, q ->
            val chosen = session.selectedAnswers[idx]
            if (chosen == null) {
                unanswered++
            } else if (chosen.toLong() == q.correctIndex) {
                correct++
            } else {
                wrong++
                wrongPerSubject[q.subject] = (wrongPerSubject[q.subject] ?: 0) + 1
            }
        }

        val score = (correct * session.test.positiveMarks) - (wrong * session.test.negativeMarks)
        val maxScore = session.questions.size * session.test.positiveMarks
        val attempted = correct + wrong
        val accuracy = if (attempted > 0) (correct * 100.0 / attempted) else 0.0
        val totalSec = session.test.durationMinutes * 60L
        val timeTaken = (totalSec - session.remainingSeconds).coerceAtLeast(1L)
        val weakSubject = wrongPerSubject.maxByOrNull { it.value }?.key
            ?: session.questions.firstOrNull()?.subject
            ?: "General Studies"

        val resultSummary = MockTestResultSummary(
            test = session.test,
            questions = session.questions,
            selectedAnswers = session.selectedAnswers,
            score = score,
            maxScore = maxScore,
            correctCount = correct,
            wrongCount = wrong,
            unansweredCount = unanswered,
            accuracyPercent = accuracy,
            timeTakenSeconds = timeTaken,
            weakSubject = weakSubject
        )

        _activeMock.value = session.copy(submitted = true)
        _lastMockResult.value = resultSummary

        val profile = (userProfile.value as? UiState.Success)?.data
        viewModelScope.launch {
            repository.saveTestAttempt(
                testId = session.test.id,
                testTitle = session.test.title,
                examCategory = session.test.category,
                score = score,
                maxScore = maxScore,
                correctCount = correct,
                wrongCount = wrong,
                unansweredCount = unanswered,
                accuracyPercent = accuracy,
                timeTakenSeconds = timeTaken,
                weakSubject = weakSubject,
                previousTestsCount = profile?.totalTestsTaken ?: testAttempts.value.size.toLong(),
                previousAvgAccuracy = profile?.averageAccuracy ?: 0.0
            ).onFailure {
                _actionFeedback.value = it.localizedMessage ?: "Score calculated locally, cloud sync failed"
            }
        }
    }

    fun exitMockResult() {
        timerJob?.cancel()
        _activeMock.value = null
        _lastMockResult.value = null
    }

    // --- ADMIN CRUD ---

    fun adminAddExam(
        title: String,
        category: String,
        conductingBody: String,
        stages: String,
        positiveMarks: Double,
        negativeMarks: Double,
        officialUrl: String
    ) {
        viewModelScope.launch {
            repository.adminAddExam(title, category, conductingBody, stages, positiveMarks, negativeMarks, officialUrl)
                .onSuccess { _actionFeedback.value = "Exam '$title' published" }
                .onFailure { _actionFeedback.value = it.localizedMessage ?: "Admin access required" }
        }
    }

    fun adminAddStudyMaterial(
        subject: String,
        chapterTitle: String,
        summary: String,
        keyNotes: String,
        exampleProblem: String,
        practiceQuestion: String,
        options: List<String>,
        correctIndex: Int,
        explanation: String
    ) {
        viewModelScope.launch {
            repository.adminAddStudyMaterial(
                subject, chapterTitle, summary, keyNotes, exampleProblem,
                practiceQuestion, options, correctIndex, explanation
            ).onSuccess { _actionFeedback.value = "Study chapter '$chapterTitle' published" }
                .onFailure { _actionFeedback.value = it.localizedMessage ?: "Failed to publish material" }
        }
    }

    fun adminAddMockTest(
        title: String,
        examName: String,
        category: String,
        durationMinutes: Int,
        positiveMarks: Double,
        negativeMarks: Double,
        description: String
    ) {
        viewModelScope.launch {
            repository.adminAddMockTest(title, examName, category, durationMinutes, positiveMarks, negativeMarks, description)
                .onSuccess { _actionFeedback.value = "Mock test '$title' created" }
                .onFailure { _actionFeedback.value = it.localizedMessage ?: "Failed to create mock test" }
        }
    }

    fun adminAddQuestion(
        testId: String,
        subject: String,
        examName: String,
        questionText: String,
        options: List<String>,
        correctIndex: Int,
        explanation: String,
        year: Int,
        pyq: Boolean
    ) {
        viewModelScope.launch {
            repository.adminAddQuestion(testId, subject, examName, questionText, options, correctIndex, explanation, year, pyq)
                .onSuccess { _actionFeedback.value = "Question added to bank" }
                .onFailure { _actionFeedback.value = it.localizedMessage ?: "Failed to add question" }
        }
    }

    fun adminPublishCurrentAffair(
        title: String,
        category: String,
        summary: String,
        keyPoints: String,
        publishedDate: String,
        sourceName: String,
        sourceUrl: String,
        quizQuestion: String,
        quizOptions: List<String>,
        quizCorrectIndex: Int,
        quizExplanation: String
    ) {
        viewModelScope.launch {
            repository.adminPublishCurrentAffair(
                title, category, summary, keyPoints, publishedDate, sourceName,
                sourceUrl, quizQuestion, quizOptions, quizCorrectIndex, quizExplanation
            ).onSuccess { _actionFeedback.value = "Current Affairs digest published" }
                .onFailure { _actionFeedback.value = it.localizedMessage ?: "Failed to publish Current Affairs" }
        }
    }

    fun adminPublishNotification(
        title: String,
        organization: String,
        examName: String,
        category: String,
        statusText: String,
        applicationStart: String,
        applicationEnd: String,
        examDateText: String,
        officialUrl: String
    ) {
        viewModelScope.launch {
            repository.adminPublishNotification(
                title, organization, examName, category, statusText,
                applicationStart, applicationEnd, examDateText, officialUrl
            ).onSuccess { _actionFeedback.value = "Official notification published" }
                .onFailure { _actionFeedback.value = it.localizedMessage ?: "Failed to publish notification" }
        }
    }

    private fun <T> Flow<T>.toUiState(errorFallback: String): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val root = firestoreError ?: error
                Log.w(TAG, errorFallback, root)
                emit(UiState.Error(root.message ?: errorFallback))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    private fun unwrapError(error: Throwable, label: String) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        Log.w(TAG, "Stream error on $label", firestoreError ?: error)
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }

    private companion object {
        const val TAG = "AcademyVM"
    }
}
