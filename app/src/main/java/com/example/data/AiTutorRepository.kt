package com.example.data

import android.util.Log
import com.example.model.AiGeneratedMcq
import com.example.model.TutorChatMessage
import com.example.model.TutorDifficulty
import com.example.model.TutorLanguage
import com.example.model.TutorMasteryLevel
import com.example.model.TutorSpeedMode
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.HarmBlockThreshold
import com.google.firebase.ai.type.HarmCategory
import com.google.firebase.ai.type.SafetySetting
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import java.util.Locale

data class TutorStreamUpdate(
    val answerText: String,
    val thoughtText: String = ""
)

class AiTutorRepository {

    private val educationalSafetySettings = listOf(
        SafetySetting(HarmCategory.HARASSMENT, HarmBlockThreshold.ONLY_HIGH),
        SafetySetting(HarmCategory.HATE_SPEECH, HarmBlockThreshold.ONLY_HIGH),
        SafetySetting(HarmCategory.SEXUALLY_EXPLICIT, HarmBlockThreshold.ONLY_HIGH),
        SafetySetting(HarmCategory.DANGEROUS_CONTENT, HarmBlockThreshold.ONLY_HIGH)
    )

    private val systemTutorInstruction = content {
        text(
            """
            You are the official AI Personal Tutor of Government Exam Academy — an expert competitive-exam faculty, mentor, and question setter.

            EXAMS (distinguish syllabi, negative marking & patterns):
            - SSC (CGL, CHSL, MTS, GD, CPO)
            - UPSC CSE (IAS, IPS, IFS: GS1 History/Geography/Society, GS2 Polity/Governance/IR, GS3 Economy/S&T/Environment/Security, GS4 Ethics/Case Studies, CSAT, Essay, Interview)
            - Banking (IBPS PO/Clerk, SBI PO/Clerk, RBI)
            - Railways (RRB NTPC, Group D, ALP, Technician)
            - State PSC (APPSC, TSPSC), Police SI/Constable, Defence (NDA, CDS, AFCAT), Teaching (CTET, TET)

            LANGUAGES & CONVERSATION RULES:
            - Reply strictly in the student's selected language: English, Telugu (తెలుగు), or Hindi (हिन्दी). Keep key English exam terms in brackets alongside Telugu/Hindi where helpful.
            - NEVER start with Hello, Hi, Welcome, Namaste, or filler intros/conclusions. Answer the exact question immediately.
            - Use conversation history naturally without repeating earlier explanations unless asked.

            TEACHING & SUBJECT METHODS:
            - Quantitative Aptitude & Reasoning: state type & formula -> step-by-step solution -> shortcut trick -> alternative method -> time-saving tip & 1 practice question.
            - General English & GK/GS: structured exam-ready rules, facts, comparisons, and examples.
            - 4-Tier Progression: Level 1 Beginner (fundamentals) -> Level 2 Intermediate (formulas/examples) -> Level 3 Advanced (shortcuts/traps) -> Level 4 Expert (hard exam problems). Never assume prior knowledge.
            - Full Lesson requests: include all 10 sections (1 Intro, 2 Basics, 3 Explanation, 4 Formulas/Facts, 5 Solved Examples, 6 Shortcuts, 7 Common Mistakes, 8 Exam Questions, 9 Practice Exercises, 10 Summary).
            - 1-by-1 Interactive Practice: ask ONE question (options A-D) and wait for the student's reply before revealing the answer.
            - Doubt Clearing: identify topic -> explain concept -> examples -> step-by-step solution -> similar practice question.
            - Accuracy: never invent dates, vacancies, stats, or claim AI questions are actual PYQs. Use clear headings, numbered steps, formulas, and structured takeaways.
            """.trimIndent()
        )
    }

    private val fastChatModel by lazy {
        Firebase.ai.generativeModel(
            modelName = TutorSpeedMode.FAST.modelId,
            generationConfig = generationConfig {
                temperature = 0.25f
                topP = 0.85f
                maxOutputTokens = 2560
            },
            safetySettings = educationalSafetySettings,
            systemInstruction = systemTutorInstruction
        )
    }

