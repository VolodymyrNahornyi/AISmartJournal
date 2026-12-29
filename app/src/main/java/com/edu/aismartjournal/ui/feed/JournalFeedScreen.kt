package com.edu.aismartjournal.ui.feed

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Description
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.edu.aismartjournal.model.MockDataProvider
import com.edu.aismartjournal.model.NoteItem
import com.edu.aismartjournal.model.SentimentStatus
import com.edu.aismartjournal.ui.components.NotePreviewCard
import com.edu.aismartjournal.ui.theme.AISmartJournalTheme

/**
 * Stateless screen implementing the Journal Feed with filtering, note preview cards, and event callbacks.
 *
 * @param notes The list of [NoteItem] to display.
 * @param selectedFilter The currently selected sentiment filter, or null.
 * @param onFilterSelected Callback invoked when a filter is selected or cleared.
 * @param onAddNoteClick Callback invoked when the add note FAB is clicked.
 * @param onNoteClick Callback invoked when a note card is clicked with its note ID.
 * @param onDeleteNote Callback invoked when a note is deleted with its note ID.
 * @param onRemoveMedia Callback invoked when media is removed with its note ID.
 * @param onAttachMedia Callback invoked when media is attached with its note ID.
 * @param snackbarHostState SnackbarHostState for displaying one-shot feedback.
 * @param modifier Optional [Modifier] for configuring layout behavior.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JournalFeedScreen(
    notes: List<NoteItem>,
    selectedFilter: SentimentStatus?,
    onFilterSelected: (SentimentStatus?) -> Unit,
    onAddNoteClick: () -> Unit,
    onNoteClick: (String) -> Unit,
    onDeleteNote: (String) -> Unit,
    onRemoveMedia: (String) -> Unit,
    onAttachMedia: (String) -> Unit,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    modifier: Modifier = Modifier
) {
    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Journal Feed",
                        style = MaterialTheme.typography.titleLarge
                    )
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddNoteClick,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add new note"
                )
            }
        },
        modifier = modifier
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(top = 8.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "filter_bar") {
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    item(key = "all") {
                        FilterChip(
                            selected = selectedFilter == null,
                            onClick = { onFilterSelected(null) },
                            label = {
                                Text(
                                    text = "All",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            },
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                        )
                    }
                    items(
                        items = SentimentStatus.entries,
                        key = { it.name }
                    ) { status ->
                        FilterChip(
                            selected = selectedFilter == status,
                            onClick = { onFilterSelected(status) },
                            label = {
                                Text(
                                    text = status.name.lowercase().replaceFirstChar { it.uppercase() },
                                    style = MaterialTheme.typography.labelLarge
                                )
                            },
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                        )
                    }
                }
            }

            if (notes.isEmpty()) {
                item(key = "empty_state") {
                    EmptyStateView(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 32.dp)
                    )
                }
            } else {
                items(
                    items = notes,
                    key = { it.id }
                ) { note ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .animateItem(),
                        contentAlignment = Alignment.Center
                    ) {
                        NotePreviewCard(
                            note = note,
                            onRemoveMedia = { onRemoveMedia(note.id) },
                            onDeleteNote = { onDeleteNote(note.id) },
                            onAttachMedia = { onAttachMedia(note.id) },
                            onClick = { onNoteClick(note.id) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 600.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Stateless Composable shown when the feed is empty.
 *
 * @param modifier Optional [Modifier] for configuring layout behavior.
 */
@Composable
fun EmptyStateView(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(32.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Description,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "No notes available",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Tap the '+' button to add a new note or select a different sentiment filter.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun JournalFeedScreenPreview() {
    AISmartJournalTheme {
        JournalFeedScreen(
            notes = MockDataProvider.sampleNotes,
            selectedFilter = null,
            onFilterSelected = {},
            onAddNoteClick = {},
            onNoteClick = {},
            onDeleteNote = {},
            onRemoveMedia = {},
            onAttachMedia = {}
        )
    }
}
