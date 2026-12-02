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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.CurriculumCatalog
import com.example.model.CurrentAffairsItem
import com.example.ui.components.AcademyPillBadge
import com.example.ui.components.InteractiveMcqCard
import com.example.ui.components.OfficialSourceRow
import com.example.ui.components.SectionHeader
import com.example.ui.components.openExternalUrl

@Composable
fun CurrentAffairsScreen(
    items: List<CurrentAffairsItem>,
    onAskAiTutor: (String) -> Unit
) {
    val context = LocalContext.current
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var selectedCategory by rememberSaveable { mutableStateOf("All") }
    val quizSelections = remember { mutableStateMapOf<String, Int>() }

    val filtered = remember(items, selectedCategory) {
        if (selectedCategory == "All") items
        else items.filter { it.category.equals(selectedCategory, ignoreCase = true) }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("News & Digests") },
                modifier = Modifier.testTag("ca_tab_news")
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("Current Affairs Quiz") },
                modifier = Modifier.testTag("ca_tab_quiz")
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SectionHeader(
                    title = if (selectedTab == 0) "Daily Current Affairs" else "Daily Current Affairs Quiz",
                    subtitle = "Verified national, banking, scheme & S&T updates"
                )
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(CurriculumCatalog.currentAffairsCategories) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat) },
                            modifier = Modifier.testTag("ca_cat_$cat")
                        )
                    }
                }
            }

            if (selectedTab == 0) {
                items(filtered, key = { it.id }) { article ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AcademyPillBadge(article.category)
                                Text(
                                    text = article.publishedDate,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(text = article.title, style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(6.dp))
                            Text(text = article.summary, style = MaterialTheme.typography.bodyMedium)
                            Spacer(Modifier.height(10.dp))
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow
                            ) {
                                Text(
                                    text = article.keyPoints,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            OfficialSourceRow(
                                sourceLabel = "Source: ${article.sourceName}",
                                url = article.sourceUrl,
                                onOpenUrl = { openExternalUrl(context, article.sourceUrl) }
                            )
                        }
                    }
                }
            } else {
                items(filtered, key = { "quiz_${it.id}" }) { article ->
                    InteractiveMcqCard(
                        questionText = article.quizQuestion,
                        options = article.quizOptions,
                        correctIndex = article.quizCorrectIndex.toInt(),
                        explanation = article.quizExplanation,
                        selectedIndex = quizSelections[article.id],
                        onSelectOption = { quizSelections[article.id] = it },
                        subjectBadge = article.category,
                        examBadge = article.publishedDate,
                        onAskAiTutor = {
                            onAskAiTutor("Explain the background of: ${article.title}")
                        },
                        cardTag = "ca_quiz_${article.id}"
                    )
                }
            }
        }
    }
}
