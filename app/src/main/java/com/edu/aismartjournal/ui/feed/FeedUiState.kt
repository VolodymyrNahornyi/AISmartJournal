package com.edu.aismartjournal.ui.feed

import com.edu.aismartjournal.model.NoteItem
import com.edu.aismartjournal.model.SentimentStatus

data class FeedUiState(
    val notes: List<NoteItem> = emptyList(),
    val selectedFilter: SentimentStatus? = null
) {
    val filteredNotes: List<NoteItem>
        get() = if (selectedFilter == null) notes else notes.filter { it.sentiment == selectedFilter }
}
