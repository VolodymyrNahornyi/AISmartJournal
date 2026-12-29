package com.edu.aismartjournal.ui.editor

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.navigation.toRoute
import com.edu.aismartjournal.ui.navigation.NoteEditorRoute

class NoteEditorViewModel(
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    val noteId: String? = savedStateHandle.get<String>("noteId")
        ?: runCatching { savedStateHandle.toRoute<NoteEditorRoute>().noteId }.getOrNull()
}
