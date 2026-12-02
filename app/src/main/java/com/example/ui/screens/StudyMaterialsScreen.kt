package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CurriculumCatalog
import com.example.model.LessonProgress
import com.example.model.StudyMaterialItem
import com.example.ui.components.AcademyPillBadge
import com.example.ui.components.InteractiveMcqCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.EmeraldSuccess

@Composable
fun StudyMaterialsScreen(
    materials: List<StudyMaterialItem>,
    lessonProgress: List<LessonProgress>,
    initialSubject: String? = null,
    onToggleLessonComplete: (StudyMaterialItem, Boolean) -> Unit,
    onOpenPyqs: () -> Unit,
    onOpenCurrentAffairs: () -> Unit,
    onAskAiTutor: (String) -> Unit
) {
    var selectedSubject by rememberSaveable(initialSubject) {
        mutableStateOf(initialSubject ?: "All")
    }
    var expandedChapterId by rememberSaveable { mutableStateOf<String?>(null) }
    val selectedQuizAnswers = remember { mutableStateMapOf<String, Int>() }
    val completedIds = remember(lessonProgress) {
        lessonProgress.filter { it.completed }.map { it.id }.toSet()
    }

    val filteredMaterials = remember(materials, selectedSubject) {
        if (selectedSubject == "All") materials
        else materials.filter { it.subject.equals(selectedSubject, ignoreCase = true) }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onOpenPyqs,
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("study_open_pyqs_btn")
                ) {
                    Icon(Icons.Filled.Description, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("PYQ Papers")
                }
                OutlinedButton(
                    onClick = onOpenCurrentAffairs,
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("study_open_ca_btn")
                ) {
                    Icon(Icons.Filled.Newspaper, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Current Affairs")
                }
            }
        }

        item {
            SectionHeader(
                title = "Study Materials",
                subtitle = "${CurriculumCatalog.allSubjects.size} core subjects • ${completedIds.size}/${materials.size} completed"
            )
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedSubject == "All",
                        onClick = { selectedSubject = "All" },
                        label = { Text("All Subjects") },
                        modifier = Modifier.testTag("subject_chip_All")
                    )
                }
                items(CurriculumCatalog.allSubjects) { subject ->
                    FilterChip(
                        selected = selectedSubject == subject,
                        onClick = { selectedSubject = subject },
                        label = { Text(subject) },
                        modifier = Modifier.testTag("subject_chip_$subject")
                    )
                }
            }
        }

        items(filteredMaterials, key = { it.id }) { chapter ->
            val isExpanded = expandedChapterId == chapter.id
            val isCompleted = chapter.id in completedIds

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("chapter_card_${chapter.id}"),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(
                    1.dp,
                    if (isCompleted) EmeraldSuccess.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outlineVariant
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                expandedChapterId = if (isExpanded) null else chapter.id
                            },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                AcademyPillBadge(chapter.subject)
                                if (isCompleted) {
                                    AcademyPillBadge(
                                        text = "Completed",
                                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                                        contentColor = EmeraldSuccess
                                    )
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(text = chapter.chapterTitle, style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = chapter.summary,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = if (isExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                            contentDescription = if (isExpanded) "Collapse chapter" else "Expand chapter"
                        )
                    }

                    AnimatedVisibility(visible = isExpanded) {
                        Column(
                            modifier = Modifier.padding(top = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = "Chapter Notes",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = chapter.keyNotes,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = "Worked Example",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = chapter.exampleProblem,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }

                            InteractiveMcqCard(
                                questionText = chapter.practiceQuestion,
                                options = chapter.practiceOptions,
                                correctIndex = chapter.practiceCorrectIndex.toInt(),
                                explanation = chapter.practiceExplanation,
                                selectedIndex = selectedQuizAnswers[chapter.id],
                                onSelectOption = { selectedQuizAnswers[chapter.id] = it },
                                subjectBadge = "Chapter Check",
                                onAskAiTutor = {
                                    onAskAiTutor("Explain '${chapter.chapterTitle}' in ${chapter.subject} in simple steps.")
                                },
                                cardTag = "chapter_mcq_${chapter.id}"
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { onToggleLessonComplete(chapter, !isCompleted) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .testTag("toggle_complete_${chapter.id}")
                                ) {
                                    Icon(
                                        imageVector = if (isCompleted) Icons.Filled.CheckCircle else Icons.Outlined.Circle,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(if (isCompleted) "Completed" else "Mark Lesson Complete")
                                }
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}
