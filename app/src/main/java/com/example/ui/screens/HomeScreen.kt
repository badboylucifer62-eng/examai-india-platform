package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import com.example.R
import com.example.data.CurriculumCatalog
import com.example.model.CurrentAffairsItem
import com.example.model.ExamCatalogItem
import com.example.model.MockTestItem
import com.example.model.NotificationItem
import com.example.model.QuestionItem
import com.example.model.StudyMaterialItem
import com.example.model.UserProfile
import com.example.ui.components.AcademyPillBadge
import com.example.ui.components.InteractiveMcqCard
import com.example.ui.components.OfficialSourceRow
import com.example.ui.components.SectionHeader
import com.example.ui.components.openExternalUrl

@Composable
fun HomeScreen(
    profile: UserProfile?,
    exams: List<ExamCatalogItem>,
    materials: List<StudyMaterialItem>,
    mockTests: List<MockTestItem>,
    questions: List<QuestionItem>,
    currentAffairs: List<CurrentAffairsItem>,
    notifications: List<NotificationItem>,
    isAdmin: Boolean,
    onNavigateToStudy: (String?) -> Unit,
    onNavigateToMocks: () -> Unit,
    onStartMockTest: (MockTestItem) -> Unit,
    onNavigateToTutor: (String?) -> Unit,
    onNavigateToCurrentAffairs: () -> Unit,
    onNavigateToPyq: () -> Unit,
    onNavigateToPlanner: () -> Unit,
    onNavigateToNotifications: () -> Unit,
    onNavigateToAdmin: () -> Unit
) {
    val context = LocalContext.current
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var dailyQuizSelected by rememberSaveable { mutableStateOf<Int?>(null) }

    val query = searchQuery.trim()
    val filteredExams = remember(exams, query) {
        if (query.isBlank()) exams
        else exams.filter {
            it.title.contains(query, ignoreCase = true) ||
                it.category.contains(query, ignoreCase = true) ||
                it.conductingBody.contains(query, ignoreCase = true)
        }
    }
    val filteredMaterials = remember(materials, query) {
        if (query.isBlank()) materials
        else materials.filter {
            it.subject.contains(query, ignoreCase = true) ||
                it.chapterTitle.contains(query, ignoreCase = true)
        }
    }
    val dailyQuestion = remember(questions) { questions.firstOrNull() }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // 1. Executive Hero Banner
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_academy),
                        contentDescription = "GovtExam Academy banner",
                        modifier = Modifier
                            .matchParentSize(),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        Color(0xF0081838),
                                        Color(0xCC0D254F),
                                        Color(0x881E3A8A)
                                    )
                                )
                            )
                            .drawBehind {
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = listOf(Color(0x3DFBBF24), Color.Transparent),
                                        center = Offset(size.width * 0.92f, size.height * 0.12f),
                                        radius = size.width * 0.45f
                                    ),
                                    radius = size.width * 0.45f,
                                    center = Offset(size.width * 0.92f, size.height * 0.12f)
                                )
                            }
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AcademyPillBadge(
                                text = profile?.targetExam ?: "UPSC Civil Services",
                                containerColor = Color(0xFFF59E0B),
                                contentColor = Color(0xFF1E1B4B)
                            )
                            AcademyPillBadge(
                                text = "${profile?.streakDays ?: 1}d streak",
                                containerColor = Color.White.copy(alpha = 0.2f),
                                contentColor = Color.White,
                                icon = Icons.Filled.LocalFireDepartment
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = "Welcome, ${profile?.displayName?.substringBefore(" ") ?: "Aspirant"}",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "Stay exam-ready with daily mocks, structured notes & Gemini AI tutoring.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.86f)
                        )
                        Spacer(Modifier.height(12.dp))

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color.White.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                HeroStatItem("Daily Goal", "${profile?.dailyTargetHours ?: 4} hrs")
                                HeroStatItem("Mocks Done", "${profile?.totalTestsTaken ?: 0}")
                                HeroStatItem("Accuracy", "${(profile?.averageAccuracy ?: 0.0).roundToInt()}%")
                            }
                        }

                        Spacer(Modifier.height(14.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = onNavigateToMocks,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("hero_start_mock_btn"),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFFF59E0B),
                                    contentColor = Color(0xFF0F172A)
                                )
                            ) {
                                Text("Take Mock Test", fontWeight = FontWeight.Bold)
                            }
                            Surface(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onNavigateToTutor(null) }
                                    .testTag("hero_ai_tutor_btn"),
                                color = Color.White.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.AutoAwesome,
                                        contentDescription = null,
                                        tint = Color(0xFFFBBF24),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = "AI Tutor",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 2. Elevated Search Bar
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                shadowElevation = 2.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_search_input"),
                    placeholder = { Text("Search UPSC, SSC, Banking, Polity, PYQs...") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Search exams") },
                    trailingIcon = {
                        if (searchQuery.isNotBlank()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Filled.Close, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent
                    )
                )
            }
        }

        // 3. Quick Module Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(title = "Preparation Hub", subtitle = "Jump directly into any module")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickHubTile(
                        title = "Current Affairs",
                        subtitle = "Digest",
                        icon = Icons.Filled.Newspaper,
                        accentBg = MaterialTheme.colorScheme.secondaryContainer,
                        accentFg = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.weight(1f),
                        testTag = "hub_current_affairs",
                        onClick = onNavigateToCurrentAffairs
                    )
                    QuickHubTile(
                        title = "PYQ Papers",
                        subtitle = "Archives",
                        icon = Icons.Filled.Description,
                        accentBg = MaterialTheme.colorScheme.primaryContainer,
                        accentFg = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f),
                        testTag = "hub_pyqs",
                        onClick = onNavigateToPyq
                    )
                    QuickHubTile(
                        title = "Study Planner",
                        subtitle = "Schedule",
                        icon = Icons.Filled.CalendarMonth,
                        accentBg = Color(0xFFDCFCE7),
                        accentFg = Color(0xFF15803D),
                        modifier = Modifier.weight(1f),
                        testTag = "hub_planner",
                        onClick = onNavigateToPlanner
                    )
                    QuickHubTile(
                        title = "Notices",
                        subtitle = "Live Alerts",
                        icon = Icons.Filled.Campaign,
                        accentBg = MaterialTheme.colorScheme.tertiaryContainer,
                        accentFg = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.weight(1f),
                        testTag = "hub_notifications",
                        onClick = onNavigateToNotifications
                    )
                }
                if (isAdmin) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(onClick = onNavigateToAdmin)
                            .testTag("hub_admin_panel"),
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.AdminPanelSettings,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "Admin Management Console",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onTertiaryContainer
                                    )
                                    Text(
                                        text = "Manage exams, materials, MCQs, mock tests & notices",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.85f)
                                    )
                                }
                            }
                            Text(
                                text = "Open",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // 4. Popular Government Examinations
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    title = "Popular Government Exams",
                    subtitle = "${filteredExams.size} exam tracks with verified portals"
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(filteredExams, key = { it.id }) { exam ->
                        Card(
                            modifier = Modifier
                                .width(276.dp)
                                .clickable { onNavigateToMocks() }
                                .testTag("exam_card_${exam.id}"),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                AcademyPillBadge(text = exam.category)
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = exam.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = exam.conductingBody,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = exam.stages,
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = exam.negativeMarkingDesc,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.secondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(10.dp))
                                OfficialSourceRow(
                                    sourceLabel = "Official Portal",
                                    url = exam.officialUrl,
                                    onOpenUrl = { openExternalUrl(context, exam.officialUrl) }
                                )
                            }
                        }
                    }
                }
            }
        }

        // 5. Daily Quiz
        if (dailyQuestion != null) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(
                        title = "Daily Practice Quiz",
                        subtitle = "Quick 1-minute warm-up from PYQ bank",
                        actionLabel = "All Mocks",
                        onActionClick = onNavigateToMocks,
                        testTag = "home_daily_quiz_all"
                    )
                    InteractiveMcqCard(
                        questionText = dailyQuestion.questionText,
                        options = dailyQuestion.options,
                        correctIndex = dailyQuestion.correctIndex.toInt(),
                        explanation = dailyQuestion.explanation,
                        selectedIndex = dailyQuizSelected,
                        onSelectOption = { dailyQuizSelected = it },
                        subjectBadge = dailyQuestion.subject,
                        examBadge = dailyQuestion.examName,
                        onAskAiTutor = {
                            onNavigateToTutor("Explain this question simply: ${dailyQuestion.questionText}")
                        },
                        cardTag = "home_daily_quiz_card"
                    )
                }
            }
        }

        // 6. Daily Current Affairs Highlights
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    title = "Daily Current Affairs",
                    subtitle = "Verified digests with PIB, RBI & ISRO sources",
                    actionLabel = "View All",
                    onActionClick = onNavigateToCurrentAffairs,
                    testTag = "home_ca_view_all"
                )
                currentAffairs.take(2).forEach { item ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onNavigateToCurrentAffairs)
                            .testTag("home_ca_${item.id}"),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AcademyPillBadge(item.category)
                                Text(
                                    text = item.publishedDate,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(text = item.title, style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = item.summary,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Source: ${item.sourceName}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }

        // 7. Official Job Notifications & Exam Schedules
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    title = "Official Exam Portals & Dates",
                    subtitle = "Verify live recruitment notices, admit cards & keys",
                    actionLabel = "All Notices",
                    onActionClick = onNavigateToNotifications,
                    testTag = "home_notif_view_all"
                )
                notifications.take(3).forEach { notif ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                AcademyPillBadge(notif.category)
                                Text(
                                    text = notif.statusText,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(text = notif.title, style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = "${notif.organization} • ${notif.examDateText}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(8.dp))
                            OfficialSourceRow(
                                sourceLabel = "Verify on Official Website",
                                url = notif.officialUrl,
                                onOpenUrl = { openExternalUrl(context, notif.officialUrl) }
                            )
                        }
                    }
                }
            }
        }

        // 8. Free Study Materials (12 Subjects)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    title = "Free Study Materials",
                    subtitle = "${CurriculumCatalog.allSubjects.size} Subjects • ${filteredMaterials.size} Chapters",
                    actionLabel = "Explore",
                    onActionClick = { onNavigateToStudy(null) },
                    testTag = "home_study_view_all"
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(CurriculumCatalog.allSubjects) { subject ->
                        Surface(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onNavigateToStudy(subject) }
                                .testTag("home_subject_$subject"),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = subject,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }

        // 9. Quick Mock Tests Launcher
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    title = "Featured Online Mock Tests",
                    subtitle = "Timed CBT with negative marking",
                    actionLabel = "All Tests",
                    onActionClick = onNavigateToMocks,
                    testTag = "home_mocks_view_all"
                )
                mockTests.take(3).forEach { mock ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onStartMockTest(mock) }
                            .testTag("home_mock_${mock.id}"),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = mock.title, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "${mock.durationMinutes} min • +${mock.positiveMarks} / -${mock.negativeMarks}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Button(
                                onClick = { onStartMockTest(mock) },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("start_mock_btn_${mock.id}")
                            ) {
                                Icon(Icons.Filled.Quiz, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Start")
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun HeroStatItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = Color.White,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.78f)
        )
    }
}

@Composable
private fun QuickHubTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentBg: Color,
    accentFg: Color,
    modifier: Modifier = Modifier,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        tonalElevation = 2.dp,
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = accentBg
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accentFg,
                    modifier = Modifier
                        .padding(9.dp)
                        .size(20.dp)
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
