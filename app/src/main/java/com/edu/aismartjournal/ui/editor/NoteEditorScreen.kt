package com.edu.aismartjournal.ui.editor

import android.content.res.Configuration
import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.edu.aismartjournal.R
import com.edu.aismartjournal.model.MockDataProvider
import com.edu.aismartjournal.model.NoteItem
import com.edu.aismartjournal.model.SentimentStatus
import com.edu.aismartjournal.ui.components.NotePreviewCard
import com.edu.aismartjournal.ui.components.SentimentSelector
import com.edu.aismartjournal.ui.theme.AISmartJournalTheme
import java.util.UUID

/**
 * Reusable Composable lifecycle observer that tracks [Lifecycle] events via [LocalLifecycleOwner]
 * and logs them under "LIFECYCLE_TRACE", safely removing the observer on disposal.
 */
@Composable
fun NoteLifecycleObserver(
    onAppBackgrounded: (() -> Unit)? = null
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentOnAppBackgrounded by rememberUpdatedState(onAppBackgrounded)

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            Log.d("LIFECYCLE_TRACE", "Lifecycle -> $event")
            if (event == Lifecycle.Event.ON_STOP) {
                currentOnAppBackgrounded?.invoke()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            Log.d("LIFECYCLE_TRACE", "LifecycleObserver removed (onDispose)")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteEditorScreen(
    initialNote: NoteItem? = null,
    onSaveNote: (NoteItem) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    NoteLifecycleObserver()

    DisposableEffect(Unit) {
        Log.d("LIFECYCLE_TRACE", "Composable -> NoteEditorScreen ENTER composition")
        onDispose {
            Log.d("LIFECYCLE_TRACE", "Composable -> NoteEditorScreen LEAVE (onDispose)")
        }
    }

    var title by rememberSaveable(initialNote) { mutableStateOf(initialNote?.title ?: "") }
    var content by rememberSaveable(initialNote) { mutableStateOf(initialNote?.content ?: "") }
    var selectedSentiment by rememberSaveable(initialNote) { mutableStateOf(initialNote?.sentiment ?: SentimentStatus.NEUTRAL) }
    var attachedMediaUri by rememberSaveable(initialNote) { mutableStateOf(initialNote?.mediaUri) }
    val noteId = rememberSaveable(initialNote) { initialNote?.id ?: UUID.randomUUID().toString() }
    val timestamp = rememberSaveable(initialNote) { initialNote?.timestamp ?: System.currentTimeMillis() }
    val tags = rememberSaveable(initialNote) { initialNote?.tags ?: listOf("Android", "Compose") }

    SideEffect {
        Log.d("LIFECYCLE_TRACE", "Composable -> NoteEditorScreen RECOMPOSED (title length = ${title.length})")
    }

    val previewNote = NoteItem(
        id = noteId,
        title = title.ifBlank { "Заголовок нотатки..." },
        content = content.ifBlank { "Текст запису тут..." },
        timestamp = timestamp,
        sentiment = selectedSentiment,
        tags = tags,
        mediaUri = attachedMediaUri
    )

    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = if (initialNote != null) "Редагувати нотатку" else "Новий запис у щоденнику") },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Navigate back"
                        )
                    }
                },
                actions = {
                    TextButton(
                        onClick = {
                            val finalNote = NoteItem(
                                id = noteId,
                                title = title,
                                content = content,
                                timestamp = timestamp,
                                sentiment = selectedSentiment,
                                tags = tags,
                                mediaUri = attachedMediaUri
                            )
                            onSaveNote(finalNote)
                        },
                        modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    ) {
                        Text(text = "Зберегти")
                    }
                }
            )
        },
        modifier = modifier
    ) { innerPadding ->
        if (isLandscape) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(scrollState),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Попередній перегляд картки",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    NotePreviewCard(
                        note = previewNote,
                        onRemoveMedia = { attachedMediaUri = null }
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    EditorFormSection(
                        title = title,
                        onTitleChange = { title = it },
                        content = content,
                        onContentChange = { content = it },
                        selectedSentiment = selectedSentiment,
                        onSentimentSelected = { selectedSentiment = it },
                        hasMedia = attachedMediaUri != null,
                        onAttachMedia = {
                            attachedMediaUri = "android.resource://com.edu.aismartjournal/${R.drawable.compose_migration}"
                        }
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp)
                    .verticalScroll(scrollState),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Попередній перегляд картки",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                NotePreviewCard(
                    note = previewNote,
                    onRemoveMedia = { attachedMediaUri = null }
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                EditorFormSection(
                    title = title,
                    onTitleChange = { title = it },
                    content = content,
                    onContentChange = { content = it },
                    selectedSentiment = selectedSentiment,
                    onSentimentSelected = { selectedSentiment = it },
                    hasMedia = attachedMediaUri != null,
                    onAttachMedia = {
                        attachedMediaUri = "android.resource://com.edu.aismartjournal/${R.drawable.compose_migration}"
                    }
                )
            }
        }
    }
}

@Composable
private fun EditorFormSection(
    title: String,
    onTitleChange: (String) -> Unit,
    content: String,
    onContentChange: (String) -> Unit,
    selectedSentiment: SentimentStatus,
    onSentimentSelected: (SentimentStatus) -> Unit,
    hasMedia: Boolean,
    onAttachMedia: () -> Unit,
) {
    OutlinedTextField(
        value = title,
        onValueChange = onTitleChange,
        label = { Text(text = "Заголовок нотатки") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )

    OutlinedTextField(
        value = content,
        onValueChange = onContentChange,
        label = { Text(text = "Текст нотатки") },
        minLines = 3,
        modifier = Modifier.fillMaxWidth()
    )

    Text(
        text = "Емоційний тон запису:",
        style = MaterialTheme.typography.titleSmall
    )

    SentimentSelector(
        selectedSentiment = selectedSentiment,
        onSentimentSelected = onSentimentSelected
    )

    if (!hasMedia) {
        OutlinedButton(
            onClick = onAttachMedia,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
        ) {
            Icon(imageVector = Icons.Default.Add, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = "Прикріпити тестове фото")
        }
    }

    Spacer(modifier = Modifier.height(16.dp))
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun NoteEditorScreenPreview() {
    AISmartJournalTheme {
        NoteEditorScreen(
            initialNote = MockDataProvider.sampleNotes.first(),
            onSaveNote = {},
            onNavigateBack = {}
        )
    }
}