package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.CurriculumCatalog
import com.example.model.ExamCatalogItem
import com.example.model.MockTestItem
import com.example.model.UserProfile
import com.example.ui.components.AcademyPillBadge
import com.example.ui.components.SectionHeader
import kotlin.math.roundToInt

private enum class AdminSection(val label: String) {
    EXAMS("Exams"),
    MATERIALS("Materials"),
    MOCKS("Mock Tests"),
    MCQS("MCQs"),
    AFFAIRS("Current Affairs"),
    NOTICES("Notices"),
    USERS("Users")
}

@Composable
fun AdminScreen(
    isAdmin: Boolean,
    users: List<UserProfile>,
    exams: List<ExamCatalogItem>,
    mockTests: List<MockTestItem>,
    onAddExam: (String, String, String, String, Double, Double, String) -> Unit,
    onAddStudyMaterial: (String, String, String, String, String, String, List<String>, Int, String) -> Unit,
    onAddMockTest: (String, String, String, Int, Double, Double, String) -> Unit,
    onAddQuestion: (String, String, String, String, List<String>, Int, String, Int, Boolean) -> Unit,
    onPublishCurrentAffair: (String, String, String, String, String, String, String, String, List<String>, Int, String) -> Unit,
    onPublishNotification: (String, String, String, String, String, String, String, String, String) -> Unit
) {
    if (!isAdmin) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            color = MaterialTheme.colorScheme.errorContainer,
            shape = MaterialTheme.shapes.large
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Administrator Access Required",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Only verified GovtExam Academy administrators can modify exams, questions, study materials, or official notices.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }
        }
        return
    }

    var activeSection by rememberSaveable { mutableStateOf(AdminSection.EXAMS) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(
                title = "Admin Management Console",
                subtitle = "${exams.size} exams • ${mockTests.size} mocks • ${users.size} registered learners"
            )
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(AdminSection.entries) { section ->
                    FilterChip(
                        selected = activeSection == section,
                        onClick = { activeSection = section },
                        label = { Text(section.label) },
                        modifier = Modifier.testTag("admin_tab_${section.name}")
                    )
                }
            }
        }

        when (activeSection) {
            AdminSection.EXAMS -> item { AdminExamForm(onAddExam) }
            AdminSection.MATERIALS -> item { AdminMaterialForm(onAddStudyMaterial) }
            AdminSection.MOCKS -> item { AdminMockTestForm(onAddMockTest) }
            AdminSection.MCQS -> item { AdminMcqForm(mockTests, onAddQuestion) }
            AdminSection.AFFAIRS -> item { AdminCurrentAffairForm(onPublishCurrentAffair) }
            AdminSection.NOTICES -> item { AdminNotificationForm(onPublishNotification) }
            AdminSection.USERS -> {
                item {
                    SectionHeader(
                        title = "Student Performance Overview",
                        subtitle = "${users.size} synced student profiles"
                    )
                }
                items(users, key = { it.id.ifBlank { it.userId } }) { student ->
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
                                Text(text = student.displayName, style = MaterialTheme.typography.titleSmall)
                                AcademyPillBadge(student.role.uppercase())
                            }
                            Text(
                                text = student.email,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Target: ${student.targetExam} • Tests: ${student.totalTestsTaken} • Lessons: ${student.totalLessonsCompleted} • Avg Accuracy: ${student.averageAccuracy.roundToInt()}%",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminExamForm(
    onAddExam: (String, String, String, String, Double, Double, String) -> Unit
) {
    var title by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf("UPSC Civil Services") }
    var body by rememberSaveable { mutableStateOf("") }
    var stages by rememberSaveable { mutableStateOf("Prelims, Mains, Interview") }
    var pos by rememberSaveable { mutableStateOf("2.0") }
    var neg by rememberSaveable { mutableStateOf("0.66") }
    var url by rememberSaveable { mutableStateOf("https://upsc.gov.in") }

    Card(
        modifier = Modifier.fillMaxWidth(),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Add Government Examination", style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Exam Title") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = body, onValueChange = { body = it }, label = { Text("Conducting Body") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = stages, onValueChange = { stages = it }, label = { Text("Exam Stages") }, modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = pos, onValueChange = { pos = it }, label = { Text("+ Marks") }, modifier = Modifier.weight(1f))
                OutlinedTextField(value = neg, onValueChange = { neg = it }, label = { Text("- Marks") }, modifier = Modifier.weight(1f))
            }
            OutlinedTextField(value = url, onValueChange = { url = it }, label = { Text("Official HTTPS Portal URL") }, modifier = Modifier.fillMaxWidth())
            Button(
                onClick = {
                    if (title.isNotBlank() && body.isNotBlank()) {
                        onAddExam(
                            title,
                            category,
                            body,
                            stages,
                            pos.toDoubleOrNull() ?: 2.0,
                            neg.toDoubleOrNull() ?: 0.5,
                            url
                        )
                        title = ""
                        body = ""
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("admin_submit_exam")
            ) {
                Text("Publish Examination")
            }
        }
    }
}

