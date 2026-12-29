package com.edu.aismartjournal.ui.editor

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.navigation.toRoute
import com.edu.aismartjournal.ui.navigation.NoteEditorRoute

class NoteEditorViewModel(
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    val noteId: String? = savedStateHandle.get<String>("noteId")
        ?: runCatching { savedStateHandle.toRoute<NoteEditorRoute>().noteId }.getOrNull()

    init {
        Log.d("LIFECYCLE_TRACE", "NoteEditorViewModel -> init (noteId = $noteId)")
    }

    override fun onCleared() {
        super.onCleared()
        Log.d("LIFECYCLE_TRACE", "NoteEditorViewModel -> onCleared (noteId = $noteId)")
    }
}
