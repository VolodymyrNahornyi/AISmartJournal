package com.edu.aismartjournal.ui.navigation

import android.util.Log
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.edu.aismartjournal.ui.editor.NoteEditorScreen
import com.edu.aismartjournal.ui.editor.NoteEditorViewModel
import com.edu.aismartjournal.ui.feed.FeedUiEvent
import com.edu.aismartjournal.ui.feed.FeedViewModel
import com.edu.aismartjournal.ui.feed.JournalFeedScreen

/**
 * Top-level Navigation Graph for AISmartJournal using Type-Safe Compose Navigation and MVVM architecture.
 */
@Composable
fun AppNavGraph(
    modifier: Modifier = Modifier,
    feedViewModel: FeedViewModel = viewModel()
) {
    val navController = rememberNavController()
    val uiState by feedViewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(feedViewModel, lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            feedViewModel.eventFlow.collect { event ->
                when (event) {
                    is FeedUiEvent.ShowSnackbar -> {
                        snackbarHostState.showSnackbar(event.message)
                    }
                }
            }
        }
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
                notes = uiState.filteredNotes,
                selectedFilter = uiState.selectedFilter,
                onFilterSelected = feedViewModel::onFilterSelected,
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
                onDeleteNote = feedViewModel::onDeleteNote,
                onRemoveMedia = feedViewModel::onRemoveMedia,
                onAttachMedia = feedViewModel::onAttachMedia,
                snackbarHostState = snackbarHostState
            )
        }

        composable<NoteEditorRoute> { backStackEntry ->
            val route = backStackEntry.toRoute<NoteEditorRoute>()
            val noteEditorViewModel: NoteEditorViewModel = viewModel()
            val targetNoteId = route.noteId ?: noteEditorViewModel.noteId
            val existingNote = uiState.notes.find { it.id == targetNoteId }

            NoteEditorScreen(
                initialNote = existingNote,
                onSaveNote = { savedNote ->
                    feedViewModel.onSaveNote(savedNote)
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
