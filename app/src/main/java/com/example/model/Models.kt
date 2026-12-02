package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val photoUrl: String? = null,
    val targetExam: String = "UPSC Civil Services",
    val dailyTargetHours: Long = 4L,
    val streakDays: Long = 1L,
    val totalLessonsCompleted: Long = 0L,
    val totalTestsTaken: Long = 0L,
    val averageAccuracy: Double = 0.0,
    val role: String = "student",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TestAttempt(
    @DocumentId val id: String = "",
    val userId: String = "",
    val testId: String = "",
    val testTitle: String = "",
    val examCategory: String = "",
    val score: Double = 0.0,
    val maxScore: Double = 0.0,
    val correctCount: Long = 0L,
    val wrongCount: Long = 0L,
    val unansweredCount: Long = 0L,
    val accuracyPercent: Double = 0.0,
    val timeTakenSeconds: Long = 0L,
    val weakSubject: String = "General Studies",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class BookmarkedQuestion(
    @DocumentId val id: String = "",
    val userId: String = "",
    val questionId: String = "",
    val subject: String = "",
    val examName: String = "",
    val questionText: String = "",
    val options: List<String> = emptyList(),
    val correctIndex: Long = 0L,
    val explanation: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StudyTask(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val subject: String = "",
    val examName: String = "",
    val dayOfWeek: String = "Mon",
    val durationMinutes: Long = 60L,
    val completed: Boolean = false,
    val priority: String = "Medium",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LessonProgress(
    @DocumentId val id: String = "",
    val userId: String = "",
    val subject: String = "",
    val chapterTitle: String = "",
    val completed: Boolean = false,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ExamCatalogItem(
    @DocumentId val id: String = "",
    val title: String = "",
    val category: String = "",
    val conductingBody: String = "",
    val stages: String = "",
    val negativeMarkingDesc: String = "",
    val positiveMarks: Double = 2.0,
    val negativeMarks: Double = 0.5,
    val officialUrl: String = "https://upsc.gov.in",
    val published: Boolean = true,
    val createdBy: String = "academy_curriculum",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StudyMaterialItem(
    @DocumentId val id: String = "",
    val subject: String = "",
    val chapterTitle: String = "",
    val summary: String = "",
    val keyNotes: String = "",
    val exampleProblem: String = "",
    val practiceQuestion: String = "",
    val practiceOptions: List<String> = emptyList(),
    val practiceCorrectIndex: Long = 0L,
    val practiceExplanation: String = "",
    val published: Boolean = true,
    val createdBy: String = "academy_curriculum",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MockTestItem(
    @DocumentId val id: String = "",
    val title: String = "",
    val examName: String = "",
    val category: String = "",
    val durationMinutes: Long = 15L,
    val positiveMarks: Double = 2.0,
    val negativeMarks: Double = 0.5,
    val description: String = "",
    val published: Boolean = true,
    val createdBy: String = "academy_curriculum",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class QuestionItem(
    @DocumentId val id: String = "",
    val testId: String = "",
    val subject: String = "",
    val examName: String = "",
    val questionText: String = "",
    val options: List<String> = emptyList(),
    val correctIndex: Long = 0L,
    val explanation: String = "",
    val year: Long = 2024L,
    val pyq: Boolean = false,
    val published: Boolean = true,
    val createdBy: String = "academy_curriculum",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CurrentAffairsItem(
    @DocumentId val id: String = "",
    val title: String = "",
    val category: String = "",
    val summary: String = "",
    val keyPoints: String = "",
    val publishedDate: String = "",
    val sourceName: String = "",
    val sourceUrl: String = "https://pib.gov.in",
    val quizQuestion: String = "",
    val quizOptions: List<String> = emptyList(),
    val quizCorrectIndex: Long = 0L,
    val quizExplanation: String = "",
    val published: Boolean = true,
    val createdBy: String = "academy_curriculum",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class NotificationItem(
    @DocumentId val id: String = "",
    val title: String = "",
    val organization: String = "",
    val examName: String = "",
    val category: String = "",
    val statusText: String = "",
    val applicationStart: String = "",
    val applicationEnd: String = "",
    val examDateText: String = "",
    val officialUrl: String = "https://upsc.gov.in",
    val published: Boolean = true,
    val createdBy: String = "academy_curriculum",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

enum class TutorLanguage(val label: String, val nativeLabel: String) {
    ENGLISH("English", "English"),
    TELUGU("Telugu", "తెలుగు"),
    HINDI("Hindi", "हिन्दी")
}

enum class TutorSpeedMode(val label: String, val modelId: String, val hint: String) {
    FAST("Fast", "gemini-3.5-flash-lite", "Ultra-fast quick answers"),
    BALANCED("Balanced", "gemini-3.8-flash", "Structured exam explanations"),
    DEEP_THINK("Deep Think", "gemini-3.8-flash", "High-capacity step-by-step reasoning")
}

enum class TutorDifficulty(val label: String) {
    EASY("Easy"),
    MEDIUM("Medium"),
    HARD("Hard"),
    ADVANCED("Advanced")
}

enum class TutorMasteryLevel(val label: String, val shortLabel: String, val guidance: String) {
    AUTO("Adaptive Level", "Adaptive", "Adapt teaching depth automatically to the student's question and performance."),
    BEGINNER("Level 1 • Beginner", "Beginner", "Teach at Level 1 (Beginner): definitions, fundamentals, intuition, and zero assumed prior knowledge."),
    INTERMEDIATE("Level 2 • Intermediate", "Intermediate", "Teach at Level 2 (Intermediate): core formulas, applications, and solved moderate exam examples."),
    ADVANCED("Level 3 • Advanced", "Advanced", "Teach at Level 3 (Advanced): shortcut tricks, analytical reasoning, alternative methods, and exam traps."),
    EXPERT("Level 4 • Expert", "Expert", "Teach at Level 4 (Expert Practice): high-difficulty exam problems, time-saving strategies, and timed drills.")
}

data class AiGeneratedMcq(
    val questionText: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val subject: String,
    val difficulty: String = "Medium",
    val topic: String = ""
)

data class TutorChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val language: TutorLanguage = TutorLanguage.ENGLISH,
    val generatedMcqs: List<AiGeneratedMcq> = emptyList(),
    val responseTimeMs: Long? = null,
    val thoughtSummary: String? = null
)

@Keep
@IgnoreExtraProperties
data class TutorChatSession(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "New Study Chat",
    val previewText: String = "",
    val pinned: Boolean = false,
    val language: String = "ENGLISH",
    val targetExam: String = "UPSC Civil Services",
    val messageCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TutorSavedMessage(
    @DocumentId val id: String = "",
    val userId: String = "",
    val chatId: String = "",
    val fromUser: Boolean = true,
    val text: String = "",
    val language: String = "ENGLISH",
    val thoughtSummary: String = "",
    val responseTimeMs: Long = 0L,
    val mcqsJson: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    fun toUiMessage(): TutorChatMessage {
        val parsedLang = TutorLanguage.entries.firstOrNull { it.name == language } ?: TutorLanguage.ENGLISH
        return TutorChatMessage(
            id = id,
            isUser = fromUser,
            text = text,
            language = parsedLang,
            generatedMcqs = decodeMcqsFromJson(mcqsJson),
            responseTimeMs = responseTimeMs.takeIf { it > 0L },
            thoughtSummary = thoughtSummary.takeIf { it.isNotBlank() }
        )
    }
}

fun encodeMcqsToJson(mcqs: List<AiGeneratedMcq>): String {
    if (mcqs.isEmpty()) return ""
    val arr = org.json.JSONArray()
    mcqs.forEach { mcq ->
        val obj = org.json.JSONObject()
        obj.put("questionText", mcq.questionText)
        val opts = org.json.JSONArray()
        mcq.options.take(4).forEach { opts.put(it) }
        obj.put("options", opts)
        obj.put("correctIndex", mcq.correctIndex)
        obj.put("explanation", mcq.explanation)
        obj.put("subject", mcq.subject)
        obj.put("difficulty", mcq.difficulty)
        obj.put("topic", mcq.topic)
        arr.put(obj)
    }
    return arr.toString().take(24500)
}

fun decodeMcqsFromJson(json: String): List<AiGeneratedMcq> {
    if (json.isBlank()) return emptyList()
    return runCatching {
        val arr = org.json.JSONArray(json)
        buildList {
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val optsArr = obj.getJSONArray("options")
                val opts = (0 until optsArr.length()).map { optsArr.getString(it) }.take(4)
                if (opts.size == 4) {
                    add(
                        AiGeneratedMcq(
                            questionText = obj.optString("questionText", ""),
                            options = opts,
                            correctIndex = obj.optInt("correctIndex", 0).coerceIn(0, 3),
                            explanation = obj.optString("explanation", ""),
                            subject = obj.optString("subject", "General Studies"),
                            difficulty = obj.optString("difficulty", "Medium"),
                            topic = obj.optString("topic", "")
                        )
                    )
                }
            }
        }
    }.getOrDefault(emptyList())
}

data class ActiveMockSession(
    val test: MockTestItem,
    val questions: List<QuestionItem>,
    val selectedAnswers: Map<Int, Int>,
    val markedForReview: Set<Int>,
    val currentIndex: Int,
    val remainingSeconds: Long,
    val submitted: Boolean = false
)

data class MockTestResultSummary(
    val test: MockTestItem,
    val questions: List<QuestionItem>,
    val selectedAnswers: Map<Int, Int>,
    val score: Double,
    val maxScore: Double,
    val correctCount: Int,
    val wrongCount: Int,
    val unansweredCount: Int,
    val accuracyPercent: Double,
    val timeTakenSeconds: Long,
    val weakSubject: String
)