@Composable
private fun AdminMaterialForm(
    onAddMaterial: (String, String, String, String, String, String, List<String>, Int, String) -> Unit
) {
    var subject by rememberSaveable { mutableStateOf(CurriculumCatalog.allSubjects.first()) }
    var chapter by rememberSaveable { mutableStateOf("") }
    var summary by rememberSaveable { mutableStateOf("") }
    var notes by rememberSaveable { mutableStateOf("") }
    var example by rememberSaveable { mutableStateOf("") }
    var question by rememberSaveable { mutableStateOf("") }
    var optA by rememberSaveable { mutableStateOf("") }
    var optB by rememberSaveable { mutableStateOf("") }
    var optC by rememberSaveable { mutableStateOf("") }
    var optD by rememberSaveable { mutableStateOf("") }
    var correctIdx by rememberSaveable { mutableIntStateOf(0) }
    var explanation by rememberSaveable { mutableStateOf("") }

    Card(
        modifier = Modifier.fillMaxWidth(),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Publish Study Material Chapter", style = MaterialTheme.typography.titleMedium)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(CurriculumCatalog.allSubjects) { subj ->
                    FilterChip(selected = subject == subj, onClick = { subject = subj }, label = { Text(subj) })
                }
            }
            OutlinedTextField(value = chapter, onValueChange = { chapter = it }, label = { Text("Chapter Title") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = summary, onValueChange = { summary = it }, label = { Text("Short Summary") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Detailed Key Notes") }, modifier = Modifier.fillMaxWidth(), minLines = 3)
            OutlinedTextField(value = example, onValueChange = { example = it }, label = { Text("Worked Example") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = question, onValueChange = { question = it }, label = { Text("Practice Question") }, modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = optA, onValueChange = { optA = it }, label = { Text("Option A") }, modifier = Modifier.weight(1f))
                OutlinedTextField(value = optB, onValueChange = { optB = it }, label = { Text("Option B") }, modifier = Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = optC, onValueChange = { optC = it }, label = { Text("Option C") }, modifier = Modifier.weight(1f))
                OutlinedTextField(value = optD, onValueChange = { optD = it }, label = { Text("Option D") }, modifier = Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("A", "B", "C", "D").forEachIndexed { idx, lbl ->
                    FilterChip(selected = correctIdx == idx, onClick = { correctIdx = idx }, label = { Text("Ans: $lbl") })
                }
            }
            OutlinedTextField(value = explanation, onValueChange = { explanation = it }, label = { Text("Explanation") }, modifier = Modifier.fillMaxWidth())
            Button(
                onClick = {
                    if (chapter.isNotBlank() && notes.isNotBlank() && question.isNotBlank()) {
                        onAddMaterial(
                            subject, chapter, summary.ifBlank { chapter }, notes,
                            example.ifBlank { "Refer notes above." }, question,
                            listOf(optA, optB, optC, optD), correctIdx, explanation
                        )
                        chapter = ""
                        summary = ""
                        notes = ""
                        question = ""
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("admin_submit_material")
            ) {
                Text("Upload Study Material")
            }
        }
    }
}

@Composable
private fun AdminMockTestForm(
    onAddMockTest: (String, String, String, Int, Double, Double, String) -> Unit
) {
    var title by rememberSaveable { mutableStateOf("") }
    var examName by rememberSaveable { mutableStateOf(CurriculumCatalog.examNames.first()) }
    var category by rememberSaveable { mutableStateOf("UPSC Civil Services") }
    var duration by rememberSaveable { mutableStateOf("15") }
    var pos by rememberSaveable { mutableStateOf("2.0") }
    var neg by rememberSaveable { mutableStateOf("0.66") }
    var desc by rememberSaveable { mutableStateOf("") }

    Card(
        modifier = Modifier.fillMaxWidth(),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Create Online Mock Test", style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Mock Test Title") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = examName, onValueChange = { examName = it }, label = { Text("Exam Name") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category") }, modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = duration, onValueChange = { duration = it }, label = { Text("Mins") }, modifier = Modifier.weight(1f))
                OutlinedTextField(value = pos, onValueChange = { pos = it }, label = { Text("+ Marks") }, modifier = Modifier.weight(1f))
                OutlinedTextField(value = neg, onValueChange = { neg = it }, label = { Text("- Marks") }, modifier = Modifier.weight(1f))
            }
            OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth())
            Button(
                onClick = {
                    if (title.isNotBlank() && desc.isNotBlank()) {
                        onAddMockTest(
                            title, examName, category,
                            duration.toIntOrNull() ?: 15,
                            pos.toDoubleOrNull() ?: 2.0,
                            neg.toDoubleOrNull() ?: 0.5,
                            desc
                        )
                        title = ""
                        desc = ""
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("admin_submit_mock")
            ) {
                Text("Create Mock Test")
            }
        }
    }
}

@Composable
private fun AdminMcqForm(
    mockTests: List<MockTestItem>,
    onAddQuestion: (String, String, String, String, List<String>, Int, String, Int, Boolean) -> Unit
) {
    var testId by rememberSaveable { mutableStateOf(mockTests.firstOrNull()?.id ?: "mock_upsc_gs") }
    var subject by rememberSaveable { mutableStateOf("Indian Polity") }
    var examName by rememberSaveable { mutableStateOf("UPSC Civil Services") }
    var qText by rememberSaveable { mutableStateOf("") }
    var optA by rememberSaveable { mutableStateOf("") }
    var optB by rememberSaveable { mutableStateOf("") }
    var optC by rememberSaveable { mutableStateOf("") }
    var optD by rememberSaveable { mutableStateOf("") }
    var correctIdx by rememberSaveable { mutableIntStateOf(0) }
    var explanation by rememberSaveable { mutableStateOf("") }
    var year by rememberSaveable { mutableStateOf("2024") }
    var pyq by rememberSaveable { mutableStateOf(true) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Add MCQ / PYQ Question", style = MaterialTheme.typography.titleMedium)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(mockTests) { mt ->
                    FilterChip(selected = testId == mt.id, onClick = { testId = mt.id }, label = { Text(mt.title.take(20)) })
                }
            }
            OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("Subject") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = examName, onValueChange = { examName = it }, label = { Text("Exam Name") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = qText, onValueChange = { qText = it }, label = { Text("Question Stem") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = optA, onValueChange = { optA = it }, label = { Text("Option A") }, modifier = Modifier.weight(1f))
                OutlinedTextField(value = optB, onValueChange = { optB = it }, label = { Text("Option B") }, modifier = Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = optC, onValueChange = { optC = it }, label = { Text("Option C") }, modifier = Modifier.weight(1f))
                OutlinedTextField(value = optD, onValueChange = { optD = it }, label = { Text("Option D") }, modifier = Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("A", "B", "C", "D").forEachIndexed { idx, lbl ->
                    FilterChip(selected = correctIdx == idx, onClick = { correctIdx = idx }, label = { Text("Ans: $lbl") })
                }
            }
            OutlinedTextField(value = explanation, onValueChange = { explanation = it }, label = { Text("Detailed Explanation") }, modifier = Modifier.fillMaxWidth())
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(value = year, onValueChange = { year = it }, label = { Text("Year") }, modifier = Modifier.weight(1f))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = pyq, onCheckedChange = { pyq = it })
                    Text("Include in PYQs")
                }
            }
            Button(
                onClick = {
                    if (qText.isNotBlank() && explanation.isNotBlank()) {
                        onAddQuestion(
                            testId, subject, examName, qText,
                            listOf(optA, optB, optC, optD), correctIdx,
                            explanation, year.toIntOrNull() ?: 2024, pyq
                        )
                        qText = ""
                        explanation = ""
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("admin_submit_mcq")
            ) {
                Text("Save Question to Bank")
            }
        }
    }
}

