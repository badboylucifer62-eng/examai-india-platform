package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.core.PdfExporter
import com.example.data.CurriculumCatalog
import com.example.model.BookmarkedQuestion
import com.example.model.QuestionItem
import com.example.ui.components.InteractiveMcqCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.openExternalUrl

@Composable
fun PyqScreen(
    questions: List<QuestionItem>,
    bookmarks: List<BookmarkedQuestion>,
    onToggleBookmark: (QuestionItem) -> Unit,
    onAskAiTutor: (String) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    var selectedExam by rememberSaveable { mutableStateOf("All") }
    var selectedSubject by rememberSaveable { mutableStateOf("All") }
    val selectedAnswers = remember { mutableStateMapOf<String, Int>() }

    val pyqQuestions = remember(questions) { questions.filter { it.pyq } }
    val filtered = remember(pyqQuestions, selectedExam, selectedSubject) {
        pyqQuestions.filter { q ->
            (selectedExam == "All" || q.examName == selectedExam) &&
                (selectedSubject == "All" || q.subject == selectedSubject)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "Previous Year Papers",
                subtitle = "${filtered.size} PYQ questions with answer keys & explanations"
            )
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        if (filtered.isEmpty()) {
                            onShowMessage("No PYQ questions match current filters")
                        } else {
                            val title = if (selectedExam == "All") "All_Exams_PYQ" else selectedExam
                            PdfExporter.exportPyqSetAndOpen(context, title, filtered)
                                .onSuccess { onShowMessage("Exported $it") }
                                .onFailure { onShowMessage(it.localizedMessage ?: "PDF export failed") }
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("download_pyq_pdf_btn")
                ) {
                    Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Download PDF")
                }
                OutlinedButton(
                    onClick = { openExternalUrl(context, "https://upsc.gov.in/examinations/previous-question-papers") },
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("official_pyq_archive_btn")
                ) {
                    Text("UPSC Archive")
                }
            }
        }

        item {
            Text("Filter by Exam", style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedExam == "All",
                        onClick = { selectedExam = "All" },
                        label = { Text("All Exams") }
                    )
                }
                items(CurriculumCatalog.examNames) { exam ->
                    FilterChip(
                        selected = selectedExam == exam,
                        onClick = { selectedExam = exam },
                        label = { Text(exam) }
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Text("Filter by Subject", style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedSubject == "All",
                        onClick = { selectedSubject = "All" },
                        label = { Text("All Subjects") }
                    )
                }
                items(CurriculumCatalog.allSubjects) { subject ->
                    FilterChip(
                        selected = selectedSubject == subject,
                        onClick = { selectedSubject = subject },
                        label = { Text(subject) }
                    )
                }
            }
        }

        items(filtered, key = { it.id }) { q ->
            val isSaved = bookmarks.any { it.questionId == q.id }
            InteractiveMcqCard(
                questionText = q.questionText,
                options = q.options,
                correctIndex = q.correctIndex.toInt(),
                explanation = q.explanation,
                selectedIndex = selectedAnswers[q.id],
                onSelectOption = { selectedAnswers[q.id] = it },
                subjectBadge = q.subject,
                examBadge = "${q.examName} • ${q.year}",
                isBookmarked = isSaved,
                onToggleBookmark = { onToggleBookmark(q) },
                onAskAiTutor = {
                    onAskAiTutor("Give a detailed PYQ breakdown for: ${q.questionText}")
                },
                cardTag = "pyq_${q.id}"
            )
        }
    }
}
