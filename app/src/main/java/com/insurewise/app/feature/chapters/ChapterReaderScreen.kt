package com.insurewise.app.feature.chapters

import android.app.Activity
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.FormatListBulleted
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.insurewise.app.core.ads.AdsManager
import com.insurewise.app.core.ads.GamChapterStartAdSlot
import com.insurewise.app.core.design.InsureWiseCard
import com.insurewise.app.core.design.SemanticTone
import com.insurewise.app.core.design.StatusBadge
import com.insurewise.app.domain.model.BookChapter
import com.insurewise.app.feature.book.LearnViewModel
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChapterReaderScreen(
    initialChapterId: Int,
    onBack: () -> Unit,
    showAds: Boolean,
    personalizedAdsAllowed: Boolean = false,
    adsManager: AdsManager,
    viewModel: LearnViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val chapters = state.chapters
    val initialIndex = (initialChapterId - 1).coerceIn(0, (chapters.size - 1).coerceAtLeast(0))
    val pagerState = rememberPagerState(initialPage = initialIndex, pageCount = { chapters.size })
    val scope = rememberCoroutineScope()
    val activity = LocalContext.current as? Activity

    var showIndexSheet by remember { mutableStateOf(false) }
    var showSearchBar by remember { mutableStateOf(false) }
    var inChapterSearch by remember { mutableStateOf("") }

    val currentChapter = chapters[pagerState.currentPage]

    LaunchedEffect(showAds, personalizedAdsAllowed) {
        if (showAds) {
            adsManager.preloadChapterEndInterstitial(personalizedAdsAllowed)
        }
    }

    LaunchedEffect(pagerState.currentPage) {
        viewModel.saveReadingPosition(currentChapter.id, 0)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(currentChapter.numberLabel, style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = currentChapter.title,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("reader_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Book Index")
                    }
                },
                actions = {
                    IconButton(onClick = { showSearchBar = !showSearchBar }) {
                        Icon(Icons.Outlined.Search, contentDescription = "Search inside chapter")
                    }
                    TextButton(onClick = { viewModel.adjustTextScale(-0.1f) }) { Text("A-") }
                    TextButton(onClick = { viewModel.adjustTextScale(0.1f) }) { Text("A+") }
                    IconButton(
                        onClick = { showIndexSheet = true },
                        modifier = Modifier.testTag("reader_index_button")
                    ) {
                        Icon(Icons.AutoMirrored.Outlined.FormatListBulleted, contentDescription = "Chapter Index")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            LinearProgressIndicator(
                progress = { (pagerState.currentPage + 1).toFloat() / chapters.size },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
            )

            if (showSearchBar) {
                OutlinedTextField(
                    value = inChapterSearch,
                    onValueChange = { inChapterSearch = it },
                    label = { Text("Filter sections in ${currentChapter.numberLabel}") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f)
            ) { pageIndex ->
                val chapter = chapters[pageIndex]
                val chapterProgress = state.progressByChapterId[chapter.id]
                val bookmarkedTitles = state.bookmarks
                    .filter { it.chapterId == chapter.id }
                    .map { it.sectionTitle }
                    .toSet()

                ChapterPageContent(
                    chapter = chapter,
                    isCompleted = chapterProgress?.isCompleted == true,
                    savedScrollIndex = chapterProgress?.lastScrollPosition ?: 0,
                    textScale = state.readerTextScale,
                    searchFilter = inChapterSearch,
                    bookmarkedTitles = bookmarkedTitles,
                    showAds = showAds,
                    isCurrentPage = pageIndex == pagerState.currentPage,
                    personalizedAdsAllowed = personalizedAdsAllowed,
                    adsManager = adsManager,
                    onSaveScroll = { pos -> viewModel.saveReadingPosition(chapter.id, pos) },
                    onToggleBookmark = { title -> viewModel.toggleBookmark(chapter.id, title) },
                    onCompleteChapter = { score ->
                        viewModel.markChapterCompleted(chapter.id, score)
                        if (showAds) {
                            adsManager.showChapterEndInterstitial(
                                activity = activity,
                                personalizedAdsAllowed = personalizedAdsAllowed,
                                onContinue = {}
                            )
                        }
                    },
                    onPrev = {
                        if (pageIndex > 0) scope.launch { pagerState.animateScrollToPage(pageIndex - 1) }
                    },
                    onNext = {
                        if (pageIndex < chapters.lastIndex) {
                            if (showAds) {
                                adsManager.showChapterEndInterstitial(
                                    activity = activity,
                                    personalizedAdsAllowed = personalizedAdsAllowed,
                                    onContinue = {
                                        scope.launch { pagerState.animateScrollToPage(pageIndex + 1) }
                                    }
                                )
                            } else {
                                scope.launch { pagerState.animateScrollToPage(pageIndex + 1) }
                            }
                        }
                    },
                    hasPrev = pageIndex > 0,
                    hasNext = pageIndex < chapters.lastIndex
                )
            }
        }
    }

    if (showIndexSheet) {
        ModalBottomSheet(onDismissRequest = { showIndexSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Chapters", style = MaterialTheme.typography.titleLarge)
                chapters.forEachIndexed { idx, ch ->
                    val done = state.progressByChapterId[ch.id]?.isCompleted == true
                    InsureWiseCard(
                        onClick = {
                            showIndexSheet = false
                            scope.launch { pagerState.animateScrollToPage(idx) }
                        }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("${ch.numberLabel}: ${ch.title}", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                            if (done) StatusBadge("Done", SemanticTone.SUCCESS)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun ChapterPageContent(
    chapter: BookChapter,
    isCompleted: Boolean,
    savedScrollIndex: Int,
    textScale: Float,
    searchFilter: String,
    bookmarkedTitles: Set<String>,
    showAds: Boolean,
    isCurrentPage: Boolean,
    personalizedAdsAllowed: Boolean,
    adsManager: AdsManager,
    onSaveScroll: (Int) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onCompleteChapter: (Int) -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    hasPrev: Boolean,
    hasNext: Boolean
) {
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = savedScrollIndex)
    val selectedAnswers = remember(chapter.id) { mutableStateMapOf<Int, Int>() }
    var quizSubmitted by remember(chapter.id) { mutableStateOf(false) }
    val checklistChecked = remember(chapter.id) { mutableStateMapOf<Int, Boolean>() }

    LaunchedEffect(chapter.id) {
        snapshotFlow { listState.isScrollInProgress to listState.firstVisibleItemIndex }
            .distinctUntilChanged()
            .collect { (scrolling, index) ->
                if (!scrolling && index != savedScrollIndex) {
                    onSaveScroll(index)
                }
            }
    }

    val bodySize = (15.5f * textScale).sp
    val bodyLineHeight = (23f * textScale).sp
    val filteredSections = remember(chapter.id, searchFilter) {
        if (searchFilter.isBlank()) {
            chapter.mainSections
        } else {
            chapter.mainSections.filter {
                it.title.contains(searchFilter, ignoreCase = true) ||
                    it.body.contains(searchFilter, ignoreCase = true)
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${chapter.numberLabel} • ${chapter.estimatedMinutes} min read",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        if (isCompleted) StatusBadge("Completed", SemanticTone.SUCCESS)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(chapter.title, style = MaterialTheme.typography.headlineMedium)
                    Text(
                        text = chapter.subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Chapter Start Ad (Centered 300x250 Medium Rectangle via Google Ad Manager)
            if (showAds) {
                item(key = "chapter_start_ad_${chapter.id}") {
                    GamChapterStartAdSlot(
                        adsManager = adsManager,
                        personalizedAdsAllowed = personalizedAdsAllowed,
                        shouldLoad = isCurrentPage
                    )
                }
            }

            // Introduction
            item {
                InsureWiseCard {
                    Text("Introduction", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = chapter.introduction,
                        fontSize = bodySize,
                        lineHeight = bodyLineHeight
                    )
                }
            }

            // Learning Objectives
            item {
                InsureWiseCard {
                    Text("Learning Objectives", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(6.dp))
                    chapter.learningObjectives.forEach { obj ->
                        Text(
                            text = "• $obj",
                            fontSize = bodySize,
                            lineHeight = bodyLineHeight,
                            modifier = Modifier.padding(vertical = 2.dp)
                        )
                    }
                }
            }

            // Main Sections (filterable by search)
            items(
                items = filteredSections,
                key = { it.title },
                contentType = { "chapter_section" }
            ) { sec ->
                val isBookmarked = bookmarkedTitles.contains(sec.title)
                InsureWiseCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(sec.title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                        IconButton(onClick = { onToggleBookmark(sec.title) }) {
                            Icon(
                                imageVector = if (isBookmarked) Icons.Outlined.Bookmark else Icons.Outlined.BookmarkBorder,
                                contentDescription = if (isBookmarked) "Remove bookmark" else "Bookmark section",
                                tint = if (isBookmarked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = sec.body, fontSize = bodySize, lineHeight = bodyLineHeight)
                }
            }

            // Practical Examples
            item {
                InsureWiseCard {
                    Text("Practical Examples", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(6.dp))
                    chapter.practicalExamples.forEach { ex ->
                        Text(
                            text = ex,
                            fontSize = bodySize,
                            lineHeight = bodyLineHeight,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    }
                }
            }

            // Terminology
            item {
                InsureWiseCard {
                    Text("Key Terminology", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(6.dp))
                    chapter.terminology.forEach { (term, def) ->
                        Text(
                            text = term,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = def,
                            fontSize = bodySize,
                            lineHeight = bodyLineHeight,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }
                }
            }

            // Common Mistakes
            item {
                InsureWiseCard {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatusBadge("Watch Out", SemanticTone.WARNING)
                        Text("Common Mistakes", style = MaterialTheme.typography.titleMedium)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    chapter.commonMistakes.forEach { mistake ->
                        Text(
                            text = "• $mistake",
                            fontSize = bodySize,
                            lineHeight = bodyLineHeight,
                            modifier = Modifier.padding(vertical = 2.dp)
                        )
                    }
                }
            }

            // Action Checklist
            item {
                InsureWiseCard {
                    Text("Action Checklist", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(6.dp))
                    chapter.checklist.forEachIndexed { idx, itemText ->
                        val checked = checklistChecked[idx] ?: false
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Checkbox(
                                checked = checked,
                                onCheckedChange = { checklistChecked[idx] = it }
                            )
                            Text(text = itemText, fontSize = bodySize, lineHeight = bodyLineHeight)
                        }
                    }
                }
            }

            // Key Takeaways
            item {
                InsureWiseCard {
                    Text("Key Takeaways", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(6.dp))
                    chapter.keyTakeaways.forEach { takeaway ->
                        Text(
                            text = "✓ $takeaway",
                            fontSize = bodySize,
                            lineHeight = bodyLineHeight,
                            modifier = Modifier.padding(vertical = 2.dp)
                        )
                    }
                }
            }

            // Quiz
            item {
                InsureWiseCard {
                    Text("Chapter Quick Check", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    chapter.quiz.forEachIndexed { qIdx, question ->
                        Text(
                            text = "${qIdx + 1}. ${question.question}",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        question.options.forEachIndexed { oIdx, option ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                RadioButton(
                                    selected = selectedAnswers[qIdx] == oIdx,
                                    onClick = { selectedAnswers[qIdx] = oIdx }
                                )
                                Text(text = option, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                        if (quizSubmitted) {
                            val isCorrect = selectedAnswers[qIdx] == question.correctOptionIndex
                            StatusBadge(
                                label = if (isCorrect) "Correct" else "Review Answer",
                                tone = if (isCorrect) SemanticTone.SUCCESS else SemanticTone.WARNING
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = question.explanation,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    val correctCount = chapter.quiz.indices.count { selectedAnswers[it] == chapter.quiz[it].correctOptionIndex }
                    val percent = if (chapter.quiz.isNotEmpty()) (correctCount * 100) / chapter.quiz.size else 100

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = { quizSubmitted = true },
                            modifier = Modifier.weight(1f).testTag("chapter_check_quiz_button")
                        ) {
                            Text("Check Answers")
                        }
                        Button(
                            onClick = {
                                quizSubmitted = true
                                onCompleteChapter(percent)
                            },
                            modifier = Modifier.weight(1f).testTag("chapter_mark_complete_button")
                        ) {
                            Icon(Icons.Outlined.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isCompleted) "Completed" else "Complete")
                        }
                    }
                }
            }

            // Prev / Next Chapter Navigation
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onPrev,
                        enabled = hasPrev,
                        modifier = Modifier.weight(1f).height(48.dp).testTag("chapter_prev_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Previous")
                    }
                    Button(
                        onClick = onNext,
                        enabled = hasNext,
                        modifier = Modifier.weight(1f).height(48.dp).testTag("chapter_next_button")
                    ) {
                        Text("Next Chapter")
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}
