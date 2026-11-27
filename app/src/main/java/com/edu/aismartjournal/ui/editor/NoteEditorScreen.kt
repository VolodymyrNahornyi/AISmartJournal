package com.edu.aismartjournal.ui.editor

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.edu.aismartjournal.model.NoteItem
import com.edu.aismartjournal.model.SentimentStatus
import com.edu.aismartjournal.ui.components.NotePreviewCard
import com.edu.aismartjournal.ui.components.SentimentSelector
import com.edu.aismartjournal.ui.theme.AISmartJournalTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteEditorScreen(
    modifier: Modifier = Modifier
) {
    var title by rememberSaveable { mutableStateOf("") }
    var content by rememberSaveable { mutableStateOf("") }
    var selectedSentiment by rememberSaveable { mutableStateOf(SentimentStatus.NEUTRAL) }
    var attachedMediaUri by rememberSaveable { mutableStateOf<String?>("content://sample_photo.jpg") }

    val previewNote = NoteItem(
        title = title.ifBlank { "Заголовок нової нотатки..." },
        content = content.ifBlank { "Почніть вводити текст запису нижче, щоб побачити миттєве оновлення картки." },
        sentiment = selectedSentiment,
        tags = listOf("Android", "Compose"),
        mediaUri = attachedMediaUri
    )

    // Визначаємо поточну орієнтацію екрана
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "Новий запис у щоденнику") }
            )
        },
        modifier = modifier
    ) { innerPadding ->
        if (isLandscape) {
            // Адаптивний двоколоночний макет для горизонтального екрана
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
                        .verticalScroll(rememberScrollState()),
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
                        onAttachMedia = { attachedMediaUri = "content://restored_photo.jpg" }
                    )
                }
            }
        } else {
            // Класичний одноколоночний макет для портретного екрана
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp)
                    .verticalScroll(rememberScrollState()),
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
                    onAttachMedia = { attachedMediaUri = "content://restored_photo.jpg" }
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
        NoteEditorScreen()
    }
}
