package com.edu.aismartjournal.model

import com.edu.aismartjournal.R

object MockDataProvider {
    val previewNotes: List<NoteItem> = listOf(
        NoteItem(
            id = "note-1",
            title = "Jetpack Compose Migration Completed",
            content = "Successfully refactored legacy XML views to Jetpack Compose! The dynamic UI updates and state management with Kotlin Coroutines and Flow make development so much faster and enjoyable.",
            timestamp = 1709280000000L,
            sentiment = SentimentStatus.POSITIVE,
            tags = listOf("Android", "Kotlin", "Compose", "Architecture"),
            mediaUri = "android.resource://com.edu.aismartjournal/${R.drawable.compose_migration}"
        ),
        NoteItem(
            id = "note-2",
            title = "Weekly Team Sync Notes",
            content = "Discussed Q2 roadmap objectives, reviewed upcoming sprint backlog items, and scheduled design reviews for the upcoming features.",
            timestamp = 1709193600000L,
            sentiment = SentimentStatus.NEUTRAL,
            tags = listOf("Meeting", "Planning"),
            mediaUri = "android.resource://com.edu.aismartjournal/${R.drawable.team_sync}"
        ),
        NoteItem(
            id = "note-3",
            title = "UI Broken After Recent SDK Update",
            content = "Extremely frustrated with the latest library bump. Layout bounds are completely distorted, buttons overlap, and touch targets are completely broken on lower resolution screens.",
            timestamp = 1709107200000L,
            sentiment = SentimentStatus.NEGATIVE,
            tags = listOf("Bug", "UI", "Regression"),
            mediaUri = null
        )
    )

    val sampleNotes: List<NoteItem> get() = previewNotes
}
