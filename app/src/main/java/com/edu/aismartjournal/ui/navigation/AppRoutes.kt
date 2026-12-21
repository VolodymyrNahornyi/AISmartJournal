package com.edu.aismartjournal.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
data object FeedRoute

@Serializable
data class NoteEditorRoute(
    val noteId: String? = null
)