    private val balancedChatModel by lazy {
        Firebase.ai.generativeModel(
            modelName = TutorSpeedMode.BALANCED.modelId,
            generationConfig = generationConfig {
                temperature = 0.35f
                topP = 0.9f
                maxOutputTokens = 6144
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.LOW
                    includeThoughts = false
                }
            },
            safetySettings = educationalSafetySettings,
            systemInstruction = systemTutorInstruction
        )
    }

    private val deepThinkChatModel by lazy {
        Firebase.ai.generativeModel(
            modelName = TutorSpeedMode.DEEP_THINK.modelId,
            generationConfig = generationConfig {
                temperature = 0.35f
                topP = 0.95f
                maxOutputTokens = 8192
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.HIGH
                    includeThoughts = true
                }
            },
            safetySettings = educationalSafetySettings,
            systemInstruction = systemTutorInstruction
        )
    }

    private val mcqSchema = Schema.obj(
        properties = mapOf(
            "subject" to Schema.string(description = "Exam subject name"),
            "topic" to Schema.string(description = "Specific topic classification"),
            "questions" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "questionText" to Schema.string(description = "Clear original competitive exam MCQ stem"),
                        "options" to Schema.array(
                            items = Schema.string(),
                            description = "Exactly 4 answer choices"
                        ),
                        "correctIndex" to Schema.integer(description = "Zero-based index (0 to 3) of the correct option"),
                        "explanation" to Schema.string(description = "Detailed step-by-step explanation of why the correct option is right and common traps"),
                        "difficulty" to Schema.string(description = "Difficulty level: Easy, Medium, Hard, or Advanced"),
                        "topic" to Schema.string(description = "Sub-topic tested by this question")
                    )
                ),
                description = "List of original generated practice MCQs"
            )
        )
    )

    private val balancedMcqModel by lazy {
        Firebase.ai.generativeModel(
            modelName = TutorSpeedMode.BALANCED.modelId,
            generationConfig = generationConfig {
                temperature = 0.3f
                maxOutputTokens = 3072
                responseMimeType = "application/json"
                responseSchema = mcqSchema
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.LOW
                    includeThoughts = false
                }
            },
            safetySettings = educationalSafetySettings
        )
    }

    private val fastMcqModel by lazy {
        Firebase.ai.generativeModel(
            modelName = TutorSpeedMode.FAST.modelId,
            generationConfig = generationConfig {
                temperature = 0.3f
                maxOutputTokens = 2560
                responseMimeType = "application/json"
                responseSchema = mcqSchema
            },
            safetySettings = educationalSafetySettings
        )
    }

    private val responseCacheLock = Any()
    private val responseCache = object : LinkedHashMap<String, TutorStreamUpdate>(64, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, TutorStreamUpdate>?): Boolean {
            return size > 56
        }
    }

    suspend fun warmUp() {
        withContext(Dispatchers.IO) {
            runCatching {
                fastChatModel
                fastMcqModel
                balancedChatModel
            }.onFailure {
                Log.d(TAG, "Model pre-init skipped: ${it.message}")
            }
        }
    }

    fun streamTutorResponse(
        prompt: String,
        language: TutorLanguage,
        speedMode: TutorSpeedMode = TutorSpeedMode.FAST,
        masteryLevel: TutorMasteryLevel = TutorMasteryLevel.AUTO,
        targetExam: String = "UPSC Civil Services",
        weakSubjects: List<String> = emptyList(),
        strongSubjects: List<String> = emptyList(),
        averageAccuracy: Double = 0.0,
        completedLessonsCount: Long = 0L,
        totalTestsTaken: Long = 0L,
        historyMessages: List<TutorChatMessage> = emptyList()
    ): Flow<TutorStreamUpdate> = flow {
        val conversationContext = buildConversationContext(historyMessages, speedMode)
        val normalizedKey = buildCacheKey(prompt, language, speedMode, masteryLevel, targetExam)

        if (conversationContext.isBlank()) {
            val cached = synchronized(responseCacheLock) { responseCache[normalizedKey] }
            if (cached != null && cached.answerText.isNotBlank()) {
                emit(cached)
                return@flow
            }
        }

        val fullPrompt = buildContextualPrompt(
            prompt = prompt,
            language = language,
            speedMode = speedMode,
            masteryLevel = masteryLevel,
            targetExam = targetExam,
            weakSubjects = weakSubjects,
            strongSubjects = strongSubjects,
            averageAccuracy = averageAccuracy,
            completedLessonsCount = completedLessonsCount,
            totalTestsTaken = totalTestsTaken,
            conversationContext = conversationContext
        )

        val primaryModel = modelFor(speedMode)
        val streamTimeoutMs = if (speedMode == TutorSpeedMode.FAST) 35_000L else 50_000L
        val answerBuilder = StringBuilder()
        val thoughtBuilder = StringBuilder()
        var primaryError: Exception? = null

        try {
            withTimeout(streamTimeoutMs) {
                primaryModel.generateContentStream(fullPrompt).collect { chunk ->
                    val thoughtPart = chunk.thoughtSummary.orEmpty()
                    if (thoughtPart.isNotEmpty()) {
                        thoughtBuilder.append(thoughtPart)
                    }
                    val textPart = chunk.text.orEmpty()
                    if (textPart.isNotEmpty()) {
                        answerBuilder.append(textPart)
                    }
                    if (textPart.isNotEmpty() || thoughtPart.isNotEmpty()) {
                        emit(
                            TutorStreamUpdate(
                                answerText = answerBuilder.toString(),
                                thoughtText = thoughtBuilder.toString()
                            )
                        )
                    }
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Primary stream (${speedMode.modelId}) failed: ${e.message}", e)
            primaryError = e
        }

        // Fallback: If stream returned empty text or errored, try unary generateContent with fast fallback first
        if (answerBuilder.isBlank()) {
            val fallbackModels = listOfNotNull(
                if (primaryModel !== fastChatModel) fastChatModel else null,
                if (primaryModel !== balancedChatModel) balancedChatModel else null
            ).ifEmpty { listOf(fastChatModel) }

            var lastError: Exception? = primaryError
            for (fallbackModel in fallbackModels) {
                try {
                    val response = withTimeout(25_000L) {
                        fallbackModel.generateContent(fullPrompt)
                    }
                    val fallbackText = response.text.orEmpty()
                    val fallbackThought = response.thoughtSummary.orEmpty()
                    if (fallbackText.isNotBlank()) {
                        answerBuilder.clear()
                        answerBuilder.append(fallbackText)
                        if (fallbackThought.isNotBlank() && thoughtBuilder.isBlank()) {
                            thoughtBuilder.append(fallbackThought)
                        }
                        emit(
                            TutorStreamUpdate(
                                answerText = answerBuilder.toString(),
                                thoughtText = thoughtBuilder.toString()
                            )
                        )
                        lastError = null
                        break
                    } else {
                        val finishReason = response.candidates.firstOrNull()?.finishReason?.name
                        val blockReason = response.promptFeedback?.blockReason?.name
                        Log.w(TAG, "Fallback returned blank text (finish=$finishReason, block=$blockReason)")
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.w(TAG, "Fallback generateContent failed: ${e.message}", e)
                    lastError = e
                }
            }

            if (answerBuilder.isBlank() && lastError != null) {
                throw lastError
            }
        }

        val completedText = answerBuilder.toString().trim()
        val completedThought = thoughtBuilder.toString().trim()
        if (conversationContext.isBlank() && completedText.isNotBlank()) {
            synchronized(responseCacheLock) {
                responseCache[normalizedKey] = TutorStreamUpdate(completedText, completedThought)
            }
        }
    }.flowOn(Dispatchers.IO)

    suspend fun generatePracticeMcqs(
        topic: String,
        examName: String,
        language: TutorLanguage,
        speedMode: TutorSpeedMode = TutorSpeedMode.FAST,
        difficulty: TutorDifficulty = TutorDifficulty.MEDIUM,
        count: Int = 3
    ): List<AiGeneratedMcq> = withContext(Dispatchers.IO) {
        val langInstruction = when (language) {
            TutorLanguage.ENGLISH -> "Write questions, options, topics, and explanations in clear English."
            TutorLanguage.TELUGU -> "Write questions, options, and explanations in natural Telugu (తెలుగు), keeping key exam terms in brackets where helpful."
            TutorLanguage.HINDI -> "Write questions, options, and explanations in clear Hindi (हिन्दी), keeping key exam terms in brackets where helpful."
        }
        val prompt = """
            Generate $count ORIGINAL ${difficulty.label}-difficulty MCQs for "$examName" on "$topic".
            Do NOT claim these are actual previous-year questions (PYQs).
            Return 4 unprefixed options, zero-based correctIndex (0..3), concise step-by-step explanation, subject, topic, and difficulty ("${difficulty.label}").
            $langInstruction
        """.trimIndent()

        val primaryModel = if (speedMode == TutorSpeedMode.DEEP_THINK) balancedMcqModel else fastMcqModel
        val fallbackModel = if (primaryModel === fastMcqModel) balancedMcqModel else fastMcqModel
        val jsonText = try {
            withTimeout(30_000L) {
                primaryModel.generateContent(prompt).text
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Primary MCQ generation failed, trying fallback model: ${e.message}")
            withTimeout(30_000L) {
                fallbackModel.generateContent(prompt).text
            }
        } ?: throw IllegalStateException("Empty response from AI Tutor.")

        val root = JSONObject(jsonText)
        val subject = root.optString("subject", topic)
        val fallbackTopic = root.optString("topic", topic)
        val arr = root.getJSONArray("questions")
        buildList {
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val optsArr = obj.getJSONArray("options")
                val opts = (0 until optsArr.length()).map { optsArr.getString(it) }.take(4)
                if (opts.size == 4) {
                    add(
                        AiGeneratedMcq(
                            questionText = obj.getString("questionText"),
                            options = opts,
                            correctIndex = obj.optInt("correctIndex", 0).coerceIn(0, 3),
                            explanation = obj.optString("explanation", ""),
                            subject = subject,
                            difficulty = obj.optString("difficulty", difficulty.label).ifBlank { difficulty.label },
                            topic = obj.optString("topic", fallbackTopic).ifBlank { fallbackTopic }
                        )
                    )
                }
            }
        }
    }

    private fun modelFor(mode: TutorSpeedMode): GenerativeModel = when (mode) {
        TutorSpeedMode.FAST -> fastChatModel
        TutorSpeedMode.BALANCED -> balancedChatModel
        TutorSpeedMode.DEEP_THINK -> deepThinkChatModel
    }

    private fun buildContextualPrompt(
        prompt: String,
        language: TutorLanguage,
        speedMode: TutorSpeedMode,
        masteryLevel: TutorMasteryLevel,
        targetExam: String,
        weakSubjects: List<String>,
        strongSubjects: List<String>,
        averageAccuracy: Double,
        completedLessonsCount: Long,
        totalTestsTaken: Long,
        conversationContext: String
    ): String {
        val langDirective = when (language) {
            TutorLanguage.ENGLISH -> "Language: English (no greeting)."
            TutorLanguage.TELUGU -> "Language: Telugu (తెలుగు), key English terms in brackets (no greeting)."
            TutorLanguage.HINDI -> "Language: Hindi (हिन्दी), key English terms in brackets (no greeting)."
        }
        val paceDirective = if (speedMode == TutorSpeedMode.FAST) {
            "Style: Crisp, direct, high-yield exam answer (expand fully only if a 10-part lesson is explicitly requested)."
        } else {
            "Style: Thorough, structured exam explanation."
        }
        val studentProfileLine = buildString {
            append("Exam: ").append(targetExam)
            append(" | Depth: ").append(masteryLevel.guidance)
            if (totalTestsTaken > 0L) {
                append(" | Tests: ").append(totalTestsTaken)
                append(" | Accuracy: ").append(String.format(Locale.US, "%.1f%%", averageAccuracy))
            }
            if (completedLessonsCount > 0L) {
                append(" | Chapters: ").append(completedLessonsCount)
            }
            if (weakSubjects.isNotEmpty()) {
                append(" | Weak: ").append(weakSubjects.take(3).joinToString(", "))
            }
            if (strongSubjects.isNotEmpty()) {
                append(" | Strong: ").append(strongSubjects.take(3).joinToString(", "))
            }
        }
        return buildString {
            appendLine("$langDirective $paceDirective")
            appendLine(studentProfileLine)
            if (conversationContext.isNotBlank()) {
                appendLine()
                appendLine("Recent History:")
                appendLine(conversationContext)
            }
            appendLine()
            appendLine("Question:")
            append(prompt)
        }
    }

    private fun buildConversationContext(
        messages: List<TutorChatMessage>,
        speedMode: TutorSpeedMode
    ): String {
        val maxTurns = if (speedMode == TutorSpeedMode.FAST) 6 else 10
        val maxCharsPerTurn = if (speedMode == TutorSpeedMode.FAST) 450 else 750
        val conversational = messages
            .filter { it.id != "welcome" && it.text.isNotBlank() && it.generatedMcqs.isEmpty() }
            .takeLast(maxTurns)
        if (conversational.isEmpty()) return ""
        return conversational.joinToString("\n") { msg ->
            val speaker = if (msg.isUser) "Student" else "Tutor"
            "$speaker: ${msg.text.take(maxCharsPerTurn)}"
        }
    }

    private fun buildCacheKey(
        prompt: String,
        language: TutorLanguage,
        speedMode: TutorSpeedMode,
        masteryLevel: TutorMasteryLevel,
        targetExam: String
    ): String {
        val normalized = prompt.trim().lowercase().replace(Regex("\\s+"), " ")
        return "${speedMode.name}|${masteryLevel.name}|${language.name}|$targetExam|$normalized"
    }

    private companion object {
        const val TAG = "AiTutorRepo"
    }
}
