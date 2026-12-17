package com.insurewise.app.feature.book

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.insurewise.R
import com.insurewise.app.core.ads.AdsManager
import com.insurewise.app.core.design.EmptyStatePanel
import com.insurewise.app.core.design.InsureWiseCard
import com.insurewise.app.core.design.SemanticTone
import com.insurewise.app.core.design.StatusBadge

@Composable
fun BookIndexScreen(
    onOpenChapter: (Int) -> Unit,
    onOpenGlossary: () -> Unit,
    showAds: Boolean = false,
    personalizedAdsAllowed: Boolean = false,
    adsManager: AdsManager? = null,
    viewModel: LearnViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showBookmarksTab by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Car Insurance Guide", style = MaterialTheme.typography.headlineMedium)
                        Text(
                            text = "${state.completedCount} of ${state.chapters.size} chapters completed",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    OutlinedButton(
                        onClick = onOpenGlossary,
                        modifier = Modifier.testTag("book_open_glossary_button")
                    ) {
                        Text("Glossary")
                    }
                }
            }

            item {
                LinearProgressIndicator(
                    progress = {
                        if (state.chapters.isNotEmpty()) state.completedCount.toFloat() / state.chapters.size else 0f
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(999.dp))
                )
            }

            item {
                OutlinedTextField(
                    value = state.chapterSearchQuery,
                    onValueChange = viewModel::updateChapterSearch,
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                    label = { Text("Search chapters & topics") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("book_search_input")
                )
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !showBookmarksTab,
                        onClick = { showBookmarksTab = false },
                        label = { Text("All Chapters (${state.filteredChapters.size})") }
                    )
                    FilterChip(
                        selected = showBookmarksTab,
                        onClick = { showBookmarksTab = true },
                        label = { Text("Bookmarks (${state.bookmarks.size})") }
                    )
                    Button(
                        onClick = { onOpenChapter(state.lastReadChapterId) },
                        modifier = Modifier.testTag("book_resume_button")
                    ) {
                        Text("Resume Ch. ${state.lastReadChapterId}")
                    }
                }
            }

            if (showBookmarksTab) {
                if (state.bookmarks.isEmpty()) {
                    item {
                        EmptyStatePanel(
                            icon = Icons.Outlined.Bookmark,
                            title = "No Chapter Bookmarks Yet",
                            description = "Tap the bookmark icon next to any section inside a chapter to save it here."
                        )
                    }
                } else {
                    items(state.bookmarks, key = { it.id }, contentType = { "bookmark" }) { bm ->
                        InsureWiseCard(onClick = { onOpenChapter(bm.chapterId) }) {
                            Text("Chapter ${bm.chapterId}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                            Text(bm.sectionTitle, style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }
            } else {
                if (state.filteredChapters.isEmpty()) {
                    item {
                        EmptyStatePanel(
                            icon = Icons.AutoMirrored.Outlined.MenuBook,
                            title = "No Matching Chapters",
                            description = "Try a different keyword such as deductible, collision, claims, or renewal."
                        )
                    }
                } else {
                    items(state.filteredChapters, key = { it.id }, contentType = { "chapter" }) { chapter ->
                        val progress = state.progressByChapterId[chapter.id]
                        InsureWiseCard(
                            onClick = { onOpenChapter(chapter.id) },
                            modifier = Modifier.testTag("chapter_card_${chapter.id}")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${chapter.numberLabel} • ${chapter.estimatedMinutes} min read",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                when {
                                    progress?.isCompleted == true -> StatusBadge("Completed", SemanticTone.SUCCESS)
                                    (progress?.lastScrollPosition ?: 0) > 0 -> StatusBadge("In Progress", SemanticTone.INFO)
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(chapter.title, style = MaterialTheme.typography.titleLarge)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = chapter.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (progress != null && progress.quizScorePercent > 0) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Best quiz score: ${progress.quizScorePercent}%",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
