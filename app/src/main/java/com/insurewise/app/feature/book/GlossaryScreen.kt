package com.insurewise.app.feature.book

import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.insurewise.app.core.design.EmptyStatePanel
import com.insurewise.app.core.design.InsureWiseCard
import com.insurewise.app.core.design.SemanticTone
import com.insurewise.app.core.design.StatusBadge
import com.insurewise.app.data.book.GlossaryCatalog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GlossaryScreen(
    onBack: () -> Unit,
    viewModel: LearnViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val categories = listOf("All") + GlossaryCatalog.terms.map { it.category }.distinct()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Insurance Glossary") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("glossary_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    OutlinedTextField(
                        value = state.glossaryQuery,
                        onValueChange = viewModel::updateGlossarySearch,
                        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                        label = { Text("Search terms, examples, or country names") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("glossary_search_input")
                    )
                }

                item {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = state.showBookmarkedGlossaryOnly,
                            onClick = viewModel::toggleBookmarkedGlossaryFilter,
                            label = { Text("Bookmarked (${state.glossaryBookmarkedIds.size})") }
                        )
                        categories.forEach { cat ->
                            FilterChip(
                                selected = state.selectedGlossaryCategory == cat,
                                onClick = { viewModel.selectGlossaryCategory(cat) },
                                label = { Text(cat) }
                            )
                        }
                    }
                }

                if (state.filteredGlossaryTerms.isEmpty()) {
                    item {
                        EmptyStatePanel(
                            icon = Icons.Outlined.Search,
                            title = "No Glossary Terms Match",
                            description = "Try clearing your search or category filter."
                        )
                    }
                } else {
                    items(state.filteredGlossaryTerms, key = { it.id }) { item ->
                        val bookmarked = state.glossaryBookmarkedIds.contains(item.id)
                        InsureWiseCard(modifier = Modifier.testTag("glossary_term_${item.id}")) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    StatusBadge(item.category, SemanticTone.INFO)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(item.term, style = MaterialTheme.typography.titleLarge)
                                }
                                IconButton(
                                    onClick = { viewModel.toggleGlossaryBookmark(item.id) },
                                    modifier = Modifier.testTag("glossary_bookmark_${item.id}")
                                ) {
                                    Icon(
                                        imageVector = if (bookmarked) Icons.Outlined.Bookmark else Icons.Outlined.BookmarkBorder,
                                        contentDescription = if (bookmarked) "Remove bookmark" else "Bookmark term",
                                        tint = if (bookmarked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(item.simpleDefinition, style = MaterialTheme.typography.bodyMedium)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Example: ${item.example}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Why it matters: ${item.whyItMatters}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Country variations: ${item.countryVariations}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}
