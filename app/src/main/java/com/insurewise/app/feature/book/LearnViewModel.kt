package com.insurewise.app.feature.book

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.insurewise.app.core.datastore.AppPreferencesDataStore
import com.insurewise.app.data.book.BookContentCatalog
import com.insurewise.app.data.book.GlossaryCatalog
import com.insurewise.app.domain.model.BookChapter
import com.insurewise.app.domain.model.ChapterBookmark
import com.insurewise.app.domain.model.ChapterProgressState
import com.insurewise.app.domain.model.GlossaryTerm
import com.insurewise.app.domain.repository.LearningRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LearnUiState(
    val chapters: List<BookChapter> = BookContentCatalog.chapters,
    val progressByChapterId: Map<Int, ChapterProgressState> = emptyMap(),
    val bookmarks: List<ChapterBookmark> = emptyList(),
    val lastReadChapterId: Int = 1,
    val readerTextScale: Float = 1.0f,
    val chapterSearchQuery: String = "",
    val glossaryQuery: String = "",
    val selectedGlossaryCategory: String = "All",
    val glossaryBookmarkedIds: Set<String> = emptySet(),
    val showBookmarkedGlossaryOnly: Boolean = false
) {
    val completedCount: Int
        get() = progressByChapterId.values.count { it.isCompleted }

    val filteredChapters: List<BookChapter>
        get() {
            val q = chapterSearchQuery.trim()
            if (q.isBlank()) return chapters
            return chapters.filter { chapter ->
                chapter.title.contains(q, ignoreCase = true) ||
                    chapter.subtitle.contains(q, ignoreCase = true) ||
                    chapter.introduction.contains(q, ignoreCase = true) ||
                    chapter.mainSections.any {
                        it.title.contains(q, ignoreCase = true) || it.body.contains(q, ignoreCase = true)
                    } ||
                    chapter.terminology.any {
                        it.first.contains(q, ignoreCase = true) || it.second.contains(q, ignoreCase = true)
                    }
            }
        }

    val filteredGlossaryTerms: List<GlossaryTerm>
        get() {
            val q = glossaryQuery.trim()
            return GlossaryCatalog.terms.filter { term ->
                val matchesBookmark = !showBookmarkedGlossaryOnly || glossaryBookmarkedIds.contains(term.id)
                val matchesCategory = selectedGlossaryCategory == "All" || term.category == selectedGlossaryCategory
                val matchesQuery = q.isBlank() ||
                    term.term.contains(q, ignoreCase = true) ||
                    term.simpleDefinition.contains(q, ignoreCase = true) ||
                    term.countryVariations.contains(q, ignoreCase = true)
                matchesBookmark && matchesCategory && matchesQuery
            }
        }
}

@HiltViewModel
class LearnViewModel @Inject constructor(
    private val learningRepository: LearningRepository,
    private val preferencesDataStore: AppPreferencesDataStore
) : ViewModel() {

    private val chapterQuery = MutableStateFlow("")
    private val glossaryQuery = MutableStateFlow("")
    private val glossaryCategory = MutableStateFlow("All")
    private val glossaryBookmarkOnly = MutableStateFlow(false)

    val uiState: StateFlow<LearnUiState> = combine(
        learningRepository.observeChapterProgress(),
        learningRepository.observeBookmarks(),
        learningRepository.observeGlossaryBookmarks(),
        preferencesDataStore.settingsFlow,
        combine(chapterQuery, glossaryQuery, glossaryCategory, glossaryBookmarkOnly) { cq, gq, gc, gb ->
            listOf(cq, gq, gc, gb)
        }
    ) { progressList, bookmarks, glossaryBookmarks, settings, filters ->
        @Suppress("UNCHECKED_CAST")
        LearnUiState(
            progressByChapterId = progressList.associateBy { it.chapterId },
            bookmarks = bookmarks,
            lastReadChapterId = settings.lastReadChapterId,
            readerTextScale = settings.readerTextScale,
            chapterSearchQuery = filters[0] as String,
            glossaryQuery = filters[1] as String,
            selectedGlossaryCategory = filters[2] as String,
            glossaryBookmarkedIds = glossaryBookmarks,
            showBookmarkedGlossaryOnly = filters[3] as Boolean
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = LearnUiState()
    )

    fun updateChapterSearch(query: String) {
        chapterQuery.value = query
    }

    fun updateGlossarySearch(query: String) {
        glossaryQuery.value = query
    }

    fun selectGlossaryCategory(category: String) {
        glossaryCategory.value = category
    }

    fun toggleBookmarkedGlossaryFilter() {
        glossaryBookmarkOnly.value = !glossaryBookmarkOnly.value
    }

    fun adjustTextScale(delta: Float) {
        viewModelScope.launch {
            val next = (uiState.value.readerTextScale + delta).coerceIn(0.85f, 1.45f)
            preferencesDataStore.setReaderTextScale(next)
        }
    }

    fun saveReadingPosition(chapterId: Int, scrollPosition: Int) {
        viewModelScope.launch {
            preferencesDataStore.saveReadingPosition(chapterId, scrollPosition)
            val existing = uiState.value.progressByChapterId[chapterId]
            learningRepository.saveChapterProgress(
                ChapterProgressState(
                    chapterId = chapterId,
                    isCompleted = existing?.isCompleted ?: false,
                    quizScorePercent = existing?.quizScorePercent ?: 0,
                    lastScrollPosition = scrollPosition
                )
            )
        }
    }

    fun markChapterCompleted(chapterId: Int, quizScorePercent: Int) {
        viewModelScope.launch {
            val existing = uiState.value.progressByChapterId[chapterId]
            learningRepository.saveChapterProgress(
                ChapterProgressState(
                    chapterId = chapterId,
                    isCompleted = true,
                    quizScorePercent = maxOf(existing?.quizScorePercent ?: 0, quizScorePercent),
                    lastScrollPosition = existing?.lastScrollPosition ?: 0
                )
            )
        }
    }

    fun toggleBookmark(chapterId: Int, sectionTitle: String) {
        viewModelScope.launch {
            learningRepository.toggleBookmark(chapterId, sectionTitle)
        }
    }

    fun toggleGlossaryBookmark(termId: String) {
        viewModelScope.launch {
            learningRepository.toggleGlossaryBookmark(termId)
        }
    }
}