@Composable
private fun AdminCurrentAffairForm(
    onPublish: (String, String, String, String, String, String, String, String, List<String>, Int, String) -> Unit
) {
    var title by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf("National News") }
    var summary by rememberSaveable { mutableStateOf("") }
    var keyPoints by rememberSaveable { mutableStateOf("") }
    var pubDate by rememberSaveable { mutableStateOf("2026-11-26") }
    var sourceName by rememberSaveable { mutableStateOf("Press Information Bureau (PIB)") }
    var sourceUrl by rememberSaveable { mutableStateOf("https://pib.gov.in") }
    var quizQ by rememberSaveable { mutableStateOf("") }
    var optA by rememberSaveable { mutableStateOf("") }
    var optB by rememberSaveable { mutableStateOf("") }
    var optC by rememberSaveable { mutableStateOf("") }
    var optD by rememberSaveable { mutableStateOf("") }
    var correctIdx by rememberSaveable { mutableIntStateOf(0) }
    var quizExp by rememberSaveable { mutableStateOf("") }

    Card(
        modifier = Modifier.fillMaxWidth(),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Publish Current Affairs Digest", style = MaterialTheme.typography.titleMedium)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(CurriculumCatalog.currentAffairsCategories.drop(1)) { cat ->
                    FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat) })
                }
            }
            OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Headline") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = summary, onValueChange = { summary = it }, label = { Text("Summary") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = keyPoints, onValueChange = { keyPoints = it }, label = { Text("Exam Key Points") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = pubDate, onValueChange = { pubDate = it }, label = { Text("Date") }, modifier = Modifier.weight(1f))
                OutlinedTextField(value = sourceName, onValueChange = { sourceName = it }, label = { Text("Source") }, modifier = Modifier.weight(1f))
            }
            OutlinedTextField(value = sourceUrl, onValueChange = { sourceUrl = it }, label = { Text("Verified Source HTTPS URL") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = quizQ, onValueChange = { quizQ = it }, label = { Text("Associated Quiz Question") }, modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = optA, onValueChange = { optA = it }, label = { Text("Opt A") }, modifier = Modifier.weight(1f))
                OutlinedTextField(value = optB, onValueChange = { optB = it }, label = { Text("Opt B") }, modifier = Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = optC, onValueChange = { optC = it }, label = { Text("Opt C") }, modifier = Modifier.weight(1f))
                OutlinedTextField(value = optD, onValueChange = { optD = it }, label = { Text("Opt D") }, modifier = Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("A", "B", "C", "D").forEachIndexed { idx, lbl ->
                    FilterChip(selected = correctIdx == idx, onClick = { correctIdx = idx }, label = { Text("Ans: $lbl") })
                }
            }
            OutlinedTextField(value = quizExp, onValueChange = { quizExp = it }, label = { Text("Quiz Explanation") }, modifier = Modifier.fillMaxWidth())
            Button(
                onClick = {
                    if (title.isNotBlank() && summary.isNotBlank() && quizQ.isNotBlank()) {
                        onPublish(
                            title, category, summary, keyPoints.ifBlank { summary },
                            pubDate, sourceName, sourceUrl, quizQ,
                            listOf(optA, optB, optC, optD), correctIdx, quizExp
                        )
                        title = ""
                        summary = ""
                        quizQ = ""
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("admin_submit_ca")
            ) {
                Text("Publish Current Affair")
            }
        }
    }
}

