package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.OutlinedFlag
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.ActiveMockSession
import com.example.model.BookmarkedQuestion
import com.example.model.MockTestItem
import com.example.model.MockTestResultSummary
import com.example.model.QuestionItem
import com.example.ui.components.AcademyPillBadge
import com.example.ui.components.SectionHeader
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.AmberWarningContainer
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.EmeraldSuccessContainer
import com.example.ui.theme.MonoFontFamily
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun MockTestScreen(
    mockTests: List<MockTestItem>,
    activeSession: ActiveMockSession?,
    lastResult: MockTestResultSummary?,
    bookmarks: List<BookmarkedQuestion>,
    onStartTest: (MockTestItem) -> Unit,
    onSelectAnswer: (Int, Int) -> Unit,
    onClearAnswer: (Int) -> Unit,
    onToggleReview: (Int) -> Unit,
    onJumpToQuestion: (Int) -> Unit,
    onSubmitTest: () -> Unit,
    onExitResult: () -> Unit,
    onToggleBookmark: (QuestionItem) -> Unit,
    onAskAiTutor: (String) -> Unit
) {
    when {
        lastResult != null -> {
            MockResultReviewView(
                result = lastResult,
                bookmarks = bookmarks,
                onToggleBookmark = onToggleBookmark,
                onAskAiTutor = onAskAiTutor,
                onBackToCatalog = onExitResult
            )
        }
        activeSession != null && !activeSession.submitted -> {
            ActiveMockExamView(
                session = activeSession,
                bookmarks = bookmarks,
                onSelectAnswer = onSelectAnswer,
                onClearAnswer = onClearAnswer,
                onToggleReview = onToggleReview,
                onJumpToQuestion = onJumpToQuestion,
                onSubmitTest = onSubmitTest,
                onToggleBookmark = onToggleBookmark
            )
        }
        else -> {
            MockTestCatalogView(mockTests = mockTests, onStartTest = onStartTest)
        }
    }
}

