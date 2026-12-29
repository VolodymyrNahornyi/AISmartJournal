package com.edu.aismartjournal.ui.feed

sealed interface FeedUiEvent {
    data class ShowSnackbar(val message: String) : FeedUiEvent
}
