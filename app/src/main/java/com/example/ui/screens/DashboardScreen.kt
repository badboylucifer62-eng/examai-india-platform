package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.CurriculumCatalog
import com.example.model.BookmarkedQuestion
import com.example.model.LessonProgress
import com.example.model.QuestionItem
import com.example.model.StudyTask
import com.example.model.TestAttempt
import com.example.model.UserProfile
import com.example.ui.components.AcademyPillBadge
import com.example.ui.components.SectionHeader
import com.example.ui.theme.EmeraldSuccess
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    profile: UserProfile?,
    attempts: List<TestAttempt>,
    bookmarks: List<BookmarkedQuestion>,
    lessonProgress: List<LessonProgress>,
    studyTasks: List<StudyTask>,
    totalChaptersCount: Int,
    isAdmin: Boolean,
    onUpdateTarget: (String, Int) -> Unit,
    onRemoveBookmark: (QuestionItem) -> Unit,
    onOpenStudyMaterials: () -> Unit,
    onOpenMockTests: () -> Unit,
    onOpenAiTutor: () -> Unit,
    onOpenPlanner: () -> Unit,
    onOpenAdmin: () -> Unit,
    onSignOut: () -> Unit
) {
    var showEditDialog by remember { mutableStateOf(false) }

    val completedLessonsCount = lessonProgress.count { it.completed }
    val lessonRatio = if (totalChaptersCount > 0) {
        (completedLessonsCount.toFloat() / totalChaptersCount.toFloat()).coerceIn(0f, 1f)
    } else 0f

    val completedTasksTodayMin = studyTasks.filter { it.completed }.sumOf { it.durationMinutes }
    val targetMinutes = ((profile?.dailyTargetHours ?: 4L) * 60L).coerceAtLeast(60L)
    val dailyTargetProgress = (completedTasksTodayMin.toFloat() / targetMinutes.toFloat()).coerceIn(0f, 1f)

    val avgAccuracy = if (attempts.isNotEmpty()) {
        attempts.map { it.accuracyPercent }.average()
    } else {
        profile?.averageAccuracy ?: 0.0
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Student Profile Hero Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(Color(0xFF0A1D42), Color(0xFF173B7A))
                                )
                            )
                            .padding(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            if (!profile?.photoUrl.isNullOrBlank()) {
                                AsyncImage(
                                    model = profile?.photoUrl,
                                    contentDescription = "Student profile photo",
                                    modifier = Modifier
                                        .size(60.dp)
                                        .clip(CircleShape)
                                        .border(2.dp, Color(0xFFFBBF24), CircleShape),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Surface(
                                    shape = CircleShape,
                                    color = Color(0xFFF59E0B),
                                    modifier = Modifier
                                        .size(60.dp)
                                        .border(2.dp, Color.White.copy(alpha = 0.6f), CircleShape)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Text(
                                            text = (profile?.displayName?.firstOrNull() ?: 'A').uppercase(),
                                            style = MaterialTheme.typography.headlineSmall,
                                            color = Color(0xFF0F172A),
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = profile?.displayName?.ifBlank { "Aspirant" } ?: "Aspirant",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White
                                )
                                Text(
                                    text = profile?.email ?: "",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.8f)
                                )
                                Spacer(Modifier.height(6.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    AcademyPillBadge(
                                        text = profile?.targetExam ?: "UPSC Civil Services",
                                        containerColor = Color(0xFFF59E0B),
                                        contentColor = Color(0xFF1E1B4B)
                                    )
                                    if (isAdmin) {
                                        AcademyPillBadge(
                                            text = "Admin",
                                            containerColor = Color.White.copy(alpha = 0.2f),
                                            contentColor = Color.White
                                        )
                                    }
                                }
                            }
                            IconButton(
                                onClick = { showEditDialog = true },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("edit_profile_target_btn")
                            ) {
                                Icon(
                                    Icons.Filled.Edit,
                                    contentDescription = "Edit target exam",
                                    tint = Color.White
                                )
                            }
                        }
                    }

                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StatTile("Streak", "${profile?.streakDays ?: 1} days", Modifier.weight(1f))
                            StatTile("Lessons", "$completedLessonsCount/$totalChaptersCount", Modifier.weight(1f))
                            StatTile("Mocks", "${attempts.size}", Modifier.weight(1f))
                            StatTile("Accuracy", "${avgAccuracy.roundToInt()}%", Modifier.weight(1f))
                        }

                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onOpenPlanner,
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("dashboard_planner_btn")
                        ) {
                            Icon(Icons.Filled.CalendarMonth, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Study Planner")
                        }
                        if (isAdmin) {
                            Button(
                                onClick = onOpenAdmin,
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("dashboard_admin_btn")
                            ) {
                                Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Admin Panel")
                            }
                        } else {
                            OutlinedButton(
                                onClick = onSignOut,
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("dashboard_sign_out_btn")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Sign Out")
                            }
                        }
                    }
                        if (isAdmin) {
                            Spacer(Modifier.height(6.dp))
                            TextButton(
                                onClick = onSignOut,
                                modifier = Modifier
                                    .align(Alignment.End)
                                    .testTag("dashboard_sign_out_btn")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Sign Out")
                            }
                        }
                    }
                }
            }
        }

        // 2. Exam Preparation Progress & Daily Target
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionHeader(title = "Preparation Progress", subtitle = "Syllabus chapters & daily study hours")

                    Column {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Completed Study Chapters", style = MaterialTheme.typography.bodyMedium)
                            Text(
                                "${(lessonRatio * 100).roundToInt()}%",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { lessonRatio },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(8.dp))
                        )
                    }

                    Column {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(
                                "Study Target (${profile?.dailyTargetHours ?: 4} hrs/day)",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                "$completedTasksTodayMin / $targetMinutes min",
                                style = MaterialTheme.typography.labelLarge,
                                color = EmeraldSuccess
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { dailyTargetProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(8.dp)),
                            color = EmeraldSuccess
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onOpenStudyMaterials,
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("dashboard_study_btn"),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Study", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = onOpenMockTests,
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("dashboard_mocks_btn"),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
                        ) {
                            Icon(Icons.Filled.Quiz, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Mocks", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = onOpenAiTutor,
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("dashboard_tutor_btn"),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
                        ) {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("AI Tutor", maxLines = 1)
                        }
                    }
                }
            }
        }

        // 3. Performance Analytics Chart
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    SectionHeader(
                        title = "Performance Analytics",
                        subtitle = if (attempts.isEmpty()) "Attempt a mock test to plot your accuracy curve" else "Recent mock test accuracy (%)"
                    )
                    Spacer(Modifier.height(14.dp))
                    if (attempts.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "No mock test attempts recorded yet. Start any Mock Test to track accuracy trends and weak subjects.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    } else {
                        val chartData = attempts.take(7).reversed()
                        val barColor = MaterialTheme.colorScheme.primary
                        val trackColor = MaterialTheme.colorScheme.surfaceVariant
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(130.dp)
                                .padding(horizontal = 8.dp)
                        ) {
                            val count = chartData.size.coerceAtLeast(1)
                            val slotWidth = size.width / count
                            val barWidth = (slotWidth * 0.55f).coerceAtMost(48.dp.toPx())
                            chartData.forEachIndexed { idx, attempt ->
                                val x = idx * slotWidth + (slotWidth - barWidth) / 2f
                                drawRoundRect(
                                    color = trackColor,
                                    topLeft = Offset(x, 0f),
                                    size = Size(barWidth, size.height),
                                    cornerRadius = CornerRadius(12f, 12f)
                                )
                                val ratio = (attempt.accuracyPercent / 100.0).toFloat().coerceIn(0.05f, 1f)
                                val barHeight = size.height * ratio
                                drawRoundRect(
                                    color = barColor,
                                    topLeft = Offset(x, size.height - barHeight),
                                    size = Size(barWidth, barHeight),
                                    cornerRadius = CornerRadius(12f, 12f)
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            chartData.forEachIndexed { idx, att ->
                                Text(
                                    text = "T${idx + 1} (${att.accuracyPercent.roundToInt()}%)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // 4. Achievements & Badges
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    SectionHeader(title = "Achievements & Streaks", subtitle = "Earned milestones")
                    Spacer(Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AchievementChip(
                            label = "Active Aspirant",
                            unlocked = (profile?.streakDays ?: 1) >= 1,
                            icon = Icons.Filled.LocalFireDepartment
                        )
                        AchievementChip(
                            label = "First Mock Completed",
                            unlocked = attempts.isNotEmpty(),
                            icon = Icons.Filled.EmojiEvents
                        )
                        AchievementChip(
                            label = "5+ Chapters Read",
                            unlocked = completedLessonsCount >= 5,
                            icon = Icons.Filled.CheckCircle
                        )
                        AchievementChip(
                            label = "75%+ Accuracy",
                            unlocked = avgAccuracy >= 75.0 && attempts.isNotEmpty(),
                            icon = Icons.Filled.EmojiEvents
                        )
                    }
                }
            }
        }

        // 5. Recent Mock Test Scores
        item {
            SectionHeader(
                title = "Mock Test Scores",
                subtitle = "${attempts.size} completed attempts"
            )
        }
        if (attempts.isEmpty()) {
            item {
                Text(
                    text = "Your submitted mock test scores will appear here.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            items(attempts.take(6), key = { it.id }) { att ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = att.testTitle, style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = "Correct ${att.correctCount} • Wrong ${att.wrongCount} • Focus: ${att.weakSubject}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = String.format(Locale.US, "%.2f / %.0f", att.score, att.maxScore),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "${att.accuracyPercent.roundToInt()}% acc",
                                style = MaterialTheme.typography.labelMedium,
                                color = EmeraldSuccess
                            )
                        }
                    }
                }
            }
        }

        // 6. Bookmarked Questions
        item {
            SectionHeader(
                title = "Bookmarked Questions",
                subtitle = "${bookmarks.size} saved for revision"
            )
        }
        if (bookmarks.isEmpty()) {
            item {
                Text(
                    text = "Tap the bookmark icon on PYQs or Mock Review questions to save them here.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            items(bookmarks, key = { it.id }) { bm ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                AcademyPillBadge(bm.subject)
                                AcademyPillBadge(
                                    text = bm.examName,
                                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                            }
                            IconButton(
                                onClick = {
                                    onRemoveBookmark(
                                        QuestionItem(
                                            id = bm.questionId,
                                            subject = bm.subject,
                                            examName = bm.examName,
                                            questionText = bm.questionText,
                                            options = bm.options,
                                            correctIndex = bm.correctIndex,
                                            explanation = bm.explanation
                                        )
                                    )
                                },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("remove_bm_${bm.id}")
                            ) {
                                Icon(Icons.Filled.DeleteOutline, contentDescription = "Remove bookmark")
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(text = bm.questionText, style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(4.dp))
                        val answerText = bm.options.getOrElse(bm.correctIndex.toInt()) { "" }
                        Text(
                            text = "Answer: $answerText",
                            style = MaterialTheme.typography.labelLarge,
                            color = EmeraldSuccess
                        )
                        Text(
                            text = bm.explanation,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }

    if (showEditDialog) {
        var selectedExam by remember { mutableStateOf(profile?.targetExam ?: CurriculumCatalog.examNames.first()) }
        var hoursSlider by remember { mutableFloatStateOf((profile?.dailyTargetHours ?: 4L).toFloat()) }
        var dropdownExpanded by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("Update Study Target") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    ExposedDropdownMenuBox(
                        expanded = dropdownExpanded,
                        onExpandedChange = { dropdownExpanded = !dropdownExpanded }
                    ) {
                        OutlinedTextField(
                            value = selectedExam,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Target Examination") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = dropdownExpanded) },
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = dropdownExpanded,
                            onDismissRequest = { dropdownExpanded = false }
                        ) {
                            CurriculumCatalog.examNames.forEach { examName ->
                                DropdownMenuItem(
                                    text = { Text(examName) },
                                    onClick = {
                                        selectedExam = examName
                                        dropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Text(
                        text = "Daily Study Hours: ${hoursSlider.roundToInt()} hrs/day",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Slider(
                        value = hoursSlider,
                        onValueChange = { hoursSlider = it },
                        valueRange = 1f..14f,
                        steps = 12
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateTarget(selectedExam, hoursSlider.roundToInt())
                        showEditDialog = false
                    },
                    modifier = Modifier.testTag("save_target_btn")
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun StatTile(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun AchievementChip(
    label: String,
    unlocked: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    AcademyPillBadge(
        text = if (unlocked) "$label ✓" else "$label (Locked)",
        containerColor = if (unlocked) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
        contentColor = if (unlocked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        icon = icon
    )
}