@Composable
private fun AdminNotificationForm(
    onPublish: (String, String, String, String, String, String, String, String, String) -> Unit
) {
    var title by rememberSaveable { mutableStateOf("") }
    var org by rememberSaveable { mutableStateOf("") }
    var examName by rememberSaveable { mutableStateOf(CurriculumCatalog.examNames.first()) }
    var category by rememberSaveable { mutableStateOf("Recruitment") }
    var status by rememberSaveable { mutableStateOf("Official Notice Live") }
    var appStart by rememberSaveable { mutableStateOf("") }
    var appEnd by rememberSaveable { mutableStateOf("") }
    var examDate by rememberSaveable { mutableStateOf("") }
    var officialUrl by rememberSaveable { mutableStateOf("https://upsc.gov.in") }

    Card(
        modifier = Modifier.fillMaxWidth(),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Publish Official Job / Exam Notification", style = MaterialTheme.typography.titleMedium)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(CurriculumCatalog.notificationCategories.drop(1)) { cat ->
                    FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat) })
                }
            }
            OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Notification Title") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = org, onValueChange = { org = it }, label = { Text("Conducting Organization") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = examName, onValueChange = { examName = it }, label = { Text("Exam Name") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = status, onValueChange = { status = it }, label = { Text("Status") }, modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = appStart, onValueChange = { appStart = it }, label = { Text("Start Date") }, modifier = Modifier.weight(1f))
                OutlinedTextField(value = appEnd, onValueChange = { appEnd = it }, label = { Text("End Date") }, modifier = Modifier.weight(1f))
            }
            OutlinedTextField(value = examDate, onValueChange = { examDate = it }, label = { Text("Exam Date / Reference") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = officialUrl, onValueChange = { officialUrl = it }, label = { Text("Official Government HTTPS URL") }, modifier = Modifier.fillMaxWidth())
            Button(
                onClick = {
                    if (title.isNotBlank() && org.isNotBlank()) {
                        onPublish(
                            title, org, examName, category, status,
                            appStart.ifBlank { "See Official Notice" },
                            appEnd.ifBlank { "See Official Notice" },
                            examDate.ifBlank { "See Official Notice" },
                            officialUrl
                        )
                        title = ""
                        org = ""
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("admin_submit_notif")
            ) {
                Text("Publish Notification")
            }
        }
    }
}
