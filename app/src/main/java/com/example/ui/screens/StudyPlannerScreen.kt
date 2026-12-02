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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.CurriculumCatalog
import com.example.model.StudyTask
import com.example.model.TestAttempt
import com.example.model.UserProfile
import com.example.ui.components.AcademyPillBadge
import com.example.ui.components.SectionHeader

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudyPlannerScreen(
    profile: UserProfile?,
    tasks: List<StudyTask>,
    attempts: List<TestAttempt>,
    onUpdateTarget: (String, Int) -> Unit,
    onAddTask: (title: String, subject: String, examName: String, dayOfWeek: String, durationMinutes: Int, priority: String) -> Unit,
    onToggleTask: (StudyTask) -> Unit,
    onDeleteTask: (String) -> Unit,
    onAskAiForPlan: (String) -> Unit
) {
    val days = listOf("All", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    var selectedDay by rememberSaveable { mutableStateOf("All") }
    var showAddDialog by remember { mutableStateOf(false) }

    val weakSubjects = remember(attempts) {
        if (attempts.isEmpty()) {
            listOf("Indian Polity", "Indian Economy")
        } else {
            attempts.groupBy { it.weakSubject }
                .entries
                .sortedByDescending { it.value.size }
                .map { it.key }
                .take(3)
        }
    }

    val filteredTasks = remember(tasks, selectedDay) {
        if (selectedDay == "All") tasks else tasks.filter { it.dayOfWeek == selectedDay }
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                modifier = Modifier.testTag("add_study_task_fab")
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Add study schedule task")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Target: ${profile?.targetExam ?: "UPSC Civil Services"}",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "Daily Commitment: ${profile?.dailyTargetHours ?: 4} hours/day • ${tasks.count { it.completed }}/${tasks.size} tasks completed",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    val weak = weakSubjects.joinToString(", ")
                                    onAskAiForPlan(
                                        "Create a personalized weekly revision schedule for ${profile?.targetExam ?: "UPSC"} " +
                                            "with ${profile?.dailyTargetHours ?: 4} hours/day, prioritizing weak areas: $weak."
                                    )
                                },
                                modifier = Modifier.testTag("planner_ai_schedule_btn")
                            ) {
                                Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("AI Revision Plan")
                            }
                            OutlinedButton(
                                onClick = {
                                    val nextHours = ((profile?.dailyTargetHours ?: 4L).toInt() % 10) + 2
                                    onUpdateTarget(profile?.targetExam ?: "UPSC Civil Services", nextHours)
                                },
                                modifier = Modifier.testTag("planner_cycle_hours_btn")
                            ) {
                                Text("Adjust Hours")
                            }
                        }
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SectionHeader(
                            title = "Weak Subjects & Revision Picks",
                            subtitle = "Derived from your mock test accuracy"
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(weakSubjects) { subject ->
                                AcademyPillBadge(
                                    text = "Revise: $subject",
                                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                            }
                        }
                        Text(
                            text = "Recommendation: Dedicate 45 mins daily to solving 15 PYQs in ${weakSubjects.firstOrNull() ?: "General Studies"} before starting new chapters.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item {
                SectionHeader(title = "Weekly Study Schedule", subtitle = "Tap + to add tasks by day")
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(days) { day ->
                        FilterChip(
                            selected = selectedDay == day,
                            onClick = { selectedDay = day },
                            label = { Text(day) },
                            modifier = Modifier.testTag("planner_day_$day")
                        )
                    }
                }
            }

            if (filteredTasks.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "No study tasks scheduled for $selectedDay yet. Tap '+' to plan a focused study block.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                items(filteredTasks, key = { it.id }) { task ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = task.completed,
                                onCheckedChange = { onToggleTask(task) },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("task_check_${task.id}")
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = task.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    textDecoration = if (task.completed) TextDecoration.LineThrough else null
                                )
                                Text(
                                    text = "${task.dayOfWeek} • ${task.subject} • ${task.durationMinutes} min • ${task.priority}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(
                                onClick = { onDeleteTask(task.id) },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("task_delete_${task.id}")
                            ) {
                                Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete study task")
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(64.dp)) }
        }
    }

    if (showAddDialog) {
        var title by remember { mutableStateOf("") }
        var selectedSubject by remember { mutableStateOf(CurriculumCatalog.allSubjects.first()) }
        var selectedDayOption by remember { mutableStateOf(if (selectedDay == "All") "Mon" else selectedDay) }
        var durationMin by remember { mutableIntStateOf(60) }
        var priority by remember { mutableStateOf("High") }
        var subjectMenu by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Add Weekly Study Block") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Topic / Chapter Goal") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("new_task_title_input")
                    )

                    ExposedDropdownMenuBox(
                        expanded = subjectMenu,
                        onExpandedChange = { subjectMenu = !subjectMenu }
                    ) {
                        OutlinedTextField(
                            value = selectedSubject,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Subject") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = subjectMenu) },
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = subjectMenu,
                            onDismissRequest = { subjectMenu = false }
                        ) {
                            CurriculumCatalog.allSubjects.forEach { subj ->
                                DropdownMenuItem(
                                    text = { Text(subj) },
                                    onClick = {
                                        selectedSubject = subj
                                        subjectMenu = false
                                    }
                                )
                            }
                        }
                    }

                    Text("Day of Week", style = MaterialTheme.typography.labelLarge)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")) { d ->
                            FilterChip(
                                selected = selectedDayOption == d,
                                onClick = { selectedDayOption = d },
                                label = { Text(d) }
                            )
                        }
                    }

                    Text("Duration & Priority", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(30, 60, 90, 120).forEach { mins ->
                            FilterChip(
                                selected = durationMin == mins,
                                onClick = { durationMin = mins },
                                label = { Text("${mins}m") }
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("High", "Medium", "Low").forEach { p ->
                            FilterChip(
                                selected = priority == p,
                                onClick = { priority = p },
                                label = { Text(p) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAddTask(
                            title.ifBlank { "$selectedSubject Revision" },
                            selectedSubject,
                            profile?.targetExam ?: "UPSC Civil Services",
                            selectedDayOption,
                            durationMin,
                            priority
                        )
                        showAddDialog = false
                    },
                    modifier = Modifier.testTag("confirm_add_task_btn")
                ) {
                    Text("Add Task")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Cancel") }
            }
        )
    }
}
