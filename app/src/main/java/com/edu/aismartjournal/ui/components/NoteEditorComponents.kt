package com.edu.aismartjournal.ui.components

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.edu.aismartjournal.model.NoteItem
import com.edu.aismartjournal.model.SentimentStatus
import com.edu.aismartjournal.ui.theme.AISmartJournalTheme

/**
 * A stateless Composable row of Material 3 [FilterChip]s for selecting a [SentimentStatus].
 *
 * @param selectedSentiment The currently selected sentiment status.
 * @param onSentimentSelected Callback invoked when a sentiment chip is selected.
 * @param modifier Optional [Modifier] for configuring layout behavior.
 */
@Composable
fun SentimentSelector(
    selectedSentiment: SentimentStatus,
    onSentimentSelected: (SentimentStatus) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SentimentStatus.entries.forEach { status ->
            val isSelected = status == selectedSentiment
            FilterChip(
                selected = isSelected,
                onClick = { onSentimentSelected(status) },
                label = {
                    Text(
                        text = status.name.lowercase().replaceFirstChar { it.uppercase() },
                        style = MaterialTheme.typography.labelLarge,
                    )
                },
                modifier = Modifier.defaultMinSize(minHeight = 48.dp),
            )
        }
    }
}

/**
 * A stateless Composable card displaying a live preview of a [NoteItem].
 *
 * @param note The [NoteItem] domain model to render.
 * @param onRemoveMedia Callback invoked when the user clicks the close icon to detach media.
 * @param modifier Optional [Modifier] for configuring layout behavior.
 */
@Composable
fun NotePreviewCard(
    note: NoteItem,
    onRemoveMedia: () -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedCard(
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // Header Row: Title on the left (weight 1f), Sentiment badge & Timestamp on the right
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                val displayTitle = note.title.ifBlank { "Untitled Note" }
                Text(
                    text = displayTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (note.title.isBlank()) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )

                Spacer(modifier = Modifier.width(8.dp))

                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    SentimentBadge(sentiment = note.sentiment)

                    val formattedDate = remember(note.timestamp) {
                        SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault()).format(Date(note.timestamp))
                    }
                    Text(
                        text = formattedDate,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Conditional Media Box (140.dp height with surface placeholder & top-end Close IconButton)
            if (note.mediaUri != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp),
                ) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = MaterialTheme.shapes.medium,
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Default.Image,
                                contentDescription = "Attached photo placeholder",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(48.dp),
                            )
                        }
                    }

                    IconButton(
                        onClick = onRemoveMedia,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Remove media",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            // Body Text
            val displayContent = note.content.ifBlank { "No content provided." }
            Text(
                text = displayContent,
                style = MaterialTheme.typography.bodyMedium,
                color = if (note.content.isBlank()) {
                    MaterialTheme.colorScheme.onSurfaceVariant
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
                maxLines = 4,
                overflow = TextOverflow.Ellipsis,
            )

            // Tags Row
            if (note.tags.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    note.tags.forEach { tag ->
                        SuggestionChip(
                            onClick = { },
                            label = {
                                Text(
                                    text = "#$tag",
                                    style = MaterialTheme.typography.labelMedium,
                                )
                            },
                        )
                    }
                }
            }
        }
    }
}

/**
 * Helper badge Composable to style [SentimentStatus] using Material 3 color tokens.
 */
@Composable
private fun SentimentBadge(
    sentiment: SentimentStatus,
    modifier: Modifier = Modifier,
) {
    val (backgroundColor, contentColor) = when (sentiment) {
        SentimentStatus.POSITIVE -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
        SentimentStatus.NEUTRAL -> MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
        SentimentStatus.NEGATIVE -> MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.onErrorContainer
    }

    Surface(
        modifier = modifier,
        color = backgroundColor,
        contentColor = contentColor,
        shape = MaterialTheme.shapes.extraSmall,
    ) {
        Text(
            text = sentiment.name.lowercase().replaceFirstChar { it.uppercase() },
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SentimentSelectorPreview() {
    AISmartJournalTheme {
        SentimentSelector(
            selectedSentiment = SentimentStatus.POSITIVE,
            onSentimentSelected = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun NotePreviewCardPreview() {
    AISmartJournalTheme {
        NotePreviewCard(
            note = NoteItem(
                title = "Reflections on Architecture",
                content = "Built a clean stateless Compose layout using Material 3 color and typography design tokens.",
                sentiment = SentimentStatus.POSITIVE,
                tags = listOf("Android", "Compose", "Kotlin"),
                mediaUri = "content://media/external/images/media/1",
            ),
            onRemoveMedia = {},
            modifier = Modifier.padding(16.dp),
        )
    }
}

