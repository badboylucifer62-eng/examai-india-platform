package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AddComment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.StopCircle
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.TutorChatMessage
import com.example.model.TutorChatSession
import com.example.model.TutorDifficulty
import com.example.model.TutorLanguage
import com.example.model.TutorMasteryLevel
import com.example.model.TutorSpeedMode
import com.example.ui.components.InteractiveMcqCard
import com.example.viewmodel.TutorUiState
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiTutorScreen(
    messages: List<TutorChatMessage>,
    savedChats: List<TutorChatSession>,
    activeChat: TutorChatSession?,
    tutorState: TutorUiState,
    language: TutorLanguage,
    speedMode: TutorSpeedMode,
    masteryLevel: TutorMasteryLevel,
    quizDifficulty: TutorDifficulty,
    targetExam: String,
    weakSubjects: List<String>,
    initialPrompt: String?,
    onConsumeInitialPrompt: () -> Unit,
    onLanguageChange: (TutorLanguage) -> Unit,
    onSpeedModeChange: (TutorSpeedMode) -> Unit,
    onMasteryLevelChange: (TutorMasteryLevel) -> Unit,
    onQuizDifficultyChange: (TutorDifficulty) -> Unit,
    onSendPrompt: (String) -> Unit,
    onGenerateQuiz: (String, String) -> Unit,
    onStopGeneration: () -> Unit,
    onRetryLast: () -> Unit,
    onNewChat: () -> Unit,
    onSelectChat: (String) -> Unit,
    onTogglePinCurrentChat: () -> Unit,
    onTogglePinChat: (String) -> Unit,
    onDeleteChat: (String) -> Unit,
    onDismissError: () -> Unit
) {
    var inputText by rememberSaveable { mutableStateOf("") }
    var showSavedChatsSheet by rememberSaveable { mutableStateOf(false) }
    val listState = rememberLazyListState()
    val generatedQuizAnswers = remember { mutableStateMapOf<String, Int>() }
    val expandedThoughts = remember { mutableStateMapOf<String, Boolean>() }

    val isBusy = tutorState is TutorUiState.Loading || tutorState is TutorUiState.Streaming
    val isStreaming = tutorState is TutorUiState.Streaming
    val pinnedChats = remember(savedChats) { savedChats.filter { it.pinned } }
    val recentChats = remember(savedChats) { savedChats.filterNot { it.pinned } }
    val isCurrentPinned = activeChat?.pinned == true

    fun submitCurrentInput() {
        val prompt = inputText.trim()
        if (prompt.isNotBlank() && !isBusy) {
            inputText = ""
            onSendPrompt(prompt)
        }
    }

    LaunchedEffect(initialPrompt) {
        if (!initialPrompt.isNullOrBlank()) {
            onSendPrompt(initialPrompt)
            onConsumeInitialPrompt()
        }
    }

    LaunchedEffect(messages.size, isStreaming, tutorState is TutorUiState.Loading) {
        if (messages.isNotEmpty()) {
            val targetIdx = if (isBusy) messages.size else messages.lastIndex
            listState.animateScrollToItem(targetIdx.coerceAtMost(messages.size))
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Header + Language, Speed, Level, Pin & Saved Chat Controls
        Surface(
            tonalElevation = 2.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_ai_tutor_banner),
                            contentDescription = "AI Tutor emblem",
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(10.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = activeChat?.title?.takeIf { it.isNotBlank() } ?: "New Study Chat",
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "$targetExam • ${masteryLevel.shortLabel} • ${speedMode.label}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onTogglePinCurrentChat,
                            enabled = !isBusy,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("tutor_pin_current_btn")
                        ) {
                            Icon(
                                imageVector = if (isCurrentPinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                                contentDescription = if (isCurrentPinned) "Unpin this chat" else "Pin important chat to top",
                                tint = if (isCurrentPinned) {
                                    MaterialTheme.colorScheme.tertiary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }

                        IconButton(
                            onClick = { showSavedChatsSheet = true },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("tutor_saved_chats_btn")
                        ) {
                            if (savedChats.isNotEmpty()) {
                                BadgedBox(
                                    badge = {
                                        Badge(
                                            containerColor = if (pinnedChats.isNotEmpty()) {
                                                MaterialTheme.colorScheme.tertiary
                                            } else {
                                                MaterialTheme.colorScheme.primary
                                            }
                                        ) {
                                            Text(savedChats.size.toString())
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.History,
                                        contentDescription = "Saved and pinned chats"
                                    )
                                }
                            } else {
                                Icon(
                                    imageVector = Icons.Filled.History,
                                    contentDescription = "Saved and pinned chats"
                                )
                            }
                        }

                        IconButton(
                            onClick = onNewChat,
                            enabled = !isBusy && (activeChat != null || messages.size > 1),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("tutor_new_chat_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AddComment,
                                contentDescription = "Start new chat"
                            )
                        }
                    }
                }

                // Quick-pick strip showing pinned important chats on top
                AnimatedVisibility(visible = pinnedChats.isNotEmpty()) {
                    Column {
                        Spacer(Modifier.height(6.dp))
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            item(key = "pinned_header_badge") {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.tertiaryContainer
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.PushPin,
                                            contentDescription = null,
                                            modifier = Modifier.size(13.dp),
                                            tint = MaterialTheme.colorScheme.onTertiaryContainer
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            text = "Pinned",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onTertiaryContainer
                                        )
                                    }
                                }
                            }
                            items(pinnedChats, key = { "pinned_${it.id}" }) { chat ->
                                val isSelected = activeChat?.id == chat.id
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { onSelectChat(chat.id) },
                                    enabled = !isBusy,
                                    label = {
                                        Text(
                                            text = chat.title,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.widthIn(max = 160.dp)
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Filled.PushPin,
                                            contentDescription = null,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                        selectedLabelColor = MaterialTheme.colorScheme.onTertiaryContainer,
                                        selectedLeadingIconColor = MaterialTheme.colorScheme.onTertiaryContainer
                                    ),
                                    modifier = Modifier.testTag("pinned_chat_chip_${chat.id}")
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(6.dp))
                // Language + Thinking Speed Row
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    item {
                        Icon(
                            Icons.Filled.Translate,
                            contentDescription = "Tutor language",
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    items(TutorLanguage.entries) { lang ->
                        FilterChip(
                            selected = language == lang,
                            onClick = { onLanguageChange(lang) },
                            label = { Text(lang.nativeLabel) },
                            modifier = Modifier.testTag("lang_chip_${lang.name}")
                        )
                    }
                    items(TutorSpeedMode.entries) { mode ->
                        FilterChip(
                            selected = speedMode == mode,
                            onClick = { onSpeedModeChange(mode) },
                            label = { Text(mode.label) },
                            leadingIcon = {
                                Icon(
                                    imageVector = when (mode) {
                                        TutorSpeedMode.FAST -> Icons.Filled.Bolt
                                        TutorSpeedMode.BALANCED -> Icons.Filled.AutoAwesome
                                        TutorSpeedMode.DEEP_THINK -> Icons.Filled.Psychology
                                    },
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp)
                                )
                            },
                            modifier = Modifier.testTag("speed_chip_${mode.name}")
                        )
                    }
                }

                Spacer(Modifier.height(4.dp))
                // Mastery Level + MCQ Difficulty Row
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    item {
                        Icon(
                            Icons.Filled.School,
                            contentDescription = "Teaching level",
                            modifier = Modifier.size(15.dp),
                            tint = MaterialTheme.colorScheme.secondary
                        )
                    }
                    items(TutorMasteryLevel.entries) { level ->
                        FilterChip(
                            selected = masteryLevel == level,
                            onClick = { onMasteryLevelChange(level) },
                            label = { Text(level.shortLabel) },
                            modifier = Modifier.testTag("level_chip_${level.name}")
                        )
                    }
                }

                Spacer(Modifier.height(4.dp))
                // Advanced Faculty Quick Actions
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        AssistChip(
                            onClick = {
                                val nextDifficulty = TutorDifficulty.entries[
                                    (quizDifficulty.ordinal + 1) % TutorDifficulty.entries.size
                                ]
                                onQuizDifficultyChange(nextDifficulty)
                            },
                            enabled = !isBusy,
                            label = { Text("Quiz: ${quizDifficulty.label}") },
                            modifier = Modifier.testTag("tutor_chip_quiz_difficulty")
                        )
                    }
                    item {
                        AssistChip(
                            onClick = {
                                val topic = inputText.trim().ifBlank { "Indian Polity Fundamental Rights" }
                                onGenerateQuiz(topic, targetExam)
                            },
                            enabled = !isBusy,
                            label = { Text("3 ${quizDifficulty.label} MCQs") },
                            leadingIcon = { Icon(Icons.Filled.Quiz, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            modifier = Modifier.testTag("tutor_chip_generate_mcq")
                        )
                    }
                    item {
                        val topic = inputText.trim().ifBlank { "Time and Work / Fundamental Rights" }
                        AssistChip(
                            onClick = {
                                onSendPrompt(
                                    "Generate a complete 10-part lesson on \"$topic\" for $targetExam covering: " +
                                        "(1) Topic Introduction, (2) Basic Concepts, (3) Detailed Explanation, " +
                                        "(4) Important Formulas & Facts, (5) Solved Examples, (6) Shortcut Techniques, " +
                                        "(7) Common Mistakes, (8) Exam-Level Questions, (9) Practice Exercises, and (10) Topic Summary."
                                )
                            },
                            enabled = !isBusy,
                            label = { Text("Full 10-Part Lesson") },
                            leadingIcon = { Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            modifier = Modifier.testTag("tutor_chip_full_lesson")
                        )
                    }
                    item {
                        val topic = inputText.trim().ifBlank { "$targetExam mixed aptitude and reasoning" }
                        AssistChip(
                            onClick = {
                                onSendPrompt(
                                    "Start an interactive 1-by-1 practice drill on \"$topic\" at ${quizDifficulty.label} difficulty for $targetExam. " +
                                        "Ask me ONE original question with options A, B, C, D and wait for my answer before revealing the solution."
                                )
                            },
                            enabled = !isBusy,
                            label = { Text("1-by-1 Practice") },
                            leadingIcon = { Icon(Icons.Filled.Psychology, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            modifier = Modifier.testTag("tutor_chip_interactive_drill")
                        )
                    }
                    item {
                        AssistChip(
                            onClick = {
                                onSendPrompt(
                                    "Teach Percentage, Ratio, and Profit & Loss with formulas, step-by-step solved examples, shortcut tricks, alternative method, and time-management tips for $targetExam."
                                )
                            },
                            enabled = !isBusy,
                            label = { Text("Aptitude Shortcuts") },
                            leadingIcon = { Icon(Icons.Filled.Calculate, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            modifier = Modifier.testTag("tutor_chip_aptitude")
                        )
                    }
                    if (weakSubjects.isNotEmpty()) {
                        val topWeak = weakSubjects.first()
                        item {
                            AssistChip(
                                onClick = {
                                    onSendPrompt(
                                        "Based on my recent mock test performance, $topWeak is a weak area for $targetExam. " +
                                            "Diagnose common scoring mistakes, give a targeted revision roadmap, and recommend my next topic."
                                    )
                                },
                                enabled = !isBusy,
                                label = { Text("Improve $topWeak") },
                                leadingIcon = { Icon(Icons.Filled.TrendingUp, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                modifier = Modifier.testTag("tutor_chip_weak_area")
                            )
                        }
                    }
                    item {
                        AssistChip(
                            onClick = {
                                onSendPrompt("Create a structured 7-day study plan for $targetExam balancing weak subjects, revision, and mock analysis.")
                            },
                            enabled = !isBusy,
                            label = { Text("7-Day Study Plan") },
                            leadingIcon = { Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            modifier = Modifier.testTag("tutor_chip_study_plan")
                        )
                    }
                }
            }
        }

        // Messages
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (msg.isUser) Arrangement.End else Arrangement.Start
                ) {
                    Card(
                        modifier = Modifier.fillMaxWidth(0.92f),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (msg.isUser) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.surface
                            }
                        ),
                        border = if (msg.isUser) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            if (!msg.isUser && !msg.thoughtSummary.isNullOrBlank()) {
                                val expanded = expandedThoughts[msg.id] == true
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { expandedThoughts[msg.id] = !expanded },
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerLow
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    Icons.Filled.Psychology,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(15.dp),
                                                    tint = MaterialTheme.colorScheme.primary
                                                )
                                                Spacer(Modifier.width(6.dp))
                                                Text(
                                                    text = "Deep Think Reasoning Steps",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                            Icon(
                                                imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                                contentDescription = if (expanded) "Hide reasoning" else "Show reasoning",
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        AnimatedVisibility(visible = expanded) {
                                            Text(
                                                text = msg.thoughtSummary,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.padding(top = 6.dp)
                                            )
                                        }
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                            }

                            Text(
                                text = msg.text,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (msg.isUser) {
                                    MaterialTheme.colorScheme.onPrimary
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                }
                            )

                            if (!msg.isUser && msg.responseTimeMs != null) {
                                Spacer(Modifier.height(6.dp))
                                val timingLabel = if (msg.responseTimeMs < 150L) {
                                    "Instant (cached)"
                                } else {
                                    String.format(Locale.US, "%.1fs", msg.responseTimeMs / 1000.0)
                                }
                                Text(
                                    text = "Answered in $timingLabel",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            if (msg.generatedMcqs.isNotEmpty()) {
                                Spacer(Modifier.height(10.dp))
                                msg.generatedMcqs.forEachIndexed { idx, mcq ->
                                    val key = "${msg.id}_$idx"
                                    val badgeSubject = if (mcq.topic.isNotBlank() && !mcq.topic.equals(mcq.subject, ignoreCase = true)) {
                                        "${mcq.subject} • ${mcq.topic}"
                                    } else {
                                        mcq.subject
                                    }
                                    InteractiveMcqCard(
                                        questionText = mcq.questionText,
                                        options = mcq.options,
                                        correctIndex = mcq.correctIndex,
                                        explanation = mcq.explanation,
                                        selectedIndex = generatedQuizAnswers[key],
                                        onSelectOption = { generatedQuizAnswers[key] = it },
                                        subjectBadge = badgeSubject,
                                        examBadge = mcq.difficulty.ifBlank { null },
                                        cardTag = "ai_mcq_$idx"
                                    )
                                    Spacer(Modifier.height(8.dp))
                                }
                            }
                        }
                    }
                }
            }

            if (tutorState is TutorUiState.Loading) {
                item(key = "tutor_loading") {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(vertical = 8.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = when (language) {
                                TutorLanguage.TELUGU -> "AI ట్యూటర్ వేగంగా సమాధానం సిద్ధం చేస్తోంది..."
                                TutorLanguage.HINDI -> "AI ट्यूटर तेज़ी से उत्तर तैयार कर रहा है..."
                                TutorLanguage.ENGLISH -> when (speedMode) {
                                    TutorSpeedMode.FAST -> "Generating quick response..."
                                    TutorSpeedMode.BALANCED -> "AI Tutor is preparing your explanation..."
                                    TutorSpeedMode.DEEP_THINK -> "Deep Think mode is reasoning step-by-step..."
                                }
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (tutorState is TutorUiState.Streaming) {
                item(key = "tutor_streaming") {
                    Card(
                        modifier = Modifier.fillMaxWidth(0.92f),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            if (tutorState.thoughtSummary.isNotBlank()) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Filled.Psychology,
                                        contentDescription = null,
                                        modifier = Modifier.size(15.dp),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = if (tutorState.partialText.isBlank()) "Reasoning..." else "Reasoning complete",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Spacer(Modifier.height(6.dp))
                            }
                            Text(
                                text = tutorState.partialText.ifBlank { "Synthesizing clear answer..." },
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }

            if (tutorState is TutorUiState.Error) {
                item(key = "tutor_error") {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = tutorState.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.weight(1f)
                            )
                            if (tutorState.canRetry) {
                                TextButton(
                                    onClick = onRetryLast,
                                    modifier = Modifier.testTag("tutor_retry_btn")
                                ) {
                                    Text("Retry")
                                }
                            }
                            TextButton(onClick = onDismissError) {
                                Text("Dismiss")
                            }
                        }
                    }
                }
            }
        }

        // Input Bar
        Surface(
            tonalElevation = 3.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("ai_tutor_input"),
                    placeholder = {
                        Text(
                            when (language) {
                                TutorLanguage.TELUGU -> "ఏదైనా అంశం, లెక్క లేదా సందేహం అడగండి (తెలుగులో)..."
                                TutorLanguage.HINDI -> "कोई भी विषय, गणित, रीज़निंग या प्रश्न पूछें (हिन्दी में)..."
                                TutorLanguage.ENGLISH -> "Ask any topic, aptitude/reasoning problem, or UPSC doubt..."
                            }
                        )
                    },
                    maxLines = 3,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = { submitCurrentInput() }),
                    shape = RoundedCornerShape(16.dp)
                )
                Spacer(Modifier.width(8.dp))
                if (isBusy) {
                    IconButton(
                        onClick = onStopGeneration,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("ai_tutor_stop_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.StopCircle,
                            contentDescription = "Stop generating response",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                } else {
                    IconButton(
                        onClick = { submitCurrentInput() },
                        enabled = inputText.isNotBlank(),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("ai_tutor_send_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Send question to AI Tutor",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }

    if (showSavedChatsSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showSavedChatsSheet = false },
            sheetState = sheetState
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 24.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Saved Tutor Chats",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${pinnedChats.size} pinned on top • ${savedChats.size} total",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    FilledTonalButton(
                        onClick = {
                            showSavedChatsSheet = false
                            onNewChat()
                        },
                        modifier = Modifier.testTag("sheet_new_chat_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AddComment,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("New Chat")
                    }
                }

                Spacer(Modifier.height(12.dp))
                HorizontalDivider()
                Spacer(Modifier.height(12.dp))

                if (savedChats.isEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Filled.History,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "No saved chats yet",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Ask a question to save this conversation automatically. You can pin important chats to keep them on top.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 16.dp)
                    ) {
                        if (pinnedChats.isNotEmpty()) {
                            item(key = "section_pinned") {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(vertical = 2.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.PushPin,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                        tint = MaterialTheme.colorScheme.tertiary
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = "Pinned Important Chats (${pinnedChats.size})",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.tertiary
                                    )
                                }
                            }
                            items(pinnedChats, key = { "sheet_pin_${it.id}" }) { chat ->
                                SavedTutorChatCard(
                                    chat = chat,
                                    isActive = activeChat?.id == chat.id,
                                    onSelect = {
                                        showSavedChatsSheet = false
                                        onSelectChat(chat.id)
                                    },
                                    onTogglePin = { onTogglePinChat(chat.id) },
                                    onDelete = { onDeleteChat(chat.id) }
                                )
                            }
                        }

                        if (recentChats.isNotEmpty()) {
                            item(key = "section_recent") {
                                Text(
                                    text = "Recent Chats (${recentChats.size})",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(top = if (pinnedChats.isNotEmpty()) 6.dp else 0.dp)
                                )
                            }
                            items(recentChats, key = { "sheet_recent_${it.id}" }) { chat ->
                                SavedTutorChatCard(
                                    chat = chat,
                                    isActive = activeChat?.id == chat.id,
                                    onSelect = {
                                        showSavedChatsSheet = false
                                        onSelectChat(chat.id)
                                    },
                                    onTogglePin = { onTogglePinChat(chat.id) },
                                    onDelete = { onDeleteChat(chat.id) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SavedTutorChatCard(
    chat: TutorChatSession,
    isActive: Boolean,
    onSelect: () -> Unit,
    onTogglePin: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onSelect)
            .testTag("saved_chat_card_${chat.id}"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = when {
                isActive -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                chat.pinned -> MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.35f)
                else -> MaterialTheme.colorScheme.surfaceContainerLow
            }
        ),
        border = BorderStroke(
            width = if (isActive) 1.5.dp else 1.dp,
            color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, top = 10.dp, bottom = 10.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (chat.pinned) {
                        Icon(
                            imageVector = Icons.Filled.PushPin,
                            contentDescription = "Pinned",
                            modifier = Modifier.size(14.dp),
                            tint = MaterialTheme.colorScheme.tertiary
                        )
                        Spacer(Modifier.width(6.dp))
                    }
                    Text(
                        text = chat.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (chat.previewText.isNotBlank()) {
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = chat.previewText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "${chat.targetExam} • ${chat.messageCount} messages",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            IconButton(
                onClick = onTogglePin,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("pin_toggle_${chat.id}")
            ) {
                Icon(
                    imageVector = if (chat.pinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                    contentDescription = if (chat.pinned) "Unpin chat" else "Pin chat to top",
                    tint = if (chat.pinned) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            IconButton(
                onClick = onDelete,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("delete_chat_${chat.id}")
            ) {
                Icon(
                    imageVector = Icons.Filled.DeleteOutline,
                    contentDescription = "Delete saved chat",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
