package com.example.data

import android.content.Context
import com.example.R
import com.example.core.OperationType
import com.example.core.handleFirestoreError
import com.example.model.AiGeneratedMcq
import com.example.model.BookmarkedQuestion
import com.example.model.CurrentAffairsItem
import com.example.model.ExamCatalogItem
import com.example.model.LessonProgress
import com.example.model.MockTestItem
import com.example.model.NotificationItem
import com.example.model.QuestionItem
import com.example.model.StudyMaterialItem
import com.example.model.StudyTask
import com.example.model.TestAttempt
import com.example.model.TutorChatSession
import com.example.model.TutorLanguage
import com.example.model.TutorSavedMessage
import com.example.model.UserProfile
import com.example.model.encodeMcqsToJson
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

private const val ADMIN_BOOTSTRAP_EMAIL = "badboylucifer62@gmail.com"

class AcademyRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    fun isBootstrapAdmin(user: FirebaseUser?): Boolean {
        return user != null &&
            user.email.equals(ADMIN_BOOTSTRAP_EMAIL, ignoreCase = true) &&
            user.isEmailVerified
    }

    suspend fun ensureUserProfile(user: FirebaseUser): Result<Unit> {
        val uid = user.uid
        val path = "users/$uid"
        return try {
            val docRef = db.collection("users").document(uid)
            val existing = docRef.get().await()
            if (!existing.exists()) {
                val safeName = (user.displayName ?: "Aspirant").trim().ifBlank { "Aspirant" }.take(100)
                val safeEmail = (user.email ?: "student@govtexam.in").trim().take(150)
                val photo = user.photoUrl?.toString()?.take(500)
                val payload = buildMap<String, Any> {
                    put("userId", uid)
                    put("displayName", safeName)
                    put("email", safeEmail)
                    if (!photo.isNullOrBlank()) put("photoUrl", photo)
                    put("targetExam", "UPSC Civil Services")
                    put("dailyTargetHours", 4L)
                    put("streakDays", 1L)
                    put("totalLessonsCompleted", 0L)
                    put("totalTestsTaken", 0L)
                    put("averageAccuracy", 0.0)
                    put("role", "student")
                    put("createdAt", FieldValue.serverTimestamp())
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    fun observeUserProfile(uid: String): Flow<UserProfile?> = flow {
        require(uid.isNotBlank()) { "User ID must not be blank." }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { it.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    unwrapAndLog(error, OperationType.GET, path, uid)
                    throw error
                }
        )
    }

    fun observeTestAttempts(uid: String): Flow<List<TestAttempt>> = flow {
        require(uid.isNotBlank())
        val path = "users/$uid/testAttempts"
        emitAll(
            db.collection("users").document(uid).collection("testAttempts")
                .snapshots()
                .map { snap ->
                    snap.toObjects(TestAttempt::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    unwrapAndLog(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observeBookmarks(uid: String): Flow<List<BookmarkedQuestion>> = flow {
        require(uid.isNotBlank())
        val path = "users/$uid/bookmarks"
        emitAll(
            db.collection("users").document(uid).collection("bookmarks")
                .snapshots()
                .map { snap ->
                    snap.toObjects(BookmarkedQuestion::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    unwrapAndLog(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observeStudyTasks(uid: String): Flow<List<StudyTask>> = flow {
        require(uid.isNotBlank())
        val path = "users/$uid/studyTasks"
        emitAll(
            db.collection("users").document(uid).collection("studyTasks")
                .snapshots()
                .map { snap ->
                    snap.toObjects(StudyTask::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    unwrapAndLog(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observeLessonProgress(uid: String): Flow<List<LessonProgress>> = flow {
        require(uid.isNotBlank())
        val path = "users/$uid/lessonProgress"
        emitAll(
            db.collection("users").document(uid).collection("lessonProgress")
                .snapshots()
                .map { snap ->
                    snap.toObjects(LessonProgress::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    unwrapAndLog(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observeTutorChats(uid: String): Flow<List<TutorChatSession>> = flow {
        require(uid.isNotBlank())
        val path = "users/$uid/tutorChats"
        emitAll(
            db.collection("users").document(uid).collection("tutorChats")
                .snapshots()
                .map { snap ->
                    snap.toObjects(TutorChatSession::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(
                            compareByDescending<TutorChatSession> { it.pinned }
                                .thenByDescending { it.updatedAt?.seconds ?: 0L }
                                .thenByDescending { it.updatedAt?.nanoseconds ?: 0 }
                        )
                }
                .catch { error ->
                    unwrapAndLog(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observeTutorMessages(uid: String, chatId: String): Flow<List<TutorSavedMessage>> = flow {
        require(uid.isNotBlank() && chatId.isNotBlank())
        val path = "users/$uid/tutorChats/$chatId/messages"
        emitAll(
            db.collection("users").document(uid).collection("tutorChats")
                .document(chatId).collection("messages")
                .snapshots()
                .map { snap ->
                    snap.toObjects(TutorSavedMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(
                            compareBy<TutorSavedMessage> { it.createdAt?.seconds ?: Long.MAX_VALUE }
                                .thenBy { it.createdAt?.nanoseconds ?: Int.MAX_VALUE }
                        )
                }
                .catch { error ->
                    unwrapAndLog(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    // --- CATALOG STREAMS (Always query with whereEqualTo("published", true)) ---

    fun observePublishedExams(uid: String): Flow<List<ExamCatalogItem>> =
        observeCatalogCollection("exams", uid) { snap ->
            snap.toObjects(ExamCatalogItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        }

    fun observePublishedMaterials(uid: String): Flow<List<StudyMaterialItem>> =
        observeCatalogCollection("study_materials", uid) { snap ->
            snap.toObjects(StudyMaterialItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        }

    fun observePublishedMockTests(uid: String): Flow<List<MockTestItem>> =
        observeCatalogCollection("mock_tests", uid) { snap ->
            snap.toObjects(MockTestItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        }

    fun observePublishedQuestions(uid: String): Flow<List<QuestionItem>> =
        observeCatalogCollection("questions", uid) { snap ->
            snap.toObjects(QuestionItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        }

    fun observePublishedCurrentAffairs(uid: String): Flow<List<CurrentAffairsItem>> =
        observeCatalogCollection("current_affairs", uid) { snap ->
            snap.toObjects(CurrentAffairsItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        }

    fun observePublishedNotifications(uid: String): Flow<List<NotificationItem>> =
        observeCatalogCollection("notifications", uid) { snap ->
            snap.toObjects(NotificationItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        }

    private fun <T> observeCatalogCollection(
        collection: String,
        uid: String,
        mapper: (com.google.firebase.firestore.QuerySnapshot) -> List<T>
    ): Flow<List<T>> = flow {
        require(uid.isNotBlank())
        emitAll(
            db.collection(collection)
                .whereEqualTo("published", true)
                .snapshots()
                .map(mapper)
                .catch { error ->
                    unwrapAndLog(error, OperationType.LIST, collection, uid)
                    throw error
                }
        )
    }

    // --- ADMIN OBSERVERS ---

    fun observeAllUsers(uid: String): Flow<List<UserProfile>> = flow {
        require(uid.isNotBlank())
        emitAll(
            db.collection("users")
                .snapshots()
                .map { snap ->
                    snap.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    unwrapAndLog(error, OperationType.LIST, "users", uid)
                    throw error
                }
        )
    }

    // --- STUDENT MUTATIONS ---

    suspend fun updateProfilePreferences(targetExam: String, dailyTargetHours: Int): Result<Unit> {
        val uid = auth.currentUser?.uid ?: "unauthenticated"
        val path = "users/$uid"
        return try {
            val activeUid = requireUserId()
            val clampedExam = targetExam.trim().ifBlank { "UPSC Civil Services" }.take(80)
            val clampedHours = dailyTargetHours.coerceIn(1, 16).toLong()
            db.collection("users").document(activeUid).update(
                mapOf(
                    "targetExam" to clampedExam,
                    "dailyTargetHours" to clampedHours,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun saveTestAttempt(
        testId: String,
        testTitle: String,
        examCategory: String,
        score: Double,
        maxScore: Double,
        correctCount: Int,
        wrongCount: Int,
        unansweredCount: Int,
        accuracyPercent: Double,
        timeTakenSeconds: Long,
        weakSubject: String,
        previousTestsCount: Long,
        previousAvgAccuracy: Double
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: "unauthenticated"
        var path = "users/$uid/testAttempts"
        return try {
            val activeUid = requireUserId()
            val attemptRef = db.collection("users").document(activeUid).collection("testAttempts").document()
            path = attemptRef.path
            val payload = mapOf(
                "userId" to activeUid,
                "testId" to testId.take(128).ifBlank { "mock_test" },
                "testTitle" to testTitle.take(160).ifBlank { "Practice Mock Test" },
                "examCategory" to examCategory.take(80).ifBlank { "General" },
                "score" to score.coerceIn(-500.0, 2000.0),
                "maxScore" to maxScore.coerceIn(1.0, 2000.0),
                "correctCount" to correctCount.coerceIn(0, 500).toLong(),
                "wrongCount" to wrongCount.coerceIn(0, 500).toLong(),
                "unansweredCount" to unansweredCount.coerceIn(0, 500).toLong(),
                "accuracyPercent" to accuracyPercent.coerceIn(0.0, 100.0),
                "timeTakenSeconds" to timeTakenSeconds.coerceIn(0L, 86400L),
                "weakSubject" to weakSubject.take(100).ifBlank { "General Studies" },
                "createdAt" to FieldValue.serverTimestamp()
            )
            attemptRef.set(payload).await()

            val newTotal = (previousTestsCount + 1L).coerceAtMost(10000L)
            val newAvg = if (previousTestsCount <= 0L) {
                accuracyPercent
            } else {
                ((previousAvgAccuracy * previousTestsCount) + accuracyPercent) / newTotal
            }.coerceIn(0.0, 100.0)

            db.collection("users").document(activeUid).update(
                mapOf(
                    "totalTestsTaken" to newTotal,
                    "averageAccuracy" to newAvg,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleBookmark(question: QuestionItem, currentlyBookmarked: Boolean): Result<Unit> {
        val uid = auth.currentUser?.uid ?: "unauthenticated"
        val docId = sanitizeDocId("bm_${question.id}")
        val path = "users/$uid/bookmarks/$docId"
        return try {
            val activeUid = requireUserId()
            val ref = db.collection("users").document(activeUid).collection("bookmarks").document(docId)
            if (currentlyBookmarked) {
                ref.delete().await()
            } else {
                val safeOpts = question.options.take(4).let { list ->
                    if (list.size == 4) list.map { it.take(400).ifBlank { "-" } }
                    else List(4) { idx -> list.getOrElse(idx) { "Option ${idx + 1}" }.take(400) }
                }
                val payload = mapOf(
                    "userId" to activeUid,
                    "questionId" to question.id.take(128).ifBlank { docId },
                    "subject" to question.subject.take(80).ifBlank { "General Studies" },
                    "examName" to question.examName.take(80).ifBlank { "Competitive Exam" },
                    "questionText" to question.questionText.take(2000).ifBlank { "Question" },
                    "options" to safeOpts,
                    "correctIndex" to question.correctIndex.coerceIn(0L, 3L),
                    "explanation" to question.explanation.take(3000).ifBlank { "Refer official answer key." },
                    "createdAt" to FieldValue.serverTimestamp()
                )
                ref.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleLessonComplete(
        lessonId: String,
        subject: String,
        chapterTitle: String,
        completed: Boolean,
        newCompletedCount: Long
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: "unauthenticated"
        val docId = sanitizeDocId(lessonId)
        val path = "users/$uid/lessonProgress/$docId"
        return try {
            val activeUid = requireUserId()
            val ref = db.collection("users").document(activeUid).collection("lessonProgress").document(docId)
            val snap = ref.get().await()
            if (snap.exists()) {
                ref.update(
                    mapOf(
                        "completed" to completed,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.set(
                    mapOf(
                        "userId" to activeUid,
                        "subject" to subject.take(80).ifBlank { "General Studies" },
                        "chapterTitle" to chapterTitle.take(160).ifBlank { "Chapter" },
                        "completed" to completed,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            db.collection("users").document(activeUid).update(
                mapOf(
                    "totalLessonsCompleted" to newCompletedCount.coerceIn(0L, 10000L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun addStudyTask(
        title: String,
        subject: String,
        examName: String,
        dayOfWeek: String,
        durationMinutes: Int,
        priority: String
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: "unauthenticated"
        var path = "users/$uid/studyTasks"
        return try {
            val activeUid = requireUserId()
            val validDay = if (dayOfWeek in listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")) dayOfWeek else "Mon"
            val validPriority = if (priority in listOf("High", "Medium", "Low")) priority else "Medium"
            val docRef = db.collection("users").document(activeUid).collection("studyTasks").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "userId" to activeUid,
                    "title" to title.trim().take(160).ifBlank { "Revision Session" },
                    "subject" to subject.trim().take(80).ifBlank { "General Studies" },
                    "examName" to examName.trim().take(80).ifBlank { "UPSC Civil Services" },
                    "dayOfWeek" to validDay,
                    "durationMinutes" to durationMinutes.coerceIn(5, 720).toLong(),
                    "completed" to false,
                    "priority" to validPriority,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleStudyTaskCompleted(taskId: String, completed: Boolean): Result<Unit> {
        val uid = auth.currentUser?.uid ?: "unauthenticated"
        val path = "users/$uid/studyTasks/$taskId"
        return try {
            val activeUid = requireUserId()
            db.collection("users").document(activeUid).collection("studyTasks").document(taskId)
                .update(
                    mapOf(
                        "completed" to completed,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteStudyTask(taskId: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: "unauthenticated"
        val path = "users/$uid/studyTasks/$taskId"
        return try {
            val activeUid = requireUserId()
            db.collection("users").document(activeUid).collection("studyTasks").document(taskId)
                .delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- AI TUTOR CHAT PERSISTENCE & PINNING ---

    suspend fun createTutorChat(
        title: String,
        language: TutorLanguage,
        targetExam: String,
        pinned: Boolean = false
    ): Result<String> {
        val uid = auth.currentUser?.uid ?: "unauthenticated"
        var path = "users/$uid/tutorChats"
        return try {
            val activeUid = requireUserId()
            val chatRef = db.collection("users").document(activeUid).collection("tutorChats").document()
            path = chatRef.path
            val safeTitle = title.trim().replace("\n", " ").take(120).ifBlank { "New Study Chat" }
            val safeExam = targetExam.trim().take(80).ifBlank { "UPSC Civil Services" }
            chatRef.set(
                mapOf(
                    "userId" to activeUid,
                    "title" to safeTitle,
                    "previewText" to "",
                    "pinned" to pinned,
                    "language" to language.name,
                    "targetExam" to safeExam,
                    "messageCount" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(chatRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun appendTutorMessage(
        chatId: String,
        fromUser: Boolean,
        text: String,
        language: TutorLanguage,
        thoughtSummary: String? = null,
        responseTimeMs: Long? = null,
        mcqs: List<AiGeneratedMcq> = emptyList(),
        newTitleIfNeeded: String? = null,
        messageId: String? = null
    ): Result<String> {
        val uid = auth.currentUser?.uid ?: "unauthenticated"
        var path = "users/$uid/tutorChats/$chatId/messages"
        return try {
            val activeUid = requireUserId()
            val chatRef = db.collection("users").document(activeUid).collection("tutorChats").document(chatId)
            val messagesColl = chatRef.collection("messages")
            val msgRef = if (!messageId.isNullOrBlank()) {
                messagesColl.document(sanitizeDocId(messageId))
            } else {
                messagesColl.document()
            }
            path = msgRef.path

            val safeText = text.trim().take(25000).ifBlank { "..." }
            val safeThought = thoughtSummary?.trim()?.take(12000).orEmpty()
            val safeDuration = (responseTimeMs ?: 0L).coerceIn(0L, 600_000L)
            val safeMcqs = encodeMcqsToJson(mcqs)

            msgRef.set(
                mapOf(
                    "userId" to activeUid,
                    "chatId" to chatId,
                    "fromUser" to fromUser,
                    "text" to safeText,
                    "language" to language.name,
                    "thoughtSummary" to safeThought,
                    "responseTimeMs" to safeDuration,
                    "mcqsJson" to safeMcqs,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()

            val updatePayload = buildMap<String, Any> {
                put("previewText", safeText.replace("\n", " ").take(280))
                put("language", language.name)
                put("messageCount", FieldValue.increment(1L))
                put("updatedAt", FieldValue.serverTimestamp())
                if (!newTitleIfNeeded.isNullOrBlank()) {
                    put("title", newTitleIfNeeded.trim().replace("\n", " ").take(120))
                }
            }
            chatRef.update(updatePayload).await()
            Result.success(msgRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleTutorChatPin(chatId: String, pinned: Boolean): Result<Unit> {
        val uid = auth.currentUser?.uid ?: "unauthenticated"
        val path = "users/$uid/tutorChats/$chatId"
        return try {
            val activeUid = requireUserId()
            db.collection("users").document(activeUid).collection("tutorChats").document(chatId)
                .update(
                    mapOf(
                        "pinned" to pinned,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteTutorChat(chatId: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: "unauthenticated"
        val path = "users/$uid/tutorChats/$chatId"
        return try {
            val activeUid = requireUserId()
            val chatRef = db.collection("users").document(activeUid).collection("tutorChats").document(chatId)
            val msgsSnap = chatRef.collection("messages").get().await()
            val chunks = msgsSnap.documents.chunked(400)
            for (chunk in chunks) {
                val batch = db.batch()
                chunk.forEach { batch.delete(it.reference) }
                batch.commit().await()
            }
            chatRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- ADMIN CRUD MUTATIONS ---

    suspend fun adminAddExam(
        title: String,
        category: String,
        conductingBody: String,
        stages: String,
        positiveMarks: Double,
        negativeMarks: Double,
        officialUrl: String
    ): Result<Unit> {
        var path = "exams"
        return try {
            val uid = requireUserId()
            val ref = db.collection("exams").document()
            path = ref.path
            val safeUrl = ensureHttpsUrl(officialUrl)
            ref.set(
                mapOf(
                    "title" to title.trim().take(140),
                    "category" to category.trim().take(80),
                    "conductingBody" to conductingBody.trim().take(140),
                    "stages" to stages.trim().take(300),
                    "negativeMarkingDesc" to "+$positiveMarks / -$negativeMarks per question".take(140),
                    "positiveMarks" to positiveMarks.coerceIn(0.5, 20.0),
                    "negativeMarks" to negativeMarks.coerceIn(0.0, 20.0),
                    "officialUrl" to safeUrl,
                    "published" to true,
                    "createdBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminAddStudyMaterial(
        subject: String,
        chapterTitle: String,
        summary: String,
        keyNotes: String,
        exampleProblem: String,
        practiceQuestion: String,
        options: List<String>,
        correctIndex: Int,
        explanation: String
    ): Result<Unit> {
        var path = "study_materials"
        return try {
            val uid = requireUserId()
            val ref = db.collection("study_materials").document()
            path = ref.path
            val safeOpts = List(4) { idx -> options.getOrElse(idx) { "Option ${idx + 1}" }.trim().take(400).ifBlank { "-" } }
            ref.set(
                mapOf(
                    "subject" to subject.trim().take(80),
                    "chapterTitle" to chapterTitle.trim().take(160),
                    "summary" to summary.trim().take(1500),
                    "keyNotes" to keyNotes.trim().take(6000),
                    "exampleProblem" to exampleProblem.trim().take(2000).ifBlank { "Concept example" },
                    "practiceQuestion" to practiceQuestion.trim().take(1500),
                    "practiceOptions" to safeOpts,
                    "practiceCorrectIndex" to correctIndex.coerceIn(0, 3).toLong(),
                    "practiceExplanation" to explanation.trim().take(2000).ifBlank { "Verified explanation" },
                    "published" to true,
                    "createdBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminAddMockTest(
        title: String,
        examName: String,
        category: String,
        durationMinutes: Int,
        positiveMarks: Double,
        negativeMarks: Double,
        description: String
    ): Result<Unit> {
        var path = "mock_tests"
        return try {
            val uid = requireUserId()
            val ref = db.collection("mock_tests").document()
            path = ref.path
            ref.set(
                mapOf(
                    "title" to title.trim().take(160),
                    "examName" to examName.trim().take(100),
                    "category" to category.trim().take(80),
                    "durationMinutes" to durationMinutes.coerceIn(5, 300).toLong(),
                    "positiveMarks" to positiveMarks.coerceIn(0.5, 20.0),
                    "negativeMarks" to negativeMarks.coerceIn(0.0, 20.0),
                    "description" to description.trim().take(600),
                    "published" to true,
                    "createdBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminAddQuestion(
        testId: String,
        subject: String,
        examName: String,
        questionText: String,
        options: List<String>,
        correctIndex: Int,
        explanation: String,
        year: Int,
        pyq: Boolean
    ): Result<Unit> {
        var path = "questions"
        return try {
            val uid = requireUserId()
            val ref = db.collection("questions").document()
            path = ref.path
            val safeOpts = List(4) { idx -> options.getOrElse(idx) { "Option ${idx + 1}" }.trim().take(400).ifBlank { "-" } }
            ref.set(
                mapOf(
                    "testId" to testId.trim().take(128).ifBlank { "mock_upsc_gs" },
                    "subject" to subject.trim().take(80),
                    "examName" to examName.trim().take(100),
                    "questionText" to questionText.trim().take(2500),
                    "options" to safeOpts,
                    "correctIndex" to correctIndex.coerceIn(0, 3).toLong(),
                    "explanation" to explanation.trim().take(3000),
                    "year" to year.coerceIn(1990, 2030).toLong(),
                    "pyq" to pyq,
                    "published" to true,
                    "createdBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminPublishCurrentAffair(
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
    ): Result<Unit> {
        var path = "current_affairs"
        return try {
            val uid = requireUserId()
            val ref = db.collection("current_affairs").document()
            path = ref.path
            val safeOpts = List(4) { idx -> quizOptions.getOrElse(idx) { "Option ${idx + 1}" }.trim().take(400).ifBlank { "-" } }
            ref.set(
                mapOf(
                    "title" to title.trim().take(200),
                    "category" to category.trim().take(80),
                    "summary" to summary.trim().take(2500),
                    "keyPoints" to keyPoints.trim().take(4000),
                    "publishedDate" to publishedDate.trim().take(40),
                    "sourceName" to sourceName.trim().take(140),
                    "sourceUrl" to ensureHttpsUrl(sourceUrl),
                    "quizQuestion" to quizQuestion.trim().take(1500),
                    "quizOptions" to safeOpts,
                    "quizCorrectIndex" to quizCorrectIndex.coerceIn(0, 3).toLong(),
                    "quizExplanation" to quizExplanation.trim().take(2000),
                    "published" to true,
                    "createdBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminPublishNotification(
        title: String,
        organization: String,
        examName: String,
        category: String,
        statusText: String,
        applicationStart: String,
        applicationEnd: String,
        examDateText: String,
        officialUrl: String
    ): Result<Unit> {
        var path = "notifications"
        return try {
            val uid = requireUserId()
            val ref = db.collection("notifications").document()
            path = ref.path
            ref.set(
                mapOf(
                    "title" to title.trim().take(200),
                    "organization" to organization.trim().take(140),
                    "examName" to examName.trim().take(100),
                    "category" to category.trim().take(60),
                    "statusText" to statusText.trim().take(100),
                    "applicationStart" to applicationStart.trim().take(60),
                    "applicationEnd" to applicationEnd.trim().take(60),
                    "examDateText" to examDateText.trim().take(80),
                    "officialUrl" to ensureHttpsUrl(officialUrl),
                    "published" to true,
                    "createdBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    private fun unwrapAndLog(error: Throwable, op: OperationType, path: String, expectedUid: String) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val ex = firestoreError ?: (error as? Exception)
        if (ex != null && auth.currentUser?.uid == expectedUid) {
            handleFirestoreError(ex, op, path)
        }
    }

    private fun sanitizeDocId(raw: String): String {
        val cleaned = raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120)
        return cleaned.ifBlank { "item_1" }
    }

    private fun ensureHttpsUrl(raw: String): String {
        val trimmed = raw.trim()
        return when {
            trimmed.startsWith("https://") -> trimmed.take(500)
            trimmed.startsWith("http://") -> "https://${trimmed.removePrefix("http://")}".take(500)
            trimmed.isBlank() -> "https://upsc.gov.in"
            else -> "https://$trimmed".take(500)
        }
    }
}
