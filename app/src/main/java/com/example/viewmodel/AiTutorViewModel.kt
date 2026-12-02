package com.example.viewmodel

import android.os.SystemClock
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AcademyRepository
import com.example.data.AiTutorRepository
import com.example.model.AiGeneratedMcq
import com.example.model.TutorChatMessage
import com.example.model.TutorChatSession
import com.example.model.TutorDifficulty
import com.example.model.TutorLanguage
import com.example.model.TutorMasteryLevel
import com.example.model.TutorSpeedMode
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

sealed interface TutorUiState {
    data object Idle : TutorUiState
    data object Loading : TutorUiState
    data class Streaming(val partialText: String, val thoughtSummary: String = "") : TutorUiState
    data class Error(val message: String, val canRetry: Boolean = false) : TutorUiState
}

@OptIn(ExperimentalCoroutinesApi::class)
class AiTutorViewModel(
    private val academyRepository: AcademyRepository,
    private val userId: String,
    private val repository: AiTutorRepository = AiTutorRepository()
) : ViewModel() {

    private val _language = MutableStateFlow(TutorLanguage.ENGLISH)
    val language: StateFlow<TutorLanguage> = _language.asStateFlow()

    private val _speedMode = MutableStateFlow(TutorSpeedMode.FAST)
    val speedMode: StateFlow<TutorSpeedMode> = _speedMode.asStateFlow()

    private val _masteryLevel = MutableStateFlow(TutorMasteryLevel.AUTO)
    val masteryLevel: StateFlow<TutorMasteryLevel> = _masteryLevel.asStateFlow()

    private val _quizDifficulty = MutableStateFlow(TutorDifficulty.MEDIUM)
    val quizDifficulty: StateFlow<TutorDifficulty> = _quizDifficulty.asStateFlow()

    private val welcomeMessage = TutorChatMessage(
        id = "welcome",
        isUser = false,
        text = "Government Exam Academy AI Tutor ready (English • తెలుగు • हिन्दी). Ask any concept, aptitude/reasoning problem, UPSC GS/CSAT doubt, or tap Full Lesson / Practice MCQs — your chats auto-save and pinned threads stay on top."
    )

    private val _activeChatId = MutableStateFlow<String?>(null)
    val activeChatId: StateFlow<String?> = _activeChatId.asStateFlow()

    private val _optimisticMessages = MutableStateFlow<List<TutorChatMessage>>(emptyList())
    private val _tutorState = MutableStateFlow<TutorUiState>(TutorUiState.Idle)
    val tutorState: StateFlow<TutorUiState> = _tutorState.asStateFlow()

    val savedChats: StateFlow<List<TutorChatSession>> = academyRepository
        .observeTutorChats(userId)
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val activeChat: StateFlow<TutorChatSession?> = combine(savedChats, _activeChatId) { chats, id ->
        if (id == null) null else chats.firstOrNull { it.id == id }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val persistedMessages: StateFlow<List<TutorChatMessage>> = _activeChatId
        .flatMapLatest { chatId ->
            if (chatId.isNullOrBlank()) {
                flowOf(emptyList())
            } else {
                academyRepository.observeTutorMessages(userId, chatId)
                    .map { list -> list.map { it.toUiMessage() } }
                    .catch { emit(emptyList()) }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val messages: StateFlow<List<TutorChatMessage>> = combine(
        persistedMessages,
        _optimisticMessages
    ) { persisted, optimistic ->
        val persistedIds = persisted.mapTo(HashSet()) { it.id }
        val pending = optimistic.filter { it.id !in persistedIds }
        listOf(welcomeMessage) + persisted + pending
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), listOf(welcomeMessage))

    private var generationJob: Job? = null
    private var pendingChatIdDeferred: Deferred<String?>? = null
    private var lastFailedPrompt: String? = null
    private var activeTargetExam: String = "UPSC Civil Services"
    private var activeWeakSubjects: List<String> = emptyList()
    private var activeStrongSubjects: List<String> = emptyList()
    private var activeAverageAccuracy: Double = 0.0
    private var activeCompletedLessonsCount: Long = 0L
    private var activeTotalTestsTaken: Long = 0L
    private var hasAutoSelectedInitialChat = false
    private var userExplicitlyStartedNewChat = false

    init {
        viewModelScope.launch {
            repository.warmUp()
        }
        viewModelScope.launch {
            savedChats.collect { chats ->
                if (!hasAutoSelectedInitialChat && chats.isNotEmpty() && !userExplicitlyStartedNewChat) {
                    hasAutoSelectedInitialChat = true
                    if (_activeChatId.value == null && generationJob == null) {
                        _activeChatId.value = chats.first().id
                    }
                }
            }
        }
    }

    fun setLanguage(lang: TutorLanguage) {
        _language.value = lang
    }

    fun setSpeedMode(mode: TutorSpeedMode) {
        _speedMode.value = mode
    }

    fun setMasteryLevel(level: TutorMasteryLevel) {
        _masteryLevel.value = level
    }

    fun setQuizDifficulty(difficulty: TutorDifficulty) {
        _quizDifficulty.value = difficulty
    }

    fun clearError() {
        if (_tutorState.value is TutorUiState.Error) {
            _tutorState.value = TutorUiState.Idle
        }
    }

    fun startNewChat() {
        generationJob?.cancel()
        generationJob = null
        lastFailedPrompt = null
        userExplicitlyStartedNewChat = true
        _optimisticMessages.value = emptyList()
        _activeChatId.value = null
        _tutorState.value = TutorUiState.Idle
    }

    fun clearChat() {
        startNewChat()
    }

    fun selectChat(chatId: String) {
        if (chatId.isBlank() || chatId == _activeChatId.value) return
        generationJob?.cancel()
        generationJob = null
        lastFailedPrompt = null
        userExplicitlyStartedNewChat = false
        _optimisticMessages.value = emptyList()
        _activeChatId.value = chatId
        _tutorState.value = TutorUiState.Idle
    }

    fun togglePinChat(chatId: String) {
        val chat = savedChats.value.firstOrNull { it.id == chatId } ?: return
        viewModelScope.launch {
            academyRepository.toggleTutorChatPin(chatId, !chat.pinned)
        }
    }

    fun togglePinCurrentChat() {
        val currentId = _activeChatId.value
        if (currentId != null) {
            togglePinChat(currentId)
            return
        }
        viewModelScope.launch {
            val created = academyRepository.createTutorChat(
                title = "Pinned Study Chat",
                language = _language.value,
                targetExam = activeTargetExam,
                pinned = true
            )
            created.onSuccess { newId ->
                userExplicitlyStartedNewChat = false
                _activeChatId.value = newId
            }
        }
    }

    fun deleteChat(chatId: String) {
        if (chatId.isBlank()) return
        if (chatId == _activeChatId.value) {
            generationJob?.cancel()
            generationJob = null
            _optimisticMessages.value = emptyList()
            val remaining = savedChats.value.filterNot { it.id == chatId }
            _activeChatId.value = remaining.firstOrNull()?.id
            if (_activeChatId.value == null) {
                userExplicitlyStartedNewChat = true
            }
            _tutorState.value = TutorUiState.Idle
        }
        viewModelScope.launch {
            academyRepository.deleteTutorChat(chatId)
        }
    }

    fun stopGeneration() {
        val currentState = _tutorState.value
        generationJob?.cancel()
        generationJob = null
        if (currentState is TutorUiState.Streaming && currentState.partialText.isNotBlank()) {
            val stoppedMsg = TutorChatMessage(
                id = UUID.randomUUID().toString(),
                isUser = false,
                text = "${currentState.partialText}\n\n_(Stopped)_",
                language = _language.value,
                thoughtSummary = currentState.thoughtSummary.takeIf { it.isNotBlank() }
            )
            _optimisticMessages.value = _optimisticMessages.value + stoppedMsg
            val deferredChat = pendingChatIdDeferred
            val currentChatId = _activeChatId.value
            viewModelScope.launch(Dispatchers.IO) {
                val targetId = currentChatId ?: runCatching { deferredChat?.await() }.getOrNull()
                if (!targetId.isNullOrBlank()) {
                    persistMessageToChat(
                        chatId = targetId,
                        message = stoppedMsg
                    )
                }
            }
        }
        _tutorState.value = TutorUiState.Idle
    }

    fun retryLastPrompt(
        targetExam: String = activeTargetExam,
        weakSubjects: List<String> = activeWeakSubjects,
        strongSubjects: List<String> = activeStrongSubjects,
        averageAccuracy: Double = activeAverageAccuracy,
        completedLessonsCount: Long = activeCompletedLessonsCount,
        totalTestsTaken: Long = activeTotalTestsTaken
    ) {
        val prompt = lastFailedPrompt ?: return
        lastFailedPrompt = null
        sendPrompt(
            prompt = prompt,
            targetExam = targetExam,
            weakSubjects = weakSubjects,
            strongSubjects = strongSubjects,
            averageAccuracy = averageAccuracy,
            completedLessonsCount = completedLessonsCount,
            totalTestsTaken = totalTestsTaken,
            appendUserMessage = false
        )
    }

    fun sendPrompt(
        prompt: String,
        targetExam: String = activeTargetExam,
        weakSubjects: List<String> = activeWeakSubjects,
        strongSubjects: List<String> = activeStrongSubjects,
        averageAccuracy: Double = activeAverageAccuracy,
        completedLessonsCount: Long = activeCompletedLessonsCount,
        totalTestsTaken: Long = activeTotalTestsTaken,
        appendUserMessage: Boolean = true
    ) {
        val trimmed = prompt.trim()
        if (trimmed.isBlank()) return

        activeTargetExam = targetExam
        activeWeakSubjects = weakSubjects
        activeStrongSubjects = strongSubjects
        activeAverageAccuracy = averageAccuracy
        activeCompletedLessonsCount = completedLessonsCount
        activeTotalTestsTaken = totalTestsTaken
        userExplicitlyStartedNewChat = false

        val activeLang = _language.value
        val activeSpeed = _speedMode.value
        val activeMastery = _masteryLevel.value
        val historySnapshot = messages.value

        val userMessage = if (appendUserMessage) {
            TutorChatMessage(
                id = UUID.randomUUID().toString(),
                isUser = true,
                text = trimmed,
                language = activeLang
            ).also { msg ->
                _optimisticMessages.value = _optimisticMessages.value + msg
            }
        } else {
            null
        }

        generationJob?.cancel()
        lastFailedPrompt = null

        generationJob = viewModelScope.launch {
            _tutorState.value = TutorUiState.Loading
            val startMs = SystemClock.elapsedRealtime()
            var finalText = ""
            var finalThought = ""
            var lastUiEmitMs = 0L

            // Run Firestore chat creation & user message save IN PARALLEL so Gemini streaming begins at t=0ms
            val chatIdDeferred = async(Dispatchers.IO) {
                val ensuredChatId = ensureChatForPrompt(trimmed, activeLang, targetExam)
                if (userMessage != null && ensuredChatId != null) {
                    persistMessageToChat(
                        chatId = ensuredChatId,
                        message = userMessage,
                        titleCandidate = buildChatTitle(trimmed)
                    )
                }
                ensuredChatId
            }
            pendingChatIdDeferred = chatIdDeferred

            try {
                repository.streamTutorResponse(
                    prompt = trimmed,
                    language = activeLang,
                    speedMode = activeSpeed,
                    masteryLevel = activeMastery,
                    targetExam = targetExam,
                    weakSubjects = weakSubjects,
                    strongSubjects = strongSubjects,
                    averageAccuracy = averageAccuracy,
                    completedLessonsCount = completedLessonsCount,
                    totalTestsTaken = totalTestsTaken,
                    historyMessages = historySnapshot
                ).collect { update ->
                    finalText = update.answerText
                    finalThought = update.thoughtText
                    val now = SystemClock.elapsedRealtime()
                    if (now - lastUiEmitMs >= 35L || _tutorState.value !is TutorUiState.Streaming) {
                        lastUiEmitMs = now
                        _tutorState.value = TutorUiState.Streaming(
                            partialText = update.answerText,
                            thoughtSummary = update.thoughtText
                        )
                    }
                }

                if (finalText.isNotBlank()) {
                    val elapsedMs = (SystemClock.elapsedRealtime() - startMs).coerceAtLeast(1L)
                    val assistantMsg = TutorChatMessage(
                        id = UUID.randomUUID().toString(),
                        isUser = false,
                        text = finalText.trim(),
                        language = activeLang,
                        responseTimeMs = elapsedMs,
                        thoughtSummary = finalThought.trim().takeIf { it.isNotBlank() }
                    )
                    _optimisticMessages.value = _optimisticMessages.value + assistantMsg
                    _tutorState.value = TutorUiState.Idle

                    // Persist AI reply without blocking UI completion
                    viewModelScope.launch(Dispatchers.IO) {
                        val targetChatId = chatIdDeferred.await() ?: _activeChatId.value
                        if (!targetChatId.isNullOrBlank()) {
                            persistMessageToChat(
                                chatId = targetChatId,
                                message = assistantMsg
                            )
                        }
                    }
                } else {
                    lastFailedPrompt = trimmed
                    _tutorState.value = TutorUiState.Error(
                        message = "AI Tutor returned an empty response. Please try again.",
                        canRetry = true
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI Tutor request timed out", e)
                lastFailedPrompt = trimmed
                _tutorState.value = TutorUiState.Error(
                    message = "Request timed out. Please tap Retry to reconnect.",
                    canRetry = true
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI Tutor streaming failed", e)
                lastFailedPrompt = trimmed
                _tutorState.value = TutorUiState.Error(
                    message = e.localizedMessage ?: "Unable to reach AI Tutor.",
                    canRetry = true
                )
            }
        }
    }

    fun generatePracticeQuiz(topic: String, examName: String) {
        activeTargetExam = examName
        userExplicitlyStartedNewChat = false
        val activeLang = _language.value
        val activeSpeed = _speedMode.value
        val activeDifficulty = _quizDifficulty.value
        val promptLabel = when (activeLang) {
            TutorLanguage.TELUGU -> "$examName కోసం '$topic' పై ${activeDifficulty.label} స్థాయి 3 ప్రాక్టీస్ MCQ ప్రశ్నలను రూపొందించండి."
            TutorLanguage.HINDI -> "$examName के लिए '$topic' पर ${activeDifficulty.label} स्तर के 3 अभ्यास MCQ प्रश्न बनाएं।"
            TutorLanguage.ENGLISH -> "Generate 3 ${activeDifficulty.label}-level practice MCQs on '$topic' for $examName."
        }

        val userMsg = TutorChatMessage(
            id = UUID.randomUUID().toString(),
            isUser = true,
            text = promptLabel,
            language = activeLang
        )
        _optimisticMessages.value = _optimisticMessages.value + userMsg

        generationJob?.cancel()
        generationJob = viewModelScope.launch {
            _tutorState.value = TutorUiState.Loading
            val startMs = SystemClock.elapsedRealtime()

            // Run Firestore persistence in parallel with Gemini quiz generation
            val chatIdDeferred = async(Dispatchers.IO) {
                val ensuredChatId = ensureChatForPrompt("MCQs: $topic", activeLang, examName)
                if (ensuredChatId != null) {
                    persistMessageToChat(
                        chatId = ensuredChatId,
                        message = userMsg,
                        titleCandidate = "MCQs (${activeDifficulty.label}): ${topic.take(45)}"
                    )
                }
                ensuredChatId
            }
            pendingChatIdDeferred = chatIdDeferred

            try {
                val mcqs: List<AiGeneratedMcq> = repository.generatePracticeMcqs(
                    topic = topic,
                    examName = examName,
                    language = activeLang,
                    speedMode = activeSpeed,
                    difficulty = activeDifficulty,
                    count = 3
                )
                if (mcqs.isNotEmpty()) {
                    val elapsedMs = (SystemClock.elapsedRealtime() - startMs).coerceAtLeast(1L)
                    val introText = when (activeLang) {
                        TutorLanguage.TELUGU -> "$topic పై మీ కోసం ${mcqs.size} ${activeDifficulty.label} స్థాయి ఇంటరాక్టివ్ ప్రాక్టీస్ ప్రశ్నలు:"
                        TutorLanguage.HINDI -> "$topic पर आपके लिए ${mcqs.size} ${activeDifficulty.label} स्तर के इंटरैक्टिव अभ्यास प्रश्न:"
                        TutorLanguage.ENGLISH -> "Here are ${mcqs.size} ${activeDifficulty.label}-level interactive practice questions on $topic:"
                    }
                    val quizMsg = TutorChatMessage(
                        id = UUID.randomUUID().toString(),
                        isUser = false,
                        text = introText,
                        language = activeLang,
                        generatedMcqs = mcqs,
                        responseTimeMs = elapsedMs
                    )
                    _optimisticMessages.value = _optimisticMessages.value + quizMsg
                    _tutorState.value = TutorUiState.Idle

                    viewModelScope.launch(Dispatchers.IO) {
                        val targetChatId = chatIdDeferred.await() ?: _activeChatId.value
                        if (!targetChatId.isNullOrBlank()) {
                            persistMessageToChat(
                                chatId = targetChatId,
                                message = quizMsg
                            )
                        }
                    }
                } else {
                    _tutorState.value = TutorUiState.Error("Could not generate structured quiz questions.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI Quiz generation timed out", e)
                _tutorState.value = TutorUiState.Error("Quiz generation timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI Quiz generation failed", e)
                _tutorState.value = TutorUiState.Error(e.localizedMessage ?: "Failed to generate practice quiz.")
            }
        }
    }

    private suspend fun ensureChatForPrompt(
        titleSource: String,
        language: TutorLanguage,
        targetExam: String
    ): String? {
        val current = _activeChatId.value
        if (!current.isNullOrBlank()) return current
        val result = academyRepository.createTutorChat(
            title = buildChatTitle(titleSource),
            language = language,
            targetExam = targetExam,
            pinned = false
        )
        val createdId = result.getOrNull()
        if (!createdId.isNullOrBlank()) {
            _activeChatId.value = createdId
        }
        return createdId
    }

    private suspend fun persistMessageToChat(
        chatId: String,
        message: TutorChatMessage,
        titleCandidate: String? = null
    ) {
        val existingChat = savedChats.value.firstOrNull { it.id == chatId }
        val shouldUpdateTitle = titleCandidate != null && existingChat != null &&
            (existingChat.messageCount == 0L || existingChat.title == "Pinned Study Chat" || existingChat.title == "New Study Chat")
        academyRepository.appendTutorMessage(
            chatId = chatId,
            fromUser = message.isUser,
            text = message.text,
            language = message.language,
            thoughtSummary = message.thoughtSummary,
            responseTimeMs = message.responseTimeMs,
            mcqs = message.generatedMcqs,
            newTitleIfNeeded = if (shouldUpdateTitle) titleCandidate else null,
            messageId = message.id
        )
    }

    private fun buildChatTitle(rawPrompt: String): String {
        val normalized = rawPrompt.trim().replace(Regex("\\s+"), " ")
        return if (normalized.length <= 54) normalized else normalized.take(51).trimEnd() + "..."
    }

    private companion object {
        const val TAG = "AiTutorVM"
    }
}