@Composable
private fun MockTestCatalogView(
    mockTests: List<MockTestItem>,
    onStartTest: (MockTestItem) -> Unit
) {
    var selectedCategory by rememberSaveable { mutableStateOf("All") }
    val categories = remember(mockTests) {
        listOf("All") + mockTests.map { it.category }.distinct()
    }
    val filtered = remember(mockTests, selectedCategory) {
        if (selectedCategory == "All") mockTests
        else mockTests.filter { it.category == selectedCategory }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "Online Mock Tests",
                subtitle = "Authentic CBT timer, question palette & exam-specific negative marking"
            )
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categories) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat) },
                        modifier = Modifier.testTag("mock_cat_$cat")
                    )
                }
            }
        }

        items(filtered, key = { it.id }) { test ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("mock_card_${test.id}"),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AcademyPillBadge(test.category)
                        AcademyPillBadge(
                            text = "${test.durationMinutes} Mins",
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                            contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                            icon = Icons.Filled.Timer
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(text = test.title, style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = test.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Marking Scheme: +${test.positiveMarks} Correct  |  -${test.negativeMarks} Wrong",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = { onStartTest(test) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("launch_mock_${test.id}")
                    ) {
                        Text("Start Examination")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun ActiveMockExamView(
    session: ActiveMockSession,
    bookmarks: List<BookmarkedQuestion>,
    onSelectAnswer: (Int, Int) -> Unit,
    onClearAnswer: (Int) -> Unit,
    onToggleReview: (Int) -> Unit,
    onJumpToQuestion: (Int) -> Unit,
    onSubmitTest: () -> Unit,
    onToggleBookmark: (QuestionItem) -> Unit
) {
    var showPaletteSheet by remember { mutableStateOf(false) }
    var showSubmitConfirm by remember { mutableStateOf(false) }

    BackHandler {
        if (showPaletteSheet) {
            showPaletteSheet = false
        } else {
            showSubmitConfirm = true
        }
    }

    val qIndex = session.currentIndex.coerceIn(0, (session.questions.size - 1).coerceAtLeast(0))
    val currentQ = session.questions[qIndex]
    val selectedOpt = session.selectedAnswers[qIndex]
    val isMarked = qIndex in session.markedForReview
    val isBookmarked = bookmarks.any { it.questionId == currentQ.id }
    val labels = listOf("A", "B", "C", "D")

    val mins = session.remainingSeconds / 60
    val secs = session.remainingSeconds % 60
    val timerText = String.format(Locale.US, "%02d:%02d", mins, secs)

    Column(modifier = Modifier.fillMaxSize()) {
        // Exam Header Bar
        Surface(
            color = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = session.test.title,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1
                    )
                    Text(
                        text = "Q ${qIndex + 1} of ${session.questions.size} • +${session.test.positiveMarks} / -${session.test.negativeMarks}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (session.remainingSeconds < 60) CrimsonError else Color.White.copy(alpha = 0.16f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Timer, contentDescription = "Time left", modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = timerText,
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
                Spacer(Modifier.width(6.dp))
                IconButton(
                    onClick = { showPaletteSheet = true },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("open_question_palette")
                ) {
                    Icon(Icons.Filled.GridView, contentDescription = "Question navigation panel")
                }
            }
        }

        // Question Body
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        AcademyPillBadge(currentQ.subject)
                        if (isMarked) {
                            AcademyPillBadge(
                                text = "Marked for Review",
                                containerColor = AmberWarningContainer,
                                contentColor = Color(0xFF78350F)
                            )
                        }
                    }
                    Row {
                        IconButton(
                            onClick = { onToggleReview(qIndex) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("mark_review_btn")
                        ) {
                            Icon(
                                imageVector = if (isMarked) Icons.Filled.Flag else Icons.Filled.OutlinedFlag,
                                contentDescription = "Mark for review",
                                tint = if (isMarked) AmberWarning else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = { onToggleBookmark(currentQ) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("mock_bookmark_btn")
                        ) {
                            Icon(
                                imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                contentDescription = "Bookmark question",
                                tint = if (isBookmarked) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            item {
                Text(
                    text = currentQ.questionText,
                    style = MaterialTheme.typography.titleMedium
                )
            }

            items(currentQ.options.size) { optIdx ->
                val isSelected = selectedOpt == optIdx
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .clickable { onSelectAnswer(qIndex, optIdx) }
                        .testTag("mock_opt_$optIdx"),
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainer,
                            modifier = Modifier.size(30.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = labels.getOrElse(optIdx) { "?" },
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = currentQ.options[optIdx],
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }

            if (selectedOpt != null) {
                item {
                    TextButton(
                        onClick = { onClearAnswer(qIndex) },
                        modifier = Modifier.testTag("clear_answer_btn")
                    ) {
                        Text("Clear Selected Response")
                    }
                }
            }
        }

        // Bottom Controls
        Surface(
            tonalElevation = 3.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { onJumpToQuestion(qIndex - 1) },
                    enabled = qIndex > 0,
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("mock_prev_btn")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Prev")
                }
                if (qIndex < session.questions.lastIndex) {
                    Button(
                        onClick = { onJumpToQuestion(qIndex + 1) },
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("mock_next_btn")
                    ) {
                        Text("Next")
                        Spacer(Modifier.width(4.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                }
                Button(
                    onClick = { showSubmitConfirm = true },
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("mock_submit_btn")
                ) {
                    Text("Submit")
                }
            }
        }
    }

    if (showPaletteSheet) {
        ModalBottomSheet(onDismissRequest = { showPaletteSheet = false }) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Question Navigation Panel", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Answered: ${session.selectedAnswers.size} • Review: ${session.markedForReview.size} • Unanswered: ${session.questions.size - session.selectedAnswers.size}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(14.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    session.questions.indices.forEach { idx ->
                        val answered = idx in session.selectedAnswers
                        val review = idx in session.markedForReview
                        val bg = when {
                            review -> AmberWarningContainer
                            answered -> EmeraldSuccessContainer
                            else -> MaterialTheme.colorScheme.surfaceContainerLow
                        }
                        Surface(
                            modifier = Modifier
                                .size(48.dp)
                                .clickable {
                                    onJumpToQuestion(idx)
                                    showPaletteSheet = false
                                }
                                .testTag("palette_q_$idx"),
                            shape = RoundedCornerShape(12.dp),
                            color = bg,
                            border = BorderStroke(
                                if (idx == qIndex) 2.dp else 1.dp,
                                if (idx == qIndex) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                            )
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = "${idx + 1}",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }

    if (showSubmitConfirm) {
        AlertDialog(
            onDismissRequest = { showSubmitConfirm = false },
            title = { Text("Submit Mock Test?") },
            text = {
                Text(
                    "You have answered ${session.selectedAnswers.size} out of ${session.questions.size} questions. " +
                        "Negative marking (-${session.test.negativeMarks}) applies for incorrect choices."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showSubmitConfirm = false
                        onSubmitTest()
                    },
                    modifier = Modifier.testTag("confirm_submit_mock_btn")
                ) {
                    Text("Submit Now")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSubmitConfirm = false }) {
                    Text("Continue Test")
                }
            }
        )
    }
}

@Composable
private fun MockResultReviewView(
    result: MockTestResultSummary,
    bookmarks: List<BookmarkedQuestion>,
    onToggleBookmark: (QuestionItem) -> Unit,
    onAskAiTutor: (String) -> Unit,
    onBackToCatalog: () -> Unit
) {
    BackHandler(onBack = onBackToCatalog)
    val labels = listOf("A", "B", "C", "D")
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "Scorecard — ${result.test.title}",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = String.format(Locale.US, "%.2f / %.0f", result.score, result.maxScore),
                        style = MaterialTheme.typography.displaySmall,
                        color = Color(0xFFFBBF24),
                        fontFamily = MonoFontFamily
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Correct: ${result.correctCount}  •  Wrong: ${result.wrongCount}  •  Skipped: ${result.unansweredCount}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White
                    )
                    Text(
                        text = "Accuracy: ${result.accuracyPercent.roundToInt()}%  •  Time: ${result.timeTakenSeconds}s  •  Focus Area: ${result.weakSubject}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.88f)
                    )
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = onBackToCatalog,
                        modifier = Modifier.testTag("result_back_to_mocks_btn")
                    ) {
                        Text("Back to Mock Tests")
                    }
                }
            }
        }

        item {
            SectionHeader(title = "Detailed Solutions & Explanations", subtitle = "Review every question below")
        }

        items(result.questions.size) { idx ->
            val q = result.questions[idx]
            val userChoice = result.selectedAnswers[idx]
            val isCorrect = userChoice != null && userChoice.toLong() == q.correctIndex
            val isBookmarked = bookmarks.any { it.questionId == q.id }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(
                    1.dp,
                    when {
                        userChoice == null -> MaterialTheme.colorScheme.outlineVariant
                        isCorrect -> EmeraldSuccess
                        else -> CrimsonError
                    }
                )
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AcademyPillBadge(
                            text = when {
                                userChoice == null -> "Q${idx + 1} • Skipped"
                                isCorrect -> "Q${idx + 1} • Correct (+${result.test.positiveMarks})"
                                else -> "Q${idx + 1} • Wrong (-${result.test.negativeMarks})"
                            },
                            containerColor = when {
                                userChoice == null -> MaterialTheme.colorScheme.surfaceContainer
                                isCorrect -> EmeraldSuccessContainer
                                else -> MaterialTheme.colorScheme.errorContainer
                            },
                            contentColor = when {
                                userChoice == null -> MaterialTheme.colorScheme.onSurfaceVariant
                                isCorrect -> Color(0xFF14532D)
                                else -> MaterialTheme.colorScheme.onErrorContainer
                            }
                        )
                        IconButton(onClick = { onToggleBookmark(q) }) {
                            Icon(
                                imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                contentDescription = "Bookmark question"
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(text = q.questionText, style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(6.dp))
                    val correctLabel = labels.getOrElse(q.correctIndex.toInt()) { "A" }
                    Text(
                        text = "Correct Answer: ($correctLabel) ${q.options.getOrElse(q.correctIndex.toInt()) { "" }}",
                        style = MaterialTheme.typography.labelLarge,
                        color = EmeraldSuccess
                    )
                    if (userChoice != null && !isCorrect) {
                        val userLabel = labels.getOrElse(userChoice) { "?" }
                        Text(
                            text = "Your Answer: ($userLabel) ${q.options.getOrElse(userChoice) { "" }}",
                            style = MaterialTheme.typography.labelMedium,
                            color = CrimsonError
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = q.explanation,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (!isCorrect) {
                        TextButton(
                            onClick = {
                                onAskAiTutor(
                                    "Explain why the answer to '${q.questionText}' is '${q.options.getOrElse(q.correctIndex.toInt()) { "" }}' and why other options are wrong."
                                )
                            }
                        ) {
                            Text("Explain Incorrect Answer with AI Tutor")
                        }
                    }
                }
            }
        }
    }
}
