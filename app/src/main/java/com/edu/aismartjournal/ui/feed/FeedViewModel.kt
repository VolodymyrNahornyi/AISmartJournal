package com.edu.aismartjournal.ui.feed

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.edu.aismartjournal.R
import com.edu.aismartjournal.model.MockDataProvider
import com.edu.aismartjournal.model.NoteItem
import com.edu.aismartjournal.model.SentimentStatus
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class FeedViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(FeedUiState(notes = MockDataProvider.sampleNotes))
    val uiState: StateFlow<FeedUiState> = _uiState.asStateFlow()

    private val _eventChannel = Channel<FeedUiEvent>(Channel.BUFFERED)
    val eventFlow = _eventChannel.receiveAsFlow()

    init {
        Log.d("LIFECYCLE_TRACE", "FeedViewModel -> init")
    }

    fun onFilterSelected(filter: SentimentStatus?) {
        _uiState.update { it.copy(selectedFilter = filter) }
    }

    fun onDeleteNote(noteId: String) {
        _uiState.update { state ->
            val updatedNotes = state.notes.filterNot { it.id == noteId }
            state.copy(notes = updatedNotes)
        }
        viewModelScope.launch {
            _eventChannel.send(FeedUiEvent.ShowSnackbar("Note deleted"))
        }
    }

    fun onRemoveMedia(noteId: String) {
        _uiState.update { state ->
            val updatedNotes = state.notes.map { item ->
                if (item.id == noteId) item.copy(mediaUri = null) else item
            }
            state.copy(notes = updatedNotes)
        }
    }

    fun onAttachMedia(noteId: String) {
        _uiState.update { state ->
            val updatedNotes = state.notes.map { item ->
                if (item.id == noteId) {
                    item.copy(mediaUri = "android.resource://com.edu.aismartjournal/${R.drawable.compose_migration}")
                } else {
                    item
                }
            }
            state.copy(notes = updatedNotes)
        }
    }

    fun onSaveNote(savedNote: NoteItem) {
        _uiState.update { state ->
            val existingIndex = state.notes.indexOfFirst { it.id == savedNote.id }
            val updatedNotes = if (existingIndex != -1) {
                state.notes.map { if (it.id == savedNote.id) savedNote else it }
            } else {
                listOf(savedNote) + state.notes
            }
            state.copy(notes = updatedNotes)
        }
        viewModelScope.launch {
            _eventChannel.send(FeedUiEvent.ShowSnackbar("Note saved successfully"))
        }
    }

    override fun onCleared() {
        super.onCleared()
        Log.d("LIFECYCLE_TRACE", "FeedViewModel -> onCleared")
    }
}
