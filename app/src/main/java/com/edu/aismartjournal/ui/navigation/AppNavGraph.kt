package com.edu.aismartjournal.ui.navigation

import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.edu.aismartjournal.R
import com.edu.aismartjournal.model.MockDataProvider
import com.edu.aismartjournal.model.NoteItem
import com.edu.aismartjournal.model.SentimentStatus
import com.edu.aismartjournal.ui.editor.NoteEditorScreen
import com.edu.aismartjournal.ui.feed.JournalFeedScreen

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
 * Top-level Navigation Graph for AISmartJournal using Type-Safe Compose Navigation.
 */
@Composable
fun AppNavGraph(
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()
    var notes by rememberSaveable(saver = NoteStateSaver) {
        mutableStateOf(MockDataProvider.sampleNotes)
    }

    LaunchedEffect(navController) {
        navController.addOnDestinationChangedListener { _, destination, _ ->
            val stack = navController.currentBackStack.value
                .mapNotNull { it.destination.route?.substringAfterLast(".") }
            Log.d("NAV_TRACE", "Active: ${destination.route?.substringAfterLast(".")} | Stack: $stack")
        }
    }

    NavHost(
        navController = navController,
        startDestination = FeedRoute,
        modifier = modifier
    ) {
        composable<FeedRoute> {
            JournalFeedScreen(
                notes = notes,
                onAddNoteClick = {
                    navController.navigate(NoteEditorRoute(noteId = null)) {
                        launchSingleTop = true
                    }
                },
                onNoteClick = { noteId ->
                    navController.navigate(NoteEditorRoute(noteId = noteId)) {
                        launchSingleTop = true
                    }
                },
                onDeleteNote = { noteId ->
                    notes = notes.filterNot { it.id == noteId }
                },
                onRemoveMedia = { noteId ->
                    notes = notes.map { item ->
                        if (item.id == noteId) item.copy(mediaUri = null) else item
                    }
                },
                onAttachMedia = { noteId ->
                    notes = notes.map { item ->
                        if (item.id == noteId) {
                            item.copy(mediaUri = "android.resource://com.edu.aismartjournal/${R.drawable.compose_migration}")
                        } else {
                            item
                        }
                    }
                }
            )
        }

        composable<NoteEditorRoute> { backStackEntry ->
            val route = backStackEntry.toRoute<NoteEditorRoute>()
            val existingNote = notes.find { it.id == route.noteId }

            NoteEditorScreen(
                initialNote = existingNote,
                onSaveNote = { savedNote ->
                    if (existingNote != null) {
                        notes = notes.map { if (it.id == savedNote.id) savedNote else it }
                    } else {
                        notes = listOf(savedNote) + notes
                    }
                    if (navController.previousBackStackEntry != null) {
                        navController.popBackStack()
                    }
                },
                onNavigateBack = {
                    if (navController.previousBackStackEntry != null) {
                        navController.popBackStack()
                    }
                }
            )
        }
    }
}
