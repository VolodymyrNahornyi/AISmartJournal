package com.edu.aismartjournal

import java.util.UUID

enum class SentimentStatus {
    POSITIVE,
    NEUTRAL,
    NEGATIVE
}

data class NoteItem(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val content: String,
    val timestamp: Long = System.currentTimeMillis(),
    val sentiment: SentimentStatus = SentimentStatus.NEUTRAL,
    val tags: List<String> = emptyList(),
    val mediaUri: String? = null
)