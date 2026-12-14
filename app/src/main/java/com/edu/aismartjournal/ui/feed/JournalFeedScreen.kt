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
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.edu.aismartjournal.R
import com.edu.aismartjournal.model.MockDataProvider
import com.edu.aismartjournal.model.NoteItem
import com.edu.aismartjournal.model.SentimentStatus
import com.edu.aismartjournal.ui.components.NotePreviewCard
import com.edu.aismartjournal.ui.theme.AISmartJournalTheme
import java.util.UUID

/**
 * Custom Saver for persisting MutableState<List<NoteItem>> across configuration changes.
 */
private val NoteStateSaver: Saver<MutableState<List<NoteItem>>, Any> = Saver(
    save = { state ->
        state.value.map { note ->
            listOf(
                note.id,
                note.title,
                note.content,
                note.timestamp,
                note.sentiment.name,
                note.tags,
                note.mediaUri ?: ""
            )
        }
    },
    restore = { restored ->
        @Suppress("UNCHECKED_CAST")
        val restoredList = restored as? List<List<Any>> ?: return@Saver null
        val list = restoredList.mapNotNull { fields ->
            val id = fields.getOrNull(0) as? String ?: return@mapNotNull null
            val title = fields.getOrNull(1) as? String ?: ""
            val content = fields.getOrNull(2) as? String ?: ""
            val timestamp = fields.getOrNull(3) as? Long ?: System.currentTimeMillis()
            val sentimentName = fields.getOrNull(4) as? String ?: SentimentStatus.NEUTRAL.name
            val sentiment = runCatching { SentimentStatus.valueOf(sentimentName) }.getOrDefault(SentimentStatus.NEUTRAL)
            @Suppress("UNCHECKED_CAST")
            val tags = fields.getOrNull(5) as? List<String> ?: emptyList()
            val mediaUriStr = fields.getOrNull(6) as? String ?: ""
            val mediaUri = if (mediaUriStr.isEmpty()) null else mediaUriStr
            NoteItem(
                id = id,
                title = title,
                content = content,
                timestamp = timestamp,
                sentiment = sentiment,
                tags = tags,
                mediaUri = mediaUri
            )
        }
        mutableStateOf(list)
    }
)

/**
 * Stateful screen implementing the Journal Feed with filtering, note preview cards, and state management.
 *
 * @param modifier Optional [Modifier] for configuring layout behavior.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JournalFeedScreen(
    modifier: Modifier = Modifier
) {
    var notes by rememberSaveable(saver = NoteStateSaver) {
        mutableStateOf(MockDataProvider.sampleNotes)
    }
    var selectedFilter by rememberSaveable { mutableStateOf<SentimentStatus?>(null) }

    val visibleNotes = remember(notes, selectedFilter) {
        if (selectedFilter == null) notes
        else notes.filter { it.sentiment == selectedFilter }
    }

    Scaffold(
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
                onClick = {
                    val randomSource = MockDataProvider.sampleNotes.random()
                    val newNode = randomSource.copy(
                        id = UUID.randomUUID().toString(),
                        timestamp = System.currentTimeMillis()
                    )
                    notes = listOf(newNode) + notes
                },
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add random note"
                )
            }
        },
        modifier = modifier
    ) { innerPadding ->
        // LazyColumn as the root scrollable container inside Scaffold in both portrait and landscape
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(top = 8.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Horizontal filter bar as the first item in LazyColumn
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
                            onClick = { selectedFilter = null },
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
                            onClick = { selectedFilter = status },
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

            if (visibleNotes.isEmpty()) {
                item(key = "empty_state") {
                    EmptyStateView(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 32.dp)
                    )
                }
            } else {
                items(
                    items = visibleNotes,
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
                            onRemoveMedia = {
                                notes = notes.map { item ->
                                    if (item.id == note.id) item.copy(mediaUri = null) else item
                                }
                            },
                            onDeleteNote = {
                                notes = notes.filterNot { item -> item.id == note.id }
                            },
                            onAttachMedia = {
                                notes = notes.map { item ->
                                    if (item.id == note.id) item.copy(mediaUri = "android.resource://com.edu.aismartjournal/${R.drawable.compose_migration}") else item
                                }
                            },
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
                text = "Tap the '+' button to add a new note or select a different sentiment filter.,",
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
        JournalFeedScreen()
    }
}
